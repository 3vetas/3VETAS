import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { OptimizacionesService } from './optimizaciones';

describe('OptimizacionesService', () => {
  let service: OptimizacionesService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(OptimizacionesService);
    http = TestBed.inject(HttpTestingController);
  });

  it('pide calcular las propuestas de un tablero', () => {
    service.calcular(11).subscribe();

    const peticion = http.expectOne('/api/optimizaciones');
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual({ tableroProyectoId: 11 });
  });

  it('pide las propuestas guardadas', () => {
    service.obtenerDeTablero(11).subscribe();
    service.obtener(21).subscribe();

    expect(http.expectOne('/api/tableros-proyecto/11/optimizaciones').request.method).toBe('GET');
    expect(http.expectOne('/api/optimizaciones/21').request.method).toBe('GET');
  });

  it('marca la propuesta elegida', () => {
    service.elegir(21).subscribe();

    const peticion = http.expectOne('/api/optimizaciones/21');
    expect(peticion.request.method).toBe('PATCH');
    expect(peticion.request.body).toEqual({ seleccionada: true });
  });
});
