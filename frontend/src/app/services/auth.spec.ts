import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { cliente, lineaCarrito, operario, respuesta } from '../mocks/datos';
import { Usuario } from '../models/usuario';
import { AuthService } from './auth';
import { CarritoService } from './carrito';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('envía el correo y la contraseña al iniciar sesión', () => {
    service.login('ana@example.com', 'secreta123').subscribe();

    const peticion = http.expectOne('/api/auth/login');
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual({ email: 'ana@example.com', password: 'secreta123' });
    peticion.flush(respuesta({ requiereVerificacion: true }));
  });

  it('envía el código para verificar el acceso', () => {
    service.verificar('ana@example.com', '123456').subscribe();

    const peticion = http.expectOne('/api/auth/login/verify');
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual({ email: 'ana@example.com', codigo: '123456' });
    peticion.flush(respuesta(cliente));
  });

  it('registra un usuario', () => {
    const datos = {
      email: 'ana@example.com',
      password: 'secreta123',
      persona: { nombre: 'Ana', apellidos: 'Martínez', telefono: null, dni: null },
    };
    service.registrar(datos).subscribe();

    const peticion = http.expectOne('/api/auth/register');
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual(datos);
    peticion.flush(respuesta(cliente));
  });

  it('pide el código y cambia la contraseña', () => {
    service.pedirCodigoRecuperacion('ana@example.com').subscribe();
    const peticionCodigo = http.expectOne('/api/auth/forgot-password');
    expect(peticionCodigo.request.body).toEqual({ email: 'ana@example.com' });
    peticionCodigo.flush(respuesta(null));

    service.cambiarContrasena('ana@example.com', '123456', 'nueva12345').subscribe();
    const peticionCambio = http.expectOne('/api/auth/reset-password');
    expect(peticionCambio.request.body).toEqual({
      email: 'ana@example.com',
      codigo: '123456',
      password: 'nueva12345',
    });
    peticionCambio.flush(respuesta(null));
  });

  it('no pregunta a la API si ya hay un usuario', () => {
    service.usuario.set(cliente);
    let resultado: Usuario | null = null;
    service.comprobarSesion().subscribe((usuario) => {
      resultado = usuario;
    });

    http.expectNone('/api/usuarios/me');
    expect(resultado).toEqual(cliente);
  });

  it('guarda el usuario que devuelve la API', () => {
    service.comprobarSesion().subscribe();
    http.expectOne('/api/usuarios/me').flush(respuesta(cliente));

    expect(service.usuario()).toEqual(cliente);
    expect(sessionStorage.getItem('usuario')).toBe('1');
  });

  it('se queda sin usuario si la API da un 401', () => {
    let resultado: Usuario | null = cliente;
    service.comprobarSesion().subscribe((usuario) => {
      resultado = usuario;
    });
    http.expectOne('/api/usuarios/me').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(resultado).toBeNull();
    expect(service.usuario()).toBeNull();
  });

  it('vacía el carrito si entra otro usuario', () => {
    const carrito = TestBed.inject(CarritoService);
    service.guardarUsuario(cliente);
    carrito.anadir(lineaCarrito);
    sessionStorage.setItem('planificador', '{}');

    service.guardarUsuario(cliente);
    expect(carrito.lineas().length).toBe(1);

    service.guardarUsuario(operario);
    expect(carrito.lineas().length).toBe(0);
    expect(sessionStorage.getItem('planificador')).toBeNull();
  });

  it('quita el usuario y avisa cuando caduca la sesión', () => {
    service.usuario.set(cliente);
    service.sesionCaducada();

    expect(service.usuario()).toBeNull();
    expect(service.aviso()).toBe('Tu sesión ha caducado. Vuelve a iniciar sesión.');
  });

  it('cierra la sesión en la API', () => {
    service.logout().subscribe();

    const peticion = http.expectOne('/api/auth/logout');
    expect(peticion.request.method).toBe('POST');
    peticion.flush(respuesta(null));
  });
});
