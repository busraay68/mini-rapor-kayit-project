import { HttpInterceptorFn } from '@angular/common/http';

export const sessionInterceptor: HttpInterceptorFn = (request, next) =>
  next(request.clone({ withCredentials: true }));
