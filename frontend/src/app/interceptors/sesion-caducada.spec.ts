import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';

import { cliente } from '../mocks/datos';
import { AuthService } from '../services/auth';
import { sesionCaducadaInterceptor } from './sesion-caducada';

describe('sesionCaducadaInterceptor', () => {
  let authService: AuthService;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([sesionCaducadaInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    authService = TestBed.inject(AuthService);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
  });

  function pedir(url: string, status: number): number {
    let statusRecibido = 0;
    TestBed.inject(HttpClient)
      .get(url)
      .subscribe({
        error: (error) => {
          statusRecibido = error.status;
        },
      });
    TestBed.inject(HttpTestingController)
      .expectOne(url)
      .flush(null, { status: status, statusText: 'Error' });
    return statusRecibido;
  }

  it('manda al login si caduca la sesión', () => {
    authService.usuario.set(cliente);
    const status = pedir('/api/pedidos', 401);

    expect(status).toBe(401);
    expect(authService.usuario()).toBeNull();
    expect(router.navigateByUrl).toHaveBeenCalledWith('/login');
  });

  it('no hace nada si no había sesión', () => {
    pedir('/api/tableros', 401);

    expect(router.navigateByUrl).not.toHaveBeenCalled();
  });

  it('no hace nada con los errores del login', () => {
    authService.usuario.set(cliente);
    pedir('/api/auth/login', 401);

    expect(authService.usuario()).toEqual(cliente);
    expect(router.navigateByUrl).not.toHaveBeenCalled();
  });

  it('no hace nada con otros errores', () => {
    authService.usuario.set(cliente);
    const status = pedir('/api/pedidos', 500);

    expect(status).toBe(500);
    expect(authService.usuario()).toEqual(cliente);
    expect(router.navigateByUrl).not.toHaveBeenCalled();
  });
});
