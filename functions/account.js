const { getAuth } = require("firebase-admin/auth");
const { getDatabase, ServerValue } = require("firebase-admin/database");

const keysOf = (snapshot) => Object.keys(snapshot.val() ?? {});

// Everything the app and the bot have saved about the user, in one write: all of it goes or nothing does.
// May be repeated: a deletion that failed halfway is simply started again
async function deleteUserData(uid) {
  const reports = getDatabase().ref("reports");
  const [aboutUser, byUser, byUserOnBot] = await Promise.all([
    reports.child("users").orderByChild("reportedUid").equalTo(uid).get(),
    reports.child("users").orderByChild("uid").equalTo(uid).get(),
    reports.child("bot").orderByChild("uid").equalTo(uid).get(),
  ]);

  const changes = {
    [`users/${uid}`]: null,
    [`top/${uid}`]: null,
    [`botUsage/${uid}`]: null,
    // The customer in RevenueCat (the uid, the name and the e-mail) is deleted there by hand,
    // the owner of the project removes the line afterwards
    [`deletedAccounts/${uid}`]: ServerValue.TIMESTAMP,
  };
  const aboutKeys = keysOf(aboutUser);
  aboutKeys.forEach((key) => { changes[`reports/users/${key}`] = null; });
  // The report on another player or on the cat is still to be checked, but nobody can tell who sent it
  keysOf(byUser).filter((key) => !aboutKeys.includes(key))
    .forEach((key) => { changes[`reports/users/${key}/uid`] = null; });
  keysOf(byUserOnBot).forEach((key) => { changes[`reports/bot/${key}/uid`] = null; });
  await getDatabase().ref().update(changes);
}

// The sign-in goes last: while it exists, the user can repeat a failed deletion
async function deleteAccount(uid) {
  await deleteUserData(uid);
  try {
    await getAuth().deleteUser(uid);
  } catch (error) {
    if (error.code !== "auth/user-not-found") throw error;
  }
}

module.exports = { deleteAccount, deleteUserData };
