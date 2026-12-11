import { TableroCompleto } from '../../models/catalogo';
import { Optimizacion, Pieza } from '../../models/planificador';
import { colocarPorFilas } from './colocacion';

export const MARGEN_RECOMENDADA = 0.1;

export interface FormatoDescartado {
  tablero: TableroCompleto;
  motivo: string;
}

export interface Propuesta {
  optimizacion: Optimizacion;
  etiquetas: string[];
}

export interface Opciones {
  // De la más barata a la más cara.
  optimizaciones: Optimizacion[];
  // La que eligió el cliente si sigue siendo posible; si no, la recomendada.
  elegida: Optimizacion | undefined;
  descartados: FormatoDescartado[];
  propuestas: Propuesta[];
}

// Coloca las piezas en cada tablero del material, es decir, en cada formato, y compara el resultado.
export function calcularOpciones(
  piezas: Pieza[],
  tableros: TableroCompleto[],
  opcionElegida: string | null,
): Opciones {
  const superficiePiezas = piezas.reduce(
    (total, p) => total + p.anchoMm * p.altoMm * p.cantidad,
    0,
  );
  const optimizaciones: Optimizacion[] = [];
  const descartados: FormatoDescartado[] = [];

  for (const tablero of tableros) {
    const colocacion = colocarPorFilas(piezas, tablero.formato);
    if (!colocacion.ok) {
      descartados.push({ tablero, motivo: colocacion.error });
      continue;
    }
    const cantidad = colocacion.unidades.length;
    if (tablero.stockActual < cantidad) {
      const motivo = tablero.stockActual === 0 ? 'Sin stock' : `Solo quedan ${tablero.stockActual}`;
      descartados.push({ tablero, motivo });
      continue;
    }
    const { anchoMm, altoMm } = tablero.formato;
    const superficieTableros = cantidad * anchoMm * altoMm;
    const precio = cantidad * tablero.precioTablero;
    optimizaciones.push({
      nombreOpcion: `${anchoMm} × ${altoMm}`,
      superficieUtilizada: superficiePiezas,
      superficieDesperdiciada: superficieTableros - superficiePiezas,
      porcentajeAprovechamiento: (superficiePiezas / superficieTableros) * 100,
      costeEstimado: precio,
      seleccionada: false,
      detalles: [{ tableroId: tablero.id, cantidad, precio, unidades: colocacion.unidades }],
    });
  }

  // La más barata y, si empatan, la que más aprovecha el tablero.
  optimizaciones.sort(
    (a, b) =>
      a.costeEstimado - b.costeEstimado ||
      b.porcentajeAprovechamiento - a.porcentajeAprovechamiento,
  );
  const propuestas: Propuesta[] = [];
  let recomendada: Optimizacion | undefined = undefined;

  if (optimizaciones.length > 0) {
    const economica = optimizaciones[0];

    let menosDesperdicio = optimizaciones[0];
    for (const opcion of optimizaciones) {
      if (opcion.porcentajeAprovechamiento > menosDesperdicio.porcentajeAprovechamiento) {
        menosDesperdicio = opcion;
      }
    }

    const precioMaximo = economica.costeEstimado * (1 + MARGEN_RECOMENDADA);
    recomendada = economica;
    for (const opcion of optimizaciones) {
      if (
        opcion.costeEstimado <= precioMaximo &&
        opcion.porcentajeAprovechamiento > recomendada.porcentajeAprovechamiento
      ) {
        recomendada = opcion;
      }
    }

    anadirPropuesta(propuestas, recomendada, 'Recomendada');
    anadirPropuesta(propuestas, economica, 'Más económica');
    anadirPropuesta(propuestas, menosDesperdicio, 'Menos desperdicio');
  }

  let elegida: Optimizacion | undefined = undefined;
  for (const propuesta of propuestas) {
    if (propuesta.optimizacion.nombreOpcion === opcionElegida) {
      elegida = propuesta.optimizacion;
    }
  }
  if (!elegida) {
    elegida = recomendada;
  }
  if (elegida) {
    elegida.seleccionada = true;
  }
  return { optimizaciones, elegida, descartados, propuestas };
}

function anadirPropuesta(propuestas: Propuesta[], optimizacion: Optimizacion, etiqueta: string) {
  for (const propuesta of propuestas) {
    if (propuesta.optimizacion === optimizacion) {
      propuesta.etiquetas.push(etiqueta);
      return;
    }
  }
  propuestas.push({ optimizacion: optimizacion, etiquetas: [etiqueta] });
}
