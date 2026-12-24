/**
 * Emulator-only verifier (prompt 03-01): reads the seeded emulator data back
 * and asserts the tree matches DATABASE.md §1 — collection/subcollection
 * names, document ids, field sets/types/enums, and fresh server timestamps.
 *
 * Prints the observed tree and exits non-zero on any mismatch.
 */
import { connectToEmulator } from './emulator-connection.mjs';
import {
  COLLECTIONS as C,
  DATE_ID_FORMAT,
  DATE_ID_PATTERN,
  ENUMS,
  TIME_OF_DAY_PATTERN,
  USER_SUBCOLLECTIONS,
} from './schema.mjs';
import { DELETING_USER, DEMO_INSIGHT_WEEK_ID, DEMO_USER } from './demo-fixtures.mjs';

const errors = [];
const nowMs = Date.now();
let timestampsChecked = 0;
let documentsChecked = 0;

function fail(message) {
  errors.push(message);
}
function expect(condition, message) {
  if (!condition) fail(message);
}
function isMap(value) {
  return (
    typeof value === 'object' &&
    value !== null &&
    !Array.isArray(value) &&
    typeof value.toDate !== 'function'
  );
}
function isTimestamp(value) {
  return (
    typeof value === 'object' &&
    value !== null &&
    typeof value.toDate === 'function' &&
    typeof value.seconds === 'number' &&
    typeof value.nanoseconds === 'number'
  );
}

function checkKeys(label, value, required, optional = []) {
  if (!isMap(value)) {
    fail(`${label}: expected a map`);
    return;
  }
  const allowed = new Set([...required, ...optional]);
  for (const key of required) {
    if (!(key in value)) fail(`${label}: missing field "${key}"`);
  }
  for (const key of Object.keys(value)) {
    if (!allowed.has(key)) fail(`${label}: unexpected field "${key}"`);
  }
}
function checkString(label, value) {
  expect(typeof value === 'string' && value.length > 0, `${label}: expected non-empty string`);
}
function checkInt(label, value) {
  expect(Number.isInteger(value), `${label}: expected int`);
}
function checkNumber(label, value) {
  expect(typeof value === 'number' && Number.isFinite(value), `${label}: expected number`);
}
function checkBool(label, value) {
  expect(typeof value === 'boolean', `${label}: expected bool`);
}
function checkEnum(label, value, allowed) {
  expect(allowed.includes(value), `${label}: "${String(value)}" not in [${allowed.join(', ')}]`);
}
function checkStringArray(label, value, { pattern } = {}) {
  if (!Array.isArray(value)) {
    fail(`${label}: expected string[]`);
    return;
  }
  for (const [index, item] of value.entries()) {
    expect(typeof item === 'string', `${label}[${index}]: expected string`);
    if (pattern && typeof item === 'string') {
      expect(pattern.test(item), `${label}[${index}]: "${item}" does not match ${pattern}`);
    }
  }
}
function checkTimestamp(label, value) {
  if (!isTimestamp(value)) {
    fail(`${label}: expected timestamp`);
    return;
  }
  timestampsChecked += 1;
  const ms = value.toDate().getTime();
  expect(
    ms > nowMs - 15 * 60 * 1000 && ms <= nowMs + 60 * 1000,
    `${label}: timestamp is not fresh (${new Date(ms).toISOString()})`,
  );
}

function validateProfile(label, profile) {
  checkKeys(label, profile, [
    'name',
    'birthYear',
    'sex',
    'heightCm',
    'weightKg',
    'diabetesStatus',
    'goals',
    'prefs',
  ]);
  if (!isMap(profile)) return;
  checkString(`${label}.name`, profile.name);
  checkInt(`${label}.birthYear`, profile.birthYear);
  checkEnum(`${label}.sex`, profile.sex, ENUMS.sex);
  checkNumber(`${label}.heightCm`, profile.heightCm);
  checkNumber(`${label}.weightKg`, profile.weightKg);
  checkEnum(`${label}.diabetesStatus`, profile.diabetesStatus, ENUMS.diabetesStatus);
  checkKeys(`${label}.goals`, profile.goals, ['waterMl', 'steps']);
  if (isMap(profile.goals)) {
    checkInt(`${label}.goals.waterMl`, profile.goals.waterMl);
    checkInt(`${label}.goals.steps`, profile.goals.steps);
  }
  checkKeys(`${label}.prefs`, profile.prefs, ['largeText', 'language', 'notifEnabled']);
  if (isMap(profile.prefs)) {
    checkBool(`${label}.prefs.largeText`, profile.prefs.largeText);
    checkEnum(`${label}.prefs.language`, profile.prefs.language, ENUMS.language);
    checkBool(`${label}.prefs.notifEnabled`, profile.prefs.notifEnabled);
  }
}

function validateDeletionMarker(label, marker) {
  checkKeys(label, marker, ['state', 'requestedAt', 'updatedAt']);
  if (!isMap(marker)) return;
  checkEnum(`${label}.state`, marker.state, ENUMS.deletionState);
  checkTimestamp(`${label}.requestedAt`, marker.requestedAt);
  checkTimestamp(`${label}.updatedAt`, marker.updatedAt);
}

function checkDateId(label, id) {
  expect(DATE_ID_PATTERN.test(id), `${label}: document id "${id}" is not ${DATE_ID_FORMAT}`);
}

function validateHealthRecord(label, data) {
  checkKeys(label, data, ['glucoseMgDl', 'systolic', 'diastolic', 'createdAt'], ['note']);
  checkInt(`${label}.glucoseMgDl`, data.glucoseMgDl);
  if (Number.isInteger(data.glucoseMgDl)) {
    expect(
      data.glucoseMgDl >= 20 && data.glucoseMgDl <= 600,
      `${label}.glucoseMgDl: out of range 20-600`,
    );
  }
  checkInt(`${label}.systolic`, data.systolic);
  checkInt(`${label}.diastolic`, data.diastolic);
  if ('note' in data) checkString(`${label}.note`, data.note);
  checkTimestamp(`${label}.createdAt`, data.createdAt);
}

function validateMedication(label, data) {
  checkKeys(label, data, ['name', 'doseType', 'quantity', 'scheduleTimes', 'active', 'createdAt']);
  checkString(`${label}.name`, data.name);
  checkString(`${label}.doseType`, data.doseType);
  checkInt(`${label}.quantity`, data.quantity);
  checkStringArray(`${label}.scheduleTimes`, data.scheduleTimes, {
    pattern: TIME_OF_DAY_PATTERN,
  });
  checkBool(`${label}.active`, data.active);
  checkTimestamp(`${label}.createdAt`, data.createdAt);
}

function validateDose(label, id, data) {
  checkDateId(label, id);
  checkKeys(label, data, ['dateId', 'taken', 'missed', 'utcOffsetMinutes', 'updatedAt']);
  expect(data.dateId === id, `${label}.dateId: expected "${id}"`);
  checkStringArray(`${label}.taken`, data.taken, { pattern: TIME_OF_DAY_PATTERN });
  checkStringArray(`${label}.missed`, data.missed, { pattern: TIME_OF_DAY_PATTERN });
  checkInt(`${label}.utcOffsetMinutes`, data.utcOffsetMinutes);
  checkTimestamp(`${label}.updatedAt`, data.updatedAt);
}

function validateMeal(label, data) {
  checkKeys(label, data, ['type', 'foodName', 'calories', 'portion', 'portionUnit', 'createdAt']);
  checkEnum(`${label}.type`, data.type, ENUMS.mealType);
  checkString(`${label}.foodName`, data.foodName);
  checkInt(`${label}.calories`, data.calories);
  checkNumber(`${label}.portion`, data.portion);
  checkString(`${label}.portionUnit`, data.portionUnit);
  checkTimestamp(`${label}.createdAt`, data.createdAt);
}

function validateWaterDay(label, id, data) {
  checkDateId(label, id);
  checkKeys(label, data, ['totalMl', 'utcOffsetMinutes', 'updatedAt']);
  checkInt(`${label}.totalMl`, data.totalMl);
  checkInt(`${label}.utcOffsetMinutes`, data.utcOffsetMinutes);
  checkTimestamp(`${label}.updatedAt`, data.updatedAt);
}

function validateActivityDay(label, id, data) {
  checkDateId(label, id);
  checkKeys(
    label,
    data,
    ['steps', 'calories', 'exercises', 'source', 'utcOffsetMinutes', 'updatedAt'],
    ['weightKg'],
  );
  checkInt(`${label}.steps`, data.steps);
  checkInt(`${label}.calories`, data.calories);
  if ('weightKg' in data) checkNumber(`${label}.weightKg`, data.weightKg);
  expect(Array.isArray(data.exercises), `${label}.exercises: expected array`);
  if (Array.isArray(data.exercises)) {
    for (const [index, exercise] of data.exercises.entries()) {
      const exerciseLabel = `${label}.exercises[${index}]`;
      checkKeys(exerciseLabel, exercise, ['name', 'minutes']);
      if (!isMap(exercise)) continue;
      checkString(`${exerciseLabel}.name`, exercise.name);
      checkInt(`${exerciseLabel}.minutes`, exercise.minutes);
    }
  }
  checkEnum(`${label}.source`, data.source, ENUMS.activitySource);
  checkInt(`${label}.utcOffsetMinutes`, data.utcOffsetMinutes);
  checkTimestamp(`${label}.updatedAt`, data.updatedAt);
}

function validateDailySummary(label, id, data) {
  checkDateId(label, id);
  checkKeys(
    label,
    data,
    ['waterMl', 'steps', 'mealsCount', 'dosesTaken', 'dosesDue', 'utcOffsetMinutes', 'updatedAt'],
    ['glucoseLast', 'glucoseAvg'],
  );
  if ('glucoseLast' in data) checkInt(`${label}.glucoseLast`, data.glucoseLast);
  if ('glucoseAvg' in data) checkNumber(`${label}.glucoseAvg`, data.glucoseAvg);
  checkInt(`${label}.waterMl`, data.waterMl);
  checkInt(`${label}.steps`, data.steps);
  checkInt(`${label}.mealsCount`, data.mealsCount);
  checkInt(`${label}.dosesTaken`, data.dosesTaken);
  checkInt(`${label}.dosesDue`, data.dosesDue);
  checkInt(`${label}.utcOffsetMinutes`, data.utcOffsetMinutes);
  checkTimestamp(`${label}.updatedAt`, data.updatedAt);
}

function validatePrediction(label, data) {
  checkKeys(label, data, ['inputs', 'imputed', 'probability', 'label', 'modelVersion', 'createdAt']);
  checkKeys(
    `${label}.inputs`,
    data.inputs,
    ['age', 'glucose', 'systolic', 'diastolic', 'bmi', 'familyHistory'],
    ['pregnancies'],
  );
  if (isMap(data.inputs)) {
    checkNumber(`${label}.inputs.age`, data.inputs.age);
    checkNumber(`${label}.inputs.glucose`, data.inputs.glucose);
    checkNumber(`${label}.inputs.systolic`, data.inputs.systolic);
    checkNumber(`${label}.inputs.diastolic`, data.inputs.diastolic);
    checkNumber(`${label}.inputs.bmi`, data.inputs.bmi);
    if ('pregnancies' in data.inputs) {
      checkInt(`${label}.inputs.pregnancies`, data.inputs.pregnancies);
    }
    checkBool(`${label}.inputs.familyHistory`, data.inputs.familyHistory);
  }
  checkStringArray(`${label}.imputed`, data.imputed);
  if (Array.isArray(data.imputed)) {
    for (const flag of data.imputed) {
      expect(flag === 'pregnancies', `${label}.imputed: unexpected flag "${String(flag)}"`);
    }
  }
  checkNumber(`${label}.probability`, data.probability);
  if (typeof data.probability === 'number') {
    expect(
      data.probability >= 0 && data.probability <= 1,
      `${label}.probability: out of range 0-1`,
    );
  }
  checkString(`${label}.label`, data.label);
  checkString(`${label}.modelVersion`, data.modelVersion);
  checkTimestamp(`${label}.createdAt`, data.createdAt);
}

function validateInsight(label, data) {
  checkKeys(label, data, ['text', 'generatedAt']);
  checkString(`${label}.text`, data.text);
  checkTimestamp(`${label}.generatedAt`, data.generatedAt);
}

function validateFcmToken(label, data) {
  checkKeys(label, data, ['token', 'platform', 'updatedAt']);
  checkString(`${label}.token`, data.token);
  checkString(`${label}.platform`, data.platform);
  checkTimestamp(`${label}.updatedAt`, data.updatedAt);
}

function validateAdminAuditLog(label, data) {
  checkKeys(label, data, ['actorUid', 'action', 'target', 'result', 'at']);
  checkString(`${label}.actorUid`, data.actorUid);
  checkString(`${label}.action`, data.action);
  checkString(`${label}.target`, data.target);
  checkString(`${label}.result`, data.result);
  checkTimestamp(`${label}.at`, data.at);
}

async function readCollection(db, path) {
  const snapshot = await db.collection(path).get();
  return snapshot.docs.map((doc) => ({ id: doc.id, data: doc.data() }));
}

function fieldSummary(data) {
  return `{${Object.keys(data).join(', ')}}`;
}

async function main() {
  const { app, db, auth, projectId } = connectToEmulator();
  const tree = [];

  try {
    // --- Auth documents match the Firestore user ids (DATABASE.md §1) ---
    for (const account of [DEMO_USER, DELETING_USER]) {
      try {
        const record = await auth.getUser(account.uid);
        expect(record.email === account.email, `auth/${account.uid}: email mismatch`);
        expect(record.emailVerified === true, `auth/${account.uid}: email not verified`);
      } catch (error) {
        fail(`auth/${account.uid}: ${error.message}`);
      }
    }

    // --- Root collections ---
    const rootCollections = (await db.listCollections()).map((collection) => collection.id).sort();
    const expectedRoot = [C.adminAuditLogs, C.users].sort();
    expect(
      rootCollections.join(',') === expectedRoot.join(','),
      `root collections: expected [${expectedRoot.join(', ')}], got [${rootCollections.join(', ')}]`,
    );
    tree.push(`${projectId} (Firebase Emulator Suite)`);

    // --- users collection: demo accounts ---
    const userDocs = await readCollection(db, C.users);
    documentsChecked += userDocs.length;
    const userIds = userDocs.map((doc) => doc.id).sort();
    const expectedUserIds = [DEMO_USER.uid, DELETING_USER.uid].sort();
    expect(
      userIds.join(',') === expectedUserIds.join(','),
      `users: expected documents [${expectedUserIds.join(', ')}], got [${userIds.join(', ')}]`,
    );
    tree.push(`users (${userDocs.length} documents)`);

    for (const { id, data } of userDocs.sort((a, b) => a.id.localeCompare(b.id))) {
      const label = `users/${id}`;
      if (id === DEMO_USER.uid) {
        checkKeys(label, data, ['profile']);
        validateProfile(`${label}.profile`, data.profile);
      } else if (id === DELETING_USER.uid) {
        checkKeys(label, data, ['profile', 'deletionMarker']);
        validateProfile(`${label}.profile`, data.profile);
        validateDeletionMarker(`${label}.deletionMarker`, data.deletionMarker);
      }
      tree.push(`  ${label} ${fieldSummary(data)}`);
    }

    // --- Subcollections of the primary demo user ---
    const demoUserPath = `${C.users}/${DEMO_USER.uid}`;
    const demoSubcollections = (await db.doc(demoUserPath).listCollections())
      .map((collection) => collection.id)
      .sort();
    const expectedSubcollections = [...USER_SUBCOLLECTIONS].sort();
    expect(
      demoSubcollections.join(',') === expectedSubcollections.join(','),
      `${demoUserPath}: expected subcollections [${expectedSubcollections.join(', ')}], ` +
        `got [${demoSubcollections.join(', ')}]`,
    );

    const healthRecords = await readCollection(db, `${demoUserPath}/${C.healthRecords}`);
    expect(healthRecords.length >= 2, `${demoUserPath}/${C.healthRecords}: expected >= 2 documents`);
    for (const { id, data } of healthRecords) {
      const label = `${demoUserPath}/${C.healthRecords}/${id}`;
      validateHealthRecord(label, data);
      documentsChecked += 1;
    }
    tree.push(`  ${demoUserPath}/${C.healthRecords} (${healthRecords.length} documents)`);

    const medications = await readCollection(db, `${demoUserPath}/${C.medications}`);
    expect(medications.length >= 1, `${demoUserPath}/${C.medications}: expected >= 1 document`);
    tree.push(`  ${demoUserPath}/${C.medications} (${medications.length} documents)`);
    for (const { id, data } of medications) {
      const label = `${demoUserPath}/${C.medications}/${id}`;
      validateMedication(label, data);
      documentsChecked += 1;
      tree.push(`    ${label} ${fieldSummary(data)}`);

      const doses = await readCollection(db, `${label}/${C.doses}`);
      expect(doses.length >= 1, `${label}/${C.doses}: expected >= 1 document`);
      tree.push(`      ${label}/${C.doses} (${doses.length} documents)`);
      for (const dose of doses) {
        validateDose(`${label}/${C.doses}/${dose.id}`, dose.id, dose.data);
        documentsChecked += 1;
        tree.push(`        ${label}/${C.doses}/${dose.id} ${fieldSummary(dose.data)}`);
      }
    }

    const meals = await readCollection(db, `${demoUserPath}/${C.meals}`);
    expect(meals.length >= 1, `${demoUserPath}/${C.meals}: expected >= 1 document`);
    for (const { id, data } of meals) {
      validateMeal(`${demoUserPath}/${C.meals}/${id}`, data);
      documentsChecked += 1;
    }
    tree.push(`  ${demoUserPath}/${C.meals} (${meals.length} documents)`);

    const waterDays = await readCollection(db, `${demoUserPath}/${C.waterDays}`);
    expect(waterDays.length >= 1, `${demoUserPath}/${C.waterDays}: expected >= 1 document`);
    for (const { id, data } of waterDays) {
      validateWaterDay(`${demoUserPath}/${C.waterDays}/${id}`, id, data);
      documentsChecked += 1;
      tree.push(`  ${demoUserPath}/${C.waterDays}/${id} ${fieldSummary(data)}`);
    }

    const activityDays = await readCollection(db, `${demoUserPath}/${C.activityDays}`);
    expect(activityDays.length >= 1, `${demoUserPath}/${C.activityDays}: expected >= 1 document`);
    for (const { id, data } of activityDays) {
      validateActivityDay(`${demoUserPath}/${C.activityDays}/${id}`, id, data);
      documentsChecked += 1;
      tree.push(`  ${demoUserPath}/${C.activityDays}/${id} ${fieldSummary(data)}`);
    }

    const dailySummaries = await readCollection(db, `${demoUserPath}/${C.dailySummaries}`);
    expect(
      dailySummaries.length >= 1,
      `${demoUserPath}/${C.dailySummaries}: expected >= 1 document`,
    );
    for (const { id, data } of dailySummaries) {
      validateDailySummary(`${demoUserPath}/${C.dailySummaries}/${id}`, id, data);
      documentsChecked += 1;
      tree.push(`  ${demoUserPath}/${C.dailySummaries}/${id} ${fieldSummary(data)}`);
    }

    const predictions = await readCollection(db, `${demoUserPath}/${C.predictions}`);
    expect(predictions.length >= 2, `${demoUserPath}/${C.predictions}: expected >= 2 documents`);
    for (const { id, data } of predictions) {
      validatePrediction(`${demoUserPath}/${C.predictions}/${id}`, data);
      documentsChecked += 1;
      tree.push(`  ${demoUserPath}/${C.predictions}/${id} ${fieldSummary(data)}`);
    }

    const insights = await readCollection(db, `${demoUserPath}/${C.insights}`);
    expect(insights.length >= 1, `${demoUserPath}/${C.insights}: expected >= 1 document`);
    expect(
      insights.some((doc) => doc.id === DEMO_INSIGHT_WEEK_ID),
      `${demoUserPath}/${C.insights}: expected demo weekId "${DEMO_INSIGHT_WEEK_ID}"`,
    );
    for (const { id, data } of insights) {
      validateInsight(`${demoUserPath}/${C.insights}/${id}`, data);
      documentsChecked += 1;
      tree.push(`  ${demoUserPath}/${C.insights}/${id} ${fieldSummary(data)}`);
    }

    const fcmTokens = await readCollection(db, `${demoUserPath}/${C.fcmTokens}`);
    expect(fcmTokens.length >= 1, `${demoUserPath}/${C.fcmTokens}: expected >= 1 document`);
    for (const { id, data } of fcmTokens) {
      validateFcmToken(`${demoUserPath}/${C.fcmTokens}/${id}`, data);
      documentsChecked += 1;
      tree.push(`  ${demoUserPath}/${C.fcmTokens}/${id} ${fieldSummary(data)}`);
    }

    // --- The deleting demo user carries only the marker fixture (map fields) ---
    const deletingSubcollections = await db
      .doc(`${C.users}/${DELETING_USER.uid}`)
      .listCollections();
    expect(
      deletingSubcollections.length === 0,
      `${C.users}/${DELETING_USER.uid}: expected no subcollections, got ` +
        `[${deletingSubcollections.map((collection) => collection.id).join(', ')}]`,
    );

    // --- Root-level adminAuditLogs (backend-only) ---
    const auditLogs = await readCollection(db, C.adminAuditLogs);
    expect(auditLogs.length >= 1, `${C.adminAuditLogs}: expected >= 1 document`);
    for (const { id, data } of auditLogs) {
      validateAdminAuditLog(`${C.adminAuditLogs}/${id}`, data);
      documentsChecked += 1;
      tree.push(`${C.adminAuditLogs}/${id} ${fieldSummary(data)}`);
    }
  } finally {
    await app.delete();
  }

  console.log(tree.join('\n'));

  if (errors.length > 0) {
    console.error(`\nVERIFY FAILED — ${errors.length} mismatch(es):`);
    for (const error of errors) console.error(` - ${error}`);
    process.exitCode = 1;
    return;
  }

  console.log(
    `\nVERIFY OK — emulator tree matches DATABASE.md §1 ` +
      `(${documentsChecked} documents checked, ${timestampsChecked} server timestamps fresh).`,
  );
}

await main();
