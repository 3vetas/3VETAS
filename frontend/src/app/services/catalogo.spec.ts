import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import {
  blanco,
  formatoPequeno,
  grosor16,
  melamina,
  opciones,
  respuesta,
  tableroBlanco,
} from '../mocks/datos';
import { OpcionesCatalogo, Tablero, TableroCompleto, TableroRequest } from '../models/catalogo';
import { Catalogo, completarTableros } from './catalogo';

const tableroApi: Tablero = {
  id: 1,
  tipoTableroId: 1,
  acabadoId: 1,
  formatoId: 1,
  grosorId: 2,
  referencia: 'MEL-U-100-16-2440',
  descripcion: 'Melamina blanco 16 mm',
  precioTablero: 35,
  stockActual: 3,
  activo: true,
};

const tableroNuevo: TableroRequest = {
  tipoTableroId: 1,
  acabadoId: 1,
  formatoId: 1,
  grosorId: 2,
  referencia: 'NUEVO',
  descripcion: '',
  precioTablero: 20,
  activo: true,
};

describe('completarTableros', () => {
  it('añade a cada tablero sus características', () => {
    const completos = completarTableros({
      tableros: [tableroApi],
      tipos: opciones.tipos,
      acabados: opciones.acabados,
      formatos: opciones.formatos,
      grosores: opciones.grosores,
    });

    expect(completos.length).toBe(1);
    expect(completos[0].tipoTablero).toBe(melamina);
    expect(completos[0].acabado).toBe(blanco);
    expect(completos[0].formato).toBe(formatoPequeno);
    expect(completos[0].grosor).toBe(grosor16);
  });
});

describe('Catalogo', () => {
  let service: Catalogo;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(Catalogo);
    http = TestBed.inject(HttpTestingController);
  });

  function responderOpciones(): void {
    http.expectOne('/api/tipos-tablero').flush(respuesta(opciones.tipos));
    http.expectOne('/api/acabados').flush(respuesta(opciones.acabados));
    http.expectOne('/api/formatos').flush(respuesta(opciones.formatos));
    http.expectOne('/api/grosores').flush(respuesta(opciones.grosores));
  }

  it('junta los tableros con las otras listas', () => {
    let resultado: TableroCompleto[] = [];
    service.obtenerTableros().subscribe((tableros) => {
      resultado = tableros;
    });
    http.expectOne('/api/tableros').flush(respuesta([tableroApi]));
    responderOpciones();

    expect(resultado).toEqual([tableroBlanco]);
    expect(service.sinSesion()).toBe(false);
    expect(service.errorCarga()).toBe(false);
  });

  it('avisa de que no hay sesión si la API da un 401', () => {
    let resultado: TableroCompleto[] = [tableroBlanco];
    service.obtenerTableros().subscribe((tableros) => {
      resultado = tableros;
    });
    http.expectOne('/api/tableros').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(resultado).toEqual([]);
    expect(service.sinSesion()).toBe(true);
    expect(service.errorCarga()).toBe(false);
  });

  it('avisa del error si falla la API', () => {
    service.obtenerTableros().subscribe();
    http.expectOne('/api/tableros').flush(null, { status: 500, statusText: 'Error' });

    expect(service.sinSesion()).toBe(false);
    expect(service.errorCarga()).toBe(true);
  });

  it('devuelve las opciones de los desplegables', () => {
    let resultado: OpcionesCatalogo | null = null;
    service.obtenerOpciones().subscribe((datos) => {
      resultado = datos;
    });
    responderOpciones();

    expect(resultado).toEqual(opciones);
  });

  it('crea y cambia un tablero', () => {
    service.crearTablero(tableroNuevo).subscribe();
    const peticionCrear = http.expectOne('/api/tableros');
    expect(peticionCrear.request.method).toBe('POST');
    expect(peticionCrear.request.body).toEqual(tableroNuevo);

    service.cambiarTablero(4, tableroNuevo).subscribe();
    const peticionCambiar = http.expectOne('/api/tableros/4');
    expect(peticionCambiar.request.method).toBe('PUT');
    expect(peticionCambiar.request.body).toEqual(tableroNuevo);
  });
});
