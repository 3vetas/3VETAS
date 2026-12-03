import { ACABADOS, FORMATOS, GROSORES, TABLEROS, TIPOS_TABLERO } from '../../mocks/catalogo';
import { TableroCompleto } from '../../models/catalogo';
import { completarTableros } from '../../services/catalogo';
import {
  acabadosDisponibles,
  buscarTablero,
  formatosDelMaterial,
  grosoresDisponibles,
} from './variantes';

const tableros = completarTableros({
  tableros: TABLEROS,
  tipos: TIPOS_TABLERO,
  acabados: ACABADOS,
  formatos: FORMATOS,
  grosores: GROSORES,
});

function tableroConId(id: number): TableroCompleto {
  return tableros.find((t) => t.id === id)!;
}

function conDesactivado(id: number): TableroCompleto[] {
  const lista: TableroCompleto[] = [];
  for (const t of tableros) {
    if (t.id === id) {
      lista.push({ ...t, activo: false });
    } else {
      lista.push(t);
    }
  }
  return lista;
}

describe('buscarTablero', () => {
  it('devuelve el tablero activo con ese id', () => {
    expect(buscarTablero(tableros, 7)?.id).toBe(7);
  });

  it('devuelve undefined si no hay ningún tablero con ese id', () => {
    expect(buscarTablero(tableros, 99)).toBeUndefined();
  });

  it('devuelve undefined si el tablero está desactivado', () => {
    expect(buscarTablero(conDesactivado(7), 7)).toBeUndefined();
  });
});

describe('formatosDelMaterial', () => {
  it('devuelve los tableros con el mismo tipo, acabado y grosor', () => {
    const formatos = formatosDelMaterial(tableroConId(2), tableros);

    expect(formatos.map((t) => t.id)).toEqual([1, 2, 3]);
  });

  it('incluye los tableros sin stock', () => {
    const formatos = formatosDelMaterial(tableroConId(6), tableros);

    expect(formatos.map((t) => t.id)).toEqual([6, 7]);
  });

  it('no incluye los tableros desactivados', () => {
    const formatos = formatosDelMaterial(tableroConId(1), conDesactivado(3));

    expect(formatos.map((t) => t.id)).toEqual([1, 2]);
  });
});

describe('grosoresDisponibles', () => {
  it('devuelve cada grosor del mismo tipo y acabado con el tablero del mismo formato', () => {
    const grosores = grosoresDisponibles(tableroConId(3), tableros);

    expect(grosores.map((o) => [o.grosor.espesorMm, o.tableroId])).toEqual([
      [16, 3],
      [19, 5],
    ]);
  });

  it('enlaza al primer tablero que encuentra si ese grosor no tiene el mismo formato', () => {
    const grosores = grosoresDisponibles(tableroConId(2), tableros);

    expect(grosores.map((o) => [o.grosor.espesorMm, o.tableroId])).toEqual([
      [16, 2],
      [19, 4],
    ]);
  });

  it('no tiene en cuenta los tableros desactivados', () => {
    const grosores = grosoresDisponibles(tableroConId(3), conDesactivado(5));

    expect(grosores.map((o) => [o.grosor.espesorMm, o.tableroId])).toEqual([
      [16, 3],
      [19, 4],
    ]);
  });

  it('ordena los grosores de menor a mayor', () => {
    const alReves = [...tableros].reverse();
    const grosores = grosoresDisponibles(tableroConId(3), alReves);

    expect(grosores.map((o) => o.grosor.espesorMm)).toEqual([16, 19]);
  });
});

describe('acabadosDisponibles', () => {
  it('devuelve cada acabado del mismo tipo y grosor con el tablero del mismo formato', () => {
    const acabados = acabadosDisponibles(tableroConId(3), tableros);

    expect(acabados.map((o) => [o.acabado.nombre, o.tableroId])).toEqual([
      ['Blanco', 3],
      ['Roble natural', 7],
    ]);
  });

  it('enlaza al primer tablero que encuentra si ese acabado no tiene el mismo formato', () => {
    const acabados = acabadosDisponibles(tableroConId(2), tableros);

    expect(acabados.map((o) => [o.acabado.nombre, o.tableroId])).toEqual([
      ['Blanco', 2],
      ['Roble natural', 6],
    ]);
  });

  it('devuelve solo el acabado actual si no hay otros', () => {
    const acabados = acabadosDisponibles(tableroConId(4), tableros);

    expect(acabados.map((o) => [o.acabado.nombre, o.tableroId])).toEqual([['Blanco', 4]]);
  });
});
