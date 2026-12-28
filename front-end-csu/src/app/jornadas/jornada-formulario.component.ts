import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Zona } from '../barrios/barrio.model';
import { ZonaService } from '../barrios/zona.service';
import { Campania } from '../campanias/campania.model';
import { CampaniaService } from '../campanias/campania.service';
import { UI } from '../core/ui';
import { JornadaRequest } from './jornada.model';
import { JornadaService } from './jornada.service';

@Component({
  selector: 'app-jornada-formulario',
  imports: UI,
  templateUrl: './jornada-formulario.html',
})
export class JornadaFormularioComponent {
  private servicio = inject(JornadaService);
  private campaniaService = inject(CampaniaService);
  private zonaService = inject(ZonaService);
  private router = inject(Router);

  campaniaId = input.required({ transform: numberAttribute });
  id = input(undefined, { transform: numberAttribute });
  campania = signal<Campania | null>(null);
  zonas = signal<Zona[]>([]);
  datos = signal<JornadaRequest>({
    campaniaId: 0, fecha: '', horaInicio: '', horaFin: '', zonaIds: [], encuestadorIds: [],
  });

  ngOnInit(): void {
    this.campaniaService.obtener(this.campaniaId()).subscribe((c) => {
      this.campania.set(c);
      this.zonaService.listar().subscribe((z) => this.zonas.set(z.filter((zona) => zona.barrio.id === c.barrio.id)));
    });
    const id = this.id();
    if (!id) return;
    this.servicio.obtener(id).subscribe((j) =>
      this.datos.set({
        campaniaId: j.campania.id, fecha: j.fecha, horaInicio: j.horaInicio, horaFin: j.horaFin,
        zonaIds: j.zonas.map((z) => z.id), encuestadorIds: j.encuestadores.map((e) => e.id),
      }),
    );
  }

  guardar(): void {
    this.servicio.guardar({ ...this.datos(), campaniaId: this.campaniaId() }, this.id() || undefined)
      .subscribe(() => this.router.navigate(['/campanias', this.campaniaId()]));
  }
}
