import * as L from 'leaflet';

/** Villa Argüello, para cuando no hay nada que encuadrar. */
export const CENTRO: L.LatLngTuple = [-34.907, -57.913];

export function crearMapa(elemento: HTMLElement): L.Map {
  const mapa = L.map(elemento).setView(CENTRO, 14);
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '© <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
  }).addTo(mapa);
  return mapa;
}
