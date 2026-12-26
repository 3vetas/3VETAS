import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { COSTE_CORTE, numeroPedido, PORCENTAJE_IVA } from '../../models/pedido';
import { Direccion } from '../../models/usuario';
import { CarritoService } from '../../services/carrito';
import { mensajeDeError } from '../../services/errores';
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

  protected readonly pasos = [
    'Carrito & verificación',
    'Entrega taller',
    'Facturación',
    'Solicitud',
  ];
  protected readonly textosBoton = [
    'Continuar a la entrega',
    'Continuar a facturación',
    'Revisar la solicitud',
  ];
  protected readonly paso = signal(1);

  protected readonly totalTableros = computed(() => {
    let total = 0;
    for (const linea of this.lineas()) {
      total = total + linea.tableros;
    }
    return total;
  });

  protected readonly totalMateriales = computed(() => {
    let total = 0;
    for (const linea of this.lineas()) {
      total = total + linea.materiales.length;
    }
    return total;
  });

  protected readonly eficienciaGlobal = computed(() => {
    let utilizada = 0;
    let total = 0;
    for (const linea of this.lineas()) {
      for (const tablero of linea.detalle ?? []) {
        utilizada = utilizada + tablero.superficieUtilizada;
        total = total + tablero.superficieUtilizada + tablero.superficieDesperdiciada;
      }
    }
    if (total === 0) {
      return 0;
    }
    return (utilizada / total) * 100;
  });

  protected readonly enviando = signal(false);
  protected readonly errorEnvio = signal('');
  // Números de los pedidos creados en el último envío, por ejemplo «#0012».
  protected readonly pedidosCreados = signal<string[]>([]);

  protected readonly errorDirecciones = signal(false);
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

  protected readonly importeIva = computed(() => {
    let centimos = 0;
    for (const linea of this.lineas()) {
      const base = Math.round((linea.precioEstimado + COSTE_CORTE) * 100);
      centimos = centimos + Math.round((base * PORCENTAJE_IVA) / 100);
    }
    return centimos / 100;
  });

  protected readonly total = computed(() => this.baseImponible() + this.importeIva());

  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });
  protected readonly decimales = new Intl.NumberFormat('es-ES', { maximumFractionDigits: 1 });

  ngOnInit(): void {
    this.usuariosService.obtenerMisDirecciones().subscribe({
      next: (direcciones) => {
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
      },
      error: () => {
        this.errorDirecciones.set(true);
      },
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

  protected textoDireccionElegida(direcciones: Direccion[], id: number | null): string {
    for (const direccion of direcciones) {
      if (direccion.id === id) {
        return this.textoDireccion(direccion);
      }
    }
    return '—';
  }

  protected irAPaso(numero: number): void {
    this.paso.set(numero);
  }

  protected puedeSeguir(): boolean {
    if (this.paso() === 1) {
      return this.lineas().length > 0;
    }
    if (this.paso() === 2) {
      return this.direccionEnvioId() !== null;
    }
    return this.direccionFacturacionId() !== null;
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
        this.carritoService.cerrarEnPlanificador(linea.proyectoId);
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
