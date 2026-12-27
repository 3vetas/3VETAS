import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiResponse } from '../models/api';
import { Optimizacion } from '../models/planificador';

@Service()
export class OptimizacionesService {
  private readonly http = inject(HttpClient);

  // La API calcula las propuestas del tablero con las piezas que tiene guardadas, borra las
  // anteriores y devuelve como mucho 3.
  calcular(tableroProyectoId: number): Observable<ApiResponse<Optimizacion[]>> {
    return this.http.post<ApiResponse<Optimizacion[]>>('/api/optimizaciones', {
      tableroProyectoId: tableroProyectoId,
    });
  }

  obtenerDeTablero(tableroProyectoId: number): Observable<ApiResponse<Optimizacion[]>> {
    return this.http.get<ApiResponse<Optimizacion[]>>(
      '/api/tableros-proyecto/' + tableroProyectoId + '/optimizaciones',
    );
  }

  obtener(id: number): Observable<ApiResponse<Optimizacion>> {
    return this.http.get<ApiResponse<Optimizacion>>('/api/optimizaciones/' + id);
  }

  // Al elegir una, la API quita la marca a las demás propuestas del mismo tablero.
  elegir(id: number): Observable<ApiResponse<Optimizacion>> {
    return this.http.patch<ApiResponse<Optimizacion>>('/api/optimizaciones/' + id, {
      seleccionada: true,
    });
  }
}
