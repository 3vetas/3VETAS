import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiResponse } from '../models/api';
import { Proyecto, ProyectoRequest } from '../models/pedido';

@Service()
export class ProyectosService {
  private readonly http = inject(HttpClient);

  // Crea el proyecto con sus tableros y sus piezas en una sola petición.
  crear(proyecto: ProyectoRequest): Observable<ApiResponse<Proyecto>> {
    return this.http.post<ApiResponse<Proyecto>>('/api/proyectos', proyecto);
  }

  // La API no deja borrar un proyecto que ya está en un pedido.
  borrar(id: number): Observable<void> {
    return this.http.delete<void>('/api/proyectos/' + id);
  }
}
