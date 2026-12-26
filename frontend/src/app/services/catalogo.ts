import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Service, signal } from '@angular/core';
import { catchError, forkJoin, map, Observable, of } from 'rxjs';

import { ApiResponse } from '../models/api';
import {
  Acabado,
  Formato,
  Grosor,
  OpcionesCatalogo,
  Tablero,
  TableroCompleto,
  TableroRequest,
  TipoTablero,
} from '../models/catalogo';

interface ListasCatalogo {
  tableros: Tablero[];
  tipos: TipoTablero[];
  acabados: Acabado[];
  formatos: Formato[];
  grosores: Grosor[];
}

@Service()
export class Catalogo {
  private readonly http = inject(HttpClient);

  // La API pide la sesión iniciada para ver el catálogo.
  readonly sinSesion = signal(false);
  readonly errorCarga = signal(false);

  readonly tiposElegidos = signal<number[]>([]);
  readonly grosorElegido = signal(0);
  readonly acabadoElegido = signal(0);

  // El backend devuelve cada tablero solo con los id de sus características, así que hay que
  // pedir también esas cuatro listas. Si algo falla, devuelve la lista vacía.
  obtenerTableros(): Observable<TableroCompleto[]> {
    return forkJoin({
      tableros: this.http.get<ApiResponse<Tablero[]>>('/api/tableros'),
      tipos: this.http.get<ApiResponse<TipoTablero[]>>('/api/tipos-tablero'),
      acabados: this.http.get<ApiResponse<Acabado[]>>('/api/acabados'),
      formatos: this.http.get<ApiResponse<Formato[]>>('/api/formatos'),
      grosores: this.http.get<ApiResponse<Grosor[]>>('/api/grosores'),
    }).pipe(
      map((respuestas) => {
        this.sinSesion.set(false);
        this.errorCarga.set(false);
        return completarTableros({
          tableros: respuestas.tableros.data,
          tipos: respuestas.tipos.data,
          acabados: respuestas.acabados.data,
          formatos: respuestas.formatos.data,
          grosores: respuestas.grosores.data,
        });
      }),
      catchError((error) => {
        if (error instanceof HttpErrorResponse && error.status === 401) {
          this.sinSesion.set(true);
        } else {
          this.errorCarga.set(true);
        }
        return of([]);
      }),
    );
  }

  // Las listas para los desplegables del formulario de tablero del panel.
  obtenerOpciones(): Observable<OpcionesCatalogo> {
    return forkJoin({
      tipos: this.http.get<ApiResponse<TipoTablero[]>>('/api/tipos-tablero'),
      acabados: this.http.get<ApiResponse<Acabado[]>>('/api/acabados'),
      formatos: this.http.get<ApiResponse<Formato[]>>('/api/formatos'),
      grosores: this.http.get<ApiResponse<Grosor[]>>('/api/grosores'),
    }).pipe(
      map((respuestas) => {
        return {
          tipos: respuestas.tipos.data,
          acabados: respuestas.acabados.data,
          formatos: respuestas.formatos.data,
          grosores: respuestas.grosores.data,
        };
      }),
    );
  }

  crearTablero(datos: TableroRequest): Observable<ApiResponse<Tablero>> {
    return this.http.post<ApiResponse<Tablero>>('/api/tableros', datos);
  }

  cambiarTablero(id: number, datos: TableroRequest): Observable<ApiResponse<Tablero>> {
    return this.http.put<ApiResponse<Tablero>>('/api/tableros/' + id, datos);
  }
}

export function completarTableros(listas: ListasCatalogo): TableroCompleto[] {
  return listas.tableros.map((tablero) => ({
    ...tablero,
    tipoTablero: buscar(listas.tipos, tablero.tipoTableroId),
    acabado: buscar(listas.acabados, tablero.acabadoId),
    formato: buscar(listas.formatos, tablero.formatoId),
    grosor: buscar(listas.grosores, tablero.grosorId),
  }));
}

// Las claves ajenas de la base de datos garantizan que el id existe.
function buscar<T extends { id: number }>(lista: T[], id: number): T {
  return lista.find((item) => item.id === id)!;
}
