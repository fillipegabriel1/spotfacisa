import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Auth } from './auth';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (request.headers.has('Authorization')) {
    return next(request);
  }

  const authorization = inject(Auth).authorizationHeader();
  if (!authorization || !request.url.startsWith('http://localhost:8080/')) {
    return next(request);
  }
  return next(request.clone({ setHeaders: { Authorization: authorization } }));
};
