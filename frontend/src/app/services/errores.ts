import { HttpErrorResponse } from '@angular/common/http';

export function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.error && error.error.message) {
    if (error.status === 400 && error.error.data) {
      const mensajes: string[] = [];
      for (const campo in error.error.data) {
        mensajes.push(error.error.data[campo]);
      }
      if (mensajes.length > 0) {
        return mensajes.join('. ') + '.';
      }
    }
    return error.error.message;
  }
  return 'No se ha podido conectar con el servidor. Inténtalo más tarde.';
}
