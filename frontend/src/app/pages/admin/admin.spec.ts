import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import {
  administrador,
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
import { Usuario } from '../../models/usuario';
import { AuthService } from '../../services/auth';
import { Catalogo } from '../../services/catalogo';
import { OptimizacionesService } from '../../services/optimizaciones';
import { PedidosService } from '../../services/pedidos';
import { ProyectosService } from '../../services/proyectos';
import { UsuariosService } from '../../services/usuarios';
import { Admin } from './admin';

describe('Admin', () => {
  let fixture: ComponentFixture<Admin>;
  let componente: Admin;
  let pagina: HTMLElement;
  let authService: AuthService;
  let pedidosService: PedidosService;
  let usuariosService: UsuariosService;
  let router: Router;

  const aceptado: Pedido = {
    ...pedido,
    id: 8,
    estado: 'aceptado',
    fechaPedido: new Date().toISOString(),
  };
  const entregado: Pedido = { ...pedido, id: 9, estado: 'entregado' };
  const inactivo: Usuario = { ...cliente, id: 5, email: 'pedro@example.com', activo: false };

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    authService = TestBed.inject(AuthService);
    pedidosService = TestBed.inject(PedidosService);
    usuariosService = TestBed.inject(UsuariosService);
    router = TestBed.inject(Router);
    const proyectosService = TestBed.inject(ProyectosService);

    authService.usuario.set(administrador);
    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    vi.spyOn(pedidosService, 'obtenerPedidos').mockReturnValue(
      of(respuesta([aceptado, pedido, entregado])),
    );
    vi.spyOn(usuariosService, 'obtenerUsuarios').mockReturnValue(
      of(respuesta([cliente, operario, administrador, inactivo])),
    );
    vi.spyOn(usuariosService, 'obtenerPersona').mockReturnValue(of(respuesta(cliente.persona)));
    vi.spyOn(proyectosService, 'obtenerProyectos').mockReturnValue(of(respuesta([proyecto])));
    vi.spyOn(proyectosService, 'obtenerProyecto').mockReturnValue(of(respuesta(proyecto)));
    vi.spyOn(TestBed.inject(OptimizacionesService), 'obtener').mockReturnValue(
      of(respuesta(optimizacion)),
    );
    vi.spyOn(TestBed.inject(Catalogo), 'obtenerTableros').mockReturnValue(of(tableros));
    vi.spyOn(TestBed.inject(Catalogo), 'obtenerOpciones').mockReturnValue(of(opciones));

    fixture = TestBed.createComponent(Admin);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
  });

  it('muestra los usuarios y el catálogo al administrador', async () => {
    await esperar(fixture);

    expect(pagina.querySelector('h1')!.textContent).toBe('Panel de administración y control');
    expect(pagina.textContent).toContain('Gestión de usuarios, roles y permisos');
    expect(componente['usuarios']().length).toBe(4);
  });

  it('no muestra los usuarios a producción', async () => {
    authService.usuario.set(operario);
    await esperar(fixture);

    expect(pagina.querySelector('h1')!.textContent).toBe('Centro de corte y mecanizado');
    expect(pagina.textContent).not.toContain('Gestión de usuarios, roles y permisos');
    expect(usuariosService.obtenerUsuarios).not.toHaveBeenCalled();
    expect(componente['nombreCliente'](pedido)).toBe('Ana Martínez');
  });

  it('elige el primer pedido pendiente y carga sus planos', async () => {
    await esperar(fixture);

    expect(componente['seleccionadoId']()).toBe(7);
    expect(componente['planos']().length).toBe(1);
  });

  it('calcula las cifras del panel', async () => {
    await esperar(fixture);

    expect(componente['pendientes']().length).toBe(1);
    expect(componente['cola']().length).toBe(1);
    expect(componente['pedidosActivos']()).toBe(2);
    expect(componente['contarEstado']('entregado')).toBe(1);
    expect(componente['stockTotal']()).toBe(61);
    expect(componente['usuariosActivos']()).toBe(3);
  });

  it('suma solo la facturación de este mes', async () => {
    const antiguo: Pedido = { ...pedido, fechaPedido: '2025-01-10T10:00:00' };
    const cancelado: Pedido = { ...aceptado, id: 10, estado: 'cancelado' };
    vi.spyOn(pedidosService, 'obtenerPedidos').mockReturnValue(
      of(respuesta([aceptado, antiguo, cancelado])),
    );
    await esperar(fixture);

    expect(componente['facturacionMes']()).toBe(54.45);
  });

  it('filtra los pedidos por estado y por texto', async () => {
    await esperar(fixture);
    componente['cambiarFiltroEstado']('aceptado');
    expect(componente['filtrados']()).toEqual([aceptado]);

    componente['cambiarFiltroEstado']('');
    componente['busqueda'].set('#0009');
    expect(componente['filtrados']()).toEqual([entregado]);

    componente['busqueda'].set('martínez');
    expect(componente['filtrados']().length).toBe(3);

    componente['busqueda'].set('no existe');
    expect(componente['filtrados']()).toEqual([]);
  });

  it('muestra los datos de un pedido', async () => {
    await esperar(fixture);

    expect(componente['nombreProyecto'](pedido)).toBe('Estantería');
    expect(componente['materiales'](pedido)).toBe('Melamina blanco 16 mm');
    expect(componente['piezas'](pedido)).toBe('3');
    expect(componente['nombreProyecto']({ ...pedido, proyectoId: 99 })).toBe('—');
  });

  it('sigue el orden de los estados', () => {
    expect(componente['siguienteEstado']('aceptado')).toBe('en_produccion');
    expect(componente['siguienteEstado']('en_produccion')).toBe('finalizado');
    expect(componente['siguienteEstado']('finalizado')).toBe('entregado');
    expect(componente['siguienteEstado']('entregado')).toBeNull();
    expect(componente['siguienteEstado']('pendiente')).toBeNull();
  });

  it('acepta un pedido', async () => {
    const cambiado: Pedido = { ...pedido, estado: 'aceptado' };
    vi.spyOn(pedidosService, 'cambiarEstado').mockReturnValue(of(respuesta(cambiado)));
    await esperar(fixture);
    componente['cambiarEstado']('aceptado');

    expect(pedidosService.cambiarEstado).toHaveBeenCalledWith(7, 'aceptado', '');
    expect(componente['pendientes']().length).toBe(0);
    expect(componente['cola']().length).toBe(2);
  });

  it('envía el motivo al rechazar un pedido', async () => {
    const cambiado: Pedido = { ...pedido, estado: 'rechazado' };
    vi.spyOn(pedidosService, 'cambiarEstado').mockReturnValue(of(respuesta(cambiado)));
    await esperar(fixture);
    componente['motivo'].set(' No hay stock ');
    componente['cambiarEstado']('rechazado');

    expect(pedidosService.cambiarEstado).toHaveBeenCalledWith(7, 'rechazado', 'No hay stock');
  });

  it('muestra el error si no se puede cambiar el estado', async () => {
    const error = new HttpErrorResponse({ status: 409, error: { message: 'Sin stock' } });
    vi.spyOn(pedidosService, 'cambiarEstado').mockReturnValue(throwError(() => error));
    await esperar(fixture);
    componente['cambiarEstado']('aceptado');

    expect(componente['errorEstado']()).toBe('No se ha podido cambiar el estado: Sin stock');
    expect(componente['pendientes']().length).toBe(1);
  });

  it('filtra los usuarios', async () => {
    await esperar(fixture);
    componente['filtroRol'].set(2);
    expect(componente['usuariosFiltrados']()).toEqual([operario]);

    componente['filtroRol'].set(0);
    componente['filtroActivo'].set('inactivo');
    expect(componente['usuariosFiltrados']()).toEqual([inactivo]);

    componente['filtroActivo'].set('');
    componente['busquedaUsuario'].set('JON');
    expect(componente['usuariosFiltrados']()).toEqual([administrador]);
  });

  it('cambia el rol de un usuario si se confirma', async () => {
    const cambiado: Usuario = { ...cliente, rol: { id: 2, nombre: 'PRODUCCION' } };
    vi.spyOn(usuariosService, 'cambiarRol').mockReturnValue(of(respuesta(cambiado)));
    await esperar(fixture);
    const select = document.createElement('select');
    select.add(new Option('Cliente', '1'));
    select.add(new Option('Producción', '2'));

    vi.spyOn(window, 'confirm').mockReturnValue(false);
    select.value = '2';
    componente['cambiarRol'](cliente, select);
    expect(usuariosService.cambiarRol).not.toHaveBeenCalled();
    expect(select.value).toBe('1');

    vi.spyOn(window, 'confirm').mockReturnValue(true);
    select.value = '2';
    componente['cambiarRol'](cliente, select);
    expect(usuariosService.cambiarRol).toHaveBeenCalledWith(1, 2);
    expect(componente['usuarios']()[0].rol.nombre).toBe('PRODUCCION');
  });

  it('cierra la sesión', async () => {
    vi.spyOn(authService, 'logout').mockReturnValue(of(respuesta(undefined)));
    await esperar(fixture);
    componente['cerrarSesion']();

    expect(authService.usuario()).toBeNull();
    expect(router.navigateByUrl).toHaveBeenCalledWith('/');
  });
});
