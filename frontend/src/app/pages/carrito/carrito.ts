import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { COSTE_CORTE, IVA, numeroPedido } from '../../models/pedido';
import { Direccion } from '../../models/usuario';
import { CarritoService } from '../../services/carrito';
import { PedidosService } from '../../services/pedidos';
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
  private readonly pedidosService = inject(PedidosService);

  protected readonly lineas = this.carritoService.lineas;

  protected readonly enviando = signal(false);
  protected readonly errorEnvio = signal('');
  // Números de los pedidos creados en el último envío, por ejemplo «#0012».
  protected readonly pedidosCreados = signal<string[]>([]);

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

  protected puedeEnviar(): boolean {
    return (
      this.lineas().length > 0 &&
      this.direccionEnvioId() !== null &&
      this.direccionFacturacionId() !== null &&
      !this.enviando()
    );
  }

  // Un pedido por proyecto (la tabla PEDIDOS tiene un solo ID_proyecto). Cada proyecto enviado
  // sale del carrito; si uno falla, se para y los que quedan siguen en el carrito.
  protected async enviar(): Promise<void> {
    const direccionEnvioId = this.direccionEnvioId();
    const direccionFacturacionId = this.direccionFacturacionId();
    if (direccionEnvioId === null || direccionFacturacionId === null) {
      return;
    }

    this.enviando.set(true);
    this.errorEnvio.set('');
    this.pedidosCreados.set([]);

    const lineas = this.lineas();
    for (const linea of lineas) {
      try {
        const respuesta = await firstValueFrom(
          this.pedidosService.crear({
            proyectoId: linea.proyectoId,
            direccionEnvioId: direccionEnvioId,
            direccionFacturacionId: direccionFacturacionId,
            optimizacionesIds: linea.optimizacionesIds,
          }),
        );
        this.pedidosCreados.set([...this.pedidosCreados(), numeroPedido(respuesta.data)]);
        this.carritoService.quitar(linea.proyectoId);
      } catch (error) {
        this.errorEnvio.set(
          'No se ha podido enviar «' + linea.nombre + '»: ' + mensajeDeError(error),
        );
        break;
      }
    }

    this.enviando.set(false);
  }
}

function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.error && error.error.message) {
    return error.error.message;
  }
  return 'No se ha podido conectar con el servidor. Inténtalo más tarde.';
}
