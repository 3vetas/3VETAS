import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import {
  cliente,
  esperar,
  lineaCarrito,
  opciones,
  optimizacion,
  pedido,
  proyecto,
  respuesta,
  tableros,
} from '../../mocks/datos';
import { Pedido, Proyecto } from '../../models/pedido';
import { AuthService } from '../../services/auth';
import { CarritoService } from '../../services/carrito';
import { Catalogo } from '../../services/catalogo';
import { OptimizacionesService } from '../../services/optimizaciones';
import { PedidosService } from '../../services/pedidos';
import { ProyectosService } from '../../services/proyectos';
import { UsuariosService } from '../../services/usuarios';
import { Pedidos } from './pedidos';

describe('Pedidos', () => {
  let fixture: ComponentFixture<Pedidos>;
  let componente: Pedidos;
  let pagina: HTMLElement;
  let authService: AuthService;
  let carritoService: CarritoService;
  let pedidosService: PedidosService;
  let proyectosService: ProyectosService;
  let optimizacionesService: OptimizacionesService;
  let usuariosService: UsuariosService;
  let router: Router;

  const rechazado: Pedido = {
    ...pedido,
    id: 8,
    estado: 'rechazado',
    fechaPedido: '2026-12-10T10:00:00',
    historialEstados: [
      {
        id: 2,
        estado: 'rechazado',
        comentario: 'No hay stock',
        usuarioId: 3,
        fechaEstado: '2026-12-10T12:00:00',
      },
    ],
  };
  const enProduccion: Pedido = {
    ...pedido,
    id: 9,
    estado: 'en_produccion',
    fechaPedido: '2026-12-05T10:00:00',
  };
  const borrador: Proyecto = { ...proyecto, id: 6, nombre: 'Mesa' };

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    authService = TestBed.inject(AuthService);
    carritoService = TestBed.inject(CarritoService);
    pedidosService = TestBed.inject(PedidosService);
    proyectosService = TestBed.inject(ProyectosService);
    optimizacionesService = TestBed.inject(OptimizacionesService);
    usuariosService = TestBed.inject(UsuariosService);
    router = TestBed.inject(Router);

    authService.usuario.set(cliente);
    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    vi.spyOn(pedidosService, 'obtenerMisPedidos').mockReturnValue(
      of(respuesta([pedido, rechazado, enProduccion])),
    );
    vi.spyOn(proyectosService, 'obtenerMisProyectos').mockReturnValue(
      of(respuesta([proyecto, borrador])),
    );
    vi.spyOn(proyectosService, 'borrar').mockReturnValue(of(undefined));
    vi.spyOn(optimizacionesService, 'obtener').mockReturnValue(of(respuesta(optimizacion)));
    vi.spyOn(optimizacionesService, 'obtenerDeTablero').mockReturnValue(
      of(respuesta([optimizacion])),
    );
    vi.spyOn(usuariosService, 'obtenerMisDirecciones').mockReturnValue(of([]));
    vi.spyOn(TestBed.inject(Catalogo), 'obtenerTableros').mockReturnValue(of(tableros));
    vi.spyOn(TestBed.inject(Catalogo), 'obtenerOpciones').mockReturnValue(of(opciones));

    fixture = TestBed.createComponent(Pedidos);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
  });

  it('ordena los pedidos del más nuevo al más antiguo', async () => {
    await esperar(fixture);
    const ids: number[] = [];
    for (const p of componente['pedidos']()) {
      ids.push(p.id);
    }

    expect(ids).toEqual([8, 9, 7]);
  });

  it('filtra por estado', async () => {
    await esperar(fixture);
    componente['cambiarFiltroEstado']('pendiente');
    expect(componente['filtrados']().length).toBe(1);
    expect(componente['filtrados']()[0].id).toBe(7);

    componente['cambiarFiltroEstado']('');
    expect(componente['filtrados']().length).toBe(3);
  });

  it('calcula las cifras de la cabecera', async () => {
    await esperar(fixture);

    expect(componente['enTaller']()).toBe(1);
    expect(componente['enRevision']()).toBe(1);
    expect(componente['facturado']()).toBeCloseTo(108.9);
  });

  it('muestra los datos de cada pedido', async () => {
    await esperar(fixture);

    expect(componente['nombreProyecto'](5)).toBe('Estantería');
    expect(componente['nombreProyecto'](99)).toBe('Proyecto 99');
    expect(componente['materialesDe'](5)).toBe('Melamina blanco 16 mm');
    expect(componente['piezasDe'](5)).toBe(3);
    expect(componente['motivoRechazo'](rechazado)).toBe('No hay stock');
    expect(pagina.textContent).toContain('No hay stock');
  });

  it('avisa si no se pueden cargar los pedidos', async () => {
    vi.spyOn(pedidosService, 'obtenerMisPedidos').mockReturnValue(throwError(() => new Error()));
    await esperar(fixture);

    expect(pagina.textContent).toContain('No se han podido cargar tus pedidos.');
  });

  it('solo muestra como borradores los proyectos sin pedido', async () => {
    await esperar(fixture);

    expect(componente['borradores']()).toEqual([borrador]);
    expect(pagina.querySelector('.area-borrador__nombre')!.textContent).toBe('Mesa');
    expect(componente['rendimientoBorrador'](borrador)).toBe(25);
  });

  it('descarta un borrador', async () => {
    await esperar(fixture);
    carritoService.anadir({ ...lineaCarrito, proyectoId: 6 });
    componente['descartar'](borrador);

    expect(proyectosService.borrar).toHaveBeenCalledWith(6);
    expect(componente['borradores']()).toEqual([]);
    expect(carritoService.contiene(6)).toBe(false);
  });

  it('no descarta el borrador si no se confirma', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(false);
    await esperar(fixture);
    componente['descartar'](borrador);

    expect(proyectosService.borrar).not.toHaveBeenCalled();
  });

  it('pasa un borrador al carrito', async () => {
    await esperar(fixture);
    await componente['convertirAPedido'](borrador);

    const linea = carritoService.lineas()[0];
    expect(linea.proyectoId).toBe(6);
    expect(linea.nombre).toBe('Mesa');
    expect(linea.piezas).toBe(3);
    expect(linea.precioEstimado).toBe(35);
    expect(linea.optimizacionesIds).toEqual([21]);
    expect(router.navigateByUrl).toHaveBeenCalledWith('/carrito');
  });

  it('no pasa al carrito un borrador sin propuesta elegida', async () => {
    await esperar(fixture);
    vi.spyOn(optimizacionesService, 'obtenerDeTablero').mockReturnValue(of(respuesta([])));
    await componente['convertirAPedido'](borrador);

    expect(carritoService.lineas()).toEqual([]);
    expect(componente['errorBorrador']()).toContain('tiene tableros sin propuesta elegida');
  });

  it('cambia los datos personales', async () => {
    const persona = { ...cliente.persona, nombre: 'Ane' };
    vi.spyOn(usuariosService, 'cambiarPersona').mockReturnValue(of(respuesta(persona)));
    await esperar(fixture);
    componente['editarDatos']();
    componente['nombre'].set(' Ane ');
    componente['guardarDatos']();

    expect(usuariosService.cambiarPersona).toHaveBeenCalledWith(1, {
      nombre: 'Ane',
      apellidos: 'Martínez',
      telefono: '600123456',
      dni: '12345678Z',
    });
    expect(authService.usuario()!.persona.nombre).toBe('Ane');
    expect(componente['editandoDatos']()).toBe(false);
  });

  it('no guarda los datos sin nombre', async () => {
    vi.spyOn(usuariosService, 'cambiarPersona');
    await esperar(fixture);
    componente['editarDatos']();
    componente['nombre'].set('  ');
    componente['guardarDatos']();

    expect(usuariosService.cambiarPersona).not.toHaveBeenCalled();
    expect(componente['errorDatos']()).toBe('El nombre y los apellidos son obligatorios.');
  });

  it('cierra la sesión y vacía el carrito', async () => {
    vi.spyOn(authService, 'logout').mockReturnValue(of(respuesta(undefined)));
    await esperar(fixture);
    carritoService.anadir(lineaCarrito);
    componente['cerrarSesion']();

    expect(authService.usuario()).toBeNull();
    expect(carritoService.lineas()).toEqual([]);
    expect(router.navigateByUrl).toHaveBeenCalledWith('/');
  });
});
