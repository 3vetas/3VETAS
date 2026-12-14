import { HttpClient } from '@angular/common/http';
import { inject, Service, signal } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiResponse } from '../models/api';
import { LoginResponse, RegistroRequest, Usuario } from '../models/usuario';

@Service()
export class AuthService {
  private readonly http = inject(HttpClient);

  readonly usuario = signal<Usuario | null>(null);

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

  // Si la cookie de la sesión sigue valiendo, la API devuelve el usuario. Si no, da 401.
  cargarUsuario(): void {
    this.http.get<ApiResponse<Usuario>>('/api/usuarios/me').subscribe({
      next: (respuesta) => {
        this.usuario.set(respuesta.data);
      },
      error: () => {
        this.usuario.set(null);
      },
    });
  }

  logout(): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>('/api/auth/logout', {});
  }
}
