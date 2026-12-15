const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_teacher_1";
const BOB_UID = "bob_teacher_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write profiles or levels", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("levels").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أستاذ زائر",
      unlockedLevel: 1,
      totalScore: 0,
      totalStars: 0,
      levelsCompleted: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Owner can create and partially update PlayerProfile; immutable & ghost fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "الأستاذ أحمد",
      unlockedLevel: 1,
      totalScore: 0,
      totalStars: 0,
      levelsCompleted: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update matching Kotlin repository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      unlockedLevel: 2,
      totalScore: 340,
      totalStars: 3,
      levelsCompleted: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalScore: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can create, update, and list LevelProgress; @DocumentId id field & invalid bounds rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Valid create matching Kotlin LevelProgressRepository
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .set({
        userId: ALICE_UID,
        levelNumber: 1,
        stars: 2,
        bestScore: 250,
        bestTimeLeftSec: 22,
        attempts: 1,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Valid list query on user-scoped subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("levels").get()
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .update({
        stars: 3,
        bestScore: 380,
        bestTimeLeftSec: 34,
        attempts: 2,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject immutable levelNumber modification
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .update({
        levelNumber: 20,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Reject @DocumentId 'id' inside document body
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_2")
      .set({
        id: "level_2",
        userId: ALICE_UID,
        levelNumber: 2,
        stars: 3,
        bestScore: 300,
        bestTimeLeftSec: 30,
        attempts: 1,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject out-of-range levelNumber (> 20) or stars (> 3)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_21")
      .set({
        userId: ALICE_UID,
        levelNumber: 21,
        stars: 4,
        bestScore: 300,
        bestTimeLeftSec: 30,
        attempts: 1,
        createdAt: created,
        updatedAt: created,
      })
  );
});

test("Cross-user isolation: Alice cannot read or write Bob's profile or levels", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const past = new Date(Date.now() - 10000);
    await context.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "الأستاذ خالد",
      unlockedLevel: 5,
      totalScore: 1400,
      totalStars: 12,
      levelsCompleted: 4,
      createdAt: past,
      updatedAt: past,
    });
    await context
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("levels")
      .doc("level_1")
      .set({
        userId: BOB_UID,
        levelNumber: 1,
        stars: 3,
        bestScore: 350,
        bestTimeLeftSec: 30,
        attempts: 1,
        createdAt: past,
        updatedAt: past,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("levels").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      unlockedLevel: 20,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("levels")
      .doc("level_1")
      .update({
        stars: 1,
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});
