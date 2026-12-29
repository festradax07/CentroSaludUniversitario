/** Un solo tono, de claro a oscuro: más oscuro es más cantidad. */
export const TONOS = ['#9ec5f4', '#5598e7', '#256abf', '#0d366b'];

export interface Tramo {
  desde: number;
  hasta: number;
  color: string;
}

/** Reparte las cantidades de 1 a max en hasta cuatro tramos enteros. */
export function escala(max: number): Tramo[] {
  if (max < 1) return [];
  const cantidad = Math.min(max, TONOS.length);
  return Array.from({ length: cantidad }, (_, i) => ({
    desde: Math.floor((i * max) / cantidad) + 1,
    hasta: Math.floor(((i + 1) * max) / cantidad),
    // Con menos tramos se usan los tonos más oscuros, que se distinguen mejor sobre el mapa.
    color: TONOS[TONOS.length - cantidad + i],
  }));
}

export function colorDe(cantidad: number, tramos: Tramo[]): string | null {
  return tramos.find((t) => cantidad >= t.desde && cantidad <= t.hasta)?.color ?? null;
}
