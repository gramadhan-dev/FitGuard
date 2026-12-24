import cors from 'cors';
import express, { type Express } from 'express';
import helmet from 'helmet';
import type { AppConfig } from './config/env.js';
import { createFirebaseAdminAuth } from './lib/firebaseAdmin.js';
import type { Logger } from './lib/logger.js';
import { createErrorHandler } from './middleware/errorHandler.js';
import { notFoundHandler } from './middleware/notFound.js';
import { createRequestLogger } from './middleware/requestLogger.js';
import { createRequireAuth } from './middleware/requireAuth.js';
import { healthRouter } from './routes/health.js';
import { createMeRouter } from './routes/me.js';

const JSON_BODY_LIMIT = '32kb';

export function createApp(
  config: AppConfig,
  logger: Logger,
  env: NodeJS.ProcessEnv = process.env,
): Express {
  const auth = createFirebaseAdminAuth(config, env);
  const requireAuth = createRequireAuth(auth);
  const app = express();

  app.disable('x-powered-by');

  app.use(
    helmet({
      contentSecurityPolicy: {
        directives: {
          defaultSrc: ["'none'"],
          frameAncestors: ["'none'"],
        },
      },
      // HSTS only outside local development (SECURITY.md §5).
      ...(config.isProduction ? {} : { strictTransportSecurity: false }),
      referrerPolicy: { policy: 'no-referrer' },
      frameguard: { action: 'deny' },
      crossOriginResourcePolicy: { policy: 'same-origin' },
    }),
  );

  app.use(
    cors({
      // Explicit allowlist from ALLOWED_ORIGINS; never reflect arbitrary origins.
      origin(origin, callback) {
        if (origin === undefined) {
          // Non-browser clients (curl, health probes) send no Origin header.
          callback(null, true);
          return;
        }
        callback(null, config.allowedOrigins.includes(origin));
      },
      credentials: true,
      methods: ['GET', 'POST'],
      allowedHeaders: ['Authorization', 'Content-Type'],
      maxAge: 600,
    }),
  );

  app.use(express.json({ limit: JSON_BODY_LIMIT, strict: true }));
  app.use(createRequestLogger(config, logger));

  app.use(healthRouter);
  app.use(createMeRouter(requireAuth));

  app.use(notFoundHandler);
  app.use(createErrorHandler(logger));

  return app;
}
