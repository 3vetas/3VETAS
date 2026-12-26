// El carrito se guarda en el navegador: la base de datos no tiene tabla de carrito.
// Cada línea es un proyecto guardado en la API y al enviar la solicitud se convierte en un pedido
// (POST /api/pedidos), con la propuesta elegida de cada uno de sus tableros.
export interface LineaCarrito {
  proyectoId: number;
  nombre: string;
  // «Melamina · Blanco · 16 mm», uno por tablero del proyecto.
  materiales: string[];
  detalle?: TableroCarrito[];
  piezas: number;
  tableros: number;
  optimizacionesIds: number[];
  precioEstimado: number;
}

export interface TableroCarrito {
  nombre: string;
  formato: string;
  tableros: number;
  piezas: number;
  eficiencia: number;
  superficieUtilizada: number;
  superficieDesperdiciada: number;
  precio: number;
  listaPiezas: string[];
}
