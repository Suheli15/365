const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

function validSettings(uid, now = new Date(Date.now() - 1000)) {
  return {
    userId: uid,
    backupEnabled: true,
    reminderEnabled: false,
    reminderHour: 21,
    reminderMinute: 0,
    themeMode: "light",
    createdAt: now,
    updatedAt: now,
  };
}

function validEntry(uid, number, now = new Date(Date.now() - 1000), batchId) {
  const payload = {
    userId: uid,
    number,
    amount: number,
    cutDateDhaka: "2026-12-30",
    cutMonthDhaka: "2026-12",
    cutTimeLabel: "30 ডিসেম্বর 2026, 09:15 PM",
    createdAt: now,
    updatedAt: now,
  };
  if (batchId !== undefined) {
    payload.batchId = batchId;
  }
  return payload;
}

test("Unauthenticated users cannot read or write settings or entries", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validSettings(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("entries").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("entries")
      .doc("20")
      .set(validEntry(ALICE_UID, 20))
  );
});

test("Owner can create, read, and partially update settings; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validSettings(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themeMode: "dark",
      reminderEnabled: true,
      reminderHour: 20,
      reminderMinute: 30,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject createdAt mutation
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

  // Reject invalid theme enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themeMode: "neon",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user access
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      themeMode: "dark",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can create, list, and delete savings entries; duplicate ID mismatch and update blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const entriesRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("entries");

  // List empty subcollection succeeds
  await assertSucceeds(entriesRef.get());

  // Valid single cut (number 20)
  await assertSucceeds(entriesRef.doc("20").set(validEntry(ALICE_UID, 20)));

  // Valid combo cut with batchId (number 299)
  await assertSucceeds(
    entriesRef.doc("299").set(validEntry(ALICE_UID, 299, new Date(Date.now() - 1000), "batch_abc123"))
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    entriesRef.doc("50").set({
      id: "50",
      ...validEntry(ALICE_UID, 50),
    })
  );

  // Reject mismatched document ID vs number
  await assertFails(entriesRef.doc("99").set(validEntry(ALICE_UID, 100)));

  // Reject amount != number
  await assertFails(
    entriesRef.doc("30").set({
      ...validEntry(ALICE_UID, 30),
      amount: 31,
    })
  );

  // Reject out-of-range numbers
  await assertFails(entriesRef.doc("0").set(validEntry(ALICE_UID, 0)));
  await assertFails(entriesRef.doc("366").set(validEntry(ALICE_UID, 366)));

  // Reject future timestamp
  await assertFails(
    entriesRef.doc("15").set(validEntry(ALICE_UID, 15, new Date(Date.now() + 60000)))
  );

  // Reject updates (entries are immutable; delete to undo)
  await assertFails(
    entriesRef.doc("20").update({
      cutTimeLabel: "tampered",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write/delete blocked
  const bobAliceEntries = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("entries");
  await assertFails(bobAliceEntries.get());
  await assertFails(bobAliceEntries.doc("20").get());
  await assertFails(bobAliceEntries.doc("20").delete());

  // Owner delete (undo / restore number) succeeds
  await assertSucceeds(entriesRef.doc("20").delete());
});
