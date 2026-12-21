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
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Karan Singh",
    driverAvatar: "boy",
    coins: 2500,
    totalKm: 120,
    passengersServed: 42,
    selectedVehicleId: "bus_surya",
    selectedHorn: "AIR_HORN",
    lightsEnabled: ["headlights", "roof_bar", "side_garland"],
    decorEnabled: ["marigold", "karan_livery"],
    unlockedVehicleIds: ["bus_surya", "car_karan"],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validConvoy(hostUid, ts, members = [hostUid]) {
  return {
    hostUid,
    hostName: "Karan Singh",
    roomCode: "IND405",
    routeCode: "HP",
    weatherMode: "AUTO",
    timeMode: "AUTO",
    status: "open",
    memberUids: members,
    maxPlayers: 6,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPosition(playerId, members, ts) {
  return {
    playerId,
    displayName: "Karan Singh",
    driverAvatar: "boy",
    vehicleId: "bus_surya",
    routeCode: "HP",
    distanceMeters: 450.5,
    lanePosition: 0.0,
    speedKmh: 72.0,
    honking: false,
    lightsOn: true,
    memberUids: members,
    updatedAt: ts,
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

test("Unauthenticated users cannot access profiles, convoys, or positions", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, past))
  );
  await assertFails(
    unauth.collection("convoys").where("status", "==", "open").get()
  );
  await assertFails(
    unauth.collection("convoys").doc("c1").set(validConvoy(ALICE_UID, past))
  );
});

test("User profile: owner create, partial update, cross-user denial, shadow field rejection", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, past))
  );

  // Partial update preserving createdAt & userId
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      coins: 3100,
      driverAvatar: "girl",
      updatedAt: now,
    })
  );

  // Cross-user read/write denied
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({ coins: 0, updatedAt: now })
  );

  // Immutable createdAt violation rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: now,
      updatedAt: now,
    })
  );

  // Ghost field & @DocumentId injection rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: now,
    })
  );
  await assertFails(
    bob.collection("users").doc(BOB_UID).set({
      ...validProfile(BOB_UID, past),
      id: BOB_UID,
    })
  );

  // Future timestamp rejected
  await assertFails(
    bob.collection("users").doc(BOB_UID).set(
      validProfile(BOB_UID, new Date(Date.now() + 120000))
    )
  );
});

test("Convoys: open list query alignment, host controls, valid join/leave, hijack prevention", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("convoys").doc("convoy_1").set(validConvoy(ALICE_UID, past))
  );

  // Filtered query succeeds, unfiltered fails
  await assertSucceeds(
    bob.collection("convoys").where("status", "==", "open").get()
  );
  await assertFails(bob.collection("convoys").get());

  // Bob can join by adding only himself
  await assertSucceeds(
    bob.collection("convoys").doc("convoy_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: now,
    })
  );

  // Bob cannot close convoy or kick Alice
  await assertFails(
    bob.collection("convoys").doc("convoy_1").update({
      status: "closed",
      updatedAt: now,
    })
  );
  await assertFails(
    bob.collection("convoys").doc("convoy_1").update({
      memberUids: [BOB_UID],
      updatedAt: now,
    })
  );

  // Charlie cannot modify convoy weather
  await assertFails(
    charlie.collection("convoys").doc("convoy_1").update({
      weatherMode: "SNOW",
      updatedAt: now,
    })
  );

  // Host can update weather & close convoy; subsequent updates locked
  await assertSucceeds(
    alice.collection("convoys").doc("convoy_1").update({
      weatherMode: "RAIN",
      timeMode: "NIGHT",
      status: "closed",
      updatedAt: now,
    })
  );
  await assertFails(
    charlie.collection("convoys").doc("convoy_1").update({
      memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID],
      updatedAt: now,
    })
  );
});

test("Positions: member-only writes, array-contains query alignment, non-member denial", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const now = new Date(Date.now() - 1000);
  const members = [ALICE_UID, BOB_UID];

  await assertSucceeds(
    alice.collection("convoys").doc("c_live").set(validConvoy(ALICE_UID, past, members))
  );

  // Member writes own position
  await assertSucceeds(
    alice
      .collection("convoys")
      .doc("c_live")
      .collection("positions")
      .doc(ALICE_UID)
      .set(validPosition(ALICE_UID, members, past))
  );

  // Non-member cannot write position
  await assertFails(
    charlie
      .collection("convoys")
      .doc("c_live")
      .collection("positions")
      .doc(CHARLIE_UID)
      .set(validPosition(CHARLIE_UID, [...members, CHARLIE_UID], past))
  );

  // Member updates own position
  await assertSucceeds(
    alice
      .collection("convoys")
      .doc("c_live")
      .collection("positions")
      .doc(ALICE_UID)
      .update({
        distanceMeters: 620.0,
        speedKmh: 84.0,
        honking: true,
        updatedAt: now,
      })
  );

  // Bob cannot overwrite Alice's position
  await assertFails(
    bob
      .collection("convoys")
      .doc("c_live")
      .collection("positions")
      .doc(ALICE_UID)
      .update({
        speedKmh: 10.0,
        updatedAt: now,
      })
  );

  // Query aligned with rule: array-contains memberUids
  await assertSucceeds(
    bob
      .collection("convoys")
      .doc("c_live")
      .collection("positions")
      .where("memberUids", "array-contains", BOB_UID)
      .get()
  );
  // Unfiltered query denied
  await assertFails(
    bob.collection("convoys").doc("c_live").collection("positions").get()
  );
});
