import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { AuthService } from '../core/auth.service';
import { UI } from '../core/ui';
import { CampaniaResumen } from './campania.model';
import { CampaniaService } from './campania.service';

@Component({
  selector: 'app-campania-listado',
  imports: [...UI, DatePipe],
  templateUrl: './campania-listado.html',
})
export class CampaniaListadoComponent {
  private servicio = inject(CampaniaService);
  auth = inject(AuthService);

  columnas = ['nombre', 'barrio', 'fechas', 'jornadas', 'encuestas', 'acciones'];
  campanias = signal<CampaniaResumen[]>([]);
  total = signal(0);
  pagina = signal(0);
  readonly porPagina = 20;
  filtro = '';

  constructor() {
    this.cargar();
  }

  cargar(pagina = 0): void {
    this.pagina.set(pagina);
    this.servicio.listar({ page: pagina, size: this.porPagina, q: this.filtro }).subscribe((p) => {
      this.campanias.set(p.content);
      this.total.set(p.total);
    });
  }

  eliminar(c: CampaniaResumen): void {
    if (confirm(`¿Eliminar la campaña "${c.nombre}" y sus jornadas?`)) {
      this.servicio.eliminar(c.id).subscribe(() => this.cargar());
    }
  }
}
