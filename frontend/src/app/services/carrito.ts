import { Service, signal } from '@angular/core';

import { LineaCarrito } from '../models/carrito';

const CLAVE_CARRITO = 'carrito';

// El carrito vive en el navegador (sessionStorage), como acordó el equipo el 1 de diciembre.
@Service()
export class CarritoService {
  readonly lineas = signal<LineaCarrito[]>(leerCarrito());

  anadir(linea: LineaCarrito): void {
    const lineas: LineaCarrito[] = [];
    for (const otra of this.lineas()) {
      if (otra.proyectoId !== linea.proyectoId) {
        lineas.push(otra);
      }
    }
    lineas.push(linea);
    this.lineas.set(lineas);
    this.guardar();
  }

  quitar(proyectoId: number): void {
    const lineas: LineaCarrito[] = [];
    for (const linea of this.lineas()) {
      if (linea.proyectoId !== proyectoId) {
        lineas.push(linea);
      }
    }
    this.lineas.set(lineas);
    this.guardar();
  }

  contiene(proyectoId: number): boolean {
    for (const linea of this.lineas()) {
      if (linea.proyectoId === proyectoId) {
        return true;
      }
    }
    return false;
  }

  cambiarNombre(proyectoId: number, nombre: string): void {
    const lineas: LineaCarrito[] = [];
    for (const linea of this.lineas()) {
      if (linea.proyectoId === proyectoId) {
        lineas.push({ ...linea, nombre: nombre });
      } else {
        lineas.push(linea);
      }
    }
    this.lineas.set(lineas);
    this.guardar();
  }

  cerrarEnPlanificador(proyectoId: number): void {
    const texto = sessionStorage.getItem('planificador');
    if (!texto) {
      return;
    }
    try {
      const guardado = JSON.parse(texto);
      if (guardado.proyectoId === proyectoId) {
        sessionStorage.removeItem('planificador');
      }
    } catch {
      sessionStorage.removeItem('planificador');
    }
  }

  vaciar(): void {
    this.lineas.set([]);
    this.guardar();
  }

  private guardar(): void {
    sessionStorage.setItem(CLAVE_CARRITO, JSON.stringify(this.lineas()));
  }
}

function leerCarrito(): LineaCarrito[] {
  const texto = sessionStorage.getItem(CLAVE_CARRITO);
  if (!texto) {
    return [];
  }
  try {
    return JSON.parse(texto);
  } catch {
    return [];
  }
}
