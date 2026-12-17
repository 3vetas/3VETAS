import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { PlanoCorte } from '../../components/plano-corte/plano-corte';
import {
  completarPedido,
  NOMBRES_ESTADO,
  numeroPedido,
  PedidoCompleto,
  PLAZO_MODIFICACION_HORAS,
} from '../../models/pedido';
import { Optimizacion } from '../../models/planificador';
import { AuthService } from '../../services/auth';
import { Catalogo } from '../../services/catalogo';
import { OptimizacionesService } from '../../services/optimizaciones';
import { PedidosService } from '../../services/pedidos';
import { ProyectosService } from '../../services/proyectos';
import { NoEncontrada } from '../no-encontrada/no-encontrada';

@Component({
  imports: [NoEncontrada, PlanoCorte, RouterLink],
  selector: 'app-pedido-detalle',
  styleUrl: './pedido-detalle.css',
  templateUrl: './pedido-detalle.html',
})
export class PedidoDetalle implements OnInit {
  private readonly pedidosService = inject(PedidosService);
  private readonly proyectosService = inject(ProyectosService);
  private readonly optimizacionesService = inject(OptimizacionesService);
  private readonly catalogo = inject(Catalogo);
  private readonly authService = inject(AuthService);

  // El :id de la ruta.
  readonly id = input.required<string>();

  // Se queda vacío si no existe ningún pedido con ese id.
  protected readonly pedido = signal<PedidoCompleto | undefined>(undefined);
  protected readonly cargando = signal(true);

  // El pedido solo trae ids, así que también hay que pedir su proyecto, las optimizaciones que
  // se compraron y el catálogo. El cliente es el usuario con la sesión iniciada.
  async ngOnInit(): Promise<void> {
    const usuario = this.authService.usuario();
    if (!usuario) {
      this.cargando.set(false);
      return;
    }

    try {
      const respuestaPedido = await firstValueFrom(
        this.pedidosService.obtenerPedido(Number(this.id())),
      );
      const pedido = respuestaPedido.data;

      const respuestaProyecto = await firstValueFrom(
        this.proyectosService.obtenerProyecto(pedido.proyectoId),
      );

      const optimizaciones: Optimizacion[] = [];
      for (const linea of pedido.lineas) {
        const respuesta = await firstValueFrom(
          this.optimizacionesService.obtener(linea.optimizacionId),
        );
        optimizaciones.push(respuesta.data);
      }

      const tableros = await firstValueFrom(this.catalogo.obtenerTableros());

      const completo = completarPedido(pedido, {
        personas: [usuario.persona],
        proyectos: [respuestaProyecto.data],
        optimizaciones: optimizaciones,
        tableros: tableros,
      });
      this.pedido.set(completo);
    } catch {
      this.pedido.set(undefined);
    }
    this.cargando.set(false);
  }

  // Cada material del proyecto con los tableros de la optimización que compró el cliente.
  protected readonly materiales = computed(() => this.pedido()?.materiales ?? []);

  protected readonly totalPiezas = computed(() =>
    this.materiales()
      .flatMap((m) => m.piezas)
      .reduce((total, p) => total + p.cantidad, 0),
  );
  protected readonly totalTableros = computed(() =>
    this.materiales().reduce((total, m) => total + m.planos.length, 0),
  );

  // Comentario del último cambio de estado, por ejemplo el motivo de un rechazo.
  protected readonly motivo = computed(
    () => this.pedido()?.historialEstados.at(-1)?.comentario ?? '',
  );

  protected readonly nombresEstado = NOMBRES_ESTADO;
  protected readonly numeroPedido = numeroPedido;
  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });
  private readonly formatoFecha = new Intl.DateTimeFormat('es-ES', {
    dateStyle: 'short',
    timeStyle: 'short',
  });
  private readonly formatoHora = new Intl.DateTimeFormat('es-ES', { timeStyle: 'short' });

  protected fecha(iso: string): string {
    return this.formatoFecha.format(new Date(iso));
  }

  protected fechaLimite(pedido: PedidoCompleto): Date {
    const fechaPedido = new Date(pedido.fechaPedido);
    return new Date(fechaPedido.getTime() + PLAZO_MODIFICACION_HORAS * 60 * 60 * 1000);
  }

  protected horaLimite(pedido: PedidoCompleto): string {
    return this.formatoHora.format(this.fechaLimite(pedido));
  }

  protected sePuedeCancelar(pedido: PedidoCompleto): boolean {
    if (pedido.estado !== 'pendiente' && pedido.estado !== 'aceptado') {
      return false;
    }
    return new Date() < this.fechaLimite(pedido);
  }

  protected cancelar(): void {
    const pedido = this.pedido();
    if (!pedido) {
      return;
    }
    this.pedidosService.cancelarPedido(pedido.id).subscribe((cancelado) => {
      if (cancelado) {
        this.pedido.set(cancelado);
      }
    });
  }

  protected imprimir(): void {
    window.print();
  }
}
