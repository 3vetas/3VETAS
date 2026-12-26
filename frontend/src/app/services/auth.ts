import { HttpClient } from '@angular/common/http';
import { inject, Service, signal } from '@angular/core';
import { catchError, map, Observable, of } from 'rxjs';

import { ApiResponse } from '../models/api';
import { LoginResponse, RegistroRequest, Usuario } from '../models/usuario';
import { CarritoService } from './carrito';

const CLAVE_USUARIO = 'usuario';

@Service()
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly carritoService = inject(CarritoService);

  readonly usuario = signal<Usuario | null>(null);
  readonly aviso = signal('');

  // Cualquier respuesta de la API deja la cookie XSRF-TOKEN, y sin ella los POST dan 403.
  pedirCookieCsrf(): Observable<ApiResponse<unknown>> {
    return this.http.get<ApiResponse<unknown>>('/api/system/health');
  }

  registrar(datos: RegistroRequest): Observable<ApiResponse<Usuario>> {
    return this.http.post<ApiResponse<Usuario>>('/api/auth/register', datos);
  }

  login(email: string, password: string): Observable<ApiResponse<LoginResponse>> {
    return this.http.post<ApiResponse<LoginResponse>>('/api/auth/login', {
      email: email,
      password: password,
    });
  }

  verificar(email: string, codigo: string): Observable<ApiResponse<Usuario>> {
    return this.http.post<ApiResponse<Usuario>>('/api/auth/login/verify', {
      email: email,
      codigo: codigo,
    });
  }

  pedirCodigoRecuperacion(email: string): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>('/api/auth/forgot-password', { email: email });
  }

  cambiarContrasena(
    email: string,
    codigo: string,
    password: string,
  ): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>('/api/auth/reset-password', {
      email: email,
      codigo: codigo,
      password: password,
    });
  }

  // Si ya sabemos quién es, no pregunta a la API. Si no, la API devuelve el usuario cuando la
  // cookie de la sesión sigue valiendo, y da 401 cuando no.
  comprobarSesion(): Observable<Usuario | null> {
    const usuario = this.usuario();
    if (usuario) {
      return of(usuario);
    }
    return this.http.get<ApiResponse<Usuario>>('/api/usuarios/me').pipe(
      map((respuesta) => {
        this.guardarUsuario(respuesta.data);
        return respuesta.data;
      }),
      catchError(() => {
        this.usuario.set(null);
        return of(null);
      }),
    );
  }

  guardarUsuario(usuario: Usuario): void {
    const anterior = sessionStorage.getItem(CLAVE_USUARIO);
    if (anterior !== null && anterior !== String(usuario.id)) {
      this.carritoService.vaciar();
      sessionStorage.removeItem('planificador');
    }
    sessionStorage.setItem(CLAVE_USUARIO, String(usuario.id));
    this.usuario.set(usuario);
  }

  sesionCaducada(): void {
    this.usuario.set(null);
    this.aviso.set('Tu sesión ha caducado. Vuelve a iniciar sesión.');
  }

  logout(): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>('/api/auth/logout', {});
  }
}
