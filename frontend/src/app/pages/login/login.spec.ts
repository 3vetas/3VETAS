import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import { administrador, cliente, esperar, respuesta } from '../../mocks/datos';
import { AuthService } from '../../services/auth';
import { Login } from './login';

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let componente: Login;
  let pagina: HTMLElement;
  let authService: AuthService;
  let router: Router;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    authService = TestBed.inject(AuthService);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    vi.spyOn(authService, 'pedirCookieCsrf').mockReturnValue(of(respuesta(null)));
    vi.spyOn(authService, 'login').mockReturnValue(of(respuesta({ requiereVerificacion: true })));
    vi.spyOn(authService, 'verificar').mockReturnValue(of(respuesta(cliente)));

    fixture = TestBed.createComponent(Login);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
    fixture.detectChanges();
  });

  function escribir(id: string, valor: string): void {
    const input = pagina.querySelector('#' + id) as HTMLInputElement;
    input.value = valor;
    input.dispatchEvent(new Event('input'));
  }

  async function enviar(numero: number): Promise<void> {
    const formularios = pagina.querySelectorAll('article.acceso-tarjeta form');
    const boton = formularios[numero].querySelector('button[type="submit"]') as HTMLButtonElement;
    boton.click();
    await esperar(fixture);
  }

  async function iniciarSesion(): Promise<void> {
    escribir('login-correo', 'ana@example.com');
    escribir('login-contrasena', 'secreta123');
    await enviar(0);
  }

  it('avisa si faltan el correo y la contraseña', async () => {
    await enviar(0);

    expect(pagina.textContent).toContain('Escribe tu correo electrónico.');
    expect(pagina.textContent).toContain('Escribe tu contraseña.');
    expect(authService.login).not.toHaveBeenCalled();
  });

  it('pide el código después de la contraseña', async () => {
    await iniciarSesion();

    expect(authService.login).toHaveBeenCalledWith('ana@example.com', 'secreta123');
    expect(componente['paso']()).toBe('codigo');
    expect(pagina.querySelectorAll('.acceso-codigo__casilla').length).toBe(6);
    expect(pagina.textContent).toContain('Caduca en 05:00');
  });

  it('muestra el error de la API', async () => {
    const error = new HttpErrorResponse({
      status: 401,
      error: { message: 'Credenciales incorrectas.' },
    });
    vi.spyOn(authService, 'login').mockReturnValue(throwError(() => error));
    await iniciarSesion();

    expect(pagina.textContent).toContain('Credenciales incorrectas.');
    expect(componente['paso']()).toBe('credenciales');
  });

  it('entra en el inicio si es cliente', async () => {
    await iniciarSesion();
    escribir('codigo-0', '123456');
    await enviar(1);

    expect(authService.verificar).toHaveBeenCalledWith('ana@example.com', '123456');
    expect(authService.usuario()).toEqual(cliente);
    expect(router.navigateByUrl).toHaveBeenCalledWith('/');
  });

  it('entra en el panel si no es cliente', async () => {
    vi.spyOn(authService, 'verificar').mockReturnValue(of(respuesta(administrador)));
    await iniciarSesion();
    escribir('codigo-0', '123456');
    await enviar(1);

    expect(router.navigateByUrl).toHaveBeenCalledWith('/admin');
  });

  it('no envía un código incompleto', async () => {
    await iniciarSesion();
    escribir('codigo-0', '1');
    escribir('codigo-1', 'a');
    escribir('codigo-2', '3');
    await enviar(1);

    expect(componente['digitos']()).toEqual(['1', '', '3', '', '', '']);
    expect(authService.verificar).not.toHaveBeenCalled();
    expect(pagina.textContent).toContain('El código tiene 6 números.');
  });

  it('reenvía el código', async () => {
    await iniciarSesion();
    componente['reenviarCodigo']();
    fixture.detectChanges();

    expect(authService.login).toHaveBeenCalledTimes(2);
    expect(pagina.textContent).toContain('Te hemos enviado un código nuevo.');
  });

  it('vuelve al primer paso', async () => {
    await iniciarSesion();
    componente['volver']();
    fixture.detectChanges();

    expect(componente['paso']()).toBe('credenciales');
    expect(pagina.querySelector('.acceso-codigo')).toBeNull();
  });
});
