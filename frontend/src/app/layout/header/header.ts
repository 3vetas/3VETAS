import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { AuthService } from '../../services/auth';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-header',
  styleUrl: './header.css',
  templateUrl: './header.html',
})
export class Header {
  private readonly authService = inject(AuthService);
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

  private salir(): void {
    this.authService.usuario.set(null);
    this.router.navigateByUrl('/');
  }
}
