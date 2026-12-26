import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { cliente, tableros } from '../../mocks/datos';
import { AuthService } from '../../services/auth';
import { Catalogo } from '../../services/catalogo';
import { Inicio } from './inicio';

describe('Inicio', () => {
  let fixture: ComponentFixture<Inicio>;
  let componente: Inicio;
  let catalogo: Catalogo;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    catalogo = TestBed.inject(Catalogo);
    vi.spyOn(catalogo, 'obtenerTableros').mockReturnValue(of(tableros));
    fixture = TestBed.createComponent(Inicio);
    componente = fixture.componentInstance;
  });

  it('muestra tres familias fijas si no hay sesión', () => {
    fixture.detectChanges();
    const nombres = fixture.nativeElement.querySelectorAll('.materiales__nombre');

    expect(nombres.length).toBe(3);
    expect(nombres[0].textContent).toBe('Melamina');
    expect(catalogo.obtenerTableros).not.toHaveBeenCalled();
  });

  it('muestra las familias del catálogo si hay sesión', () => {
    TestBed.inject(AuthService).usuario.set(cliente);
    fixture.detectChanges();
    const familias = componente['familias']();

    expect(familias.length).toBe(2);
    expect(familias[0].nombre).toBe('Melamina');
    expect(familias[0].precioDesde).toBe(35);
    expect(familias[0].grosores).toBe('16 a 19 mm');
    expect(familias[0].acabados).toEqual(['Blanco', 'Roble natural']);
  });

  it('no cuenta los tableros inactivos', () => {
    TestBed.inject(AuthService).usuario.set(cliente);
    fixture.detectChanges();

    expect(componente['referencias']()).toBe(5);
    expect(componente['familias']()[1].precioDesde).toBe(34);
    expect(componente['familias']()[1].grosores).toBe('19 mm');
  });
});
