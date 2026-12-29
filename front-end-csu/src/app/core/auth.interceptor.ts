import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

/** Agrega el token a los pedidos a la API y muestra sus errores en un solo lugar. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(environment.apiUrl)) return next(req);

  const auth = inject(AuthService);
  const avisos = inject(MatSnackBar);
  const token = auth.token();
  const pedido = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(pedido).pipe(
    catchError((e: HttpErrorResponse) => {
      const mensaje =
        e.status === 0 ? 'No se pudo conectar con el servidor' : (e.error?.error ?? 'Ocurrió un error inesperado');
      avisos.open(mensaje, 'Cerrar', { duration: 8000 });
      // Un 401 en el ingreso es una contraseña mal escrita, no una sesión vencida.
      if (e.status === 401 && token && !req.url.endsWith('/auth/login')) auth.salir();
      return throwError(() => e);
    }),
  );
};
