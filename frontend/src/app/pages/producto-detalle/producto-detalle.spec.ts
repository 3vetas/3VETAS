import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import {
  cliente,
  operario,
  optimizacion,
  proyecto,
  respuesta,
  tableroBlanco,
  tableroBlancoGrande,
  tableroMdf,
  tableros,
} from '../../mocks/datos';
import { AuthService } from '../../services/auth';
import { CarritoService } from '../../services/carrito';
import { Catalogo } from '../../services/catalogo';
import { OptimizacionesService } from '../../services/optimizaciones';
import { ProyectosService } from '../../services/proyectos';
import { ProductoDetalle } from './producto-detalle';

describe('ProductoDetalle', () => {
  let fixture: ComponentFixture<ProductoDetalle>;
  let componente: ProductoDetalle;
  let pagina: HTMLElement;
  let authService: AuthService;
  let carritoService: CarritoService;
  let proyectosService: ProyectosService;
  let optimizacionesService: OptimizacionesService;
  let router: Router;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    authService = TestBed.inject(AuthService);
    carritoService = TestBed.inject(CarritoService);
    proyectosService = TestBed.inject(ProyectosService);
    optimizacionesService = TestBed.inject(OptimizacionesService);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    vi.spyOn(TestBed.inject(Catalogo), 'obtenerTableros').mockReturnValue(of(tableros));
    vi.spyOn(proyectosService, 'crear').mockReturnValue(of(respuesta(proyecto)));
    vi.spyOn(proyectosService, 'borrar').mockReturnValue(of(undefined));
    vi.spyOn(optimizacionesService, 'calcular').mockReturnValue(of(respuesta([optimizacion])));
    vi.spyOn(optimizacionesService, 'elegir').mockReturnValue(of(respuesta(optimizacion)));

    fixture = TestBed.createComponent(ProductoDetalle);
    fixture.componentRef.setInput('id', '1');
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
    fixture.detectChanges();
  });

  it('muestra el tablero de la ruta', () => {
    expect(pagina.querySelector('h1')!.textContent).toContain('Melamina blanco 16 mm');

    fixture.componentRef.setInput('id', '9');
    fixture.detectChanges();
    expect(pagina.querySelector('h1')!.textContent).toContain('MDF crudo 19 mm');
  });

  it('muestra la página no encontrada si no existe', () => {
    fixture.componentRef.setInput('id', '99');
    fixture.detectChanges();

    expect(pagina.querySelector('h1')!.textContent).toContain('Página no encontrada');
  });

  it('usa el nombre del material si no hay descripción', () => {
    const tablero = { ...tableroBlanco, descripcion: '' };

    expect(componente['titulo'](tablero)).toBe('Melamina · Blanco · 16 mm');
  });

  it('no deja pedir menos de 1 ni más del stock', () => {
    componente['cambiarCantidad'](-1);
    expect(componente['cantidad']()).toBe(1);

    componente['cambiarCantidad'](1);
    componente['cambiarCantidad'](1);
    componente['cambiarCantidad'](1);
    expect(componente['cantidad']()).toBe(3);
  });

  it('vuelve a 1 al cambiar de tablero', () => {
    componente['cambiarCantidad'](1);
    fixture.componentRef.setInput('id', '9');
    fixture.detectChanges();

    expect(componente['cantidad']()).toBe(1);
  });

  it('compara el precio de los formatos', () => {
    expect(componente['diferencia'](tableroBlanco, tableroBlanco)).toBe('Base / ud.');
    expect(componente['diferencia'](tableroBlancoGrande, tableroBlanco)).toBe('+100,00 % / ud.');
    expect(componente['diferencia'](tableroBlanco, tableroBlancoGrande)).toBe('-50,00 % / ud.');
  });

  it('pone la etiqueta de cada formato', () => {
    expect(componente['etiquetaFormato'](tableroBlanco)).toBe('Estándar habitual');
    expect(componente['etiquetaFormato'](tableroBlancoGrande)).toBe('Gran formato');

    fixture.componentRef.setInput('id', '9');
    fixture.detectChanges();
    expect(componente['etiquetaFormato'](tableroMdf)).toBe('Formato único');
  });

  it('calcula la superficie en metros cuadrados', () => {
    expect(componente['superficie'](tableroBlanco)).toBe('2,98 m²');
  });

  it('solo pueden comprar los clientes y los invitados', () => {
    expect(componente['puedeComprar']()).toBe(true);

    authService.usuario.set(cliente);
    expect(componente['puedeComprar']()).toBe(true);

    authService.usuario.set(operario);
    expect(componente['puedeComprar']()).toBe(false);
  });

  it('manda al login si se compra sin sesión', async () => {
    await componente['comprarEntero'](tableroBlanco);

    expect(router.navigateByUrl).toHaveBeenCalledWith('/login');
    expect(proyectosService.crear).not.toHaveBeenCalled();
  });

  it('añade el tablero entero al carrito', async () => {
    authService.usuario.set(cliente);
    componente['cambiarCantidad'](1);
    await componente['comprarEntero'](tableroBlanco);

    const lineas = carritoService.lineas();
    expect(lineas.length).toBe(1);
    expect(lineas[0].proyectoId).toBe(5);
    expect(lineas[0].tableros).toBe(2);
    expect(lineas[0].optimizacionesIds).toEqual([21]);
    expect(lineas[0].detalle![0].listaPiezas).toEqual(['2 uds: Tablero entero 2440 × 1220 mm']);
    expect(router.navigateByUrl).toHaveBeenCalledWith('/carrito');
  });

  it('borra el proyecto si no hay propuesta con ese formato', async () => {
    authService.usuario.set(cliente);
    await componente['comprarEntero'](tableroBlancoGrande);

    expect(proyectosService.borrar).toHaveBeenCalledWith(5);
    expect(carritoService.lineas().length).toBe(0);
    expect(componente['errorCompra']()).toBe(
      'No se ha podido preparar el pedido con este formato.',
    );
  });

  it('borra el proyecto y muestra el error si falla la API', async () => {
    const error = new HttpErrorResponse({ status: 409, error: { message: 'Sin stock' } });
    vi.spyOn(optimizacionesService, 'calcular').mockReturnValue(throwError(() => error));
    authService.usuario.set(cliente);
    await componente['comprarEntero'](tableroBlanco);

    expect(proyectosService.borrar).toHaveBeenCalledWith(5);
    expect(componente['errorCompra']()).toBe('Sin stock');
    expect(componente['comprando']()).toBe(false);
  });
});
