import { Celda } from './analisis.model';

/**
 * Las celdas más cercanas al centro que reúnen al menos el 90 % de las viviendas. Sirve para encuadrar el mapa:
 * unas pocas encuestas cargadas lejos obligarían a alejarlo hasta que no se distinga ninguna.
 */
export function celdasPrincipales(celdas: Celda[]): Celda[] {
  const total = celdas.reduce((suma, c) => suma + c.viviendas, 0);
  const latitud = mediana(celdas, 'latitud', total);
  const longitud = mediana(celdas, 'longitud', total);
  const distancia = (c: Celda) => Math.hypot(c.latitud - latitud, c.longitud - longitud);

  const elegidas: Celda[] = [];
  let suma = 0;
  for (const c of [...celdas].sort((a, b) => distancia(a) - distancia(b))) {
    if (suma >= total * 0.9) break;
    elegidas.push(c);
    suma += c.viviendas;
  }
  return elegidas;
}

/** Mediana de una coordenada, donde cada celda pesa según sus viviendas. */
function mediana(celdas: Celda[], eje: 'latitud' | 'longitud', total: number): number {
  let suma = 0;
  for (const c of [...celdas].sort((a, b) => a[eje] - b[eje])) {
    suma += c.viviendas;
    if (suma >= total / 2) return c[eje];
  }
  return 0;
}
