import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { TableroCompleto } from '../../models/catalogo';
import { Catalogo } from '../../services/catalogo';
import { imagenDelTablero } from '../../services/imagenes';

// Un producto es un tipo de tablero con un acabado. El grosor y el formato se eligen en la ficha.
interface Producto {
  clave: string;
  nombre: string;
  tablero: TableroCompleto;
  tableros: TableroCompleto[];
  grosores: number[];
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
  protected readonly errorCarga = this.catalogo.errorCarga;

  private readonly activos = computed(() => {
    const tableros = this.tableros();
    if (tableros === undefined) {
      return [];
    }
    return tableros.filter((t) => t.activo);
  });

  private readonly todos = computed(() => agruparProductos(this.activos()));

  // Opciones de los filtros, sacadas del propio catálogo. 0 significa «todos».
  protected readonly tipos = computed(() => sinRepetir(this.activos().map((t) => t.tipoTablero)));
  protected readonly grosores = computed(() =>
    sinRepetir(this.activos().map((t) => t.grosor)).sort((a, b) => a.espesorMm - b.espesorMm),
  );
  protected readonly acabados = computed(() => sinRepetir(this.activos().map((t) => t.acabado)));

  protected readonly tiposElegidos = this.catalogo.tiposElegidos;
  protected readonly grosorId = this.catalogo.grosorElegido;
  protected readonly acabadoId = this.catalogo.acabadoElegido;

  private readonly filtrados = computed(() => {
    const filtrados: TableroCompleto[] = [];
    for (const tablero of this.activos()) {
      const tipoBien =
        this.tiposElegidos().length === 0 || this.tiposElegidos().includes(tablero.tipoTableroId);
      const grosorBien = this.grosorId() === 0 || tablero.grosorId === this.grosorId();
      const acabadoBien = this.acabadoId() === 0 || tablero.acabadoId === this.acabadoId();
      if (tipoBien && grosorBien && acabadoBien) {
        filtrados.push(tablero);
      }
    }
    return filtrados;
  });

  protected readonly productos = computed(() => agruparProductos(this.filtrados()));

  // El formato que se ha pulsado en cada tarjeta, por la clave del producto.
  private readonly elegidos = signal<{ [clave: string]: number }>({});

  protected readonly porPagina = signal(12);
  // Vuelve a la primera página cada vez que cambian los filtros.
  protected readonly pagina = linkedSignal({ source: this.productos, computation: () => 1 });
  protected readonly paginas = computed(() => {
    const paginas: number[] = [];
    const total = Math.ceil(this.productos().length / this.porPagina());
    for (let i = 1; i <= total; i++) {
      paginas.push(i);
    }
    return paginas;
  });
  protected readonly visibles = computed(() => {
    const inicio = (this.pagina() - 1) * this.porPagina();
    return this.productos().slice(inicio, inicio + this.porPagina());
  });

  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });

  protected imagen(tablero: TableroCompleto): string | null {
    return imagenDelTablero(tablero);
  }

  protected contarProductos(tipoId: number): number {
    let total = 0;
    for (const producto of this.todos()) {
      if (producto.tablero.tipoTableroId === tipoId) {
        total++;
      }
    }
    return total;
  }

  protected cambiarTipo(tipoId: number): void {
    const elegidos: number[] = [];
    let estaba = false;
    for (const id of this.tiposElegidos()) {
      if (id === tipoId) {
        estaba = true;
      } else {
        elegidos.push(id);
      }
    }
    if (!estaba) {
      elegidos.push(tipoId);
    }
    this.tiposElegidos.set(elegidos);
  }

  protected cambiarGrosor(grosorId: number): void {
    if (this.grosorId() === grosorId) {
      this.grosorId.set(0);
    } else {
      this.grosorId.set(grosorId);
    }
  }

  protected cambiarPorPagina(valor: string): void {
    this.porPagina.set(Number(valor));
    this.pagina.set(1);
  }

  protected limpiar(): void {
    this.tiposElegidos.set([]);
    this.grosorId.set(0);
    this.acabadoId.set(0);
  }

  protected tableroElegido(producto: Producto): TableroCompleto {
    const id = this.elegidos()[producto.clave];
    for (const tablero of producto.tableros) {
      if (tablero.id === id) {
        return tablero;
      }
    }
    return producto.tablero;
  }

  // Los formatos del grosor que se está viendo.
  protected formatosDe(producto: Producto): TableroCompleto[] {
    const elegido = this.tableroElegido(producto);
    const formatos: TableroCompleto[] = [];
    for (const tablero of producto.tableros) {
      if (tablero.grosorId === elegido.grosorId) {
        formatos.push(tablero);
      }
    }
    return formatos;
  }

  protected elegirFormato(producto: Producto, tablero: TableroCompleto): void {
    const elegidos = { ...this.elegidos() };
    elegidos[producto.clave] = tablero.id;
    this.elegidos.set(elegidos);
  }
}

function agruparProductos(tableros: TableroCompleto[]): Producto[] {
  const productos: Producto[] = [];

  for (const tablero of tableros) {
    const clave = tablero.tipoTableroId + '-' + tablero.acabadoId;
    let producto: Producto | undefined = undefined;
    for (const otro of productos) {
      if (otro.clave === clave) {
        producto = otro;
      }
    }

    if (producto === undefined) {
      productos.push({
        clave: clave,
        nombre: tablero.tipoTablero.nombre + ' ' + tablero.acabado.nombre.toLowerCase(),
        tablero: tablero,
        tableros: [tablero],
        grosores: [tablero.grosor.espesorMm],
      });
    } else {
      producto.tableros.push(tablero);
      if (!producto.grosores.includes(tablero.grosor.espesorMm)) {
        producto.grosores.push(tablero.grosor.espesorMm);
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
