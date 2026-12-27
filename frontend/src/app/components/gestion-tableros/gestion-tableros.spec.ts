import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import {
  administrador,
  esperar,
  opciones,
  operario,
  respuesta,
  tableroBlanco,
  tableros,
} from '../../mocks/datos';
import { AuthService } from '../../services/auth';
import { Catalogo } from '../../services/catalogo';
import { GestionTableros } from './gestion-tableros';

describe('GestionTableros', () => {
  let fixture: ComponentFixture<GestionTableros>;
  let componente: GestionTableros;
  let pagina: HTMLElement;
  let catalogo: Catalogo;

  const datos = {
    tipoTableroId: '1',
    acabadoId: '1',
    formatoId: '1',
    grosorId: '2',
    referencia: 'NUEVO',
    descripcion: '',
    precioTablero: 25.5,
    activo: true,
  };

  beforeEach(() => {
    catalogo = TestBed.inject(Catalogo);
    vi.spyOn(catalogo, 'obtenerTableros').mockReturnValue(of(tableros));
    vi.spyOn(catalogo, 'obtenerOpciones').mockReturnValue(of(opciones));
    vi.spyOn(catalogo, 'crearTablero').mockReturnValue(of(respuesta(tableroBlanco)));
    vi.spyOn(catalogo, 'cambiarTablero').mockReturnValue(of(respuesta(tableroBlanco)));
    TestBed.inject(AuthService).usuario.set(administrador);

    fixture = TestBed.createComponent(GestionTableros);
    componente = fixture.componentInstance;
    pagina = fixture.nativeElement;
    fixture.detectChanges();
  });

  async function guardar(): Promise<void> {
    fixture.detectChanges();
    const boton = pagina.querySelector('form button[type="submit"]') as HTMLButtonElement;
    boton.click();
    await esperar(fixture);
  }

  it('agrupa los tableros por tipo', () => {
    const grupos = componente['grupos']();

    expect(grupos.length).toBe(2);
    expect(grupos[0].nombre).toBe('Melamina');
    expect(grupos[0].tableros.length).toBe(4);
    expect(grupos[0].grosores).toEqual([16, 19]);
    expect(grupos[0].acabados).toEqual(['Blanco', 'Roble natural']);
    expect(grupos[0].precioDesde).toBe(35);
    expect(grupos[0].stock).toBe(38);
  });

  it('abre y cierra un grupo', () => {
    componente['abrirGrupo'](1);
    expect(componente['estaAbierto'](1)).toBe(true);
    expect(componente['estaAbierto'](2)).toBe(false);

    componente['abrirGrupo'](1);
    expect(componente['estaAbierto'](1)).toBe(false);
  });

  it('solo deja editar al administrador', () => {
    componente['abrirGrupo'](1);
    fixture.detectChanges();
    expect(pagina.textContent).toContain('Editar');

    TestBed.inject(AuthService).usuario.set(operario);
    fixture.detectChanges();
    expect(pagina.textContent).not.toContain('Editar');
  });

  it('crea un tablero', async () => {
    let avisado = false;
    componente.guardado.subscribe(() => {
      avisado = true;
    });
    componente['nuevo']();
    componente['datos'].set(datos);
    await guardar();

    expect(catalogo.crearTablero).toHaveBeenCalledWith({
      tipoTableroId: 1,
      acabadoId: 1,
      formatoId: 1,
      grosorId: 2,
      referencia: 'NUEVO',
      descripcion: '',
      precioTablero: 25.5,
      activo: true,
    });
    expect(avisado).toBe(true);
    expect(pagina.textContent).toContain('Tablero NUEVO añadido al catálogo.');
  });

  it('no crea el tablero si faltan datos', async () => {
    componente['nuevo']();
    await guardar();

    expect(catalogo.crearTablero).not.toHaveBeenCalled();
    expect(pagina.textContent).toContain('Elige el tipo de tablero.');
    expect(pagina.textContent).toContain('Escribe el precio.');
  });

  it('no acepta precios negativos ni con más de 2 decimales', () => {
    componente['datos'].set({ ...datos, precioTablero: -1 });
    expect(componente['tableroForm']().valid()).toBe(false);

    componente['datos'].set({ ...datos, precioTablero: 10.555 });
    expect(componente['tableroForm']().valid()).toBe(false);

    componente['datos'].set({ ...datos, precioTablero: 10.55 });
    expect(componente['tableroForm']().valid()).toBe(true);
  });

  it('edita un tablero', async () => {
    componente['editar'](tableroBlanco);
    expect(componente['datos']().referencia).toBe('MEL-U-100-16-2440');
    await guardar();

    expect(vi.mocked(catalogo.cambiarTablero).mock.calls[0][0]).toBe(1);
    expect(pagina.textContent).toContain('Tablero MEL-U-100-16-2440 guardado.');
  });

  it('avisa si la referencia ya existe', async () => {
    const error = new HttpErrorResponse({ status: 409, error: { message: 'Conflicto' } });
    vi.spyOn(catalogo, 'crearTablero').mockReturnValue(throwError(() => error));
    componente['nuevo']();
    componente['datos'].set(datos);
    await guardar();

    expect(componente['errorApi']()).toBe('Ya hay un tablero con la referencia NUEVO.');
    expect(componente['formularioAbierto']()).toBe(true);
  });
});
