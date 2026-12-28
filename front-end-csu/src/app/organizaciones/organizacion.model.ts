export interface Organizacion {
  id?: number;
  nombre: string;
  domicilio: string;
  actividadPrincipal: string;
  barrio?: { id: number; nombre?: string } | null;
}
