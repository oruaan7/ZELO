import { CommonModule } from '@angular/common'; import { HttpClient, HttpParams } from '@angular/common/http'; import { ChangeDetectorRef, Component, OnInit, NgZone, inject } from '@angular/core'; import { FormsModule } from '@angular/forms'; import { Router } from '@angular/router'; import { firstValueFrom } from 'rxjs'; import { ThemeService } from './theme.service';
type Registro={id:number;usuario:string;operacao:string;modulo:string;descricao:string;metodoHttp:string;caminho:string;statusHttp:number;criadoEm:string};
@Component({standalone:true,selector:'app-auditoria',imports:[CommonModule,FormsModule],template:`<main class="shell"><header><div><small>SEGURANÇA E RASTREABILIDADE</small><h1>Auditoria de atividades</h1><p>Histórico de operações realizadas pelos usuários.</p></div><div class="header-actions"><button class="appearance-button" (click)="tema.alternarTema()">{{tema.tema==='light'?'☾ Modo escuro':'☀ Modo claro'}}</button><button (click)="voltar()">Voltar ao painel</button></div></header><section class="filters"><label>Usuário<input [(ngModel)]="f.usuario" placeholder="Buscar usuário"></label><label>Módulo<input [(ngModel)]="f.modulo" placeholder="Ex.: acessos, chaves"></label><label>Operação<select [(ngModel)]="f.operacao"><option value="">Todas</option><option>CADASTRO/OPERAÇÃO</option><option>ATUALIZAÇÃO</option><option>EXCLUSÃO</option></select></label><label>De<input type="date" [(ngModel)]="f.inicio"></label><label>Até<input type="date" [(ngModel)]="f.fim"></label><button (click)="carregar()" [disabled]="carregando">Filtrar</button></section><p class="msg" *ngIf="erro">{{erro}}</p><section class="table"><div class="top"><h2>Registros ({{registros.length}})</h2><button (click)="carregar()" [disabled]="carregando">Atualizar</button></div><div class="scroll"><table><thead><tr><th>Data e hora</th><th>Usuário</th><th>Módulo</th><th>Operação</th><th>Detalhes</th><th>HTTP</th></tr></thead><tbody><tr *ngFor="let r of registros"><td>{{r.criadoEm | date:'dd/MM/yyyy HH:mm:ss'}}</td><td>{{r.usuario}}</td><td>{{r.modulo}}</td><td>{{r.operacao}}</td><td>{{r.descricao}}</td><td>{{r.statusHttp}}</td></tr><tr *ngIf="carregando"><td colspan="6">Carregando registros de auditoria…</td></tr><tr *ngIf="!carregando && carregado && !erro && !registros.length"><td colspan="6">Nenhuma atividade encontrada.</td></tr></tbody></table></div></section><p class="note">O histórico é somente leitura, acessível apenas ao ADMIN e limitado aos 500 registros mais recentes que correspondem aos filtros.</p></main>`,styles:[`:host{display:block;min-height:100vh;background:#f3f6fb;color:#17243a;font-family:Arial}.shell{max-width:1300px;margin:auto;padding:30px 22px}header,.top{display:flex;justify-content:space-between;align-items:center;gap:16px}.header-actions{display:flex;gap:10px;flex-wrap:wrap}.appearance-button{background:#e8eef8;color:#243b5a}small{color:#2563eb;font-weight:bold;letter-spacing:1px}h1{margin:8px 0}p{color:#64748b}button{border:0;border-radius:8px;padding:11px 15px;background:#2563eb;color:white;cursor:pointer}.filters,.table{background:white;border:1px solid #e2e8f0;border-radius:13px;padding:18px;margin-top:20px}.filters{display:grid;grid-template-columns:repeat(5,1fr) auto;gap:12px;align-items:end}label{display:grid;gap:6px;font-size:12px;font-weight:bold}input,select{padding:10px;border:1px solid #cbd5e1;border-radius:7px;min-width:0}.scroll{overflow:auto}table{border-collapse:collapse;width:100%;margin-top:12px}th,td{text-align:left;padding:12px;border-bottom:1px solid #e8edf4;font-size:13px}th{color:#64748b}.note{font-size:12px}.msg{color:#b91c1c}@media(max-width:850px){.filters{grid-template-columns:repeat(2,1fr)}}` ]})
export class AuditoriaComponent implements OnInit {
  readonly tema = inject(ThemeService);
  private http = inject(HttpClient);
  private router = inject(Router);
  private zone = inject(NgZone);
  private cdr = inject(ChangeDetectorRef);

  registros: Registro[] = [];
  erro = '';
  carregando = false;
  carregado = false;
  f = { usuario: '', modulo: '', operacao: '', inicio: '', fim: '' };

  ngOnInit(): void {
    // A consulta inicial ocorre no ciclo de vida do componente, após sua criação
    // pelo Router, garantindo estado visual explícito durante o carregamento.
    void this.carregar();
  }

  voltar(): void {
    void this.router.navigate(['/']);
  }

  async carregar(): Promise<void> {
    if (this.carregando) return;

    this.carregando = true;
    this.erro = '';
    this.cdr.detectChanges();

    let p = new HttpParams();
    Object.entries(this.f).forEach(([k, v]) => {
      if (v) p = p.set(k, v);
    });

    try {
      const dados = await firstValueFrom(
        this.http.get<Registro[]>('/api/auditoria', { params: p })
      );
      this.zone.run(() => {
        this.registros = dados ?? [];
        this.erro = '';
      });
    } catch (e: any) {
      this.zone.run(() => {
        this.erro = e?.error?.erro
          || e?.error?.message
          || `Falha ao carregar auditoria (HTTP ${e?.status || 'desconhecido'}). Verifique o backend.`;
      });
    } finally {
      this.zone.run(() => {
        this.carregando = false;
        this.carregado = true;
        this.cdr.detectChanges();
      });
    }
  }
}
