export interface Punto {
  latitud: number | null;
  longitud: number | null;
}

export interface Barrio {
  id?: number;
  nombre: string;
  ubicacion?: Punto | null;
  informacionInteres?: string;
}

export interface Zona {
  id?: number;
  nombre: string;
  barrio: { id: number };
  polygon: Punto[];
}
