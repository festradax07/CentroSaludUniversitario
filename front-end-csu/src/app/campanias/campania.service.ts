import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CrudService, Pagina } from '../core/crud.service';
import { Campania, CampaniaRequest, CampaniaResumen, ResultadoImportacion } from './campania.model';

@Injectable({ providedIn: 'root' })
export class CampaniaService extends CrudService<Pagina<CampaniaResumen>, Campania, CampaniaRequest> {
  constructor() {
    super('campanias');
  }

  importar(id: number, viviendas: File, personas: File): Observable<ResultadoImportacion> {
    const datos = new FormData();
    datos.append('viviendas', viviendas);
    datos.append('personas', personas);
    return this.http.post<ResultadoImportacion>(`${this.url}/${id}/encuestas/importar`, datos);
  }
}
