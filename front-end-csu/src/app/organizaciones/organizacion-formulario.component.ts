import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Barrio } from '../barrios/barrio.model';
import { BarrioService } from '../barrios/barrio.service';
import { UI } from '../core/ui';
import { Organizacion } from './organizacion.model';
import { OrganizacionService } from './organizacion.service';

@Component({
  selector: 'app-organizacion-formulario',
  imports: UI,
  templateUrl: './organizacion-formulario.html',
})
export class OrganizacionFormularioComponent {
  private servicio = inject(OrganizacionService);
  private router = inject(Router);

  id = input(undefined, { transform: numberAttribute });
  barrios = signal<Barrio[]>([]);
  barrioId: number | null = null;
  datos = signal<Organizacion>({ nombre: '', domicilio: '', actividadPrincipal: '' });

  constructor() {
    inject(BarrioService).listar().subscribe((b) => this.barrios.set(b));
  }

  ngOnInit(): void {
    const id = this.id();
    if (!id) return;
    this.servicio.obtener(id).subscribe((o) => {
      this.barrioId = o.barrio?.id ?? null;
      this.datos.set(o);
    });
  }

  guardar(): void {
    const datos = { ...this.datos(), barrio: this.barrioId ? { id: this.barrioId } : null };
    this.servicio.guardar(datos, this.id() || undefined).subscribe(() => this.router.navigate(['/organizaciones']));
  }
}
