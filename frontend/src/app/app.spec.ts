import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { App } from './app';
import { AuthService } from './services/auth';

describe('App', () => {
  it('muestra la cabecera y el pie y comprueba la sesión', () => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const authService = TestBed.inject(AuthService);
    vi.spyOn(authService, 'comprobarSesion').mockReturnValue(of(null));

    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const pagina: HTMLElement = fixture.nativeElement;

    expect(pagina.querySelector('app-header')).toBeTruthy();
    expect(pagina.querySelector('app-footer')).toBeTruthy();
    expect(authService.comprobarSesion).toHaveBeenCalled();
  });
});
