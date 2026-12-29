export interface Encuestador {
  id?: number;
  nombre: string;
  apellido: string;
  dni: number | null;
  telefono: number | null;
  horasTrabajadas: number;
  fechaNacimiento?: string | null;
  edad?: number; // la calcula la API
  genero?: string | null;
  ocupacion?: string | null;
  barrio?: { id: number; nombre?: string } | null;
}

export const GENEROS: Record<string, string> = {
  MUJER_CIS: 'Mujer cis',
  MUJER_TRANS_TRAVESTI: 'Mujer trans-travesti',
  VARON_CIS: 'Varón cis',
  VARON_TRANS: 'Varón trans-masculinidad trans',
  NO_BINARIE: 'No binarie',
  OTRA_IDENTIDAD: 'Otra identidad',
  NO_SABE_NO_CONTESTA: 'No sabe o no contesta',
};

export const OCUPACIONES: Record<string, string> = {
  ESTUDIANTE: 'Estudiante',
  PROFESIONAL: 'Profesional',
  PERSONAL_CSU: 'Personal del CSU',
  OTRA: 'Otra',
};
