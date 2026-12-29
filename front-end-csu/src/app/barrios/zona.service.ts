import { Injectable } from '@angular/core';
import { CrudService } from '../core/crud.service';
import { Zona } from './barrio.model';

@Injectable({ providedIn: 'root' })
export class ZonaService extends CrudService<Zona[], Zona, Zona> {
  constructor() {
    super('zonas');
  }
}
