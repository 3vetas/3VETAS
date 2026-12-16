import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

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
  private readonly router = inject(Router);

  protected readonly usuario = this.authService.usuario;

  protected readonly enlaces = [
    { ruta: '/', texto: 'Inicio' },
    { ruta: '/productos', texto: 'Catálogo' },
    { ruta: '/planificador', texto: 'Planificador' },
    { ruta: '/carrito', texto: 'Carrito' },
    { ruta: '/pedidos', texto: 'Mis pedidos' },
  ];

  protected cerrarSesion(): void {
    this.authService.logout().subscribe({
      next: () => {
        this.salir();
      },
      error: () => {
        this.salir();
      },
    });
  }

  // El carrito y el planificador son de este usuario: si entra otro, no puede pedir sus proyectos.
  private salir(): void {
    this.authService.usuario.set(null);
    this.carritoService.vaciar();
    sessionStorage.removeItem('planificador');
    this.router.navigateByUrl('/');
  }
}
