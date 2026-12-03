import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = sessionStorage.getItem('portaria_access_token');
  const isLoginRequest = req.url.endsWith('/api/auth/login');

  if (!token || isLoginRequest) return next(req);

  return next(req.clone({
    setHeaders: { Authorization: `Bearer ${token}` }
  }));
};
