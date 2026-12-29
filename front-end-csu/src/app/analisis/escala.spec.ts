import { colorDe, escala } from './escala';

describe('escala', () => {
  it('cubre de 1 al máximo sin huecos ni superposiciones', () => {
    for (let max = 1; max <= 40; max++) {
      const tramos = escala(max);
      expect(tramos[0].desde).toBe(1);
      expect(tramos[tramos.length - 1].hasta).toBe(max);
      tramos.slice(1).forEach((t, i) => expect(t.desde).toBe(tramos[i].hasta + 1));
    }
  });

  it('no pinta los ceros', () => {
    expect(colorDe(0, escala(5))).toBeNull();
    expect(escala(0)).toEqual([]);
  });
});
