import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

import { AuthService } from '../../services/auth';
import { CarritoService } from '../../services/carrito';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-header',
  styleUrl: './header.css',
  templateUrl: './header.html',
})
export class Header {
  private readonly authService = inject(AuthService);
  private readonly carritoService = inject(CarritoService);

  protected readonly usuario = this.authService.usuario;
  protected readonly lineas = this.carritoService.lineas;

  protected readonly enlaces = [
    { ruta: '/', texto: 'Inicio' },
    { ruta: '/productos', texto: 'Catálogo de tableros' },
    { ruta: '/planificador', texto: 'Planificador de cortes' },
  ];

  protected puedeComprar(): boolean {
    const usuario = this.usuario();
    return !usuario || usuario.rol.nombre === 'USUARIO';
  }

  protected rutaArea(): string {
    const usuario = this.usuario();
    if (usuario && usuario.rol.nombre !== 'USUARIO') {
      return '/admin';
    }
    return '/pedidos';
  }

  protected textoArea(): string {
    const usuario = this.usuario();
    if (usuario && usuario.rol.nombre === 'ADMIN') {
      return 'Administración';
    }
    if (usuario && usuario.rol.nombre === 'PRODUCCION') {
      return 'Pantalla de taller';
    }
    return 'Área cliente';
  }
}
