import { mdf, tableroBlanco, tableroMdf, tableroRoble } from '../mocks/datos';
import { imagenDelTablero } from './imagenes';

describe('imagenDelTablero', () => {
  it('devuelve la imagen según el tipo y el acabado', () => {
    expect(imagenDelTablero(tableroBlanco)).toBe('/images/materiales/melamina.jpg');
    expect(imagenDelTablero(tableroRoble)).toBe('/images/materiales/melamina-roble.jpg');
    expect(imagenDelTablero(tableroMdf)).toBe('/images/materiales/mdf.jpg');
  });

  it('devuelve null si no hay imagen para ese tablero', () => {
    const tablero = { ...tableroBlanco, tipoTablero: mdf };

    expect(imagenDelTablero(tablero)).toBeNull();
  });
});
