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
  required,
  SchemaPath,
  validate,
} from '@angular/forms/signals';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';

import { PlanoCorte } from '../../components/plano-corte/plano-corte';
import { TableroCompleto } from '../../models/catalogo';
import { Proyecto, ProyectoRequest } from '../../models/pedido';
import {
  MaterialCompleto,
  Optimizacion,
  Pieza,
  PiezaRequest,
  TableroProyectoRequest,
} from '../../models/planificador';
import { AuthService } from '../../services/auth';
import { Catalogo } from '../../services/catalogo';
import { ProyectosService } from '../../services/proyectos';
import { cabe, GROSOR_SIERRA_MM } from './colocacion';
import { calcularOpciones, FormatoDescartado } from './opciones';

const CLAVE_GUARDADO = 'planificador';

interface Guardado {
  nombre: string;
  descripcion: string;
  materiales: Material[];
  activo: number;
  proyectoId: number | null;
  ultimaPeticion: string;
}

// Un material del proyecto con sus piezas. Sus optimizaciones se calculan a partir de ellas.
interface Material extends MaterialCompleto {
  // Opción que eligió el cliente, o null para usar la recomendada.
  opcionElegida: string | null;
  // Posición del tablero que se está viendo en la distribución.
  tableroVisible: number;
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

  private readonly proyectosService = inject(ProyectosService);
  protected readonly usuario = inject(AuthService).usuario;

  // El id que puso la API al guardar el proyecto, o null si todavía no se ha guardado.
  protected readonly proyectoId = signal<number | null>(null);
  protected readonly guardando = signal(false);
  protected readonly errorGuardado = signal('');

  // Lo último que se mandó a la API, para saber si el proyecto ha cambiado desde entonces.
  private readonly ultimaPeticion = signal('');
  protected readonly hayCambios = computed(
    () => JSON.stringify(this.crearPeticion()) !== this.ultimaPeticion(),
  );

  readonly tablero = input<string>();
  private readonly tableros = computed(() => this.catalogo().filter((t) => t.activo));

  private readonly proyecto = signal({ nombre: '', descripcion: '' });
  protected readonly proyectoForm = form(this.proyecto, (p) => {
    required(p.nombre, { message: 'Ponle un nombre al proyecto.' });
    maxLength(p.nombre, 150, { message: 'El nombre no puede tener más de 150 caracteres.' });
  });

  protected readonly materiales = signal<Material[]>([]);
  protected readonly activo = signal(0);

  // Cada material con las opciones de tablero calculadas para sus piezas
  // y los tableros físicos de la opción elegida, uno detrás de otro.
  protected readonly bloques = computed(() =>
    this.materiales().map((material) => {
      const opciones = calcularOpciones(
        material.piezas,
        this.tableros().filter((t) => esDelMaterial(t, material)),
        material.opcionElegida,
      );
      const tableros =
        opciones.elegida?.detalles.flatMap((d) => {
          const { formato } = this.tableros().find((t) => t.id === d.tableroId)!;
          return d.unidades.map((unidad) => ({ formato, unidad }));
        }) ?? [];
      const visible = Math.max(0, Math.min(material.tableroVisible, tableros.length - 1));
      return { material, ...opciones, tableros, visible };
    }),
  );

  protected readonly totalPiezas = computed(() =>
    sumar(
      this.materiales().flatMap((m) => m.piezas),
      (p) => p.cantidad,
    ),
  );

  // Totales del proyecto, o null si algún material no tiene ninguna opción posible.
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
      desperdicioM2: desperdiciada / 1_000_000,
      precio: sumar(elegidas, (o) => o.costeEstimado),
    };
  });

  // Formatean en español sin cambiar el locale de toda la aplicación.
  protected readonly euros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });
  protected readonly porcentaje = new Intl.NumberFormat('es-ES', { style: 'percent' });
  protected readonly decimales = new Intl.NumberFormat('es-ES', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });

  protected readonly grosorSierraMm = GROSOR_SIERRA_MM;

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

  private readonly tablerosDelActivo = computed(() => {
    const material = this.materiales()[this.activo()];
    if (!material) {
      return [];
    }
    return this.tableros().filter((t) => esDelMaterial(t, material));
  });

  // Las piezas nuevas llevan un id provisional negativo hasta que el backend les ponga el suyo.
  private idProvisional = -1;

  protected readonly piezaEditada = signal(-1);

  private readonly modalTablero = viewChild.required<ElementRef<HTMLDialogElement>>('modalTablero');
  private readonly modalPieza = viewChild.required<ElementRef<HTMLDialogElement>>('modalPieza');
  private readonly piezaNueva = signal(piezaVacia());
  protected readonly piezaForm = form(
    this.piezaNueva,
    (p) => {
      required(p.descripcion, { message: 'Escribe una descripción.' });
      enteroPositivo(p.anchoMm, 'El largo');
      enteroPositivo(p.altoMm, 'El ancho');
      enteroPositivo(p.cantidad, 'La cantidad');
      validate(p, ({ value }) => {
        const pieza = value();
        const conMedidas = pieza.anchoMm > 0 && pieza.altoMm > 0;
        return !conMedidas || this.tablerosDelActivo().some((t) => cabe(pieza, t.formato))
          ? undefined
          : {
              kind: 'noCabe',
              message: 'La pieza es más grande que todos los formatos del material.',
            };
      });
    },
    {
      submission: {
        action: async () => {
          if (this.piezaEditada() === -1) {
            this.anadirPieza({ ...this.piezaNueva(), id: this.idProvisional-- });
          } else {
            this.guardarPiezaEditada();
          }
          this.modalPieza().nativeElement.close();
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
        ultimaPeticion: this.ultimaPeticion(),
      };
      sessionStorage.setItem(CLAVE_GUARDADO, JSON.stringify(guardado));
    });
  }

  ngOnInit(): void {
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

  protected verPestana(indice: number): void {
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

  protected quitarTablero(indice: number): void {
    const materiales: Material[] = [];
    for (let i = 0; i < this.materiales().length; i++) {
      if (i !== indice) {
        materiales.push(this.materiales()[i]);
      }
    }
    this.materiales.set(materiales);

    if (indice > 0) {
      this.activo.set(indice - 1);
    } else {
      this.activo.set(0);
    }
  }

  protected limpiar(): void {
    this.proyectoForm().reset({ nombre: '', descripcion: '' });
    this.materiales.set([]);
    this.activo.set(0);
    this.proyectoId.set(null);
    this.ultimaPeticion.set('');
    this.errorGuardado.set('');
  }

  protected guardarProyecto(): void {
    this.errorGuardado.set('');

    if (this.proyectoForm.nombre().invalid()) {
      this.proyectoForm.nombre().markAsTouched();
      this.errorGuardado.set('Ponle un nombre al proyecto antes de guardarlo.');
      return;
    }

    this.guardando.set(true);

    // PUT /api/proyectos/{id} solo cambia el nombre y la descripción. Para guardar también los
    // tableros y las piezas, se borra el proyecto guardado y se crea otra vez.
    const proyectoId = this.proyectoId();
    if (proyectoId === null) {
      this.crearProyecto();
      return;
    }
    this.proyectosService.borrar(proyectoId).subscribe({
      next: () => {
        this.crearProyecto();
      },
      error: (error) => {
        // Si el proyecto ya no existe, la API responde 403 porque no encuentra al dueño.
        if (error instanceof HttpErrorResponse && error.status === 403) {
          this.crearProyecto();
          return;
        }
        this.guardando.set(false);
        this.errorGuardado.set(mensajeDeError(error));
      },
    });
  }

  private crearProyecto(): void {
    const peticion = this.crearPeticion();
    this.proyectosService.crear(peticion).subscribe({
      next: (respuesta) => {
        this.guardando.set(false);
        this.ponerIdsDeLaApi(respuesta.data);
        this.ultimaPeticion.set(JSON.stringify(peticion));
      },
      error: (error) => {
        this.guardando.set(false);
        this.errorGuardado.set(mensajeDeError(error));
      },
    });
  }

  protected abrirModalPieza(): void {
    this.piezaEditada.set(-1);
    this.piezaForm().reset(piezaVacia());
    this.modalPieza().nativeElement.showModal();
  }

  protected editarPieza(indicePieza: number): void {
    const pieza = this.materiales()[this.activo()].piezas[indicePieza];

    this.piezaEditada.set(indicePieza);
    this.piezaForm().reset({
      descripcion: pieza.descripcion,
      anchoMm: pieza.anchoMm,
      altoMm: pieza.altoMm,
      cantidad: pieza.cantidad,
      rotacionPermitida: pieza.rotacionPermitida,
    });
    this.modalPieza().nativeElement.showModal();
  }

  protected quitarPieza(indicePieza: number): void {
    this.cambiarMaterial(this.activo(), (m) => ({
      ...m,
      piezas: m.piezas.filter((_, i) => i !== indicePieza),
    }));
  }

  protected elegirOpcion(indiceMaterial: number, opcion: Optimizacion): void {
    this.cambiarMaterial(indiceMaterial, (m) => ({
      ...m,
      opcionElegida: opcion.nombreOpcion,
      tableroVisible: 0,
    }));
  }

  protected verTablero(indiceMaterial: number, indiceTablero: number): void {
    this.cambiarMaterial(indiceMaterial, (m) => ({ ...m, tableroVisible: indiceTablero }));
  }

  protected contarTableros(opcion: Optimizacion): number {
    return sumar(opcion.detalles, (d) => d.cantidad);
  }

  protected textoDescartados(descartados: FormatoDescartado[]): string {
    let texto = '';
    for (let i = 0; i < descartados.length; i++) {
      const formato = descartados[i].tablero.formato;
      if (i > 0) {
        texto = texto + ', ';
      }
      texto = texto + formato.anchoMm + ' × ' + formato.altoMm + ' (' + descartados[i].motivo + ')';
    }
    return texto;
  }

  protected contarPiezas(piezas: Pieza[]): number {
    let total = 0;
    for (const pieza of piezas) {
      total = total + pieza.cantidad;
    }
    return total;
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

    this.proyecto.set({ nombre: guardado.nombre, descripcion: guardado.descripcion });
    this.materiales.set(guardado.materiales);
    this.activo.set(guardado.activo);
    if (guardado.proyectoId) {
      this.proyectoId.set(guardado.proyectoId);
    }
    if (guardado.ultimaPeticion) {
      this.ultimaPeticion.set(guardado.ultimaPeticion);
    }

    for (const material of guardado.materiales) {
      for (const pieza of material.piezas) {
        if (pieza.id <= this.idProvisional) {
          this.idProvisional = pieza.id - 1;
        }
      }
    }
  }

  private anadirMaterial(tablero: TableroCompleto): void {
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
      opcionElegida: null,
      tableroVisible: 0,
    };
    this.materiales.set([...this.materiales(), nuevo]);
    this.activo.set(this.materiales().length - 1);
  }

  private anadirPieza(pieza: Pieza): void {
    this.cambiarMaterial(this.activo(), (m) => ({ ...m, piezas: [...m.piezas, pieza] }));
  }

  private guardarPiezaEditada(): void {
    const indicePieza = this.piezaEditada();
    this.cambiarMaterial(this.activo(), (m) => {
      const piezas = [...m.piezas];
      piezas[indicePieza] = { ...this.piezaNueva(), id: m.piezas[indicePieza].id };
      return { ...m, piezas: piezas };
    });
  }

  private cambiarMaterial(indice: number, cambio: (material: Material) => Material): void {
    this.materiales.update((materiales) =>
      materiales.map((m, i) => (i === indice ? cambio(m) : m)),
    );
  }

  private crearPeticion(): ProyectoRequest {
    const tableros: TableroProyectoRequest[] = [];
    for (const material of this.materiales()) {
      const piezas: PiezaRequest[] = [];
      for (const pieza of material.piezas) {
        piezas.push({
          descripcion: pieza.descripcion,
          anchoMm: pieza.anchoMm,
          altoMm: pieza.altoMm,
          cantidad: pieza.cantidad,
          rotacionPermitida: pieza.rotacionPermitida,
        });
      }
      tableros.push({
        tipoTableroId: material.tipoTableroId,
        acabadoId: material.acabadoId,
        grosorId: material.grosorId,
        piezas: piezas,
      });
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

function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.error && error.error.message) {
    return error.error.message;
  }
  return 'No se ha podido conectar con el servidor. Inténtalo más tarde.';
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
  validate(campo, ({ value }) =>
    Number.isInteger(value()) && value() > 0
      ? undefined
      : {
          kind: 'enteroPositivo',
          message: `${nombre} tiene que ser un número entero mayor que 0.`,
        },
  );
}

// NaN deja vacíos los campos numéricos del formulario.
function piezaVacia(): Omit<Pieza, 'id'> {
  return { descripcion: '', anchoMm: NaN, altoMm: NaN, cantidad: 1, rotacionPermitida: true };
}
