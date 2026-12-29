import { Component, effect, ElementRef, input, OnDestroy, output, untracked, viewChild } from '@angular/core';
import * as L from 'leaflet';
import { crearMapa } from '../mapa/mapa-base';
import { Punto, Zona } from './barrio.model';

/** Dibuja una zona: cada clic en el mapa agrega un vértice. Las otras zonas del barrio quedan de fondo. */
@Component({
  selector: 'app-mapa-zona',
  template: '<div #mapa class="mapa-zona"></div>',
  styles: '.mapa-zona { height: 360px; isolation: isolate; }',
})
export class MapaZonaComponent implements OnDestroy {
  puntos = input.required<Punto[]>();
  otras = input<Zona[]>([]);
  centro = input<Punto | null>(null);
  agregar = output<Punto>();

  private contenedor = viewChild.required<ElementRef<HTMLElement>>('mapa');
  private mapa?: L.Map;
  private capa = L.featureGroup();

  constructor() {
    effect(() => {
      const puntos = this.puntos().map((p): L.LatLngTuple => [p.latitud!, p.longitud!]);
      const otras = this.otras();
      const nuevo = !this.mapa;
      this.mapa ??= this.crear();
      this.capa.clearLayers().addTo(this.mapa);
      for (const z of otras) {
        L.polygon(z.polygon.map((p): L.LatLngTuple => [p.latitud!, p.longitud!]), { color: '#52514e', weight: 1, interactive: false }).addTo(this.capa);
      }
      if (puntos.length) L.polygon(puntos, { color: '#256abf', weight: 2, interactive: false }).addTo(this.capa);
      for (const p of puntos) {
        L.circleMarker(p, { radius: 5, color: 'white', weight: 2, fillColor: '#256abf', fillOpacity: 1, interactive: false }).addTo(this.capa);
      }
      // Solo al abrir: si se moviera con cada clic, sería difícil seguir dibujando.
      const limites = this.capa.getBounds();
      if (nuevo && limites.isValid()) this.mapa.fitBounds(limites, { padding: [20, 20], maxZoom: 16 });
    });
  }

  ngOnDestroy(): void {
    this.mapa?.remove();
  }

  private crear(): L.Map {
    const mapa = crearMapa(this.contenedor().nativeElement);
    const c = untracked(this.centro);
    if (c) mapa.setView([c.latitud!, c.longitud!], 15);
    mapa.on('click', (e) =>
      this.agregar.emit({ latitud: Number(e.latlng.lat.toFixed(6)), longitud: Number(e.latlng.lng.toFixed(6)) }),
    );
    return mapa;
  }
}
