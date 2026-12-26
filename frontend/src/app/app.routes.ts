import { Routes } from '@angular/router';

import { clienteGuard, invitadoGuard, sesionGuard, tallerGuard } from './guards/auth';
import { Admin } from './pages/admin/admin';
import { Carrito } from './pages/carrito/carrito';
import { Inicio } from './pages/inicio/inicio';
import { Login } from './pages/login/login';
import { NoEncontrada } from './pages/no-encontrada/no-encontrada';
import { PedidoDetalle } from './pages/pedido-detalle/pedido-detalle';
import { Pedidos } from './pages/pedidos/pedidos';
import { Planificador } from './pages/planificador/planificador';
import { ProductoDetalle } from './pages/producto-detalle/producto-detalle';
import { Productos } from './pages/productos/productos';
import { Recuperar } from './pages/recuperar/recuperar';

export const routes: Routes = [
  { path: '', component: Inicio, title: '3Vetas' },
  { path: 'index', redirectTo: '', pathMatch: 'full' },
  { path: 'productos', component: Productos, title: 'Catálogo · 3Vetas' },
  { path: 'productos/:id', component: ProductoDetalle, title: 'Tablero · 3Vetas' },
  {
    path: 'login',
    component: Login,
    title: 'Acceso · 3Vetas',
    canActivate: [invitadoGuard],
  },
  { path: 'registro', redirectTo: 'login' },
  {
    path: 'recuperar-contrasena',
    component: Recuperar,
    title: 'Recuperar contraseña · 3Vetas',
  },
  { path: 'planificador', component: Planificador, title: 'Planificador · 3Vetas' },
  {
    path: 'carrito',
    component: Carrito,
    title: 'Carrito · 3Vetas',
    canActivate: [clienteGuard],
  },
  {
    path: 'pedidos',
    component: Pedidos,
    title: 'Mis pedidos · 3Vetas',
    canActivate: [clienteGuard],
  },
  {
    path: 'pedido/:id',
    component: PedidoDetalle,
    title: 'Pedido · 3Vetas',
    canActivate: [sesionGuard],
  },
  {
    path: 'admin',
    component: Admin,
    title: 'Administración · 3Vetas',
    canActivate: [tallerGuard],
  },
  { path: '**', component: NoEncontrada, title: 'Página no encontrada · 3Vetas' },
];
