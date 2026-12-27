import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, output, signal } from '@angular/core';
import {
  form,
  FormField,
  FormRoot,
  maxLength,
  pattern,
  required,
  validate,
} from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

import { OpcionesCatalogo, TableroCompleto, TableroRequest } from '../../models/catalogo';
import { AuthService } from '../../services/auth';
import { Catalogo } from '../../services/catalogo';
import { mensajeDeError } from '../../services/errores';

// Los desplegables guardan el id como texto; se pasa a número al enviar.
interface DatosTablero {
  tipoTableroId: string;
  acabadoId: string;
  formatoId: string;
  grosorId: string;
  referencia: string;
  descripcion: string;
  precioTablero: number;
  activo: boolean;
}

interface GrupoTableros {
  tipoId: number;
  nombre: string;
  descripcion: string;
  tableros: TableroCompleto[];
  formatos: string[];
  grosores: number[];
  acabados: string[];
  precioDesde: number;
  stock: number;
}

@Component({
  imports: [FormField, FormRoot],
  selector: 'app-gestion-tableros',
  styleUrl: './gestion-tableros.css',
  templateUrl: './gestion-tableros.html',
})
export class GestionTableros implements OnInit {
  private readonly catalogo = inject(Catalogo);
  private readonly authService = inject(AuthService);

  readonly guardado = output<void>();

  protected readonly tableros = signal<TableroCompleto[]>([]);
  protected readonly opciones = signal<OpcionesCatalogo>({
    tipos: [],
    acabados: [],
    formatos: [],
    grosores: [],
  });
  protected readonly cargando = signal(true);
  protected readonly errorCarga = this.catalogo.errorCarga;
  protected readonly errorApi = signal('');
  protected readonly aviso = signal('');

  // Crear pueden ADMIN y PRODUCCION; editar, solo ADMIN (como la API).
  protected readonly esAdmin = computed(() => this.authService.usuario()?.rol.nombre === 'ADMIN');

  protected readonly formularioAbierto = signal(false);
  // El id del tablero que se está editando, o null si es uno nuevo.
  protected readonly editandoId = signal<number | null>(null);

  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });

  protected readonly abiertos = signal<number[]>([]);

  protected readonly grupos = computed(() => {
    const grupos: GrupoTableros[] = [];
    for (const tablero of this.tableros()) {
      let grupo: GrupoTableros | undefined = undefined;
      for (const otro of grupos) {
        if (otro.tipoId === tablero.tipoTableroId) {
          grupo = otro;
        }
      }
      if (!grupo) {
        grupo = {
          tipoId: tablero.tipoTableroId,
          nombre: tablero.tipoTablero.nombre,
          descripcion: tablero.tipoTablero.descripcion,
          tableros: [],
          formatos: [],
          grosores: [],
          acabados: [],
          precioDesde: tablero.precioTablero,
          stock: 0,
        };
        grupos.push(grupo);
      }
      grupo.tableros.push(tablero);
      const formato = tablero.formato.anchoMm + ' × ' + tablero.formato.altoMm + ' mm';
      if (!grupo.formatos.includes(formato)) {
        grupo.formatos.push(formato);
      }
      if (!grupo.grosores.includes(tablero.grosor.espesorMm)) {
        grupo.grosores.push(tablero.grosor.espesorMm);
      }
      if (!grupo.acabados.includes(tablero.acabado.nombre)) {
        grupo.acabados.push(tablero.acabado.nombre);
      }
      if (tablero.precioTablero < grupo.precioDesde) {
        grupo.precioDesde = tablero.precioTablero;
      }
      grupo.stock = grupo.stock + tablero.stockActual;
    }
    for (const grupo of grupos) {
      grupo.grosores.sort((a, b) => a - b);
    }
    return grupos;
  });

  protected estaAbierto(tipoId: number): boolean {
    return this.abiertos().includes(tipoId);
  }

  protected abrirGrupo(tipoId: number): void {
    if (this.estaAbierto(tipoId)) {
      const abiertos: number[] = [];
      for (const id of this.abiertos()) {
        if (id !== tipoId) {
          abiertos.push(id);
        }
      }
      this.abiertos.set(abiertos);
    } else {
      this.abiertos.set([...this.abiertos(), tipoId]);
    }
  }

  private readonly datos = signal<DatosTablero>(tableroVacio());
  protected readonly tableroForm = form(
    this.datos,
    (t) => {
      required(t.tipoTableroId, { message: 'Elige el tipo de tablero.' });
      required(t.acabadoId, { message: 'Elige el acabado.' });
      required(t.formatoId, { message: 'Elige el formato.' });
      required(t.grosorId, { message: 'Elige el grosor.' });
      required(t.referencia, { message: 'Escribe la referencia.' });
      pattern(t.referencia, /\S/, { message: 'Escribe la referencia.' });
      maxLength(t.referencia, 100, {
        message: 'La referencia no puede tener más de 100 caracteres.',
      });
      validate(t.precioTablero, ({ value }) => {
        const precio = value();
        if (Number.isNaN(precio)) {
          return { kind: 'precio', message: 'Escribe el precio.' };
        }
        if (precio < 0) {
          return { kind: 'precio', message: 'El precio tiene que ser 0 o más.' };
        }
        if (precio >= 100000000) {
          return { kind: 'precio', message: 'El precio es demasiado alto.' };
        }
        if (Math.abs(precio * 100 - Math.round(precio * 100)) > 0.001) {
          return { kind: 'precio', message: 'El precio solo puede tener 2 decimales.' };
        }
        return undefined;
      });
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
    this.catalogo.obtenerOpciones().subscribe({
      next: (opciones) => {
        this.opciones.set(opciones);
      },
      error: () => {
        this.errorApi.set('No se han podido cargar los tipos, acabados, formatos y grosores.');
      },
    });
  }

  protected nuevo(): void {
    this.errorApi.set('');
    this.aviso.set('');
    this.editandoId.set(null);
    this.tableroForm().reset(tableroVacio());
    this.formularioAbierto.set(true);
  }

  protected editar(tablero: TableroCompleto): void {
    this.errorApi.set('');
    this.aviso.set('');
    this.editandoId.set(tablero.id);
    // La descripción es opcional y la API puede devolverla vacía.
    const descripcion = tablero.descripcion || '';
    this.tableroForm().reset({
      tipoTableroId: String(tablero.tipoTableroId),
      acabadoId: String(tablero.acabadoId),
      formatoId: String(tablero.formatoId),
      grosorId: String(tablero.grosorId),
      referencia: tablero.referencia,
      descripcion: descripcion,
      precioTablero: tablero.precioTablero,
      activo: tablero.activo,
    });
    this.formularioAbierto.set(true);
  }

  protected cancelar(): void {
    this.errorApi.set('');
    this.formularioAbierto.set(false);
    this.editandoId.set(null);
  }

  private async guardar(): Promise<void> {
    this.errorApi.set('');
    this.aviso.set('');
    const valores = this.datos();
    const peticion: TableroRequest = {
      tipoTableroId: Number(valores.tipoTableroId),
      acabadoId: Number(valores.acabadoId),
      formatoId: Number(valores.formatoId),
      grosorId: Number(valores.grosorId),
      referencia: valores.referencia.trim(),
      descripcion: valores.descripcion.trim(),
      precioTablero: valores.precioTablero,
      activo: valores.activo,
    };

    try {
      const id = this.editandoId();
      if (id === null) {
        await firstValueFrom(this.catalogo.crearTablero(peticion));
        this.aviso.set('Tablero ' + peticion.referencia + ' añadido al catálogo.');
      } else {
        await firstValueFrom(this.catalogo.cambiarTablero(id, peticion));
        this.aviso.set('Tablero ' + peticion.referencia + ' guardado.');
      }
      this.formularioAbierto.set(false);
      this.editandoId.set(null);
      this.cargar();
      this.guardado.emit();
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 409) {
        this.errorApi.set('Ya hay un tablero con la referencia ' + peticion.referencia + '.');
      } else {
        this.errorApi.set(mensajeDeError(error));
      }
    }
  }

  cargar(): void {
    this.catalogo.obtenerTableros().subscribe((tableros) => {
      this.tableros.set(tableros);
      this.cargando.set(false);
    });
  }
}

function tableroVacio(): DatosTablero {
  return {
    tipoTableroId: '',
    acabadoId: '',
    formatoId: '',
    grosorId: '',
    referencia: '',
    descripcion: '',
    precioTablero: NaN,
    activo: true,
  };
}
