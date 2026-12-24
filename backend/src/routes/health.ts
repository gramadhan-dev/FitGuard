import { Router } from 'express';

export interface HealthResponseBody {
  status: 'ok';
  modelLoaded: boolean;
  modelVersion: string;
}

/**
 * `GET /health` (API.md): public liveness/readiness probe, no sensitive data.
 * The model artifact is wired in phase 05, so it is not loaded yet.
 */
export const healthRouter = Router();

healthRouter.get('/health', (_request, response) => {
  const body: HealthResponseBody = {
    status: 'ok',
    modelLoaded: false,
    modelVersion: 'unavailable',
  };
  response.status(200).json(body);
});
