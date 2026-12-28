import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Barrio } from '../barrios/barrio.model';
import { BarrioService } from '../barrios/barrio.service';
import { UI } from '../core/ui';
import { Encuestador } from '../encuestadores/encuestador.model';
import { EncuestadorService } from '../encuestadores/encuestador.service';
import { Organizacion } from '../organizaciones/organizacion.model';
import { OrganizacionService } from '../organizaciones/organizacion.service';
import { CampaniaRequest } from './campania.model';
import { CampaniaService } from './campania.service';

@Component({
  selector: 'app-campania-formulario',
  imports: UI,
  templateUrl: './campania-formulario.html',
})
export class CampaniaFormularioComponent {
  private servicio = inject(CampaniaService);
  private router = inject(Router);

  id = input(undefined, { transform: numberAttribute });
  barrios = signal<Barrio[]>([]);
  organizaciones = signal<Organizacion[]>([]);
  encuestadores = signal<Encuestador[]>([]);
  datos = signal<CampaniaRequest>({
    nombre: '', fechaInicio: '', fechaFin: '', barrioId: null, organizacionSocialId: null, encuestadorIds: [],
  });

  constructor() {
    inject(BarrioService).listar().subscribe((b) => this.barrios.set(b));
    inject(OrganizacionService).listar().subscribe((o) => this.organizaciones.set(o));
    inject(EncuestadorService).listar().subscribe((e) => this.encuestadores.set(e));
  }

  ngOnInit(): void {
    const id = this.id();
    if (!id) return;
    this.servicio.obtener(id).subscribe((c) =>
      this.datos.set({
        nombre: c.nombre, fechaInicio: c.fechaInicio, fechaFin: c.fechaFin, barrioId: c.barrio.id,
        organizacionSocialId: c.organizacionSocial?.id ?? null, encuestadorIds: c.encuestadores.map((e) => e.id),
      }),
    );
  }

  guardar(): void {
    const id = this.id() || undefined;
    this.servicio.guardar(this.datos(), id).subscribe((r) =>
      // Al crear, la API devuelve el id: se sigue en el detalle para cargar las jornadas.
      this.router.navigate(['/campanias', id ?? (r as { id: number }).id]),
    );
  }
}
