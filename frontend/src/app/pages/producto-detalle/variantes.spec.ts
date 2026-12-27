import {
  tableroBlanco,
  tableroBlanco19,
  tableroBlancoGrande,
  tableroMdf,
  tableros,
} from '../../mocks/datos';
import {
  acabadosDisponibles,
  buscarTablero,
  formatosDelMaterial,
  grosoresDisponibles,
} from './variantes';

describe('buscarTablero', () => {
  it('devuelve el tablero con ese id', () => {
    expect(buscarTablero(tableros, 3)).toBe(tableroBlancoGrande);
  });

  it('no devuelve nada si no existe o está inactivo', () => {
    expect(buscarTablero(tableros, 99)).toBeUndefined();
    expect(buscarTablero(tableros, 10)).toBeUndefined();
  });
});

describe('formatosDelMaterial', () => {
  it('devuelve los tableros con el mismo tipo, acabado y grosor', () => {
    const formatos = formatosDelMaterial(tableroBlanco, tableros);

    expect(formatos).toEqual([tableroBlanco, tableroBlancoGrande]);
  });

  it('no incluye los inactivos', () => {
    const inactivo = { ...tableroBlancoGrande, activo: false };
    const formatos = formatosDelMaterial(tableroBlanco, [tableroBlanco, inactivo]);

    expect(formatos).toEqual([tableroBlanco]);
  });
});

describe('grosoresDisponibles', () => {
  it('devuelve cada grosor con el tablero del mismo formato', () => {
    const grosores = grosoresDisponibles(tableroBlanco, tableros);

    expect(grosores.length).toBe(2);
    expect(grosores[0].grosor.espesorMm).toBe(16);
    expect(grosores[0].tableroId).toBe(1);
    expect(grosores[1].grosor.espesorMm).toBe(19);
    expect(grosores[1].tableroId).toBe(4);
  });

  it('mantiene el tablero que se está viendo', () => {
    const grosores = grosoresDisponibles(tableroBlancoGrande, tableros);

    expect(grosores[0].tableroId).toBe(3);
  });

  it('los ordena de menor a mayor', () => {
    const grosores = grosoresDisponibles(tableroBlanco, [tableroBlanco19, tableroBlanco]);

    expect(grosores[0].grosor.espesorMm).toBe(16);
    expect(grosores[1].grosor.espesorMm).toBe(19);
  });
});

describe('acabadosDisponibles', () => {
  it('devuelve los acabados con el mismo tipo y grosor', () => {
    const acabados = acabadosDisponibles(tableroBlanco, tableros);

    expect(acabados.length).toBe(2);
    expect(acabados[0].acabado.nombre).toBe('Blanco');
    expect(acabados[1].acabado.nombre).toBe('Roble natural');
    expect(acabados[1].tableroId).toBe(6);
  });

  it('devuelve solo el actual si no hay más', () => {
    const acabados = acabadosDisponibles(tableroMdf, tableros);

    expect(acabados.length).toBe(1);
    expect(acabados[0].tableroId).toBe(9);
  });
});
