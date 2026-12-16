import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { catchError, map, Observable, of } from 'rxjs';

import { ROLES, USUARIOS } from '../mocks/usuarios';
import { ApiResponse } from '../models/api';
import { Direccion, Rol, Usuario } from '../models/usuario';
import { AuthService } from './auth';

// Las direcciones ya vienen de la API. Los usuarios y el cambio de rol todavía devuelven los
// datos de prueba.
@Service()
export class UsuariosService {
  private readonly http = inject(HttpClient);
  private readonly authService = inject(AuthService);

  // GET /api/usuarios (panel de administración)
  obtenerUsuarios(): Observable<Usuario[]> {
    return of(USUARIOS);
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

  // Los roles son fijos en la BBDD y la API no tiene un endpoint para pedirlos.
  obtenerRoles(): Observable<Rol[]> {
    return of(ROLES);
  }

  // PATCH /api/usuarios/{id} con { rolId }
  cambiarRol(id: number, rolId: number): Observable<Usuario | undefined> {
    let rolNuevo: Rol | undefined;
    for (const rol of ROLES) {
      if (rol.id === rolId) {
        rolNuevo = rol;
      }
    }
    if (!rolNuevo) {
      return of(undefined);
    }

    for (let i = 0; i < USUARIOS.length; i++) {
      if (USUARIOS[i].id === id) {
        const cambiado: Usuario = { ...USUARIOS[i], rol: rolNuevo };
        USUARIOS[i] = cambiado;
        return of(cambiado);
      }
    }
    return of(undefined);
  }
}
