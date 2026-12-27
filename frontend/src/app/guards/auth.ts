import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';

import { AuthService } from '../services/auth';

// Para las páginas que necesitan la sesión iniciada: el detalle de un pedido.
export const sesionGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService.comprobarSesion().pipe(
    map((usuario) => {
      if (usuario) {
        return true;
      }
      return router.parseUrl('/login');
    }),
  );
};

export const clienteGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService.comprobarSesion().pipe(
    map((usuario) => {
      if (!usuario) {
        return router.parseUrl('/login');
      }
      if (usuario.rol.nombre === 'USUARIO') {
        return true;
      }
      return router.parseUrl('/admin');
    }),
  );
};

export const invitadoGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService.comprobarSesion().pipe(
    map((usuario) => {
      if (!usuario) {
        return true;
      }
      if (usuario.rol.nombre === 'USUARIO') {
        return router.parseUrl('/');
      }
      return router.parseUrl('/admin');
    }),
  );
};

// Para el panel del taller: solo PRODUCCION y ADMIN.
export const tallerGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService.comprobarSesion().pipe(
    map((usuario) => {
      if (!usuario) {
        return router.parseUrl('/login');
      }
      if (usuario.rol.nombre === 'PRODUCCION' || usuario.rol.nombre === 'ADMIN') {
        return true;
      }
      return router.parseUrl('/');
    }),
  );
};
