import { provideHttpClient, withInterceptors, withXsrfConfiguration } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding, withInMemoryScrolling } from '@angular/router';
import { routes } from './app.routes';
import { sesionCaducadaInterceptor } from './interceptors/sesion-caducada';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(
      routes,
      // Pasa los parámetros de la ruta, como el :id de /pedido/:id, a los input() del componente.
      withComponentInputBinding(),
      // Hace scroll a los fragmentos, como en el menú lateral del panel (/admin#pedidos).
      withInMemoryScrolling({ anchorScrolling: 'enabled', scrollPositionRestoration: 'enabled' }),
    ),
    provideHttpClient(
      withXsrfConfiguration({ cookieName: 'XSRF-TOKEN', headerName: 'X-XSRF-TOKEN' }),
      withInterceptors([sesionCaducadaInterceptor]),
    ),
  ],
};
