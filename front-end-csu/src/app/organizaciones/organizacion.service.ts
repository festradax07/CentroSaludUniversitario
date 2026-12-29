import { Injectable } from '@angular/core';
import { CrudService } from '../core/crud.service';
import { Organizacion } from './organizacion.model';

@Injectable({ providedIn: 'root' })
export class OrganizacionService extends CrudService<Organizacion[], Organizacion, Organizacion> {
  constructor() {
    super('organizaciones');
  }
}
