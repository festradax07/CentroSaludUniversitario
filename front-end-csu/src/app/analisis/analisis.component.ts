import { DatePipe } from '@angular/common';
import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatTabsModule } from '@angular/material/tabs';
import { catchError, EMPTY, forkJoin, Subject, switchMap } from 'rxjs';
import { Barrio, Zona } from '../barrios/barrio.model';
import { BarrioService } from '../barrios/barrio.service';
import { ZonaService } from '../barrios/zona.service';
import { CampaniaResumen } from '../campanias/campania.model';
import { CampaniaService } from '../campanias/campania.service';
import { Pagina } from '../core/crud.service';
import { UI } from '../core/ui';
import { GENEROS } from '../encuestadores/encuestador.model';
import { COBERTURAS, Conteo, ENFERMEDADES, Estadisticas, Filtros, MapaEncuestas, PersonaEncuestada, SIN_FILTROS } from './analisis.model';
import { AnalisisService } from './analisis.service';
import { BarrasComponent } from './barras.component';
import { MapaEncuestasComponent } from './mapa-encuestas.component';

@Component({
  selector: 'app-analisis',
  imports: [...UI, DatePipe, MatTabsModule, BarrasComponent, MapaEncuestasComponent],
  templateUrl: './analisis.html',
})
export class AnalisisComponent {
  private servicio = inject(AnalisisService);

  readonly generos = GENEROS;
  readonly coberturas = COBERTURAS;
  readonly enfermedades = ENFERMEDADES;
  readonly agua = { true: 'Sí', false: 'No' };
  readonly opcionesGenero = Object.entries(GENEROS);
  readonly opcionesEnfermedad = Object.entries(ENFERMEDADES);
  readonly columnas = ['fecha', 'zona', 'edad', 'genero', 'cobertura', 'enfermedades', 'agua'];
  readonly porPagina = 20;

  campanias = signal<CampaniaResumen[]>([]);
  barrios = signal<Barrio[]>([]);
  private todasLasZonas = signal<Zona[]>([]);

  /** Lo que se está eligiendo en el formulario. */
  filtros = signal<Filtros>({ ...SIN_FILTROS });
  /** Lo último que se aplicó: la tabla pagina sobre esto y no sobre cambios sin aplicar. */
  private aplicados = signal<Filtros>({ ...SIN_FILTROS });

  zonasParaElegir = computed(() => this.zonasDe(this.filtros()));
  zonasDelMapa = computed(() => this.zonasDe(this.aplicados()).filter((z) => !this.aplicados().zona || z.id === this.aplicados().zona));

  resultado = signal<{ mapa: MapaEncuestas; estadisticas: Estadisticas; tabla: Pagina<PersonaEncuestada> } | null>(null);
  porZona = computed<Conteo[]>(() =>
    (this.resultado()?.estadisticas.zonas ?? []).map((z) => ({ clave: z.nombre ?? 'Sin zona', cantidad: z.personas })),
  );

  private consultas = new Subject<Filtros>();
  private paginas = new Subject<number>();

  constructor() {
    inject(CampaniaService).listar({ size: 100 }).subscribe((p) => this.campanias.set(p.content));
    inject(BarrioService).listar().subscribe((b) => this.barrios.set(b));
    inject(ZonaService).listar().subscribe((z) => this.todasLasZonas.set(z));

    const destroyRef = inject(DestroyRef);
    // switchMap descarta la respuesta de una consulta anterior si llega tarde.
    this.consultas
      .pipe(
        switchMap((f) =>
          forkJoin({
            mapa: this.servicio.mapa(f),
            estadisticas: this.servicio.estadisticas(f),
            tabla: this.servicio.personas(f, 0, this.porPagina),
          }).pipe(catchError(() => EMPTY)),
        ),
        takeUntilDestroyed(destroyRef),
      )
      .subscribe((r) => this.resultado.set(r));
    this.paginas
      .pipe(
        switchMap((p) => this.servicio.personas(this.aplicados(), p, this.porPagina).pipe(catchError(() => EMPTY))),
        takeUntilDestroyed(destroyRef),
      )
      .subscribe((tabla) => this.resultado.update((r) => r && { ...r, tabla }));
    this.aplicar();
  }

  aplicar(): void {
    this.aplicados.set({ ...this.filtros() });
    this.consultas.next(this.aplicados());
  }

  limpiar(): void {
    this.filtros.set({ ...SIN_FILTROS });
    this.aplicar();
  }

  cambiar(cambio: Partial<Filtros>): void {
    this.filtros.update((f) => ({ ...f, ...cambio }));
  }

  irAPagina(pagina: number): void {
    this.paginas.next(pagina);
  }

  lista(claves: string[], nombres: Record<string, string>): string {
    return claves.map((c) => nombres[c] ?? c).sort().join(', ') || 'Sin dato';
  }

  private zonasDe(f: Filtros): Zona[] {
    const campania = this.campanias().find((c) => c.id === f.campania);
    const barrio = f.barrio ?? this.barrios().find((b) => b.nombre === campania?.barrioNombre)?.id;
    return this.todasLasZonas().filter((z) => !barrio || z.barrio.id === barrio);
  }
}
