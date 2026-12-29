import { Component, computed, effect, ElementRef, inject, input, OnDestroy, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import * as L from 'leaflet';
import { Zona } from '../barrios/barrio.model';
import { crearMapa } from '../mapa/mapa-base';
import { Celda, Estadisticas, MapaEncuestas } from './analisis.model';
import { celdasPrincipales } from './encuadre';
import { colorDe, escala } from './escala';

/** Mapa de calor por manzana o por zona. La API ya entrega las posiciones aproximadas. */
@Component({
  selector: 'app-mapa-encuestas',
  imports: [FormsModule, MatButtonToggleModule],
  templateUrl: './mapa-encuestas.html',
  styleUrl: './mapa-encuestas.scss',
})
export class MapaEncuestasComponent implements OnDestroy {
  datos = input.required<MapaEncuestas>();
  estadisticas = input.required<Estadisticas>();
  zonas = input.required<Zona[]>();

  agrupar = signal<'manzana' | 'zona'>('manzana');
  private contenedor = viewChild.required<ElementRef<HTMLElement>>('mapa');
  private mapa?: L.Map;
  private capa = L.featureGroup();

  tramos = computed(() =>
    escala(
      this.agrupar() === 'manzana'
        ? Math.max(0, ...this.datos().celdas.map((c) => c.viviendas))
        : Math.max(0, ...this.estadisticas().zonas.filter((z) => z.id).map((z) => z.personas)),
    ),
  );
  sinZona = computed(() => this.estadisticas().zonas.find((z) => !z.id)?.personas ?? 0);

  private principales = computed(() => celdasPrincipales(this.datos().celdas));
  alejadas = computed(() => viviendas(this.datos().celdas) - viviendas(this.principales()));

  constructor() {
    effect(() => {
      this.mapa ??= crearMapa(this.contenedor().nativeElement);
      this.capa.clearLayers().addTo(this.mapa);
      if (this.agrupar() === 'manzana') this.dibujarManzanas();
      else this.dibujarZonas();
      const { paso } = this.datos();
      const principales = this.agrupar() === 'manzana' ? this.principales() : [];
      const limites = principales.length
        ? L.latLngBounds(principales.flatMap((c): L.LatLngTuple[] => [[c.latitud, c.longitud], [c.latitud + paso, c.longitud + paso]]))
        : this.capa.getBounds();
      if (limites.isValid()) this.mapa.fitBounds(limites, { padding: [20, 20], maxZoom: 16 });
    });
  }

  ngOnDestroy(): void {
    this.mapa?.remove();
  }

  private dibujarManzanas(): void {
    // Los límites de las zonas quedan de fondo, como referencia.
    for (const z of this.zonas()) {
      L.polygon(vertices(z), { color: '#52514e', weight: 1.5, fill: false, interactive: false }).addTo(this.capa);
    }
    const { celdas, paso } = this.datos();
    for (const c of celdas) {
      L.rectangle([[c.latitud, c.longitud], [c.latitud + paso, c.longitud + paso]], {
        // Sin borde: al alejar el mapa taparía el cuadro, que mide pocos píxeles.
        stroke: false, fillColor: colorDe(c.viviendas, this.tramos())!, fillOpacity: 0.75,
      })
        .bindTooltip(texto(cantidad(c.viviendas, 'vivienda', 'viviendas')), { sticky: true })
        .addTo(this.capa);
    }
  }

  private dibujarZonas(): void {
    const porId = new Map(this.estadisticas().zonas.map((z) => [z.id, z]));
    for (const z of this.zonas()) {
      const { personas, viviendas } = porId.get(z.id) ?? { personas: 0, viviendas: 0 };
      const color = colorDe(personas, this.tramos());
      L.polygon(vertices(z), { color: '#52514e', weight: 1.5, fillColor: color ?? 'white', fillOpacity: color ? 0.7 : 0.3 })
        .bindTooltip(
          texto(`${z.nombre}: ${cantidad(personas, 'persona', 'personas')} en ${cantidad(viviendas, 'vivienda', 'viviendas')}`),
          { sticky: true },
        )
        .addTo(this.capa);
    }
  }
}

const viviendas = (celdas: Celda[]): number => celdas.reduce((suma, c) => suma + c.viviendas, 0);

const vertices = (z: Zona): L.LatLngTuple[] => z.polygon.map((p) => [p.latitud!, p.longitud!]);

const cantidad = (n: number, uno: string, varios: string): string => `${n} ${n === 1 ? uno : varios}`;

/** Leaflet interpreta los textos como HTML; un elemento con textContent evita inyectar el nombre de una zona. */
function texto(contenido: string): HTMLElement {
  const e = document.createElement('span');
  e.textContent = contenido;
  return e;
}
