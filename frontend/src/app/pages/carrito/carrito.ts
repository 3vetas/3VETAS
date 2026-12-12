import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { LineaCarrito } from '../../models/carrito';
import { COSTE_CORTE, IVA } from '../../models/pedido';
import { CarritoService } from '../../services/carrito';

@Component({
  imports: [RouterLink],
  selector: 'app-carrito',
  styleUrl: './carrito.css',
  templateUrl: './carrito.html',
})
export class Carrito implements OnInit {
  private readonly carritoService = inject(CarritoService);

  protected readonly lineas = signal<LineaCarrito[]>([]);
  protected readonly comentario = signal('');

  protected readonly totalMaterial = computed(() =>
    this.lineas().reduce((total, linea) => total + linea.precioEstimado, 0),
  );

  protected readonly costeCorte = computed(() => {
    if (this.lineas().length === 0) {
      return 0;
    }
    return COSTE_CORTE;
  });

  protected readonly baseImponible = computed(() => this.totalMaterial() + this.costeCorte());

  protected readonly importeIva = computed(
    () => Math.round(this.baseImponible() * IVA * 100) / 100,
  );

  protected readonly total = computed(() => this.baseImponible() + this.importeIva());

  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });

  ngOnInit(): void {
    this.carritoService.obtenerLineas().subscribe((lineas) => {
      this.lineas.set(lineas);
    });
  }

  protected quitar(indice: number): void {
    this.lineas.update((lineas) => lineas.filter((_, i) => i !== indice));
  }
}
