import { after, before, test } from 'node:test';
import assert from 'node:assert/strict';
import { createHmac } from 'node:crypto';
import type { Express } from 'express';
import { deleteApp, getApps, type App } from 'firebase-admin/app';
import { getAuth, type Auth } from 'firebase-admin/auth';
import request from 'supertest';
import { createApp } from '../src/app.js';
import { ConfigError, loadConfig, type AppConfig } from '../src/config/env.js';
import type { Logger } from '../src/lib/logger.js';

const PROJECT_ID = 'demo-fitguard';
const UID_A = 'auth-test-user-a';
const UID_B = 'auth-test-user-b';
const EMAIL_A = 'auth-test-user-a@fitguard.test';
const EMAIL_B = 'auth-test-user-b@fitguard.test';

const noop = (): void => undefined;

const silentLogger: Logger = {
  debug: noop,
  info: noop,
  warn: noop,
  error: noop,
};

let app: Express;
let config: AppConfig;
let adminApp: App;
let auth: Auth;
let tokenA: string;
let tokenB: string;

function base64Url(value: string | Buffer): string {
  return Buffer.from(value).toString('base64url');
}

function decodeJwtPayload(token: string): Record<string, unknown> {
  const payload = token.split('.')[1];
  if (payload === undefined) {
    throw new Error('Expected a JWT with a payload segment.');
  }
  return JSON.parse(Buffer.from(payload, 'base64url').toString('utf8')) as Record<string, unknown>;
}

function buildJwt(
  header: Record<string, unknown>,
  payload: Record<string, unknown>,
  signature = '',
): string {
  return `${base64Url(JSON.stringify(header))}.${base64Url(JSON.stringify(payload))}.${signature}`;
}

async function signInForIdToken(uid: string): Promise<string> {
  const customToken = await auth.createCustomToken(uid);
  const emulatorHost = process.env.FIREBASE_AUTH_EMULATOR_HOST;
  if (emulatorHost === undefined) {
    throw new Error('FIREBASE_AUTH_EMULATOR_HOST is not set.');
  }
  const response = await fetch(
    `http://${emulatorHost}/identitytoolkit.googleapis.com/v1/accounts:signInWithCustomToken?key=fake-api-key`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ token: customToken, returnSecureToken: true }),
    },
  );
  const body = (await response.json()) as {
    idToken?: unknown;
    error?: { message?: unknown };
  };
  if (!response.ok || typeof body.idToken !== 'string') {
    const reason = typeof body.error?.message === 'string' ? body.error.message : response.status;
    throw new Error(`Auth emulator sign-in failed: ${String(reason)}`);
  }
  return body.idToken;
}

function assertErrorEnvelope(response: request.Response, status: number, code: string): void {
  assert.equal(response.status, status);
  assert.match(response.headers['content-type'] ?? '', /^application\/json/);
  const body = response.body as {
    error?: { code?: unknown; message?: unknown };
    stack?: unknown;
  };
  const errorBody = body.error;
  assert.equal(errorBody?.code, code);
  const message = errorBody?.message;
  assert.ok(typeof message === 'string' && message.length > 0);
  assert.equal(body.stack, undefined);
  assert.equal(JSON.stringify(body).includes('firebase-admin'), false);
}

before(async () => {
  const emulatorHost = process.env.FIREBASE_AUTH_EMULATOR_HOST;
  if (emulatorHost === undefined || emulatorHost.trim() === '') {
    throw new Error(
      'FIREBASE_AUTH_EMULATOR_HOST is not set; run tests via `npm test` (firebase emulators:exec).',
    );
  }

  config = loadConfig({
    NODE_ENV: 'test',
    ALLOWED_ORIGINS: 'http://localhost:3000',
    FIREBASE_AUTH_EMULATOR_HOST: emulatorHost,
    GCLOUD_PROJECT: PROJECT_ID,
  });
  app = createApp(config, silentLogger, { ...process.env, GCLOUD_PROJECT: PROJECT_ID });

  const apps = getApps();
  const firstApp = apps[0];
  if (apps.length !== 1 || firstApp === undefined) {
    throw new Error('Expected createApp to initialize one Firebase Admin app.');
  }
  adminApp = firstApp;
  auth = getAuth(adminApp);

  await auth.createUser({ uid: UID_A, email: EMAIL_A });
  await auth.createUser({ uid: UID_B, email: EMAIL_B });
  tokenA = await signInForIdToken(UID_A);
  tokenB = await signInForIdToken(UID_B);
});

after(async () => {
  await deleteApp(adminApp);
});

void test('GET /api/v1/me returns the token owner uid for a valid ID token', async () => {
  const response = await request(app).get('/api/v1/me').set('Authorization', `Bearer ${tokenA}`);

  assert.equal(response.status, 200);
  assert.deepEqual(response.body, { uid: UID_A });
  assert.equal(response.headers['x-content-type-options'], 'nosniff');
  assert.equal(response.headers['x-powered-by'], undefined);
  const serialized = JSON.stringify(response.body);
  assert.equal(serialized.includes(tokenA), false);
  assert.equal(serialized.includes(EMAIL_A), false);
});

void test('GET /api/v1/me rejects missing or malformed Authorization headers with 401', async () => {
  const cases: [string, Record<string, string>][] = [
    ['no Authorization header', {}],
    ['Basic scheme', { Authorization: 'Basic dXNlcjpwYXNz' }],
    ['Bearer without token', { Authorization: 'Bearer' }],
    ['Bearer with blank token', { Authorization: 'Bearer    ' }],
    ['Bearer with multiple tokens', { Authorization: 'Bearer one two' }],
  ];

  for (const [label, headers] of cases) {
    const response = await request(app).get('/api/v1/me').set(headers);
    assertErrorEnvelope(response, 401, 'unauthenticated');
    assert.equal(response.headers['www-authenticate'], 'Bearer', label);
  }
});

void test('GET /api/v1/me rejects expired ID tokens with 401', async () => {
  const payload = decodeJwtPayload(tokenA);
  const nowSeconds = Math.floor(Date.now() / 1000);
  const expiredToken = buildJwt(
    { alg: 'none', typ: 'JWT' },
    {
      ...payload,
      iat: nowSeconds - 7200,
      auth_time: nowSeconds - 7200,
      exp: nowSeconds - 3600,
    },
  );

  const response = await request(app)
    .get('/api/v1/me')
    .set('Authorization', `Bearer ${expiredToken}`);

  assertErrorEnvelope(response, 401, 'unauthenticated');
  assert.equal(JSON.stringify(response.body).includes(expiredToken), false);
});

void test('GET /api/v1/me rejects forged, wrong-project and malformed tokens with 401', async () => {
  const validPayload = decodeJwtPayload(tokenA);

  const header = base64Url(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const body = base64Url(JSON.stringify(validPayload));
  const forgedSignature = createHmac('sha256', 'attacker-controlled-key')
    .update(`${header}.${body}`)
    .digest('base64url');
  const forgedHs256Token = `${header}.${body}.${forgedSignature}`;
  const wrongProjectToken = buildJwt(
    { alg: 'none', typ: 'JWT' },
    {
      ...validPayload,
      iss: 'https://securetoken.google.com/other-project',
      aud: 'other-project',
    },
  );

  const tokens: [string, string][] = [
    ['forged HS256 token', forgedHs256Token],
    ['wrong-project token', wrongProjectToken],
    ['malformed token', 'not-a-jwt'],
    ['truncated JWT', 'eyJhbGciOiJub25lIn0.eyJzdWIiOiJ1c2VyIn0'],
  ];

  for (const [label, token] of tokens) {
    const response = await request(app).get('/api/v1/me').set('Authorization', `Bearer ${token}`);
    assertErrorEnvelope(response, 401, 'unauthenticated');
    assert.equal(response.headers['www-authenticate'], 'Bearer', label);
    assert.equal(JSON.stringify(response.body).includes(token), false, label);
  }
});

void test('GET /api/v1/me ignores client-supplied ids so cross-user probing is impossible', async () => {
  const response = await request(app)
    .get('/api/v1/me')
    .query({ uid: UID_B, userId: UID_B })
    .set('Authorization', `Bearer ${tokenA}`)
    .set('X-User-Id', UID_B)
    .set('X-Forwarded-User', UID_B)
    .send({ uid: UID_B, userId: UID_B });

  assert.equal(response.status, 200);
  assert.deepEqual(response.body, { uid: UID_A });
  assert.equal(JSON.stringify(response.body).includes(UID_B), false);

  const otherUserResponse = await request(app)
    .get('/api/v1/me')
    .query({ uid: UID_A })
    .set('Authorization', `Bearer ${tokenB}`);

  assert.equal(otherUserResponse.status, 200);
  assert.deepEqual(otherUserResponse.body, { uid: UID_B });

  const pathProbe = await request(app)
    .get(`/api/v1/me/${UID_B}`)
    .set('Authorization', `Bearer ${tokenA}`);
  assertErrorEnvelope(pathProbe, 404, 'not_found');
});

void test('protected route fails closed when Firebase Admin credentials are unavailable', async () => {
  const unconfiguredConfig: AppConfig = {
    ...config,
    firebaseAuthEmulatorHost: null,
    firebaseServiceAccountJson: null,
    hasGoogleApplicationCredentials: false,
  };
  const unconfiguredApp = createApp(unconfiguredConfig, silentLogger, {});

  const response = await request(unconfiguredApp)
    .get('/api/v1/me')
    .set('Authorization', `Bearer ${tokenA}`);

  assertErrorEnvelope(response, 503, 'auth_unavailable');
});

void test('env rejects FIREBASE_AUTH_EMULATOR_HOST in production and malformed hosts', () => {
  const serviceAccount = JSON.stringify({
    project_id: PROJECT_ID,
    client_email: 'placeholder@fitguard.test',
    private_key: 'placeholder-key',
  });

  assert.throws(
    () =>
      loadConfig({
        NODE_ENV: 'production',
        ALLOWED_ORIGINS: 'http://localhost:3000',
        FIREBASE_SERVICE_ACCOUNT_JSON: serviceAccount,
        FIREBASE_AUTH_EMULATOR_HOST: '127.0.0.1:9099',
      }),
    (error: unknown) =>
      error instanceof ConfigError &&
      error.message.includes('FIREBASE_AUTH_EMULATOR_HOST is not allowed'),
  );

  assert.throws(
    () =>
      loadConfig({
        NODE_ENV: 'test',
        ALLOWED_ORIGINS: 'http://localhost:3000',
        FIREBASE_AUTH_EMULATOR_HOST: 'http://127.0.0.1:9099',
      }),
    (error: unknown) => error instanceof ConfigError && error.message.includes('host:port'),
  );

  const invalidJsonMessage = '{"private_key":"placeholder-secret-do-not-echo';
  assert.throws(
    () =>
      loadConfig({
        NODE_ENV: 'test',
        ALLOWED_ORIGINS: 'http://localhost:3000',
        FIREBASE_SERVICE_ACCOUNT_JSON: invalidJsonMessage,
      }),
    (error: unknown) =>
      error instanceof ConfigError &&
      error.message.includes('must be valid JSON') &&
      !error.message.includes('placeholder-secret-do-not-echo'),
  );
});
