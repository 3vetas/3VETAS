import { TestBed } from '@angular/core/testing';
import {
  ActivatedRouteSnapshot,
  CanActivateFn,
  provideRouter,
  RouterStateSnapshot,
} from '@angular/router';
import { Observable, of } from 'rxjs';

import { administrador, cliente, operario } from '../mocks/datos';
import { Usuario } from '../models/usuario';
import { AuthService } from '../services/auth';
import { clienteGuard, invitadoGuard, sesionGuard, tallerGuard } from './auth';

describe('guards', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
  });

  function probar(guard: CanActivateFn, usuario: Usuario | null): string {
    const authService = TestBed.inject(AuthService);
    vi.spyOn(authService, 'comprobarSesion').mockReturnValue(of(usuario));

    let resultado = '';
    TestBed.runInInjectionContext(() => {
      const ruta = {} as ActivatedRouteSnapshot;
      const estado = {} as RouterStateSnapshot;
      const respuesta = guard(ruta, estado) as Observable<unknown>;
      respuesta.subscribe((valor) => {
        resultado = String(valor);
      });
    });
    return resultado;
  }

  it('sesionGuard deja pasar a cualquiera con la sesión iniciada', () => {
    expect(probar(sesionGuard, null)).toBe('/login');
    expect(probar(sesionGuard, cliente)).toBe('true');
    expect(probar(sesionGuard, operario)).toBe('true');
  });

  it('clienteGuard solo deja pasar a los clientes', () => {
    expect(probar(clienteGuard, null)).toBe('/login');
    expect(probar(clienteGuard, cliente)).toBe('true');
    expect(probar(clienteGuard, operario)).toBe('/admin');
    expect(probar(clienteGuard, administrador)).toBe('/admin');
  });

  it('invitadoGuard solo deja pasar si no hay sesión', () => {
    expect(probar(invitadoGuard, null)).toBe('true');
    expect(probar(invitadoGuard, cliente)).toBe('/');
    expect(probar(invitadoGuard, administrador)).toBe('/admin');
  });

  it('tallerGuard solo deja pasar a producción y a administración', () => {
    expect(probar(tallerGuard, null)).toBe('/login');
    expect(probar(tallerGuard, cliente)).toBe('/');
    expect(probar(tallerGuard, operario)).toBe('true');
    expect(probar(tallerGuard, administrador)).toBe('true');
  });
});
