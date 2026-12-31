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
const ADMIN_EMAIL = "meraallah407@gmail.com";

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

test("Unauthenticated users cannot read or write profiles, cart, orders, or products", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("products").where("active", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("orders").where("userId", "==", ALICE_UID).get());
});

test("User profile isolation and role escalation protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Khan",
      email: "alice@example.com",
      preferredLanguage: "en",
      role: "customer",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject self-assigned admin role
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      preferredLanguage: "en",
      role: "admin",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject cross-user read and role mutation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ role: "admin", updatedAt: new Date(Date.now() - 1000) }));

  // Allow profile update by owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice S. Khan",
      preferredLanguage: "ur",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cart, wishlist, and saved designs enforce owner subcollection isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("item_1").set({
      productId: "prod_sherwani_01",
      name: "Royal Sherwani",
      category: "Men's Clothing",
      unitPrice: 28500,
      discountPercent: 15,
      quantity: 1,
      selectedColor: "Emerald",
      selectedSize: "M",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("designs").doc("design_1").set({
      title: "Zara Birthday Card",
      designType: "BIRTHDAY",
      category: "Birthday Wishes",
      language: "en",
      senderName: "Ali",
      receiverName: "Zara",
      messageText: "Wishing you golden moments ahead!",
      templateStyle: "MIDNIGHT_GOLD",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("designs").get());
});

test("Orders enforce user isolation, PLACED initial status, and owner cancel rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_101").set({
      userId: ALICE_UID,
      customerName: "Alice Khan",
      customerPhone: "+923001234567",
      shippingAddress: "14 Gulberg III, Lahore",
      paymentMethod: "COD",
      itemSummary: "Royal Sherwani x1",
      itemCount: 1,
      subtotal: 28500,
      discountTotal: 4275,
      shippingFee: 250,
      totalAmount: 24475,
      status: "PLACED",
      trackingCode: "SHZ-101001",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Query aligned with repository
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("orders").doc("ord_101").get());
  await assertFails(aliceDb.collection("orders").get()); // unfiltered list denied

  // Alice cannot jump order to DELIVERED
  await assertFails(
    aliceDb.collection("orders").doc("ord_101").update({
      status: "DELIVERED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can update status
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_101").update({
      status: "SHIPPED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Products require admin to write and active==true query to list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  const product = {
    name: "Gold Aviator Sunglasses",
    description: "Polarized UV400 brushed gold frames.",
    category: "Sunglasses",
    price: 9500,
    discountPercent: 20,
    colors: ["Gold", "Obsidian"],
    sizes: ["Standard"],
    tryOnSupported: true,
    tryOnCategory: "SUNGLASSES",
    featured: true,
    trending: true,
    newArrival: true,
    deliveryInfo: "Express 2-4 business days",
    rating: 4.8,
    reviewCount: 42,
    stock: 25,
    active: true,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(aliceDb.collection("products").doc("prod_1").set(product));
  await assertFails(spoofAdminDb.collection("products").doc("prod_1").set(product));
  await assertSucceeds(adminDb.collection("products").doc("prod_1").set(product));
  await assertSucceeds(aliceDb.collection("products").where("active", "==", true).get());
  await assertFails(aliceDb.collection("products").get());
});
