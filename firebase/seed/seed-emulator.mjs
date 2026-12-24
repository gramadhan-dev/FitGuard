/**
 * Emulator-only Firestore seed (prompt 03-01, DATABASE.md §1).
 *
 * Creates a demo user tree covering every collection/subcollection in
 * DATABASE.md §1, plus a second demo account carrying `deletionMarker` and a
 * root-level `adminAuditLogs` entry. Never run against a real Firebase
 * project: `connectToEmulator` requires a `demo-*` emulator project.
 *
 * Every timestamp field is written with Firestore `FieldValue.serverTimestamp()`;
 * per-day document ids use `dateId` (`YYYY-MM-DD`, see `schema.mjs`).
 */
import { FieldValue } from 'firebase-admin/firestore';
import { connectToEmulator } from './emulator-connection.mjs';
import {
  COLLECTIONS as C,
  DATE_ID_FORMAT,
  formatDateId,
  utcOffsetMinutes,
} from './schema.mjs';
import {
  DELETING_USER,
  DEMO_INSIGHT_WEEK_ID,
  DEMO_USER,
  EMULATOR_ONLY_DEMO_PASSWORD,
} from './demo-fixtures.mjs';

const DEMO_ADMIN_UID = 'demo-admin-uid';

const userRoot = (uid) => `${C.users}/${uid}`;

const now = new Date();
const dateId = formatDateId(now);
const offsetMinutes = utcOffsetMinutes(now);

function demoProfile(displayName) {
  return {
    name: displayName,
    birthYear: 1981,
    sex: 'female',
    heightCm: 162.5,
    weightKg: 70.4,
    diabetesStatus: 'none',
    goals: { waterMl: 2000, steps: 8000 },
    prefs: { largeText: false, language: 'id', notifEnabled: true },
  };
}

async function clearPreviousRun(db, auth) {
  for (const account of [DEMO_USER, DELETING_USER]) {
    try {
      await auth.deleteUser(account.uid);
    } catch (error) {
      if (error.code !== 'auth/user-not-found') {
        throw error;
      }
    }
    await db.recursiveDelete(db.doc(userRoot(account.uid)));
  }
  await db.recursiveDelete(db.collection(C.adminAuditLogs));
}

async function createDemoAccounts(auth) {
  await auth.createUser({
    uid: DEMO_USER.uid,
    email: DEMO_USER.email,
    displayName: DEMO_USER.displayName,
    emailVerified: true,
    password: EMULATOR_ONLY_DEMO_PASSWORD,
  });
  await auth.createUser({
    uid: DELETING_USER.uid,
    email: DELETING_USER.email,
    displayName: DELETING_USER.displayName,
    emailVerified: true,
    password: EMULATOR_ONLY_DEMO_PASSWORD,
  });
}

function buildWrites(db) {
  const batch = db.batch();
  let documents = 0;
  const set = (ref, data) => {
    batch.set(ref, data);
    documents += 1;
  };

  const demoUser = userRoot(DEMO_USER.uid);
  const deletingUser = userRoot(DELETING_USER.uid);

  // users/{uid} document: `profile` map (DATABASE.md §1).
  set(db.doc(demoUser), { profile: demoProfile(DEMO_USER.displayName) });

  // users/{uid} document: `profile` + `deletionMarker` maps (state machine fixture).
  set(db.doc(deletingUser), {
    profile: demoProfile(DELETING_USER.displayName),
    deletionMarker: {
      state: 'requested',
      requestedAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    },
  });

  // healthRecords/{autoId}: one with optional `note`, one without.
  const healthRecords = db.collection(`${demoUser}/${C.healthRecords}`);
  set(healthRecords.doc(), {
    glucoseMgDl: 132,
    systolic: 128,
    diastolic: 82,
    note: 'Before breakfast',
    createdAt: FieldValue.serverTimestamp(),
  });
  set(healthRecords.doc(), {
    glucoseMgDl: 118,
    systolic: 122,
    diastolic: 78,
    createdAt: FieldValue.serverTimestamp(),
  });

  // medications/{autoId} + doses/{dateId}.
  const medicationRef = db.collection(`${demoUser}/${C.medications}`).doc();
  set(medicationRef, {
    name: 'Metformin',
    doseType: 'tablet',
    quantity: 30,
    scheduleTimes: ['08:00', '20:00'],
    active: true,
    createdAt: FieldValue.serverTimestamp(),
  });
  set(medicationRef.collection(C.doses).doc(dateId), {
    dateId,
    taken: ['08:00'],
    missed: ['20:00'],
    utcOffsetMinutes: offsetMinutes,
    updatedAt: FieldValue.serverTimestamp(),
  });

  // meals/{autoId} (covers two meal types).
  const meals = db.collection(`${demoUser}/${C.meals}`);
  set(meals.doc(), {
    type: 'breakfast',
    foodName: 'Oatmeal with banana',
    calories: 320,
    portion: 1.5,
    portionUnit: 'bowl',
    createdAt: FieldValue.serverTimestamp(),
  });
  set(meals.doc(), {
    type: 'lunch',
    foodName: 'Grilled chicken rice',
    calories: 520,
    portion: 1.25,
    portionUnit: 'plate',
    createdAt: FieldValue.serverTimestamp(),
  });

  // waterDays/{dateId}.
  set(db.doc(`${demoUser}/${C.waterDays}/${dateId}`), {
    totalMl: 1500,
    utcOffsetMinutes: offsetMinutes,
    updatedAt: FieldValue.serverTimestamp(),
  });

  // activityDays/{dateId}.
  set(db.doc(`${demoUser}/${C.activityDays}/${dateId}`), {
    steps: 7500,
    calories: 310,
    weightKg: 70.4,
    exercises: [{ name: 'Brisk walk', minutes: 30 }],
    source: 'manual',
    utcOffsetMinutes: offsetMinutes,
    updatedAt: FieldValue.serverTimestamp(),
  });

  // dailySummaries/{dateId}.
  set(db.doc(`${demoUser}/${C.dailySummaries}/${dateId}`), {
    glucoseLast: 118,
    glucoseAvg: 125,
    waterMl: 1500,
    steps: 7500,
    mealsCount: 2,
    dosesTaken: 1,
    dosesDue: 2,
    utcOffsetMinutes: offsetMinutes,
    updatedAt: FieldValue.serverTimestamp(),
  });

  // predictions/{autoId}: one with `pregnancies`, one with it imputed.
  const predictions = db.collection(`${demoUser}/${C.predictions}`);
  set(predictions.doc(), {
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
    createdAt: FieldValue.serverTimestamp(),
  });
  set(predictions.doc(), {
    inputs: {
      age: 45,
      glucose: 104,
      systolic: 120,
      diastolic: 78,
      bmi: 27.4,
      familyHistory: false,
    },
    imputed: ['pregnancies'],
    probability: 0.28,
    label: 'lower',
    modelVersion: 'pima-subset-1.0.0',
    createdAt: FieldValue.serverTimestamp(),
  });

  // insights/{weekId}.
  set(db.doc(`${demoUser}/${C.insights}/${DEMO_INSIGHT_WEEK_ID}`), {
    text: 'Rata-rata glukosa minggu ini stabil dibanding minggu lalu.',
    generatedAt: FieldValue.serverTimestamp(),
  });

  // fcmTokens/{tokenId}.
  set(db.collection(`${demoUser}/${C.fcmTokens}`).doc(), {
    token: 'emulator-demo-fcm-token',
    platform: 'android',
    updatedAt: FieldValue.serverTimestamp(),
  });

  // Root-level adminAuditLogs/{autoId} (backend-only; no health payloads).
  set(db.collection(C.adminAuditLogs).doc(), {
    actorUid: DEMO_ADMIN_UID,
    action: 'claims.grant',
    target: `users/${DEMO_USER.uid}`,
    result: 'success',
    at: FieldValue.serverTimestamp(),
  });

  return { batch, documents };
}

async function main() {
  const { app, db, auth, projectId } = connectToEmulator();

  try {
    await clearPreviousRun(db, auth);
    await createDemoAccounts(auth);
    const { batch, documents } = buildWrites(db);
    await batch.commit();

    console.log(`Seeded Firebase Emulator project "${projectId}"`);
    console.log(`Auth users: ${DEMO_USER.email} (uid=${DEMO_USER.uid}), ${DELETING_USER.email} (uid=${DELETING_USER.uid})`);
    console.log(`dateId: ${dateId} (${DATE_ID_FORMAT}), utcOffsetMinutes: ${offsetMinutes}`);
    console.log(`Firestore documents written: ${documents}`);
  } finally {
    await app.delete();
  }
}

await main();
