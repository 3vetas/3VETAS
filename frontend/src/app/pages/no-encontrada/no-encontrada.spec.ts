import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { routes } from '../../app.routes';

describe('NoEncontrada', () => {
  it('se muestra si la dirección no existe', async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter(routes, withComponentInputBinding())],
    });
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/hola');

    const titulo = harness.routeNativeElement!.querySelector('h1')!;
    expect(titulo.textContent).toContain('Página no encontrada');
    expect(TestBed.inject(Router).url).toBe('/hola');
  });
});
