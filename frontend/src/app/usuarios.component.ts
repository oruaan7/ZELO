import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ChangeDetectorRef, Component, NgZone, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ThemeService } from './theme.service';

type Usuario = { id: number; username: string; role: 'ADMIN' | 'OPERADOR'; ativo: boolean };

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
<div class="users-shell">
  <header class="users-header">
    <div><small>ADMINISTRAÇÃO DO SISTEMA</small><h1>Gerenciamento de usuários</h1><p>Crie contas e controle os perfis de acesso ao ZELO.</p></div>
    <div class="users-header-actions">
      <button type="button" class="appearance-button" (click)="tema.alternarTema()">{{tema.tema==='light'?'☾ Modo escuro':'☀ Modo claro'}}</button>
      <button type="button" (click)="voltar()">← Voltar ao painel</button>
    </div>
  </header>

  <div *ngIf="erro" class="msg error" role="alert">{{erro}}</div>
  <div *ngIf="sucesso" class="msg success" role="status">{{sucesso}}</div>

  <section class="users-card">
    <h2>Novo usuário</h2>
    <form (ngSubmit)="criar()">
      <label>Nome de usuário<input name="username" [(ngModel)]="novo.username" minlength="3" maxlength="80" pattern="[A-Za-z0-9._-]+" required autocomplete="off"></label>
      <label>Senha inicial<input name="senha" [(ngModel)]="novo.senha" type="password" minlength="12" maxlength="72" required autocomplete="new-password"><small>Mínimo de 12 caracteres.</small></label>
      <label>Perfil<select name="role" [(ngModel)]="novo.role"><option value="OPERADOR">OPERADOR</option><option value="ADMIN">ADMIN</option></select></label>
      <button type="submit" [disabled]="salvando || carregando">{{salvando?'Criando…':'Criar usuário'}}</button>
    </form>
  </section>

  <section class="users-card">
    <div class="list-heading"><h2>Usuários cadastrados</h2><button type="button" (click)="carregar()" [disabled]="carregando || acaoEmAndamento">{{carregando?'Carregando…':'↻ Atualizar'}}</button></div>
    <div class="table-scroll">
      <table>
        <thead><tr><th>Usuário</th><th>Perfil</th><th>Status</th><th>Alterar perfil</th><th>Conta</th><th>Redefinir senha</th></tr></thead>
        <tbody>
          <tr *ngIf="carregando"><td colspan="6" class="table-state">Carregando usuários…</td></tr>
          <tr *ngFor="let u of usuarios">
            <td><strong>{{u.username}}</strong><small>#{{u.id}}</small></td>
            <td>{{u.role}}</td>
            <td><span [class.inactive]="!u.ativo">{{u.ativo?'Ativo':'Inativo'}}</span></td>
            <td><select [ngModel]="u.role" [ngModelOptions]="{standalone:true}" (ngModelChange)="alterarPerfil(u,$event)" [disabled]="carregando || acaoEmAndamento"><option value="ADMIN">ADMIN</option><option value="OPERADOR">OPERADOR</option></select></td>
            <td><button type="button" class="secondary" (click)="alterarStatus(u)" [disabled]="carregando || acaoEmAndamento">{{acaoEmAndamento && usuarioEmAcaoId===u.id?'Processando…':(u.ativo?'Desativar':'Ativar')}}</button></td>
            <td><button type="button" class="secondary" (click)="redefinirSenha(u)" [disabled]="carregando || acaoEmAndamento">Redefinir</button></td>
          </tr>
          <tr *ngIf="carregado && !carregando && !erro && usuarios.length===0"><td colspan="6" class="table-state">Nenhum usuário cadastrado.</td></tr>
        </tbody>
      </table>
    </div>
  </section>
  <p class="users-note">As senhas são armazenadas com BCrypt. Alterações de perfil, status ou senha invalidam os tokens anteriores do usuário afetado.</p>
</div>`,
  styles: [`
:host{display:block;min-height:100vh;background:#f3f6fb;color:#17243a;font-family:Arial,sans-serif}.users-shell{max-width:1200px;margin:auto;padding:32px 24px}.users-header,.list-heading{display:flex;align-items:center;justify-content:space-between;gap:16px}.users-header-actions{display:flex;gap:10px;flex-wrap:wrap}.appearance-button{background:#e8eef8;color:#243b5a}.users-header small{color:#4776b9;font-weight:700;letter-spacing:1px}.users-header h1{margin:8px 0}.users-header p,.users-note{color:#64748b}.users-card{background:white;border:1px solid #e2e8f0;border-radius:14px;padding:22px;margin-top:22px;box-shadow:0 5px 18px #14233a0a}.users-card h2{margin:0 0 18px;font-size:19px}form{display:grid;grid-template-columns:2fr 2fr 1fr auto;gap:14px;align-items:end}label{display:grid;gap:7px;font-size:13px;font-weight:600}input,select{box-sizing:border-box;width:100%;padding:11px;border:1px solid #cbd5e1;border-radius:8px;background:white;color:#17243a}label small,td small{display:block;color:#64748b;font-weight:400}button{border:0;border-radius:8px;padding:11px 15px;background:#2563eb;color:white;font-weight:600;cursor:pointer}button:disabled,select:disabled{opacity:.55;cursor:not-allowed}.secondary,.users-header button,.list-heading button{background:#e8eef8;color:#243b5a}table{width:100%;border-collapse:collapse;margin-top:14px}th,td{text-align:left;padding:12px;border-bottom:1px solid #e8edf4;font-size:13px}th{color:#64748b;font-size:11px}.inactive{color:#b45309}.msg{padding:12px 16px;border-radius:8px;margin-top:16px}.error{background:#fee2e2;color:#991b1b}.success{background:#dcfce7;color:#166534}.users-note{font-size:12px;margin-top:18px}.table-scroll{overflow:auto}.table-state{text-align:center;color:#64748b;padding:22px}@media(max-width:800px){form{grid-template-columns:1fr 1fr}.users-header{align-items:flex-start;flex-direction:column}}@media(max-width:520px){form{grid-template-columns:1fr}}
`]
})
export class UsuariosComponent implements OnInit {
  readonly tema = inject(ThemeService);
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly zone = inject(NgZone);
  private readonly cdr = inject(ChangeDetectorRef);

  usuarios: Usuario[] = [];
  erro = '';
  sucesso = '';
  carregando = false;
  carregado = false;
  salvando = false;
  acaoEmAndamento = false;
  usuarioEmAcaoId: number | null = null;
  novo = { username: '', senha: '', role: 'OPERADOR' as 'ADMIN' | 'OPERADOR' };

  ngOnInit(): void {
    void this.carregar();
  }

  voltar(): void {
    void this.router.navigate(['/']);
  }

  async carregar(): Promise<void> {
    if (this.carregando || this.acaoEmAndamento) return;
    this.carregando = true;
    this.erro = '';
    this.cdr.detectChanges();
    try {
      const dados = await firstValueFrom(this.http.get<Usuario[]>('/api/usuarios'));
      this.zone.run(() => {
        this.usuarios = dados ?? [];
      });
    } catch (e: any) {
      this.zone.run(() => {
        this.erro = e?.error?.detail || e?.error?.message || e?.error?.erro || `Não foi possível carregar os usuários (HTTP ${e?.status || 'desconhecido'}).`;
      });
    } finally {
      this.zone.run(() => {
        this.carregando = false;
        this.carregado = true;
        this.cdr.detectChanges();
      });
    }
  }

  async criar(): Promise<void> {
    if (this.salvando || this.carregando || this.acaoEmAndamento) return;
    this.erro = '';
    this.sucesso = '';
    this.salvando = true;
    this.cdr.detectChanges();
    try {
      await firstValueFrom(this.http.post('/api/usuarios', this.novo));
      this.zone.run(() => {
        this.novo = { username: '', senha: '', role: 'OPERADOR' };
        this.sucesso = 'Usuário criado com sucesso.';
      });
      await this.carregar();
    } catch (e: any) {
      this.zone.run(() => {
        this.erro = e?.error?.detail || e?.error?.message || e?.error?.erro || 'Não foi possível criar o usuário. Verifique se o login já existe e se a senha tem pelo menos 12 caracteres.';
      });
    } finally {
      this.zone.run(() => {
        this.salvando = false;
        this.cdr.detectChanges();
      });
    }
  }

  async alterarPerfil(u: Usuario, role: 'ADMIN' | 'OPERADOR'): Promise<void> {
    if (u.role === role || this.acaoEmAndamento || this.carregando) return;
    this.iniciarAcao(u.id);
    try {
      const atualizado = await firstValueFrom(this.http.patch<Usuario>(`/api/usuarios/${u.id}/perfil`, { role }));
      this.zone.run(() => {
        this.atualizarUsuario(atualizado);
        this.sucesso = 'Perfil atualizado. As sessões anteriores desse usuário foram invalidadas.';
        this.erro = '';
      });
    } catch (e: any) {
      this.zone.run(() => {
        this.erro = e?.error?.detail || e?.error?.message || e?.error?.erro || 'Não foi possível alterar o perfil.';
      });
      await this.carregarAposAcao();
    } finally {
      this.finalizarAcao();
    }
  }

  async alterarStatus(u: Usuario): Promise<void> {
    if (this.acaoEmAndamento || this.carregando) return;
    this.iniciarAcao(u.id);
    const ativo = !u.ativo;
    try {
      const atualizado = await firstValueFrom(this.http.patch<Usuario>(`/api/usuarios/${u.id}/status`, { ativo }));
      this.zone.run(() => {
        this.atualizarUsuario(atualizado);
        this.sucesso = `Usuário ${ativo ? 'ativado' : 'desativado'} com sucesso.`;
        this.erro = '';
      });
    } catch (e: any) {
      this.zone.run(() => {
        this.erro = e?.error?.detail || e?.error?.message || e?.error?.erro || 'Não foi possível alterar o status.';
      });
      await this.carregarAposAcao();
    } finally {
      this.finalizarAcao();
    }
  }

  async redefinirSenha(u: Usuario): Promise<void> {
    if (this.acaoEmAndamento || this.carregando) return;
    const novaSenha = prompt(`Nova senha para ${u.username} (mínimo de 12 caracteres):`);
    if (novaSenha === null) return;
    if (novaSenha.length < 12) {
      this.erro = 'A senha deve ter pelo menos 12 caracteres.';
      this.sucesso = '';
      return;
    }
    this.iniciarAcao(u.id);
    try {
      await firstValueFrom(this.http.put(`/api/usuarios/${u.id}/senha`, { novaSenha }));
      this.zone.run(() => {
        this.sucesso = 'Senha redefinida. Os tokens anteriores foram invalidados.';
        this.erro = '';
      });
    } catch (e: any) {
      this.zone.run(() => {
        this.erro = e?.error?.detail || e?.error?.message || e?.error?.erro || 'Não foi possível redefinir a senha.';
      });
    } finally {
      this.finalizarAcao();
    }
  }

  private iniciarAcao(id: number): void {
    this.acaoEmAndamento = true;
    this.usuarioEmAcaoId = id;
    this.erro = '';
    this.sucesso = '';
    this.cdr.detectChanges();
  }

  private finalizarAcao(): void {
    this.zone.run(() => {
      this.acaoEmAndamento = false;
      this.usuarioEmAcaoId = null;
      this.cdr.detectChanges();
    });
  }

  private atualizarUsuario(atualizado: Usuario): void {
    this.usuarios = this.usuarios.map(u => u.id === atualizado.id ? atualizado : u);
  }

  private async carregarAposAcao(): Promise<void> {
    // Atualiza a lista após uma resposta de erro, mas sem permitir uma segunda ação simultânea.
    this.acaoEmAndamento = false;
    await this.carregar();
    this.acaoEmAndamento = true;
    this.cdr.detectChanges();
  }
}
