import { Routes } from '@angular/router';
import { authGuard, guestGuard, adminGuard } from './auth.guard';
import { DashboardComponent } from './dashboard.component';
import { LoginComponent } from './login.component';
import { ModulosComponent } from './modulos.component';
import { UsuariosComponent } from './usuarios.component';
import { AuditoriaComponent } from './auditoria.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent, canActivate: [guestGuard], title: 'Login | ZELO' },
  { path: 'usuarios', component: UsuariosComponent, canActivate: [adminGuard], title: 'Usuários | ZELO' },
  { path: 'auditoria', component: AuditoriaComponent, canActivate: [adminGuard], title: 'Auditoria | ZELO' },
  { path: 'modulos', component: ModulosComponent, canActivate: [authGuard], title: 'Módulos | ZELO' },
  { path: '', component: DashboardComponent, canActivate: [authGuard], title: 'Painel | ZELO' },
  { path: '**', redirectTo: '' }
];
