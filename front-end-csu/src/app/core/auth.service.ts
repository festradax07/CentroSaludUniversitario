import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Rol, Usuario } from '../usuarios/usuario.model';

interface Sesion {
  accessToken: string;
  usuario: Usuario;
}

export interface Registro {
  nombre: string;
  apellido: string;
  dni: number | null;
  telefono: number | null;
  username: string;
  password: string;
  email: string;
  rol: Rol;
  matricula: number | null;
}

const CLAVE = 'csu-sesion';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private url = `${environment.apiUrl}/auth`;
  private sesion = signal<Sesion | null>(leerSesion());

  readonly usuario = computed(() => this.sesion()?.usuario ?? null);
  readonly token = computed(() => this.sesion()?.accessToken ?? null);

  ingresar(identity: string, password: string): Observable<Sesion> {
    return this.http.post<Sesion>(`${this.url}/login`, { identity, password }).pipe(
      tap((s) => {
        localStorage.setItem(CLAVE, JSON.stringify(s));
        this.sesion.set(s);
      }),
    );
  }

  registrar(datos: Registro): Observable<{ mensaje: string }> {
    return this.http.post<{ mensaje: string }>(`${this.url}/registro`, datos);
  }

  /** El token no se guarda en el servidor: cerrar sesión es descartarlo. */
  salir(): void {
    localStorage.removeItem(CLAVE);
    this.sesion.set(null);
    this.router.navigate(['/ingresar']);
  }

  tieneRol(...roles: Rol[]): boolean {
    const rol = this.usuario()?.rol;
    return !!rol && roles.includes(rol);
  }
}

function leerSesion(): Sesion | null {
  if (typeof localStorage === 'undefined') return null;
  try {
    return JSON.parse(localStorage.getItem(CLAVE) ?? 'null');
  } catch {
    return null;
  }
}
