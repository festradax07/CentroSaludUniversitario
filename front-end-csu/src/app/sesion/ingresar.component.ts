import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { UI } from '../core/ui';

@Component({
  selector: 'app-ingresar',
  imports: UI,
  templateUrl: './ingresar.html',
})
export class IngresarComponent {
  private auth = inject(AuthService);
  private router = inject(Router);

  identidad = '';
  password = '';
  enviando = signal(false);

  ingresar(): void {
    this.enviando.set(true);
    this.auth.ingresar(this.identidad, this.password).subscribe({
      next: () => this.router.navigate(['/']),
      error: () => this.enviando.set(false), // el mensaje lo muestra el interceptor
    });
  }
}
