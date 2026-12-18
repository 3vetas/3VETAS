// Los id y las fechas de estas tablas los asigna el backend.

export interface Rol {
  id: number;
  nombre: string;
}

// Los roles son fijos en la BBDD y la API no tiene un endpoint para pedirlos.
export const ROLES: Rol[] = [
  { id: 1, nombre: 'USUARIO' },
  { id: 2, nombre: 'PRODUCCION' },
  { id: 3, nombre: 'ADMIN' },
];

export const NOMBRES_ROL: Record<string, string> = {
  USUARIO: 'Cliente',
  PRODUCCION: 'Producción',
  ADMIN: 'Administración',
};

export interface Persona {
  id: number;
  nombre: string;
  apellidos: string;
  telefono: string;
  dni: string;
}

export interface RegistroRequest {
  email: string;
  password: string;
  persona: {
    nombre: string;
    apellidos: string;
    telefono: string | null;
    dni: string | null;
  };
}

export interface LoginResponse {
  requiereVerificacion: boolean;
}

export interface Direccion {
  id: number;
  tipo: 'envio' | 'facturacion';
  direccion: string;
  cp: string;
  municipio: string;
  provincia: string;
  pais: string;
}

export interface DireccionRequest {
  tipo: 'envio' | 'facturacion';
  direccion: string;
  cp: string;
  municipio: string;
  provincia: string;
  pais: string;
}

export interface Usuario {
  id: number;
  email: string;
  rol: Rol;
  activo: boolean;
  persona: Persona;
}
