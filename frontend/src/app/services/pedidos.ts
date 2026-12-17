import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable, of } from 'rxjs';

import { CLIENTE, PEDIDOS } from '../mocks/pedidos';
import { ApiResponse } from '../models/api';
import { Pedido, PedidoCompleto, PedidoEstado, PedidoRequest } from '../models/pedido';

// Crear el pedido, los pedidos del cliente y el detalle ya van a la API. La lista del panel y
// cancelar todavía usan los datos de prueba.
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

  // PATCH /api/pedidos/{id} con { estado: 'cancelado' }
  cancelarPedido(id: number): Observable<PedidoCompleto | undefined> {
    for (let i = 0; i < PEDIDOS.length; i++) {
      if (PEDIDOS[i].id === id) {
        const cambio: PedidoEstado = {
          id: -(PEDIDOS[i].historialEstados.length + 1),
          estado: 'cancelado',
          comentario: 'Pedido cancelado por el cliente',
          usuarioId: CLIENTE.id,
          fechaEstado: new Date().toISOString(),
        };
        const cancelado: PedidoCompleto = {
          ...PEDIDOS[i],
          estado: 'cancelado',
          fechaActualizacion: cambio.fechaEstado,
          historialEstados: [...PEDIDOS[i].historialEstados, cambio],
        };
        PEDIDOS[i] = cancelado;
        return of(cancelado);
      }
    }
    return of(undefined);
  }
}
