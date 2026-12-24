import { Router, type RequestHandler } from 'express';

export interface MeResponseBody {
  readonly uid: string;
}

/**
 * `GET /api/v1/me` (API.md): protected token-verification probe. Returns only
 * the uid derived from the verified ID token; request query/body/headers
 * cannot select another user (cross-user probing impossible).
 */
export function createMeRouter(requireAuth: RequestHandler): Router {
  const router = Router();

  router.get('/api/v1/me', requireAuth, (request, response) => {
    const auth = request.auth;
    if (auth === undefined) {
      throw new Error('requireAuth did not populate request.auth.');
    }

    const body: MeResponseBody = { uid: auth.uid };
    response.status(200).json(body);
  });

  return router;
}
