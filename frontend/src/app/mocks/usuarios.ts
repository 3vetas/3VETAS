import { Direccion, Rol, Usuario } from '../models/usuario';
import { CLIENTE } from './pedidos';

export interface DireccionDePersona extends Direccion {
  personaId: number;
}

export const DIRECCIONES: DireccionDePersona[] = [
  {
    id: 11,
    personaId: 1,
    tipo: 'envio',
    direccion: 'Calle Mayor 12, 3.º B',
    cp: '48001',
    municipio: 'Bilbao',
    provincia: 'Bizkaia',
    pais: 'España',
  },
  {
    id: 12,
    personaId: 1,
    tipo: 'facturacion',
    direccion: 'Calle Mayor 12, 3.º B',
    cp: '48001',
    municipio: 'Bilbao',
    provincia: 'Bizkaia',
    pais: 'España',
  },
  {
    id: 21,
    personaId: 2,
    tipo: 'envio',
    direccion: 'Avenida de la Libertad 5, 1.º A',
    cp: '20004',
    municipio: 'Donostia',
    provincia: 'Gipuzkoa',
    pais: 'España',
  },
  {
    id: 22,
    personaId: 2,
    tipo: 'facturacion',
    direccion: 'Avenida de la Libertad 5, 1.º A',
    cp: '20004',
    municipio: 'Donostia',
    provincia: 'Gipuzkoa',
    pais: 'España',
  },
];

const cliente: Rol = { id: 1, nombre: 'USUARIO' };
const produccion: Rol = { id: 2, nombre: 'PRODUCCION' };
const administracion: Rol = { id: 3, nombre: 'ADMIN' };

export const ROLES: Rol[] = [cliente, produccion, administracion];

export const USUARIOS: Usuario[] = [
  { id: 1, email: 'ana.martinez@example.com', rol: cliente, activo: true, persona: CLIENTE },
  {
    id: 2,
    email: 'mikel.etxeberria@example.com',
    rol: cliente,
    activo: true,
    persona: {
      id: 2,
      nombre: 'Mikel',
      apellidos: 'Etxeberria Ruiz',
      telefono: '611 987 654',
      dni: '',
    },
  },
  {
    id: 3,
    email: 'iratxe.taller@example.com',
    rol: produccion,
    activo: true,
    persona: { id: 3, nombre: 'Iratxe', apellidos: 'Gómez Sanz', telefono: '', dni: '' },
  },
  {
    id: 4,
    email: 'jon.admin@example.com',
    rol: administracion,
    activo: true,
    persona: { id: 4, nombre: 'Jon', apellidos: 'Arrieta Olano', telefono: '', dni: '' },
  },
  {
    id: 5,
    email: 'pedro.antiguo@example.com',
    rol: cliente,
    activo: false,
    persona: { id: 5, nombre: 'Pedro', apellidos: 'Sáez Vidal', telefono: '', dni: '' },
  },
];
