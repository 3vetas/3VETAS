import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import {
  cliente,
  esperar,
  opciones,
  optimizacion,
  proyecto,
  respuesta,
  tableroBlanco,
  tableroMdf,
  tableroRoble,
  tableros,
} from '../../mocks/datos';
import { AuthService } from '../../services/auth';
import { CarritoService } from '../../services/carrito';
import { Catalogo } from '../../services/catalogo';
import { OptimizacionesService } from '../../services/optimizaciones';
import { ProyectosService } from '../../services/proyectos';
import { Planificador } from './planificador';

describe('Planificador', () => {
  let fixture: ComponentFixture<Planificador>;
  let componente: Planificador;
  let pagina: HTMLElement;
  let authService: AuthService;
  let carritoService: CarritoService;
  let proyectosService: ProyectosService;
  let optimizacionesService: OptimizacionesService;
  let router: Router;

  const balda = {
    descripcion: 'Balda',
    anchoMm: 800,
    altoMm: 500,
    cantidad: 2,
    rotacionPermitida: true,
  };

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    authService = TestBed.inject(AuthService);
    carritoService = TestBed.inject(CarritoService);
    proyectosService = TestBed.inject(ProyectosService);
    optimizacionesService = TestBed.inject(OptimizacionesService);
    router = TestBed.inject(Router);

    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    vi.spyOn(TestBed.inject(Catalogo), 'obtenerTableros').mockReturnValue(of(tableros));
    vi.spyOn(TestBed.inject(Catalogo), 'obtenerOpciones').mockReturnValue(of(opciones));
    vi.spyOn(proyectosService, 'crear').mockReturnValue(of(respuesta(proyecto)));
    vi.spyOn(proyectosService, 'obtenerProyecto').mockReturnValue(of(respuesta(proyecto)));
    vi.spyOn(proyectosService, 'borrarPieza').mockReturnValue(of(undefined));
    vi.spyOn(proyectosService, 'borrarTablero').mockReturnValue(of(undefined));
    vi.spyOn(optimizacionesService, 'elegir').mockReturnValue(of(respuesta(optimizacion)));
    vi.spyOn(optimizacionesService, 'calcular').mockReturnValue(
      of(respuesta([{ ...optimizacion, seleccionada: false }])),
    );
    vi.spyOn(optimizacionesService, 'obtenerDeTablero').mockReturnValue(
      of(respuesta([optimizacion])),
    );

    crear();
  });

  function crear(): void {
    fixture = TestBed.createComponent(Planificador);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
  }

  async function anadirBalda(): Promise<void> {
    componente['piezaNueva'].set(balda);
    await componente['anadirPieza']();
  }

  async function guardarProyecto(): Promise<void> {
    authService.usuario.set(cliente);
    componente['proyecto'].set({ nombre: 'Estantería', descripcion: '' });
    componente['anadirMaterial'](tableroBlanco);
    await anadirBalda();
  }

  it('empieza sin tableros', () => {
    fixture.detectChanges();

    expect(componente['materiales']()).toEqual([]);
    expect(componente['totales']()).toBeNull();
  });

  it('añade un tablero sin repetirlo', () => {
    fixture.detectChanges();
    componente['anadirMaterial'](tableroBlanco);
    componente['anadirMaterial'](tableroMdf);
    componente['anadirMaterial'](tableroBlanco);

    expect(componente['materiales']().length).toBe(2);
    expect(componente['activo']()).toBe(0);
  });

  it('añade el tablero que llega en la dirección', () => {
    fixture.componentRef.setInput('tablero', '9');
    fixture.detectChanges();

    expect(componente['materiales']().length).toBe(1);
    expect(componente['materiales']()[0].tipoTablero.nombre).toBe('MDF');
  });

  it('cambia los acabados y los grosores según el tipo elegido', () => {
    fixture.detectChanges();
    expect(componente['tipos']().length).toBe(2);
    expect(componente['acabados']().length).toBe(2);
    expect(componente['grosores']().length).toBe(2);

    componente['tipoId'].set(2);
    expect(componente['acabados']()[0].nombre).toBe('Crudo');
    expect(componente['grosores']().length).toBe(1);
  });

  it('añade una pieza sin sesión y no llama a la API', async () => {
    fixture.detectChanges();
    componente['anadirMaterial'](tableroBlanco);
    await anadirBalda();

    expect(componente['materiales']()[0].piezas.length).toBe(1);
    expect(componente['materiales']()[0].piezas[0].id).toBe(-1);
    expect(componente['totalPiezas']()).toBe(2);
    expect(proyectosService.crear).not.toHaveBeenCalled();
  });

  it('añade una pieza desde el formulario', async () => {
    fixture.detectChanges();
    componente['anadirMaterial'](tableroBlanco);
    componente['piezaNueva'].set(balda);
    fixture.detectChanges();
    (pagina.querySelector('form button[type="submit"]') as HTMLButtonElement).click();
    await esperar(fixture);

    expect(componente['materiales']()[0].piezas[0].descripcion).toBe('Balda');
    expect(componente['piezaNueva']().descripcion).toBe('');
  });

  it('no acepta medidas que no sean enteros mayores que 0', () => {
    fixture.detectChanges();
    componente['piezaNueva'].set(balda);
    expect(componente['piezaForm']().valid()).toBe(true);

    componente['piezaNueva'].set({ ...balda, anchoMm: 0 });
    expect(componente['piezaForm']().valid()).toBe(false);

    componente['piezaNueva'].set({ ...balda, altoMm: 10.5 });
    expect(componente['piezaForm']().valid()).toBe(false);

    componente['piezaNueva'].set({ ...balda, descripcion: '   ' });
    expect(componente['piezaForm']().valid()).toBe(false);
  });

  it('edita una pieza sin crear otra', async () => {
    fixture.detectChanges();
    componente['anadirMaterial'](tableroBlanco);
    await anadirBalda();
    componente['editarPieza'](0);
    expect(componente['piezaNueva']().descripcion).toBe('Balda');

    componente['piezaNueva'].set({ ...balda, descripcion: 'Puerta', cantidad: 5 });
    await componente['guardarPiezaEditada']();

    expect(componente['materiales']()[0].piezas.length).toBe(1);
    expect(componente['materiales']()[0].piezas[0].descripcion).toBe('Puerta');
    expect(componente['totalPiezas']()).toBe(5);
  });

  it('quita una pieza', async () => {
    fixture.detectChanges();
    componente['anadirMaterial'](tableroBlanco);
    await anadirBalda();
    await componente['quitarPieza'](0);

    expect(componente['materiales']()[0].piezas).toEqual([]);
  });

  it('pregunta antes de quitar un tablero con piezas', async () => {
    fixture.detectChanges();
    componente['anadirMaterial'](tableroBlanco);
    await anadirBalda();

    vi.spyOn(window, 'confirm').mockReturnValue(false);
    await componente['quitarTablero'](0);
    expect(componente['materiales']().length).toBe(1);

    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await componente['quitarTablero'](0);
    expect(componente['materiales']().length).toBe(0);
  });

  it('guarda el proyecto y elige la propuesta recomendada', async () => {
    fixture.detectChanges();
    await guardarProyecto();

    expect(proyectosService.crear).toHaveBeenCalledWith({
      nombre: 'Estantería',
      descripcion: '',
      tableros: [{ tipoTableroId: 1, acabadoId: 1, grosorId: 2, piezas: [balda] }],
    });
    expect(optimizacionesService.calcular).toHaveBeenCalledWith(11);
    expect(optimizacionesService.elegir).toHaveBeenCalledWith(21);
    expect(componente['proyectoId']()).toBe(5);
    expect(componente['bloques']()[0].elegida!.id).toBe(21);
  });

  it('calcula los totales y la eficiencia', async () => {
    fixture.detectChanges();
    await guardarProyecto();
    const totales = componente['totales']()!;

    expect(totales.tableros).toBe(1);
    expect(totales.precio).toBe(35);
    expect(totales.aprovechamiento).toBe(0.25);
    expect(totales.utilM2).toBe(1);
    expect(totales.desperdicioM2).toBe(3);
  });

  it('muestra el error si la API no puede calcular', async () => {
    const error = new HttpErrorResponse({ status: 409, error: { message: 'No cabe la pieza' } });
    vi.spyOn(optimizacionesService, 'calcular').mockReturnValue(throwError(() => error));
    fixture.detectChanges();
    await guardarProyecto();

    expect(componente['materiales']()[0].errorCalculo).toBe('No cabe la pieza');
    expect(componente['totales']()).toBeNull();
    expect(componente['puedeIrAlCarrito']()).toBe(false);
  });

  it('elige otra propuesta', async () => {
    const otra = { ...optimizacion, id: 22, nombreOpcion: 'Otra', seleccionada: false };
    vi.spyOn(optimizacionesService, 'calcular').mockReturnValue(
      of(respuesta([{ ...optimizacion, seleccionada: false }, otra])),
    );
    fixture.detectChanges();
    await guardarProyecto();
    await componente['elegirOpcion'](0, otra);

    expect(optimizacionesService.elegir).toHaveBeenCalledWith(22);
    expect(componente['bloques']()[0].elegida!.id).toBe(22);
  });

  it('pasa el proyecto al carrito y se queda vacío', async () => {
    fixture.detectChanges();
    await guardarProyecto();
    expect(componente['puedeIrAlCarrito']()).toBe(true);
    componente['anadirAlCarrito']();

    const linea = carritoService.lineas()[0];
    expect(linea.proyectoId).toBe(5);
    expect(linea.nombre).toBe('Estantería');
    expect(linea.materiales).toEqual(['Melamina · Blanco · 16 mm']);
    expect(linea.piezas).toBe(3);
    expect(linea.precioEstimado).toBe(35);
    expect(linea.detalle![0].formato).toBe('2440 × 1220 mm');
    expect(componente['materiales']()).toEqual([]);
    expect(router.navigateByUrl).toHaveBeenCalledWith('/carrito');
  });

  it('saca el proyecto del carrito si se cambia una pieza', async () => {
    fixture.detectChanges();
    await guardarProyecto();
    carritoService.anadir({
      proyectoId: 5,
      nombre: 'Estantería',
      materiales: [],
      piezas: 3,
      tableros: 1,
      optimizacionesIds: [21],
      precioEstimado: 35,
    });
    await componente['quitarPieza'](0);

    expect(proyectosService.borrarPieza).toHaveBeenCalledWith(101);
    expect(carritoService.contiene(5)).toBe(false);
    expect(componente['avisoCarrito']()).toContain('ha salido del carrito');
  });

  it('abre un proyecto guardado', async () => {
    fixture.componentRef.setInput('abrir', '5');
    await esperar(fixture);

    expect(proyectosService.obtenerProyecto).toHaveBeenCalledWith(5);
    expect(componente['proyecto']().nombre).toBe('Estantería');
    expect(componente['materiales']()[0].piezas.length).toBe(2);
    expect(componente['bloques']()[0].elegida!.id).toBe(21);
  });

  it('recupera lo que había al volver a entrar', async () => {
    fixture.detectChanges();
    componente['proyecto'].set({ nombre: 'Mesa', descripcion: '' });
    componente['anadirMaterial'](tableroRoble);
    await anadirBalda();
    fixture.detectChanges();
    crear();

    expect(componente['proyecto']().nombre).toBe('Mesa');
    expect(componente['materiales']()[0].acabado.nombre).toBe('Roble natural');
    expect(componente['materiales']()[0].piezas.length).toBe(1);
  });

  it('empieza un proyecto nuevo al limpiar', () => {
    fixture.detectChanges();
    componente['proyecto'].set({ nombre: 'Mesa', descripcion: '' });
    componente['anadirMaterial'](tableroBlanco);
    componente['limpiar']();

    expect(componente['proyecto']().nombre).toBe('');
    expect(componente['materiales']()).toEqual([]);
  });

  it('prepara los textos de las propuestas', () => {
    fixture.detectChanges();

    expect(componente['letraOpcion'](0)).toBe('Opción A');
    expect(componente['letraOpcion'](2)).toBe('Opción C');
    expect(componente['etiquetasDe'](optimizacion)).toEqual(['Recomendada']);
    expect(componente['textoFormatos'](optimizacion)).toBe('2440 × 1220 mm');
    expect(componente['areaNeta'](proyecto.tableros[0].piezas)).toBeCloseTo(0.98);
  });
});
