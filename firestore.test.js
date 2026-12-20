const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_uid_123";
const BOB = "bob_uid_456";
const CHARLIE = "charlie_uid_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProgress(uid, now) {
  return {
    userId: uid,
    displayName: "Player One",
    wallet: 5.5,
    level: 2,
    task: 3,
    best: 4,
    better: 2,
    bad: 0,
    betterPending: 0,
    selectedFamilyIndex: 1,
    selectedGender: "Male",
    rank: "Normal",
    inventory: ["Basic Cloth"],
    equippedItems: ["Basic Cloth"],
    rewardedMissions: ["L1_M1"],
    purchaseHistory: [],
    activeFace: "Natural",
    activeCloth: "Basic Cloth",
    activeVoicePack: "Default",
    createdAt: now,
    updatedAt: now,
  };
}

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE).get());
  await assertFails(db.collection("players").where("online", "==", true).get());
  await assertFails(db.collection("friend_requests").where("memberUids", "array-contains", ALICE).get());
  await assertFails(db.collection("messages").where("memberUids", "array-contains", ALICE).get());
  await assertFails(db.collection("rooms").where("status", "==", "lobby").get());
});

test("User progress: owner CRUD works; cross-user & ghost fields denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE).set(validUserProgress(ALICE, now)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      wallet: 6.5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE).get());
  await assertFails(bobDb.collection("users").doc(ALICE).update({ wallet: 99 }));

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Ghost @DocumentId `id` field denied on create
  await assertFails(
    bobDb.collection("users").doc(BOB).set({
      ...validUserProgress(BOB, now),
      id: BOB,
    })
  );
});

test("Wallet transactions: append-only for owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("transactions").doc("tx_1").set({
      userId: ALICE,
      label: "BEST L1_M1",
      prevBalance: 0,
      delta: 1,
      newBalance: 1,
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).collection("transactions").get());
  await assertFails(bobDb.collection("users").doc(ALICE).collection("transactions").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("transactions").doc("tx_1").update({ delta: 9 })
  );
});

test("Players directory: owner writes, filtered online query succeeds, unfiltered fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE).set({
      userId: ALICE,
      name: "Alice",
      rank: "GARNET",
      gender: "Female",
      level: 6,
      online: true,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("players").where("online", "==", true).get());
  await assertFails(bobDb.collection("players").get());
  await assertFails(bobDb.collection("players").doc(ALICE).update({ rank: "AMETHY" }));
});

test("Friend requests & direct messages: member isolation enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("friend_requests").doc("req_1").set({
      fromUid: ALICE,
      toUid: BOB,
      fromName: "Alice",
      toName: "Bob",
      status: "pending",
      memberUids: [ALICE, BOB],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("friend_requests").where("memberUids", "array-contains", BOB).get()
  );
  await assertSucceeds(
    bobDb.collection("friend_requests").doc("req_1").update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(charlieDb.collection("friend_requests").doc("req_1").get());
  await assertFails(charlieDb.collection("friend_requests").get());

  // Messages
  await assertSucceeds(
    aliceDb.collection("messages").doc("msg_1").set({
      senderId: ALICE,
      recipientId: BOB,
      senderName: "Alice",
      text: "Aao khelein!",
      memberUids: [ALICE, BOB],
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("messages").where("memberUids", "array-contains", BOB).get()
  );
  await assertFails(charlieDb.collection("messages").doc("msg_1").get());
  await assertFails(
    charlieDb.collection("messages").doc("msg_2").set({
      senderId: ALICE, // spoofed sender
      recipientId: BOB,
      senderName: "Alice",
      text: "Spoof",
      memberUids: [ALICE, BOB],
      createdAt: now,
    })
  );
});

test("Squad rooms: lobby list, join up to 4, and ready updates work", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_1").set({
      hostUid: ALICE,
      roomName: "Karma Squad",
      status: "lobby",
      memberUids: [ALICE],
      memberNames: ["Alice"],
      readyUids: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("rooms").where("status", "==", "lobby").get());
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_1").update({
      memberUids: [ALICE, BOB],
      memberNames: ["Alice", "Bob"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_1").update({
      readyUids: [BOB],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("rooms").doc("room_1").delete());
  await assertSucceeds(aliceDb.collection("rooms").doc("room_1").delete());
});
