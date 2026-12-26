import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ProyectosService } from './proyectos';

describe('ProyectosService', () => {
  let service: ProyectosService;
  let http: HttpTestingController;

  const pieza = {
    descripcion: 'Balda',
    anchoMm: 800,
    altoMm: 500,
    cantidad: 2,
    rotacionPermitida: true,
  };
  const tablero = { tipoTableroId: 1, acabadoId: 1, grosorId: 2, piezas: [pieza] };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProyectosService);
    http = TestBed.inject(HttpTestingController);
  });

  it('pide los proyectos', () => {
    service.obtenerProyectos().subscribe();
    service.obtenerMisProyectos().subscribe();
    service.obtenerProyecto(5).subscribe();

    expect(http.expectOne('/api/proyectos').request.method).toBe('GET');
    expect(http.expectOne('/api/proyectos/mis-proyectos').request.method).toBe('GET');
    expect(http.expectOne('/api/proyectos/5').request.method).toBe('GET');
  });

  it('crea un proyecto con sus tableros', () => {
    const proyecto = { nombre: 'Estantería', descripcion: '', tableros: [tablero] };
    service.crear(proyecto).subscribe();

    const peticion = http.expectOne('/api/proyectos');
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual(proyecto);
  });

  it('cambia el nombre y borra el proyecto', () => {
    service.actualizar(5, 'Librería', 'Nueva').subscribe();
    const peticionCambiar = http.expectOne('/api/proyectos/5');
    expect(peticionCambiar.request.method).toBe('PUT');
    expect(peticionCambiar.request.body).toEqual({ nombre: 'Librería', descripcion: 'Nueva' });

    service.borrar(5).subscribe();
    expect(http.expectOne('/api/proyectos/5').request.method).toBe('DELETE');
  });

  it('crea, cambia y borra un tablero', () => {
    service.crearTablero(5, tablero).subscribe();
    const peticionCrear = http.expectOne('/api/proyectos/5/tableros');
    expect(peticionCrear.request.method).toBe('POST');
    expect(peticionCrear.request.body).toEqual(tablero);

    const datos = { tipoTableroId: 2, acabadoId: 3, grosorId: 4 };
    service.cambiarTablero(11, datos).subscribe();
    const peticionCambiar = http.expectOne('/api/tableros-proyecto/11');
    expect(peticionCambiar.request.method).toBe('PUT');
    expect(peticionCambiar.request.body).toEqual(datos);

    service.borrarTablero(11).subscribe();
    expect(http.expectOne('/api/tableros-proyecto/11').request.method).toBe('DELETE');
  });

  it('crea, edita y borra una pieza', () => {
    service.crearPieza(11, pieza).subscribe();
    const peticionCrear = http.expectOne('/api/tableros-proyecto/11/piezas');
    expect(peticionCrear.request.method).toBe('POST');
    expect(peticionCrear.request.body).toEqual(pieza);

    service.editarPieza(101, pieza).subscribe();
    expect(http.expectOne('/api/piezas/101').request.method).toBe('PUT');

    service.borrarPieza(101).subscribe();
    expect(http.expectOne('/api/piezas/101').request.method).toBe('DELETE');
  });
});
