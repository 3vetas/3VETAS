import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { PedidosService } from './pedidos';

describe('PedidosService', () => {
  let service: PedidosService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(PedidosService);
    http = TestBed.inject(HttpTestingController);
  });

  it('crea un pedido', () => {
    const datos = {
      proyectoId: 5,
      direccionEnvioId: 31,
      direccionFacturacionId: 32,
      optimizacionesIds: [21],
    };
    service.crear(datos).subscribe();

    const peticion = http.expectOne('/api/pedidos');
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual(datos);
  });

  it('pide los pedidos', () => {
    service.obtenerPedidos().subscribe();
    service.obtenerMisPedidos().subscribe();
    service.obtenerPedido(7).subscribe();

    expect(http.expectOne('/api/pedidos').request.method).toBe('GET');
    expect(http.expectOne('/api/pedidos/mis-pedidos').request.method).toBe('GET');
    expect(http.expectOne('/api/pedidos/7').request.method).toBe('GET');
  });

  it('cambia el estado sin comentario', () => {
    service.cambiarEstado(7, 'aceptado', '').subscribe();

    const peticion = http.expectOne('/api/pedidos/7');
    expect(peticion.request.method).toBe('PATCH');
    expect(peticion.request.body).toEqual({ estado: 'aceptado' });
  });

  it('envía el motivo al rechazar', () => {
    service.cambiarEstado(7, 'rechazado', 'No hay stock').subscribe();

    const peticion = http.expectOne('/api/pedidos/7');
    expect(peticion.request.body).toEqual({ estado: 'rechazado', comentario: 'No hay stock' });
  });

  it('cancela un pedido', () => {
    service.cancelarPedido(7).subscribe();

    const peticion = http.expectOne('/api/pedidos/7');
    expect(peticion.request.method).toBe('PATCH');
    expect(peticion.request.body).toEqual({ estado: 'cancelado' });
  });
});
