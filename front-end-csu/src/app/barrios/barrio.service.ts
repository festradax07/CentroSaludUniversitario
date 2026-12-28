import { Injectable } from '@angular/core';
import { CrudService } from '../core/crud.service';
import { Barrio } from './barrio.model';

@Injectable({ providedIn: 'root' })
export class BarrioService extends CrudService<Barrio[], Barrio, Barrio> {
  constructor() {
    super('barrios');
  }
}
