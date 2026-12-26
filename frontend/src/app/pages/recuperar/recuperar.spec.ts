import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { cliente, esperar, respuesta } from '../../mocks/datos';
import { AuthService } from '../../services/auth';
import { Recuperar } from './recuperar';

describe('Recuperar', () => {
  let fixture: ComponentFixture<Recuperar>;
  let componente: Recuperar;
  let pagina: HTMLElement;
  let authService: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    authService = TestBed.inject(AuthService);
    vi.spyOn(authService, 'pedirCookieCsrf').mockReturnValue(of(respuesta(null)));
    vi.spyOn(authService, 'pedirCodigoRecuperacion').mockReturnValue(of(respuesta(undefined)));
    vi.spyOn(authService, 'cambiarContrasena').mockReturnValue(of(respuesta(undefined)));

    fixture = TestBed.createComponent(Recuperar);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
    fixture.detectChanges();
  });

  async function enviar(): Promise<void> {
    fixture.detectChanges();
    const boton = pagina.querySelector('button[type="submit"]') as HTMLButtonElement;
    boton.click();
    await esperar(fixture);
  }

  async function pedirCodigo(): Promise<void> {
    componente['datosCorreo'].set({ correo: 'ana@example.com' });
    await enviar();
  }

  it('no envía un correo que no es válido', async () => {
    componente['datosCorreo'].set({ correo: 'ana' });
    await enviar();

    expect(authService.pedirCodigoRecuperacion).not.toHaveBeenCalled();
    expect(pagina.textContent).toContain('El correo electrónico no es válido.');
  });

  it('pide el código y pasa al segundo paso', async () => {
    await pedirCodigo();

    expect(authService.pedirCodigoRecuperacion).toHaveBeenCalledWith('ana@example.com');
    expect(componente['paso']()).toBe('codigo');
    expect(pagina.querySelector('#recuperar-codigo')).toBeTruthy();
  });

  it('cambia la contraseña y cierra la sesión', async () => {
    authService.usuario.set(cliente);
    await pedirCodigo();
    componente['datosNueva'].set({
      codigo: '123456',
      contrasena: 'nueva12345',
      repetida: 'nueva12345',
    });
    await enviar();

    expect(authService.cambiarContrasena).toHaveBeenCalledWith(
      'ana@example.com',
      '123456',
      'nueva12345',
    );
    expect(authService.usuario()).toBeNull();
    expect(pagina.textContent).toContain('Tu contraseña se ha cambiado.');
  });

  it('avisa si las contraseñas no coinciden', async () => {
    await pedirCodigo();
    componente['datosNueva'].set({
      codigo: '123456',
      contrasena: 'nueva12345',
      repetida: 'otra12345',
    });
    await enviar();

    expect(authService.cambiarContrasena).not.toHaveBeenCalled();
    expect(pagina.textContent).toContain('Las contraseñas no coinciden.');
  });

  it('muestra el error de la API', async () => {
    const error = new HttpErrorResponse({ status: 429, error: { message: 'Espera un minuto.' } });
    vi.spyOn(authService, 'pedirCodigoRecuperacion').mockReturnValue(throwError(() => error));
    await pedirCodigo();

    expect(pagina.textContent).toContain('Espera un minuto.');
    expect(componente['paso']()).toBe('correo');
  });
});
