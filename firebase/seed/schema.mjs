/**
 * Firestore schema constants for FitGuard (source of truth: DATABASE.md §1).
 *
 * Doc-first: change DATABASE.md before changing a collection name, field name,
 * enum value, or date key format here.
 */

/**
 * `dateId` document-id format for every per-day document
 * (`medications/{id}/doses`, `waterDays`, `activityDays`, `dailySummaries`).
 * Uses the device-local calendar date (DATABASE.md §1).
 */
export const DATE_ID_FORMAT = 'YYYY-MM-DD';

/** Matches a `dateId` document id exactly (`DATE_ID_FORMAT`). */
export const DATE_ID_PATTERN = /^\d{4}-\d{2}-\d{2}$/;

/** `HH:mm` 24-hour schedule/medication-dose time format (DATABASE.md §1). */
export const TIME_OF_DAY_PATTERN = /^([01]\d|2[0-3]):[0-5]\d$/;

/**
 * Formats `date` as `dateId` (`YYYY-MM-DD`) in the device-local timezone.
 * Indonesia has no DST; per-day docs also store `utcOffsetMinutes`.
 */
export function formatDateId(date = new Date()) {
  const year = String(date.getFullYear()).padStart(4, '0');
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

/**
 * Minutes east of UTC for the device-local timezone at `date`
 * (e.g. WIB = 420), stored on every `dateId`-keyed document.
 */
export function utcOffsetMinutes(date = new Date()) {
  return -date.getTimezoneOffset();
}

/** Collection and document-map names exactly as DATABASE.md §1 defines them. */
export const COLLECTIONS = Object.freeze({
  users: 'users',
  profile: 'profile',
  deletionMarker: 'deletionMarker',
  healthRecords: 'healthRecords',
  medications: 'medications',
  doses: 'doses',
  meals: 'meals',
  waterDays: 'waterDays',
  activityDays: 'activityDays',
  dailySummaries: 'dailySummaries',
  predictions: 'predictions',
  insights: 'insights',
  fcmTokens: 'fcmTokens',
  adminAuditLogs: 'adminAuditLogs',
});

/** Subcollections that hang off a `users/{uid}` document (everything except maps). */
export const USER_SUBCOLLECTIONS = Object.freeze([
  COLLECTIONS.healthRecords,
  COLLECTIONS.medications,
  COLLECTIONS.meals,
  COLLECTIONS.waterDays,
  COLLECTIONS.activityDays,
  COLLECTIONS.dailySummaries,
  COLLECTIONS.predictions,
  COLLECTIONS.insights,
  COLLECTIONS.fcmTokens,
]);

/** `dateId`-keyed collections (document id must match `DATE_ID_PATTERN`). */
export const DATE_KEYED_COLLECTIONS = Object.freeze([
  COLLECTIONS.doses,
  COLLECTIONS.waterDays,
  COLLECTIONS.activityDays,
  COLLECTIONS.dailySummaries,
]);

/** Closed enum values named in DATABASE.md §1 (and existing Android enums). */
export const ENUMS = Object.freeze({
  diabetesStatus: Object.freeze(['type1', 'type2', 'none', 'unknown']),
  sex: Object.freeze(['male', 'female']),
  mealType: Object.freeze(['breakfast', 'lunch', 'dinner', 'snack']),
  activitySource: Object.freeze(['manual', 'healthConnect']),
  language: Object.freeze(['id', 'en']),
  deletionState: Object.freeze(['requested', 'deleting', 'failed', 'completed']),
});
