const { getDatabase } = require("firebase-admin/database");

// The app shows as many places: TopRepositoryImpl.kt
const PLACES = 100;
// The shop and the paywall show 15 of them at random
const PREMIUM_USERS = 50;

const STEPS_ABOVE = 10;
const STEPS_BELOW = 5;

// The numbers come from the phones. A bigger one is not possible in the app and does not get into the ranking
const LIMITS = {
  starsCount: 1000,
  score: 1_000_000,
  streak: 10_000,
  // A round lasts a minute, an answer takes at least 0.35 seconds
  blitzRecord: 170,
  lessonsCount: 1000,
  stressCount: 1000,
};
const MAX_NAME = 60;
const MAX_AWARDS = 100;

// The photo of the Google account or the cat of a guest: GuestAvatar.kt
const IMAGE = /^(guest:\d{1,6}|https:\/\/[a-z0-9-]+\.googleusercontent\.com\/\S{1,500})$/;
const AWARD = /^[A-Z0-9_]{1,40}$/;

const isNumber = (value, max) => Number.isInteger(value) && value >= 0 && value <= max;

// What other people see in the ranking and in a profile, everything else stays in "users".
// The database does not store null, the app has the same defaults: TopApiModel.kt
function toPlayer(user) {
  const number = (key) => (isNumber(user[key], LIMITS[key]) && user[key]) || null;
  const text = (value, pattern) => (typeof value === "string" && pattern.test(value) ? value : null);
  const choice = (value) => (isNumber(value, 100) ? value : null);
  return {
    name: typeof user.name === "string" ? [...user.name].slice(0, MAX_NAME).join("") : null,
    image: text(user.image, IMAGE),
    score: number("score"),
    streak: number("streak"),
    starsCount: number("starsCount"),
    lessonsCount: number("lessonsCount"),
    blitzRecord: number("blitzRecord"),
    stressCount: number("stressCount"),
    hasPrem: user.hasPrem === true || null,
    bioLevel: choice(user.bioLevel),
    bioGoal: choice(user.bioGoal),
    awards: Object.values(user.awards ?? {}).filter((it) => text(it, AWARD)).slice(0, MAX_AWARDS),
  };
}

// Everybody stands in "top" once, also with a place in several rankings: the app sorts them itself.
// Every field of a ranking needs an index in the rules of the database, without it the request fails
async function refreshTop() {
  const users = getDatabase().ref("users");
  const getBest = (key) => users.orderByChild(key).startAt(1).endAt(LIMITS[key]).limitToLast(PLACES).get();
  const rankings = await Promise.all([
    getBest("starsCount"),
    getBest("score"),
    getBest("streak"),
    getBest("blitzRecord"),
    users.orderByChild("hasPrem").equalTo(true).limitToLast(PREMIUM_USERS).get(),
  ]);
  const players = {};
  rankings.forEach((ranking) => ranking.forEach((user) => { players[user.key] = toPlayer(user.val()); }));
  const top = getDatabase().ref("top");
  await top.set(players);

  // An account deleted between the two steps above has just come back
  const deleted = (await getDatabase().ref("deletedAccounts").get()).val() ?? {};
  const gone = Object.keys(players).filter((uid) => uid in deleted);
  if (gone.length > 0) await top.update(Object.fromEntries(gone.map((uid) => [uid, null])));
  return Object.keys(players).length - gone.length;
}

// The people just above and below the number. Those with the same number are overtaken together,
// so one of them is enough
async function getNeighbours(key, own) {
  const users = getDatabase().ref("users").orderByChild(key);
  const walk = async (steps, getNext) => {
    const people = [];
    let value = own;
    while (people.length < steps) {
      const found = await getNext(value).get();
      if (!found.exists()) break;
      found.forEach((user) => {
        const { name, image, hasPrem } = toPlayer(user.val());
        value = user.child(key).val();
        people.push({ uid: user.key, name, image, hasPrem, [key]: value });
      });
    }
    return people;
  };
  const [above, below] = await Promise.all([
    walk(STEPS_ABOVE, (value) => users.startAfter(value).endAt(LIMITS[key]).limitToFirst(1)),
    walk(STEPS_BELOW, (value) => users.startAt(0).endBefore(value).limitToLast(1)),
  ]);
  return [...above, ...below];
}

const isPossible = (key, value) => isNumber(value, LIMITS[key]);

module.exports = { refreshTop, getNeighbours, isPossible };
