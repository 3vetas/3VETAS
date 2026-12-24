import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  computed,
  inject,
  linkedSignal,
  OnInit,
  signal,
  viewChild,
} from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { GestionTableros } from '../../components/gestion-tableros/gestion-tableros';
import { PlanoCorte } from '../../components/plano-corte/plano-corte';
import { OpcionesCatalogo, TableroCompleto } from '../../models/catalogo';
import {
  completarPedido,
  EstadoPedido,
  fechaDeLaApi,
  nombreMaterial,
  NOMBRES_ESTADO,
  numeroPedido,
  Pedido,
  PedidoCompleto,
  Proyecto,
} from '../../models/pedido';
import { Optimizacion } from '../../models/planificador';
import { NOMBRES_ROL, Persona, ROLES, Usuario } from '../../models/usuario';
import { AuthService } from '../../services/auth';
import { CarritoService } from '../../services/carrito';
import { Catalogo } from '../../services/catalogo';
import { OptimizacionesService } from '../../services/optimizaciones';
import { PedidosService } from '../../services/pedidos';
import { ProyectosService } from '../../services/proyectos';
import { UsuariosService } from '../../services/usuarios';

@Component({
  imports: [GestionTableros, PlanoCorte, RouterLink],
  selector: 'app-admin',
  styleUrl: './admin.css',
  templateUrl: './admin.html',
})
export class Admin implements OnInit {
  private readonly pedidosService = inject(PedidosService);
  private readonly usuariosService = inject(UsuariosService);
  private readonly authService = inject(AuthService);
  private readonly proyectosService = inject(ProyectosService);
  private readonly optimizacionesService = inject(OptimizacionesService);
  private readonly catalogo = inject(Catalogo);
  private readonly carritoService = inject(CarritoService);
  private readonly router = inject(Router);
  private readonly gestionTableros = viewChild(GestionTableros);

  protected readonly pedidos = signal<Pedido[]>([]);
  protected readonly cargandoPedidos = signal(true);
  protected readonly errorPedidos = signal('');
  private readonly proyectos = signal<Proyecto[]>([]);
  private readonly personas = signal<Persona[]>([]);

  protected readonly usuarios = signal<Usuario[]>([]);
  protected readonly cargandoUsuarios = signal(true);
  protected readonly errorUsuarios = signal('');
  protected readonly errorRol = signal('');
  protected readonly roles = ROLES;
  protected readonly nombresRol = NOMBRES_ROL;
  protected readonly tableros = signal<TableroCompleto[]>([]);
  private readonly opciones = signal<OpcionesCatalogo | null>(null);

  protected readonly estados = Object.keys(NOMBRES_ESTADO) as EstadoPedido[];
  protected readonly nombresEstado = NOMBRES_ESTADO;
  protected readonly numeroPedido = numeroPedido;
  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });

  protected readonly esAdmin = computed(() => this.authService.usuario()?.rol.nombre === 'ADMIN');
  protected readonly esProduccion = computed(
    () => this.authService.usuario()?.rol.nombre === 'PRODUCCION',
  );

  // Filtros de la lista de pedidos. Un estado vacío significa «todos».
  protected readonly filtroEstado = signal<EstadoPedido | ''>('');
  protected readonly busqueda = signal('');

  protected readonly filtrados = computed(() => {
    const texto = this.busqueda().trim().toLowerCase();
    const resultado: Pedido[] = [];
    for (const pedido of this.pedidos()) {
      if (this.filtroEstado() !== '' && pedido.estado !== this.filtroEstado()) {
        continue;
      }
      const buscable = (
        numeroPedido(pedido) +
        ' ' +
        this.nombreCliente(pedido) +
        ' ' +
        this.nombreProyecto(pedido)
      ).toLowerCase();
      if (texto !== '' && !buscable.includes(texto)) {
        continue;
      }
      resultado.push(pedido);
    }
    return resultado;
  });

  // Pedido en revisión: al cargar la página, el primero pendiente.
  protected readonly seleccionadoId = signal<number | undefined>(undefined);
  protected readonly seleccionado = computed(() =>
    this.pedidos().find((p) => p.id === this.seleccionadoId()),
  );

  // Tableros físicos de la opción elegida en cada material del pedido en revisión.
  protected readonly revision = signal<PedidoCompleto | undefined>(undefined);
  protected readonly cargandoRevision = signal(false);
  protected readonly errorRevision = signal('');
  protected readonly cambiandoEstado = signal(false);
  protected readonly errorEstado = signal('');

  protected readonly planos = computed(() =>
    (this.revision()?.materiales ?? []).flatMap((material) =>
      material.planos.map((plano) => ({ material, ...plano })),
    ),
  );

  // Al cambiar de pedido, el motivo se vacía.
  protected readonly motivo = linkedSignal({ source: this.seleccionadoId, computation: () => '' });

  protected readonly usuarioActual = this.authService.usuario;
  protected readonly flujo: EstadoPedido[] = [
    'pendiente',
    'aceptado',
    'en_produccion',
    'finalizado',
    'entregado',
  ];

  protected readonly busquedaUsuario = signal('');
  protected readonly filtroRol = signal(0);
  protected readonly filtroActivo = signal('');

  protected readonly usuariosFiltrados = computed(() => {
    const texto = this.busquedaUsuario().trim().toLowerCase();
    const resultado: Usuario[] = [];
    for (const usuario of this.usuarios()) {
      if (this.filtroRol() !== 0 && usuario.rol.id !== this.filtroRol()) {
        continue;
      }
      if (this.filtroActivo() === 'activo' && !usuario.activo) {
        continue;
      }
      if (this.filtroActivo() === 'inactivo' && usuario.activo) {
        continue;
      }
      const buscable = (
        usuario.persona.nombre +
        ' ' +
        usuario.persona.apellidos +
        ' ' +
        usuario.email
      ).toLowerCase();
      if (texto !== '' && !buscable.includes(texto)) {
        continue;
      }
      resultado.push(usuario);
    }
    return resultado;
  });

  protected readonly pendientes = computed(() => {
    const resultado: Pedido[] = [];
    for (const pedido of this.pedidos()) {
      if (pedido.estado === 'pendiente') {
        resultado.push(pedido);
      }
    }
    return resultado;
  });

  protected readonly cola = computed(() => {
    const resultado: Pedido[] = [];
    for (const pedido of this.pedidos()) {
      if (
        pedido.estado === 'aceptado' ||
        pedido.estado === 'en_produccion' ||
        pedido.estado === 'finalizado'
      ) {
        resultado.push(pedido);
      }
    }
    return resultado;
  });

  protected readonly facturacionMes = computed(() => {
    const hoy = new Date();
    let total = 0;
    for (const pedido of this.pedidos()) {
      const fecha = fechaDeLaApi(pedido.fechaPedido);
      if (
        fecha.getMonth() === hoy.getMonth() &&
        fecha.getFullYear() === hoy.getFullYear() &&
        pedido.estado !== 'cancelado' &&
        pedido.estado !== 'rechazado'
      ) {
        total = total + pedido.importeFinal;
      }
    }
    return total;
  });

  protected readonly pedidosActivos = computed(() => {
    let total = 0;
    for (const pedido of this.pedidos()) {
      if (
        pedido.estado === 'pendiente' ||
        pedido.estado === 'aceptado' ||
        pedido.estado === 'en_produccion' ||
        pedido.estado === 'finalizado'
      ) {
        total = total + 1;
      }
    }
    return total;
  });

  protected readonly stockTotal = computed(() => {
    let total = 0;
    for (const tablero of this.tableros()) {
      total = total + tablero.stockActual;
    }
    return total;
  });

  protected readonly usuariosActivos = computed(() => {
    let total = 0;
    for (const usuario of this.usuarios()) {
      if (usuario.activo) {
        total = total + 1;
      }
    }
    return total;
  });

  async ngOnInit(): Promise<void> {
    if (this.esAdmin()) {
      this.usuariosService.obtenerUsuarios().subscribe({
        next: (respuesta) => {
          this.usuarios.set(respuesta.data);
          const personas: Persona[] = [];
          for (const usuario of respuesta.data) {
            personas.push(usuario.persona);
          }
          this.personas.set(personas);
          this.cargandoUsuarios.set(false);
        },
        error: (error) => {
          this.errorUsuarios.set('No se han podido cargar los usuarios: ' + mensajeDeError(error));
          this.cargandoUsuarios.set(false);
        },
      });
    }

    try {
      const tableros = await firstValueFrom(this.catalogo.obtenerTableros());
      this.tableros.set(tableros);
      const opciones = await firstValueFrom(this.catalogo.obtenerOpciones());
      this.opciones.set(opciones);

      if (this.esAdmin()) {
        const respuestaProyectos = await firstValueFrom(this.proyectosService.obtenerProyectos());
        this.proyectos.set(respuestaProyectos.data);
      }

      const respuestaPedidos = await firstValueFrom(this.pedidosService.obtenerPedidos());
      this.pedidos.set(respuestaPedidos.data);

      if (!this.esAdmin()) {
        for (const pedido of this.pedidos()) {
          if (!this.buscarProyecto(pedido.proyectoId)) {
            const respuestaProyecto = await firstValueFrom(
              this.proyectosService.obtenerProyecto(pedido.proyectoId),
            );
            this.proyectos.set([...this.proyectos(), respuestaProyecto.data]);
          }
          if (!this.buscarPersona(pedido.personaId)) {
            const respuestaPersona = await firstValueFrom(
              this.usuariosService.obtenerPersona(pedido.personaId),
            );
            this.personas.set([...this.personas(), respuestaPersona.data]);
          }
        }
      }
    } catch (error) {
      this.errorPedidos.set('No se han podido cargar los pedidos: ' + mensajeDeError(error));
    }
    this.cargandoPedidos.set(false);

    // Si no hay ninguno elegido, selecciona el primer pedido pendiente.
    let elegido = this.seleccionado();
    if (!elegido) {
      for (const pedido of this.pedidos()) {
        if (pedido.estado === 'pendiente') {
          elegido = pedido;
          break;
        }
      }
    }
    if (elegido) {
      this.seleccionar(elegido);
    }
  }

  protected async seleccionar(pedido: Pedido): Promise<void> {
    this.seleccionadoId.set(pedido.id);
    this.revision.set(undefined);
    this.errorRevision.set('');
    this.errorEstado.set('');

    const proyecto = this.buscarProyecto(pedido.proyectoId);
    const opciones = this.opciones();
    if (!proyecto || !opciones) {
      return;
    }

    this.cargandoRevision.set(true);
    try {
      const optimizaciones: Optimizacion[] = [];
      for (const linea of pedido.lineas) {
        const respuesta = await firstValueFrom(
          this.optimizacionesService.obtener(linea.optimizacionId),
        );
        optimizaciones.push(respuesta.data);
      }

      const completo = completarPedido(pedido, {
        personas: this.personas(),
        proyectos: [proyecto],
        optimizaciones: optimizaciones,
        tableros: this.tableros(),
        opciones: opciones,
      });
      if (this.seleccionadoId() === pedido.id) {
        this.revision.set(completo);
      }
    } catch (error) {
      if (this.seleccionadoId() === pedido.id) {
        this.errorRevision.set(
          'No se han podido cargar los planos de corte: ' + mensajeDeError(error),
        );
      }
    }
    if (this.seleccionadoId() === pedido.id) {
      this.cargandoRevision.set(false);
    }
  }

  private buscarProyecto(id: number): Proyecto | undefined {
    for (const proyecto of this.proyectos()) {
      if (proyecto.id === id) {
        return proyecto;
      }
    }
    return undefined;
  }

  private buscarPersona(id: number): Persona | undefined {
    for (const persona of this.personas()) {
      if (persona.id === id) {
        return persona;
      }
    }
    return undefined;
  }

  protected nombreCliente(pedido: Pedido): string {
    const persona = this.buscarPersona(pedido.personaId);
    if (!persona) {
      return '—';
    }
    return persona.nombre + ' ' + persona.apellidos;
  }

  protected nombreProyecto(pedido: Pedido): string {
    const proyecto = this.buscarProyecto(pedido.proyectoId);
    if (!proyecto) {
      return '—';
    }
    return proyecto.nombre;
  }

  protected materiales(pedido: Pedido): string {
    const proyecto = this.buscarProyecto(pedido.proyectoId);
    const opciones = this.opciones();
    if (!proyecto || !opciones) {
      return '—';
    }
    const nombres: string[] = [];
    for (const material of proyecto.tableros) {
      nombres.push(nombreMaterial(material, opciones));
    }
    return nombres.join(', ');
  }

  protected piezas(pedido: Pedido): string {
    const proyecto = this.buscarProyecto(pedido.proyectoId);
    if (!proyecto) {
      return '—';
    }
    let total = 0;
    for (const material of proyecto.tableros) {
      for (const pieza of material.piezas) {
        total = total + pieza.cantidad;
      }
    }
    return String(total);
  }

  protected cambiarFiltroEstado(valor: string): void {
    this.filtroEstado.set(valor as EstadoPedido | '');
  }

  protected siguienteEstado(estado: EstadoPedido): EstadoPedido | null {
    if (estado === 'aceptado') {
      return 'en_produccion';
    } else if (estado === 'en_produccion') {
      return 'finalizado';
    } else if (estado === 'finalizado') {
      return 'entregado';
    }
    return null;
  }

  protected cambiarEstado(estado: EstadoPedido): void {
    const id = this.seleccionadoId();
    if (id === undefined) {
      return;
    }
    let comentario = '';
    if (estado === 'rechazado') {
      comentario = this.motivo().trim();
    }

    this.cambiandoEstado.set(true);
    this.errorEstado.set('');
    this.pedidosService.cambiarEstado(id, estado, comentario).subscribe({
      next: (respuesta) => {
        const cambiado = respuesta.data;
        const pedidos: Pedido[] = [];
        for (const p of this.pedidos()) {
          if (p.id === cambiado.id) {
            pedidos.push(cambiado);
          } else {
            pedidos.push(p);
          }
        }
        this.pedidos.set(pedidos);
        this.cambiandoEstado.set(false);
      },
      error: (error) => {
        this.errorEstado.set('No se ha podido cambiar el estado: ' + mensajeDeError(error));
        this.cambiandoEstado.set(false);
      },
    });
  }

  protected cambiarRol(usuario: Usuario, rolSelect: HTMLSelectElement): void {
    this.errorRol.set('');
    const rolId = Number(rolSelect.value);
    let nombreRol = '';
    for (const rol of this.roles) {
      if (rol.id === rolId) {
        nombreRol = this.nombresRol[rol.nombre];
      }
    }
    if (!confirm('¿Cambiar el rol de ' + usuario.email + ' a ' + nombreRol + '?')) {
      rolSelect.value = String(usuario.rol.id);
      return;
    }
    this.usuariosService.cambiarRol(usuario.id, rolId).subscribe({
      next: (respuesta) => {
        const cambiado = respuesta.data;
        const usuarios: Usuario[] = [];
        for (const u of this.usuarios()) {
          if (u.id === cambiado.id) {
            usuarios.push(cambiado);
          } else {
            usuarios.push(u);
          }
        }
        this.usuarios.set(usuarios);
      },
      error: (error) => {
        rolSelect.value = String(usuario.rol.id);
        this.errorRol.set(
          'No se ha podido cambiar el rol de ' + usuario.email + ': ' + mensajeDeError(error),
        );
      },
    });
  }

  protected imprimir(): void {
    window.print();
  }

  protected contarEstado(estado: EstadoPedido): number {
    let total = 0;
    for (const pedido of this.pedidos()) {
      if (pedido.estado === estado) {
        total = total + 1;
      }
    }
    return total;
  }

  protected cambiarEstadoDe(pedido: Pedido, estado: EstadoPedido): void {
    this.seleccionar(pedido);
    this.cambiarEstado(estado);
  }

  protected iniciales(persona: Persona): string {
    return (persona.nombre.charAt(0) + persona.apellidos.charAt(0)).toUpperCase();
  }

  protected recargar(): void {
    this.cargandoPedidos.set(true);
    this.errorPedidos.set('');
    this.ngOnInit();
    this.gestionTableros()?.cargar();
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
    sessionStorage.removeItem('usuario');
    this.router.navigateByUrl('/');
  }
}

function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.error && error.error.message) {
    return error.error.message;
  }
  return 'No se ha podido conectar con el servidor. Inténtalo más tarde.';
}
