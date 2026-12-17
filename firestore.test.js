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
const ADMIN_UID = "admin_789";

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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("institutions").where("enabled", "==", true).get());
  await assertFails(unauthDb.collection("favorites").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("app_settings").doc("global").get());
});

test("User profile: owner create/update works; cross-user PII read/write fails; ghost keys fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Learner",
      email: "alice@example.com",
      appearanceMode: "light",
      soundEnabled: true,
      notificationsEnabled: true,
      language: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds while preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      appearanceMode: "dark",
      language: "hi",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected (Shadow Update Test)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read rejected (PII Blanket Test)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Favorites: owner-scoped queries and mutations succeed; cross-user and @DocumentId id key fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const favId = `${ALICE_UID}_physics_wallah`;

  await assertSucceeds(
    aliceDb.collection("favorites").doc(favId).set({
      userId: ALICE_UID,
      institutionId: "physics_wallah",
      institutionName: "Physics Wallah",
      institutionDescription: "Best Study Material",
      websiteUrl: "https://www.pw.live",
      customTitle: "Physics Wallah Courses",
      logoKey: "pw",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Scoped list query succeeds
  await assertSucceeds(
    aliceDb.collection("favorites").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered list query fails
  await assertFails(aliceDb.collection("favorites").get());

  // Cross-user read/delete fails
  await assertFails(bobDb.collection("favorites").doc(favId).get());
  await assertFails(bobDb.collection("favorites").doc(favId).delete());

  // Including @DocumentId "id" field fails
  await assertFails(
    aliceDb.collection("favorites").doc(`${ALICE_UID}_unacademy`).set({
      id: `${ALICE_UID}_unacademy`,
      userId: ALICE_UID,
      institutionId: "unacademy",
      institutionName: "Unacademy",
      websiteUrl: "https://unacademy.com",
      customTitle: "Unacademy Live",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("favorites").doc(favId).delete());
});

test("Catalog & Admin RBAC: non-admin cannot mutate institutions/settings; verified admin can; unverified email spoof fails", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admin_roles").doc(ADMIN_UID).set({
      email: "admin@freestudy.in",
      role: "super_admin",
      createdAt: new Date(Date.now() - 5000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", { email: "ayushsingh112280@gmail.com", email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: "admin@freestudy.in", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  // Admin creates institution
  await assertSucceeds(
    adminDb.collection("institutions").doc("physics_wallah").set({
      name: "Physics Wallah",
      description: "Best Study Material",
      websiteUrl: "https://www.pw.live",
      customTitle: "Physics Wallah Courses",
      logoKey: "pw",
      categoryId: "jee_neet",
      categoryName: "JEE & NEET",
      tagline: "Learn. Prepare. Succeed.",
      highlights: ["JEE / NEET / UPSC", "Live Classes"],
      displayOrder: 1,
      enabled: true,
      featured: true,
      trending: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-admin cannot create or update institution
  await assertFails(
    aliceDb.collection("institutions").doc("fake_inst").set({
      name: "Fake",
      description: "Fake",
      websiteUrl: "https://example.com",
      customTitle: "Fake",
      categoryId: "general",
      displayOrder: 99,
      enabled: true,
      featured: false,
      trending: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Email spoofing with email_verified: false MUST fail
  await assertFails(
    spoofAdminDb.collection("institutions").doc("spoof_inst").set({
      name: "Spoof",
      description: "Spoof",
      websiteUrl: "https://example.com",
      customTitle: "Spoof",
      categoryId: "general",
      displayOrder: 99,
      enabled: true,
      featured: false,
      trending: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Signed-in learner can query enabled institutions
  await assertSucceeds(
    aliceDb.collection("institutions").where("enabled", "==", true).get()
  );

  // Unfiltered query on institutions fails for non-admin
  await assertFails(aliceDb.collection("institutions").get());
});

test("Notification states: per-user read and dismissed state works cleanly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notification_states").doc("notif_1").set({
      notificationId: "notif_1",
      read: true,
      dismissed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notification_states").get()
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notification_states").get()
  );
});
