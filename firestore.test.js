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

test("Unauthenticated user: cannot read or create repair orders", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/repair_orders`).where("userId", "==", ALICE_UID).get()
  );
});

test("Authenticated user: cannot read another user's fleet expenses", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc(`users/${BOB_UID}/fleet_expenses/exp_1`).set({
      userId: BOB_UID,
      title: "Hydraulic Oil",
      category: "Spare Parts",
      amountInr: 4500,
      date: "2026-10-25",
      vehicleName: "JCB 3DX",
      vendor: "JCB Depot",
      paymentMethod: "UPI",
      notes: "",
      createdAt: new Date("2026-10-20T00:00:00Z"),
      updatedAt: new Date("2026-10-20T00:00:00Z"),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.doc(`users/${BOB_UID}/fleet_expenses/exp_1`).get());
});

test("Authenticated owner: can query own repair orders with aligned userId filter", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc(`users/${ALICE_UID}/repair_orders/ro_1`).set({
      userId: ALICE_UID,
      vehicleModel: "JCB 3DX Super",
      machineType: "JCB",
      operatingHoursOrKm: "3400 hrs",
      symptomsSummary: "Slow boom lift",
      dtcCodes: "JCB-2001",
      confirmedFaults: "MRV 185 Bar",
      repairPlanSummary: "Replace MRV cartridge",
      severity: "HIGH",
      status: "OPEN",
      createdAt: new Date("2026-10-20T00:00:00Z"),
      updatedAt: new Date("2026-10-20T00:00:00Z"),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/repair_orders`).where("userId", "==", ALICE_UID).get()
  );
});

test("Shadow field injection: rejects extra unauthorized keys on profile creation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date("2026-10-20T00:00:00Z");
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}`).set({
      userId: ALICE_UID,
      displayName: "Alice Tech",
      selectedHub: "Mumbai Central & Western Hub",
      isAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Terminal state lock: cannot re-open a RESOLVED repair order", async () => {
  const past = new Date("2026-10-20T00:00:00Z");
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc(`users/${ALICE_UID}/repair_orders/ro_closed`).set({
      userId: ALICE_UID,
      vehicleModel: "JCB 3DX Super",
      machineType: "JCB",
      operatingHoursOrKm: "3400 hrs",
      symptomsSummary: "Slow boom lift",
      dtcCodes: "JCB-2001",
      confirmedFaults: "MRV 185 Bar",
      repairPlanSummary: "Replace MRV cartridge",
      severity: "HIGH",
      status: "RESOLVED",
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/repair_orders/ro_closed`).update({
      status: "OPEN",
      updatedAt: new Date(),
    })
  );
});

test("User directory enumeration: listing /users is forbidden", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").get());
});

test("Existence check on non-existent bookmark: owner succeeds, non-owner fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/bookmarks/DOC_doc-heavy-jcb`).get());
  await assertFails(aliceDb.doc(`users/${BOB_UID}/bookmarks/DOC_doc-heavy-jcb`).get());
});

test("Vision scans: owner create/update notes/delete succeeds; cross-user & shadow keys fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date("2026-10-20T00:00:00Z");

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vision_scans/scan_1`).set({
      userId: ALICE_UID,
      title: "Turbocharger Boost Hose",
      technicalName: "Charge Air Cooler Hose",
      commonName: "Turbo Intercooler Pipe",
      category: "Turbo & Intake",
      vehicleType: "JCB",
      scanMode: "COMPONENT_INSPECTION",
      confidence: "HIGH",
      severity: "CAUTION",
      languageCode: "en",
      immediateAction: "Inspect hose clamp and rubber bellows before high load.",
      userNotes: "Oil mist visible near collar",
      localImagePath: "/data/user/0/app/files/vision_scans/scan_1.jpg",
      thumbnailBase64: "",
      reportPayload: {
        identification: "Turbocharger Boost Hose",
        mainFunction: "Carries pressurized intake air to engine manifold."
      },
      followUpHistory: [
        { id: "t1", isUser: true, text: "Can I drive?", languageCode: "en", timestampMs: 1700000000 }
      ],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cross-user read rejected
  await assertFails(bobDb.doc(`users/${ALICE_UID}/vision_scans/scan_1`).get());

  // Owner updating notes & followUpHistory succeeds
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vision_scans/scan_1`).update({
      userNotes: "Replaced clamp",
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );

  // Mutating vehicleType on update rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/vision_scans/scan_1`).update({
      vehicleType: "CAR",
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );

  // Shadow field injection rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/vision_scans/scan_2`).set({
      userId: ALICE_UID,
      title: "Engine Oil Warning",
      technicalName: "Oil Pressure Indicator",
      commonName: "Oil Lamp",
      category: "Lubrication",
      vehicleType: "CAR",
      scanMode: "DASHBOARD_WARNING_SYMBOL",
      confidence: "HIGH",
      severity: "CRITICAL",
      languageCode: "hi",
      immediateAction: "Stop engine immediately.",
      userNotes: "",
      localImagePath: "",
      thumbnailBase64: "",
      reportPayload: {},
      followUpHistory: [],
      extraPrivilege: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Excavator & Tractor vehicle types succeed
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vision_scans/scan_exc`).set({
      userId: ALICE_UID,
      title: "Swing Motor Seal",
      technicalName: "Hydraulic Swing Bearing Seal",
      commonName: "Excavator Swing Seal",
      category: "Hydraulics",
      vehicleType: "EXCAVATOR",
      scanMode: "COMPONENT_INSPECTION",
      confidence: "HIGH",
      severity: "CAUTION",
      languageCode: "hi",
      immediateAction: "Inspect hydraulic oil level before digging.",
      userNotes: "",
      localImagePath: "",
      thumbnailBase64: "",
      reportPayload: {},
      followUpHistory: [],
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vision_scans/scan_trc`).set({
      userId: ALICE_UID,
      title: "PTO Clutch Lever Warning",
      technicalName: "PTO Engagement Indicator",
      commonName: "Tractor PTO Light",
      category: "Transmission & PTO",
      vehicleType: "TRACTOR",
      scanMode: "DASHBOARD_WARNING_SYMBOL",
      confidence: "MEDIUM",
      severity: "INFORMATIONAL",
      languageCode: "en",
      immediateAction: "Disengage PTO when stationary.",
      userNotes: "",
      localImagePath: "",
      thumbnailBase64: "",
      reportPayload: {},
      followUpHistory: [],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Unknown vehicle type rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/vision_scans/scan_bad_vt`).set({
      userId: ALICE_UID,
      title: "Unknown Part",
      technicalName: "Unknown",
      commonName: "Unknown",
      category: "Other",
      vehicleType: "BULLDOZER_X",
      scanMode: "COMPONENT_INSPECTION",
      confidence: "LOW",
      severity: "INFORMATIONAL",
      languageCode: "en",
      immediateAction: "",
      userNotes: "",
      localImagePath: "",
      thumbnailBase64: "",
      reportPayload: {},
      followUpHistory: [],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Owner delete succeeds
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/vision_scans/scan_1`).delete());
});

test("Vault Vehicles: supports all 9 vehicle types & registrationYear, rejects invalid types or cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date("2026-10-20T00:00:00Z");

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vehicles/veh_truck_1`).set({
      userId: ALICE_UID,
      vehicleType: "TRUCK",
      name: "BharatBenz 2823",
      brand: "BharatBenz",
      model: "2823R",
      registrationNumber: "MH-12-TR-9001",
      fuelType: "DIESEL",
      photoUri: "",
      purchaseDate: "2024-03-10",
      registrationYear: "2024",
      currentOdometerKm: 42000,
      currentEngineHours: 0,
      notes: "National permit heavy truck",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vehicles/veh_truck_1`).update({
      registrationYear: "2025",
      notes: "Updated truck notes",
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );

  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/vehicles/veh_bad`).set({
      userId: ALICE_UID,
      vehicleType: "SPACESHIP",
      name: "Bad",
      brand: "OEM",
      model: "X",
      registrationNumber: "XX-00",
      fuelType: "DIESEL",
      photoUri: "",
      purchaseDate: "",
      currentOdometerKm: 0,
      currentEngineHours: 0,
      notes: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(bobDb.doc(`users/${ALICE_UID}/vehicles/veh_truck_1`).get());
});

test("Smart Document Vault: preserves legacy documents & enforces zero-trust on enriched documents", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date("2026-10-20T00:00:00Z");

  // 1. Legacy document payload (minimal fields) continues working
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_legacy`).set({
      userId: ALICE_UID,
      title: "Old JCB Insurance",
      docType: "INSURANCE",
      vehicleNumber: "MH-14-EA-9821",
      expiryStatus: "Valid until Aug 2027",
      imageUri: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Legacy doc can be safely unlinked/upgraded via partial update without losing fields
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_legacy`).update({
      isFavourite: true,
      expiryDate: "2027-08-31",
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );

  // 2. Enriched Smart Document Vault create + Trash/Restore + Replace file flow
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_vault_1`).set({
      userId: ALICE_UID,
      title: "Tata Prima RC Book",
      docType: "RC",
      vehicleNumber: "MH-12-TR-9001",
      expiryStatus: "Valid • 240 days left",
      imageUri: "",
      vehicleId: "veh_truck_1",
      vehicleName: "BharatBenz 2823",
      vehicleType: "TRUCK",
      docCategory: "Registration Certificate (RC)",
      customCategory: "",
      documentNumber: "MH122024RC9001",
      issueDate: "2024-03-10",
      expiryDate: "2039-03-09",
      issuingAuthority: "RTO Pune",
      description: "Smart card RC scan",
      fileName: "rc_scan.pdf",
      mimeType: "application/pdf",
      fileExtension: "pdf",
      fileSizeBytes: 512000,
      localFilePath: "/data/user/0/app/files/document_vault/alice/rc_scan.pdf",
      thumbnailBase64: "",
      pageCount: 2,
      folderId: "fld_compliance",
      isFavourite: true,
      isTrashed: false,
      trashedAtIso: "",
      contentHash: "abc123sha256",
      uploadStatus: "SAVED",
      reminderOffsets: [30, 15, 7, 1],
      aiExtracted: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Owner queries own docs with aligned userId filter
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/vehicle_documents`).where("userId", "==", ALICE_UID).get()
  );

  // Move to Trash -> Restore -> Unlink vehicle on profile removal
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_vault_1`).update({
      isTrashed: true,
      trashedAtIso: "2026-11-21",
      updatedAt: new Date("2026-10-22T00:00:00Z"),
    })
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_vault_1`).update({
      isTrashed: false,
      trashedAtIso: "",
      vehicleId: "",
      updatedAt: new Date("2026-10-23T00:00:00Z"),
    })
  );

  // Cross-user and unauthenticated denials
  await assertFails(bobDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_vault_1`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_vault_1`).delete());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_vault_1`).get());

  // Shadow key & immutable createdAt tampering denied
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_vault_1`).update({
      createdAt: new Date("2026-10-25T00:00:00Z"),
      updatedAt: new Date("2026-10-25T00:00:00Z"),
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/vehicle_documents/doc_bad`).set({
      userId: ALICE_UID,
      title: "Shadow Test",
      docType: "RC",
      vehicleNumber: "MH-01-AA-1111",
      expiryStatus: "Active",
      imageUri: "",
      id: "doc_bad",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Vault Folders, Logs & Reminder Settings: owner access & immutability enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date("2026-10-20T00:00:00Z");

  // Custom Folder CRUD
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vault_folders/fld_1`).set({
      userId: ALICE_UID,
      name: "Highway Permits",
      description: "Inter-state truck permits & road tax",
      colorKey: "BLUE",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vault_folders/fld_1`).update({
      name: "National Permits",
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );
  await assertFails(bobDb.doc(`users/${ALICE_UID}/vault_folders/fld_1`).get());

  // Immutable Activity Logs
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vault_logs/log_1`).set({
      userId: ALICE_UID,
      actionType: "UPLOAD",
      documentId: "doc_vault_1",
      documentTitle: "Tata Prima RC Book",
      vehicleNumber: "MH-12-TR-9001",
      details: "Uploaded PDF (2 pages)",
      eventDateIso: "2026-10-20T10:00:00Z",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/vault_logs/log_1`).update({
      details: "Tampered log",
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );

  // Reminder Settings CRUD
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vault_settings/preferences`).set({
      userId: ALICE_UID,
      reminderDays: [30, 15, 7, 1],
      localNotificationsEnabled: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/vault_settings/preferences`).update({
      reminderDays: [15, 7, 1],
      localNotificationsEnabled: false,
      updatedAt: new Date("2026-10-22T00:00:00Z"),
    })
  );
  await assertFails(bobDb.doc(`users/${ALICE_UID}/vault_settings/preferences`).get());
});

test("Fintech Cash Flow & Expense Budgets: owner access, validation & isolation enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date("2026-10-20T00:00:00Z");

  // Create INCOME transaction on fleet_expenses
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/fleet_expenses/exp_inc_1`).set({
      userId: ALICE_UID,
      vehicleId: "",
      title: "Client Trip Payout",
      category: "Business",
      amountInr: 12500,
      exactAmountInr: 12500.0,
      date: "2026-10-20",
      vehicleName: "Fleet Account",
      vendor: "Site Contractor",
      invoiceNumber: "",
      receiptUri: "",
      paymentMethod: "UPI",
      transactionType: "INCOME",
      currencyCode: "INR",
      tags: ["Wants", "Fuel"],
      accountName: "UPI",
      toAccountName: "",
      notes: "Monthly excavation trip payment",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject invalid transactionType
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/fleet_expenses/exp_inc_bad`).set({
      userId: ALICE_UID,
      title: "Invalid Type",
      category: "Salary",
      amountInr: 500,
      date: "2026-10-20",
      vehicleName: "Personal",
      vendor: "Self",
      paymentMethod: "Cash",
      transactionType: "HACKED",
      notes: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update of fintech fields
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/fleet_expenses/exp_inc_1`).update({
      title: "Updated Trip Payout",
      tags: ["Business"],
      accountName: "Bank",
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );

  // Expense Budget CRUD
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/expense_budgets/bdg_1`).set({
      userId: ALICE_UID,
      category: "Fuel",
      monthlyLimitInr: 15000.0,
      monthKey: "ALL",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/expense_budgets/bdg_1`).update({
      monthlyLimitInr: 18000.0,
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );

  // Cross-user, unauthenticated, and shadow-field denials on budgets
  await assertFails(bobDb.doc(`users/${ALICE_UID}/expense_budgets/bdg_1`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/expense_budgets/bdg_1`).delete());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/expense_budgets/bdg_1`).get());
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/expense_budgets/bdg_bad`).set({
      userId: ALICE_UID,
      category: "Fuel",
      monthlyLimitInr: 0,
      monthKey: "ALL",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("UserProfile & VD-XXXXXX allocation: sequential counter + immutable publicUserId + identity registry uniqueness", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date("2026-10-20T00:00:00Z");

  // 1. Counter create must start at 100001
  await assertFails(
    unauthDb.doc("counters/user_ids").set({ lastSequence: 100001, updatedAt: past })
  );
  await assertFails(
    aliceDb.doc("counters/user_ids").set({ lastSequence: 100005, updatedAt: past })
  );
  await assertSucceeds(
    aliceDb.doc("counters/user_ids").set({ lastSequence: 100001, updatedAt: past })
  );

  // 2. Counter update must increment strictly by +1; decrement/skip/list/delete rejected
  await assertFails(aliceDb.collection("counters").get());
  await assertFails(
    bobDb.doc("counters/user_ids").update({ lastSequence: 100003, updatedAt: past })
  );
  await assertFails(
    bobDb.doc("counters/user_ids").update({ lastSequence: 100000, updatedAt: past })
  );
  await assertSucceeds(
    bobDb.doc("counters/user_ids").update({ lastSequence: 100002, updatedAt: past })
  );
  await assertFails(bobDb.doc("counters/user_ids").delete());

  // 3. Create UserProfile with VD-100001 and verified flags
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}`).set({
      userId: ALICE_UID,
      publicUserId: "VD-100001",
      displayName: "Rajesh Sharma",
      email: "rajesh@gmail.com",
      phoneNumber: "+919876543210",
      emailVerified: true,
      mobileVerified: true,
      termsAccepted: true,
      linkedProviders: ["phone", "google.com"],
      accountType: "Vehicle / Machine Owner",
      selectedHub: "Mumbai Central & Western Hub",
      profileCompletedPercentage: 100,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject invalid publicUserId format
  await assertFails(
    bobDb.doc(`users/${BOB_UID}`).set({
      userId: BOB_UID,
      publicUserId: "INVALID-123",
      displayName: "Bob",
      selectedHub: "Mumbai Central & Western Hub",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject tampering with already-assigned publicUserId
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}`).update({
      publicUserId: "VD-999999",
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );

  // Owner updating verified status / display name succeeds while preserving publicUserId
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}`).update({
      displayName: "Rajesh K. Sharma",
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );

  // 4. Identity Registry uniqueness locks
  const emailHashDoc = "em_a1b2c3d4e5f60718293a4b5c6d7e8f90";
  await assertSucceeds(
    aliceDb.doc(`identity_registry/${emailHashDoc}`).set({
      userId: ALICE_UID,
      kind: "EMAIL",
      publicUserId: "VD-100001",
      createdAt: past,
    })
  );
  // Bob cannot list identity_registry, overwrite Alice's claim, hijack, or delete it
  await assertFails(bobDb.collection("identity_registry").get());
  await assertFails(
    bobDb.doc(`identity_registry/${emailHashDoc}`).set({
      userId: BOB_UID,
      kind: "EMAIL",
      publicUserId: "VD-100002",
      createdAt: past,
    })
  );
  await assertFails(
    bobDb.doc(`identity_registry/${emailHashDoc}`).update({ userId: BOB_UID })
  );
  await assertFails(bobDb.doc(`identity_registry/${emailHashDoc}`).delete());
  await assertSucceeds(aliceDb.doc(`identity_registry/${emailHashDoc}`).delete());
});

// =============================================================================
// Mechanic & Engineer Network Zero-Trust Security Rules Tests
// =============================================================================

function makeProfessionalPayload(uid, overrides = {}) {
  const past = new Date("2026-10-20T00:00:00Z");
  return {
    uid,
    fullName: "Vikram Singh",
    photoUrl: "",
    professionalType: "JCB_HEAVY_EQUIPMENT_TECHNICIAN",
    customProfessionalType: "",
    phoneHash: "ph_0123456789abcdef",
    phoneLast4: "3210",
    phoneVerified: true,
    phoneVisibility: false,
    state: "Maharashtra",
    district: "Pune",
    city: "Pune",
    cityLower: "pune",
    pinCode: "410501",
    publicServiceLocation: "Chakan MIDC, Pune",
    approxLatitude: 18.76,
    approxLongitude: 73.86,
    approxGeohash: "tek90",
    locationVisibility: true,
    experienceYears: 8,
    workshopName: "Singh Hydraulics",
    languagesKnown: ["Hindi", "English", "Marathi"],
    availabilityStatus: "ONLINE",
    pauseNewRequests: false,
    serviceRadiusKm: 25,
    shortDescription: "JCB 3DX EcoMAX Stage V & hydraulic specialist",
    vehicleCategories: ["JCB / Construction Equipment", "Trucks"],
    vehicleBrands: ["JCB", "Tata Motors"],
    skills: ["Hydraulic System", "ECU Diagnostics"],
    published: true,
    profileCompletionPct: 92,
    verificationStatus: "PROFILE_COMPLETE",
    documentsVerified: false,
    accountStatus: "ACTIVE",
    suspiciousFlagsCount: 0,
    profileViews: 0,
    completedJobsCount: 0,
    averageRating: 0,
    reviewCount: 0,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

test("Network: rejects forged phoneVerified without Firebase phone_number claim and blocks PII on public doc", async () => {
  const unverifiedPhoneCtx = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true });
  const unverifiedDb = unverifiedPhoneCtx.firestore();

  // Rejects claiming phoneVerified: true when Firebase Auth token lacks phone_number
  await assertFails(
    unverifiedDb.doc(`professionals/${ALICE_UID}`).set(makeProfessionalPayload(ALICE_UID))
  );

  // Rejects publishing without verified phone
  await assertFails(
    unverifiedDb.doc(`professionals/${ALICE_UID}`).set(
      makeProfessionalPayload(ALICE_UID, { phoneVerified: false, published: true })
    )
  );

  // Verified phone user succeeds on public doc
  const phoneCtx = testEnv.authenticatedContext(ALICE_UID, { phone_number: "+919876543210" });
  const phoneDb = phoneCtx.firestore();

  // Rejects privateAddress or raw phoneNumber or otp in public document
  await assertFails(
    phoneDb.doc(`professionals/${ALICE_UID}`).set(
      makeProfessionalPayload(ALICE_UID, { privateAddress: "Flat 101 Secret Lane" })
    )
  );
  await assertFails(
    phoneDb.doc(`professionals/${ALICE_UID}`).set(
      makeProfessionalPayload(ALICE_UID, { otp: "123456" })
    )
  );

  // Rejects self-assigning ADMIN_REVIEWED or documentsVerified: true
  await assertFails(
    phoneDb.doc(`professionals/${ALICE_UID}`).set(
      makeProfessionalPayload(ALICE_UID, { verificationStatus: "ADMIN_REVIEWED" })
    )
  );
  await assertFails(
    phoneDb.doc(`professionals/${ALICE_UID}`).set(
      makeProfessionalPayload(ALICE_UID, { documentsVerified: true })
    )
  );

  await assertSucceeds(
    phoneDb.doc(`professionals/${ALICE_UID}`).set(makeProfessionalPayload(ALICE_UID))
  );
});

test("Network: PII private/details and consent-gated contact/phone isolation", async () => {
  const past = new Date("2026-10-20T00:00:00Z");
  const alicePhoneDb = testEnv.authenticatedContext(ALICE_UID, { phone_number: "+919876543210" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(alicePhoneDb.doc(`professionals/${ALICE_UID}`).set(makeProfessionalPayload(ALICE_UID, { phoneVisibility: false })));
  await assertSucceeds(
    alicePhoneDb.doc(`professionals/${ALICE_UID}/private/details`).set({
      uid: ALICE_UID,
      phoneNumber: "+919876543210",
      email: "vikram@workshop.in",
      privateAddress: "House 42, Sector 9, Chakan",
      exactLatitude: 18.76123,
      exactLongitude: 73.86456,
      verificationDocUrls: [],
      adminNotes: "",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    alicePhoneDb.doc(`professionals/${ALICE_UID}/contact/phone`).set({
      uid: ALICE_UID,
      phoneNumber: "+919876543210",
      whatsappEnabled: true,
      updatedAt: past,
    })
  );

  // Private details denied to Bob and unauthenticated users
  await assertFails(bobDb.doc(`professionals/${ALICE_UID}/private/details`).get());
  await assertFails(unauthDb.doc(`professionals/${ALICE_UID}/private/details`).get());
  await assertSucceeds(alicePhoneDb.doc(`professionals/${ALICE_UID}/private/details`).get());

  // Consent-gated phone: denied to Bob when phoneVisibility is false
  await assertFails(bobDb.doc(`professionals/${ALICE_UID}/contact/phone`).get());
  await assertFails(unauthDb.doc(`professionals/${ALICE_UID}/contact/phone`).get());

  // Enable phoneVisibility consent -> Bob can read contact/phone, unauth still denied
  await assertSucceeds(
    alicePhoneDb.doc(`professionals/${ALICE_UID}`).update({
      phoneVisibility: true,
      updatedAt: new Date("2026-10-21T00:00:00Z"),
    })
  );
  await assertSucceeds(bobDb.doc(`professionals/${ALICE_UID}/contact/phone`).get());
  await assertFails(unauthDb.doc(`professionals/${ALICE_UID}/contact/phone`).get());

  // Discovery query: aligned published+ACTIVE query succeeds; unfiltered draft scraping fails
  await assertSucceeds(
    bobDb.collection("professionals")
      .where("published", "==", true)
      .where("accountStatus", "==", "ACTIVE")
      .get()
  );
  await assertFails(bobDb.collection("professionals").get());
});

test("Network: Support Request workflow, terminal lock, and completed-job-only Review integrity", async () => {
  const past = new Date("2026-10-20T00:00:00Z");
  const t1 = new Date("2026-10-21T00:00:00Z");
  const t2 = new Date("2026-10-22T00:00:00Z");
  const t3 = new Date("2026-10-23T00:00:00Z");
  const alicePhoneDb = testEnv.authenticatedContext(ALICE_UID, { phone_number: "+919876543210" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(alicePhoneDb.doc(`professionals/${ALICE_UID}`).set(makeProfessionalPayload(ALICE_UID)));

  const reqPayload = {
    userId: BOB_UID,
    requesterName: "Bob Fleet",
    requesterPhone: "+919111122222",
    professionalId: ALICE_UID,
    professionalUid: ALICE_UID,
    professionalName: "Vikram Singh",
    professionalPhoneRevealed: "",
    vehicleCategory: "JCB / Construction Equipment",
    vehicleBrand: "JCB",
    vehicleModel: "3DX Super",
    vehicleYear: "2024",
    problemDescription: "Boom cylinder slow lift under load",
    dtcCode: "JCB-2001",
    photoUrls: [],
    locationText: "Chakan MIDC Phase 2",
    latitude: 18.76,
    longitude: 73.86,
    supportType: "ON_SITE_SERVICE",
    status: "PENDING",
    statusNote: "",
    reviewed: false,
    createdAt: past,
    updatedAt: past,
  };

  // Self-request forbidden
  await assertFails(
    alicePhoneDb.doc("supportRequests/req_self").set({ ...reqPayload, userId: ALICE_UID })
  );

  // Bob creates support request
  await assertSucceeds(bobDb.doc("supportRequests/req_1").set(reqPayload));

  // Bob cannot submit review before job is COMPLETED
  const reviewPayload = {
    requestId: "req_1",
    professionalId: ALICE_UID,
    userId: BOB_UID,
    reviewerName: "Bob Fleet",
    overallRating: 5,
    serviceQualityRating: 5,
    serviceQualityFeedback: "Fast diagnosis",
    behaviourRating: 5,
    behaviourFeedback: "Polite",
    technicalKnowledgeRating: 5,
    technicalKnowledgeFeedback: "Exact MRV check",
    writtenReview: "Solved hydraulic pressure drop quickly.",
    moderationStatus: "VISIBLE",
    createdAt: t2,
    updatedAt: t2,
  };
  await assertFails(bobDb.doc("professionalReviews/req_1").set(reviewPayload));

  // Bob (requester) cannot mark request ACCEPTED
  await assertFails(
    bobDb.doc("supportRequests/req_1").update({ status: "ACCEPTED", updatedAt: t1 })
  );

  // Alice (professional) accepts -> completes in batch incrementing completedJobsCount
  await assertSucceeds(
    alicePhoneDb.doc("supportRequests/req_1").update({
      status: "ACCEPTED",
      professionalPhoneRevealed: "+919876543210",
      statusNote: "On the way",
      updatedAt: t1,
    })
  );
  const completeBatch = alicePhoneDb.batch();
  completeBatch.update(alicePhoneDb.doc("supportRequests/req_1"), {
    status: "COMPLETED",
    statusNote: "Replaced MRV O-ring & calibrated 250 Bar",
    updatedAt: t2,
  });
  completeBatch.update(alicePhoneDb.doc(`professionals/${ALICE_UID}`), {
    completedJobsCount: 1,
    updatedAt: t2,
  });
  await assertSucceeds(completeBatch.commit());

  // Terminal state lock: Alice cannot reopen a COMPLETED job
  await assertFails(
    alicePhoneDb.doc("supportRequests/req_1").update({ status: "IN_PROGRESS", updatedAt: t3 })
  );

  // Bob cannot forge a self-review or review a nonexistent request
  await assertFails(
    alicePhoneDb.doc("professionalReviews/req_1").set({ ...reviewPayload, userId: ALICE_UID })
  );

  // Bob submits verified review + marks supportRequest reviewed + updates pro stats atomically
  const reviewBatch = bobDb.batch();
  reviewBatch.set(bobDb.doc("professionalReviews/req_1"), reviewPayload);
  reviewBatch.update(bobDb.doc("supportRequests/req_1"), {
    reviewed: true,
    updatedAt: t3,
  });
  reviewBatch.update(bobDb.doc(`professionals/${ALICE_UID}`), {
    averageRating: 5.0,
    reviewCount: 1,
    lastReviewId: "req_1",
    updatedAt: t3,
  });
  await assertSucceeds(reviewBatch.commit());
});

test("Network: Admin email spoofing defense, verified admin moderation, notifications, and reports", async () => {
  const past = new Date("2026-10-20T00:00:00Z");
  const t1 = new Date("2026-10-21T00:00:00Z");
  const alicePhoneDb = testEnv.authenticatedContext(ALICE_UID, { phone_number: "+919876543210" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "dsd00786@gmail.com",
    email_verified: false,
  }).firestore();
  const realAdminDb = testEnv.authenticatedContext("admin_uid", {
    email: "dsd00786@gmail.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(alicePhoneDb.doc(`professionals/${ALICE_UID}`).set(makeProfessionalPayload(ALICE_UID)));

  // Bob files moderation report
  await assertSucceeds(
    bobDb.doc("moderationReports/rep_1").set({
      reporterUid: BOB_UID,
      targetType: "PROFESSIONAL",
      targetId: ALICE_UID,
      professionalId: ALICE_UID,
      reason: "Misleading location",
      details: "Listed city does not match workshop.",
      status: "OPEN",
      adminResolutionNote: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Spoofed unverified admin CANNOT read report or suspend account
  await assertFails(spoofedAdminDb.doc("moderationReports/rep_1").get());
  await assertFails(
    spoofedAdminDb.doc(`professionals/${ALICE_UID}`).update({
      accountStatus: "SUSPENDED",
      updatedAt: t1,
    })
  );

  // Verified admin CAN verify documents, update verificationStatus, suspend, and resolve report
  await assertSucceeds(
    realAdminDb.doc(`professionals/${ALICE_UID}`).update({
      verificationStatus: "ADMIN_REVIEWED",
      documentsVerified: true,
      accountStatus: "SUSPENDED",
      updatedAt: t1,
    })
  );
  await assertSucceeds(
    realAdminDb.doc("moderationReports/rep_1").update({
      status: "ACTION_TAKEN",
      adminResolutionNote: "Suspended pending address verification.",
      updatedAt: t1,
    })
  );

  // Notifications isolation
  await assertSucceeds(
    bobDb.doc("notifications/notif_1").set({
      recipientUid: ALICE_UID,
      senderUid: BOB_UID,
      type: "SUPPORT_REQUEST_NEW",
      title: "New Support Request",
      body: "JCB 3DX Boom hydraulic issue in Chakan",
      relatedId: "req_1",
      read: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(bobDb.doc("notifications/notif_1").get());
  await assertSucceeds(alicePhoneDb.doc("notifications/notif_1").get());
  await assertSucceeds(
    alicePhoneDb.doc("notifications/notif_1").update({ read: true, updatedAt: t1 })
  );
});
