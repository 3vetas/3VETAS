import {
  Component,
  computed,
  effect,
  ElementRef,
  inject,
  input,
  linkedSignal,
  OnInit,
  signal,
  viewChild,
} from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import {
  form,
  FormField,
  FormRoot,
  maxLength,
  pattern,
  required,
  SchemaPath,
  validate,
} from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { PlanoCorte } from '../../components/plano-corte/plano-corte';
import { TableroCarrito } from '../../models/carrito';
import { Acabado, Formato, Grosor, TableroCompleto } from '../../models/catalogo';
import { completarMaterial, Proyecto, ProyectoRequest } from '../../models/pedido';
import {
  MaterialCompleto,
  Optimizacion,
  Pieza,
  PiezaRequest,
  TableroProyectoRequest,
  UnidadTableroOptimizacion,
} from '../../models/planificador';
import { AuthService } from '../../services/auth';
import { CarritoService } from '../../services/carrito';
import { Catalogo } from '../../services/catalogo';
import { mensajeDeError } from '../../services/errores';
import { OptimizacionesService } from '../../services/optimizaciones';
import { ProyectosService } from '../../services/proyectos';

const CLAVE_GUARDADO = 'planificador';

interface Guardado {
  nombre: string;
  descripcion: string;
  materiales: Material[];
  activo: number;
  proyectoId: number | null;
}

// Un material del proyecto con sus piezas y las propuestas que ha calculado la API.
interface Material extends MaterialCompleto {
  optimizaciones: Optimizacion[];
  // Mensaje de la API si no ha podido calcular las propuestas.
  errorCalculo: string;
  // Posición del tablero que se está viendo en la distribución.
  tableroVisible: number;
}

interface TableroDibujado {
  formato: Formato;
  unidad: UnidadTableroOptimizacion;
}

@Component({
  imports: [FormField, FormRoot, PlanoCorte, RouterLink],
  selector: 'app-planificador',
  styleUrl: './planificador.css',
  templateUrl: './planificador.html',
})
export class Planificador implements OnInit {
  private readonly catalogoService = inject(Catalogo);
  private readonly catalogo = toSignal(this.catalogoService.obtenerTableros(), {
    initialValue: [],
  });

  protected readonly sinSesion = this.catalogoService.sinSesion;
  protected readonly errorCarga = this.catalogoService.errorCarga;

  private readonly proyectosService = inject(ProyectosService);
  private readonly optimizacionesService = inject(OptimizacionesService);
  private readonly carritoService = inject(CarritoService);
  private readonly router = inject(Router);
  protected readonly usuario = inject(AuthService).usuario;

  // El id que puso la API al guardar el proyecto, o null si todavía no se ha guardado.
  protected readonly proyectoId = signal<number | null>(null);
  // Mientras hay una petición en marcha, los botones se desactivan para no mezclar cambios.
  protected readonly ocupado = signal(false);
  protected readonly errorApi = signal('');
  protected readonly avisoCarrito = signal('');

  readonly tablero = input<string>();
  readonly abrir = input<string>();
  private readonly tableros = computed(() => this.catalogo().filter((t) => t.activo));

  private readonly proyecto = signal({ nombre: '', descripcion: '' });
  protected readonly proyectoForm = form(this.proyecto, (p) => {
    required(p.nombre, { message: 'Ponle un nombre al proyecto.' });
    pattern(p.nombre, /\S/, { message: 'Ponle un nombre al proyecto.' });
    maxLength(p.nombre, 150, { message: 'El nombre no puede tener más de 150 caracteres.' });
  });

  protected readonly materiales = signal<Material[]>([]);
  protected readonly activo = signal(0);

  // Cada material con la propuesta elegida y sus tableros físicos, uno detrás de otro.
  protected readonly bloques = computed(() =>
    this.materiales().map((material) => {
      let elegida: Optimizacion | undefined = undefined;
      for (const opcion of material.optimizaciones) {
        if (opcion.seleccionada) {
          elegida = opcion;
        }
      }

      const tableros: TableroDibujado[] = [];
      if (elegida) {
        for (const detalle of elegida.detalles) {
          const formato = this.formatoDelTablero(detalle.tableroId);
          for (const unidad of detalle.unidades) {
            if (formato) {
              tableros.push({ formato: formato, unidad: unidad });
            }
          }
        }
      }

      const visible = Math.max(0, Math.min(material.tableroVisible, tableros.length - 1));
      return { material, elegida, tableros, visible };
    }),
  );

  protected readonly totalPiezas = computed(() =>
    sumar(
      this.materiales().flatMap((m) => m.piezas),
      (p) => p.cantidad,
    ),
  );

  // Totales del proyecto, o null si algún material todavía no tiene propuesta elegida.
  protected readonly totales = computed(() => {
    const bloques = this.bloques().filter((b) => b.material.piezas.length > 0);
    const elegidas = bloques.map((b) => b.elegida).filter((o) => o !== undefined);
    if (bloques.length === 0 || elegidas.length < bloques.length) {
      return null;
    }
    const utilizada = sumar(elegidas, (o) => o.superficieUtilizada);
    const desperdiciada = sumar(elegidas, (o) => o.superficieDesperdiciada);
    return {
      tableros: sumar(elegidas, (o) => this.contarTableros(o)),
      aprovechamiento: utilizada / (utilizada + desperdiciada),
      utilM2: utilizada / 1_000_000,
      desperdicioM2: desperdiciada / 1_000_000,
      precio: sumar(elegidas, (o) => o.costeEstimado),
    };
  });

  // Formatean en español sin cambiar el locale de toda la aplicación.
  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });
  protected readonly porcentaje = new Intl.NumberFormat('es-ES', {
    style: 'percent',
    maximumFractionDigits: 1,
  });
  protected readonly decimales = new Intl.NumberFormat('es-ES', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });

  // Desplegables encadenados del modal: al cambiar uno, los siguientes vuelven a su primera opción.
  protected readonly tipos = computed(() => sinRepetir(this.tableros().map((t) => t.tipoTablero)));
  protected readonly tipoId = linkedSignal(() => this.tipos()[0]?.id);

  protected readonly acabados = computed(() =>
    sinRepetir(
      this.tableros()
        .filter((t) => t.tipoTableroId === this.tipoId())
        .map((t) => t.acabado),
    ),
  );
  protected readonly acabadoId = linkedSignal(() => this.acabados()[0]?.id);

  protected readonly grosores = computed(() =>
    sinRepetir(
      this.tableros()
        .filter((t) => t.tipoTableroId === this.tipoId() && t.acabadoId === this.acabadoId())
        .map((t) => t.grosor),
    ),
  );
  protected readonly grosorId = linkedSignal(() => this.grosores()[0]?.id);

  private readonly candidatos = computed(() =>
    this.tableros().filter(
      (t) =>
        t.tipoTableroId === this.tipoId() &&
        t.acabadoId === this.acabadoId() &&
        t.grosorId === this.grosorId(),
    ),
  );

  protected acabadosDelTipo(tipoId: number): Acabado[] {
    const lista: Acabado[] = [];
    for (const tablero of this.tableros()) {
      if (tablero.tipoTableroId === tipoId) {
        let repetido = false;
        for (const acabado of lista) {
          if (acabado.id === tablero.acabadoId) {
            repetido = true;
          }
        }
        if (!repetido) {
          lista.push(tablero.acabado);
        }
      }
    }
    return lista;
  }

  protected grosoresDe(tipoId: number, acabadoId: number): Grosor[] {
    const lista: Grosor[] = [];
    for (const tablero of this.tableros()) {
      if (tablero.tipoTableroId === tipoId && tablero.acabadoId === acabadoId) {
        let repetido = false;
        for (const grosor of lista) {
          if (grosor.id === tablero.grosorId) {
            repetido = true;
          }
        }
        if (!repetido) {
          lista.push(tablero.grosor);
        }
      }
    }
    return lista;
  }

  protected contieneId(lista: { id: number }[], id: number): boolean {
    for (const item of lista) {
      if (item.id === id) {
        return true;
      }
    }
    return false;
  }

  protected fueraDelCatalogo(material: Material): boolean {
    if (this.tableros().length === 0) {
      return false;
    }
    for (const tablero of this.tableros()) {
      if (esDelMaterial(tablero, material)) {
        return false;
      }
    }
    return true;
  }

  protected async cambiarTablero(
    campo: 'tipo' | 'acabado' | 'grosor',
    select: HTMLSelectElement,
  ): Promise<void> {
    const valor = Number(select.value);
    const indice = this.activo();
    const material = this.materiales()[indice];
    let anterior = material.grosorId;
    if (campo === 'tipo') {
      anterior = material.tipoTableroId;
    } else if (campo === 'acabado') {
      anterior = material.acabadoId;
    }
    let tipoId = material.tipoTableroId;
    let acabadoId = material.acabadoId;
    let grosorId = material.grosorId;

    if (campo === 'tipo') {
      tipoId = valor;
      acabadoId = this.acabadosDelTipo(tipoId)[0].id;
      grosorId = this.grosoresDe(tipoId, acabadoId)[0].id;
    } else if (campo === 'acabado') {
      acabadoId = valor;
      grosorId = this.grosoresDe(tipoId, acabadoId)[0].id;
    } else {
      grosorId = valor;
    }

    for (let i = 0; i < this.materiales().length; i++) {
      const otro = this.materiales()[i];
      if (
        i !== indice &&
        otro.tipoTableroId === tipoId &&
        otro.acabadoId === acabadoId &&
        otro.grosorId === grosorId
      ) {
        this.errorApi.set('Ese tablero ya está en el proyecto. Cambia a su tarjeta para editarlo.');
        select.value = String(anterior);
        return;
      }
    }

    let delCatalogo: TableroCompleto | undefined = undefined;
    for (const tablero of this.tableros()) {
      if (
        tablero.tipoTableroId === tipoId &&
        tablero.acabadoId === acabadoId &&
        tablero.grosorId === grosorId
      ) {
        delCatalogo = tablero;
      }
    }
    if (!delCatalogo) {
      return;
    }

    this.empezar();
    try {
      if (material.id) {
        await firstValueFrom(
          this.proyectosService.cambiarTablero(material.id, {
            tipoTableroId: tipoId,
            acabadoId: acabadoId,
            grosorId: grosorId,
          }),
        );
      }
      const nuevo = delCatalogo;
      this.cambiarMaterial(indice, (m) => ({
        ...m,
        tipoTableroId: tipoId,
        acabadoId: acabadoId,
        grosorId: grosorId,
        tipoTablero: nuevo.tipoTablero,
        acabado: nuevo.acabado,
        grosor: nuevo.grosor,
        optimizaciones: [],
        errorCalculo: '',
        tableroVisible: 0,
      }));
      await this.calcular(indice);
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
      select.value = String(anterior);
    }
    this.ocupado.set(false);
  }

  // Las piezas que aún no están en la API llevan un id provisional negativo.
  private idProvisional = -1;

  protected readonly piezaEditada = signal(-1);
  protected readonly errorPieza = signal('');

  private readonly modalTablero = viewChild.required<ElementRef<HTMLDialogElement>>('modalTablero');
  private readonly piezaNueva = signal(piezaVacia());
  protected readonly piezaForm = form(
    this.piezaNueva,
    (p) => {
      required(p.descripcion, { message: 'Escribe una descripción.' });
      pattern(p.descripcion, /\S/, { message: 'Escribe una descripción.' });
      maxLength(p.descripcion, 255, {
        message: 'La descripción no puede tener más de 255 caracteres.',
      });
      enteroPositivo(p.anchoMm, 'El largo');
      enteroPositivo(p.altoMm, 'El ancho');
      enteroPositivo(p.cantidad, 'La cantidad');
    },
    {
      submission: {
        action: async () => {
          let guardada = false;
          if (this.piezaEditada() === -1) {
            guardada = await this.anadirPieza();
          } else {
            guardada = await this.guardarPiezaEditada();
          }
          if (guardada) {
            this.cancelarEdicion();
          }
        },
      },
    },
  );

  constructor() {
    this.recuperar();

    effect(() => {
      const guardado: Guardado = {
        nombre: this.proyecto().nombre,
        descripcion: this.proyecto().descripcion,
        materiales: this.materiales(),
        activo: this.activo(),
        proyectoId: this.proyectoId(),
      };
      sessionStorage.setItem(CLAVE_GUARDADO, JSON.stringify(guardado));
    });
  }

  ngOnInit(): void {
    const proyectoGuardado = Number(this.abrir());
    if (proyectoGuardado) {
      if (
        this.proyectoId() === null &&
        this.materiales().length > 0 &&
        !confirm('Tienes un proyecto sin guardar y se va a perder. ¿Quieres abrir el otro?')
      ) {
        this.router.navigateByUrl('/planificador');
        return;
      }
      this.cargarProyecto(proyectoGuardado);
      return;
    }

    const id = Number(this.tablero());
    if (!id) {
      return;
    }
    this.catalogoService.obtenerTableros().subscribe((tableros) => {
      for (const tablero of tableros) {
        if (tablero.id === id && tablero.activo) {
          this.anadirMaterial(tablero);
        }
      }
    });
  }

  // La API solo calcula proyectos guardados, y para guardarlos hace falta sesión y nombre.
  protected puedeCalcular(): boolean {
    if (!this.usuario()) {
      return false;
    }
    if (this.proyectoId() !== null) {
      return true;
    }
    return this.proyectoForm.nombre().valid();
  }

  protected esCliente(): boolean {
    return this.usuario()?.rol.nombre === 'USUARIO';
  }

  // La API solo acepta el pedido con una propuesta elegida por cada tablero del proyecto.
  protected puedeIrAlCarrito(): boolean {
    if (this.proyectoId() === null || this.materiales().length === 0) {
      return false;
    }
    if (!this.proyectoForm.nombre().valid()) {
      return false;
    }
    for (const bloque of this.bloques()) {
      if (!bloque.material.id || !bloque.elegida) {
        return false;
      }
    }
    return true;
  }

  // Pasa el proyecto al carrito y deja el planificador listo para otro proyecto. El proyecto no
  // se borra de la API: el pedido lo necesita.
  protected anadirAlCarrito(): void {
    const proyectoId = this.proyectoId();
    if (proyectoId === null || !this.puedeIrAlCarrito()) {
      return;
    }

    const materiales: string[] = [];
    const detalle: TableroCarrito[] = [];
    const optimizacionesIds: number[] = [];
    let tableros = 0;
    let precio = 0;
    for (const bloque of this.bloques()) {
      const material = bloque.material;
      const nombre =
        material.tipoTablero.nombre +
        ' · ' +
        material.acabado.nombre +
        ' · ' +
        material.grosor.espesorMm +
        ' mm';
      materiales.push(nombre);
      if (bloque.elegida) {
        optimizacionesIds.push(bloque.elegida.id!);
        tableros = tableros + this.contarTableros(bloque.elegida);
        precio = precio + bloque.elegida.costeEstimado;

        const piezas: string[] = [];
        for (const pieza of material.piezas) {
          piezas.push(
            pieza.cantidad +
              (pieza.cantidad === 1 ? ' ud: ' : ' uds: ') +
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
          formato: this.textoFormatos(bloque.elegida),
          tableros: this.contarTableros(bloque.elegida),
          piezas: this.contarPiezas(material.piezas),
          eficiencia: bloque.elegida.porcentajeAprovechamiento,
          superficieUtilizada: bloque.elegida.superficieUtilizada,
          superficieDesperdiciada: bloque.elegida.superficieDesperdiciada,
          precio: bloque.elegida.costeEstimado,
          listaPiezas: piezas,
        });
      }
    }

    this.carritoService.anadir({
      proyectoId: proyectoId,
      nombre: this.proyecto().nombre,
      materiales: materiales,
      detalle: detalle,
      piezas: this.totalPiezas(),
      tableros: tableros,
      optimizacionesIds: optimizacionesIds,
      precioEstimado: precio,
    });

    // Se borra a mano porque el effect que lo guarda no llega a ejecutarse antes de salir.
    this.proyectoForm().reset({ nombre: '', descripcion: '' });
    this.materiales.set([]);
    this.activo.set(0);
    this.proyectoId.set(null);
    sessionStorage.removeItem(CLAVE_GUARDADO);
    this.router.navigateByUrl('/carrito');
  }

  protected verPestana(indice: number): void {
    if (indice !== this.activo()) {
      this.dejarDeEditar();
    }
    this.activo.set(indice);
  }

  protected abrirModalTablero(): void {
    this.modalTablero().nativeElement.showModal();
  }

  protected anadirTablero(): void {
    const tablero = this.candidatos()[0];
    if (tablero) {
      this.anadirMaterial(tablero);
    }
    this.modalTablero().nativeElement.close();
  }

  protected async quitarTablero(indice: number): Promise<void> {
    const material = this.materiales()[indice];
    if (
      material.piezas.length > 0 &&
      !confirm('¿Seguro que quieres quitar este tablero con todas sus piezas?')
    ) {
      return;
    }
    this.empezar();
    try {
      if (material.id) {
        await firstValueFrom(this.proyectosService.borrarTablero(material.id));
        this.quitarDelCarrito();
      }

      const materiales: Material[] = [];
      for (let i = 0; i < this.materiales().length; i++) {
        if (i !== indice) {
          materiales.push(this.materiales()[i]);
        }
      }
      this.materiales.set(materiales);
      this.dejarDeEditar();

      if (indice > 0) {
        this.activo.set(indice - 1);
      } else {
        this.activo.set(0);
      }
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
    }
    this.ocupado.set(false);
  }

  // Empieza un proyecto nuevo. El anterior se queda en los borradores del área de cliente.
  protected limpiar(): void {
    if (
      this.proyectoId() === null &&
      !confirm('Este proyecto no está guardado y se va a perder. ¿Quieres empezar otro?')
    ) {
      return;
    }
    this.errorApi.set('');
    this.avisoCarrito.set('');
    this.dejarDeEditar();
    this.proyectoForm().reset({ nombre: '', descripcion: '' });
    this.materiales.set([]);
    this.activo.set(0);
    this.proyectoId.set(null);
    this.router.navigateByUrl('/planificador');
  }

  // Se llama al salir del campo del nombre o de la descripción.
  protected async guardarNombre(): Promise<void> {
    if (!this.puedeCalcular()) {
      return;
    }
    const proyectoId = this.proyectoId();
    if (proyectoId !== null) {
      await this.actualizarNombre(proyectoId);
      return;
    }
    this.empezar();
    try {
      await this.crearProyectoEnLaApi();
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
    }
    this.ocupado.set(false);
  }

  private async actualizarNombre(proyectoId: number): Promise<void> {
    if (!this.proyectoForm.nombre().valid()) {
      return;
    }
    const nombre = this.proyecto().nombre;
    this.errorApi.set('');
    try {
      await firstValueFrom(
        this.proyectosService.actualizar(proyectoId, nombre, this.proyecto().descripcion),
      );
      this.carritoService.cambiarNombre(proyectoId, nombre);
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
    }
  }

  protected cancelarEdicion(): void {
    this.errorPieza.set('');
    this.piezaEditada.set(-1);
    this.piezaForm().reset(piezaVacia());
  }

  private dejarDeEditar(): void {
    if (this.piezaEditada() !== -1) {
      this.cancelarEdicion();
    }
  }

  protected editarPieza(indicePieza: number): void {
    const pieza = this.materiales()[this.activo()].piezas[indicePieza];

    this.errorPieza.set('');
    this.piezaEditada.set(indicePieza);
    this.piezaForm().reset({
      descripcion: pieza.descripcion,
      anchoMm: pieza.anchoMm,
      altoMm: pieza.altoMm,
      cantidad: pieza.cantidad,
      rotacionPermitida: pieza.rotacionPermitida,
    });
  }

  protected async vaciarLista(): Promise<void> {
    if (!confirm('¿Seguro que quieres borrar todas las piezas de este tablero?')) {
      return;
    }
    const indice = this.activo();
    const material = this.materiales()[indice];
    this.empezar();
    try {
      for (const pieza of material.piezas) {
        if (material.id && pieza.id > 0) {
          await firstValueFrom(this.proyectosService.borrarPieza(pieza.id));
          this.quitarDelCarrito();
        }
      }
      this.cambiarMaterial(indice, (m) => ({ ...m, piezas: [] }));
      await this.despuesDeCambiarPiezas(indice);
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
    }
    this.cancelarEdicion();
    this.ocupado.set(false);
  }

  protected letraOpcion(indice: number): string {
    return 'Opción ' + String.fromCharCode(65 + indice);
  }

  protected areaNeta(piezas: Pieza[]): number {
    let total = 0;
    for (const pieza of piezas) {
      total = total + pieza.anchoMm * pieza.altoMm * pieza.cantidad;
    }
    return total / 1_000_000;
  }

  protected async quitarPieza(indicePieza: number): Promise<void> {
    const indice = this.activo();
    const material = this.materiales()[indice];
    const pieza = material.piezas[indicePieza];
    this.empezar();
    try {
      if (material.id && pieza.id > 0) {
        await firstValueFrom(this.proyectosService.borrarPieza(pieza.id));
      }
      this.cambiarMaterial(indice, (m) => ({
        ...m,
        piezas: m.piezas.filter((_, i) => i !== indicePieza),
      }));
      if (indicePieza === this.piezaEditada()) {
        this.cancelarEdicion();
      } else if (indicePieza < this.piezaEditada()) {
        this.piezaEditada.set(this.piezaEditada() - 1);
      }
      await this.despuesDeCambiarPiezas(indice);
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
    }
    this.ocupado.set(false);
  }

  protected async elegirOpcion(indiceMaterial: number, opcion: Optimizacion): Promise<void> {
    this.empezar();
    try {
      await firstValueFrom(this.optimizacionesService.elegir(opcion.id!));
      this.quitarDelCarrito();
      this.cambiarMaterial(indiceMaterial, (m) => {
        const optimizaciones: Optimizacion[] = [];
        for (const otra of m.optimizaciones) {
          optimizaciones.push({ ...otra, seleccionada: otra.id === opcion.id });
        }
        return { ...m, optimizaciones: optimizaciones, tableroVisible: 0 };
      });
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
    }
    this.ocupado.set(false);
  }

  protected verTablero(indiceMaterial: number, indiceTablero: number): void {
    this.cambiarMaterial(indiceMaterial, (m) => ({ ...m, tableroVisible: indiceTablero }));
  }

  protected contarTableros(opcion: Optimizacion): number {
    return sumar(opcion.detalles, (d) => d.cantidad);
  }

  // nombreOpcion trae las etiquetas detrás de la referencia, separadas por « - ».
  // Por ejemplo: «MEL-U-100-16-2750 - Recomendada - Mayor aprovechamiento».
  protected etiquetasDe(opcion: Optimizacion): string[] {
    const partes = opcion.nombreOpcion.split(' - ');
    const etiquetas: string[] = [];
    for (let i = 1; i < partes.length; i++) {
      etiquetas.push(partes[i]);
    }
    return etiquetas;
  }

  // Las medidas de los formatos que usa la propuesta. Si combina varios, van unidos con «+».
  protected textoFormatos(opcion: Optimizacion): string {
    let texto = '';
    for (const detalle of opcion.detalles) {
      const formato = this.formatoDelTablero(detalle.tableroId);
      if (texto !== '') {
        texto = texto + ' + ';
      }
      if (formato) {
        texto = texto + formato.anchoMm + ' × ' + formato.altoMm;
      }
    }
    return texto + ' mm';
  }

  protected contarPiezas(piezas: Pieza[]): number {
    let total = 0;
    for (const pieza of piezas) {
      total = total + pieza.cantidad;
    }
    return total;
  }

  private quitarDelCarrito(): void {
    const proyectoId = this.proyectoId();
    if (proyectoId !== null && this.carritoService.contiene(proyectoId)) {
      this.carritoService.quitar(proyectoId);
      this.avisoCarrito.set(
        'Has cambiado el proyecto y ha salido del carrito. Confírmalo otra vez para añadirlo.',
      );
    }
  }

  private empezar(): void {
    this.ocupado.set(true);
    this.errorApi.set('');
    this.errorPieza.set('');
  }

  private async anadirPieza(): Promise<boolean> {
    const indice = this.activo();
    const material = this.materiales()[indice];
    let guardada = true;
    this.empezar();
    try {
      let pieza: Pieza = { ...this.piezaNueva(), id: this.idProvisional-- };
      if (this.proyectoId() !== null && material.id) {
        const respuesta = await firstValueFrom(
          this.proyectosService.crearPieza(material.id, peticionPieza(pieza)),
        );
        pieza = respuesta.data;
      }
      this.cambiarMaterial(indice, (m) => ({ ...m, piezas: [...m.piezas, pieza] }));
      await this.despuesDeCambiarPiezas(indice);
    } catch (error) {
      this.cambiarMaterial(indice, (m) => ({ ...m, piezas: material.piezas }));
      this.errorPieza.set(mensajeDeError(error));
      guardada = false;
    }
    this.ocupado.set(false);
    return guardada;
  }

  private async guardarPiezaEditada(): Promise<boolean> {
    const indice = this.activo();
    const indicePieza = this.piezaEditada();
    const material = this.materiales()[indice];
    const pieza: Pieza = { ...this.piezaNueva(), id: material.piezas[indicePieza].id };
    let guardada = true;
    this.empezar();
    try {
      if (material.id && pieza.id > 0) {
        await firstValueFrom(this.proyectosService.editarPieza(pieza.id, peticionPieza(pieza)));
      }
      this.cambiarMaterial(indice, (m) => {
        const piezas = [...m.piezas];
        piezas[indicePieza] = pieza;
        return { ...m, piezas: piezas };
      });
      await this.despuesDeCambiarPiezas(indice);
    } catch (error) {
      this.cambiarMaterial(indice, (m) => ({ ...m, piezas: material.piezas }));
      this.errorPieza.set(mensajeDeError(error));
      guardada = false;
    }
    this.ocupado.set(false);
    return guardada;
  }

  // Guarda en la API lo que falte del proyecto o del tablero y vuelve a pedir sus propuestas.
  private async despuesDeCambiarPiezas(indice: number): Promise<void> {
    if (!this.puedeCalcular()) {
      return;
    }

    const proyectoId = this.proyectoId();
    if (proyectoId === null) {
      await this.crearProyectoEnLaApi();
      return;
    }

    const material = this.materiales()[indice];
    if (!material.id && material.piezas.length > 0) {
      const respuesta = await firstValueFrom(
        this.proyectosService.crearTablero(proyectoId, peticionTablero(material)),
      );
      this.cambiarMaterial(indice, (m) => ({
        ...m,
        id: respuesta.data.id,
        piezas: respuesta.data.piezas,
      }));
    }

    await this.calcular(indice);
  }

  // Crea el proyecto con todos sus tableros y pide las propuestas de los que tienen piezas.
  private async crearProyectoEnLaApi(): Promise<void> {
    let hayPiezas = false;
    for (const material of this.materiales()) {
      if (material.piezas.length > 0) {
        hayPiezas = true;
      }
    }
    if (!hayPiezas) {
      return;
    }

    const respuesta = await firstValueFrom(this.proyectosService.crear(this.crearPeticion()));
    this.ponerIdsDeLaApi(respuesta.data);

    for (let i = 0; i < this.materiales().length; i++) {
      await this.calcular(i);
    }
  }

  // Pide a la API las propuestas del tablero y deja elegida la recomendada.
  private async calcular(indice: number): Promise<void> {
    const material = this.materiales()[indice];
    if (!material.id) {
      return;
    }
    this.quitarDelCarrito();
    if (material.piezas.length === 0) {
      this.cambiarMaterial(indice, (m) => ({ ...m, optimizaciones: [], errorCalculo: '' }));
      return;
    }

    try {
      const respuesta = await firstValueFrom(this.optimizacionesService.calcular(material.id));
      const optimizaciones = respuesta.data;

      for (const opcion of optimizaciones) {
        if (this.etiquetasDe(opcion).includes('Recomendada')) {
          await firstValueFrom(this.optimizacionesService.elegir(opcion.id!));
          opcion.seleccionada = true;
        }
      }

      this.cambiarMaterial(indice, (m) => ({
        ...m,
        optimizaciones: optimizaciones,
        errorCalculo: '',
        tableroVisible: 0,
      }));
    } catch (error) {
      this.cambiarMaterial(indice, (m) => ({
        ...m,
        optimizaciones: [],
        errorCalculo: mensajeDeError(error),
      }));
    }
  }

  private formatoDelTablero(tableroId: number): Formato | undefined {
    for (const tablero of this.catalogo()) {
      if (tablero.id === tableroId) {
        return tablero.formato;
      }
    }
    return undefined;
  }

  private recuperar(): void {
    const texto = sessionStorage.getItem(CLAVE_GUARDADO);
    if (!texto) {
      return;
    }

    let guardado: Guardado;
    try {
      guardado = JSON.parse(texto);
    } catch {
      sessionStorage.removeItem(CLAVE_GUARDADO);
      return;
    }

    // Lo guardado con versiones anteriores del planificador no tiene propuestas de la API.
    for (const material of guardado.materiales) {
      if (!material.optimizaciones) {
        material.optimizaciones = [];
        material.errorCalculo = '';
      }
    }

    this.proyecto.set({ nombre: guardado.nombre, descripcion: guardado.descripcion });
    this.materiales.set(guardado.materiales);
    this.activo.set(guardado.activo);
    if (guardado.proyectoId) {
      this.proyectoId.set(guardado.proyectoId);
    }

    for (const material of guardado.materiales) {
      for (const pieza of material.piezas) {
        if (pieza.id <= this.idProvisional) {
          this.idProvisional = pieza.id - 1;
        }
      }
    }
  }

  private async cargarProyecto(id: number): Promise<void> {
    this.empezar();
    try {
      const opcionesCatalogo = await firstValueFrom(this.catalogoService.obtenerOpciones());
      const respuesta = await firstValueFrom(this.proyectosService.obtenerProyecto(id));
      const proyecto = respuesta.data;

      const materiales: Material[] = [];
      for (const tableroProyecto of proyecto.tableros) {
        const opciones = await firstValueFrom(
          this.optimizacionesService.obtenerDeTablero(tableroProyecto.id!),
        );
        let hayElegida = false;
        for (const opcion of opciones.data) {
          if (opcion.seleccionada) {
            hayElegida = true;
          }
        }
        if (!hayElegida) {
          for (const opcion of opciones.data) {
            if (this.etiquetasDe(opcion).includes('Recomendada')) {
              await firstValueFrom(this.optimizacionesService.elegir(opcion.id!));
              opcion.seleccionada = true;
            }
          }
        }
        materiales.push({
          ...completarMaterial(tableroProyecto, opcionesCatalogo),
          optimizaciones: opciones.data,
          errorCalculo: '',
          tableroVisible: 0,
        });
      }

      this.proyecto.set({ nombre: proyecto.nombre, descripcion: proyecto.descripcion ?? '' });
      this.materiales.set(materiales);
      this.activo.set(0);
      this.proyectoId.set(proyecto.id);

      for (let i = 0; i < materiales.length; i++) {
        if (materiales[i].piezas.length > 0 && materiales[i].optimizaciones.length === 0) {
          await this.calcular(i);
        }
      }
    } catch (error) {
      this.errorApi.set(mensajeDeError(error));
    }
    this.ocupado.set(false);
  }

  private anadirMaterial(tablero: TableroCompleto): void {
    this.dejarDeEditar();
    for (let i = 0; i < this.materiales().length; i++) {
      if (esDelMaterial(tablero, this.materiales()[i])) {
        this.activo.set(i);
        return;
      }
    }

    const nuevo: Material = {
      tipoTableroId: tablero.tipoTableroId,
      acabadoId: tablero.acabadoId,
      grosorId: tablero.grosorId,
      tipoTablero: tablero.tipoTablero,
      acabado: tablero.acabado,
      grosor: tablero.grosor,
      piezas: [],
      optimizaciones: [],
      errorCalculo: '',
      tableroVisible: 0,
    };
    this.materiales.set([...this.materiales(), nuevo]);
    this.activo.set(this.materiales().length - 1);
  }

  private cambiarMaterial(indice: number, cambio: (material: Material) => Material): void {
    this.materiales.update((materiales) =>
      materiales.map((m, i) => (i === indice ? cambio(m) : m)),
    );
  }

  private crearPeticion(): ProyectoRequest {
    const tableros: TableroProyectoRequest[] = [];
    for (const material of this.materiales()) {
      tableros.push(peticionTablero(material));
    }

    return {
      nombre: this.proyecto().nombre,
      descripcion: this.proyecto().descripcion,
      tableros: tableros,
    };
  }

  // La API devuelve los tableros y las piezas con sus id. Se guardan en el planificador para
  // poder pedir después el cálculo de cada tablero.
  private ponerIdsDeLaApi(proyecto: Proyecto): void {
    this.proyectoId.set(proyecto.id);

    const materiales: Material[] = [];
    for (const material of this.materiales()) {
      let actualizado = material;
      for (const tablero of proyecto.tableros) {
        if (
          tablero.tipoTableroId === material.tipoTableroId &&
          tablero.acabadoId === material.acabadoId &&
          tablero.grosorId === material.grosorId
        ) {
          actualizado = { ...material, id: tablero.id, piezas: tablero.piezas };
        }
      }
      materiales.push(actualizado);
    }
    this.materiales.set(materiales);
  }
}

function peticionTablero(material: Material): TableroProyectoRequest {
  const piezas: PiezaRequest[] = [];
  for (const pieza of material.piezas) {
    piezas.push(peticionPieza(pieza));
  }
  return {
    tipoTableroId: material.tipoTableroId,
    acabadoId: material.acabadoId,
    grosorId: material.grosorId,
    piezas: piezas,
  };
}

function peticionPieza(pieza: Pieza): PiezaRequest {
  return {
    descripcion: pieza.descripcion,
    anchoMm: pieza.anchoMm,
    altoMm: pieza.altoMm,
    cantidad: pieza.cantidad,
    rotacionPermitida: pieza.rotacionPermitida,
  };
}

function esDelMaterial(tablero: TableroCompleto, material: Material): boolean {
  return (
    tablero.tipoTableroId === material.tipoTableroId &&
    tablero.acabadoId === material.acabadoId &&
    tablero.grosorId === material.grosorId
  );
}

// Quita los repetidos por id y conserva el orden del catálogo.
function sinRepetir<T extends { id: number }>(lista: T[]): T[] {
  return lista.filter((item, i) => lista.findIndex((otro) => otro.id === item.id) === i);
}

function sumar<T>(lista: T[], valor: (item: T) => number): number {
  return lista.reduce((total, item) => total + valor(item), 0);
}

function enteroPositivo(campo: SchemaPath<number>, nombre: string): void {
  validate(campo, ({ value }) => {
    if (!Number.isInteger(value()) || value() <= 0) {
      return {
        kind: 'enteroPositivo',
        message: nombre + ' tiene que ser un número entero mayor que 0.',
      };
    }
    if (value() >= 100000000) {
      return { kind: 'enteroPositivo', message: nombre + ' es un número demasiado grande.' };
    }
    return undefined;
  });
}

// NaN deja vacíos los campos numéricos del formulario.
function piezaVacia(): Omit<Pieza, 'id'> {
  return { descripcion: '', anchoMm: NaN, altoMm: NaN, cantidad: 1, rotacionPermitida: true };
}
