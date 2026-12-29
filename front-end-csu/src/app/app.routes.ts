import { Routes } from '@angular/router';
import { conRol } from './core/auth.guard';

export const routes: Routes = [
  { path: 'ingresar', loadComponent: () => import('./sesion/ingresar.component').then((m) => m.IngresarComponent) },
  { path: 'registro', loadComponent: () => import('./sesion/registro.component').then((m) => m.RegistroComponent) },
  { path: '', pathMatch: 'full', canActivate: [conRol()], loadComponent: () => import('./sesion/inicio.component').then((m) => m.InicioComponent) },
  { path: 'usuarios', canActivate: [conRol('ADMIN')], loadComponent: () => import('./usuarios/usuario-listado.component').then((m) => m.UsuarioListadoComponent) },
  { path: 'usuarios/nuevo', canActivate: [conRol('ADMIN')], loadComponent: () => import('./usuarios/usuario-formulario.component').then((m) => m.UsuarioFormularioComponent) },
  { path: 'usuarios/:id', canActivate: [conRol('ADMIN')], loadComponent: () => import('./usuarios/usuario-formulario.component').then((m) => m.UsuarioFormularioComponent) },
  { path: 'barrios', canActivate: [conRol('ADMIN')], loadComponent: () => import('./barrios/barrio-listado.component').then((m) => m.BarrioListadoComponent) },
  { path: 'barrios/nuevo', canActivate: [conRol('ADMIN')], loadComponent: () => import('./barrios/barrio-formulario.component').then((m) => m.BarrioFormularioComponent) },
  { path: 'barrios/:id', canActivate: [conRol('ADMIN')], loadComponent: () => import('./barrios/barrio-formulario.component').then((m) => m.BarrioFormularioComponent) },
  { path: 'organizaciones', canActivate: [conRol('ADMIN')], loadComponent: () => import('./organizaciones/organizacion-listado.component').then((m) => m.OrganizacionListadoComponent) },
  { path: 'organizaciones/nuevo', canActivate: [conRol('ADMIN')], loadComponent: () => import('./organizaciones/organizacion-formulario.component').then((m) => m.OrganizacionFormularioComponent) },
  { path: 'organizaciones/:id', canActivate: [conRol('ADMIN')], loadComponent: () => import('./organizaciones/organizacion-formulario.component').then((m) => m.OrganizacionFormularioComponent) },
  { path: 'encuestadores', canActivate: [conRol('ADMIN')], loadComponent: () => import('./encuestadores/encuestador-listado.component').then((m) => m.EncuestadorListadoComponent) },
  { path: 'encuestadores/nuevo', canActivate: [conRol('ADMIN')], loadComponent: () => import('./encuestadores/encuestador-formulario.component').then((m) => m.EncuestadorFormularioComponent) },
  { path: 'encuestadores/:id', canActivate: [conRol('ADMIN')], loadComponent: () => import('./encuestadores/encuestador-formulario.component').then((m) => m.EncuestadorFormularioComponent) },
  { path: 'campanias', canActivate: [conRol('ADMIN', 'SALUD')], loadComponent: () => import('./campanias/campania-listado.component').then((m) => m.CampaniaListadoComponent) },
  { path: 'campanias/nueva', canActivate: [conRol('ADMIN')], loadComponent: () => import('./campanias/campania-formulario.component').then((m) => m.CampaniaFormularioComponent) },
  { path: 'campanias/:id', canActivate: [conRol('ADMIN', 'SALUD')], loadComponent: () => import('./campanias/campania-detalle.component').then((m) => m.CampaniaDetalleComponent) },
  { path: 'campanias/:id/editar', canActivate: [conRol('ADMIN')], loadComponent: () => import('./campanias/campania-formulario.component').then((m) => m.CampaniaFormularioComponent) },
  { path: 'campanias/:campaniaId/jornadas/nueva', canActivate: [conRol('ADMIN')], loadComponent: () => import('./jornadas/jornada-formulario.component').then((m) => m.JornadaFormularioComponent) },
  { path: 'campanias/:campaniaId/jornadas/:id', canActivate: [conRol('ADMIN')], loadComponent: () => import('./jornadas/jornada-formulario.component').then((m) => m.JornadaFormularioComponent) },
  { path: 'analisis', canActivate: [conRol('SALUD')], loadComponent: () => import('./analisis/analisis.component').then((m) => m.AnalisisComponent) },
  { path: '**', redirectTo: '' },
];
