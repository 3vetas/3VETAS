import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { cliente, direccionEnvio, respuesta } from '../mocks/datos';
import { Direccion, DireccionRequest } from '../models/usuario';
import { AuthService } from './auth';
import { UsuariosService } from './usuarios';

describe('UsuariosService', () => {
  let service: UsuariosService;
  let http: HttpTestingController;

  const datosDireccion: DireccionRequest = {
    tipo: 'envio',
    direccion: 'Calle Mayor 12',
    cp: '48001',
    municipio: 'Bilbao',
    provincia: 'Bizkaia',
    pais: 'España',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(UsuariosService);
    http = TestBed.inject(HttpTestingController);
    TestBed.inject(AuthService).usuario.set(cliente);
  });

  it('pide los usuarios y una persona', () => {
    service.obtenerUsuarios().subscribe();
    service.obtenerPersona(1).subscribe();

    expect(http.expectOne('/api/usuarios').request.method).toBe('GET');
    expect(http.expectOne('/api/personas/1').request.method).toBe('GET');
  });

  it('cambia los datos de una persona', () => {
    const datos = { nombre: 'Ana', apellidos: 'López', telefono: '', dni: '' };
    service.cambiarPersona(1, datos).subscribe();

    const peticion = http.expectOne('/api/personas/1');
    expect(peticion.request.method).toBe('PUT');
    expect(peticion.request.body).toEqual(datos);
  });

  it('pide las direcciones del usuario con la sesión iniciada', () => {
    let resultado: Direccion[] = [];
    service.obtenerMisDirecciones().subscribe((direcciones) => {
      resultado = direcciones;
    });
    http.expectOne('/api/personas/1/direcciones').flush(respuesta([direccionEnvio]));

    expect(resultado).toEqual([direccionEnvio]);
  });

  it('no pide direcciones si no hay sesión', () => {
    TestBed.inject(AuthService).usuario.set(null);
    let resultado: Direccion[] = [direccionEnvio];
    service.obtenerMisDirecciones().subscribe((direcciones) => {
      resultado = direcciones;
    });

    http.expectNone('/api/personas/1/direcciones');
    expect(resultado).toEqual([]);
  });

  it('crea, cambia y borra una dirección', () => {
    service.crearDireccion(datosDireccion).subscribe();
    const peticionCrear = http.expectOne('/api/personas/1/direcciones');
    expect(peticionCrear.request.method).toBe('POST');
    expect(peticionCrear.request.body).toEqual(datosDireccion);

    service.cambiarDireccion(31, datosDireccion).subscribe();
    expect(http.expectOne('/api/direcciones/31').request.method).toBe('PUT');

    service.borrarDireccion(31).subscribe();
    expect(http.expectOne('/api/direcciones/31').request.method).toBe('DELETE');
  });

  it('cambia el rol de un usuario', () => {
    service.cambiarRol(1, 2).subscribe();

    const peticion = http.expectOne('/api/usuarios/1');
    expect(peticion.request.method).toBe('PATCH');
    expect(peticion.request.body).toEqual({ rolId: 2 });
  });
});
