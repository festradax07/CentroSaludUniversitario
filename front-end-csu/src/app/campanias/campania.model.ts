import { Referencia } from '../core/crud.service';
import { Jornada } from '../jornadas/jornada.model';

export interface CampaniaResumen {
  id: number;
  nombre: string;
  activa: boolean;
  fechaInicio: string;
  fechaFin: string;
  cantidadJornadas: number;
  totalEncuestas: number;
  totalEncuestadores: number;
  barrioNombre: string;
  organizacionNombre?: string;
}

export interface Campania {
  id: number;
  nombre: string;
  activa: boolean;
  fechaInicio: string;
  fechaFin: string;
  barrio: Referencia;
  organizacionSocial?: Referencia;
  encuestadores: Referencia[];
  jornadas: Jornada[];
}

export interface CampaniaRequest {
  nombre: string;
  fechaInicio: string;
  fechaFin: string;
  barrioId: number | null;
  organizacionSocialId: number | null;
  encuestadorIds: number[];
}

export interface ResultadoImportacion {
  leidas: number;
  importadas: number;
  personasImportadas: number;
  noRealizadas: number;
  repetidas: number;
  sinZona: number;
  sinJornada: { fecha: string; cantidad: number }[];
}
