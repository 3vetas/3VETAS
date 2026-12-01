import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { ProductoDetalle } from './producto-detalle';

describe('ProductoDetalle', () => {
  let harness: RouterTestingHarness;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter(
          [{ path: 'productos/:id', component: ProductoDetalle }],
          withComponentInputBinding(),
        ),
      ],
    });
    harness = await RouterTestingHarness.create();
  });

  function titulo(): string {
    return harness.routeNativeElement?.querySelector('h1')?.textContent ?? '';
  }

  it('muestra el tablero de la ruta y cambia al navegar a otro tablero', async () => {
    await harness.navigateByUrl('/productos/2', ProductoDetalle);
    expect(titulo()).toContain('Melamina blanco 16 mm');

    await harness.navigateByUrl('/productos/4', ProductoDetalle);
    expect(titulo()).toContain('Melamina blanco 19 mm');
  });

  it('enlaza cada grosor a su tablero y marca el actual', async () => {
    await harness.navigateByUrl('/productos/2', ProductoDetalle);

    const enlaces = harness
      .routeNativeElement!.querySelectorAll('.ficha-tablero__opciones')[0]
      .querySelectorAll('a');
    const rutas: (string | null)[] = [];
    const actuales: (string | null)[] = [];
    for (const enlace of enlaces) {
      rutas.push(enlace.getAttribute('href'));
      actuales.push(enlace.getAttribute('aria-current'));
    }

    expect(rutas).toEqual(['/productos/2', '/productos/4']);
    expect(actuales).toEqual(['page', null]);
  });

  it('avisa si no existe el tablero', async () => {
    await harness.navigateByUrl('/productos/99');

    expect(titulo()).toContain('Tablero no encontrado');
    expect(harness.routeNativeElement?.textContent).toContain('No existe el tablero 99');
  });
});
