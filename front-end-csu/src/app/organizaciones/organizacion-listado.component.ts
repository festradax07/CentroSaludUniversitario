import { Component, inject, signal } from '@angular/core';
import { UI } from '../core/ui';
import { Organizacion } from './organizacion.model';
import { OrganizacionService } from './organizacion.service';

@Component({
  selector: 'app-organizacion-listado',
  imports: UI,
  templateUrl: './organizacion-listado.html',
})
export class OrganizacionListadoComponent {
  private servicio = inject(OrganizacionService);

  columnas = ['nombre', 'domicilio', 'barrio', 'actividad', 'acciones'];
  elementos = signal<Organizacion[]>([]);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.servicio.listar().subscribe((e) => this.elementos.set(e));
  }

  eliminar(e: Organizacion): void {
    if (confirm(`¿Eliminar "${e.nombre}"?`)) {
      this.servicio.eliminar(e.id!).subscribe(() => this.cargar());
    }
  }
}
