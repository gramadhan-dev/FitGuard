import assert from 'node:assert/strict';
import test from 'node:test';
import {
  COLLECTIONS,
  DATE_ID_FORMAT,
  DATE_ID_PATTERN,
  DATE_KEYED_COLLECTIONS,
  ENUMS,
  TIME_OF_DAY_PATTERN,
  USER_SUBCOLLECTIONS,
  formatDateId,
  utcOffsetMinutes,
} from './schema.mjs';

test('dateId contract: YYYY-MM-DD format constant and pattern agree', () => {
  assert.equal(DATE_ID_FORMAT, 'YYYY-MM-DD');
  assert.equal(DATE_ID_PATTERN.test('2026-12-23'), true);
  assert.equal(DATE_ID_PATTERN.test('2026-1-5'), false);
  assert.equal(DATE_ID_PATTERN.test('23-12-2026'), false);
  assert.equal(DATE_ID_PATTERN.test('2026/12/23'), false);
});

test('formatDateId pads local calendar parts to YYYY-MM-DD', () => {
  assert.equal(formatDateId(new Date(2026, 0, 5, 23, 59)), '2026-01-05');
  assert.equal(formatDateId(new Date(2026, 11, 23, 0, 1)), '2026-12-23');
  assert.match(formatDateId(), DATE_ID_PATTERN);
  assert.equal(formatDateId().length, DATE_ID_FORMAT.length);
});

test('utcOffsetMinutes returns whole minutes in the valid world range', () => {
  for (const month of [0, 6]) {
    const offset = utcOffsetMinutes(new Date(2026, month, 23));
    assert.equal(Number.isInteger(offset), true);
    assert.ok(offset >= -840 && offset <= 840, `offset ${offset} out of range`);
  }
});

test('collection constants match DATABASE.md §1 names', () => {
  assert.deepEqual(Object.values(COLLECTIONS).sort(), [
    'activityDays',
    'adminAuditLogs',
    'dailySummaries',
    'deletionMarker',
    'doses',
    'fcmTokens',
    'healthRecords',
    'insights',
    'meals',
    'medications',
    'predictions',
    'profile',
    'users',
    'waterDays',
  ]);
  assert.deepEqual(
    [...USER_SUBCOLLECTIONS].sort(),
    [
      'activityDays',
      'dailySummaries',
      'fcmTokens',
      'healthRecords',
      'insights',
      'meals',
      'medications',
      'predictions',
      'waterDays',
    ],
  );
  assert.deepEqual([...DATE_KEYED_COLLECTIONS].sort(), [
    'activityDays',
    'dailySummaries',
    'doses',
    'waterDays',
  ]);
});

test('enum values match DATABASE.md §1', () => {
  assert.deepEqual([...ENUMS.diabetesStatus], ['type1', 'type2', 'none', 'unknown']);
  assert.deepEqual([...ENUMS.mealType], ['breakfast', 'lunch', 'dinner', 'snack']);
  assert.deepEqual([...ENUMS.activitySource], ['manual', 'healthConnect']);
  assert.deepEqual([...ENUMS.deletionState], ['requested', 'deleting', 'failed', 'completed']);
  assert.equal(TIME_OF_DAY_PATTERN.test('08:00'), true);
  assert.equal(TIME_OF_DAY_PATTERN.test('24:00'), false);
  assert.equal(TIME_OF_DAY_PATTERN.test('8:00'), false);
});
