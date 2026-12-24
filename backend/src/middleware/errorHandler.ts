import type { ErrorRequestHandler } from 'express';
import { ApiError } from '../errors/ApiError.js';
import type { Logger } from '../lib/logger.js';

interface ErrorResponseBody {
  error: {
    code: string;
    message: string;
  };
}

function httpStatusOf(error: unknown): number | undefined {
  if (typeof error !== 'object' || error === null || !('status' in error)) {
    return undefined;
  }
  const status = (error as { status?: unknown }).status;
  return typeof status === 'number' ? status : undefined;
}

function toApiError(error: unknown): ApiError {
  if (error instanceof ApiError) {
    return error;
  }

  const status = httpStatusOf(error);
  if (status === 400 && error instanceof SyntaxError) {
    return ApiError.badRequest('invalid_json', 'Request body is not valid JSON.');
  }
  if (status === 413) {
    return ApiError.payloadTooLarge();
  }

  return new ApiError(500, 'internal_error', 'Something went wrong.');
}

/**
 * Central error middleware. Client responses always use the API.md error
 * envelope and never include stack traces or internal details; the full error
 * (including stack) goes to the server log only.
 */
export function createErrorHandler(logger: Logger): ErrorRequestHandler {
  return (error: unknown, request, response, next) => {
    if (response.headersSent) {
      next(error);
      return;
    }

    const apiError = toApiError(error);
    if (apiError.status >= 500) {
      logger.error('Request failed', error, {
        method: request.method,
        path: request.path,
        code: apiError.code,
      });
    } else {
      logger.debug('Request rejected', {
        method: request.method,
        path: request.path,
        status: apiError.status,
        code: apiError.code,
      });
    }

    const body: ErrorResponseBody = {
      error: { code: apiError.code, message: apiError.message },
    };
    response.status(apiError.status).json(body);
  };
}
