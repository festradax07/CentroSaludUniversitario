import { Injectable } from '@angular/core';
import { CrudService } from '../core/crud.service';
import { Jornada, JornadaRequest } from './jornada.model';

@Injectable({ providedIn: 'root' })
export class JornadaService extends CrudService<Jornada[], Jornada, JornadaRequest> {
  constructor() {
    super('jornadas');
  }
}
