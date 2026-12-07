import { HttpInterceptorFn } from '@angular/common/http';

export const sessionInterceptor: HttpInterceptorFn = (request, next) => {
  const dil =
    typeof localStorage !== 'undefined' && localStorage.getItem('rapor-language') === 'en'
      ? 'en'
      : 'tr';

  const apiIstegi =
    request.url === '/api' ||
    request.url.startsWith('/api/') ||
    request.url === 'http://localhost:8080/api' ||
    request.url.startsWith('http://localhost:8080/api/');

  return next(
    request.clone({
      withCredentials: true,
      ...(apiIstegi ? { setHeaders: { 'Accept-Language': dil } } : {}),
    }),
  );
};
