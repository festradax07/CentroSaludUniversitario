import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { UI } from '../core/ui';
import { Barrio, Zona } from './barrio.model';
import { BarrioService } from './barrio.service';
import { leerPuntos } from './puntos';
import { ZonaService } from './zona.service';

@Component({
  selector: 'app-barrio-formulario',
  imports: UI,
  templateUrl: './barrio-formulario.html',
})
export class BarrioFormularioComponent {
  private servicio = inject(BarrioService);
  private zonaService = inject(ZonaService);
  private router = inject(Router);

  id = input(undefined, { transform: numberAttribute });
  datos = signal<Barrio>({ nombre: '' });
  latitud: number | null = null;
  longitud: number | null = null;

  zonas = signal<Zona[]>([]);
  zona = signal<{ id?: number; nombre: string; puntos: string } | null>(null);
  errorPuntos = signal('');

  ngOnInit(): void {
    const id = this.id();
    if (!id) return;
    this.servicio.obtener(id).subscribe((b) => {
      this.latitud = b.ubicacion?.latitud ?? null;
      this.longitud = b.ubicacion?.longitud ?? null;
      this.datos.set(b);
    });
    this.cargarZonas(id);
  }

  guardar(): void {
    const ubicada = this.latitud != null && this.longitud != null;
    const datos = { ...this.datos(), ubicacion: ubicada ? { latitud: this.latitud, longitud: this.longitud } : null };
    this.servicio.guardar(datos, this.id() || undefined).subscribe(() => this.router.navigate(['/barrios']));
  }

  editarZona(z?: Zona): void {
    this.errorPuntos.set('');
    this.zona.set({
      id: z?.id,
      nombre: z?.nombre ?? '',
      puntos: z?.polygon.map((p) => `${p.latitud}, ${p.longitud}`).join('\n') ?? '',
    });
  }

  guardarZona(): void {
    const z = this.zona()!;
    const polygon = leerPuntos(z.puntos);
    if (!polygon) {
      this.errorPuntos.set('Escribí al menos 3 puntos, uno por renglón, con el formato: latitud, longitud');
      return;
    }
    const barrioId = this.id()!;
    this.zonaService.guardar({ nombre: z.nombre, barrio: { id: barrioId }, polygon }, z.id).subscribe(() => {
      this.zona.set(null);
      this.cargarZonas(barrioId);
    });
  }

  eliminarZona(z: Zona): void {
    if (confirm(`¿Eliminar la zona "${z.nombre}"?`)) {
      this.zonaService.eliminar(z.id!).subscribe(() => this.cargarZonas(this.id()!));
    }
  }

  private cargarZonas(barrioId: number): void {
    this.zonaService.listar().subscribe((zonas) => this.zonas.set(zonas.filter((z) => z.barrio.id === barrioId)));
  }
}
