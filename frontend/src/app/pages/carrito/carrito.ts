import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { COSTE_CORTE, IVA } from '../../models/pedido';
import { Direccion } from '../../models/usuario';
import { CarritoService } from '../../services/carrito';
import { UsuariosService } from '../../services/usuarios';

@Component({
  imports: [RouterLink],
  selector: 'app-carrito',
  styleUrl: './carrito.css',
  templateUrl: './carrito.html',
})
export class Carrito implements OnInit {
  private readonly carritoService = inject(CarritoService);
  private readonly usuariosService = inject(UsuariosService);

  protected readonly lineas = this.carritoService.lineas;
  protected readonly comentario = signal('');

  protected readonly direccionesEnvio = signal<Direccion[]>([]);
  protected readonly direccionesFacturacion = signal<Direccion[]>([]);
  protected readonly direccionEnvioId = signal<number | null>(null);
  protected readonly direccionFacturacionId = signal<number | null>(null);

  protected readonly totalMaterial = computed(() =>
    this.lineas().reduce((total, linea) => total + linea.precioEstimado, 0),
  );

  // Cada proyecto se convierte en un pedido, y la API cobra el corte una vez por pedido.
  protected readonly costeCorte = computed(() => COSTE_CORTE * this.lineas().length);

  protected readonly costeCortePorProyecto = COSTE_CORTE;

  protected readonly baseImponible = computed(() => this.totalMaterial() + this.costeCorte());

  protected readonly importeIva = computed(
    () => Math.round(this.baseImponible() * IVA * 100) / 100,
  );

  protected readonly total = computed(() => this.baseImponible() + this.importeIva());

  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });

  ngOnInit(): void {
    this.usuariosService.obtenerMisDirecciones().subscribe((direcciones) => {
      const envio: Direccion[] = [];
      const facturacion: Direccion[] = [];
      for (const direccion of direcciones) {
        if (direccion.tipo === 'envio') {
          envio.push(direccion);
        } else {
          facturacion.push(direccion);
        }
      }
      this.direccionesEnvio.set(envio);
      this.direccionesFacturacion.set(facturacion);

      if (envio.length > 0) {
        this.direccionEnvioId.set(envio[0].id);
      }
      if (facturacion.length > 0) {
        this.direccionFacturacionId.set(facturacion[0].id);
      }
    });
  }

  protected textoDireccion(direccion: Direccion): string {
    return (
      direccion.direccion +
      ', ' +
      direccion.cp +
      ' ' +
      direccion.municipio +
      ' (' +
      direccion.provincia +
      ')'
    );
  }

  protected quitar(proyectoId: number): void {
    this.carritoService.quitar(proyectoId);
  }
}
