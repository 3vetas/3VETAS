import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import {
  email,
  form,
  FormField,
  FormRoot,
  maxLength,
  minLength,
  required,
  validate,
} from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { RegistroRequest } from '../../models/usuario';
import { AuthService } from '../../services/auth';

const LONGITUD_MINIMA_CONTRASENA = 8;

@Component({
  imports: [FormField, FormRoot, RouterLink],
  selector: 'app-registro',
  styleUrl: './registro.css',
  templateUrl: './registro.html',
})
export class Registro implements OnInit {
  private readonly authService = inject(AuthService);

  protected readonly registrado = signal(false);
  protected readonly errorApi = signal('');

  private readonly cuenta = signal({
    nombre: '',
    apellidos: '',
    telefono: '',
    dni: '',
    correo: '',
    contrasena: '',
    repetida: '',
  });
  protected readonly registroForm = form(
    this.cuenta,
    (c) => {
      required(c.nombre, { message: 'Escribe tu nombre.' });
      maxLength(c.nombre, 100, { message: 'El nombre no puede tener más de 100 caracteres.' });
      required(c.apellidos, { message: 'Escribe tus apellidos.' });
      maxLength(c.apellidos, 150, {
        message: 'Los apellidos no pueden tener más de 150 caracteres.',
      });
      maxLength(c.telefono, 25, { message: 'El teléfono no puede tener más de 25 caracteres.' });
      maxLength(c.dni, 20, { message: 'El DNI no puede tener más de 20 caracteres.' });
      required(c.correo, { message: 'Escribe tu correo electrónico.' });
      email(c.correo, { message: 'El correo electrónico no es válido.' });
      maxLength(c.correo, 254, { message: 'El correo no puede tener más de 254 caracteres.' });
      required(c.contrasena, { message: 'Escribe una contraseña.' });
      minLength(c.contrasena, LONGITUD_MINIMA_CONTRASENA, {
        message: `La contraseña tiene que tener al menos ${LONGITUD_MINIMA_CONTRASENA} caracteres.`,
      });
      validate(c.repetida, ({ value, valueOf }) =>
        value() === valueOf(c.contrasena)
          ? undefined
          : { kind: 'distinta', message: 'Las contraseñas no coinciden.' },
      );
    },
    {
      submission: {
        action: async () => {
          this.errorApi.set('');

          const cuenta = this.cuenta();
          let telefono: string | null = cuenta.telefono.trim();
          if (telefono === '') {
            telefono = null;
          }
          let dni: string | null = cuenta.dni.trim();
          if (dni === '') {
            dni = null;
          }

          const datos: RegistroRequest = {
            email: cuenta.correo,
            password: cuenta.contrasena,
            persona: {
              nombre: cuenta.nombre.trim(),
              apellidos: cuenta.apellidos.trim(),
              telefono: telefono,
              dni: dni,
            },
          };

          try {
            await firstValueFrom(this.authService.registrar(datos));
            this.registrado.set(true);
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
}

function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.error && error.error.message) {
    return error.error.message;
  }
  return 'No se ha podido conectar con el servidor. Inténtalo más tarde.';
}
