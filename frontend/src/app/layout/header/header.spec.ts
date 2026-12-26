import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { administrador, cliente, lineaCarrito, operario } from '../../mocks/datos';
import { AuthService } from '../../services/auth';
import { CarritoService } from '../../services/carrito';
import { Header } from './header';

describe('Header', () => {
  let fixture: ComponentFixture<Header>;
  let pagina: HTMLElement;
  let authService: AuthService;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    authService = TestBed.inject(AuthService);
    fixture = TestBed.createComponent(Header);
    pagina = fixture.nativeElement;
  });

  it('enlaza al login si no hay sesión', () => {
    fixture.detectChanges();

    expect(pagina.querySelector('.cabecera__area')!.getAttribute('href')).toBe('/login');
    expect(pagina.querySelector('.cabecera__carrito')).toBeTruthy();
  });

  it('muestra el nombre del cliente y enlaza a sus pedidos', () => {
    authService.usuario.set(cliente);
    fixture.detectChanges();

    expect(pagina.querySelector('.cabecera__nombre')!.textContent).toContain('Ana Martínez');
    expect(pagina.querySelector('.cabecera__rol')!.textContent).toContain('Área cliente');
    expect(pagina.querySelector('.cabecera__area')!.getAttribute('href')).toBe('/pedidos');
  });

  it('no muestra el carrito a producción', () => {
    authService.usuario.set(operario);
    fixture.detectChanges();

    expect(pagina.querySelector('.cabecera__carrito')).toBeNull();
    expect(pagina.querySelector('.cabecera__rol')!.textContent).toContain('Pantalla de taller');
    expect(pagina.querySelector('.cabecera__area')!.getAttribute('href')).toBe('/admin');
  });

  it('muestra Administración al administrador', () => {
    authService.usuario.set(administrador);
    fixture.detectChanges();

    expect(pagina.querySelector('.cabecera__rol')!.textContent).toContain('Administración');
  });

  it('cuenta los proyectos del carrito', () => {
    fixture.detectChanges();
    expect(pagina.querySelector('.cabecera__contador')).toBeNull();

    TestBed.inject(CarritoService).anadir(lineaCarrito);
    fixture.detectChanges();
    expect(pagina.querySelector('.cabecera__contador')!.textContent).toBe('1');
  });
});
