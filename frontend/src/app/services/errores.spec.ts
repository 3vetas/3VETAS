import { HttpErrorResponse } from '@angular/common/http';

import { mensajeDeError } from './errores';

describe('mensajeDeError', () => {
  it('devuelve el mensaje de la API', () => {
    const error = new HttpErrorResponse({ status: 409, error: { message: 'Stock insuficiente' } });

    expect(mensajeDeError(error)).toBe('Stock insuficiente');
  });

  it('junta los errores de cada campo si es un 400', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: {
        message: 'Datos no válidos',
        data: { nombre: 'El nombre es obligatorio', cp: 'El código postal no es válido' },
      },
    });

    expect(mensajeDeError(error)).toBe('El nombre es obligatorio. El código postal no es válido.');
  });

  it('devuelve el mensaje general si el 400 no trae campos', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: { message: 'Datos no válidos', data: {} },
    });

    expect(mensajeDeError(error)).toBe('Datos no válidos');
  });

  it('avisa de que no hay conexión si no viene ningún mensaje', () => {
    const texto = 'No se ha podido conectar con el servidor. Inténtalo más tarde.';

    expect(mensajeDeError(new HttpErrorResponse({ status: 0 }))).toBe(texto);
    expect(mensajeDeError(new Error('fallo'))).toBe(texto);
  });
});
