import { HttpClient } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

/** Respuesta de los listados paginados. */
export interface Pagina<T> {
  content: T[];
  total: number;
  page: number;
  size: number;
}

/** Referencia mínima a otra entidad, como la manda la API. */
export interface Referencia {
  id: number;
  nombre: string;
}

/**
 * Operaciones comunes a todos los recursos.
 * L: lo que devuelve el listado, D: el detalle, P: lo que se envía al crear o actualizar.
 */
export abstract class CrudService<L, D, P> {
  protected http = inject(HttpClient);
  protected url: string;

  protected constructor(recurso: string) {
    this.url = `${environment.apiUrl}/${recurso}`;
  }

  listar(filtros: Record<string, string | number | boolean> = {}): Observable<L> {
    return this.http.get<L>(this.url, { params: filtros });
  }

  obtener(id: number): Observable<D> {
    return this.http.get<D>(`${this.url}/${id}`);
  }

  /** Crea si no hay id; si hay, actualiza. */
  guardar(datos: P, id?: number): Observable<unknown> {
    return id ? this.http.put(`${this.url}/${id}`, datos) : this.http.post(this.url, datos);
  }

  eliminar(id: number): Observable<unknown> {
    return this.http.delete(`${this.url}/${id}`);
  }
}
