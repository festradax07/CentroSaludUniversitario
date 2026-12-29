import { Component, computed, input } from '@angular/core';
import { Conteo } from './analisis.model';

/** Barras horizontales. El valor va escrito en cada una, así que no hace falta eje. */
@Component({
  selector: 'app-barras',
  templateUrl: './barras.html',
  styleUrl: './barras.scss',
})
export class BarrasComponent {
  titulo = input.required<string>();
  nota = input('');
  datos = input.required<Conteo[]>();
  /** Total sobre el que se calcula el porcentaje. */
  total = input.required<number>();
  nombres = input<Record<string, string>>({});

  filas = computed(() => {
    const max = Math.max(1, ...this.datos().map((d) => d.cantidad));
    return this.datos().map((d) => ({
      nombre: d.clave === undefined ? 'Sin dato' : (this.nombres()[d.clave] ?? d.clave),
      cantidad: d.cantidad,
      ancho: (d.cantidad / max) * 100,
      porcentaje: this.total() ? Math.round((d.cantidad / this.total()) * 100) : 0,
    }));
  });
}
