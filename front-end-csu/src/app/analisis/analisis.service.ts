import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Pagina } from '../core/crud.service';
import { Estadisticas, Filtros, MapaEncuestas, PersonaEncuestada } from './analisis.model';

@Injectable({ providedIn: 'root' })
export class AnalisisService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/encuestas`;

  personas(filtros: Filtros, page: number, size: number): Observable<Pagina<PersonaEncuestada>> {
    return this.http.get<Pagina<PersonaEncuestada>>(`${this.url}/personas`, { params: { ...parametros(filtros), page, size } });
  }

  mapa(filtros: Filtros): Observable<MapaEncuestas> {
    return this.http.get<MapaEncuestas>(`${this.url}/mapa`, { params: parametros(filtros) });
  }

  estadisticas(filtros: Filtros): Observable<Estadisticas> {
    return this.http.get<Estadisticas>(`${this.url}/estadisticas`, { params: parametros(filtros) });
  }
}

function parametros(filtros: Filtros): Record<string, string | number | boolean> {
  return Object.fromEntries(Object.entries(filtros).filter(([, valor]) => valor !== null && valor !== ''));
}
