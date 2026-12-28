import { Referencia } from '../core/crud.service';

export type Rol = 'ADMIN' | 'SALUD' | 'REFERENTE' | 'VISITANTE';

/** Detalle de un usuario. El listado trae solo id, username, email, rol y enabled. */
export interface Usuario {
  id: number;
  nombre: string;
  apellido: string;
  dni?: number;
  telefono?: number;
  username: string;
  email: string;
  rol: Rol;
  enabled: boolean;
  matricula?: number;
  organizacionSocial?: Referencia;
}

export interface UsuarioRequest {
  nombre: string;
  apellido: string;
  dni: number | null;
  telefono: number | null;
  username: string;
  password?: string;
  email: string;
  rol: Rol;
  matricula: number | null;
  organizacionSocialId: number | null;
}
