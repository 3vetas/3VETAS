import {
  administrador,
  blanco,
  cliente,
  formatoPequeno,
  grosor16,
  melamina,
  opciones,
  optimizacion,
  pedido,
  proyecto,
  tableros,
} from '../mocks/datos';
import {
  completarMaterial,
  completarPedido,
  fechaDeLaApi,
  nombreMaterial,
  numeroPedido,
} from './pedido';

describe('numeroPedido', () => {
  it('rellena el número con ceros hasta 4 cifras', () => {
    expect(numeroPedido(pedido)).toBe('#0007');
  });

  it('no recorta los números largos', () => {
    expect(numeroPedido({ ...pedido, id: 12345 })).toBe('#12345');
  });
});

describe('fechaDeLaApi', () => {
  it('lee la fecha como UTC aunque venga sin la Z', () => {
    const fecha = fechaDeLaApi('2026-12-17T05:52:04');

    expect(fecha.toISOString()).toBe('2026-12-17T05:52:04.000Z');
  });

  it('no añade otra Z si ya la tiene', () => {
    const fecha = fechaDeLaApi('2026-12-17T05:52:04Z');

    expect(fecha.toISOString()).toBe('2026-12-17T05:52:04.000Z');
  });
});

describe('completarMaterial', () => {
  it('añade el tipo, el acabado y el grosor del catálogo', () => {
    const material = completarMaterial(proyecto.tableros[0], opciones);

    expect(material.tipoTablero).toBe(melamina);
    expect(material.acabado).toBe(blanco);
    expect(material.grosor).toBe(grosor16);
  });
});

describe('nombreMaterial', () => {
  it('junta el tipo, el acabado y el grosor', () => {
    expect(nombreMaterial(proyecto.tableros[0], opciones)).toBe('Melamina blanco 16 mm');
  });
});

describe('completarPedido', () => {
  const otraOptimizacion = { ...optimizacion, id: 22 };
  const datos = {
    personas: [administrador.persona, cliente.persona],
    proyectos: [proyecto],
    optimizaciones: [otraOptimizacion, optimizacion],
    tableros: tableros,
    opciones: opciones,
  };

  it('añade el cliente y el proyecto', () => {
    const completo = completarPedido(pedido, datos);

    expect(completo.persona).toBe(cliente.persona);
    expect(completo.proyecto).toBe(proyecto);
  });

  it('añade solo los planos de la optimización comprada', () => {
    const completo = completarPedido(pedido, datos);

    expect(completo.materiales.length).toBe(1);
    expect(completo.materiales[0].planos.length).toBe(1);
    expect(completo.materiales[0].planos[0].formato).toBe(formatoPequeno);
    expect(completo.materiales[0].planos[0].cantidad).toBe(1);
  });
});
