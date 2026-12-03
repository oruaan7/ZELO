import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.possuiToken) {
    return router.createUrlTree(['/login']);
  }

  return auth.usuarioAtual().pipe(
    map(() => true),
    catchError(() => {
      auth.logout();
      return of(router.createUrlTree(['/login']));
    })
  );
};

export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.possuiToken ? auth.usuarioAtual().pipe(
    map(() => router.createUrlTree(['/'])),
    catchError(() => {
      auth.logout();
      return of(true);
    })
  ) : true;
};

export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.possuiToken) return router.createUrlTree(['/login']);
  return auth.usuarioAtual().pipe(
    map(usuario => usuario.role === 'ADMIN' ? true : router.createUrlTree(['/'])),
    catchError(() => { auth.logout(); return of(router.createUrlTree(['/login'])); })
  );
};
