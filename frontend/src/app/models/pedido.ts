import { Formato, OpcionesCatalogo, TableroCompleto } from './catalogo';
import {
  MaterialCompleto,
  Optimizacion,
  TableroProyecto,
  TableroProyectoRequest,
  UnidadTableroOptimizacion,
} from './planificador';
import { Persona } from './usuario';

// Estados de PEDIDOS.estado en la BBDD revisada.
export type EstadoPedido =
  | 'pendiente'
  | 'aceptado'
  | 'en_produccion'
  | 'finalizado'
  | 'entregado'
  | 'cancelado'
  | 'rechazado';

export const NOMBRES_ESTADO: Record<EstadoPedido, string> = {
  pendiente: 'Pendiente',
  aceptado: 'Aceptado',
  en_produccion: 'En curso',
  finalizado: 'Finalizado',
  entregado: 'Entregado',
  cancelado: 'Cancelado',
  rechazado: 'Rechazado',
};

export const COSTE_CORTE = 10;
export const PORCENTAJE_IVA = 21;
export const PLAZO_MODIFICACION_HORAS = 2;

export interface Proyecto {
  id: number;
  usuarioId: number;
  nombre: string;
  descripcion: string;
  // borrador, optimizado o pedido.
  estado: string;
  fechaCreacion: string;
  fechaModificacion: string;
  tableros: TableroProyecto[];
}

// Lo que pide POST /api/proyectos (ProyectoRequestDTO).
export interface ProyectoRequest {
  nombre: string;
  descripcion: string;
  tableros: TableroProyectoRequest[];
}

// Una fila de PEDIDO_ESTADOS: cada cambio de estado queda en el historial.
export interface PedidoEstado {
  id: number;
  estado: EstadoPedido;
  comentario: string;
  // Usuario que hizo el cambio.
  usuarioId: number | null;
  fechaEstado: string;
}

// Una optimización comprada en el pedido.
export interface LineaPedido {
  id: number;
  optimizacionId: number;
  importe: number;
}

// Lo que pide POST /api/pedidos (PedidoRequestDTO): un proyecto y la propuesta elegida de cada
// uno de sus tableros. La persona sale del token.
export interface PedidoRequest {
  proyectoId: number;
  direccionEnvioId: number;
  direccionFacturacionId: number;
  optimizacionesIds: number[];
}

// El backend devuelve el pedido solo con los id de su cliente, su proyecto, sus direcciones
// y sus optimizaciones.
export interface Pedido {
  id: number;
  personaId: number;
  proyectoId: number;
  direccionEnvioId: number;
  direccionFacturacionId: number;
  estado: EstadoPedido;
  costeCorte: number;
  baseImponible: number;
  descuento: number;
  importeIva: number;
  importeFinal: number;
  fechaPedido: string;
  fechaActualizacion: string;
  lineas: LineaPedido[];
  historialEstados: PedidoEstado[];
}

// El pedido con su cliente, su proyecto y sus planos de corte ya reunidos para mostrarlo.
export interface PedidoCompleto extends Pedido {
  persona: Persona;
  proyecto: Proyecto;
  materiales: MaterialPedido[];
}

// Un material del proyecto con los tableros físicos de la optimización que se compró.
export interface MaterialPedido extends MaterialCompleto {
  planos: PlanoTablero[];
}

export interface PlanoTablero {
  formato: Formato;
  unidad: UnidadTableroOptimizacion;
  // Tableros de ese formato que lleva el material.
  cantidad: number;
}

// Lo que el backend devuelve en peticiones aparte.
export interface DatosPedido {
  personas: Persona[];
  proyectos: Proyecto[];
  optimizaciones: Optimizacion[];
  tableros: TableroCompleto[];
  opciones: OpcionesCatalogo;
}

export function completarPedido(pedido: Pedido, datos: DatosPedido): PedidoCompleto {
  const proyecto = buscar(datos.proyectos, pedido.proyectoId);
  const compradas = pedido.lineas.map((linea) =>
    datos.optimizaciones.find((o) => o.id === linea.optimizacionId),
  );
  return {
    ...pedido,
    persona: buscar(datos.personas, pedido.personaId),
    proyecto,
    materiales: proyecto.tableros.map((material) => ({
      ...completarMaterial(material, datos.opciones),
      planos: compradas
        .filter((o) => o?.tableroProyectoId === material.id)
        .flatMap((o) => o?.detalles ?? [])
        .flatMap((detalle) =>
          detalle.unidades.map((unidad) => ({
            formato: buscar(datos.tableros, detalle.tableroId).formato,
            unidad,
            cantidad: detalle.cantidad,
          })),
        ),
    })),
  };
}

export function completarMaterial(
  material: TableroProyecto,
  opciones: OpcionesCatalogo,
): MaterialCompleto {
  return {
    ...material,
    tipoTablero: buscar(opciones.tipos, material.tipoTableroId),
    acabado: buscar(opciones.acabados, material.acabadoId),
    grosor: buscar(opciones.grosores, material.grosorId),
  };
}

export function nombreMaterial(material: TableroProyecto, opciones: OpcionesCatalogo): string {
  const completo = completarMaterial(material, opciones);
  return (
    completo.tipoTablero.nombre +
    ' ' +
    completo.acabado.nombre.toLowerCase() +
    ' ' +
    completo.grosor.espesorMm +
    ' mm'
  );
}

// Las claves ajenas de la base de datos garantizan que el id existe.
function buscar<T extends { id: number }>(lista: T[], id: number): T {
  return lista.find((item) => item.id === id)!;
}

// Número que ve el cliente, por ejemplo #0007.
export function numeroPedido(pedido: Pedido): string {
  return `#${String(pedido.id).padStart(4, '0')}`;
}

// La API guarda las fechas en UTC pero las devuelve sin la zona (2026-12-17T05:52:04), y
// new Date() las tomaría como hora de España. Con la Z al final se leen bien.
export function fechaDeLaApi(texto: string): Date {
  if (texto.endsWith('Z')) {
    return new Date(texto);
  }
  return new Date(texto + 'Z');
}
