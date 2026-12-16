import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable, of } from 'rxjs';

import { CLIENTE, PEDIDOS } from '../mocks/pedidos';
import { ApiResponse } from '../models/api';
import { Pedido, PedidoCompleto, PedidoEstado, PedidoRequest } from '../models/pedido';

// Crear el pedido ya va a la API. Las listas y el detalle todavía devuelven los datos de prueba.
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

  // GET /api/pedidos/mis-pedidos
  // Mientras no haya login, el cliente con la sesión iniciada es siempre CLIENTE.
  obtenerMisPedidos(): Observable<PedidoCompleto[]> {
    const misPedidos: PedidoCompleto[] = [];
    for (const pedido of PEDIDOS) {
      if (pedido.personaId === CLIENTE.id) {
        misPedidos.push(pedido);
      }
    }
    return of(misPedidos);
  }

  // GET /api/pedidos/{id}
  obtenerPedido(id: number): Observable<PedidoCompleto | undefined> {
    for (const pedido of PEDIDOS) {
      if (pedido.id === id) {
        return of(pedido);
      }
    }
    return of(undefined);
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
