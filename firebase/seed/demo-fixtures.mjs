/**
 * Demo accounts seeded into the Firebase Emulator Suite only.
 *
 * The password below is a local emulator fixture (handed straight to the
 * Firebase Auth emulator via the Admin SDK) — it is not a secret and is never
 * used by the Android app or backend. `emulator-connection.mjs` refuses to run
 * against anything but a `demo-*` emulator project.
 */
export const DEMO_USER = Object.freeze({
  uid: 'demo-user',
  email: 'demo@fitguard.test',
  displayName: 'Demo User',
});

/** Second demo account that demonstrates the `deletionMarker` state machine. */
export const DELETING_USER = Object.freeze({
  uid: 'demo-deleting-user',
  email: 'deleting@fitguard.test',
  displayName: 'Deleting Demo User',
});

/** Emulator-only demo sign-in password (never a production credential). */
export const EMULATOR_ONLY_DEMO_PASSWORD = 'fitguard-demo-emulator-only';

/**
 * Opaque demo id for the cached `insights/{weekId}` document. The canonical
 * `weekId` format is defined in code constants when prompt 06-04 implements
 * the weekly insights card (docs/reports/phase-01/01-01-root-docs-consistency.md).
 */
export const DEMO_INSIGHT_WEEK_ID = '2026-W52';
