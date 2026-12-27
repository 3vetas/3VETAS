import { TableroCompleto } from '../models/catalogo';

interface ImagenTablero {
  tipo: string;
  acabado: string;
  ruta: string;
}

const IMAGENES: ImagenTablero[] = [
  { tipo: 'Melamina', acabado: 'Blanco', ruta: '/images/materiales/melamina.jpg' },
  { tipo: 'Melamina', acabado: 'Roble natural', ruta: '/images/materiales/melamina-roble.jpg' },
  { tipo: 'MDF', acabado: 'Crudo', ruta: '/images/materiales/mdf.jpg' },
  { tipo: 'Contrachapado', acabado: 'Abedul', ruta: '/images/materiales/contrachapado.jpg' },
];

export function imagenDelTablero(tablero: TableroCompleto): string | null {
  for (const imagen of IMAGENES) {
    if (imagen.tipo === tablero.tipoTablero.nombre && imagen.acabado === tablero.acabado.nombre) {
      return imagen.ruta;
    }
  }
  return null;
}
