import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

import { AuthService } from '../../services/auth';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-footer',
  styleUrl: './footer.css',
  templateUrl: './footer.html',
})
export class Footer {
  protected readonly usuario = inject(AuthService).usuario;

  protected puedeComprar(): boolean {
    const usuario = this.usuario();
    return !usuario || usuario.rol.nombre === 'USUARIO';
  }
}
