import { RenderMode, ServerRoute } from '@angular/ssr';

// Todo se dibuja en el navegador: las pantallas dependen de la sesión, que el servidor no conoce.
export const serverRoutes: ServerRoute[] = [{ path: '**', renderMode: RenderMode.Client }];
