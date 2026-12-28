import { Component, inject, signal } from '@angular/core';
import { UI } from '../core/ui';
import { Barrio } from './barrio.model';
import { BarrioService } from './barrio.service';

@Component({
  selector: 'app-barrio-listado',
  imports: UI,
  templateUrl: './barrio-listado.html',
})
export class BarrioListadoComponent {
  private servicio = inject(BarrioService);

  columnas = ['nombre', 'informacion', 'acciones'];
  elementos = signal<Barrio[]>([]);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.servicio.listar().subscribe((e) => this.elementos.set(e));
  }

  eliminar(e: Barrio): void {
    if (confirm(`¿Eliminar "${e.nombre}"?`)) {
      this.servicio.eliminar(e.id!).subscribe(() => this.cargar());
    }
  }
}
