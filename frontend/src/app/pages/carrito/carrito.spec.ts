import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import {
  direccionEnvio,
  direccionFacturacion,
  lineaCarrito,
  pedido,
  respuesta,
} from '../../mocks/datos';
import { CarritoService } from '../../services/carrito';
import { PedidosService } from '../../services/pedidos';
import { UsuariosService } from '../../services/usuarios';
import { Carrito } from './carrito';

describe('Carrito', () => {
  let fixture: ComponentFixture<Carrito>;
  let componente: Carrito;
  let pagina: HTMLElement;
  let carritoService: CarritoService;
  let pedidosService: PedidosService;
  let usuariosService: UsuariosService;

  const otraLinea = { ...lineaCarrito, proyectoId: 8, nombre: 'Mesa', precioEstimado: 70 };

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    carritoService = TestBed.inject(CarritoService);
    pedidosService = TestBed.inject(PedidosService);
    usuariosService = TestBed.inject(UsuariosService);
    vi.spyOn(pedidosService, 'crear').mockReturnValue(of(respuesta(pedido)));
    vi.spyOn(usuariosService, 'obtenerMisDirecciones').mockReturnValue(
      of([direccionEnvio, direccionFacturacion]),
    );

    fixture = TestBed.createComponent(Carrito);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
  });

  it('no deja seguir si está vacío', () => {
    fixture.detectChanges();

    expect(componente['puedeSeguir']()).toBe(false);
    expect(componente['total']()).toBe(0);
    expect(componente['eficienciaGlobal']()).toBe(0);
  });

  it('muestra los proyectos', () => {
    carritoService.anadir(lineaCarrito);
    carritoService.anadir(otraLinea);
    fixture.detectChanges();
    const nombres = pagina.querySelectorAll('.carrito-proyecto__nombre');

    expect(nombres.length).toBe(2);
    expect(nombres[0].textContent).toBe('Proyecto: Estantería');
    expect(nombres[1].textContent).toBe('Proyecto: Mesa');
  });

  it('calcula el total con el corte y el IVA', () => {
    carritoService.anadir(lineaCarrito);
    fixture.detectChanges();

    expect(componente['totalMaterial']()).toBe(35);
    expect(componente['costeCorte']()).toBe(10);
    expect(componente['baseImponible']()).toBe(45);
    expect(componente['importeIva']()).toBe(9.45);
    expect(componente['total']()).toBeCloseTo(54.45);
  });

  it('cobra el corte de cada proyecto', () => {
    carritoService.anadir(lineaCarrito);
    carritoService.anadir(otraLinea);
    fixture.detectChanges();

    expect(componente['costeCorte']()).toBe(20);
    expect(componente['baseImponible']()).toBe(125);
    expect(componente['importeIva']()).toBe(26.25);
    expect(componente['total']()).toBeCloseTo(151.25);
  });

  it('redondea el IVA a céntimos', () => {
    carritoService.anadir({ ...lineaCarrito, precioEstimado: 35.55 });
    fixture.detectChanges();

    expect(componente['importeIva']()).toBe(9.57);
  });

  it('calcula los tableros y la eficiencia', () => {
    carritoService.anadir(lineaCarrito);
    carritoService.anadir(otraLinea);
    fixture.detectChanges();

    expect(componente['totalTableros']()).toBe(2);
    expect(componente['totalMateriales']()).toBe(2);
    expect(componente['eficienciaGlobal']()).toBe(25);
  });

  it('elige la primera dirección de cada tipo', () => {
    carritoService.anadir(lineaCarrito);
    fixture.detectChanges();

    expect(componente['direccionEnvioId']()).toBe(31);
    expect(componente['direccionFacturacionId']()).toBe(32);
    expect(componente['puedeEnviar']()).toBe(true);
    expect(componente['textoDireccion'](direccionEnvio)).toBe(
      'Calle Mayor 12, 48001 Bilbao (Bizkaia)',
    );
  });

  it('no deja enviar sin direcciones', () => {
    vi.spyOn(usuariosService, 'obtenerMisDirecciones').mockReturnValue(of([]));
    carritoService.anadir(lineaCarrito);
    fixture.detectChanges();
    expect(componente['puedeEnviar']()).toBe(false);

    componente['irAPaso'](2);
    expect(componente['puedeSeguir']()).toBe(false);
  });

  it('quita un proyecto', () => {
    carritoService.anadir(lineaCarrito);
    fixture.detectChanges();
    componente['quitar'](5);

    expect(componente['lineas']().length).toBe(0);
  });

  it('crea un pedido por cada proyecto y vacía el carrito', async () => {
    carritoService.anadir(lineaCarrito);
    carritoService.anadir(otraLinea);
    fixture.detectChanges();
    await componente['enviar']();

    expect(pedidosService.crear).toHaveBeenCalledTimes(2);
    expect(pedidosService.crear).toHaveBeenCalledWith({
      proyectoId: 5,
      direccionEnvioId: 31,
      direccionFacturacionId: 32,
      optimizacionesIds: [21],
    });
    expect(componente['pedidosCreados']()).toEqual(['#0007', '#0007']);
    expect(componente['lineas']().length).toBe(0);
  });

  it('deja el proyecto en el carrito si falla el envío', async () => {
    const error = new HttpErrorResponse({ status: 409, error: { message: 'Sin stock' } });
    vi.spyOn(pedidosService, 'crear').mockReturnValue(throwError(() => error));
    carritoService.anadir(lineaCarrito);
    carritoService.anadir(otraLinea);
    fixture.detectChanges();
    await componente['enviar']();

    expect(pedidosService.crear).toHaveBeenCalledTimes(1);
    expect(componente['lineas']().length).toBe(2);
    expect(componente['errorEnvio']()).toBe('No se ha podido enviar «Estantería»: Sin stock');
    expect(componente['enviando']()).toBe(false);
  });
});
