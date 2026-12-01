const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated requests are denied across all user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = pastDate();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sync_profiles").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("medicines").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("invoices").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sync_profiles").doc("primary").set({
      userId: ALICE_UID,
      shopName: "Sonali Medical Hall",
      medicinesCount: 1,
      invoicesCount: 0,
      companiesCount: 0,
      ordersCount: 0,
      cashbookCount: 0,
      staffJobsCount: 0,
      lastSyncedAtMillis: Date.now(),
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Default deny blocks unknown root collections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("admin_secrets").doc("k1").set({ flag: true }));
  await assertFails(aliceDb.collection("admin_secrets").get());
});

test("SyncProfile: owner create, partial update, cross-user denial, and future timestamp rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  const profileRef = aliceDb.collection("users").doc(ALICE_UID).collection("sync_profiles").doc("primary");
  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      shopName: "Sonali Medical Hall",
      email: "owner@sonalimedical.example",
      medicinesCount: 20,
      invoicesCount: 4,
      companiesCount: 5,
      ordersCount: 2,
      cashbookCount: 6,
      staffJobsCount: 3,
      lastSyncedAtMillis: Date.now() - 1000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    profileRef.update({
      invoicesCount: 5,
      lastSyncedAtMillis: Date.now(),
      updatedAt: pastDate(500),
    })
  );

  // List & get succeed for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("sync_profiles").get());
  await assertSucceeds(profileRef.get());

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sync_profiles").doc("primary").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sync_profiles").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sync_profiles").doc("primary").update({
      shopName: "Hijacked Shop",
      updatedAt: pastDate(200),
    })
  );

  // Immutable createdAt tamper denied
  await assertFails(
    profileRef.update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // Future timestamp rejected
  await assertFails(
    profileRef.update({
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Ghost field & @DocumentId 'id' injection rejected on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sync_profiles").doc("secondary").set({
      id: "secondary",
      userId: ALICE_UID,
      shopName: "Sonali",
      medicinesCount: 0,
      invoicesCount: 0,
      companiesCount: 0,
      ordersCount: 0,
      cashbookCount: 0,
      staffJobsCount: 0,
      lastSyncedAtMillis: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Medicines, Companies, PurchaseOrders, SalesReps, Cashbook, StaffJobs CRUD and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  // 1. Medicine
  const medRef = aliceDb.collection("users").doc(ALICE_UID).collection("medicines").doc("med_1");
  await assertSucceeds(
    medRef.set({
      userId: ALICE_UID,
      localId: 1,
      name: "Ace Plus",
      powerNumber: "500+65",
      formType: "TABLET",
      sellingPriceCents: 225,
      barcode: "8901001000017",
      defaultCartItem: true,
      defaultCartQuantity: 30,
      updatedAtMillis: Date.now() - 1000,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    medRef.update({
      sellingPriceCents: 250,
      updatedAtMillis: Date.now(),
      updatedAt: pastDate(500),
    })
  );

  // Invalid form enum fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("medicines").doc("med_bad").set({
      userId: ALICE_UID,
      localId: 2,
      name: "Bad",
      powerNumber: "10",
      formType: "UNKNOWN_FORM",
      sellingPriceCents: 100,
      barcode: "",
      defaultCartItem: false,
      defaultCartQuantity: 0,
      updatedAtMillis: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );

  // 2. Company
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("companies").doc("co_1").set({
      userId: ALICE_UID,
      localId: 1,
      name: "Beximco Pharmaceuticals",
      shortCode: "BXP",
      phone: "01711000000",
      email: "",
      address: "Dhaka",
      paymentTerms: "30 Days",
      notes: "",
      active: true,
      createdAtMillis: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 3. Purchase Order (optional expectedDeliveryDateMillis omitted when null)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("purchase_orders").doc("po_1").set({
      userId: ALICE_UID,
      localId: 1,
      orderNumber: "PO-260101-01",
      companyId: 1,
      companyName: "Beximco Pharmaceuticals",
      orderDateMillis: Date.now() - 5000,
      scheduleType: "ONE_TIME",
      deliveryStatus: "ORDERED",
      totalAmountCents: 50000,
      notes: "Urgent order",
      lineItemsCount: 3,
      createdAtMillis: Date.now() - 5000,
      updatedAtMillis: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 4. Sales Rep
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sales_reps").doc("rep_1").set({
      userId: ALICE_UID,
      localId: 1,
      companyId: 1,
      companyName: "Beximco Pharmaceuticals",
      name: "Karim",
      phone: "01711223344",
      whatsappPhone: "01711223344",
      territory: "Niamati",
      designation: "Medical Representative",
      notes: "",
      active: true,
      createdAtMillis: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 5. Cashbook Entry
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cashbook_entries").doc("cb_1").set({
      userId: ALICE_UID,
      localId: 1,
      entryType: "CASH_IN",
      category: "SALE",
      amountCents: 15000,
      paymentMethod: "CASH",
      referenceLabel: "CB-261130-0001",
      note: "Counter cash sale",
      entryTimestampMillis: Date.now() - 5000,
      linkedEntityType: "INVOICE",
      linkedEntityId: 1,
      createdAtMillis: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 6. Staff Job
  const jobRef = aliceDb.collection("users").doc(ALICE_UID).collection("staff_jobs").doc("job_1");
  await assertSucceeds(
    jobRef.set({
      userId: ALICE_UID,
      localId: 1,
      title: "Call Beximco Rep",
      notes: "Confirm delivery",
      category: "STAFF_TASKS",
      assigneeName: "Rahim",
      priority: "HIGH",
      status: "PENDING",
      reminderEnabled: true,
      createdAtMillis: Date.now() - 5000,
      updatedAtMillis: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    jobRef.update({
      status: "DONE",
      updatedAtMillis: Date.now(),
      updatedAt: pastDate(200),
    })
  );
});

test("Invoices: Cash-locked bill blocks edits but allows single Return; Credit bill allows settlement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  const cashInvRef = aliceDb.collection("users").doc(ALICE_UID).collection("invoices").doc("inv_1");
  await assertSucceeds(
    cashInvRef.set({
      userId: ALICE_UID,
      localId: 1,
      invoiceNumber: "CB-261130-0001",
      billMode: "CASH",
      customerName: "",
      customerMobile: "",
      customerAddress: "",
      customerType: "REGULAR",
      discountMode: "AMOUNT",
      subtotalCents: 10000,
      discountCents: 0,
      totalNetCents: 10000,
      paidCents: 10000,
      dueCents: 0,
      returnCents: 0,
      overallDiscountPercent: 0,
      paid: true,
      draft: false,
      returned: false,
      returnedCents: 0,
      cashLocked: true,
      items: [
        {
          medicineId: 1,
          name: "Ace Plus",
          powerNumber: "500+65",
          formType: "TABLET",
          sellingPriceCents: 225,
          quantity: 10,
          unitMode: "PIECE",
          discountPercent: 0,
        },
      ],
      createdAtMillis: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cash-locked bill rejects editing amounts or customer
  await assertFails(
    cashInvRef.update({
      totalNetCents: 9000,
      updatedAt: pastDate(500),
    })
  );

  // Cash-locked bill allows recording Return once
  await assertSucceeds(
    cashInvRef.update({
      returned: true,
      returnedCents: 10000,
      updatedAt: pastDate(400),
    })
  );

  // Credit bill allows due collection update
  const creditInvRef = aliceDb.collection("users").doc(ALICE_UID).collection("invoices").doc("inv_2");
  await assertSucceeds(
    creditInvRef.set({
      userId: ALICE_UID,
      localId: 2,
      invoiceNumber: "SM-261130-140000",
      billMode: "CREDIT",
      customerName: "Hasan",
      customerMobile: "01711000001",
      customerAddress: "",
      customerType: "REGULAR",
      discountMode: "AMOUNT",
      subtotalCents: 5000,
      discountCents: 0,
      totalNetCents: 5000,
      paidCents: 2000,
      dueCents: 3000,
      returnCents: 0,
      overallDiscountPercent: 0,
      paid: false,
      draft: false,
      returned: false,
      returnedCents: 0,
      cashLocked: false,
      items: [],
      createdAtMillis: Date.now() - 4000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    creditInvRef.update({
      paidCents: 5000,
      dueCents: 0,
      paid: true,
      updatedAt: pastDate(200),
    })
  );

  // Bob cannot list or read Alice's invoices
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("invoices").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("invoices").doc("inv_1").get());
});

test("StaffMembers & SalaryPayments: owner CRUD, paymentType/amount bounds, and cross-user denial", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  // Unauthenticated denied
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("staff_members").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("salary_payments").get());

  // 1. StaffMember create & partial update
  const staffRef = aliceDb.collection("users").doc(ALICE_UID).collection("staff_members").doc("staff_1");
  await assertSucceeds(
    staffRef.set({
      userId: ALICE_UID,
      localId: 1,
      name: "Rahim Uddin",
      role: "Senior Dispenser",
      phone: "01711223344",
      monthlySalaryCents: 1500000,
      active: true,
      createdAtMillis: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    staffRef.update({
      monthlySalaryCents: 1600000,
      active: false,
      updatedAt: pastDate(400),
    })
  );

  // Cross-user read/write denied on staff_members
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("staff_members").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("staff_members").doc("staff_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("staff_members").doc("staff_1").update({
      monthlySalaryCents: 100,
      updatedAt: pastDate(200),
    })
  );

  // 2. SalaryPayment create, update & validation bounds
  const payRef = aliceDb.collection("users").doc(ALICE_UID).collection("salary_payments").doc("sal_1");
  await assertSucceeds(
    payRef.set({
      userId: ALICE_UID,
      localId: 1,
      staffId: 1,
      staffName: "Rahim Uddin",
      salaryMonth: "2026-11",
      paymentType: "MONTHLY_SALARY",
      amountCents: 800000,
      paymentMethod: "CASH",
      paidAtMillis: Date.now() - 3000,
      note: "First installment",
      createdAtMillis: Date.now() - 3000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    payRef.update({
      paymentType: "ADVANCE",
      note: "Updated installment note",
      updatedAt: pastDate(300),
    })
  );

  // Invalid paymentType rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("salary_payments").doc("sal_bad_type").set({
      userId: ALICE_UID,
      localId: 2,
      staffId: 1,
      staffName: "Rahim Uddin",
      salaryMonth: "2026-11",
      paymentType: "INVALID_TYPE",
      amountCents: 50000,
      paymentMethod: "CASH",
      paidAtMillis: Date.now() - 1000,
      note: "",
      createdAtMillis: Date.now() - 1000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Zero or negative amountCents rejected (min 1)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("salary_payments").doc("sal_zero").set({
      userId: ALICE_UID,
      localId: 3,
      staffId: 1,
      staffName: "Rahim Uddin",
      salaryMonth: "2026-11",
      paymentType: "BONUS",
      amountCents: 0,
      paymentMethod: "BKASH",
      paidAtMillis: Date.now() - 1000,
      note: "",
      createdAtMillis: Date.now() - 1000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user denied on salary_payments
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("salary_payments").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("salary_payments").doc("sal_1").delete());
});

