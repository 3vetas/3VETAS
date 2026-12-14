import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { email, form, FormField, FormRoot, pattern, required } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { AuthService } from '../../services/auth';

@Component({
  imports: [FormField, FormRoot, RouterLink],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly paso = signal<'credenciales' | 'codigo'>('credenciales');
  protected readonly errorApi = signal('');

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
            this.paso.set('codigo');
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
            this.authService.usuario.set(usuario);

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

  protected volver(): void {
    this.errorApi.set('');
    this.paso.set('credenciales');
  }
}

function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.error && error.error.message) {
    return error.error.message;
  }
  return 'No se ha podido conectar con el servidor. Inténtalo más tarde.';
}
