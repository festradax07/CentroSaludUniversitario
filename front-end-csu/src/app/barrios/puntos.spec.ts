import { leerPuntos } from './puntos';

describe('leerPuntos', () => {
  it('lee un punto por renglón e ignora los vacíos', () => {
    expect(leerPuntos('-34.1, -57.1\n\n-34.2,-57.2\n -34.3 , -57.3 ')).toEqual([
      { latitud: -34.1, longitud: -57.1 },
      { latitud: -34.2, longitud: -57.2 },
      { latitud: -34.3, longitud: -57.3 },
    ]);
  });

  it('rechaza menos de tres puntos o valores inválidos', () => {
    expect(leerPuntos('-34.1, -57.1\n-34.2, -57.2')).toBeNull();
    expect(leerPuntos('-34.1, -57.1\n-34.2, -57.2\nhola')).toBeNull();
    expect(leerPuntos('-34.1, -57.1\n-34.2, -57.2\n-134, -57')).toBeNull();
    expect(leerPuntos('-34.1, -57.1\n-34.2, -57.2\n-34.3,')).toBeNull();
  });
});
