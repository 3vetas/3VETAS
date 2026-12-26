import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { administrador, cliente, operario } from '../../mocks/datos';
import { AuthService } from '../../services/auth';
import { Footer } from './footer';

describe('Footer', () => {
  let fixture: ComponentFixture<Footer>;
  let pagina: HTMLElement;
  let authService: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    authService = TestBed.inject(AuthService);
    fixture = TestBed.createComponent(Footer);
    pagina = fixture.nativeElement;
  });

  it('muestra el acceso si no hay sesión', () => {
    fixture.detectChanges();

    expect(pagina.querySelector('.pie__entorno')!.textContent).toContain('Acceso / registro');
    expect(pagina.textContent).toContain('Carrito y solicitud');
  });

  it('muestra la zona de cada rol', () => {
    authService.usuario.set(cliente);
    fixture.detectChanges();
    expect(pagina.querySelector('.pie__entorno')!.textContent).toContain('Modo cliente');

    authService.usuario.set(operario);
    fixture.detectChanges();
    expect(pagina.querySelector('.pie__entorno')!.textContent).toContain('Pantalla taller');

    authService.usuario.set(administrador);
    fixture.detectChanges();
    expect(pagina.querySelector('.pie__entorno')!.textContent).toContain('administración');
  });

  it('no enlaza al carrito si no es cliente', () => {
    authService.usuario.set(operario);
    fixture.detectChanges();

    expect(pagina.textContent).not.toContain('Carrito y solicitud');
  });
});
