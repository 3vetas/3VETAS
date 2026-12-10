import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Planificador } from './planificador';

describe('Planificador', () => {
  let fixture: ComponentFixture<Planificador>;
  let pagina: HTMLElement;

  beforeEach(async () => {
    HTMLDialogElement.prototype.showModal = function () {
      this.open = true;
    };
    HTMLDialogElement.prototype.close = function () {
      this.open = false;
    };

    fixture = TestBed.createComponent(Planificador);
    pagina = fixture.nativeElement;
    await fixture.whenStable();
  });

  function escribir(id: string, valor: string): void {
    const input = pagina.querySelector('#' + id) as HTMLInputElement;
    input.value = valor;
    input.dispatchEvent(new Event('input'));
  }

  function elegirTipo(id: string): void {
    const select = pagina.querySelector('#tipo') as HTMLSelectElement;
    select.value = id;
    select.dispatchEvent(new Event('change'));
  }

  async function enviarModal(): Promise<void> {
    const boton = pagina.querySelector('dialog button[type="submit"]') as HTMLButtonElement;
    boton.click();
    await fixture.whenStable();
  }

  async function anadirPieza(descripcion: string, ancho: string, alto: string): Promise<void> {
    (pagina.querySelector('.piezas > button') as HTMLButtonElement).click();
    await fixture.whenStable();
    escribir('descripcion', descripcion);
    escribir('ancho', ancho);
    escribir('alto', alto);
    await enviarModal();
  }

  function filas(): string[] {
    const textos: string[] = [];
    const trs = pagina.querySelectorAll('.piezas__tabla tbody tr');
    for (const tr of trs) {
      const celdas: string[] = [];
      for (const td of tr.querySelectorAll('td')) {
        celdas.push(td.textContent!.trim());
      }
      textos.push(celdas.join(' | '));
    }
    return textos;
  }

  it('edita una pieza sin crear otra', async () => {
    await anadirPieza('Costado', '500', '300');
    expect(filas()).toEqual(['Costado | 500 × 300 | 1 | Sí | ✎ | ✕']);

    (pagina.querySelector('.piezas__editar') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(pagina.querySelector('#titulo-modal')!.textContent).toContain('Editar pieza');
    expect((pagina.querySelector('#descripcion') as HTMLInputElement).value).toBe('Costado');
    expect((pagina.querySelector('#ancho') as HTMLInputElement).value).toBe('500');

    escribir('descripcion', 'Costado izquierdo');
    escribir('ancho', '600');
    await enviarModal();

    expect(filas()).toEqual(['Costado izquierdo | 600 × 300 | 1 | Sí | ✎ | ✕']);
  });

  it('al editar muestra el material de la pieza y no deja cambiarlo', async () => {
    (pagina.querySelector('.piezas > button') as HTMLButtonElement).click();
    await fixture.whenStable();
    elegirTipo('2');
    escribir('descripcion', 'Puerta');
    escribir('ancho', '400');
    escribir('alto', '700');
    await enviarModal();

    (pagina.querySelector('.piezas > button') as HTMLButtonElement).click();
    await fixture.whenStable();
    elegirTipo('1');
    escribir('descripcion', 'Balda');
    escribir('ancho', '500');
    escribir('alto', '300');
    await enviarModal();
    expect(pagina.querySelectorAll('.piezas__tabla').length).toBe(2);

    const botonesEditar = pagina.querySelectorAll('.piezas__editar');
    (botonesEditar[0] as HTMLButtonElement).click();
    await fixture.whenStable();

    const tipo = pagina.querySelector('#tipo') as HTMLSelectElement;
    expect(tipo.value).toBe('2');
    const material = pagina.querySelector('dialog fieldset') as HTMLFieldSetElement;
    expect(material.disabled).toBe(true);
  });

  it('el botón de añadir vuelve a abrir el modal vacío después de editar', async () => {
    await anadirPieza('Costado', '500', '300');
    (pagina.querySelector('.piezas__editar') as HTMLButtonElement).click();
    await fixture.whenStable();
    (pagina.querySelector('dialog .boton--secundario') as HTMLButtonElement).click();

    (pagina.querySelector('.piezas > button') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(pagina.querySelector('#titulo-modal')!.textContent).toContain('Añadir pieza');
    expect((pagina.querySelector('#descripcion') as HTMLInputElement).value).toBe('');
    const material = pagina.querySelector('dialog fieldset') as HTMLFieldSetElement;
    expect(material.disabled).toBe(false);
  });
});
