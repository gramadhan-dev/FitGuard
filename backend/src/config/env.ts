import { resolve } from 'node:path';

export type NodeEnv = 'development' | 'test' | 'production';

export interface AppConfig {
  readonly nodeEnv: NodeEnv;
  readonly isDevelopment: boolean;
  readonly isProduction: boolean;
  readonly port: number;
  readonly allowedOrigins: readonly string[];
  readonly modelDir: string;
  /**
   * Raw service-account JSON from the host/CI secret. Never logged, never
   * written to disk. `null` when unset or when the host mounts credentials
   * via GOOGLE_APPLICATION_CREDENTIALS instead.
   */
  readonly firebaseServiceAccountJson: string | null;
  /** True when the host provides a mounted credentials file (SECURITY.md §1). */
  readonly hasGoogleApplicationCredentials: boolean;
  /** Local/test-only Auth emulator host (`host:port`); rejected in production. */
  readonly firebaseAuthEmulatorHost: string | null;
}

export class ConfigError extends Error {
  constructor(message: string) {
    super(message);
    this.name = 'ConfigError';
  }
}

const DEFAULT_PORT = 8080;
const DEFAULT_MODEL_DIR = './model';
const SUPPORTED_ENVS: readonly NodeEnv[] = ['development', 'test', 'production'];
const REQUIRED_SERVICE_ACCOUNT_FIELDS = ['project_id', 'client_email', 'private_key'] as const;

function fail(message: string): never {
  throw new ConfigError(`Invalid configuration: ${message}`);
}

function parseNodeEnv(raw: string | undefined): NodeEnv {
  const value = raw?.trim();
  if (value === undefined || value === '') {
    return 'development';
  }
  if (!SUPPORTED_ENVS.includes(value as NodeEnv)) {
    fail(`NODE_ENV must be one of ${SUPPORTED_ENVS.join(', ')} (received "${value}").`);
  }
  return value as NodeEnv;
}

function parsePort(raw: string | undefined): number {
  const value = raw?.trim();
  if (value === undefined || value === '') {
    return DEFAULT_PORT;
  }
  if (!/^\d+$/.test(value)) {
    fail('PORT must be an integer between 1 and 65535.');
  }
  const port = Number(value);
  if (!Number.isInteger(port) || port < 1 || port > 65535) {
    fail('PORT must be an integer between 1 and 65535.');
  }
  return port;
}

function parseAllowedOrigins(raw: string | undefined): readonly string[] {
  const value = raw?.trim();
  if (value === undefined || value === '') {
    fail('ALLOWED_ORIGINS is required (comma-separated origin allowlist, never "*").');
  }

  const origins = value
    .split(',')
    .map((origin) => origin.trim())
    .filter((origin) => origin !== '');

  if (origins.length === 0) {
    fail('ALLOWED_ORIGINS must contain at least one origin.');
  }

  for (const origin of origins) {
    if (origin === '*') {
      fail('ALLOWED_ORIGINS must not contain "*" (explicit allowlist only).');
    }

    let url: URL;
    try {
      url = new URL(origin);
    } catch {
      fail(`ALLOWED_ORIGINS entry "${origin}" is not a valid URL origin.`);
    }

    if (url.protocol !== 'http:' && url.protocol !== 'https:') {
      fail(`ALLOWED_ORIGINS entry "${origin}" must use http or https.`);
    }
    if (url.origin !== origin) {
      fail(
        `ALLOWED_ORIGINS entry "${origin}" must be an origin only ` +
          '(scheme://host[:port], no path, query or fragment).',
      );
    }
  }

  return [...new Set(origins)];
}

function parseModelDir(raw: string | undefined): string {
  const value = raw?.trim();
  if (value === undefined || value === '') {
    return resolve(process.cwd(), DEFAULT_MODEL_DIR);
  }
  return resolve(process.cwd(), value);
}

function parseServiceAccount(
  raw: string | undefined,
  isProduction: boolean,
  hasGoogleApplicationCredentials: boolean,
): string | null {
  const value = raw?.trim();
  if (value === undefined || value === '') {
    if (isProduction && !hasGoogleApplicationCredentials) {
      fail(
        'FIREBASE_SERVICE_ACCOUNT_JSON is required when NODE_ENV=production ' +
          '(or mount a credentials file via GOOGLE_APPLICATION_CREDENTIALS).',
      );
    }
    return null;
  }

  let parsed: unknown;
  try {
    parsed = JSON.parse(value);
  } catch {
    fail('FIREBASE_SERVICE_ACCOUNT_JSON must be valid JSON.');
  }

  if (typeof parsed !== 'object' || parsed === null || Array.isArray(parsed)) {
    fail('FIREBASE_SERVICE_ACCOUNT_JSON must be a JSON object.');
  }

  const serviceAccount = parsed as Record<string, unknown>;
  for (const field of REQUIRED_SERVICE_ACCOUNT_FIELDS) {
    const fieldValue = serviceAccount[field];
    if (typeof fieldValue !== 'string' || fieldValue === '') {
      fail(`FIREBASE_SERVICE_ACCOUNT_JSON is missing required field "${field}".`);
    }
  }

  return value;
}

function parseFirebaseAuthEmulatorHost(
  raw: string | undefined,
  isProduction: boolean,
): string | null {
  const value = raw?.trim();
  if (value === undefined || value === '') {
    return null;
  }
  if (isProduction) {
    fail('FIREBASE_AUTH_EMULATOR_HOST is not allowed when NODE_ENV=production.');
  }
  if (/\s/.test(value) || value.includes('://')) {
    fail('FIREBASE_AUTH_EMULATOR_HOST must be a host:port value without a scheme.');
  }
  const separator = value.lastIndexOf(':');
  const port = separator === -1 ? Number.NaN : Number(value.slice(separator + 1));
  if (separator <= 0 || !Number.isInteger(port) || port < 1 || port > 65535) {
    fail('FIREBASE_AUTH_EMULATOR_HOST must be a host:port value with a valid port.');
  }
  return value;
}

/**
 * Reads configuration from the supplied environment (defaults to
 * `process.env`). Throws `ConfigError` with a clear message on the first
 * invalid/missing required value, so the process fails fast at startup.
 */
export function loadConfig(env: NodeJS.ProcessEnv = process.env): AppConfig {
  const nodeEnv = parseNodeEnv(env.NODE_ENV);
  const isDevelopment = nodeEnv === 'development';
  const isProduction = nodeEnv === 'production';
  const hasGoogleApplicationCredentials = (env.GOOGLE_APPLICATION_CREDENTIALS ?? '').trim() !== '';

  return {
    nodeEnv,
    isDevelopment,
    isProduction,
    port: parsePort(env.PORT),
    allowedOrigins: parseAllowedOrigins(env.ALLOWED_ORIGINS),
    modelDir: parseModelDir(env.MODEL_DIR),
    firebaseServiceAccountJson: parseServiceAccount(
      env.FIREBASE_SERVICE_ACCOUNT_JSON,
      isProduction,
      hasGoogleApplicationCredentials,
    ),
    hasGoogleApplicationCredentials,
    firebaseAuthEmulatorHost: parseFirebaseAuthEmulatorHost(
      env.FIREBASE_AUTH_EMULATOR_HOST,
      isProduction,
    ),
  };
}
