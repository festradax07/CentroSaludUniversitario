import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Rol } from '../usuarios/usuario.model';
import { AuthService } from './auth.service';

/** Sin sesión manda a ingresar. Es solo comodidad: quien controla los permisos de verdad es la API. */
export const conRol = (...roles: Rol[]): CanActivateFn => () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.usuario()) return router.createUrlTree(['/ingresar']);
  return !roles.length || auth.tieneRol(...roles) || router.createUrlTree(['/']);
};
