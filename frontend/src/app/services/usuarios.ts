import { Service } from '@angular/core';
import { Observable, of } from 'rxjs';

import { CLIENTE } from '../mocks/pedidos';
import { DIRECCIONES, ROLES, USUARIOS } from '../mocks/usuarios';
import { Direccion, Rol, Usuario } from '../models/usuario';

// De momento devuelve los datos de prueba. Cuando el backend tenga el endpoint,
// solo habrá que cambiar este método por una llamada con HttpClient.
@Service()
export class UsuariosService {
  // GET /api/usuarios (panel de administración)
  obtenerUsuarios(): Observable<Usuario[]> {
    return of(USUARIOS);
  }

  // GET /api/personas/{personaId}/direcciones, con la persona de GET /api/usuarios/me.
  // Mientras no haya login, la persona con la sesión iniciada es siempre CLIENTE.
  obtenerMisDirecciones(): Observable<Direccion[]> {
    const direcciones: Direccion[] = [];
    for (const d of DIRECCIONES) {
      if (d.personaId === CLIENTE.id) {
        direcciones.push({
          id: d.id,
          tipo: d.tipo,
          direccion: d.direccion,
          cp: d.cp,
          municipio: d.municipio,
          provincia: d.provincia,
          pais: d.pais,
        });
      }
    }
    return of(direcciones);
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
