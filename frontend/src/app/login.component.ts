import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, NgZone, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <section class="login-screen">
      <div class="login-card">
        <div class="login-brand"><div class="brand-icon" aria-hidden="true">Z</div><div><strong>ZELO</strong><small>GESTÃO INTELIGENTE</small></div></div>
        <span class="section-kicker">ACESSO AO SISTEMA</span>
        <h1>Bem-vindo de volta</h1>
        <p class="login-description">Entre com suas credenciais para acessar o painel de controle.</p>
        <div *ngIf="erro" class="alert error login-alert" role="alert">{{ erro }}</div>
        <form (ngSubmit)="entrar()">
          <label class="field">Usuário
            <input name="username" [(ngModel)]="username" autocomplete="username" maxlength="80" required placeholder="Seu usuário">
          </label>
          <label class="field">Senha
            <div class="password-field">
              <input name="password" [(ngModel)]="password" [type]="mostrarSenha ? 'text' : 'password'" autocomplete="current-password" required placeholder="Sua senha">
              <button type="button" class="password-toggle" (click)="mostrarSenha = !mostrarSenha">{{ mostrarSenha ? 'Ocultar' : 'Mostrar' }}</button>
            </div>
          </label>
          <button type="submit" class="btn primary login-submit" [disabled]="carregando || !username.trim() || !password">
            {{ carregando ? 'Entrando…' : 'Entrar no sistema' }}
          </button>
        </form>
        <small class="login-footnote">Acesso restrito a usuários autorizados.</small>
      </div>
    </section>
  `
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly zone = inject(NgZone);
  private readonly cdr = inject(ChangeDetectorRef);
  username = '';
  password = '';
  erro = '';
  carregando = false;
  mostrarSenha = false;

  async entrar(): Promise<void> {
    this.erro = '';
    this.carregando = true;
    this.cdr.detectChanges();
    try {
      await firstValueFrom(this.auth.login(this.username.trim(), this.password));
      this.password = '';
      await this.router.navigate(['/']);
    } catch (error: any) {
      this.zone.run(() => {
        this.erro = error?.error?.erro ?? 'Não foi possível autenticar. Verifique suas credenciais e tente novamente.';
        this.carregando = false;
        this.cdr.detectChanges();
      });
      return;
    } finally {
      this.carregando = false;
      this.zone.run(() => this.cdr.detectChanges());
    }
  }
}
