import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Barrio } from '../barrios/barrio.model';
import { BarrioService } from '../barrios/barrio.service';
import { UI } from '../core/ui';
import { Encuestador, GENEROS, OCUPACIONES } from './encuestador.model';
import { EncuestadorService } from './encuestador.service';

@Component({
  selector: 'app-encuestador-formulario',
  imports: UI,
  templateUrl: './encuestador-formulario.html',
})
export class EncuestadorFormularioComponent {
  private servicio = inject(EncuestadorService);
  private router = inject(Router);

  id = input(undefined, { transform: numberAttribute });
  generos = Object.entries(GENEROS);
  ocupaciones = Object.entries(OCUPACIONES);
  barrios = signal<Barrio[]>([]);
  barrioId: number | null = null;
  datos = signal<Encuestador>({
    nombre: '', apellido: '', dni: null, telefono: null, horasTrabajadas: 0, fechaNacimiento: null, genero: null, ocupacion: null,
  });

  constructor() {
    inject(BarrioService).listar().subscribe((b) => this.barrios.set(b));
  }

  ngOnInit(): void {
    const id = this.id();
    if (!id) return;
    this.servicio.obtener(id).subscribe((e) => {
      this.barrioId = e.barrio?.id ?? null;
      this.datos.set(e);
    });
  }

  guardar(): void {
    const { edad, ...resto } = this.datos();
    const datos = {
      ...resto,
      fechaNacimiento: resto.fechaNacimiento || null,
      horasTrabajadas: resto.horasTrabajadas ?? 0,
      barrio: this.barrioId ? { id: this.barrioId } : null,
    };
    this.servicio.guardar(datos, this.id() || undefined).subscribe(() => this.router.navigate(['/encuestadores']));
  }
}
