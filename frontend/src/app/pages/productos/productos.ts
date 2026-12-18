import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { Tablero, TableroCompleto } from '../../models/catalogo';
import { Catalogo } from '../../services/catalogo';
import { imagenDelTablero } from '../../services/imagenes';

type Disponibilidad = 'todos' | 'en-stock' | 'sin-stock';

const PRODUCTOS_POR_PAGINA = 8;

// Un producto es un tipo de tablero con un acabado. El grosor y el formato se eligen en la ficha.
interface Producto {
  nombre: string;
  tablero: TableroCompleto;
  grosores: number[];
  formatos: number[];
  precioMinimo: number;
  hayStock: boolean;
}

@Component({
  imports: [RouterLink],
  selector: 'app-productos',
  styleUrl: './productos.css',
  templateUrl: './productos.html',
})
export class Productos {
  private readonly catalogo = inject(Catalogo);
  private readonly tableros = toSignal(this.catalogo.obtenerTableros());
  protected readonly cargando = computed(() => this.tableros() === undefined);
  protected readonly sinSesion = this.catalogo.sinSesion;

  private readonly activos = computed(() => {
    const tableros = this.tableros();
    if (tableros === undefined) {
      return [];
    }
    return tableros.filter((t) => t.activo);
  });

  // Opciones de los desplegables, sacadas del propio catálogo. 0 significa «todos».
  protected readonly tipos = computed(() => sinRepetir(this.activos().map((t) => t.tipoTablero)));
  protected readonly grosores = computed(() =>
    sinRepetir(this.activos().map((t) => t.grosor)).sort((a, b) => a.espesorMm - b.espesorMm),
  );

  protected readonly tipoId = signal(0);
  protected readonly grosorId = signal(0);
  protected readonly disponibilidad = signal<Disponibilidad>('todos');

  protected readonly filtrados = computed(() =>
    this.activos().filter(
      (t) =>
        (this.tipoId() === 0 || t.tipoTableroId === this.tipoId()) &&
        (this.grosorId() === 0 || t.grosorId === this.grosorId()) &&
        cumpleDisponibilidad(t, this.disponibilidad()),
    ),
  );

  protected readonly productos = computed(() => agruparProductos(this.filtrados()));

  // Vuelve a la primera página cada vez que cambian los filtros.
  protected readonly pagina = linkedSignal({ source: this.productos, computation: () => 1 });
  protected readonly paginas = computed(() =>
    Array.from(
      { length: Math.ceil(this.productos().length / PRODUCTOS_POR_PAGINA) },
      (_, i) => i + 1,
    ),
  );
  protected readonly visibles = computed(() => {
    const inicio = (this.pagina() - 1) * PRODUCTOS_POR_PAGINA;
    return this.productos().slice(inicio, inicio + PRODUCTOS_POR_PAGINA);
  });

  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });

  protected imagen(tablero: TableroCompleto): string | null {
    return imagenDelTablero(tablero);
  }

  protected cambiarDisponibilidad(valor: string): void {
    this.disponibilidad.set(valor as Disponibilidad);
  }

  protected limpiar(): void {
    this.tipoId.set(0);
    this.grosorId.set(0);
    this.disponibilidad.set('todos');
  }
}

function cumpleDisponibilidad(tablero: Tablero, disponibilidad: Disponibilidad): boolean {
  switch (disponibilidad) {
    case 'en-stock':
      return tablero.stockActual > 0;
    case 'sin-stock':
      return tablero.stockActual === 0;
    default:
      return true;
  }
}

function agruparProductos(tableros: TableroCompleto[]): Producto[] {
  const productos: Producto[] = [];

  for (const tablero of tableros) {
    let producto: Producto | undefined = undefined;
    for (const otro of productos) {
      if (
        otro.tablero.tipoTableroId === tablero.tipoTableroId &&
        otro.tablero.acabadoId === tablero.acabadoId
      ) {
        producto = otro;
      }
    }

    if (producto === undefined) {
      productos.push({
        nombre: tablero.tipoTablero.nombre + ' ' + tablero.acabado.nombre.toLowerCase(),
        tablero: tablero,
        grosores: [tablero.grosor.espesorMm],
        formatos: [tablero.formatoId],
        precioMinimo: tablero.precioTablero,
        hayStock: tablero.stockActual > 0,
      });
    } else {
      if (!producto.grosores.includes(tablero.grosor.espesorMm)) {
        producto.grosores.push(tablero.grosor.espesorMm);
      }
      if (!producto.formatos.includes(tablero.formatoId)) {
        producto.formatos.push(tablero.formatoId);
      }
      if (tablero.precioTablero < producto.precioMinimo) {
        producto.precioMinimo = tablero.precioTablero;
      }
      if (tablero.stockActual > 0) {
        producto.hayStock = true;
      }
    }
  }

  for (const producto of productos) {
    producto.grosores.sort((a, b) => a - b);
  }
  return productos;
}

// Quita los repetidos por id y conserva el orden del catálogo.
function sinRepetir<T extends { id: number }>(lista: T[]): T[] {
  return lista.filter((item, i) => lista.findIndex((otro) => otro.id === item.id) === i);
}
