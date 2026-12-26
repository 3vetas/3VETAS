import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { cliente, esperar, respuesta } from '../../mocks/datos';
import { AuthService } from '../../services/auth';
import { Registro } from './registro';

describe('Registro', () => {
  let fixture: ComponentFixture<Registro>;
  let componente: Registro;
  let pagina: HTMLElement;
  let authService: AuthService;

  const cuenta = {
    nombre: ' Ana ',
    apellidos: 'Martínez',
    telefono: '',
    dni: '',
    correo: 'ana@example.com',
    contrasena: 'secreta123',
    repetida: 'secreta123',
  };

  beforeEach(() => {
    authService = TestBed.inject(AuthService);
    vi.spyOn(authService, 'pedirCookieCsrf').mockReturnValue(of(respuesta(null)));
    vi.spyOn(authService, 'registrar').mockReturnValue(of(respuesta(cliente)));

    fixture = TestBed.createComponent(Registro);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
    fixture.detectChanges();
  });

  async function enviar(): Promise<void> {
    componente['acepta'].set(true);
    fixture.detectChanges();
    const boton = pagina.querySelector('button[type="submit"]') as HTMLButtonElement;
    boton.click();
    await esperar(fixture);
  }

  it('no deja enviar sin aceptar las condiciones', () => {
    const boton = pagina.querySelector('button[type="submit"]') as HTMLButtonElement;
    expect(boton.disabled).toBe(true);

    componente['acepta'].set(true);
    fixture.detectChanges();
    expect(boton.disabled).toBe(false);
  });

  it('avisa de los campos obligatorios', async () => {
    await enviar();

    expect(pagina.textContent).toContain('Escribe tu nombre.');
    expect(pagina.textContent).toContain('Escribe tus apellidos.');
    expect(pagina.textContent).toContain('Escribe tu correo electrónico.');
    expect(authService.registrar).not.toHaveBeenCalled();
  });

  it('avisa si la contraseña es corta o no coincide', async () => {
    componente['cuenta'].set({ ...cuenta, contrasena: '1234', repetida: '4321' });
    await enviar();

    expect(pagina.textContent).toContain('La contraseña tiene que tener al menos 8 caracteres.');
    expect(pagina.textContent).toContain('Las contraseñas no coinciden.');
    expect(authService.registrar).not.toHaveBeenCalled();
  });

  it('crea la cuenta', async () => {
    componente['cuenta'].set(cuenta);
    await enviar();

    expect(authService.registrar).toHaveBeenCalledWith({
      email: 'ana@example.com',
      password: 'secreta123',
      persona: { nombre: 'Ana', apellidos: 'Martínez', telefono: null, dni: null },
    });
    expect(pagina.textContent).toContain('Tu cuenta se ha creado.');
  });

  it('muestra el error de la API', async () => {
    const error = new HttpErrorResponse({
      status: 409,
      error: { message: 'El correo ya está registrado.' },
    });
    vi.spyOn(authService, 'registrar').mockReturnValue(throwError(() => error));
    componente['cuenta'].set(cuenta);
    await enviar();

    expect(pagina.textContent).toContain('El correo ya está registrado.');
    expect(componente['registrado']()).toBe(false);
  });
});
