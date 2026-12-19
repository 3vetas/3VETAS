import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import {
  email,
  form,
  FormField,
  FormRoot,
  minLength,
  pattern,
  required,
  validate,
} from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { AuthService } from '../../services/auth';

const LONGITUD_MINIMA_CONTRASENA = 8;

@Component({
  imports: [FormField, FormRoot, RouterLink],
  selector: 'app-recuperar',
  templateUrl: './recuperar.html',
})
export class Recuperar implements OnInit {
  private readonly authService = inject(AuthService);

  protected readonly paso = signal<'correo' | 'codigo' | 'hecho'>('correo');
  protected readonly errorApi = signal('');
  protected readonly avisoApi = signal('');

  private readonly datosCorreo = signal({ correo: '' });
  protected readonly correoForm = form(
    this.datosCorreo,
    (c) => {
      required(c.correo, { message: 'Escribe tu correo electrónico.' });
      email(c.correo, { message: 'El correo electrónico no es válido.' });
    },
    {
      submission: {
        action: async () => {
          await this.enviarCodigo();
        },
      },
    },
  );

  private readonly datosNueva = signal({ codigo: '', contrasena: '', repetida: '' });
  protected readonly nuevaForm = form(
    this.datosNueva,
    (n) => {
      required(n.codigo, { message: 'Escribe el código que te hemos enviado.' });
      pattern(n.codigo, /^[0-9]{6}$/, { message: 'El código tiene 6 números.' });
      required(n.contrasena, { message: 'Escribe la contraseña nueva.' });
      minLength(n.contrasena, LONGITUD_MINIMA_CONTRASENA, {
        message: `La contraseña tiene que tener al menos ${LONGITUD_MINIMA_CONTRASENA} caracteres.`,
      });
      validate(n.repetida, ({ value, valueOf }) =>
        value() === valueOf(n.contrasena)
          ? undefined
          : { kind: 'distinta', message: 'Las contraseñas no coinciden.' },
      );
    },
    {
      submission: {
        action: async () => {
          this.errorApi.set('');
          try {
            await firstValueFrom(
              this.authService.cambiarContrasena(
                this.datosCorreo().correo,
                this.datosNueva().codigo,
                this.datosNueva().contrasena,
              ),
            );
            // La API cierra la sesión al cambiar la contraseña.
            this.authService.usuario.set(null);
            this.paso.set('hecho');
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

  protected async reenviarCodigo(): Promise<void> {
    await this.enviarCodigo();
  }

  protected volver(): void {
    this.errorApi.set('');
    this.avisoApi.set('');
    this.paso.set('correo');
  }

  private async enviarCodigo(): Promise<void> {
    this.errorApi.set('');
    this.avisoApi.set('');
    try {
      const respuesta = await firstValueFrom(
        this.authService.pedirCodigoRecuperacion(this.datosCorreo().correo),
      );
      this.avisoApi.set(respuesta.message);
      if (this.paso() === 'correo') {
        this.nuevaForm().reset({ codigo: '', contrasena: '', repetida: '' });
        this.paso.set('codigo');
      }
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
    }
  }
}

function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.error && error.error.message) {
    return error.error.message;
  }
  return 'No se ha podido conectar con el servidor. Inténtalo más tarde.';
}
