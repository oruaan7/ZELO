import { CommonModule, DatePipe } from '@angular/common';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnInit, OnDestroy, NgZone, inject } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ThemeService } from './theme.service';
import { firstValueFrom, interval, Subscription } from 'rxjs';
type Tipo='VISITANTE'|'MORADOR'|'ENTREGADOR'|'FUNCIONARIO';
interface Acesso {id:number;nome:string;tipo:Tipo;entrada:string;saida:string|null;destino:string;pessoaVisitada:string;motivo:string;observacoes:string}
interface Pagina {content:Acesso[];totalElements:number;totalPages:number;number:number}
@Component({selector:'app-dashboard',standalone:true,imports:[CommonModule,FormsModule,DatePipe],templateUrl:'./dashboard.component.html'})
export class DashboardComponent implements OnInit, OnDestroy {
 readonly tema = inject(ThemeService);
 private http=inject(HttpClient); private zone=inject(NgZone); private cdr=inject(ChangeDetectorRef); readonly router=inject(Router); private api='/api/acessos'; private refreshSub?: Subscription; private atualizandoAutomaticamente=false; private readonly headersSemCache = new HttpHeaders({'Cache-Control':'no-cache','Pragma':'no-cache'});
 paginaAtiva: 'visao'|'acessos' = 'visao';
 usuarioLogado='';
 perfilUsuario='';
 hoje = new Date();
 registros:Acesso[]=[]; busca=''; situacao='TODOS'; tipoFiltro=''; inicio=''; fim=''; carregando=false; erro=''; sucesso='';
 indicadores={entradasHoje:0,presentes:0,saidasHoje:0}; total=0;
 periodoGrafico='semana'; movimentacao:any={serie:[],horariosPico:[]}; presentes:Acesso[]=[]; alertas:Acesso[]=[]; limiteAlertaHoras=8; notificacoes:Array<{titulo:string;descricao:string;tipo:string}> = [];
 editandoId:number|null=null;
 editForm={nome:'',tipo:'VISITANTE' as Tipo,destino:'',pessoaVisitada:'',motivo:'',observacoes:''};
 form={nome:'',tipo:'VISITANTE' as Tipo,destino:'',pessoaVisitada:'',motivo:'',observacoes:''};
 ngOnInit(){void firstValueFrom(this.http.get<{id:number;username:string;role:string}>('/api/auth/me')).then(u=>{this.usuarioLogado=u.username;this.perfilUsuario=u.role;void this.iniciarAplicacao();}).catch(()=>{sessionStorage.removeItem('portaria_access_token');void this.router.navigate(['/login']);});}
 private async iniciarAplicacao(){await this.atualizar();await this.atualizarPainelOperacional();this.refreshSub?.unsubscribe();this.refreshSub=interval(5000).subscribe(()=>{if(!this.atualizandoAutomaticamente){void this.atualizarSilencioso();void this.atualizarPainelOperacional();}});}
 sair(){this.refreshSub?.unsubscribe();sessionStorage.removeItem('portaria_access_token');this.registros=[];this.usuarioLogado='';this.erro='';this.sucesso='';void this.router.navigate(['/login']);}
 ngOnDestroy(){this.refreshSub?.unsubscribe();}
 navegar(pagina:'visao'|'acessos'){this.paginaAtiva=pagina; const id=pagina==='visao'?'visao-geral':'controle-acessos'; document.getElementById(id)?.scrollIntoView({behavior:'smooth',block:'start'});}
 async atualizarPainelOperacional(){
  try{
   const resultados=await Promise.allSettled([
    firstValueFrom(this.http.get<any>(this.api+'/presentes',{headers:this.headersSemCache,params:{_ts:String(Date.now())}})),
    firstValueFrom(this.http.get<any>(this.api+'/alertas',{params:{limiteHoras:String(this.limiteAlertaHoras),_ts:String(Date.now())},headers:this.headersSemCache})),
    firstValueFrom(this.http.get<any>(this.api+'/movimentacao',{params:{periodo:this.periodoGrafico,_ts:String(Date.now())},headers:this.headersSemCache})),
    firstValueFrom(this.http.get<typeof this.indicadores>(this.api+'/indicadores',{headers:this.headersSemCache,params:{_ts:String(Date.now())}}))
   ]);
   const [p,a,m,i]=resultados;
   if(p.status==='fulfilled')this.presentes=p.value.registros||[];
   if(a.status==='fulfilled')this.alertas=a.value.registros||[];
   if(m.status==='fulfilled')this.movimentacao=m.value;
   if(i.status==='fulfilled')this.indicadores={...i.value};
   const falhas=resultados.filter(r=>r.status==='rejected') as PromiseRejectedResult[];
   this.notificacoes=[];
   if(this.alertas.length)this.notificacoes.push({titulo:`${this.alertas.length} acesso(s) sem saída há mais de ${this.limiteAlertaHoras} horas`,descricao:'Verifique a permanência e registre a saída somente após confirmação.',tipo:'warning'});
   if(this.indicadores.presentes>this.presentes.length)this.notificacoes.push({titulo:'Lista de presentes limitada',descricao:`Existem ${this.indicadores.presentes} acessos abertos. A lista apresenta até 100 registros.`,tipo:'info'});
   if(falhas.length)this.notificacoes.push({titulo:'Falha ao atualizar parte do painel',descricao:'Uma ou mais consultas operacionais falharam. Os dados disponíveis foram mantidos; tente atualizar novamente.',tipo:'error'});
   this.cdr.detectChanges();
   if(falhas.some(f=>f.reason?.status===401))this.sair();
  }catch(e:any){if(e?.status===401)this.sair();else{this.notificacoes=[{titulo:'Não foi possível atualizar o painel',descricao:e?.error?.erro||e?.message||'Verifique a conexão com a API.',tipo:'error'}];this.cdr.detectChanges();}}
 }
 alterarPeriodoGrafico(){void this.atualizarPainelOperacional();}
 alturaBarra(valor:number):number{const max=Math.max(1,...(this.movimentacao.serie||[]).map((x:any)=>Number(x.total)||0));return Math.max(4,Math.round((Number(valor)||0)/max*100));}
 atalhar(destino:string){if(destino==='entrada'){this.navegar('acessos');document.getElementById('controle-acessos')?.scrollIntoView({behavior:'smooth'});}else if(destino==='presentes'){document.getElementById('painel-presentes')?.scrollIntoView({behavior:'smooth'});}else if(destino==='modulos'){void this.router.navigate(['/modulos']);}else if(destino==='auditoria'){void this.router.navigate(['/auditoria']);}}
 private validarDatasFiltro(): boolean {
  if (this.inicio && this.fim && this.inicio > this.fim) {
   this.erro='Período inválido: a data inicial não pode ser posterior à data final. Corrija as datas do histórico.';
   this.sucesso='';
   return false;
  }
  return true;
 }
 private async atualizarSilencioso(){if(!this.validarDatasFiltro())return;this.atualizandoAutomaticamente=true;try{let p=new HttpParams().set('_ts',String(Date.now())).set('situacao',this.situacao).set('pagina','0').set('tamanho','100');if(this.busca.trim())p=p.set('busca',this.busca.trim());if(this.tipoFiltro)p=p.set('tipo',this.tipoFiltro);if(this.inicio)p=p.set('inicio',this.inicio);if(this.fim)p=p.set('fim',this.fim);const page=await firstValueFrom(this.http.get<Pagina>(this.api,{params:p,headers:this.headersSemCache}));const indicadores=await firstValueFrom(this.http.get<typeof this.indicadores>(this.api+'/indicadores',{headers:this.headersSemCache}));this.zone.run(()=>{this.registros=[...page.content];this.total=page.totalElements;this.indicadores={...indicadores};this.cdr.detectChanges();});}catch(e:any){if(e?.status===401)this.zone.run(()=>this.sair());}finally{this.atualizandoAutomaticamente=false;this.zone.run(()=>this.cdr.detectChanges());}}
 async atualizar(){this.erro='';if(!this.validarDatasFiltro()){this.cdr.detectChanges();return;}this.carregando=true;try{let p=new HttpParams().set('_ts',String(Date.now())).set('situacao',this.situacao).set('pagina','0').set('tamanho','100');if(this.busca.trim())p=p.set('busca',this.busca.trim());if(this.tipoFiltro)p=p.set('tipo',this.tipoFiltro);if(this.inicio)p=p.set('inicio',this.inicio);if(this.fim)p=p.set('fim',this.fim);const page=await firstValueFrom(this.http.get<Pagina>(this.api,{params:p,headers:this.headersSemCache}));this.registros=page.content;this.total=page.totalElements;this.indicadores=await firstValueFrom(this.http.get<typeof this.indicadores>(this.api+'/indicadores',{headers:this.headersSemCache}));this.cdr.detectChanges();}catch(e:any){if(e?.status===401){this.sair();}else{this.erro=e?.error?.erro||'Não foi possível conectar à API. Verifique se os serviços Docker estão ativos.';}}finally{this.carregando=false;this.cdr.detectChanges();}}
 async cadastrar(){
  this.erro='';this.sucesso='';
  if(!this.form.nome.trim()){this.erro='Informe o nome da pessoa.';return;}
  const dados={...this.form};
  try{
   const criado=await firstValueFrom(this.http.post<Acesso>(this.api,dados));
   // Mostra o registro retornado pela API imediatamente, sem depender do próximo polling.
   this.registros=[criado,...this.registros.filter(r=>r.id!==criado.id)];
   this.total=Math.max(this.total+1, this.registros.length);
   this.form={nome:'',tipo:'VISITANTE',destino:'',pessoaVisitada:'',motivo:'',observacoes:''};
   await this.recarregarAposMovimentacao();
   this.sucesso='Entrada cadastrada com sucesso. Os campos foram limpos e o histórico atualizado.';
  }catch(e:any){this.erro=e?.error?.erro||'Não foi possível cadastrar o acesso.';}
 }
 async encerrar(a:Acesso){
  if(!confirm(`Registrar saída de ${a.nome}?`))return;
  this.erro='';this.sucesso='';
  try{
   const encerrado=await firstValueFrom(this.http.post<Acesso>(`${this.api}/${a.id}/saida`,{}));
   // Atualiza a linha na tela assim que a API confirmar a saída.
   this.registros=this.registros.map(r=>r.id===encerrado.id?encerrado:r);
   await this.recarregarAposMovimentacao();
   this.sucesso=`Saída de ${a.nome} registrada. O histórico foi atualizado.`;
  }catch(e:any){this.erro=e?.error?.erro||'Não foi possível registrar a saída.';}
 }

 iniciarEdicao(a:Acesso){this.editandoId=a.id;this.editForm={nome:a.nome,tipo:a.tipo,destino:a.destino||'',pessoaVisitada:a.pessoaVisitada||'',motivo:a.motivo||'',observacoes:a.observacoes||''};this.erro='';this.sucesso='';}
 cancelarEdicao(){this.editandoId=null;}
 async salvarEdicao(){
  if(this.editandoId===null)return;
  if(!this.editForm.nome.trim()){this.erro='Informe o nome da pessoa.';return;}
  const id=this.editandoId;this.erro='';this.sucesso='';
  try{await firstValueFrom(this.http.put<Acesso>(`${this.api}/${id}`,{...this.editForm}));this.editandoId=null;await this.atualizar();this.sucesso=`Registro #${id} editado com sucesso.`;}
  catch(e:any){this.erro=e?.error?.erro||'Não foi possível editar o registro.';}
 }
 async excluir(a:Acesso){
  if(!confirm(`Excluir permanentemente o registro #${a.id} de ${a.nome}? Esta ação não pode ser desfeita.`))return;
  this.erro='';this.sucesso='';
  try{await firstValueFrom(this.http.delete<void>(`${this.api}/${a.id}`));this.registros=this.registros.filter(r=>r.id!==a.id);this.total=Math.max(0,this.total-1);await this.atualizar();this.sucesso=`Registro #${a.id} excluído com sucesso.`;}
  catch(e:any){this.erro=e?.error?.erro||'Não foi possível excluir o registro.';}
 }
 private async recarregarAposMovimentacao(){
  // Evita que filtros antigos escondam a entrada ou a saída recém-registrada.
  this.situacao='TODOS';this.busca='';this.tipoFiltro='';this.inicio='';this.fim='';
  await this.atualizar();
 }
 limpar(){this.form={nome:'',tipo:'VISITANTE',destino:'',pessoaVisitada:'',motivo:'',observacoes:''};}
 tipoLabel(t:Tipo){return ({VISITANTE:'Visitante',MORADOR:'Morador',ENTREGADOR:'Entregador',FUNCIONARIO:'Funcionário'} as Record<Tipo,string>)[t];}
}
