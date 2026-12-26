import { Component, computed, inject, input, linkedSignal, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { TableroCompleto } from '../../models/catalogo';
import { Optimizacion } from '../../models/planificador';
import { AuthService } from '../../services/auth';
import { CarritoService } from '../../services/carrito';
import { Catalogo } from '../../services/catalogo';
import { mensajeDeError } from '../../services/errores';
import { imagenDelTablero } from '../../services/imagenes';
import { OptimizacionesService } from '../../services/optimizaciones';
import { ProyectosService } from '../../services/proyectos';
import { NoEncontrada } from '../no-encontrada/no-encontrada';
import {
  acabadosDisponibles,
  buscarTablero,
  formatosDelMaterial,
  grosoresDisponibles,
} from './variantes';

@Component({
  imports: [NoEncontrada, RouterLink],
  selector: 'app-producto-detalle',
  styleUrl: './producto-detalle.css',
  templateUrl: './producto-detalle.html',
})
export class ProductoDetalle {
  readonly id = input.required<string>();

  private readonly catalogo = inject(Catalogo);
  private readonly proyectosService = inject(ProyectosService);
  private readonly optimizacionesService = inject(OptimizacionesService);
  private readonly carritoService = inject(CarritoService);
  private readonly router = inject(Router);
  protected readonly usuario = inject(AuthService).usuario;

  protected readonly vista = signal<'general' | 'canto' | 'cara' | 'color'>('general');
  protected readonly cantidad = linkedSignal({ source: this.id, computation: () => 1 });
  protected readonly comprando = signal(false);
  protected readonly errorCompra = signal('');
  private readonly tablerosCargados = toSignal(this.catalogo.obtenerTableros());
  protected readonly cargando = computed(() => this.tablerosCargados() === undefined);
  protected readonly sinSesion = this.catalogo.sinSesion;
  protected readonly errorCarga = this.catalogo.errorCarga;

  private readonly tableros = computed(() => {
    const tableros = this.tablerosCargados();
    if (tableros === undefined) {
      return [];
    }
    return tableros;
  });

  protected readonly tablero = computed(() => buscarTablero(this.tableros(), Number(this.id())));

  protected readonly formatos = computed(() => {
    const tablero = this.tablero();
    if (tablero === undefined) {
      return [];
    }
    return formatosDelMaterial(tablero, this.tableros());
  });

  protected readonly grosores = computed(() => {
    const tablero = this.tablero();
    if (tablero === undefined) {
      return [];
    }
    return grosoresDisponibles(tablero, this.tableros());
  });

  protected readonly acabados = computed(() => {
    const tablero = this.tablero();
    if (tablero === undefined) {
      return [];
    }
    return acabadosDisponibles(tablero, this.tableros());
  });

  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });
  private readonly metros = new Intl.NumberFormat('es-ES', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });

  protected imagen(tablero: TableroCompleto): string | null {
    return imagenDelTablero(tablero);
  }

  protected nombreMaterial(tablero: TableroCompleto): string {
    return (
      tablero.tipoTablero.nombre +
      ' · ' +
      tablero.acabado.nombre +
      ' · ' +
      tablero.grosor.espesorMm +
      ' mm'
    );
  }

  protected titulo(tablero: TableroCompleto): string {
    if (tablero.descripcion) {
      return tablero.descripcion;
    }
    return this.nombreMaterial(tablero);
  }

  protected diferencia(opcion: TableroCompleto, actual: TableroCompleto): string {
    if (opcion.id === actual.id) {
      return 'Base / ud.';
    }
    const porcentaje = ((opcion.precioTablero - actual.precioTablero) / actual.precioTablero) * 100;
    let texto = this.metros.format(porcentaje) + ' % / ud.';
    if (porcentaje > 0) {
      texto = '+' + texto;
    }
    return texto;
  }

  protected etiquetaFormato(opcion: TableroCompleto): string {
    if (this.formatos().length === 1) {
      return 'Formato único';
    }
    const metros = (opcion.formato.anchoMm * opcion.formato.altoMm) / 1000000;
    if (metros <= 3.2) {
      return 'Estándar habitual';
    }
    if (metros > 4.5) {
      return 'Gran formato';
    }
    return 'Formato ampliado';
  }

  protected puedeComprar(): boolean {
    const usuario = this.usuario();
    return !usuario || usuario.rol.nombre === 'USUARIO';
  }

  protected cambiarCantidad(cambio: number): void {
    const tablero = this.tablero();
    const nueva = this.cantidad() + cambio;
    if (tablero && nueva >= 1 && nueva <= 50 && nueva <= tablero.stockActual) {
      this.cantidad.set(nueva);
    }
  }

  protected async comprarEntero(tablero: TableroCompleto): Promise<void> {
    if (!this.usuario()) {
      this.router.navigateByUrl('/login');
      return;
    }

    const cantidad = this.cantidad();
    const nombre = this.nombreMaterial(tablero);
    const medidas = tablero.formato.anchoMm + ' × ' + tablero.formato.altoMm + ' mm';
    let proyectoId: number | null = null;
    this.comprando.set(true);
    this.errorCompra.set('');
    try {
      const respuesta = await firstValueFrom(
        this.proyectosService.crear({
          nombre: 'Tablero entero ' + this.titulo(tablero),
          descripcion: 'Tableros completos sin cortar',
          tableros: [
            {
              tipoTableroId: tablero.tipoTableroId,
              acabadoId: tablero.acabadoId,
              grosorId: tablero.grosorId,
              piezas: [
                {
                  descripcion: 'Tablero entero',
                  anchoMm: tablero.formato.anchoMm,
                  altoMm: tablero.formato.altoMm,
                  cantidad: cantidad,
                  rotacionPermitida: false,
                },
              ],
            },
          ],
        }),
      );
      const proyecto = respuesta.data;
      proyectoId = proyecto.id;
      const opciones = await firstValueFrom(
        this.optimizacionesService.calcular(proyecto.tableros[0].id!),
      );

      let elegida: Optimizacion | undefined = undefined;
      for (const opcion of opciones.data) {
        if (opcion.detalles.length === 1 && opcion.detalles[0].tableroId === tablero.id) {
          elegida = opcion;
        }
      }
      if (!elegida) {
        await this.borrarProyecto(proyecto.id);
        this.errorCompra.set('No se ha podido preparar el pedido con este formato.');
        this.comprando.set(false);
        return;
      }
      await firstValueFrom(this.optimizacionesService.elegir(elegida.id!));

      this.carritoService.anadir({
        proyectoId: proyecto.id,
        nombre: proyecto.nombre,
        materiales: [nombre],
        detalle: [
          {
            nombre: nombre,
            formato: medidas,
            tableros: cantidad,
            piezas: cantidad,
            eficiencia: elegida.porcentajeAprovechamiento,
            superficieUtilizada: elegida.superficieUtilizada,
            superficieDesperdiciada: elegida.superficieDesperdiciada,
            precio: elegida.costeEstimado,
            listaPiezas: [
              cantidad + (cantidad === 1 ? ' ud: ' : ' uds: ') + 'Tablero entero ' + medidas,
            ],
          },
        ],
        piezas: cantidad,
        tableros: cantidad,
        optimizacionesIds: [elegida.id!],
        precioEstimado: elegida.costeEstimado,
      });
      this.router.navigateByUrl('/carrito');
    } catch (error) {
      if (proyectoId !== null) {
        await this.borrarProyecto(proyectoId);
      }
      this.errorCompra.set(mensajeDeError(error));
    }
    this.comprando.set(false);
  }

  private async borrarProyecto(id: number): Promise<void> {
    try {
      await firstValueFrom(this.proyectosService.borrar(id));
    } catch {
      return;
    }
  }

  protected superficie(tablero: TableroCompleto): string {
    const metrosCuadrados = (tablero.formato.anchoMm * tablero.formato.altoMm) / 1000000;
    return this.metros.format(metrosCuadrados) + ' m²';
  }
}
