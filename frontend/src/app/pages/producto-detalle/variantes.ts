import { Acabado, Grosor, TableroCompleto } from '../../models/catalogo';

export interface OpcionGrosor {
  grosor: Grosor;
  tableroId: number;
}

export interface OpcionAcabado {
  acabado: Acabado;
  tableroId: number;
}

export function buscarTablero(
  tableros: TableroCompleto[],
  id: number,
): TableroCompleto | undefined {
  for (const tablero of tableros) {
    if (tablero.id === id && tablero.activo) {
      return tablero;
    }
  }
  return undefined;
}

export function formatosDelMaterial(
  actual: TableroCompleto,
  tableros: TableroCompleto[],
): TableroCompleto[] {
  const formatos: TableroCompleto[] = [];
  for (const tablero of tableros) {
    if (
      tablero.activo &&
      tablero.tipoTableroId === actual.tipoTableroId &&
      tablero.acabadoId === actual.acabadoId &&
      tablero.grosorId === actual.grosorId
    ) {
      formatos.push(tablero);
    }
  }
  return formatos;
}

export function grosoresDisponibles(
  actual: TableroCompleto,
  tableros: TableroCompleto[],
): OpcionGrosor[] {
  const opciones: OpcionGrosor[] = [];
  for (const tablero of tableros) {
    if (
      tablero.activo &&
      tablero.tipoTableroId === actual.tipoTableroId &&
      tablero.acabadoId === actual.acabadoId
    ) {
      let opcionDelGrosor: OpcionGrosor | undefined = undefined;
      for (const opcion of opciones) {
        if (opcion.grosor.id === tablero.grosorId) {
          opcionDelGrosor = opcion;
        }
      }

      if (opcionDelGrosor === undefined) {
        opciones.push({ grosor: tablero.grosor, tableroId: tablero.id });
      } else if (tablero.formatoId === actual.formatoId) {
        opcionDelGrosor.tableroId = tablero.id;
      }
    }
  }

  opciones.sort((a, b) => a.grosor.espesorMm - b.grosor.espesorMm);
  return opciones;
}

export function acabadosDisponibles(
  actual: TableroCompleto,
  tableros: TableroCompleto[],
): OpcionAcabado[] {
  const opciones: OpcionAcabado[] = [];
  for (const tablero of tableros) {
    if (
      tablero.activo &&
      tablero.tipoTableroId === actual.tipoTableroId &&
      tablero.grosorId === actual.grosorId
    ) {
      let opcionDelAcabado: OpcionAcabado | undefined = undefined;
      for (const opcion of opciones) {
        if (opcion.acabado.id === tablero.acabadoId) {
          opcionDelAcabado = opcion;
        }
      }

      if (opcionDelAcabado === undefined) {
        opciones.push({ acabado: tablero.acabado, tableroId: tablero.id });
      } else if (tablero.formatoId === actual.formatoId) {
        opcionDelAcabado.tableroId = tablero.id;
      }
    }
  }
  return opciones;
}
