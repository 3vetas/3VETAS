import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { email, form, FormField, FormRoot, pattern, required } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { AuthService } from '../../services/auth';
import { Registro } from '../registro/registro';

@Component({
  imports: [FormField, FormRoot, Registro, RouterLink],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login implements OnInit, OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly paso = signal<'credenciales' | 'codigo'>('credenciales');
  protected readonly errorApi = signal('');
  protected readonly avisoReenvio = signal('');
  protected readonly aviso = this.authService.aviso;
  protected readonly verContrasena = signal(false);
  protected readonly digitos = signal(['', '', '', '', '', '']);
  protected readonly segundos = signal(300);
  private reloj: ReturnType<typeof setInterval> | undefined = undefined;

  private readonly credenciales = signal({ correo: '', contrasena: '' });
  protected readonly loginForm = form(
    this.credenciales,
    (c) => {
      required(c.correo, { message: 'Escribe tu correo electrónico.' });
      email(c.correo, { message: 'El correo electrónico no es válido.' });
      required(c.contrasena, { message: 'Escribe tu contraseña.' });
    },
    {
      submission: {
        action: async () => {
          this.errorApi.set('');
          try {
            await firstValueFrom(
              this.authService.login(this.credenciales().correo, this.credenciales().contrasena),
            );
            this.codigoForm().reset({ codigo: '' });
            this.digitos.set(['', '', '', '', '', '']);
            this.avisoReenvio.set('');
            this.paso.set('codigo');
            this.empezarCuentaAtras();
          } catch (error) {
            this.errorApi.set(mensajeDeError(error));
          }
        },
      },
    },
  );

  private readonly codigo = signal({ codigo: '' });
  protected readonly codigoForm = form(
    this.codigo,
    (c) => {
      required(c.codigo, { message: 'Escribe el código que te hemos enviado.' });
      pattern(c.codigo, /^[0-9]{6}$/, { message: 'El código tiene 6 números.' });
    },
    {
      submission: {
        action: async () => {
          this.errorApi.set('');
          try {
            const respuesta = await firstValueFrom(
              this.authService.verificar(this.credenciales().correo, this.codigo().codigo),
            );
            const usuario = respuesta.data;
            this.authService.guardarUsuario(usuario);
            this.authService.aviso.set('');

            if (usuario.rol.nombre === 'USUARIO') {
              this.router.navigateByUrl('/');
            } else {
              this.router.navigateByUrl('/admin');
            }
          } catch (error) {
            this.errorApi.set(mensajeDeError(error));
          }
        },
      },
    },
  );

  ngOnInit(): void {
    this.authService.pedirCookieCsrf().subscribe({
      error: () => {
        this.errorApi.set('No se ha podido conectar con el servidor. Inténtalo más tarde.');
      },
    });
  }

  protected reenviarCodigo(): void {
    this.errorApi.set('');
    this.avisoReenvio.set('');
    this.authService.login(this.credenciales().correo, this.credenciales().contrasena).subscribe({
      next: () => {
        this.avisoReenvio.set('Te hemos enviado un código nuevo.');
        this.empezarCuentaAtras();
      },
      error: (error) => {
        this.errorApi.set(mensajeDeError(error));
      },
    });
  }

  protected volver(): void {
    this.errorApi.set('');
    this.paso.set('credenciales');
    clearInterval(this.reloj);
  }

  ngOnDestroy(): void {
    clearInterval(this.reloj);
  }

  protected textoCuentaAtras(): string {
    const minutos = Math.floor(this.segundos() / 60);
    const resto = this.segundos() % 60;
    return '0' + minutos + ':' + (resto < 10 ? '0' + resto : resto);
  }

  protected escribirDigito(indice: number, evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    let valor = campo.value.replace(/[^0-9]/g, '');

    if (valor.length === 6) {
      this.digitos.set(valor.split(''));
      this.codigo.set({ codigo: valor });
      document.getElementById('codigo-5')?.focus();
      return;
    }

    valor = valor.slice(-1);
    campo.value = valor;
    const digitos = [...this.digitos()];
    digitos[indice] = valor;
    this.digitos.set(digitos);
    this.codigo.set({ codigo: digitos.join('') });

    if (valor !== '' && indice < 5) {
      document.getElementById('codigo-' + (indice + 1))?.focus();
    }
  }

  protected borrarDigito(indice: number, evento: KeyboardEvent): void {
    if (evento.key === 'Backspace' && this.digitos()[indice] === '' && indice > 0) {
      document.getElementById('codigo-' + (indice - 1))?.focus();
    }
  }

  private empezarCuentaAtras(): void {
    clearInterval(this.reloj);
    this.segundos.set(300);
    this.reloj = setInterval(() => {
      if (this.segundos() > 0) {
        this.segundos.set(this.segundos() - 1);
      }
    }, 1000);
  }
}

function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.error && error.error.message) {
    return error.error.message;
  }
  return 'No se ha podido conectar con el servidor. Inténtalo más tarde.';
}
