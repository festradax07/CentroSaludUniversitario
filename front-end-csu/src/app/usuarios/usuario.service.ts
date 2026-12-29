import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CrudService, Pagina } from '../core/crud.service';
import { Usuario, UsuarioRequest } from './usuario.model';

@Injectable({ providedIn: 'root' })
export class UsuarioService extends CrudService<Pagina<Usuario>, Usuario, UsuarioRequest> {
  constructor() {
    super('usuarios');
  }

  cambiarEstado(id: number, habilitar: boolean): Observable<unknown> {
    return this.http.put(`${this.url}/${id}/${habilitar ? 'habilitar' : 'deshabilitar'}`, null);
  }
}
