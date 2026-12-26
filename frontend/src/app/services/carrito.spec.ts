import { TestBed } from '@angular/core/testing';

import { lineaCarrito } from '../mocks/datos';
import { CarritoService } from './carrito';

describe('CarritoService', () => {
  const otraLinea = { ...lineaCarrito, proyectoId: 8, nombre: 'Mesa' };

  beforeEach(() => {
    sessionStorage.clear();
  });

  it('empieza vacío', () => {
    const service = TestBed.inject(CarritoService);

    expect(service.lineas()).toEqual([]);
  });

  it('añade un proyecto y lo guarda en el navegador', () => {
    const service = TestBed.inject(CarritoService);
    service.anadir(lineaCarrito);

    expect(service.lineas()).toEqual([lineaCarrito]);
    expect(JSON.parse(sessionStorage.getItem('carrito')!)).toEqual([lineaCarrito]);
  });

  it('no repite un proyecto que ya estaba', () => {
    const service = TestBed.inject(CarritoService);
    service.anadir(lineaCarrito);
    service.anadir({ ...lineaCarrito, precioEstimado: 70 });

    expect(service.lineas().length).toBe(1);
    expect(service.lineas()[0].precioEstimado).toBe(70);
  });

  it('quita solo el proyecto indicado', () => {
    const service = TestBed.inject(CarritoService);
    service.anadir(lineaCarrito);
    service.anadir(otraLinea);
    service.quitar(5);

    expect(service.lineas()).toEqual([otraLinea]);
    expect(service.contiene(5)).toBe(false);
    expect(service.contiene(8)).toBe(true);
  });

  it('cambia el nombre de un proyecto', () => {
    const service = TestBed.inject(CarritoService);
    service.anadir(lineaCarrito);
    service.anadir(otraLinea);
    service.cambiarNombre(5, 'Librería');

    expect(service.lineas()[0].nombre).toBe('Librería');
    expect(service.lineas()[1].nombre).toBe('Mesa');
  });

  it('se vacía', () => {
    const service = TestBed.inject(CarritoService);
    service.anadir(lineaCarrito);
    service.vaciar();

    expect(service.lineas()).toEqual([]);
    expect(sessionStorage.getItem('carrito')).toBe('[]');
  });

  it('recupera lo que había guardado en el navegador', () => {
    sessionStorage.setItem('carrito', JSON.stringify([lineaCarrito]));
    const service = TestBed.inject(CarritoService);

    expect(service.lineas()).toEqual([lineaCarrito]);
  });

  it('empieza vacío si lo guardado está mal', () => {
    sessionStorage.setItem('carrito', 'esto no es json');
    const service = TestBed.inject(CarritoService);

    expect(service.lineas()).toEqual([]);
  });

  it('cierra en el planificador solo el proyecto indicado', () => {
    const service = TestBed.inject(CarritoService);
    sessionStorage.setItem('planificador', JSON.stringify({ proyectoId: 5 }));

    service.cerrarEnPlanificador(8);
    expect(sessionStorage.getItem('planificador')).not.toBeNull();

    service.cerrarEnPlanificador(5);
    expect(sessionStorage.getItem('planificador')).toBeNull();
  });
});
