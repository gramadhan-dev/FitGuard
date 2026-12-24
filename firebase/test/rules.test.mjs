/**
 * Firestore Security Rules emulator tests (prompt 03-04).
 *
 * Runs against the Firebase Emulator Suite via `npm run test:rules`
 * (`firebase emulators:exec --only firestore,auth --project demo-fitguard`).
 * Covers owner-only access, verified-email writes, field validation ranges,
 * server timestamps, marker-first deletion, predictions read-only for clients,
 * adminAuditLogs/default-deny, and cross-user/unauth denial.
 *
 * Policy: SECURITY.md §3, §4, §7, §9 · schema: DATABASE.md §1, §3.
 */
import { after, before, beforeEach, test } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} from '@firebase/rules-unit-testing';
import firebase from 'firebase/compat/app';
import 'firebase/compat/firestore';

firebase.firestore.setLogLevel('silent');

const here = dirname(fileURLToPath(import.meta.url));
const rules = readFileSync(join(here, '..', 'firestore.rules'), 'utf8');

const PROJECT_ID = 'demo-fitguard';
const OWNER = 'owner-uid';
const OTHER = 'other-uid';
const DATE_ID = '2026-12-24';
const WEEK_ID = '2026-W52';
const CURRENT_YEAR = new Date().getFullYear();

const serverTimestamp = () => firebase.firestore.FieldValue.serverTimestamp();
const clientTimestamp = () => firebase.firestore.Timestamp.fromMillis(1_000_000);
const path = (uid, ...segments) => ['users', uid, ...segments].join('/');

let testEnv;
let ownerDb;
let otherDb;
let anonDb;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules },
  });
  ownerDb = testEnv
    .authenticatedContext(OWNER, { email_verified: true })
    .firestore();
  otherDb = testEnv
    .authenticatedContext(OTHER, { email_verified: true })
    .firestore();
  anonDb = testEnv.unauthenticatedContext().firestore();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  await testEnv.cleanup();
});

async function expectAllowed(label, operation) {
  try {
    return await assertSucceeds(Promise.resolve().then(operation));
  } catch (error) {
    throw new Error(`${label}: expected ALLOWED by Rules`, { cause: error });
  }
}

async function expectDenied(label, operation) {
  try {
    await assertFails(Promise.resolve().then(operation));
  } catch (error) {
    throw new Error(`${label}: expected DENIED by Rules`, { cause: error });
  }
}

async function adminSet(documentPath, data) {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().doc(documentPath).set(data);
  });
}

function omit(object, key) {
  const copy = { ...object };
  delete copy[key];
  return copy;
}

// ---------------------------------------------------------------------------
// Valid fixtures mirroring DATABASE.md §1
// ---------------------------------------------------------------------------

function validProfile(overrides = {}) {
  return {
    name: 'Demo Owner',
    birthYear: 1990,
    sex: 'female',
    heightCm: 162.5,
    weightKg: 70.4,
    diabetesStatus: 'none',
    goals: { waterMl: 2000, steps: 8000 },
    prefs: { largeText: false, language: 'id', notifEnabled: true },
    ...overrides,
  };
}

function validHealthRecord(overrides = {}) {
  return {
    glucoseMgDl: 120,
    systolic: 120,
    diastolic: 80,
    createdAt: serverTimestamp(),
    ...overrides,
  };
}

function validMedication(overrides = {}) {
  return {
    name: 'Metformin',
    doseType: 'tablet',
    quantity: 30,
    scheduleTimes: ['08:00', '20:00'],
    active: true,
    createdAt: serverTimestamp(),
    ...overrides,
  };
}

function validDose(dateId = DATE_ID, overrides = {}) {
  return {
    dateId,
    taken: ['08:00'],
    missed: [],
    utcOffsetMinutes: 420,
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validMeal(overrides = {}) {
  return {
    type: 'breakfast',
    foodName: 'Oatmeal with banana',
    calories: 320,
    portion: 1.5,
    portionUnit: 'bowl',
    createdAt: serverTimestamp(),
    ...overrides,
  };
}

function validWaterDay(overrides = {}) {
  return {
    totalMl: 1500,
    utcOffsetMinutes: 420,
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validActivityDay(overrides = {}) {
  return {
    steps: 7500,
    calories: 310,
    weightKg: 70.4,
    exercises: [{ name: 'Brisk walk', minutes: 30 }],
    source: 'manual',
    utcOffsetMinutes: 420,
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validDailySummary(overrides = {}) {
  return {
    glucoseLast: 118,
    glucoseAvg: 125,
    waterMl: 1500,
    steps: 7500,
    mealsCount: 2,
    dosesTaken: 1,
    dosesDue: 2,
    utcOffsetMinutes: 420,
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validInsight(overrides = {}) {
  return {
    text: 'Rata-rata glukosa minggu ini stabil.',
    generatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validFcmToken(overrides = {}) {
  return {
    token: 'emulator-demo-fcm-token',
    platform: 'android',
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validDeletionMarker(overrides = {}) {
  return {
    state: 'requested',
    requestedAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

const timeList = (count) =>
  Array.from({ length: count }, (_, index) => `${String(index).padStart(2, '0')}:00`);

// ---------------------------------------------------------------------------
// Owner CRUD
// ---------------------------------------------------------------------------

test('owner can read/write profile and complete the marker-first deletion flow', async () => {
  const userDoc = ownerDb.doc(path(OWNER));

  await expectAllowed('create own profile', () =>
    userDoc.set({ profile: validProfile() }),
  );

  const snapshot = await expectAllowed('read own profile', () => userDoc.get());
  assert.equal(snapshot.exists, true);
  assert.equal(snapshot.data().profile.name, 'Demo Owner');

  await expectAllowed('update own profile', () =>
    userDoc.update({ 'profile.weightKg': 71.2 }),
  );
  const updated = await expectAllowed('read updated profile', () => userDoc.get());
  assert.equal(updated.data().profile.weightKg, 71.2);

  await expectDenied('delete user document without deletionMarker', () =>
    userDoc.delete(),
  );

  await expectAllowed('add deletionMarker', () =>
    userDoc.update({ deletionMarker: validDeletionMarker() }),
  );
  await expectAllowed('advance deletionMarker state', () =>
    userDoc.update({
      'deletionMarker.state': 'deleting',
      'deletionMarker.updatedAt': serverTimestamp(),
    }),
  );

  await expectAllowed('delete user document once marker exists', () =>
    userDoc.delete(),
  );
  const afterDelete = await expectAllowed('owner read after delete', () =>
    userDoc.get(),
  );
  assert.equal(afterDelete.exists, false);
});

test('owner CRUD on healthRecords', async () => {
  const records = ownerDb.collection(path(OWNER, 'healthRecords'));
  const recordRef = records.doc('record-1');

  await expectAllowed('create health record', () =>
    recordRef.set(validHealthRecord({ note: 'Before breakfast' })),
  );
  const read = await expectAllowed('read health record', () => recordRef.get());
  assert.equal(read.data().glucoseMgDl, 120);
  assert.ok(read.data().createdAt.toMillis() > 0);

  await expectAllowed('update health record', () =>
    recordRef.update({ glucoseMgDl: 130 }),
  );
  const updated = await expectAllowed('read updated record', () => recordRef.get());
  assert.equal(updated.data().glucoseMgDl, 130);

  await expectAllowed('delete health record', () => recordRef.delete());
  const afterDelete = await expectAllowed('read deleted record', () =>
    recordRef.get(),
  );
  assert.equal(afterDelete.exists, false);
});

test('owner CRUD on medications and doses', async () => {
  const medications = ownerDb.collection(path(OWNER, 'medications'));
  const medicationRef = medications.doc('med-1');
  const doseRef = medicationRef.collection('doses').doc(DATE_ID);

  await expectAllowed('create medication', () =>
    medicationRef.set(validMedication()),
  );
  const read = await expectAllowed('read medication', () => medicationRef.get());
  assert.equal(read.data().name, 'Metformin');

  await expectAllowed('update medication', () =>
    medicationRef.update({ active: false, scheduleTimes: ['07:30'] }),
  );

  await expectAllowed('create dose', () => doseRef.set(validDose()));
  const doseRead = await expectAllowed('read dose', () => doseRef.get());
  assert.equal(doseRead.data().dateId, DATE_ID);

  await expectAllowed('update dose', () =>
    doseRef.update({
      taken: ['08:00', '20:00'],
      missed: [],
      updatedAt: serverTimestamp(),
    }),
  );
  const doseUpdated = await expectAllowed('read updated dose', () => doseRef.get());
  assert.deepEqual(doseUpdated.data().taken, ['08:00', '20:00']);

  await expectAllowed('delete dose', () => doseRef.delete());
  await expectAllowed('delete medication', () => medicationRef.delete());
});

test('owner CRUD on meals', async () => {
  const meals = ownerDb.collection(path(OWNER, 'meals'));
  const mealRef = meals.doc('meal-1');

  await expectAllowed('create meal', () => mealRef.set(validMeal()));
  const read = await expectAllowed('read meal', () => mealRef.get());
  assert.equal(read.data().foodName, 'Oatmeal with banana');

  await expectAllowed('update meal', () =>
    mealRef.update({ calories: 350, type: 'snack' }),
  );
  await expectAllowed('delete meal', () => mealRef.delete());
});

test('owner CRUD on per-day documents, insights and fcmTokens', async () => {
  const waterRef = ownerDb.doc(path(OWNER, 'waterDays', DATE_ID));
  await expectAllowed('create waterDay', () => waterRef.set(validWaterDay()));
  await expectAllowed('update waterDay', () =>
    waterRef.update({ totalMl: 1750, updatedAt: serverTimestamp() }),
  );
  await expectAllowed('delete waterDay', () => waterRef.delete());

  const activityRef = ownerDb.doc(path(OWNER, 'activityDays', DATE_ID));
  await expectAllowed('create activityDay', () =>
    activityRef.set(validActivityDay()),
  );
  await expectAllowed('update activityDay', () =>
    activityRef.update({
      steps: 8000,
      exercises: [{ name: 'Run', minutes: 20 }],
      updatedAt: serverTimestamp(),
    }),
  );
  await expectAllowed('delete activityDay', () => activityRef.delete());

  const summaryRef = ownerDb.doc(path(OWNER, 'dailySummaries', DATE_ID));
  await expectAllowed('create dailySummary', () =>
    summaryRef.set(validDailySummary()),
  );
  await expectAllowed('update dailySummary', () =>
    summaryRef.update({ steps: 8000, updatedAt: serverTimestamp() }),
  );
  await expectAllowed('delete dailySummary', () => summaryRef.delete());

  const insightRef = ownerDb.doc(path(OWNER, 'insights', WEEK_ID));
  await expectAllowed('create insight', () => insightRef.set(validInsight()));
  await expectAllowed('update insight', () =>
    insightRef.set(validInsight({ text: 'Updated weekly insight' })),
  );
  await expectAllowed('delete insight', () => insightRef.delete());

  const tokenRef = ownerDb.doc(path(OWNER, 'fcmTokens', 'token-1'));
  await expectAllowed('create fcmToken', () => tokenRef.set(validFcmToken()));
  await expectAllowed('update fcmToken', () =>
    tokenRef.set(validFcmToken({ platform: 'android-14' })),
  );
  await expectAllowed('delete fcmToken', () => tokenRef.delete());
});

test('owner can paginate own history with limit + startAfter', async () => {
  const records = ownerDb.collection(path(OWNER, 'healthRecords'));
  for (let index = 0; index < 3; index += 1) {
    await expectAllowed(`create history record ${index}`, () =>
      records.doc(`record-${index}`).set(validHealthRecord()),
    );
  }

  const firstPage = await expectAllowed('read first history page', () =>
    records.orderBy('createdAt', 'desc').limit(2).get(),
  );
  assert.equal(firstPage.size, 2);

  const secondPage = await expectAllowed('read second history page', () =>
    records.orderBy('createdAt', 'desc').startAfter(firstPage.docs[1]).limit(2).get(),
  );
  assert.equal(secondPage.size, 1);
});

// ---------------------------------------------------------------------------
// Cross-user, unauthenticated and unverified access
// ---------------------------------------------------------------------------

test('other user is denied reads and writes on another user tree; own tree works', async () => {
  await expectAllowed('owner seeds own user document', () =>
    ownerDb.doc(path(OWNER)).set({ profile: validProfile() }),
  );
  await expectAllowed('owner seeds own health record', () =>
    ownerDb.doc(path(OWNER, 'healthRecords', 'r1')).set(validHealthRecord()),
  );

  await expectDenied('other reads owner user document', () =>
    otherDb.doc(path(OWNER)).get(),
  );
  await expectDenied('other reads owner health record', () =>
    otherDb.doc(path(OWNER, 'healthRecords', 'r1')).get(),
  );
  await expectDenied('other lists owner health records', () =>
    otherDb.collection(path(OWNER, 'healthRecords')).get(),
  );
  await expectDenied('other creates owner health record', () =>
    otherDb.doc(path(OWNER, 'healthRecords', 'r2')).set(validHealthRecord()),
  );
  await expectDenied('other updates owner health record', () =>
    otherDb.doc(path(OWNER, 'healthRecords', 'r1')).update({ glucoseMgDl: 100 }),
  );
  await expectDenied('other deletes owner health record', () =>
    otherDb.doc(path(OWNER, 'healthRecords', 'r1')).delete(),
  );
  await expectDenied('other overwrites owner user document', () =>
    otherDb.doc(path(OWNER)).set({ profile: validProfile() }),
  );
  await expectDenied('other deletes owner user document', () =>
    otherDb.doc(path(OWNER)).delete(),
  );

  await expectAllowed('other creates own user document', () =>
    otherDb.doc(path(OTHER)).set({ profile: validProfile({ name: 'Other User' }) }),
  );
  await expectAllowed('other creates own health record', () =>
    otherDb.doc(path(OTHER, 'healthRecords', 'r1')).set(validHealthRecord()),
  );
});

test('unauthenticated client is denied everywhere', async () => {
  await expectAllowed('owner seeds own user document', () =>
    ownerDb.doc(path(OWNER)).set({ profile: validProfile() }),
  );
  await expectAllowed('owner seeds own health record', () =>
    ownerDb.doc(path(OWNER, 'healthRecords', 'r1')).set(validHealthRecord()),
  );
  await adminSet('adminAuditLogs/log-1', {
    actorUid: 'demo-admin-uid',
    action: 'claims.grant',
    target: `users/${OWNER}`,
    result: 'success',
    at: firebase.firestore.Timestamp.fromMillis(Date.now()),
  });

  await expectDenied('anonymous reads user document', () =>
    anonDb.doc(path(OWNER)).get(),
  );
  await expectDenied('anonymous reads health record', () =>
    anonDb.doc(path(OWNER, 'healthRecords', 'r1')).get(),
  );
  await expectDenied('anonymous writes health record', () =>
    anonDb.doc(path(OWNER, 'healthRecords', 'r2')).set(validHealthRecord()),
  );
  await expectDenied('anonymous writes user document', () =>
    anonDb.doc(path(OWNER)).set({ profile: validProfile() }),
  );
  await expectDenied('anonymous reads adminAuditLogs', () =>
    anonDb.doc('adminAuditLogs/log-1').get(),
  );
  await expectDenied('anonymous reads unknown path', () =>
    anonDb.doc('unknownCollection/doc-1').get(),
  );
});

test('unverified owner reads own data but every write is denied', async () => {
  await expectAllowed('owner seeds own profile', () =>
    ownerDb.doc(path(OWNER)).set({ profile: validProfile() }),
  );
  await expectAllowed('owner seeds own health record', () =>
    ownerDb.doc(path(OWNER, 'healthRecords', 'r1')).set(validHealthRecord()),
  );

  const unverified = testEnv
    .authenticatedContext(OWNER, { email_verified: false })
    .firestore();
  const missingClaim = testEnv.authenticatedContext(OWNER).firestore();

  await expectAllowed('unverified owner reads own profile', () =>
    unverified.doc(path(OWNER)).get(),
  );
  await expectAllowed('unverified owner reads own health record', () =>
    unverified.doc(path(OWNER, 'healthRecords', 'r1')).get(),
  );
  await expectDenied('unverified owner creates health record', () =>
    unverified.doc(path(OWNER, 'healthRecords', 'r2')).set(validHealthRecord()),
  );
  await expectDenied('unverified owner updates health record', () =>
    unverified.doc(path(OWNER, 'healthRecords', 'r1')).update({ glucoseMgDl: 100 }),
  );
  await expectDenied('unverified owner deletes health record', () =>
    unverified.doc(path(OWNER, 'healthRecords', 'r1')).delete(),
  );
  await expectDenied('unverified owner updates profile', () =>
    unverified.doc(path(OWNER)).update({ 'profile.weightKg': 72 }),
  );
  await expectDenied('unverified owner creates medication', () =>
    unverified.doc(path(OWNER, 'medications', 'm1')).set(validMedication()),
  );

  await expectAllowed('missing email_verified claim reads own profile', () =>
    missingClaim.doc(path(OWNER)).get(),
  );
  await expectDenied('missing email_verified claim creates health record', () =>
    missingClaim.doc(path(OWNER, 'healthRecords', 'r3')).set(validHealthRecord()),
  );
});

// ---------------------------------------------------------------------------
// Field validation: profile + deletionMarker
// ---------------------------------------------------------------------------

test('profile field validation enforces bounds, types, enums and exact keys', async () => {
  const userDoc = ownerDb.doc(path(OWNER));
  const invalidProfiles = [
    ['birthYear 1899', () => validProfile({ birthYear: 1899 })],
    ['birthYear in the future', () => validProfile({ birthYear: CURRENT_YEAR + 1 })],
    ['heightCm 49', () => validProfile({ heightCm: 49 })],
    ['heightCm 251', () => validProfile({ heightCm: 251 })],
    ['weightKg 9', () => validProfile({ weightKg: 9 })],
    ['weightKg 501', () => validProfile({ weightKg: 501 })],
    ['goals.waterMl 99', () => validProfile({ goals: { waterMl: 99, steps: 8000 } })],
    ['goals.waterMl 20001', () => validProfile({ goals: { waterMl: 20001, steps: 8000 } })],
    ['goals.steps 99', () => validProfile({ goals: { waterMl: 2000, steps: 99 } })],
    ['goals.steps 100001', () => validProfile({ goals: { waterMl: 2000, steps: 100001 } })],
    ['sex not in enum', () => validProfile({ sex: 'other' })],
    ['diabetesStatus not in enum', () => validProfile({ diabetesStatus: 'prediabetes' })],
    ['prefs.language not in enum', () =>
      validProfile({ prefs: { largeText: false, language: 'fr', notifEnabled: true } })],
    ['prefs.largeText not bool', () =>
      validProfile({ prefs: { largeText: 'yes', language: 'id', notifEnabled: true } })],
    ['missing goals.steps', () =>
      validProfile({ goals: { waterMl: 2000 } })],
    ['unknown profile key', () => validProfile({ nickname: 'Extra' })],
    ['unknown goals key', () =>
      validProfile({ goals: { waterMl: 2000, steps: 8000, extra: true } })],
    ['unknown prefs key', () =>
      validProfile({
        prefs: { largeText: false, language: 'id', notifEnabled: true, theme: 'dark' },
      })],
    ['empty name', () => validProfile({ name: '' })],
    ['name 101 chars', () => validProfile({ name: 'x'.repeat(101) })],
    ['name control character', () => validProfile({ name: 'bad\u0007name' })],
    ['heightCm wrong type', () => validProfile({ heightCm: '160' })],
    ['profile not a map', () => 'not-a-profile'],
  ];

  for (const [label, build] of invalidProfiles) {
    await expectDenied(`profile rejects ${label}`, () =>
      userDoc.set({ profile: build() }),
    );
  }

  await expectDenied('user document rejects unknown root key', () =>
    userDoc.set({ profile: validProfile(), extra: true }),
  );
  await expectDenied('user document requires profile', () =>
    userDoc.set({}),
  );

  await expectAllowed('profile accepts lower bounds', () =>
    userDoc.set({
      profile: validProfile({
        birthYear: CURRENT_YEAR,
        heightCm: 50,
        weightKg: 10,
        goals: { waterMl: 100, steps: 100 },
      }),
    }),
  );
  await expectAllowed('profile accepts upper bounds', () =>
    userDoc.update({
      profile: validProfile({
        sex: 'male',
        diabetesStatus: 'type2',
        heightCm: 250,
        weightKg: 500,
        goals: { waterMl: 20000, steps: 100000 },
        prefs: { largeText: true, language: 'en', notifEnabled: false },
      }),
    }),
  );
  await expectDenied('profile update rejects out-of-range height', () =>
    userDoc.update({ 'profile.heightCm': 251 }),
  );
});

test('deletionMarker validation and marker-first delete semantics', async () => {
  const userDoc = ownerDb.doc(path(OWNER));
  await expectAllowed('create profile before marker tests', () =>
    userDoc.set({ profile: validProfile() }),
  );

  await expectDenied('delete without marker is denied', () => userDoc.delete());

  const invalidMarkers = [
    ['state not in enum', () => validDeletionMarker({ state: 'cancelled' })],
    ['requestedAt is a client timestamp', () =>
      validDeletionMarker({ requestedAt: clientTimestamp() })],
    ['updatedAt is a client timestamp', () =>
      validDeletionMarker({ updatedAt: clientTimestamp() })],
    ['unknown marker key', () => validDeletionMarker({ reason: 'user' })],
    ['missing requestedAt', () => omit(validDeletionMarker(), 'requestedAt')],
  ];

  for (const [label, build] of invalidMarkers) {
    await expectDenied(`deletionMarker rejects ${label}`, () =>
      userDoc.update({ deletionMarker: build() }),
    );
  }

  await expectAllowed('add valid requested marker', () =>
    userDoc.update({ deletionMarker: validDeletionMarker() }),
  );

  const requestSnapshot = await expectAllowed('read marker', () => userDoc.get());
  const originalRequestedAt = requestSnapshot.data().deletionMarker.requestedAt;

  await expectDenied('marker requestedAt cannot change on update', () =>
    userDoc.update({
      'deletionMarker.requestedAt': firebase.firestore.Timestamp.fromMillis(
        originalRequestedAt.toMillis() + 1000,
      ),
      'deletionMarker.updatedAt': serverTimestamp(),
    }),
  );
  await expectAllowed('marker state update preserving requestedAt', () =>
    userDoc.update({
      'deletionMarker.state': 'failed',
      'deletionMarker.updatedAt': serverTimestamp(),
    }),
  );
  await expectDenied('marker cannot be removed by update', () =>
    userDoc.set({ profile: validProfile() }),
  );
  await expectDenied('marker updatedAt must be server timestamp', () =>
    userDoc.update({
      'deletionMarker.state': 'completed',
      'deletionMarker.updatedAt': clientTimestamp(),
    }),
  );
});

// ---------------------------------------------------------------------------
// Field validation: healthRecords
// ---------------------------------------------------------------------------

test('healthRecords validation enforces ranges, cross-field rule, keys and server timestamps', async () => {
  const records = ownerDb.collection(path(OWNER, 'healthRecords'));

  await expectAllowed('healthRecord accepts lower bounds', () =>
    records
      .doc('min')
      .set(validHealthRecord({ glucoseMgDl: 20, systolic: 60, diastolic: 30 })),
  );
  await expectAllowed('healthRecord accepts upper bounds', () =>
    records
      .doc('max')
      .set(
        validHealthRecord({
          glucoseMgDl: 600,
          systolic: 300,
          diastolic: 200,
          note: 'x'.repeat(500),
        }),
      ),
  );

  const invalidRecords = [
    ['glucose 19', () => validHealthRecord({ glucoseMgDl: 19 })],
    ['glucose 601', () => validHealthRecord({ glucoseMgDl: 601 })],
    ['glucose float', () => validHealthRecord({ glucoseMgDl: 120.5 })],
    ['glucose string', () => validHealthRecord({ glucoseMgDl: '120' })],
    ['systolic 59', () => validHealthRecord({ systolic: 59 })],
    ['systolic 301', () => validHealthRecord({ systolic: 301 })],
    ['diastolic 29', () => validHealthRecord({ diastolic: 29 })],
    ['diastolic 201', () => validHealthRecord({ diastolic: 201 })],
    ['systolic <= diastolic', () => validHealthRecord({ systolic: 80, diastolic: 90 })],
    ['systolic == diastolic', () => validHealthRecord({ systolic: 80, diastolic: 80 })],
    ['note 501 chars', () => validHealthRecord({ note: 'x'.repeat(501) })],
    ['note control character', () => validHealthRecord({ note: 'bad\u0007note' })],
    ['note wrong type', () => validHealthRecord({ note: 42 })],
    ['unknown field', () => validHealthRecord({ extra: true })],
    ['missing diastolic', () => omit(validHealthRecord(), 'diastolic')],
    ['client createdAt timestamp', () =>
      validHealthRecord({ createdAt: clientTimestamp() })],
  ];

  for (const [label, build] of invalidRecords) {
    await expectDenied(`healthRecords rejects ${label}`, () =>
      records.doc().set(build()),
    );
  }

  const recordRef = records.doc('seeded');
  await expectAllowed('seed health record for update checks', () =>
    recordRef.set(validHealthRecord()),
  );
  const created = await recordRef.get();
  const createdAt = created.data().createdAt;

  await expectAllowed('update glucose with createdAt preserved', () =>
    recordRef.update({ glucoseMgDl: 140 }),
  );
  await expectDenied('update cannot change createdAt', () =>
    recordRef.update({
      glucoseMgDl: 140,
      createdAt: firebase.firestore.Timestamp.fromMillis(createdAt.toMillis() + 1000),
    }),
  );
  await expectDenied('update cannot set out-of-range glucose', () =>
    recordRef.update({ glucoseMgDl: 601 }),
  );
  await expectDenied('update cannot add unknown field', () =>
    recordRef.update({ unknownField: 'x' }),
  );
});

// ---------------------------------------------------------------------------
// Field validation: medications + doses
// ---------------------------------------------------------------------------

test('medications validation enforces scheduleTimes, bounds, keys and server timestamps', async () => {
  const medications = ownerDb.collection(path(OWNER, 'medications'));

  await expectAllowed('medication accepts 24 schedule times and upper quantity', () =>
    medications.doc('bounds').set(
      validMedication({ quantity: 10000, scheduleTimes: timeList(24) }),
    ),
  );
  await expectAllowed('medication accepts lower quantity', () =>
    medications.doc('min-qty').set(validMedication({ quantity: 1 })),
  );

  const invalidMedications = [
    ['empty name', () => validMedication({ name: '' })],
    ['name 101 chars', () => validMedication({ name: 'x'.repeat(101) })],
    ['name control character', () => validMedication({ name: 'bad\u0007name' })],
    ['empty doseType', () => validMedication({ doseType: '' })],
    ['doseType 51 chars', () => validMedication({ doseType: 'x'.repeat(51) })],
    ['quantity 0', () => validMedication({ quantity: 0 })],
    ['quantity 10001', () => validMedication({ quantity: 10001 })],
    ['quantity float', () => validMedication({ quantity: 2.5 })],
    ['empty scheduleTimes', () => validMedication({ scheduleTimes: [] })],
    ['schedule time 24:00', () => validMedication({ scheduleTimes: ['24:00'] })],
    ['schedule time 8:00', () => validMedication({ scheduleTimes: ['8:00'] })],
    ['schedule time 08:60', () => validMedication({ scheduleTimes: ['08:60'] })],
    ['schedule time non-string', () => validMedication({ scheduleTimes: [800] })],
    ['scheduleTimes not a list', () => validMedication({ scheduleTimes: '08:00' })],
    ['scheduleTimes 25 items', () => validMedication({ scheduleTimes: timeList(25) })],
    ['active not bool', () => validMedication({ active: 'true' })],
    ['client createdAt timestamp', () =>
      validMedication({ createdAt: clientTimestamp() })],
    ['unknown field', () => validMedication({ extra: true })],
    ['missing scheduleTimes', () => omit(validMedication(), 'scheduleTimes')],
  ];

  for (const [label, build] of invalidMedications) {
    await expectDenied(`medications rejects ${label}`, () =>
      medications.doc().set(build()),
    );
  }

  const medicationRef = medications.doc('editable');
  await expectAllowed('seed medication for update checks', () =>
    medicationRef.set(validMedication()),
  );
  const created = await medicationRef.get();
  const createdAt = created.data().createdAt;

  await expectAllowed('update medication keeping createdAt', () =>
    medicationRef.update({ active: false }),
  );
  await expectDenied('medication update cannot change createdAt', () =>
    medicationRef.update({
      active: true,
      createdAt: firebase.firestore.Timestamp.fromMillis(createdAt.toMillis() + 1000),
    }),
  );
});

test('doses validation enforces dateId, time lists, offset and server timestamps', async () => {
  const medicationRef = ownerDb.doc(path(OWNER, 'medications', 'med-1'));
  await expectAllowed('seed medication for dose tests', () =>
    medicationRef.set(validMedication()),
  );
  const doses = medicationRef.collection('doses');

  await expectAllowed('dose accepts offset -840', () =>
    doses.doc('2026-12-20').set(validDose('2026-12-20', { utcOffsetMinutes: -840 })),
  );
  await expectAllowed('dose accepts offset 840', () =>
    doses.doc('2026-12-21').set(validDose('2026-12-21', { utcOffsetMinutes: 840 })),
  );

  const invalidDoses = [
    ['invalid doc id 2026-1-2', '2026-1-2', () => validDose('2026-1-2')],
    ['dateId mismatch', DATE_ID, () => validDose('2026-12-23')],
    ['dateId wrong type', DATE_ID, () => validDose(DATE_ID, { dateId: 20261224 })],
    ['taken 8:00', DATE_ID, () => validDose(DATE_ID, { taken: ['8:00'] })],
    ['missed 24:00', DATE_ID, () => validDose(DATE_ID, { missed: ['24:00'] })],
    ['taken non-string', DATE_ID, () => validDose(DATE_ID, { taken: [800] })],
    ['taken not a list', DATE_ID, () => validDose(DATE_ID, { taken: '08:00' })],
    ['taken 25 items', DATE_ID, () => validDose(DATE_ID, { taken: timeList(25) })],
    ['offset -841', DATE_ID, () => validDose(DATE_ID, { utcOffsetMinutes: -841 })],
    ['offset 841', DATE_ID, () => validDose(DATE_ID, { utcOffsetMinutes: 841 })],
    ['offset float', DATE_ID, () => validDose(DATE_ID, { utcOffsetMinutes: 420.5 })],
    ['client updatedAt timestamp', DATE_ID, () =>
      validDose(DATE_ID, { updatedAt: clientTimestamp() })],
    ['unknown field', DATE_ID, () => validDose(DATE_ID, { extra: true })],
    ['missing dateId', DATE_ID, () => omit(validDose(DATE_ID), 'dateId')],
    ['missing taken', DATE_ID, () => omit(validDose(DATE_ID), 'taken')],
  ];

  for (const [label, docId, build] of invalidDoses) {
    await expectDenied(`doses rejects ${label}`, () =>
      doses.doc(docId).set(build()),
    );
  }

  const doseRef = doses.doc(DATE_ID);
  await expectAllowed('create dose for update checks', () => doseRef.set(validDose()));
  await expectAllowed('update dose with server updatedAt', () =>
    doseRef.update({ taken: ['20:00'], updatedAt: serverTimestamp() }),
  );
  await expectDenied('dose update requires server updatedAt', () =>
    doseRef.update({ taken: ['08:00'], updatedAt: clientTimestamp() }),
  );
});

// ---------------------------------------------------------------------------
// Field validation: meals, per-day docs, insights, fcmTokens
// ---------------------------------------------------------------------------

test('meals validation enforces enums, ranges, keys and immutable createdAt', async () => {
  const meals = ownerDb.collection(path(OWNER, 'meals'));

  await expectAllowed('meal accepts lower bounds', () =>
    meals.doc('min').set(validMeal({ calories: 0, portion: 0.01 })),
  );
  await expectAllowed('meal accepts upper bounds', () =>
    meals.doc('max').set(validMeal({ calories: 10000, portion: 100 })),
  );

  const invalidMeals = [
    ['calories -1', () => validMeal({ calories: -1 })],
    ['calories 10001', () => validMeal({ calories: 10001 })],
    ['calories float', () => validMeal({ calories: 320.5 })],
    ['portion 0', () => validMeal({ portion: 0 })],
    ['portion -1', () => validMeal({ portion: -1 })],
    ['portion 101', () => validMeal({ portion: 101 })],
    ['type not in enum', () => validMeal({ type: 'brunch' })],
    ['empty foodName', () => validMeal({ foodName: '' })],
    ['foodName 201 chars', () => validMeal({ foodName: 'x'.repeat(201) })],
    ['foodName control character', () => validMeal({ foodName: 'bad\u0007food' })],
    ['empty portionUnit', () => validMeal({ portionUnit: '' })],
    ['portionUnit 31 chars', () => validMeal({ portionUnit: 'x'.repeat(31) })],
    ['client createdAt timestamp', () =>
      validMeal({ createdAt: clientTimestamp() })],
    ['unknown field', () => validMeal({ extra: true })],
    ['missing type', () => omit(validMeal(), 'type')],
  ];

  for (const [label, build] of invalidMeals) {
    await expectDenied(`meals rejects ${label}`, () =>
      meals.doc().set(build()),
    );
  }

  const mealRef = meals.doc('editable');
  await expectAllowed('seed meal for update checks', () => mealRef.set(validMeal()));
  const created = await mealRef.get();
  const createdAt = created.data().createdAt;

  await expectAllowed('update meal with createdAt preserved', () =>
    mealRef.update({ calories: 350 }),
  );
  await expectDenied('meal update cannot change createdAt', () =>
    mealRef.update({
      calories: 350,
      createdAt: firebase.firestore.Timestamp.fromMillis(createdAt.toMillis() + 1000),
    }),
  );
});

test('waterDays validation enforces dateId, totalMl, offset and server updatedAt', async () => {
  const waterDays = ownerDb.collection(path(OWNER, 'waterDays'));

  await expectAllowed('waterDay accepts lower bounds', () =>
    waterDays.doc('2026-12-20').set(validWaterDay({ totalMl: 0, utcOffsetMinutes: -840 })),
  );
  await expectAllowed('waterDay accepts upper bounds', () =>
    waterDays.doc('2026-12-21').set(validWaterDay({ totalMl: 50000, utcOffsetMinutes: 840 })),
  );

  const invalidWaterDays = [
    ['invalid doc id 2026-1-2', '2026-1-2', () => validWaterDay()],
    ['totalMl -1', DATE_ID, () => validWaterDay({ totalMl: -1 })],
    ['totalMl 50001', DATE_ID, () => validWaterDay({ totalMl: 50001 })],
    ['totalMl float', DATE_ID, () => validWaterDay({ totalMl: 1500.5 })],
    ['offset -841', DATE_ID, () => validWaterDay({ utcOffsetMinutes: -841 })],
    ['offset 841', DATE_ID, () => validWaterDay({ utcOffsetMinutes: 841 })],
    ['offset float', DATE_ID, () => validWaterDay({ utcOffsetMinutes: 420.5 })],
    ['client updatedAt timestamp', DATE_ID, () =>
      validWaterDay({ updatedAt: clientTimestamp() })],
    ['unknown field', DATE_ID, () => validWaterDay({ extra: true })],
    ['missing totalMl', DATE_ID, () => omit(validWaterDay(), 'totalMl')],
    ['missing utcOffsetMinutes', DATE_ID, () =>
      omit(validWaterDay(), 'utcOffsetMinutes')],
  ];

  for (const [label, docId, build] of invalidWaterDays) {
    await expectDenied(`waterDays rejects ${label}`, () =>
      waterDays.doc(docId).set(build()),
    );
  }
});

test('activityDays validation enforces exercises, ranges, source and dateId', async () => {
  const activityDays = ownerDb.collection(path(OWNER, 'activityDays'));

  await expectAllowed('activityDay accepts lower bounds without weightKg', () =>
    activityDays.doc('2026-12-20').set(
      omit(
        validActivityDay({
          steps: 0,
          calories: 0,
          exercises: [],
          source: 'healthConnect',
          utcOffsetMinutes: -840,
        }),
        'weightKg',
      ),
    ),
  );
  await expectAllowed('activityDay accepts upper bounds and 10 exercises', () =>
    activityDays.doc('2026-12-21').set(
      validActivityDay({
        steps: 200000,
        calories: 50000,
        weightKg: 500,
        exercises: Array.from({ length: 10 }, (_, index) => ({
          name: `Exercise ${index}`,
          minutes: 1440,
        })),
        utcOffsetMinutes: 840,
      }),
    ),
  );

  const invalidActivityDays = [
    ['invalid doc id 2026-1-2', '2026-1-2', () => validActivityDay()],
    ['steps -1', DATE_ID, () => validActivityDay({ steps: -1 })],
    ['steps 200001', DATE_ID, () => validActivityDay({ steps: 200001 })],
    ['steps float', DATE_ID, () => validActivityDay({ steps: 7500.5 })],
    ['calories -1', DATE_ID, () => validActivityDay({ calories: -1 })],
    ['calories 50001', DATE_ID, () => validActivityDay({ calories: 50001 })],
    ['weightKg 9', DATE_ID, () => validActivityDay({ weightKg: 9 })],
    ['weightKg 501', DATE_ID, () => validActivityDay({ weightKg: 501 })],
    ['11 exercises', DATE_ID, () =>
      validActivityDay({
        exercises: Array.from({ length: 11 }, (_, index) => ({
          name: `Exercise ${index}`,
          minutes: 30,
        })),
      })],
    ['empty exercise name', DATE_ID, () =>
      validActivityDay({ exercises: [{ name: '', minutes: 30 }] })],
    ['exercise minutes 0', DATE_ID, () =>
      validActivityDay({ exercises: [{ name: 'Walk', minutes: 0 }] })],
    ['exercise minutes 1441', DATE_ID, () =>
      validActivityDay({ exercises: [{ name: 'Walk', minutes: 1441 }] })],
    ['exercise unknown key', DATE_ID, () =>
      validActivityDay({
        exercises: [{ name: 'Walk', minutes: 30, extra: true }],
      })],
    ['exercise not a map', DATE_ID, () =>
      validActivityDay({ exercises: ['Walk'] })],
    ['exercises not a list', DATE_ID, () =>
      validActivityDay({ exercises: 'Walk' })],
    ['source not in enum', DATE_ID, () => validActivityDay({ source: 'other' })],
    ['offset -841', DATE_ID, () => validActivityDay({ utcOffsetMinutes: -841 })],
    ['offset 841', DATE_ID, () => validActivityDay({ utcOffsetMinutes: 841 })],
    ['client updatedAt timestamp', DATE_ID, () =>
      validActivityDay({ updatedAt: clientTimestamp() })],
    ['unknown field', DATE_ID, () => validActivityDay({ extra: true })],
    ['missing exercises', DATE_ID, () => omit(validActivityDay(), 'exercises')],
  ];

  for (const [label, docId, build] of invalidActivityDays) {
    await expectDenied(`activityDays rejects ${label}`, () =>
      activityDays.doc(docId).set(build()),
    );
  }
});

test('dailySummaries validation enforces bounds, optional fields, keys and updatedAt', async () => {
  const summaries = ownerDb.collection(path(OWNER, 'dailySummaries'));

  await expectAllowed('dailySummary accepts lower bounds without optional glucose', () =>
    summaries.doc('2026-12-20').set({
      waterMl: 0,
      steps: 0,
      mealsCount: 0,
      dosesTaken: 0,
      dosesDue: 0,
      utcOffsetMinutes: -840,
      updatedAt: serverTimestamp(),
    }),
  );
  await expectAllowed('dailySummary accepts upper bounds', () =>
    summaries.doc('2026-12-21').set(
      validDailySummary({
        glucoseLast: 600,
        glucoseAvg: 600,
        waterMl: 50000,
        steps: 200000,
        mealsCount: 100,
        dosesTaken: 100,
        dosesDue: 100,
        utcOffsetMinutes: 840,
      }),
    ),
  );

  const invalidSummaries = [
    ['invalid doc id 2026-1-2', '2026-1-2', () => validDailySummary()],
    ['glucoseLast 19', DATE_ID, () => validDailySummary({ glucoseLast: 19 })],
    ['glucoseLast 601', DATE_ID, () => validDailySummary({ glucoseLast: 601 })],
    ['glucoseLast float', DATE_ID, () => validDailySummary({ glucoseLast: 120.5 })],
    ['glucoseAvg 19', DATE_ID, () => validDailySummary({ glucoseAvg: 19 })],
    ['glucoseAvg 601', DATE_ID, () => validDailySummary({ glucoseAvg: 601 })],
    ['waterMl -1', DATE_ID, () => validDailySummary({ waterMl: -1 })],
    ['waterMl 50001', DATE_ID, () => validDailySummary({ waterMl: 50001 })],
    ['steps -1', DATE_ID, () => validDailySummary({ steps: -1 })],
    ['steps 200001', DATE_ID, () => validDailySummary({ steps: 200001 })],
    ['mealsCount -1', DATE_ID, () => validDailySummary({ mealsCount: -1 })],
    ['mealsCount 101', DATE_ID, () => validDailySummary({ mealsCount: 101 })],
    ['dosesTaken -1', DATE_ID, () => validDailySummary({ dosesTaken: -1 })],
    ['dosesTaken 101', DATE_ID, () => validDailySummary({ dosesTaken: 101 })],
    ['dosesDue -1', DATE_ID, () => validDailySummary({ dosesDue: -1 })],
    ['dosesDue 101', DATE_ID, () => validDailySummary({ dosesDue: 101 })],
    ['offset -841', DATE_ID, () => validDailySummary({ utcOffsetMinutes: -841 })],
    ['offset 841', DATE_ID, () => validDailySummary({ utcOffsetMinutes: 841 })],
    ['client updatedAt timestamp', DATE_ID, () =>
      validDailySummary({ updatedAt: clientTimestamp() })],
    ['unknown field', DATE_ID, () => validDailySummary({ extra: true })],
    ['missing waterMl', DATE_ID, () => omit(validDailySummary(), 'waterMl')],
  ];

  for (const [label, docId, build] of invalidSummaries) {
    await expectDenied(`dailySummaries rejects ${label}`, () =>
      summaries.doc(docId).set(build()),
    );
  }
});

test('insights and fcmTokens validation enforce text caps and server timestamps', async () => {
  const insightRef = ownerDb.doc(path(OWNER, 'insights', WEEK_ID));
  const tokenRef = ownerDb.doc(path(OWNER, 'fcmTokens', 'token-1'));

  const invalidInsights = [
    ['empty text', () => validInsight({ text: '' })],
    ['text 2001 chars', () => validInsight({ text: 'x'.repeat(2001) })],
    ['text control character', () => validInsight({ text: 'bad\u0007text' })],
    ['text wrong type', () => validInsight({ text: 42 })],
    ['client generatedAt timestamp', () =>
      validInsight({ generatedAt: clientTimestamp() })],
    ['unknown field', () => validInsight({ extra: true })],
    ['missing text', () => omit(validInsight(), 'text')],
  ];
  for (const [label, build] of invalidInsights) {
    await expectDenied(`insights rejects ${label}`, () =>
      insightRef.set(build()),
    );
  }

  const invalidTokens = [
    ['empty token', () => validFcmToken({ token: '' })],
    ['token 4097 chars', () => validFcmToken({ token: 'x'.repeat(4097) })],
    ['empty platform', () => validFcmToken({ platform: '' })],
    ['platform 31 chars', () => validFcmToken({ platform: 'x'.repeat(31) })],
    ['client updatedAt timestamp', () =>
      validFcmToken({ updatedAt: clientTimestamp() })],
    ['unknown field', () => validFcmToken({ extra: true })],
    ['missing token', () => omit(validFcmToken(), 'token')],
  ];
  for (const [label, build] of invalidTokens) {
    await expectDenied(`fcmTokens rejects ${label}`, () =>
      tokenRef.set(build()),
    );
  }

  await expectAllowed('create insight for update checks', () =>
    insightRef.set(validInsight()),
  );
  await expectDenied('insight update requires server generatedAt', () =>
    insightRef.set(validInsight({ generatedAt: clientTimestamp() })),
  );

  await expectAllowed('create fcmToken for update checks', () =>
    tokenRef.set(validFcmToken()),
  );
  await expectDenied('fcmToken update requires server updatedAt', () =>
    tokenRef.set(validFcmToken({ updatedAt: clientTimestamp() })),
  );
});

// ---------------------------------------------------------------------------
// predictions read-only, adminAuditLogs and default deny
// ---------------------------------------------------------------------------

test('predictions are client-read-only', async () => {
  const predictionPath = path(OWNER, 'predictions', 'pred-1');
  await adminSet(predictionPath, {
    inputs: {
      age: 45,
      glucose: 132,
      systolic: 128,
      diastolic: 82,
      bmi: 27.4,
      pregnancies: 2,
      familyHistory: true,
    },
    imputed: [],
    probability: 0.63,
    label: 'higher',
    modelVersion: 'pima-subset-1.0.0',
    createdAt: firebase.firestore.Timestamp.fromMillis(Date.now()),
  });
  const predictionData = {
    inputs: {
      age: 45,
      glucose: 132,
      systolic: 128,
      diastolic: 82,
      bmi: 27.4,
      familyHistory: false,
    },
    imputed: ['pregnancies'],
    probability: 0.28,
    label: 'lower',
    modelVersion: 'pima-subset-1.0.0',
    createdAt: serverTimestamp(),
  };

  const snapshot = await expectAllowed('owner reads own prediction', () =>
    ownerDb.doc(predictionPath).get(),
  );
  assert.equal(snapshot.exists, true);
  assert.equal(snapshot.data().label, 'higher');

  await expectAllowed('owner queries own predictions', () =>
    ownerDb
      .collection(path(OWNER, 'predictions'))
      .orderBy('createdAt', 'desc')
      .limit(20)
      .get(),
  );

  await expectDenied('owner creates prediction', () =>
    ownerDb.doc(path(OWNER, 'predictions', 'pred-2')).set(predictionData),
  );
  await expectDenied('owner updates prediction', () =>
    ownerDb.doc(predictionPath).update({ label: 'tampered' }),
  );
  await expectDenied('owner deletes prediction', () =>
    ownerDb.doc(predictionPath).delete(),
  );
  await expectDenied('other reads owner prediction', () =>
    otherDb.doc(predictionPath).get(),
  );
  await expectDenied('other creates owner prediction', () =>
    otherDb.doc(path(OWNER, 'predictions', 'pred-2')).set(predictionData),
  );
  await expectDenied('anonymous reads owner prediction', () =>
    anonDb.doc(predictionPath).get(),
  );
});

test('adminAuditLogs and unknown paths are default-denied', async () => {
  await adminSet('adminAuditLogs/log-1', {
    actorUid: 'demo-admin-uid',
    action: 'claims.grant',
    target: `users/${OWNER}`,
    result: 'success',
    at: firebase.firestore.Timestamp.fromMillis(Date.now()),
  });
  const auditPath = 'adminAuditLogs/log-1';

  await expectDenied('owner reads adminAuditLogs', () =>
    ownerDb.doc(auditPath).get(),
  );
  await expectDenied('owner writes adminAuditLogs', () =>
    ownerDb.doc('adminAuditLogs/log-2').set({ action: 'tamper' }),
  );
  await expectDenied('owner updates adminAuditLogs', () =>
    ownerDb.doc(auditPath).update({ result: 'tampered' }),
  );
  await expectDenied('owner deletes adminAuditLogs', () =>
    ownerDb.doc(auditPath).delete(),
  );
  await expectDenied('other reads adminAuditLogs', () =>
    otherDb.doc(auditPath).get(),
  );

  await expectDenied('owner reads unknown top-level collection', () =>
    ownerDb.doc('system/config').get(),
  );
  await expectDenied('owner writes unknown top-level collection', () =>
    ownerDb.doc('system/config').set({ value: 1 }),
  );
  await expectDenied('owner reads unknown subcollection', () =>
    ownerDb.doc(path(OWNER, 'notes', 'note-1')).get(),
  );
  await expectDenied('owner writes unknown subcollection', () =>
    ownerDb.doc(path(OWNER, 'notes', 'note-1')).set({ text: 'hello' }),
  );
  await expectDenied('owner reads nested path under healthRecords', () =>
    ownerDb.doc(path(OWNER, 'healthRecords', 'r1', 'comments', 'c1')).get(),
  );
  await expectDenied('owner writes nested path under healthRecords', () =>
    ownerDb
      .doc(path(OWNER, 'healthRecords', 'r1', 'comments', 'c1'))
      .set({ text: 'hello' }),
  );
  await expectDenied('owner lists all users', () =>
    ownerDb.collection('users').get(),
  );
});
