import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { direccionEnvio, direccionFacturacion, esperar, respuesta } from '../../mocks/datos';
import { UsuariosService } from '../../services/usuarios';
import { MisDirecciones } from './mis-direcciones';

describe('MisDirecciones', () => {
  let fixture: ComponentFixture<MisDirecciones>;
  let componente: MisDirecciones;
  let pagina: HTMLElement;
  let usuariosService: UsuariosService;

  beforeEach(() => {
    usuariosService = TestBed.inject(UsuariosService);
    vi.spyOn(usuariosService, 'obtenerMisDirecciones').mockReturnValue(
      of([direccionEnvio, direccionFacturacion]),
    );
    fixture = TestBed.createComponent(MisDirecciones);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
  });

  async function guardar(): Promise<void> {
    const boton = pagina.querySelector('form button[type="submit"]') as HTMLButtonElement;
    boton.click();
    await esperar(fixture);
  }

  it('muestra las direcciones', () => {
    fixture.detectChanges();
    const tarjetas = pagina.querySelectorAll('.direcciones__tarjeta');

    expect(tarjetas.length).toBe(2);
    expect(tarjetas[0].textContent).toContain('Envío');
    expect(tarjetas[0].textContent).toContain('Calle Mayor 12');
    expect(tarjetas[1].textContent).toContain('Facturación');
  });

  it('avisa si no hay direcciones', () => {
    vi.spyOn(usuariosService, 'obtenerMisDirecciones').mockReturnValue(of([]));
    fixture.detectChanges();

    expect(pagina.textContent).toContain('Todavía no tienes direcciones');
  });

  it('avisa si no se pueden cargar', () => {
    vi.spyOn(usuariosService, 'obtenerMisDirecciones').mockReturnValue(
      throwError(() => new Error()),
    );
    fixture.detectChanges();

    expect(pagina.textContent).toContain('No se han podido cargar tus direcciones');
  });

  it('crea una dirección nueva', async () => {
    vi.spyOn(usuariosService, 'crearDireccion').mockReturnValue(of(respuesta(direccionEnvio)));
    fixture.detectChanges();
    componente['nueva']();
    componente['datos'].set({
      tipo: 'envio',
      direccion: ' Calle Nueva 3 ',
      cp: '48002',
      municipio: 'Bilbao',
      provincia: 'Bizkaia',
      pais: 'España',
    });
    fixture.detectChanges();
    await guardar();

    expect(usuariosService.crearDireccion).toHaveBeenCalledWith({
      tipo: 'envio',
      direccion: 'Calle Nueva 3',
      cp: '48002',
      municipio: 'Bilbao',
      provincia: 'Bizkaia',
      pais: 'España',
    });
    expect(componente['formularioAbierto']()).toBe(false);
  });

  it('no guarda si el código postal está mal', async () => {
    vi.spyOn(usuariosService, 'cambiarDireccion');
    fixture.detectChanges();
    componente['editar'](direccionEnvio);
    componente['datos'].set({ ...componente['datos'](), cp: '123' });
    fixture.detectChanges();
    await guardar();

    expect(usuariosService.cambiarDireccion).not.toHaveBeenCalled();
    expect(pagina.textContent).toContain('El código postal tiene que tener 5 números.');
  });

  it('edita una dirección', async () => {
    vi.spyOn(usuariosService, 'cambiarDireccion').mockReturnValue(of(respuesta(direccionEnvio)));
    fixture.detectChanges();
    componente['editar'](direccionEnvio);
    fixture.detectChanges();
    expect(pagina.querySelector('h3')!.textContent).toContain('Editar dirección');
    await guardar();

    expect(vi.mocked(usuariosService.cambiarDireccion).mock.calls[0][0]).toBe(31);
  });

  it('borra una dirección solo si se confirma', async () => {
    vi.spyOn(usuariosService, 'borrarDireccion').mockReturnValue(of(respuesta(undefined)));
    fixture.detectChanges();

    vi.spyOn(window, 'confirm').mockReturnValue(false);
    await componente['borrar'](direccionEnvio);
    expect(usuariosService.borrarDireccion).not.toHaveBeenCalled();

    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await componente['borrar'](direccionEnvio);
    expect(usuariosService.borrarDireccion).toHaveBeenCalledWith(31);
  });

  it('explica que no se puede borrar una dirección usada en un pedido', async () => {
    const error = new HttpErrorResponse({ status: 409, error: { message: 'Conflicto' } });
    vi.spyOn(usuariosService, 'borrarDireccion').mockReturnValue(throwError(() => error));
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    fixture.detectChanges();
    await componente['borrar'](direccionEnvio);

    expect(componente['errorApi']()).toContain('ya se ha usado en un pedido');
  });
});
