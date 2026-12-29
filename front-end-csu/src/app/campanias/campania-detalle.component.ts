import { Component, inject, input, numberAttribute, OnInit, signal, WritableSignal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { AuthService } from '../core/auth.service';
import { Referencia } from '../core/crud.service';
import { UI } from '../core/ui';
import { Jornada } from '../jornadas/jornada.model';
import { JornadaService } from '../jornadas/jornada.service';
import { Campania, ResultadoImportacion } from './campania.model';
import { CampaniaService } from './campania.service';

@Component({
  selector: 'app-campania-detalle',
  imports: [...UI, DatePipe],
  templateUrl: './campania-detalle.html',
})
export class CampaniaDetalleComponent {
  private servicio = inject(CampaniaService);
  private jornadaService = inject(JornadaService);
  auth = inject(AuthService);

  id = input.required({ transform: numberAttribute });
  campania = signal<Campania | null>(null);

  viviendas = signal<File | null>(null);
  personas = signal<File | null>(null);
  importando = signal(false);
  resultado = signal<ResultadoImportacion | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.servicio.obtener(this.id()).subscribe((c) => this.campania.set(c));
  }

  eliminarJornada(j: Jornada): void {
    if (confirm('¿Eliminar la jornada?')) {
      this.jornadaService.eliminar(j.id).subscribe(() => this.cargar());
    }
  }

  elegir(evento: Event, destino: WritableSignal<File | null>): void {
    destino.set((evento.target as HTMLInputElement).files?.[0] ?? null);
  }

  importar(): void {
    this.importando.set(true);
    this.resultado.set(null);
    this.servicio.importar(this.id(), this.viviendas()!, this.personas()!).subscribe({
      next: (r) => {
        this.resultado.set(r);
        this.importando.set(false);
        this.cargar();
      },
      error: () => this.importando.set(false),
    });
  }

  nombres(lista: Referencia[]): string {
    return lista.map((r) => r.nombre).join(', ') || 'Sin asignar';
  }
}
