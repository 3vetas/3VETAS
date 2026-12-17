import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable, of } from 'rxjs';

import { PEDIDOS } from '../mocks/pedidos';
import { ApiResponse } from '../models/api';
import { Pedido, PedidoCompleto, PedidoRequest } from '../models/pedido';

// Todo va a la API menos la lista del panel, que todavía devuelve los datos de prueba.
@Service()
export class PedidosService {
  private readonly http = inject(HttpClient);

  crear(pedido: PedidoRequest): Observable<ApiResponse<Pedido>> {
    return this.http.post<ApiResponse<Pedido>>('/api/pedidos', pedido);
  }

  // GET /api/pedidos (panel de administración)
  obtenerPedidos(): Observable<PedidoCompleto[]> {
    return of(PEDIDOS);
  }

  // Solo los pedidos del usuario con la sesión iniciada.
  obtenerMisPedidos(): Observable<ApiResponse<Pedido[]>> {
    return this.http.get<ApiResponse<Pedido[]>>('/api/pedidos/mis-pedidos');
  }

  // La API solo deja verlo a su cliente, a PRODUCCION y a ADMIN.
  obtenerPedido(id: number): Observable<ApiResponse<Pedido>> {
    return this.http.get<ApiResponse<Pedido>>('/api/pedidos/' + id);
  }

  // La API solo deja cancelar en pendiente o aceptado y durante las 2 primeras horas. Si el
  // pedido estaba aceptado, devuelve el stock.
  cancelarPedido(id: number): Observable<ApiResponse<Pedido>> {
    return this.http.patch<ApiResponse<Pedido>>('/api/pedidos/' + id, {
      estado: 'cancelado',
    });
  }
}
