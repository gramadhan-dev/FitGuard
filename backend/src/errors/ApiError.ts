/**
 * Typed application error. The central error handler renders it as
 * `{ error: { code, message } }` (API.md) — never a stack trace.
 */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    readonly code: string,
    message: string,
  ) {
    super(message);
    this.name = 'ApiError';
  }

  static badRequest(code: string, message: string): ApiError {
    return new ApiError(400, code, message);
  }

  static notFound(message = 'Not found.'): ApiError {
    return new ApiError(404, 'not_found', message);
  }

  static unauthenticated(message = 'Authentication required.'): ApiError {
    return new ApiError(401, 'unauthenticated', message);
  }

  static payloadTooLarge(message = 'Request body is too large.'): ApiError {
    return new ApiError(413, 'payload_too_large', message);
  }

  static serviceUnavailable(code: string, message: string): ApiError {
    return new ApiError(503, code, message);
  }
}
