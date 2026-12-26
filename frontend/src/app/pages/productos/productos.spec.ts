import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { tableroBlancoGrande, tableros } from '../../mocks/datos';
import { Catalogo } from '../../services/catalogo';
import { Productos } from './productos';

describe('Productos', () => {
  let fixture: ComponentFixture<Productos>;
  let componente: Productos;
  let pagina: HTMLElement;
  let catalogo: Catalogo;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    catalogo = TestBed.inject(Catalogo);
    vi.spyOn(catalogo, 'obtenerTableros').mockReturnValue(of(tableros));
    fixture = TestBed.createComponent(Productos);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
    fixture.detectChanges();
  });

  function nombres(): string[] {
    const textos: string[] = [];
    for (const producto of componente['visibles']()) {
      textos.push(producto.nombre);
    }
    return textos;
  }

  it('muestra una tarjeta por cada tipo y acabado', () => {
    expect(pagina.querySelectorAll('.tarjeta-tablero').length).toBe(3);
    expect(nombres()).toEqual(['Melamina blanco', 'Melamina roble natural', 'MDF crudo']);
  });

  it('junta los grosores y los formatos de cada producto', () => {
    const producto = componente['productos']()[0];

    expect(producto.grosores).toEqual([16, 19]);
    expect(producto.tableros.length).toBe(3);
    expect(componente['formatosDe'](producto).length).toBe(2);
  });

  it('no muestra los tableros inactivos', () => {
    const producto = componente['productos']()[2];

    expect(producto.tableros.length).toBe(1);
    expect(producto.grosores).toEqual([19]);
  });

  it('filtra por tipo', () => {
    componente['cambiarTipo'](2);
    expect(nombres()).toEqual(['MDF crudo']);

    componente['cambiarTipo'](2);
    expect(nombres().length).toBe(3);
  });

  it('filtra por grosor', () => {
    componente['cambiarGrosor'](4);
    expect(nombres()).toEqual(['Melamina blanco', 'MDF crudo']);

    componente['cambiarGrosor'](4);
    expect(nombres().length).toBe(3);
  });

  it('filtra por acabado y limpia los filtros', () => {
    componente['acabadoId'].set(2);
    expect(nombres()).toEqual(['Melamina roble natural']);

    componente['limpiar']();
    expect(nombres().length).toBe(3);
  });

  it('avisa si no hay resultados', () => {
    componente['cambiarTipo'](2);
    componente['acabadoId'].set(1);
    fixture.detectChanges();

    expect(nombres()).toEqual([]);
    expect(pagina.querySelectorAll('.tarjeta-tablero').length).toBe(0);
  });

  it('cuenta los productos de cada tipo', () => {
    expect(componente['contarProductos'](1)).toBe(2);
    expect(componente['contarProductos'](2)).toBe(1);
  });

  it('reparte los productos en páginas', () => {
    componente['cambiarPorPagina']('2');
    expect(componente['paginas']()).toEqual([1, 2]);
    expect(nombres().length).toBe(2);

    componente['pagina'].set(2);
    expect(nombres()).toEqual(['MDF crudo']);
  });

  it('vuelve a la primera página al filtrar', () => {
    componente['cambiarPorPagina']('1');
    componente['pagina'].set(3);
    componente['cambiarTipo'](1);

    expect(componente['pagina']()).toBe(1);
  });

  it('cambia el formato elegido de una tarjeta', () => {
    const producto = componente['productos']()[0];
    expect(componente['tableroElegido'](producto).id).toBe(1);

    componente['elegirFormato'](producto, tableroBlancoGrande);
    expect(componente['tableroElegido'](producto).id).toBe(3);
  });

  it('pide iniciar sesión si la API no deja ver el catálogo', () => {
    catalogo.sinSesion.set(true);
    vi.spyOn(catalogo, 'obtenerTableros').mockReturnValue(of([]));
    const otra = TestBed.createComponent(Productos);
    otra.detectChanges();

    expect(otra.nativeElement.querySelector('.aviso')).toBeTruthy();
    expect(otra.nativeElement.querySelector('.aviso--error')).toBeNull();
  });
});
