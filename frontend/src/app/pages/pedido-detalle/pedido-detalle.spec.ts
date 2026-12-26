import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import {
  cliente,
  esperar,
  opciones,
  operario,
  optimizacion,
  pedido,
  proyecto,
  respuesta,
  tableros,
} from '../../mocks/datos';
import { Pedido } from '../../models/pedido';
import { AuthService } from '../../services/auth';
import { Catalogo } from '../../services/catalogo';
import { OptimizacionesService } from '../../services/optimizaciones';
import { PedidosService } from '../../services/pedidos';
import { ProyectosService } from '../../services/proyectos';
import { UsuariosService } from '../../services/usuarios';
import { PedidoDetalle } from './pedido-detalle';

describe('PedidoDetalle', () => {
  let fixture: ComponentFixture<PedidoDetalle>;
  let componente: PedidoDetalle;
  let pagina: HTMLElement;
  let pedidosService: PedidosService;
  let usuariosService: UsuariosService;

  const reciente: Pedido = { ...pedido, fechaPedido: new Date().toISOString() };

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    pedidosService = TestBed.inject(PedidosService);
    usuariosService = TestBed.inject(UsuariosService);
    TestBed.inject(AuthService).usuario.set(cliente);
    vi.spyOn(pedidosService, 'obtenerPedido').mockReturnValue(of(respuesta(pedido)));
    vi.spyOn(usuariosService, 'obtenerPersona').mockReturnValue(of(respuesta(cliente.persona)));
    vi.spyOn(TestBed.inject(ProyectosService), 'obtenerProyecto').mockReturnValue(
      of(respuesta(proyecto)),
    );
    vi.spyOn(TestBed.inject(OptimizacionesService), 'obtener').mockReturnValue(
      of(respuesta(optimizacion)),
    );
    vi.spyOn(TestBed.inject(Catalogo), 'obtenerTableros').mockReturnValue(of(tableros));
    vi.spyOn(TestBed.inject(Catalogo), 'obtenerOpciones').mockReturnValue(of(opciones));

    fixture = TestBed.createComponent(PedidoDetalle);
    fixture.componentRef.setInput('id', '7');
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
  });

  it('muestra el pedido con sus planos', async () => {
    await esperar(fixture);

    expect(pagina.querySelector('h1')!.textContent).toBe('Pedido #0007 · Estantería');
    expect(pagina.querySelectorAll('app-plano-corte').length).toBe(1);
    expect(componente['totalPiezas']()).toBe(3);
    expect(componente['totalTableros']()).toBe(1);
    expect(usuariosService.obtenerPersona).not.toHaveBeenCalled();
  });

  it('pide los datos del cliente si lo mira producción', async () => {
    TestBed.inject(AuthService).usuario.set(operario);
    await esperar(fixture);

    expect(usuariosService.obtenerPersona).toHaveBeenCalledWith(1);
    expect(componente['pedido']()!.persona.nombre).toBe('Ana');
    expect(componente['esCliente']()).toBe(false);
  });

  it('muestra la página no encontrada si no existe', async () => {
    const error = new HttpErrorResponse({ status: 404 });
    vi.spyOn(pedidosService, 'obtenerPedido').mockReturnValue(throwError(() => error));
    await esperar(fixture);

    expect(pagina.querySelector('h1')!.textContent).toContain('Página no encontrada');
  });

  it('muestra un error si falla la API', async () => {
    const error = new HttpErrorResponse({ status: 500 });
    vi.spyOn(pedidosService, 'obtenerPedido').mockReturnValue(throwError(() => error));
    await esperar(fixture);

    expect(pagina.textContent).toContain('No se ha podido cargar el pedido.');
  });

  it('no deja cancelar cuando han pasado 2 horas', async () => {
    await esperar(fixture);

    expect(componente['sePuedeCancelar'](componente['pedido']()!)).toBe(false);
  });

  it('solo deja cancelar un pedido pendiente o aceptado', async () => {
    vi.spyOn(pedidosService, 'obtenerPedido').mockReturnValue(of(respuesta(reciente)));
    await esperar(fixture);
    const completo = componente['pedido']()!;

    expect(componente['sePuedeCancelar'](completo)).toBe(true);
    expect(componente['sePuedeCancelar']({ ...completo, estado: 'aceptado' })).toBe(true);
    expect(componente['sePuedeCancelar']({ ...completo, estado: 'en_produccion' })).toBe(false);
    expect(componente['sePuedeCancelar']({ ...completo, personaId: 2 })).toBe(false);
  });

  it('cancela el pedido', async () => {
    const cancelado: Pedido = { ...reciente, estado: 'cancelado' };
    vi.spyOn(pedidosService, 'cancelarPedido').mockReturnValue(of(respuesta(cancelado)));
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await esperar(fixture);
    componente['cancelar']();

    expect(pedidosService.cancelarPedido).toHaveBeenCalledWith(7);
    expect(componente['pedido']()!.estado).toBe('cancelado');
  });

  it('muestra el error si no se puede cancelar', async () => {
    const error = new HttpErrorResponse({ status: 409, error: { message: 'Fuera de plazo' } });
    vi.spyOn(pedidosService, 'cancelarPedido').mockReturnValue(throwError(() => error));
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await esperar(fixture);
    componente['cancelar']();

    expect(componente['pedido']()!.estado).toBe('pendiente');
    expect(componente['errorCancelar']()).toBe(
      'No se ha podido cancelar el pedido: Fuera de plazo',
    );
  });
});
