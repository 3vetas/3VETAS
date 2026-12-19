import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { MisDirecciones } from '../../components/mis-direcciones/mis-direcciones';
import {
  fechaDeLaApi,
  NOMBRES_ESTADO,
  numeroPedido,
  Pedido,
  Proyecto,
} from '../../models/pedido';
import { PedidosService } from '../../services/pedidos';
import { ProyectosService } from '../../services/proyectos';

@Component({
  imports: [MisDirecciones, RouterLink],
  selector: 'app-pedidos',
  styleUrl: './pedidos.css',
  templateUrl: './pedidos.html',
})
export class Pedidos implements OnInit {
  private readonly pedidosService = inject(PedidosService);
  private readonly proyectosService = inject(ProyectosService);

  protected readonly pedidos = signal<Pedido[]>([]);
  protected readonly proyectos = signal<Proyecto[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');

  protected readonly nombresEstado = NOMBRES_ESTADO;
  protected readonly numeroPedido = numeroPedido;
  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });
  private readonly formatoFecha = new Intl.DateTimeFormat('es-ES', { dateStyle: 'short' });

  ngOnInit(): void {
    this.pedidosService.obtenerMisPedidos().subscribe({
      next: (respuesta) => {
        const pedidos = respuesta.data;
        // Del más reciente al más antiguo.
        pedidos.sort((a, b) => b.fechaPedido.localeCompare(a.fechaPedido));
        this.pedidos.set(pedidos);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se han podido cargar tus pedidos. Inténtalo más tarde.');
        this.cargando.set(false);
      },
    });

    // El pedido solo trae el id del proyecto, y el nombre sale de aquí.
    this.proyectosService.obtenerMisProyectos().subscribe({
      next: (respuesta) => {
        this.proyectos.set(respuesta.data);
      },
      error: () => {
        this.proyectos.set([]);
      },
    });
  }

  protected nombreProyecto(proyectoId: number): string {
    const proyectos = this.proyectos();
    for (const proyecto of proyectos) {
      if (proyecto.id === proyectoId) {
        return proyecto.nombre;
      }
    }
    return 'Proyecto ' + proyectoId;
  }

  protected fecha(iso: string): string {
    return this.formatoFecha.format(fechaDeLaApi(iso));
  }
}
