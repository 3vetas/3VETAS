import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../services/auth';

// El token de la API dura 15 minutos. Cuando caduca, la API responde 401 y hay que volver a
// iniciar sesión. Solo se hace si había una sesión iniciada: el 401 de un invitado lo trata cada
// página. Las rutas de auth y /usuarios/me ya tratan su 401 por su cuenta.
export const sesionCaducadaInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return siguiente(peticion).pipe(
    catchError((error) => {
      const esDeAuth = peticion.url.startsWith('/api/auth/') || peticion.url === '/api/usuarios/me';

      if (
        error instanceof HttpErrorResponse &&
        error.status === 401 &&
        !esDeAuth &&
        authService.usuario()
      ) {
        authService.sesionCaducada();
        router.navigateByUrl('/login');
      }
      return throwError(() => error);
    }),
  );
};
