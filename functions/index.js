const { onCall, HttpsError } = require("firebase-functions/https");
const { onUserDeleted } = require("firebase-functions/identity");
const { defineSecret } = require("firebase-functions/params");
const { onSchedule } = require("firebase-functions/scheduler");
const logger = require("firebase-functions/logger");
const { initializeApp } = require("firebase-admin/app");
const { getDatabase, ServerValue } = require("firebase-admin/database");
const { deleteAccount, deleteUserData } = require("./account");
const { getAnswer, getReview } = require("./cat");
const { getNeighbours, isPossible, refreshTop } = require("./ranking");

initializeApp({
  databaseURL: "https://dymka-ua-default-rtdb.europe-west1.firebasedatabase.app",
});

const openAiKey = defineSecret("OPENAI_API_KEY");

// Answers a day, the app has the same limits: BotRepositoryImpl.kt.
// "isPremium" comes from the app and is not checked here, so the bigger limit is also the cap of the costs
const FREE_LIMIT = 10;
const PREMIUM_LIMIT = 500;
const MAX_QUESTION = 500;
// A task from a lesson, the app cuts it to the same length: CatQuestion.kt
const MAX_LONG_QUESTION = 1500;
// The last questions with their answers, the app keeps as many: BotHelperImpl.kt
const MAX_HISTORY = 4;
// A review of mistakes is the longest answer, the talk goes on without the end of it
const MAX_HISTORY_TEXT = 6000;

// A review takes one answer of the day, however long the lesson is. The longest lesson has 30 tasks and 6000
// characters of rules, a test sends the last 15 mistakes: Mistakes.kt. The limits are far above that:
// nothing of a real lesson is cut, they only keep the costs down if an account is abused
const MAX_MISTAKES = 60;
const MAX_MISTAKE_TEXT = 2000;
const MAX_OPTIONS = 30;
const MAX_LESSON_TEXT = 30_000;

// Firebase Auth deletes an account only after a recent sign-in, the same rule is here
const MAX_SIGN_IN_AGE = 5 * 60;

// Firebase repeats a failed cleaning for up to 7 days and every attempt costs money. A short failure is over
// in a day, after that the data is deleted by hand: the uid is in the log
const MAX_CLEANING_AGE = 24 * 60 * 60 * 1000;

// App Check lets in only the app itself, a script with a stolen account gets an error
const OPTIONS = {
  region: "europe-west1",
  maxInstances: 5,
  enforceAppCheck: true,
};
const BOT_OPTIONS = { ...OPTIONS, secrets: [openAiKey] };

const isText = (value, max = Infinity) =>
  typeof value === "string" && value.trim().length > 0 && value.length <= max;

// Only the server may write here: in "users" everybody could set their own limit back.
// It is deleted together with the account: account.js
const usageOf = (uid) => getDatabase().ref(`botUsage/${uid}`);
// The app reads it after a sign-in and never writes it: UserApiModel.kt
const totalOf = (uid) => getDatabase().ref(`users/${uid}/botTotalCount`);

// Counts the answer before the paid request, so parallel requests cannot pass the limit
async function takeAnswer(uid, isPremium) {
  const day = new Date().toLocaleDateString("sv-SE", { timeZone: "Europe/Kyiv" });
  const { committed } = await usageOf(uid).transaction((usage) => {
    const count = usage?.day === day ? usage.count : 0;
    if (count >= (isPremium ? PREMIUM_LIMIT : FREE_LIMIT)) return undefined;
    return { day, count: count + 1 };
  });
  if (committed) await totalOf(uid).set(ServerValue.increment(1));
  return committed;
}

// A record deleted in the meantime must not appear again
const returnAnswer = (uid) => Promise.all([
  usageOf(uid).transaction((usage) => usage && { ...usage, count: usage.count - 1 }),
  totalOf(uid).transaction((total) => total && total - 1),
]);

exports.askCat = onCall(
  { ...BOT_OPTIONS, timeoutSeconds: 90 },
  async ({ auth, data }) => {
    if (!auth) throw new HttpsError("unauthenticated", "Потрібно увійти в акаунт");

    const { question, history, isPremium } = data ?? {};
    const isLesson = data?.isLesson === true;
    if (!isText(question, isLesson ? MAX_LONG_QUESTION : MAX_QUESTION)) {
      throw new HttpsError("invalid-argument", "Запитання порожнє або надто довге");
    }
    if (!(await takeAnswer(auth.uid, isPremium === true))) {
      throw new HttpsError("resource-exhausted", "Ліміт запитань на сьогодні вичерпано");
    }

    const validHistory = (Array.isArray(history) ? history.slice(-MAX_HISTORY) : [])
      .filter((item) => isText(item?.question) && isText(item?.answer))
      .map((item) => ({
        question: item.question.slice(0, MAX_HISTORY_TEXT),
        answer: item.answer.slice(0, MAX_HISTORY_TEXT),
      }));
    try {
      const answer = await getAnswer(openAiKey.value(), question, validHistory, isLesson);
      return { answer };
    } catch (error) {
      logger.error(error.message);
      await returnAnswer(auth.uid);
      throw new HttpsError("unavailable", "Сервіс тимчасово недоступний");
    }
  },
);

// Explains the wrong answers of a finished test or lesson
exports.explainMistakes = onCall(
  { ...BOT_OPTIONS, timeoutSeconds: 120 },
  async ({ auth, data }) => {
    if (!auth) throw new HttpsError("unauthenticated", "Потрібно увійти в акаунт");

    const mistakes = Array.isArray(data?.mistakes) ? data.mistakes : [];
    const isValid = mistakes.length > 0 && mistakes.length <= MAX_MISTAKES && mistakes.every(
      (item) => isText(item?.task) && isText(item?.picked) && isText(item?.correct),
    );
    if (!isValid) throw new HttpsError("invalid-argument", "Немає помилок для розбору");
    if (!(await takeAnswer(auth.uid, data.isPremium === true))) {
      throw new HttpsError("resource-exhausted", "Ліміт запитань на сьогодні вичерпано");
    }

    try {
      const cut = (text) => text.slice(0, MAX_MISTAKE_TEXT);
      const cutMistakes = mistakes.map(({ task, options, picked, correct }) => ({
        task: cut(task),
        options: (Array.isArray(options) ? options : []).filter((it) => isText(it)).slice(0, MAX_OPTIONS).map(cut),
        picked: cut(picked),
        correct: cut(correct),
      }));
      const lesson = isText(data.lesson) ? data.lesson.slice(0, MAX_LESSON_TEXT) : undefined;
      return await getReview(openAiKey.value(), cutMistakes, lesson);
    } catch (error) {
      logger.error(error.message);
      await returnAnswer(auth.uid);
      throw new HttpsError("unavailable", "Сервіс тимчасово недоступний");
    }
  },
);

// The app reads "top" and not the profiles of other people: TopServiceImpl.kt
exports.refreshTop = onSchedule(
  { schedule: "0 * * * *", region: OPTIONS.region, maxInstances: 1, memory: "512MiB", timeoutSeconds: 120 },
  async () => logger.info(`Players in the top: ${await refreshTop()}`),
);

// The people next to the user, for the sheets about the ranking. The numbers of the phone are newer than those
// in the database, it sends them only at the start of the app
exports.getNeighbours = onCall(OPTIONS, async ({ auth, data }) => {
  if (!auth) throw new HttpsError("unauthenticated", "Потрібно увійти в акаунт");

  const { stars, score } = data ?? {};
  if (!isPossible("starsCount", stars) || !isPossible("score", score)) {
    throw new HttpsError("invalid-argument", "Неправильні числа");
  }
  const [byStars, byTests] = await Promise.all([getNeighbours("starsCount", stars), getNeighbours("score", score)]);
  return { stars: byStars, tests: byTests };
});

exports.deleteAccount = onCall(
  { ...OPTIONS, timeoutSeconds: 120 },
  async ({ auth }) => {
    if (!auth) throw new HttpsError("unauthenticated", "Потрібно увійти в акаунт");

    // A guest cannot sign in to the same account again, there is nothing to ask for
    const isGuest = auth.token.firebase?.sign_in_provider === "anonymous";
    if (!isGuest && Date.now() / 1000 - auth.token.auth_time > MAX_SIGN_IN_AGE) {
      throw new HttpsError("failed-precondition", "Увійди ще раз, щоб підтвердити видалення");
    }

    try {
      await deleteAccount(auth.uid);
    } catch (error) {
      logger.error(error.message);
      throw new HttpsError("unavailable", "Не вдалося видалити акаунт");
    }
  },
);

// The account is gone, whoever deleted it: the app or the owner in the Firebase console after a letter.
// It also clears what another phone of the user has saved between the two steps of deleteAccount
exports.cleanDeletedAccount = onUserDeleted(
  { region: OPTIONS.region, maxInstances: 1, retry: true },
  async ({ data, time }) => {
    if (Date.now() - Date.parse(time) > MAX_CLEANING_AGE) {
      logger.error(`Data of a deleted account is still there, delete it by hand: ${data.uid}`);
      return;
    }
    await deleteUserData(data.uid);
  },
);
