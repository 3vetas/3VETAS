import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { form, FormField, FormRoot, maxLength, pattern, required } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

import { Direccion, DireccionRequest } from '../../models/usuario';
import { mensajeDeError } from '../../services/errores';
import { UsuariosService } from '../../services/usuarios';

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-mis-direcciones',
  styleUrl: './mis-direcciones.css',
  templateUrl: './mis-direcciones.html',
})
export class MisDirecciones implements OnInit {
  private readonly usuariosService = inject(UsuariosService);

  protected readonly direcciones = signal<Direccion[]>([]);
  protected readonly cargando = signal(true);
  protected readonly errorCarga = signal(false);
  protected readonly errorApi = signal('');

  protected readonly formularioAbierto = signal(false);
  // El id de la dirección que se está editando, o null si es una nueva.
  protected readonly editandoId = signal<number | null>(null);

  private readonly datos = signal<DireccionRequest>(direccionVacia());
  protected readonly direccionForm = form(
    this.datos,
    (d) => {
      required(d.direccion, { message: 'Escribe la dirección.' });
      pattern(d.direccion, /\S/, { message: 'Escribe la dirección.' });
      maxLength(d.direccion, 255, {
        message: 'La dirección no puede tener más de 255 caracteres.',
      });
      required(d.cp, { message: 'Escribe el código postal.' });
      pattern(d.cp, /^[0-9]{5}$/, { message: 'El código postal tiene que tener 5 números.' });
      required(d.municipio, { message: 'Escribe el municipio.' });
      pattern(d.municipio, /\S/, { message: 'Escribe el municipio.' });
      maxLength(d.municipio, 120, {
        message: 'El municipio no puede tener más de 120 caracteres.',
      });
      required(d.provincia, { message: 'Escribe la provincia.' });
      pattern(d.provincia, /\S/, { message: 'Escribe la provincia.' });
      maxLength(d.provincia, 120, {
        message: 'La provincia no puede tener más de 120 caracteres.',
      });
      required(d.pais, { message: 'Escribe el país.' });
      pattern(d.pais, /\S/, { message: 'Escribe el país.' });
      maxLength(d.pais, 120, { message: 'El país no puede tener más de 120 caracteres.' });
    },
    {
      submission: {
        action: async () => {
          await this.guardar();
        },
      },
    },
  );

  ngOnInit(): void {
    this.cargar();
  }

  protected textoTipo(direccion: Direccion): string {
    if (direccion.tipo === 'envio') {
      return 'Envío';
    }
    return 'Facturación';
  }

  protected nueva(): void {
    this.errorApi.set('');
    this.editandoId.set(null);
    this.direccionForm().reset(direccionVacia());
    this.formularioAbierto.set(true);
  }

  protected editar(direccion: Direccion): void {
    this.errorApi.set('');
    this.editandoId.set(direccion.id);
    this.direccionForm().reset({
      tipo: direccion.tipo,
      direccion: direccion.direccion,
      cp: direccion.cp,
      municipio: direccion.municipio,
      provincia: direccion.provincia,
      pais: direccion.pais,
    });
    this.formularioAbierto.set(true);
  }

  protected cancelar(): void {
    this.errorApi.set('');
    this.formularioAbierto.set(false);
    this.editandoId.set(null);
  }

  protected async borrar(direccion: Direccion): Promise<void> {
    if (!confirm('¿Seguro que quieres borrar esta dirección?')) {
      return;
    }
    this.errorApi.set('');
    try {
      await firstValueFrom(this.usuariosService.borrarDireccion(direccion.id));
      if (this.editandoId() === direccion.id) {
        this.cancelar();
      }
      this.cargar();
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 409) {
        this.errorApi.set(
          'No se puede borrar una dirección que ya se ha usado en un pedido. Puedes editarla.',
        );
      } else {
        this.errorApi.set(mensajeDeError(error));
      }
    }
  }

  private async guardar(): Promise<void> {
    this.errorApi.set('');
    const valores = this.datos();
    const peticion: DireccionRequest = {
      tipo: valores.tipo,
      direccion: valores.direccion.trim(),
      cp: valores.cp.trim(),
      municipio: valores.municipio.trim(),
      provincia: valores.provincia.trim(),
      pais: valores.pais.trim(),
    };

    try {
      const id = this.editandoId();
      if (id === null) {
        await firstValueFrom(this.usuariosService.crearDireccion(peticion));
      } else {
        await firstValueFrom(this.usuariosService.cambiarDireccion(id, peticion));
      }
      this.formularioAbierto.set(false);
      this.editandoId.set(null);
      this.cargar();
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
    }
  }

  private cargar(): void {
    this.usuariosService.obtenerMisDirecciones().subscribe({
      next: (direcciones) => {
        this.direcciones.set(direcciones);
        this.errorCarga.set(false);
        this.cargando.set(false);
      },
      error: () => {
        this.errorCarga.set(true);
        this.cargando.set(false);
      },
    });
  }
}

function direccionVacia(): DireccionRequest {
  return {
    tipo: 'envio',
    direccion: '',
    cp: '',
    municipio: '',
    provincia: '',
    pais: 'España',
  };
}
