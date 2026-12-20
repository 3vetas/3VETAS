import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { catchError, map, Observable, of } from 'rxjs';

import { ApiResponse } from '../models/api';
import { Direccion, DireccionRequest, Persona, Usuario } from '../models/usuario';
import { AuthService } from './auth';

@Service()
export class UsuariosService {
  private readonly http = inject(HttpClient);
  private readonly authService = inject(AuthService);

  obtenerUsuarios(): Observable<ApiResponse<Usuario[]>> {
    return this.http.get<ApiResponse<Usuario[]>>('/api/usuarios');
  }

  obtenerPersona(id: number): Observable<ApiResponse<Persona>> {
    return this.http.get<ApiResponse<Persona>>('/api/personas/' + id);
  }

  cambiarPersona(
    id: number,
    datos: { nombre: string; apellidos: string; telefono: string; dni: string },
  ): Observable<ApiResponse<Persona>> {
    return this.http.put<ApiResponse<Persona>>('/api/personas/' + id, datos);
  }

  // Las direcciones de la persona del usuario con la sesión iniciada. Si falla, lista vacía.
  obtenerMisDirecciones(): Observable<Direccion[]> {
    const usuario = this.authService.usuario();
    if (!usuario) {
      return of([]);
    }
    return this.http
      .get<ApiResponse<Direccion[]>>('/api/personas/' + usuario.persona.id + '/direcciones')
      .pipe(
        map((respuesta) => respuesta.data),
        catchError(() => of([])),
      );
  }

  crearDireccion(datos: DireccionRequest): Observable<ApiResponse<Direccion>> {
    const personaId = this.authService.usuario()!.persona.id;
    return this.http.post<ApiResponse<Direccion>>(
      '/api/personas/' + personaId + '/direcciones',
      datos,
    );
  }

  cambiarDireccion(id: number, datos: DireccionRequest): Observable<ApiResponse<Direccion>> {
    return this.http.put<ApiResponse<Direccion>>('/api/direcciones/' + id, datos);
  }

  borrarDireccion(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>('/api/direcciones/' + id);
  }

  cambiarRol(id: number, rolId: number): Observable<ApiResponse<Usuario>> {
    return this.http.patch<ApiResponse<Usuario>>('/api/usuarios/' + id, { rolId: rolId });
  }
}
