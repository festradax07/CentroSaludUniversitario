/** Filtros de la consulta; los que quedan en null no se envían. */
export interface Filtros {
  campania: number | null;
  barrio: number | null;
  zona: number | null;
  desde: string | null;
  hasta: string | null;
  aguaPotable: boolean | null;
  edadMin: number | null;
  edadMax: number | null;
  genero: string | null;
  cobertura: 'CON' | 'SIN' | null;
  enfermedad: string | null;
}

export const SIN_FILTROS: Filtros = {
  campania: null, barrio: null, zona: null, desde: null, hasta: null, aguaPotable: null,
  edadMin: null, edadMax: null, genero: null, cobertura: null, enfermedad: null,
};

/** La API omite los datos vacíos: un campo ausente significa "sin dato". */
export interface PersonaEncuestada {
  fecha: string;
  zona?: string;
  edad?: number;
  genero?: string;
  cobertura: string[];
  enfermedades: string[];
  aguaPotable?: boolean;
}

export interface Celda {
  latitud: number; // esquina sudoeste
  longitud: number;
  viviendas: number;
}

export interface MapaEncuestas {
  paso: number;
  celdas: Celda[];
  sinUbicacion: number;
}

export interface Conteo {
  clave?: string;
  cantidad: number;
}

export interface PorZona {
  id?: number;
  nombre?: string;
  viviendas: number;
  personas: number;
}

export interface Estadisticas {
  viviendas: number;
  personas: number;
  zonas: PorZona[];
  aguaPotable: Conteo[];
  edades: Conteo[];
  generos: Conteo[];
  coberturas: Conteo[];
  enfermedades: Conteo[];
}

export const COBERTURAS: Record<string, string> = {
  PUBLICO: 'Sistema público',
  OS: 'Obra social o mutual',
  PREPAGA: 'Prepaga',
  PAMI: 'PAMI o Incluir Salud',
  NO_SABE: 'No sabe o no contesta',
};

export const ENFERMEDADES: Record<string, string> = {
  ALERGIAS: 'Alergias',
  CANCER: 'Cáncer',
  CARDIOVASCULARES: 'Cardiovasculares',
  DIABETES: 'Diabetes',
  GASTROINTESTINALES: 'Gastrointestinales',
  GINECOLOGICOS: 'Ginecológicas',
  HIPERTENSION: 'Hipertensión',
  HUESOS_ARTICULACIONES: 'Huesos o articulaciones',
  ITS: 'Infección de transmisión sexual',
  ODONTOLOGICOS: 'Odontológicas',
  PIEL: 'Piel',
  RESPIRATORIOS: 'Respiratorias',
  SALUD_MENTAL: 'Salud mental',
  TIROIDES: 'Tiroides',
  VISTA: 'Vista',
  NINGUNA: 'Ninguna',
  NO_SABE: 'No sabe o no contesta',
};
