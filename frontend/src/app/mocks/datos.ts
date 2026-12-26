import { ComponentFixture } from '@angular/core/testing';

import { ApiResponse } from '../models/api';
import { LineaCarrito } from '../models/carrito';
import {
  Acabado,
  Formato,
  Grosor,
  OpcionesCatalogo,
  TableroCompleto,
  TipoTablero,
} from '../models/catalogo';
import { Pedido, Proyecto } from '../models/pedido';
import { Optimizacion } from '../models/planificador';
import { Direccion, Usuario } from '../models/usuario';

export const melamina: TipoTablero = {
  id: 1,
  nombre: 'Melamina',
  descripcion: 'Tablero con melamina',
  imagen: null,
};

export const mdf: TipoTablero = {
  id: 2,
  nombre: 'MDF',
  descripcion: 'Tablero de fibras',
  imagen: null,
};

export const blanco: Acabado = {
  id: 1,
  familia: 'Unicolor',
  nombre: 'Blanco',
  colorBase: '#f4f4f2',
  textura: 'Lisa',
  fabricante: 'Genérico',
  codFabricante: 'U-100',
};

export const roble: Acabado = {
  id: 2,
  familia: 'Madera',
  nombre: 'Roble natural',
  colorBase: '#c8a27a',
  textura: 'Poro',
  fabricante: 'Genérico',
  codFabricante: 'M-210',
};

export const crudo: Acabado = {
  id: 3,
  familia: 'Sin acabado',
  nombre: 'Crudo',
  colorBase: '#b89b74',
  textura: 'Lisa',
  fabricante: 'Genérico',
  codFabricante: 'S-000',
};

export const formatoPequeno: Formato = { id: 1, anchoMm: 2440, altoMm: 1220 };
export const formatoGrande: Formato = { id: 3, anchoMm: 2800, altoMm: 2070 };

export const grosor16: Grosor = { id: 2, espesorMm: 16 };
export const grosor19: Grosor = { id: 4, espesorMm: 19 };

export const opciones: OpcionesCatalogo = {
  tipos: [melamina, mdf],
  acabados: [blanco, roble, crudo],
  formatos: [formatoPequeno, formatoGrande],
  grosores: [grosor16, grosor19],
};

export const tableroBlanco: TableroCompleto = {
  id: 1,
  tipoTableroId: 1,
  acabadoId: 1,
  formatoId: 1,
  grosorId: 2,
  referencia: 'MEL-U-100-16-2440',
  descripcion: 'Melamina blanco 16 mm',
  precioTablero: 35,
  stockActual: 3,
  activo: true,
  tipoTablero: melamina,
  acabado: blanco,
  formato: formatoPequeno,
  grosor: grosor16,
};

export const tableroBlancoGrande: TableroCompleto = {
  id: 3,
  tipoTableroId: 1,
  acabadoId: 1,
  formatoId: 3,
  grosorId: 2,
  referencia: 'MEL-U-100-16-2800',
  descripcion: 'Melamina blanco 16 mm',
  precioTablero: 70,
  stockActual: 10,
  activo: true,
  tipoTablero: melamina,
  acabado: blanco,
  formato: formatoGrande,
  grosor: grosor16,
};

export const tableroBlanco19: TableroCompleto = {
  id: 4,
  tipoTableroId: 1,
  acabadoId: 1,
  formatoId: 1,
  grosorId: 4,
  referencia: 'MEL-U-100-19-2440',
  descripcion: 'Melamina blanco 19 mm',
  precioTablero: 39,
  stockActual: 25,
  activo: true,
  tipoTablero: melamina,
  acabado: blanco,
  formato: formatoPequeno,
  grosor: grosor19,
};

export const tableroRoble: TableroCompleto = {
  id: 6,
  tipoTableroId: 1,
  acabadoId: 2,
  formatoId: 1,
  grosorId: 2,
  referencia: 'MEL-M-210-16-2440',
  descripcion: 'Melamina roble natural 16 mm',
  precioTablero: 42,
  stockActual: 0,
  activo: true,
  tipoTablero: melamina,
  acabado: roble,
  formato: formatoPequeno,
  grosor: grosor16,
};

export const tableroMdf: TableroCompleto = {
  id: 9,
  tipoTableroId: 2,
  acabadoId: 3,
  formatoId: 1,
  grosorId: 4,
  referencia: 'MDF-S-000-19-2440',
  descripcion: 'MDF crudo 19 mm',
  precioTablero: 34,
  stockActual: 18,
  activo: true,
  tipoTablero: mdf,
  acabado: crudo,
  formato: formatoPequeno,
  grosor: grosor19,
};

export const tableroInactivo: TableroCompleto = {
  id: 10,
  tipoTableroId: 2,
  acabadoId: 3,
  formatoId: 1,
  grosorId: 2,
  referencia: 'MDF-S-000-16-2440',
  descripcion: 'MDF crudo 16 mm',
  precioTablero: 20,
  stockActual: 5,
  activo: false,
  tipoTablero: mdf,
  acabado: crudo,
  formato: formatoPequeno,
  grosor: grosor16,
};

export const tableros: TableroCompleto[] = [
  tableroBlanco,
  tableroBlancoGrande,
  tableroBlanco19,
  tableroRoble,
  tableroMdf,
  tableroInactivo,
];

export const cliente: Usuario = {
  id: 1,
  email: 'ana@example.com',
  rol: { id: 1, nombre: 'USUARIO' },
  activo: true,
  persona: {
    id: 1,
    nombre: 'Ana',
    apellidos: 'Martínez',
    telefono: '600123456',
    dni: '12345678Z',
  },
};

export const operario: Usuario = {
  id: 3,
  email: 'iratxe@example.com',
  rol: { id: 2, nombre: 'PRODUCCION' },
  activo: true,
  persona: { id: 3, nombre: 'Iratxe', apellidos: 'Gómez', telefono: '', dni: '' },
};

export const administrador: Usuario = {
  id: 4,
  email: 'jon@example.com',
  rol: { id: 3, nombre: 'ADMIN' },
  activo: true,
  persona: { id: 4, nombre: 'Jon', apellidos: 'Arrieta', telefono: '', dni: '' },
};

export const direccionEnvio: Direccion = {
  id: 31,
  tipo: 'envio',
  direccion: 'Calle Mayor 12',
  cp: '48001',
  municipio: 'Bilbao',
  provincia: 'Bizkaia',
  pais: 'España',
};

export const direccionFacturacion: Direccion = {
  id: 32,
  tipo: 'facturacion',
  direccion: 'Avenida de la Libertad 5',
  cp: '20004',
  municipio: 'Donostia',
  provincia: 'Gipuzkoa',
  pais: 'España',
};

export const proyecto: Proyecto = {
  id: 5,
  usuarioId: 1,
  nombre: 'Estantería',
  descripcion: 'Para el salón',
  estado: 'optimizado',
  fechaCreacion: '2026-12-01T10:00:00',
  fechaModificacion: '2026-12-01T10:00:00',
  tableros: [
    {
      id: 11,
      tipoTableroId: 1,
      acabadoId: 1,
      grosorId: 2,
      piezas: [
        {
          id: 101,
          descripcion: 'Balda',
          anchoMm: 800,
          altoMm: 500,
          cantidad: 2,
          rotacionPermitida: true,
        },
        {
          id: 102,
          descripcion: 'Costado',
          anchoMm: 600,
          altoMm: 300,
          cantidad: 1,
          rotacionPermitida: false,
        },
      ],
    },
  ],
};

export const optimizacion: Optimizacion = {
  id: 21,
  tableroProyectoId: 11,
  nombreOpcion: 'MEL-U-100-16-2440 - Recomendada',
  superficieUtilizada: 1000000,
  superficieDesperdiciada: 3000000,
  porcentajeAprovechamiento: 25,
  costeEstimado: 35,
  seleccionada: true,
  detalles: [
    {
      tableroId: 1,
      cantidad: 1,
      precio: 35,
      unidades: [
        {
          numeroTablero: 1,
          distribuciones: [
            {
              piezaId: 101,
              numeroUnidad: 1,
              ordenDibujo: 1,
              posicionXmm: 0,
              posicionYmm: 0,
              anchoFinalMm: 800,
              altoFinalMm: 500,
              rotada: false,
            },
          ],
        },
      ],
    },
  ],
};

export const pedido: Pedido = {
  id: 7,
  personaId: 1,
  proyectoId: 5,
  direccionEnvioId: 31,
  direccionFacturacionId: 32,
  estado: 'pendiente',
  costeCorte: 10,
  baseImponible: 45,
  descuento: 0,
  importeIva: 9.45,
  importeFinal: 54.45,
  fechaPedido: '2026-12-01T10:00:00',
  fechaActualizacion: '2026-12-01T10:00:00',
  lineas: [{ id: 1, optimizacionId: 21, importe: 35 }],
  historialEstados: [
    {
      id: 1,
      estado: 'pendiente',
      comentario: '',
      usuarioId: 1,
      fechaEstado: '2026-12-01T10:00:00',
    },
  ],
};

export const lineaCarrito: LineaCarrito = {
  proyectoId: 5,
  nombre: 'Estantería',
  materiales: ['Melamina · Blanco · 16 mm'],
  detalle: [
    {
      nombre: 'Melamina · Blanco · 16 mm',
      formato: '2440 × 1220 mm',
      tableros: 1,
      piezas: 3,
      eficiencia: 25,
      superficieUtilizada: 1000000,
      superficieDesperdiciada: 3000000,
      precio: 35,
      listaPiezas: ['2 uds: Balda 800 × 500 mm', '1 ud: Costado 600 × 300 mm'],
    },
  ],
  piezas: 3,
  tableros: 1,
  optimizacionesIds: [21],
  precioEstimado: 35,
};

export function respuesta<T>(data: T): ApiResponse<T> {
  return {
    metadata: { timestamp: '2026-12-01T10:00:00', status: 200, path: '/api' },
    message: 'Correcto',
    data: data,
  };
}

export async function esperar(fixture: ComponentFixture<unknown>): Promise<void> {
  fixture.detectChanges();
  await new Promise((resolve) => setTimeout(resolve));
  fixture.detectChanges();
}
