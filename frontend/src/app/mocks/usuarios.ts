import { Rol, Usuario } from '../models/usuario';
import { CLIENTE } from './pedidos';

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
