import type { AppConfig } from '../config/env.js';

export type LogContext = Readonly<Record<string, string | number | boolean | undefined>>;

export interface Logger {
  debug(message: string, context?: LogContext): void;
  info(message: string, context?: LogContext): void;
  warn(message: string, context?: LogContext): void;
  error(message: string, error?: unknown, context?: LogContext): void;
}

function formatContext(context?: LogContext): string {
  if (context === undefined) {
    return '';
  }
  const entries = Object.entries(context).filter(([, value]) => value !== undefined);
  if (entries.length === 0) {
    return '';
  }
  return ` ${JSON.stringify(Object.fromEntries(entries))}`;
}

function describeError(error: unknown): string {
  if (error instanceof Error) {
    return error.stack ?? `${error.name}: ${error.message}`;
  }
  return String(error);
}

/**
 * Tiny structured logger. Debug output is development-only; info is emitted
 * outside tests; warnings/errors always go to the server log. Callers must
 * never pass tokens, service-account content, or health-data payloads.
 */
export function createLogger(config: AppConfig): Logger {
  function write(
    level: 'debug' | 'info' | 'warn' | 'error',
    message: string,
    context?: LogContext,
    error?: unknown,
  ): void {
    const line = `[${new Date().toISOString()}] ${level.toUpperCase()} ${message}${formatContext(context)}`;
    const fullLine = error === undefined ? line : `${line}\n${describeError(error)}`;
    if (level === 'error') {
      console.error(fullLine);
    } else if (level === 'warn') {
      console.warn(fullLine);
    } else {
      console.log(fullLine);
    }
  }

  return {
    debug(message, context) {
      if (config.isDevelopment) {
        write('debug', message, context);
      }
    },
    info(message, context) {
      if (config.nodeEnv !== 'test') {
        write('info', message, context);
      }
    },
    warn(message, context) {
      write('warn', message, context);
    },
    error(message, error, context) {
      write('error', message, context, error);
    },
  };
}
