import { Component, inject, signal } from '@angular/core';
import { AuthService } from '../core/auth.service';
import { UI } from '../core/ui';
import { Usuario } from './usuario.model';
import { UsuarioService } from './usuario.service';

@Component({
  selector: 'app-usuario-listado',
  imports: UI,
  templateUrl: './usuario-listado.html',
})
export class UsuarioListadoComponent {
  private servicio = inject(UsuarioService);
  auth = inject(AuthService);

  columnas = ['username', 'email', 'rol', 'estado', 'acciones'];
  usuarios = signal<Usuario[]>([]);
  total = signal(0);
  pagina = signal(0);
  readonly porPagina = 20;
  filtro = '';
  estado: '' | 'true' | 'false' = '';

  constructor() {
    this.cargar();
  }

  cargar(pagina = 0): void {
    this.pagina.set(pagina);
    this.servicio
      .listar({ page: pagina, size: this.porPagina, q: this.filtro, ...(this.estado && { habilitado: this.estado }) })
      .subscribe((p) => {
        this.usuarios.set(p.content);
        this.total.set(p.total);
      });
  }

  cambiarEstado(u: Usuario): void {
    this.servicio.cambiarEstado(u.id, !u.enabled).subscribe(() => this.cargar(this.pagina()));
  }

  eliminar(u: Usuario): void {
    if (confirm(`¿Eliminar a ${u.username}?`)) {
      this.servicio.eliminar(u.id).subscribe(() => this.cargar());
    }
  }
}
