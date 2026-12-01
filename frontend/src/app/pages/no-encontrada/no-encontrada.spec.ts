import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { routes } from '../../app.routes';

describe('NoEncontrada', () => {
  let harness: RouterTestingHarness;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter(routes, withComponentInputBinding())],
    });
    harness = await RouterTestingHarness.create();
  });

  function titulo(): string {
    return harness.routeNativeElement?.querySelector('h1')?.textContent ?? '';
  }

  it('se muestra si la dirección no existe, sin cambiar la dirección', async () => {
    await harness.navigateByUrl('/hola');

    expect(titulo()).toContain('Página no encontrada');
    expect(TestBed.inject(Router).url).toBe('/hola');
  });

  it('se muestra si el pedido no existe', async () => {
    await harness.navigateByUrl('/pedido/999');

    expect(titulo()).toContain('Página no encontrada');
  });
});
