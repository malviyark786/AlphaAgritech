const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const [HOST, PORT_STR] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const PORT = parseInt(PORT_STR || "8085", 10);

let testEnv;

function pastDate() {
  return new Date(Date.now() - 2000);
}

function futureDate() {
  return new Date(Date.now() + 60 * 60 * 1000);
}

function validFarmerProfile(uid) {
  return {
    userId: uid,
    farmerName: "Ramesh Kumar",
    mobileNumber: "9876543210",
    email: "ramesh@example.com",
    state: "Uttar Pradesh",
    district: "Lucknow",
    village: "Mohanlalganj",
    pinCode: "226301",
    preferredLanguage: "hi",
    landArea: 3.5,
    landUnit: "ACRE",
    cropPreferences: ["Wheat", "Mustard"],
    createdAt: pastDate(),
    updatedAt: pastDate(),
  };
}

function validCropGuide(authorUid, published = true) {
  return {
    categoryId: "cereals",
    cropNameEn: "Wheat",
    cropNameHi: "गेहूं",
    introductionEn: "Major rabi staple crop.",
    introductionHi: "प्रमुख रबी फसल।",
    climateEn: "Cool growing season.",
    climateHi: "ठंडा मौसम।",
    soilEn: "Well-drained loamy soil.",
    soilHi: "दोमट मिट्टी।",
    sowingSeasonEn: "Nov-Dec",
    sowingSeasonHi: "नवंबर-दिसंबर",
    seedRequirementEn: "40 kg/acre",
    seedRequirementHi: "40 किग्रा/एकड़",
    cultivationEn: "Line sowing at 20cm spacing.",
    cultivationHi: "20 सेमी दूरी पर बुवाई।",
    fertilizerEn: "50:25:15 NPK",
    fertilizerHi: "50:25:15 एनपीके",
    irrigationEn: "CRI stage at 21 days.",
    irrigationHi: "21 दिन पर सिंचाई।",
    pestDiseaseEn: "Monitor rust and aphids.",
    pestDiseaseHi: "रतुआ और माहू की निगरानी।",
    harvestingEn: "Harvest at golden maturity.",
    harvestingHi: "पकने पर कटाई।",
    storageEn: "Store below 12% moisture.",
    storageHi: "12% से कम नमी पर भंडारण।",
    estimatedExpenseEn: "Rs 16000 per acre",
    estimatedExpenseHi: "16000 रुपये प्रति एकड़",
    published,
    authorId: authorUid,
    createdAt: pastDate(),
    updatedAt: pastDate(),
  };
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: HOST,
      port: PORT,
      rules: fs.readFileSync("./firestore.rules", "utf8"),
    },
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

test("1. Unauthenticated access is denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("farmer_profiles").doc("farmerA").get());
  await assertFails(unauthDb.collection("crop_guides").where("published", "==", true).get());
  await assertFails(unauthDb.collection("government_schemes").where("active", "==", true).get());
  await assertFails(unauthDb.collection("users").doc("farmerA").collection("farm_plots").get());
  await assertFails(unauthDb.collection("complaints").get());
});

test("2. Farmer profile CRUD, strict owner isolation, and anti-update-gap checks", async () => {
  const farmerADb = testEnv.authenticatedContext("farmerA", {
    email: "farmerA@example.com",
    email_verified: true,
  }).firestore();

  const farmerBDb = testEnv.authenticatedContext("farmerB", {
    email: "farmerB@example.com",
    email_verified: true,
  }).firestore();

  // Farmer A creates own profile
  await assertSucceeds(
    farmerADb.collection("farmer_profiles").doc("farmerA").set(validFarmerProfile("farmerA"))
  );

  // Farmer A reads own profile
  await assertSucceeds(farmerADb.collection("farmer_profiles").doc("farmerA").get());

  // Farmer A updates own profile
  await assertSucceeds(
    farmerADb.collection("farmer_profiles").doc("farmerA").update({
      village: "Bakshi Ka Talab",
      updatedAt: pastDate(),
    })
  );

  // Shadow update with extra unknown field MUST fail
  await assertFails(
    farmerADb.collection("farmer_profiles").doc("farmerA").update({
      role: "super_admin",
      updatedAt: pastDate(),
    })
  );

  // Immutable createdAt mutation MUST fail
  await assertFails(
    farmerADb.collection("farmer_profiles").doc("farmerA").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: pastDate(),
    })
  );

  // Future timestamp MUST fail
  await assertFails(
    farmerADb.collection("farmer_profiles").doc("farmerA").update({
      village: "Future",
      updatedAt: futureDate(),
    })
  );

  // Farmer B cannot read, list, update, or delete Farmer A's profile
  await assertFails(farmerBDb.collection("farmer_profiles").doc("farmerA").get());
  await assertFails(farmerBDb.collection("farmer_profiles").get());
  await assertFails(
    farmerBDb.collection("farmer_profiles").doc("farmerA").update({
      farmerName: "Hijacked",
      updatedAt: pastDate(),
    })
  );
  await assertFails(farmerBDb.collection("farmer_profiles").doc("farmerA").delete());

  // Farmer A can delete own profile (account deletion)
  await assertSucceeds(farmerADb.collection("farmer_profiles").doc("farmerA").delete());
});

test("3. My Farm private records: owner allowed, cross-user denied, @DocumentId id field rejected", async () => {
  const farmerADb = testEnv.authenticatedContext("farmerA").firestore();
  const farmerBDb = testEnv.authenticatedContext("farmerB").firestore();

  const plotPayload = {
    plotName: "North Plot",
    landArea: 2.5,
    landUnit: "ACRE",
    cropName: "Wheat",
    sowingDate: "2026-11-10",
    expectedHarvestDate: "2027-04-05",
    harvestQuantityQtl: 45,
    sellingPricePerQtl: 2450,
    totalExpenses: 18000,
    estimatedIncome: 110250,
    createdAt: pastDate(),
    updatedAt: pastDate(),
  };

  // Create plot succeeds
  await assertSucceeds(
    farmerADb.collection("users").doc("farmerA").collection("farm_plots").doc("plot1").set(plotPayload)
  );

  // Including @DocumentId "id" in payload MUST fail
  await assertFails(
    farmerADb.collection("users").doc("farmerA").collection("farm_plots").doc("plot2").set({
      ...plotPayload,
      id: "plot2",
    })
  );

  // Create expense & increment plot totalExpenses (mirrors KisanRepository.addFarmExpense)
  await assertSucceeds(
    farmerADb.collection("users").doc("farmerA").collection("farm_expenses").doc("exp1").set({
      plotId: "plot1",
      plotName: "North Plot",
      category: "FERTILIZER",
      amountInr: 2500,
      dateText: "2026-11-25",
      note: "2 bags Urea",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    farmerADb.collection("users").doc("farmerA").collection("farm_plots").doc("plot1").update({
      totalExpenses: 20500,
      updatedAt: pastDate(),
    })
  );

  // Create farm activity & toggle completed
  await assertSucceeds(
    farmerADb.collection("users").doc("farmerA").collection("farm_activities").doc("act1").set({
      plotId: "plot1",
      plotName: "North Plot",
      activityType: "IRRIGATION",
      title: "CRI Stage Irrigation",
      dateText: "2026-12-01",
      completed: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    farmerADb.collection("users").doc("farmerA").collection("farm_activities").doc("act1").update({
      completed: true,
      updatedAt: pastDate(),
    })
  );

  // Save calculator result & bookmark article
  await assertSucceeds(
    farmerADb.collection("users").doc("farmerA").collection("saved_calculations").doc("calc1").set({
      calculatorType: "FERTILIZER",
      title: "NPK Plan",
      inputsSummary: "2 Acre, 50:25:15",
      resultSummary: "Urea 3.5 bags, DAP 2.1 bags",
      createdAt: pastDate(),
    })
  );
  await assertSucceeds(
    farmerADb.collection("users").doc("farmerA").collection("saved_articles").doc("wheat_rabi").set({
      guideId: "wheat_rabi",
      cropNameEn: "Wheat",
      cropNameHi: "गेहूं",
      categoryId: "cereals",
      savedAt: pastDate(),
    })
  );

  // Cross-user access by Farmer B MUST fail for all private subcollections
  await assertFails(farmerBDb.collection("users").doc("farmerA").collection("farm_plots").get());
  await assertFails(farmerBDb.collection("users").doc("farmerA").collection("farm_plots").doc("plot1").get());
  await assertFails(farmerBDb.collection("users").doc("farmerA").collection("farm_expenses").get());
  await assertFails(farmerBDb.collection("users").doc("farmerA").collection("farm_activities").get());
  await assertFails(farmerBDb.collection("users").doc("farmerA").collection("saved_calculations").get());
  await assertFails(farmerBDb.collection("users").doc("farmerA").collection("saved_articles").get());
});

test("4. Admin RBAC, email verification spoofing protection, and live article publishing", async () => {
  const superAdminDb = testEnv.authenticatedContext("adminUid", {
    email: "funinlife786@gmail.com",
    email_verified: true,
  }).firestore();

  const spoofedAdminDb = testEnv.authenticatedContext("spoofUid", {
    email: "funinlife786@gmail.com",
    email_verified: false,
  }).firestore();

  const farmerDb = testEnv.authenticatedContext("farmerA", {
    email: "farmer@example.com",
    email_verified: true,
  }).firestore();

  const cmDb = testEnv.authenticatedContext("cmUid", {
    email: "editor@kisanmitra.in",
    email_verified: true,
  }).firestore();

  // Unverified email spoofing MUST be denied admin writes
  await assertFails(
    spoofedAdminDb.collection("crop_guides").doc("wheat_rabi").set(validCropGuide("spoofUid", true))
  );

  // Regular farmer CANNOT create crop guides or admin_users
  await assertFails(
    farmerDb.collection("crop_guides").doc("wheat_rabi").set(validCropGuide("farmerA", true))
  );
  await assertFails(
    farmerDb.collection("admin_users").doc("farmerA").set({
      email: "farmer@example.com",
      displayName: "Self Promo",
      role: "super_admin",
      active: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Verified Super Admin creates published + draft crop guides
  await assertSucceeds(
    superAdminDb.collection("crop_guides").doc("wheat_rabi").set(validCropGuide("adminUid", true))
  );
  await assertSucceeds(
    superAdminDb.collection("crop_guides").doc("draft_crop").set(validCropGuide("adminUid", false))
  );

  // Farmer CAN query published crop guides, CANNOT read draft or run unfiltered list
  await assertSucceeds(farmerDb.collection("crop_guides").where("published", "==", true).get());
  await assertSucceeds(farmerDb.collection("crop_guides").doc("wheat_rabi").get());
  await assertFails(farmerDb.collection("crop_guides").doc("draft_crop").get());
  await assertFails(farmerDb.collection("crop_guides").get());

  // Super Admin assigns a Content Manager
  await assertSucceeds(
    superAdminDb.collection("admin_users").doc("cmUid").set({
      email: "editor@kisanmitra.in",
      displayName: "Agri Content Editor",
      role: "content_manager",
      active: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Content Manager CAN publish the draft guide & list all guides, CANNOT edit admin_users
  await assertSucceeds(cmDb.collection("crop_guides").get());
  await assertSucceeds(
    cmDb.collection("crop_guides").doc("draft_crop").update({
      published: true,
      updatedAt: pastDate(),
    })
  );
  await assertFails(cmDb.collection("admin_users").get());

  // Super Admin writes immutable audit log; update & delete of audit_logs MUST fail
  await assertSucceeds(
    superAdminDb.collection("audit_logs").doc("log1").set({
      actorUid: "adminUid",
      actorEmail: "funinlife786@gmail.com",
      action: "CREATE_CROP_GUIDE",
      targetCollection: "crop_guides",
      targetId: "wheat_rabi",
      summary: "Published Wheat guide",
      createdAt: pastDate(),
    })
  );
  await assertFails(superAdminDb.collection("audit_logs").doc("log1").update({ summary: "Tampered" }));
  await assertFails(superAdminDb.collection("audit_logs").doc("log1").delete());
});

test("5. Marketplace, Equipment Listings, and Farmer Complaints rules", async () => {
  const farmerADb = testEnv.authenticatedContext("farmerA").firestore();
  const farmerBDb = testEnv.authenticatedContext("farmerB").firestore();
  const adminDb = testEnv.authenticatedContext("adminUid", {
    email: "funinlife786@gmail.com",
    email_verified: true,
  }).firestore();

  // Farmer A posts a crop listing without contactPhone (phone privacy)
  await assertSucceeds(
    farmerADb.collection("crop_listings").doc("crop1").set({
      ownerId: "farmerA",
      farmerName: "Ramesh Kumar",
      cropName: "Sharbati Wheat",
      quantityQtl: 30,
      expectedPricePerQtl: 2700,
      state: "Madhya Pradesh",
      district: "Sehore",
      village: "Ashta",
      status: "ACTIVE",
      active: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Farmer A posts an equipment listing without contactPhone
  await assertSucceeds(
    farmerADb.collection("equipment_listings").doc("eq1").set({
      ownerId: "farmerA",
      ownerName: "Ramesh Kumar",
      equipmentType: "TRACTOR",
      title: "Mahindra 575 DI Tractor",
      hourlyRateInr: 750,
      dailyRateInr: 5500,
      state: "Madhya Pradesh",
      district: "Sehore",
      availabilityStatus: "AVAILABLE",
      active: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Farmer B can view active listings, CANNOT modify/delete Farmer A's listings
  await assertSucceeds(farmerBDb.collection("crop_listings").where("active", "==", true).get());
  await assertSucceeds(farmerBDb.collection("equipment_listings").where("active", "==", true).get());
  await assertFails(
    farmerBDb.collection("crop_listings").doc("crop1").update({
      expectedPricePerQtl: 100,
      updatedAt: pastDate(),
    })
  );
  await assertFails(farmerBDb.collection("crop_listings").doc("crop1").delete());
  await assertFails(farmerBDb.collection("equipment_listings").doc("eq1").delete());

  // Farmer A (owner) CAN delete own crop & equipment listings after completing deal
  await assertSucceeds(farmerADb.collection("crop_listings").doc("crop1").delete());
  await assertSucceeds(farmerADb.collection("equipment_listings").doc("eq1").delete());

  // Farmer A submits a complaint (must start OPEN); Farmer B cannot read it; Admin can resolve it
  await assertSucceeds(
    farmerADb.collection("complaints").doc("comp1").set({
      userId: "farmerA",
      farmerName: "Ramesh Kumar",
      subject: "Mandi price update",
      message: "Please add Sehore mandi soybean rate.",
      status: "OPEN",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertFails(farmerBDb.collection("complaints").doc("comp1").get());
  await assertSucceeds(
    adminDb.collection("complaints").doc("comp1").update({
      status: "RESOLVED",
      adminNote: "Added Sehore mandi to reference catalog.",
      updatedAt: pastDate(),
    })
  );
});

test("6. Marketplace In-App Chat & Deal Finalization rules", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const sellerDb = testEnv.authenticatedContext("farmerA").firestore();
  const buyerDb = testEnv.authenticatedContext("farmerB").firestore();
  const outsiderDb = testEnv.authenticatedContext("farmerC").firestore();

  const chatId = "CROP_crop1_farmerB";
  const chatPayload = {
    listingId: "crop1",
    listingType: "CROP",
    listingTitle: "Sharbati Wheat",
    listingSummary: "30 Qtl • Rs 2700/Qtl • Sehore",
    sellerId: "farmerA",
    sellerName: "Ramesh Kumar",
    buyerId: "farmerB",
    buyerName: "Suresh Patel",
    participantIds: ["farmerB", "farmerA"],
    lastMessage: "",
    lastSenderId: "",
    dealStatus: "NEGOTIATING",
    createdAt: pastDate(),
    updatedAt: pastDate(),
  };

  // Unauthenticated access MUST fail
  await assertFails(unauthDb.collection("marketplace_chats").doc(chatId).get());
  await assertFails(unauthDb.collection("marketplace_chats").get());

  // Buyer can check non-existent deterministic chat before creating
  await assertSucceeds(buyerDb.collection("marketplace_chats").doc(chatId).get());

  // Self-chat (buyerId == sellerId) MUST fail
  await assertFails(
    sellerDb.collection("marketplace_chats").doc("CROP_crop1_farmerA").set({
      ...chatPayload,
      buyerId: "farmerA",
      buyerName: "Ramesh Kumar",
      participantIds: ["farmerA", "farmerA"],
    })
  );

  // Buyer creates chat with seller
  await assertSucceeds(buyerDb.collection("marketplace_chats").doc(chatId).set(chatPayload));

  // Buyer & seller can query their own chats via array-contains, outsider CANNOT read or query unfiltered
  await assertSucceeds(
    buyerDb.collection("marketplace_chats").where("participantIds", "array-contains", "farmerB").get()
  );
  await assertSucceeds(
    sellerDb.collection("marketplace_chats").where("participantIds", "array-contains", "farmerA").get()
  );
  await assertFails(outsiderDb.collection("marketplace_chats").doc(chatId).get());
  await assertFails(outsiderDb.collection("marketplace_chats").get());

  // Buyer sends a message and updates chat summary atomically via WriteBatch (mirrors KisanRepository.sendChatMessage)
  const msgBatch = buyerDb.batch();
  msgBatch.set(buyerDb.collection("marketplace_chats").doc(chatId).collection("messages").doc("msg1"), {
    senderId: "farmerB",
    senderName: "Suresh Patel",
    text: "Is 2650/qtl okay for 30 quintals?",
    messageType: "TEXT",
    participantIds: ["farmerB", "farmerA"],
    createdAt: pastDate(),
  });
  msgBatch.update(buyerDb.collection("marketplace_chats").doc(chatId), {
    lastMessage: "Is 2650/qtl okay for 30 quintals?",
    lastSenderId: "farmerB",
    updatedAt: pastDate(),
  });
  await assertSucceeds(msgBatch.commit());

  // Seller replies and finalizes deal atomically via WriteBatch (mirrors KisanRepository.updateChatDealStatus)
  await assertSucceeds(
    sellerDb
      .collection("marketplace_chats")
      .doc(chatId)
      .collection("messages")
      .where("participantIds", "array-contains", "farmerA")
      .limit(250)
      .get()
  );
  const finalizeBatch = sellerDb.batch();
  finalizeBatch.set(sellerDb.collection("marketplace_chats").doc(chatId).collection("messages").doc("msg2"), {
    senderId: "farmerA",
    senderName: "Ramesh Kumar",
    text: "Deal confirmed at 2650/qtl!",
    messageType: "DEAL_UPDATE",
    participantIds: ["farmerB", "farmerA"],
    createdAt: pastDate(),
  });
  finalizeBatch.update(sellerDb.collection("marketplace_chats").doc(chatId), {
    dealStatus: "DEAL_FINALIZED",
    lastMessage: "Deal confirmed at 2650/qtl!",
    lastSenderId: "farmerA",
    updatedAt: pastDate(),
  });
  await assertSucceeds(finalizeBatch.commit());

  // Outsider CANNOT send message (even if spoofing participantIds), read messages, or modify/delete chat
  await assertFails(
    outsiderDb.collection("marketplace_chats").doc(chatId).collection("messages").doc("msg3").set({
      senderId: "farmerC",
      senderName: "Intruder",
      text: "Hello",
      messageType: "TEXT",
      participantIds: ["farmerC", "farmerA"],
      createdAt: pastDate(),
    })
  );
  await assertFails(
    outsiderDb.collection("marketplace_chats").doc(chatId).collection("messages").doc("msg1").get()
  );
  await assertFails(
    outsiderDb.collection("marketplace_chats").doc(chatId).update({
      lastMessage: "Hijacked",
      updatedAt: pastDate(),
    })
  );
  await assertFails(outsiderDb.collection("marketplace_chats").doc(chatId).delete());

  // Messages are strictly immutable (update & delete denied even for sender)
  await assertFails(
    buyerDb.collection("marketplace_chats").doc(chatId).collection("messages").doc("msg1").update({
      text: "Edited",
    })
  );
  await assertFails(
    buyerDb.collection("marketplace_chats").doc(chatId).collection("messages").doc("msg1").delete()
  );
});

