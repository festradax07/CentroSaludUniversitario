import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { UI } from '../core/ui';
import { Organizacion } from '../organizaciones/organizacion.model';
import { OrganizacionService } from '../organizaciones/organizacion.service';
import { UsuarioRequest } from './usuario.model';
import { UsuarioService } from './usuario.service';

@Component({
  selector: 'app-usuario-formulario',
  imports: UI,
  templateUrl: './usuario-formulario.html',
})
export class UsuarioFormularioComponent {
  private servicio = inject(UsuarioService);
  private router = inject(Router);

  /** Viene de la ruta; sin id, es un alta. */
  id = input(undefined, { transform: numberAttribute });
  organizaciones = signal<Organizacion[]>([]);
  datos = signal<UsuarioRequest>({
    nombre: '', apellido: '', dni: null, telefono: null, username: '', password: '', email: '',
    rol: 'SALUD', matricula: null, organizacionSocialId: null,
  });

  constructor() {
    inject(OrganizacionService).listar().subscribe((o) => this.organizaciones.set(o));
  }

  ngOnInit(): void {
    const id = this.id();
    if (!id) return;
    this.servicio.obtener(id).subscribe((u) =>
      this.datos.set({
        nombre: u.nombre, apellido: u.apellido, dni: u.dni ?? null, telefono: u.telefono ?? null,
        username: u.username, password: '', email: u.email, rol: u.rol, matricula: u.matricula ?? null,
        organizacionSocialId: u.organizacionSocial?.id ?? null,
      }),
    );
  }

  guardar(): void {
    const { password, ...resto } = this.datos();
    // Al editar, una contraseña vacía significa "dejar la que está".
    this.servicio.guardar(password ? { ...resto, password } : resto, this.id() || undefined)
      .subscribe(() => this.router.navigate(['/usuarios']));
  }
}
