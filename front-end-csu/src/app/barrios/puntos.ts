import { Punto } from './barrio.model';

/** Interpreta un punto "latitud, longitud" por renglón. Devuelve null si alguno es inválido o hay menos de 3. */
export function leerPuntos(texto: string): Punto[] | null {
  const puntos = texto
    .split('\n')
    .filter((renglon) => renglon.trim())
    .map((renglon) => {
      const [latitud, longitud, ...sobra] = renglon.split(',').map((n) => (n.trim() ? Number(n) : NaN));
      const valido = !sobra.length && Math.abs(latitud) <= 90 && Math.abs(longitud) <= 180;
      return valido ? { latitud, longitud } : null;
    });
  return puntos.length >= 3 && puntos.every((p) => p !== null) ? puntos : null;
}
