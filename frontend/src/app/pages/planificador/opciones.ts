import { TableroCompleto } from '../../models/catalogo';
import { Optimizacion, Pieza } from '../../models/planificador';
import { colocarPorFilas } from './colocacion';

export const MAX_PROPUESTAS = 3;

export interface FormatoDescartado {
  tablero: TableroCompleto;
  motivo: string;
}

export interface Propuesta {
  optimizacion: Optimizacion;
  etiquetas: string[];
}

export interface Opciones {
  // De la que más aprovecha el tablero a la que menos.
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

  // La que más aprovecha el tablero y, si empatan, la más barata.
  optimizaciones.sort(
    (a, b) =>
      b.porcentajeAprovechamiento - a.porcentajeAprovechamiento ||
      a.costeEstimado - b.costeEstimado,
  );
  const propuestas: Propuesta[] = [];
  let recomendada: Optimizacion | undefined = undefined;

  if (optimizaciones.length > 0) {
    recomendada = optimizaciones[0];

    let economica = optimizaciones[0];
    for (const opcion of optimizaciones) {
      if (opcion.costeEstimado < economica.costeEstimado) {
        economica = opcion;
      }
    }

    const elegidas: Optimizacion[] = [recomendada];
    if (economica !== recomendada) {
      elegidas.push(economica);
    }
    for (const opcion of optimizaciones) {
      if (elegidas.length < MAX_PROPUESTAS && !elegidas.includes(opcion)) {
        elegidas.push(opcion);
      }
    }

    for (const opcion of optimizaciones) {
      if (!elegidas.includes(opcion)) {
        continue;
      }
      const etiquetas: string[] = [];
      if (opcion === recomendada) {
        etiquetas.push('Recomendada');
        etiquetas.push('Mayor aprovechamiento');
      }
      if (opcion === economica) {
        etiquetas.push('Más económica');
      }
      if (etiquetas.length === 0) {
        etiquetas.push('Alternativa adicional');
      }
      propuestas.push({ optimizacion: opcion, etiquetas: etiquetas });
    }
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
