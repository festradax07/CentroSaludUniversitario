import { Component, inject, signal } from '@angular/core';
import { UI } from '../core/ui';
import { Encuestador } from './encuestador.model';
import { EncuestadorService } from './encuestador.service';

@Component({
  selector: 'app-encuestador-listado',
  imports: UI,
  templateUrl: './encuestador-listado.html',
})
export class EncuestadorListadoComponent {
  private servicio = inject(EncuestadorService);

  columnas = ['nombre', 'dni', 'edad', 'barrio', 'acciones'];
  elementos = signal<Encuestador[]>([]);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.servicio.listar().subscribe((e) => this.elementos.set(e));
  }

  eliminar(e: Encuestador): void {
    if (confirm(`¿Eliminar "${e.nombre}"?`)) {
      this.servicio.eliminar(e.id!).subscribe(() => this.cargar());
    }
  }
}
