const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

function buildValidProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Alex Chen",
    username: "alex_chen",
    email: "alex@example.com",
    phone: "+1-555-0199",
    bio: "Owner of UPIRN verified devices",
    locationCity: "San Francisco",
    accountStatus: "Active (Verified Owner)",
    personalizedRecommendations: true,
    analyticsConsent: false,
    marketingConsent: false,
    thirdPartySharingConsent: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function buildValidProduct(uid, ts) {
  return {
    userId: uid,
    productUid: "UPIRN-2026-A89X4",
    identifierType: "SERIAL_NUMBER",
    identifierValue: "G6TX98L04K",
    registrationNumber: "REG-99120",
    name: "Apple iPhone 15 Pro",
    brand: "Apple",
    category: "ELECTRONICS",
    model: "A2848 (256GB)",
    description: "Titanium finish daily phone",
    purchasePrice: 1099.0,
    currency: "USD",
    purchaseDate: "2026-10-01",
    retailer: "Apple Store",
    warrantyProvider: "AppleCare+",
    warrantyStartDate: "2026-10-01",
    warrantyExpiryDate: "2028-10-01",
    warrantyStatus: "ACTIVE",
    warrantyVerified: true,
    lostReported: false,
    recoveryStatus: "Protected",
    verificationStatus: "USER_PROVIDED",
    documents: [
      {
        id: "doc_1",
        name: "Invoice.pdf",
        type: "INVOICE",
        uploadDate: "2026-10-01",
        sizeBytes: 120000,
        isPrivate: true,
      },
    ],
    maintenanceHistory: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user: cannot read or write profiles, products, or privacy requests", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("products").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_1").set(buildValidProduct(ALICE_UID, ts))
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("privacyRequests").get());
});

test("User Profile: owner can create, read, and update profile & preferences; cross-user PII access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Alice creates her profile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, ts)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Bob cannot read or modify Alice's profile (strict PII isolation)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").get());

  // Alice updates profile fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alex M. Chen",
      bio: "Updated bio",
      locationCity: "Seattle",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice updates privacy preferences
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      analyticsConsent: true,
      thirdPartySharingConsent: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification or Ghost Field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set(buildValidProfile(BOB_UID, new Date(Date.now() + 60000)))
  );
});

test("Products Subcollection: owner CRUD and partial updates succeed; cross-user and @DocumentId id-field writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Owner creates product without 'id' field
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_1").set(buildValidProduct(ALICE_UID, ts))
  );

  // Reject product containing redundant 'id' field
  const badPayload = { ...buildValidProduct(ALICE_UID, ts), id: "prod_bad" };
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_bad").set(badPayload)
  );

  // Owner lists products
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("products").get());

  // Partial update: toggle recovery lost status
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_1").update({
      lostReported: true,
      recoveryStatus: "Active Search / Recovery Mode",
      reportedAt: "2026-12-08",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update: add maintenance record
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_1").update({
      maintenanceHistory: [
        {
          id: "maint_1",
          productId: "prod_1",
          title: "Screen Check",
          description: "Passed",
          date: "2026-12-08",
          serviceProvider: "Apple Store",
          cost: 0.0,
          notes: "",
          isUserEntered: true,
        },
      ],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable productUid tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_1").update({
      productUid: "UPIRN-TAMPERED",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Bob cannot list, get, update, or delete Alice's products
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("products").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_1").delete());

  // Alice can delete her own product
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("products").doc("prod_1").delete());
});

test("Privacy Requests Subcollection: owner can create and list SUBMITTED requests; tampering denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("privacyRequests").doc("req_1").set({
      userId: ALICE_UID,
      requestCode: "REQ-ABC123",
      type: "EXPORT",
      description: "Export my product data",
      status: "SUBMITTED",
      submittedAt: "2026-12-08",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cannot create a request already marked COMPLETED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("privacyRequests").doc("req_2").set({
      userId: ALICE_UID,
      requestCode: "REQ-CHEAT",
      type: "EXPORT",
      description: "Cheated status",
      status: "COMPLETED",
      submittedAt: "2026-12-08",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("privacyRequests").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("privacyRequests").get());
});
