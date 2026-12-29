import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { Rol } from './usuarios/usuario.model';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatSidenavModule, MatToolbarModule, MatListModule, MatButtonModule],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  auth = inject(AuthService);

  menu: { ruta: string; texto: string; roles: Rol[] }[] = [
    { ruta: '/analisis', texto: 'Análisis', roles: ['SALUD'] },
    { ruta: '/campanias', texto: 'Campañas', roles: ['ADMIN', 'SALUD'] },
    { ruta: '/encuestadores', texto: 'Encuestadores', roles: ['ADMIN'] },
    { ruta: '/barrios', texto: 'Barrios', roles: ['ADMIN'] },
    { ruta: '/organizaciones', texto: 'Organizaciones', roles: ['ADMIN'] },
    { ruta: '/usuarios', texto: 'Usuarios', roles: ['ADMIN'] },
  ];
}
