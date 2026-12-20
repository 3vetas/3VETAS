import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiResponse } from '../models/api';
import { Proyecto, ProyectoRequest } from '../models/pedido';
import {
  Pieza,
  PiezaRequest,
  TableroProyecto,
  TableroProyectoRequest,
} from '../models/planificador';

@Service()
export class ProyectosService {
  private readonly http = inject(HttpClient);

  obtenerProyectos(): Observable<ApiResponse<Proyecto[]>> {
    return this.http.get<ApiResponse<Proyecto[]>>('/api/proyectos');
  }

  obtenerMisProyectos(): Observable<ApiResponse<Proyecto[]>> {
    return this.http.get<ApiResponse<Proyecto[]>>('/api/proyectos/mis-proyectos');
  }

  obtenerProyecto(id: number): Observable<ApiResponse<Proyecto>> {
    return this.http.get<ApiResponse<Proyecto>>('/api/proyectos/' + id);
  }

  // Crea el proyecto con sus tableros y sus piezas en una sola petición.
  crear(proyecto: ProyectoRequest): Observable<ApiResponse<Proyecto>> {
    return this.http.post<ApiResponse<Proyecto>>('/api/proyectos', proyecto);
  }

  // Solo cambia el nombre y la descripción.
  actualizar(id: number, nombre: string, descripcion: string): Observable<ApiResponse<Proyecto>> {
    return this.http.put<ApiResponse<Proyecto>>('/api/proyectos/' + id, {
      nombre: nombre,
      descripcion: descripcion,
    });
  }

  // La API no deja borrar un proyecto que ya está en un pedido.
  borrar(id: number): Observable<void> {
    return this.http.delete<void>('/api/proyectos/' + id);
  }

  crearTablero(
    proyectoId: number,
    tablero: TableroProyectoRequest,
  ): Observable<ApiResponse<TableroProyecto>> {
    return this.http.post<ApiResponse<TableroProyecto>>(
      '/api/proyectos/' + proyectoId + '/tableros',
      tablero,
    );
  }

  cambiarTablero(
    id: number,
    datos: { tipoTableroId: number; acabadoId: number; grosorId: number },
  ): Observable<ApiResponse<TableroProyecto>> {
    return this.http.put<ApiResponse<TableroProyecto>>('/api/tableros-proyecto/' + id, datos);
  }

  borrarTablero(id: number): Observable<void> {
    return this.http.delete<void>('/api/tableros-proyecto/' + id);
  }

  crearPieza(tableroProyectoId: number, pieza: PiezaRequest): Observable<ApiResponse<Pieza>> {
    return this.http.post<ApiResponse<Pieza>>(
      '/api/tableros-proyecto/' + tableroProyectoId + '/piezas',
      pieza,
    );
  }

  editarPieza(id: number, pieza: PiezaRequest): Observable<ApiResponse<Pieza>> {
    return this.http.put<ApiResponse<Pieza>>('/api/piezas/' + id, pieza);
  }

  borrarPieza(id: number): Observable<void> {
    return this.http.delete<void>('/api/piezas/' + id);
  }
}
