import { Component, inject } from '@angular/core';
import { AuthService } from '../core/auth.service';
import { UI } from '../core/ui';

@Component({
  selector: 'app-inicio',
  imports: UI,
  templateUrl: './inicio.html',
})
export class InicioComponent {
  auth = inject(AuthService);
}
