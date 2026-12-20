import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { MisDirecciones } from '../../components/mis-direcciones/mis-direcciones';
import { TableroCarrito } from '../../models/carrito';
import {
  EstadoPedido,
  fechaDeLaApi,
  NOMBRES_ESTADO,
  numeroPedido,
  Pedido,
  Proyecto,
} from '../../models/pedido';
import { NOMBRES_ROL, Persona } from '../../models/usuario';
import { AuthService } from '../../services/auth';
import { CarritoService } from '../../services/carrito';
import { Catalogo } from '../../services/catalogo';
import { OptimizacionesService } from '../../services/optimizaciones';
import { PedidosService } from '../../services/pedidos';
import { ProyectosService } from '../../services/proyectos';
import { UsuariosService } from '../../services/usuarios';

@Component({
  imports: [MisDirecciones, RouterLink],
  selector: 'app-pedidos',
  styleUrl: './pedidos.css',
  templateUrl: './pedidos.html',
})
export class Pedidos implements OnInit {
  private readonly pedidosService = inject(PedidosService);
  private readonly proyectosService = inject(ProyectosService);
  private readonly authService = inject(AuthService);
  private readonly usuariosService = inject(UsuariosService);
  private readonly carritoService = inject(CarritoService);
  private readonly optimizacionesService = inject(OptimizacionesService);
  private readonly catalogo = inject(Catalogo);
  private readonly router = inject(Router);

  protected readonly usuario = this.authService.usuario;
  protected readonly pedidos = signal<Pedido[]>([]);
  protected readonly proyectos = signal<Proyecto[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly errorBorrador = signal('');
  protected readonly ocupado = signal(false);

  protected readonly filtroEstado = signal<EstadoPedido | ''>('');
  protected readonly estados = Object.keys(NOMBRES_ESTADO) as EstadoPedido[];

  protected readonly editandoDatos = signal(false);
  protected readonly nombre = signal('');
  protected readonly apellidos = signal('');
  protected readonly telefono = signal('');
  protected readonly dni = signal('');
  protected readonly errorDatos = signal('');

  protected readonly nombresEstado = NOMBRES_ESTADO;
  protected readonly nombresRol = NOMBRES_ROL;
  protected readonly numeroPedido = numeroPedido;
  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });
  private readonly formatoFecha = new Intl.DateTimeFormat('es-ES', { dateStyle: 'long' });

  protected readonly filtrados = computed(() => {
    const resultado: Pedido[] = [];
    for (const pedido of this.pedidos()) {
      if (this.filtroEstado() === '' || pedido.estado === this.filtroEstado()) {
        resultado.push(pedido);
      }
    }
    return resultado;
  });

  protected readonly borradores = computed(() => {
    const resultado: Proyecto[] = [];
    for (const proyecto of this.proyectos()) {
      let enPedido = false;
      for (const pedido of this.pedidos()) {
        if (pedido.proyectoId === proyecto.id) {
          enPedido = true;
        }
      }
      if (!enPedido) {
        resultado.push(proyecto);
      }
    }
    return resultado;
  });

  protected readonly enTaller = computed(() => {
    let total = 0;
    for (const pedido of this.pedidos()) {
      if (pedido.estado === 'aceptado' || pedido.estado === 'en_produccion') {
        total = total + 1;
      }
    }
    return total;
  });

  protected readonly enRevision = computed(() => {
    let total = 0;
    for (const pedido of this.pedidos()) {
      if (pedido.estado === 'pendiente') {
        total = total + 1;
      }
    }
    return total;
  });

  protected readonly facturado = computed(() => {
    let total = 0;
    for (const pedido of this.pedidos()) {
      if (pedido.estado !== 'cancelado' && pedido.estado !== 'rechazado') {
        total = total + pedido.importeFinal;
      }
    }
    return total;
  });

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

  protected iniciales(persona: Persona): string {
    return (persona.nombre.charAt(0) + persona.apellidos.charAt(0)).toUpperCase();
  }

  protected cambiarFiltroEstado(valor: string): void {
    this.filtroEstado.set(valor as EstadoPedido | '');
  }

  protected motivoRechazo(pedido: Pedido): string {
    let motivo = '';
    for (const cambio of pedido.historialEstados) {
      if (cambio.estado === 'rechazado' && cambio.comentario) {
        motivo = cambio.comentario;
      }
    }
    return motivo;
  }

  protected contarPiezas(proyecto: Proyecto): number {
    let total = 0;
    for (const tablero of proyecto.tableros) {
      for (const pieza of tablero.piezas) {
        total = total + pieza.cantidad;
      }
    }
    return total;
  }

  protected descartar(proyecto: Proyecto): void {
    this.errorBorrador.set('');
    this.proyectosService.borrar(proyecto.id).subscribe({
      next: () => {
        const proyectos: Proyecto[] = [];
        for (const p of this.proyectos()) {
          if (p.id !== proyecto.id) {
            proyectos.push(p);
          }
        }
        this.proyectos.set(proyectos);
        this.carritoService.quitar(proyecto.id);
      },
      error: (error) => {
        this.errorBorrador.set('No se ha podido descartar el proyecto: ' + mensajeDeError(error));
      },
    });
  }

  protected async convertirAPedido(proyecto: Proyecto): Promise<void> {
    this.errorBorrador.set('');
    for (const linea of this.carritoService.lineas()) {
      if (linea.proyectoId === proyecto.id) {
        this.router.navigateByUrl('/carrito');
        return;
      }
    }

    this.ocupado.set(true);
    try {
      const tableros = await firstValueFrom(this.catalogo.obtenerTableros());
      const materiales: string[] = [];
      const detalle: TableroCarrito[] = [];
      const optimizacionesIds: number[] = [];
      let numeroTableros = 0;
      let precio = 0;

      for (const tableroProyecto of proyecto.tableros) {
        const respuesta = await firstValueFrom(
          this.optimizacionesService.obtenerDeTablero(tableroProyecto.id!),
        );
        let elegida = undefined;
        for (const opcion of respuesta.data) {
          if (opcion.seleccionada) {
            elegida = opcion;
          }
        }
        if (!elegida) {
          this.errorBorrador.set(
            '«' +
              proyecto.nombre +
              '» tiene tableros sin propuesta elegida. Ábrelo en el planificador para elegirla.',
          );
          this.ocupado.set(false);
          return;
        }

        let nombre = '';
        for (const tablero of tableros) {
          if (
            tablero.tipoTableroId === tableroProyecto.tipoTableroId &&
            tablero.acabadoId === tableroProyecto.acabadoId &&
            tablero.grosorId === tableroProyecto.grosorId
          ) {
            nombre =
              tablero.tipoTablero.nombre +
              ' · ' +
              tablero.acabado.nombre +
              ' · ' +
              tablero.grosor.espesorMm +
              ' mm';
            break;
          }
        }
        materiales.push(nombre);

        let formato = '';
        let tablerosDeEste = 0;
        for (const parte of elegida.detalles) {
          tablerosDeEste = tablerosDeEste + parte.cantidad;
          for (const tablero of tableros) {
            if (tablero.id === parte.tableroId) {
              if (formato !== '') {
                formato = formato + ' + ';
              }
              formato = formato + tablero.formato.anchoMm + ' × ' + tablero.formato.altoMm;
            }
          }
        }

        const listaPiezas: string[] = [];
        let piezas = 0;
        for (const pieza of tableroProyecto.piezas) {
          piezas = piezas + pieza.cantidad;
          listaPiezas.push(
            pieza.cantidad +
              ' uds: ' +
              pieza.descripcion +
              ' ' +
              pieza.anchoMm +
              ' × ' +
              pieza.altoMm +
              ' mm',
          );
        }

        detalle.push({
          nombre: nombre,
          formato: formato + ' mm',
          tableros: tablerosDeEste,
          piezas: piezas,
          eficiencia: elegida.porcentajeAprovechamiento,
          precio: elegida.costeEstimado,
          listaPiezas: listaPiezas,
        });
        optimizacionesIds.push(elegida.id!);
        numeroTableros = numeroTableros + tablerosDeEste;
        precio = precio + elegida.costeEstimado;
      }

      this.carritoService.anadir({
        proyectoId: proyecto.id,
        nombre: proyecto.nombre,
        materiales: materiales,
        detalle: detalle,
        piezas: this.contarPiezas(proyecto),
        tableros: numeroTableros,
        optimizacionesIds: optimizacionesIds,
        precioEstimado: precio,
      });
      this.router.navigateByUrl('/carrito');
    } catch (error) {
      this.errorBorrador.set('No se ha podido pasar al carrito: ' + mensajeDeError(error));
    }
    this.ocupado.set(false);
  }

  protected editarDatos(): void {
    const usuario = this.usuario();
    if (!usuario) {
      return;
    }
    this.nombre.set(usuario.persona.nombre);
    this.apellidos.set(usuario.persona.apellidos);
    this.telefono.set(usuario.persona.telefono ?? '');
    this.dni.set(usuario.persona.dni ?? '');
    this.errorDatos.set('');
    this.editandoDatos.set(true);
  }

  protected guardarDatos(): void {
    const usuario = this.usuario();
    if (!usuario) {
      return;
    }
    if (this.nombre().trim() === '' || this.apellidos().trim() === '') {
      this.errorDatos.set('El nombre y los apellidos son obligatorios.');
      return;
    }
    this.usuariosService
      .cambiarPersona(usuario.persona.id, {
        nombre: this.nombre().trim(),
        apellidos: this.apellidos().trim(),
        telefono: this.telefono().trim(),
        dni: this.dni().trim(),
      })
      .subscribe({
        next: (respuesta) => {
          this.authService.usuario.set({ ...usuario, persona: respuesta.data });
          this.editandoDatos.set(false);
        },
        error: (error) => {
          this.errorDatos.set('No se han podido guardar los datos: ' + mensajeDeError(error));
        },
      });
  }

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
    this.carritoService.vaciar();
    sessionStorage.removeItem('planificador');
    this.router.navigateByUrl('/');
  }
}

function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.error && error.error.message) {
    return error.error.message;
  }
  return 'No se ha podido conectar con el servidor. Inténtalo más tarde.';
}
