import { Component, computed, effect, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { TableroCompleto } from '../../models/catalogo';
import { AuthService } from '../../services/auth';
import { Catalogo } from '../../services/catalogo';
import { imagenDelTablero } from '../../services/imagenes';

interface Familia {
  nombre: string;
  descripcion: string;
  imagen: string;
  grosores: string;
  precioDesde: number | null;
  acabados: string[];
  tableroId: number | null;
}

const FAMILIAS_SIN_SESION: Familia[] = [
  {
    nombre: 'Melamina',
    descripcion: 'Aglomerado recubierto de melamina por las dos caras.',
    imagen: '/images/materiales/melamina.jpg',
    grosores: '',
    precioDesde: null,
    acabados: [],
    tableroId: null,
  },
  {
    nombre: 'MDF',
    descripcion: 'Tablero de fibras de densidad media, liso y fácil de pintar.',
    imagen: '/images/materiales/mdf.jpg',
    grosores: '',
    precioDesde: null,
    acabados: [],
    tableroId: null,
  },
  {
    nombre: 'Contrachapado',
    descripcion: 'Chapas de madera encoladas en capas cruzadas.',
    imagen: '/images/materiales/contrachapado.jpg',
    grosores: '',
    precioDesde: null,
    acabados: [],
    tableroId: null,
  },
];

@Component({
  imports: [RouterLink],
  selector: 'app-inicio',
  styleUrl: './inicio.css',
  templateUrl: './inicio.html',
})
export class Inicio {
  private readonly catalogo = inject(Catalogo);
  private readonly usuario = inject(AuthService).usuario;

  private readonly tableros = signal<TableroCompleto[]>([]);
  private pedido = false;
  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });

  protected readonly familias = computed(() => {
    const familias: Familia[] = [];
    for (const tablero of this.tableros()) {
      if (!tablero.activo) {
        continue;
      }
      let familia: Familia | undefined = undefined;
      for (const otra of familias) {
        if (otra.nombre === tablero.tipoTablero.nombre) {
          familia = otra;
        }
      }
      if (!familia) {
        familia = {
          nombre: tablero.tipoTablero.nombre,
          descripcion: tablero.tipoTablero.descripcion,
          imagen: imagenDelTablero(tablero) ?? '/images/materiales/melamina.jpg',
          grosores: '',
          precioDesde: tablero.precioTablero,
          acabados: [],
          tableroId: tablero.id,
        };
        familias.push(familia);
      }
      if (familia.precioDesde === null || tablero.precioTablero < familia.precioDesde) {
        familia.precioDesde = tablero.precioTablero;
      }
      if (!familia.acabados.includes(tablero.acabado.nombre)) {
        familia.acabados.push(tablero.acabado.nombre);
      }
    }

    for (const familia of familias) {
      let minimo = 0;
      let maximo = 0;
      for (const tablero of this.tableros()) {
        if (tablero.activo && tablero.tipoTablero.nombre === familia.nombre) {
          const espesor = tablero.grosor.espesorMm;
          if (minimo === 0 || espesor < minimo) {
            minimo = espesor;
          }
          if (espesor > maximo) {
            maximo = espesor;
          }
        }
      }
      if (minimo === maximo) {
        familia.grosores = minimo + ' mm';
      } else {
        familia.grosores = minimo + ' a ' + maximo + ' mm';
      }
    }

    if (familias.length === 0) {
      return FAMILIAS_SIN_SESION;
    }
    return familias;
  });

  protected readonly referencias = computed(() => {
    let total = 0;
    for (const tablero of this.tableros()) {
      if (tablero.activo) {
        total = total + 1;
      }
    }
    return total;
  });

  constructor() {
    effect(() => {
      if (this.usuario() && !this.pedido) {
        this.pedido = true;
        this.catalogo.obtenerTableros().subscribe((tableros) => {
          this.tableros.set(tableros);
        });
      }
    });
  }
}
