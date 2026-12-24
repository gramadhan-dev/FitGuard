import type { RequestHandler } from 'express';
import type { Auth } from 'firebase-admin/auth';
import { ApiError } from '../errors/ApiError.js';

export interface AuthContext {
  readonly uid: string;
}

declare module 'express-serve-static-core' {
  interface Request {
    /** Set only by `requireAuth` after Admin SDK token verification. */
    auth?: AuthContext;
  }
}

const BEARER_HEADER_PATTERN = /^Bearer\s+(\S+)$/i;
const INVALID_TOKEN_MESSAGE = 'Invalid or expired authentication token.';

function extractBearerToken(header: string | undefined): string | null {
  if (header === undefined) {
    return null;
  }
  const match = BEARER_HEADER_PATTERN.exec(header.trim());
  return match?.[1] ?? null;
}

/**
 * The single place backend routes verify Firebase ID tokens (CODE_STYLE.md).
 * Derives `request.auth.uid` exclusively from Admin SDK `verifyIdToken`
 * (signature, expiry, issuer, audience); never trusts client-supplied ids
 * (API.md, SECURITY.md §2-§3). Tokens and verifier errors are never logged
 * or echoed to clients.
 */
export function createRequireAuth(auth: Auth | null): RequestHandler {
  return async (request, response, next) => {
    if (auth === null) {
      next(ApiError.serviceUnavailable('auth_unavailable', 'Authentication is not available.'));
      return;
    }

    const token = extractBearerToken(request.headers.authorization);
    if (token === null) {
      response.setHeader('WWW-Authenticate', 'Bearer');
      next(ApiError.unauthenticated());
      return;
    }

    try {
      const decodedToken = await auth.verifyIdToken(token);
      request.auth = { uid: decodedToken.uid };
      next();
    } catch {
      response.setHeader('WWW-Authenticate', 'Bearer');
      next(ApiError.unauthenticated(INVALID_TOKEN_MESSAGE));
    }
  };
}
