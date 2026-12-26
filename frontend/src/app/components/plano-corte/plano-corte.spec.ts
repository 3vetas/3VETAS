import { ComponentFixture, TestBed } from '@angular/core/testing';

import { formatoPequeno, optimizacion, proyecto } from '../../mocks/datos';
import { PlanoCorte } from './plano-corte';

describe('PlanoCorte', () => {
  let fixture: ComponentFixture<PlanoCorte>;
  let pagina: HTMLElement;
  const unidad = optimizacion.detalles[0].unidades[0];

  beforeEach(() => {
    fixture = TestBed.createComponent(PlanoCorte);
    fixture.componentRef.setInput('formato', formatoPequeno);
    fixture.componentRef.setInput('unidad', unidad);
    fixture.componentRef.setInput('piezas', proyecto.tableros[0].piezas);
    fixture.componentRef.setInput('color', '#f4f4f2');
    pagina = fixture.nativeElement;
  });

  it('dibuja el tablero con sus medidas', () => {
    fixture.detectChanges();
    const svg = pagina.querySelector('.plano-corte')!;

    expect(svg.getAttribute('viewBox')).toBe('0 0 2440 1220');
    expect(svg.getAttribute('aria-label')).toBe('Tablero 1 con 1 piezas');
  });

  it('dibuja cada pieza en su sitio', () => {
    fixture.detectChanges();
    const piezas = pagina.querySelectorAll('.plano-corte__pieza');

    expect(piezas.length).toBe(1);
    expect(piezas[0].getAttribute('width')).toBe('800');
    expect(piezas[0].getAttribute('height')).toBe('500');
    expect(piezas[0].getAttribute('fill')).toBe('#f4f4f2');
    expect(pagina.querySelector('title')!.textContent).toContain('Balda');
  });

  it('busca la pieza por su id e indica si está girada', () => {
    const distribucion = { ...unidad.distribuciones[0], piezaId: 102, rotada: true };
    fixture.componentRef.setInput('unidad', { numeroTablero: 1, distribuciones: [distribucion] });
    fixture.detectChanges();

    expect(pagina.querySelector('title')!.textContent).toContain('Costado');
    expect(pagina.querySelector('title')!.textContent).toContain('(girada)');
  });
});
