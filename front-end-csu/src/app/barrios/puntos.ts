import { Punto } from './barrio.model';

/** Interpreta un punto "latitud, longitud" por renglón. Los inválidos quedan en null. */
function interpretar(texto: string): (Punto | null)[] {
  return texto
    .split('\n')
    .filter((renglon) => renglon.trim())
    .map((renglon) => {
      const [latitud, longitud, ...sobra] = renglon.split(',').map((n) => (n.trim() ? Number(n) : NaN));
      const valido = !sobra.length && Math.abs(latitud) <= 90 && Math.abs(longitud) <= 180;
      return valido ? { latitud, longitud } : null;
    });
}

/** Los puntos de una zona, o null si alguno es inválido o hay menos de 3. */
export function leerPuntos(texto: string): Punto[] | null {
  const puntos = interpretar(texto);
  return puntos.length >= 3 && puntos.every((p) => p !== null) ? puntos : null;
}

/** Los renglones que ya son válidos, para ir mostrándolos mientras se escribe. */
export function puntosValidos(texto: string): Punto[] {
  return interpretar(texto).filter((p) => p !== null);
}
