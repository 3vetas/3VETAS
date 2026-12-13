import { Service } from '@angular/core';
import { Observable, of } from 'rxjs';

import { ROLES, USUARIOS } from '../mocks/usuarios';
import { Rol, Usuario } from '../models/usuario';

// De momento devuelve los datos de prueba. Cuando el backend tenga el endpoint,
// solo habrá que cambiar este método por una llamada con HttpClient.
@Service()
export class UsuariosService {
  // GET /api/usuarios (panel de administración)
  obtenerUsuarios(): Observable<Usuario[]> {
    return of(USUARIOS);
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
