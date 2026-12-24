import {
  applicationDefault,
  cert,
  getApps,
  initializeApp,
  type ServiceAccount,
} from 'firebase-admin/app';
import { getAuth, type Auth } from 'firebase-admin/auth';
import { ConfigError, type AppConfig } from '../config/env.js';

/**
 * Parses the inline service-account secret held in config. The caller
 * (`loadConfig`) already validated its shape; this only narrows the type and
 * never includes the raw value in an error or log line.
 */
function parseServiceAccount(raw: string): ServiceAccount {
  let parsed: unknown;
  try {
    parsed = JSON.parse(raw);
  } catch {
    throw new ConfigError(
      'Invalid configuration: FIREBASE_SERVICE_ACCOUNT_JSON must be valid JSON.',
    );
  }

  if (typeof parsed !== 'object' || parsed === null || Array.isArray(parsed)) {
    throw new ConfigError(
      'Invalid configuration: FIREBASE_SERVICE_ACCOUNT_JSON must be a JSON object.',
    );
  }

  const record = parsed as Record<string, unknown>;
  const projectId = record.project_id;
  const clientEmail = record.client_email;
  const privateKey = record.private_key;
  if (
    typeof projectId !== 'string' ||
    projectId === '' ||
    typeof clientEmail !== 'string' ||
    clientEmail === '' ||
    typeof privateKey !== 'string' ||
    privateKey === ''
  ) {
    throw new ConfigError(
      'Invalid configuration: FIREBASE_SERVICE_ACCOUNT_JSON is missing required service-account fields.',
    );
  }

  return { projectId, clientEmail, privateKey };
}

/**
 * Resolves the Admin SDK Auth binding from env-only configuration
 * (SECURITY.md §1-§2):
 * - Auth emulator (local/test; rejected in production by `loadConfig`)
 * - inline `FIREBASE_SERVICE_ACCOUNT_JSON`
 * - mounted `GOOGLE_APPLICATION_CREDENTIALS` via application default
 * Returns `null` outside production when no credentials/emulator are set so
 * `/health` still starts; protected routes then fail closed with 503.
 */
export function createFirebaseAdminAuth(
  config: AppConfig,
  env: NodeJS.ProcessEnv = process.env,
): Auth | null {
  const existingApp = getApps()[0];

  if (config.isProduction && config.firebaseAuthEmulatorHost !== null) {
    throw new ConfigError(
      'Invalid configuration: FIREBASE_AUTH_EMULATOR_HOST is not allowed when NODE_ENV=production.',
    );
  }

  if (config.firebaseAuthEmulatorHost !== null) {
    const projectId = (env.GCLOUD_PROJECT ?? env.GOOGLE_CLOUD_PROJECT ?? '').trim();
    if (projectId === '') {
      throw new ConfigError(
        'Invalid configuration: GCLOUD_PROJECT is required when FIREBASE_AUTH_EMULATOR_HOST is set.',
      );
    }
    const app = existingApp ?? initializeApp({ projectId });
    return getAuth(app);
  }

  if (config.firebaseServiceAccountJson !== null) {
    const app =
      existingApp ??
      initializeApp({ credential: cert(parseServiceAccount(config.firebaseServiceAccountJson)) });
    return getAuth(app);
  }

  if (config.hasGoogleApplicationCredentials) {
    const app = existingApp ?? initializeApp({ credential: applicationDefault() });
    return getAuth(app);
  }

  return null;
}
