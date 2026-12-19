import { Component, computed, inject, input } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { TableroCompleto } from '../../models/catalogo';
import { Catalogo } from '../../services/catalogo';
import { imagenDelTablero } from '../../services/imagenes';
import { NoEncontrada } from '../no-encontrada/no-encontrada';
import {
  acabadosDisponibles,
  buscarTablero,
  formatosDelMaterial,
  grosoresDisponibles,
} from './variantes';

@Component({
  imports: [NoEncontrada, RouterLink],
  selector: 'app-producto-detalle',
  styleUrl: './producto-detalle.css',
  templateUrl: './producto-detalle.html',
})
export class ProductoDetalle {
  readonly id = input.required<string>();

  private readonly catalogo = inject(Catalogo);
  private readonly tablerosCargados = toSignal(this.catalogo.obtenerTableros());
  protected readonly cargando = computed(() => this.tablerosCargados() === undefined);
  protected readonly sinSesion = this.catalogo.sinSesion;

  private readonly tableros = computed(() => {
    const tableros = this.tablerosCargados();
    if (tableros === undefined) {
      return [];
    }
    return tableros;
  });

  protected readonly tablero = computed(() => buscarTablero(this.tableros(), Number(this.id())));

  protected readonly formatos = computed(() => {
    const tablero = this.tablero();
    if (tablero === undefined) {
      return [];
    }
    return formatosDelMaterial(tablero, this.tableros());
  });

  protected readonly grosores = computed(() => {
    const tablero = this.tablero();
    if (tablero === undefined) {
      return [];
    }
    return grosoresDisponibles(tablero, this.tableros());
  });

  protected readonly acabados = computed(() => {
    const tablero = this.tablero();
    if (tablero === undefined) {
      return [];
    }
    return acabadosDisponibles(tablero, this.tableros());
  });

  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });
  private readonly metros = new Intl.NumberFormat('es-ES', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });

  protected imagen(tablero: TableroCompleto): string | null {
    return imagenDelTablero(tablero);
  }

  protected diferencia(opcion: TableroCompleto, actual: TableroCompleto): string {
    if (opcion.id === actual.id) {
      return 'Base / ud.';
    }
    const porcentaje = ((opcion.precioTablero - actual.precioTablero) / actual.precioTablero) * 100;
    let texto = this.metros.format(porcentaje) + ' % / ud.';
    if (porcentaje > 0) {
      texto = '+' + texto;
    }
    return texto;
  }

  protected superficie(tablero: TableroCompleto): string {
    const metrosCuadrados = (tablero.formato.anchoMm * tablero.formato.altoMm) / 1000000;
    return this.metros.format(metrosCuadrados) + ' m²';
  }
}
