import { initializeApp } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { getFirestore } from 'firebase-admin/firestore';

/**
 * Emulator-only guard. Refuses to run unless Firebase CLI started the
 * emulators with a `demo-*` project id (never `fitguard-dev` / `fitguard-prod`),
 * so no production seed data can ever be written.
 */
export function assertEmulatorOnly(env = process.env) {
  const projectId = env.GCLOUD_PROJECT ?? '';
  const firestoreHost = env.FIRESTORE_EMULATOR_HOST ?? '';
  const authHost = env.FIREBASE_AUTH_EMULATOR_HOST ?? '';

  if (!projectId.startsWith('demo-')) {
    throw new Error(
      `Refusing to run: GCLOUD_PROJECT must be a demo-* emulator project id ` +
        `(received "${projectId || 'unset'}"). Run via "npm run seed:emulator" or ` +
        '"firebase emulators:exec --project demo-fitguard".',
    );
  }
  if (firestoreHost === '' || authHost === '') {
    throw new Error(
      'Refusing to run: FIRESTORE_EMULATOR_HOST and FIREBASE_AUTH_EMULATOR_HOST ' +
        'must be set (start the emulators with "firebase emulators:exec").',
    );
  }

  return { projectId, firestoreHost, authHost };
}

/** Connects Admin SDK services to the running emulators (no real credentials). */
export function connectToEmulator(env = process.env) {
  const { projectId } = assertEmulatorOnly(env);
  const app = initializeApp({ projectId }, 'fitguard-emulator-tooling');
  return {
    projectId,
    app,
    db: getFirestore(app),
    auth: getAuth(app),
  };
}
