import type { Express } from 'express';
import { createServer } from 'node:http';
import { createApp } from './app.js';
import { ConfigError, loadConfig, type AppConfig } from './config/env.js';
import { createLogger, type Logger } from './lib/logger.js';

function readConfig(): AppConfig {
  try {
    return loadConfig(process.env);
  } catch (error) {
    const message = error instanceof ConfigError ? error.message : 'Unable to read configuration.';
    console.error(message);
    process.exit(1);
  }
}

function createConfiguredApp(config: AppConfig, logger: Logger): Express {
  try {
    return createApp(config, logger);
  } catch (error) {
    const message =
      error instanceof ConfigError ? error.message : 'Unable to initialize application.';
    console.error(message);
    process.exit(1);
  }
}

const config = readConfig();
const logger = createLogger(config);
const app = createConfiguredApp(config, logger);
const server = createServer(app);

server.listen(config.port, () => {
  logger.info('FitGuard backend listening', {
    port: config.port,
    nodeEnv: config.nodeEnv,
  });
  if (config.firebaseServiceAccountJson === null && !config.hasGoogleApplicationCredentials) {
    logger.warn(
      'No Firebase credentials configured (FIREBASE_SERVICE_ACCOUNT_JSON or ' +
        'GOOGLE_APPLICATION_CREDENTIALS, development/test only); ' +
        'protected Firebase routes will not work until credentials are provided.',
    );
  }
});

let shuttingDown = false;

function shutdown(signal: NodeJS.Signals): void {
  if (shuttingDown) {
    return;
  }
  shuttingDown = true;
  logger.info('Shutting down', { signal });

  server.close((error) => {
    if (error !== undefined) {
      logger.error('Graceful shutdown failed', error);
      process.exitCode = 1;
      return;
    }
    logger.info('Server closed');
  });

  setTimeout(() => {
    logger.warn('Forcing shutdown after 10s timeout');
    process.exit(1);
  }, 10_000).unref();
}

for (const signal of ['SIGINT', 'SIGTERM'] as const) {
  process.on(signal, () => {
    shutdown(signal);
  });
}
