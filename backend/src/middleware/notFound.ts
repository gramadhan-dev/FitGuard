import type { RequestHandler } from 'express';
import { ApiError } from '../errors/ApiError.js';

export const notFoundHandler: RequestHandler = (_request, _response, next) => {
  next(ApiError.notFound());
};
