import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiResponse } from '../models/api';
import { EstadoPedido, Pedido, PedidoRequest } from '../models/pedido';

@Service()
export class PedidosService {
  private readonly http = inject(HttpClient);

  crear(pedido: PedidoRequest): Observable<ApiResponse<Pedido>> {
    return this.http.post<ApiResponse<Pedido>>('/api/pedidos', pedido);
  }

  obtenerPedidos(): Observable<ApiResponse<Pedido[]>> {
    return this.http.get<ApiResponse<Pedido[]>>('/api/pedidos');
  }

  // Solo los pedidos del usuario con la sesión iniciada.
  obtenerMisPedidos(): Observable<ApiResponse<Pedido[]>> {
    return this.http.get<ApiResponse<Pedido[]>>('/api/pedidos/mis-pedidos');
  }

  // La API solo deja verlo a su cliente, a PRODUCCION y a ADMIN.
  obtenerPedido(id: number): Observable<ApiResponse<Pedido>> {
    return this.http.get<ApiResponse<Pedido>>('/api/pedidos/' + id);
  }

  cambiarEstado(
    id: number,
    estado: EstadoPedido,
    comentario: string,
  ): Observable<ApiResponse<Pedido>> {
    if (comentario === '') {
      return this.http.patch<ApiResponse<Pedido>>('/api/pedidos/' + id, { estado: estado });
    }
    return this.http.patch<ApiResponse<Pedido>>('/api/pedidos/' + id, {
      estado: estado,
      comentario: comentario,
    });
  }

  // La API solo deja cancelar en pendiente o aceptado y durante las 2 primeras horas. Si el
  // pedido estaba aceptado, devuelve el stock.
  cancelarPedido(id: number): Observable<ApiResponse<Pedido>> {
    return this.http.patch<ApiResponse<Pedido>>('/api/pedidos/' + id, {
      estado: 'cancelado',
    });
  }
}
