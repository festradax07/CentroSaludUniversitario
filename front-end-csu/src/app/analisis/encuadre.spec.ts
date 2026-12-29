import { celdasPrincipales } from './encuadre';

describe('celdasPrincipales', () => {
  const cerca = { latitud: -34.91, longitud: -57.95, viviendas: 12 };
  const vecina = { latitud: -34.911, longitud: -57.95, viviendas: 7 };
  const lejos = { latitud: -34.82, longitud: -57.98, viviendas: 1 };

  it('deja afuera las pocas que están lejos', () => {
    expect(celdasPrincipales([lejos, vecina, cerca])).toEqual([cerca, vecina]);
  });

  it('las incluye si son más del 10 %', () => {
    expect(celdasPrincipales([cerca, { ...lejos, viviendas: 5 }]).length).toBe(2);
  });

  it('acepta una lista vacía', () => {
    expect(celdasPrincipales([])).toEqual([]);
  });
});
