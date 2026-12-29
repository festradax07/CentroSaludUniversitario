import { Component, inject, signal } from '@angular/core';
import { AuthService, Registro } from '../core/auth.service';
import { UI } from '../core/ui';

@Component({
  selector: 'app-registro',
  imports: UI,
  templateUrl: './registro.html',
})
export class RegistroComponent {
  private auth = inject(AuthService);

  datos: Registro = {
    nombre: '', apellido: '', dni: null, telefono: null, username: '', password: '', email: '', rol: 'SALUD', matricula: null,
  };
  enviando = signal(false);
  mensaje = signal('');

  registrar(): void {
    this.enviando.set(true);
    this.auth.registrar(this.datos).subscribe({
      next: (r) => this.mensaje.set(r.mensaje),
      error: () => this.enviando.set(false),
    });
  }
}
