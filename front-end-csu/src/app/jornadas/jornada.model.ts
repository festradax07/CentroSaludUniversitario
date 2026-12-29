import { Referencia } from '../core/crud.service';

export interface Jornada {
  id: number;
  campania: Referencia;
  fecha: string; // yyyy-MM-dd
  horaInicio: string; // HH:mm
  horaFin: string; // HH:mm
  zonas: Referencia[];
  encuestadores: Referencia[];
  cantidadEncuestas: number;
}

export interface JornadaRequest {
  campaniaId: number;
  fecha: string;
  horaInicio: string;
  horaFin: string;
  zonaIds: number[];
  encuestadorIds: number[];
}
