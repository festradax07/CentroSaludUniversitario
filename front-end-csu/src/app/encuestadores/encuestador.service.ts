import { Injectable } from '@angular/core';
import { CrudService } from '../core/crud.service';
import { Encuestador } from './encuestador.model';

@Injectable({ providedIn: 'root' })
export class EncuestadorService extends CrudService<Encuestador[], Encuestador, Encuestador> {
  constructor() {
    super('encuestadores');
  }
}
