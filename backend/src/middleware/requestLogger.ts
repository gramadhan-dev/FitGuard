import type { RequestHandler } from 'express';
import type { AppConfig } from '../config/env.js';
import type { Logger } from '../lib/logger.js';

/**
 * Development-only request log: method, path and status only (never query
 * strings, headers, bodies, tokens or health data).
 */
export function createRequestLogger(config: AppConfig, logger: Logger): RequestHandler {
  return (request, response, next) => {
    if (!config.isDevelopment) {
      next();
      return;
    }

    const startedAt = performance.now();
    response.on('finish', () => {
      logger.debug('Request', {
        method: request.method,
        path: request.path,
        status: response.statusCode,
        durationMs: Math.round(performance.now() - startedAt),
      });
    });
    next();
  };
}
