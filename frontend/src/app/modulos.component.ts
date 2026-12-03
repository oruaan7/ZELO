import { CommonModule, DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ChangeDetectorRef, Component, NgZone, OnInit, OnDestroy, inject } from '@angular/core';
import { interval, Subscription } from 'rxjs';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ThemeService } from './theme.service';

type Aba = 'visitantes' | 'encomendas' | 'funcionarios' | 'chaves' | 'prestadores';

@Component({
  selector: 'app-modulos',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './modulos.component.html'
})
export class ModulosComponent implements OnInit, OnDestroy {
  readonly tema = inject(ThemeService);
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly zone = inject(NgZone);
  private readonly cdr = inject(ChangeDetectorRef);

  private operacaoEmAndamento = false;
  private atualizacaoSub?: Subscription;
  aba: Aba = 'visitantes';
  erro = '';
  sucesso = '';
  carregando = false;
  busca = '';

  visitantes: any[] = [];
  encomendas: any[] = [];
  funcionarios: any[] = [];
  chaves: any[] = [];
  prestadores: any[] = [];
  movimentacoes: any[] = [];

  editId: number | null = null;
  visitante: any = this.novoVisitante();
  funcionario: any = this.novoFuncionario();
  prestador: any = this.novoPrestador();
  encomenda: any = { destinatario: '', identificacaoEntregador: '', descricao: '', recebidaPor: '', observacoes: '' };
  chave: any = { codigo: '', descricao: '', local: '' };
  emprestimo: any = { responsavelRetirada: '', documentoResponsavel: '', autorizadoPor: '', observacoes: '' };
  retiradaPor: Record<number, string> = {};
  devolucaoPor: Record<number, string> = {};

  ngOnInit(): void {
    // Carrega a listagem assim que a tela é inicializada, sem exigir clique em Buscar.
    void this.carregarAba();
    // Mantém a aba visível sincronizada com alterações feitas por outros operadores.
    this.atualizacaoSub = interval(15000).subscribe(() => {
      if (!this.carregando && !this.operacaoEmAndamento) void this.carregarAba(false);
    });
  }

  ngOnDestroy(): void {
    this.atualizacaoSub?.unsubscribe();
  }

  private atualizarTela(): void {
    this.zone.run(() => this.cdr.detectChanges());
  }

  novoVisitante(): any {
    return {
      nome: '', cpf: '', telefone: '', pessoaAutorizadora: '', destino: '',
      validadeInicio: this.hoje(), validadeFim: this.hoje(), situacao: 'ATIVO'
    };
  }

  novoFuncionario(): any {
    return { nome: '', cpf: '', telefone: '', setor: '', funcao: '', situacao: 'ATIVO' };
  }

  novoPrestador(): any {
    return {
      nome: '', cpf: '', telefone: '', empresa: '', servicoPrestado: '',
      responsavelAutorizacao: '', situacao: 'ATIVO'
    };
  }

  /** Aplica a máscara 000.000.000-00 sem permitir mais de 11 dígitos. */
  formatarCpf(valor: string): string {
    const n = (valor || '').replace(/\D/g, '').slice(0, 11);
    return n
      .replace(/^(\d{3})(\d)/, '$1.$2')
      .replace(/^(\d{3})\.(\d{3})(\d)/, '$1.$2.$3')
      .replace(/\.(\d{3})(\d{1,2})$/, '.$1-$2');
  }

  /** Validação local para feedback imediato; o backend continua sendo a validação definitiva. */
  cpfValido(valor: string): boolean {
    const cpf = (valor || '').replace(/\D/g, '');
    if (cpf.length !== 11 || /^(\d)\1{10}$/.test(cpf)) return false;
    const calcularDigito = (base: string, pesoInicial: number): number => {
      let soma = 0;
      for (let i = 0; i < base.length; i++) soma += Number(base[i]) * (pesoInicial - i);
      const resto = (soma * 10) % 11;
      return resto === 10 ? 0 : resto;
    };
    const primeiro = calcularDigito(cpf.substring(0, 9), 10);
    const segundo = calcularDigito(cpf.substring(0, 10), 11);
    return primeiro === Number(cpf[9]) && segundo === Number(cpf[10]);
  }

  cpfStatus(valor: string): string {
    const tamanho = (valor || '').replace(/\D/g, '').length;
    if (!tamanho) return 'Informe o CPF.';
    if (tamanho < 11) return 'Digite os 11 números do CPF.';
    return this.cpfValido(valor) ? 'CPF válido.' : 'CPF inválido. Confira os números digitados.';
  }

  hoje(): string {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  /** Atualiza somente a aba visível. Uma falha de consulta não desfaz uma operação já confirmada pela API. */
  async carregarAba(exibirErro = true): Promise<boolean> {
    this.carregando = true;
    if (exibirErro) this.erro = '';
    this.atualizarTela();

    try {
      switch (this.aba) {
        case 'visitantes':
          this.visitantes = await firstValueFrom(this.http.get<any[]>('/api/visitantes-autorizados', {
            params: this.busca ? { busca: this.busca } : {}
          }));
          break;
        case 'funcionarios':
          this.funcionarios = await firstValueFrom(this.http.get<any[]>('/api/funcionarios'));
          break;
        case 'prestadores':
          this.prestadores = await firstValueFrom(this.http.get<any[]>('/api/prestadores-servicos', {
            params: this.busca ? { busca: this.busca } : {}
          }));
          break;
        case 'encomendas':
          this.encomendas = await firstValueFrom(this.http.get<any[]>('/api/encomendas', {
            params: this.busca ? { destinatario: this.busca } : {}
          }));
          break;
        case 'chaves': {
          // As duas consultas são independentes: uma falha não deve impedir a outra de atualizar.
          const resultados = await Promise.allSettled([
            firstValueFrom(this.http.get<any[]>('/api/chaves')),
            firstValueFrom(this.http.get<any[]>('/api/movimentacoes-chaves'))
          ]);
          if (resultados[0].status === 'fulfilled') this.chaves = resultados[0].value;
          if (resultados[1].status === 'fulfilled') this.movimentacoes = resultados[1].value;
          const falha = resultados.find(r => r.status === 'rejected');
          if (falha?.status === 'rejected') throw falha.reason;
          break;
        }
      }
      return true;
    } catch (e: any) {
      if (e?.status === 401) {
        this.router.navigate(['/login']);
      } else if (exibirErro) {
        this.erro = e?.error?.erro || e?.error?.message || 'Falha ao atualizar os dados.';
      }
      return false;
    } finally {
      this.carregando = false;
      this.atualizarTela();
    }
  }

  private async concluirOperacao(mensagem: string): Promise<void> {
    const atualizado = await this.carregarAba(false);
    this.erro = '';
    this.sucesso = atualizado
      ? mensagem
      : `${mensagem} A operação foi gravada, mas a listagem não pôde ser atualizada. Tente atualizar a aba.`;
    this.atualizarTela();
  }

  selecionar(a: Aba): void {
    this.aba = a;
    this.editId = null;
    this.busca = '';
    this.sucesso = '';
    this.erro = '';
    void this.carregarAba();
    this.atualizarTela();
  }

  private falha(e: any, msg: string): void {
    this.erro = e?.error?.erro || e?.error?.message || msg;
    this.sucesso = '';
  }

  private async salvar(url: string, body: any, id: number | null, reset: () => void): Promise<void> {
    if (this.operacaoEmAndamento) return;
    this.operacaoEmAndamento = true;
    this.erro = '';
    this.sucesso = '';
    try {
      if (id !== null) await firstValueFrom(this.http.put(`${url}/${id}`, body));
      else await firstValueFrom(this.http.post(url, body));
      reset();
      this.editId = null;
      await this.concluirOperacao(id !== null ? 'Registro atualizado com sucesso.' : 'Cadastro realizado com sucesso.');
    } catch (e: any) {
      this.falha(e, 'Não foi possível salvar o registro.');
    } finally {
      this.operacaoEmAndamento = false;
      this.atualizarTela();
    }
  }

  editar(tipo: 'visitante' | 'funcionario' | 'prestador', x: any): void {
    this.editId = x.id;
    const { id, criadoEm, ...dados } = x;
    if (tipo === 'visitante') this.visitante = { ...dados };
    if (tipo === 'funcionario') this.funcionario = { ...dados };
    if (tipo === 'prestador') this.prestador = { ...dados };
    window.scrollTo({ top: 0, behavior: 'smooth' });
    this.atualizarTela();
  }

  cancelar(): void {
    this.editId = null;
    this.visitante = this.novoVisitante();
    this.funcionario = this.novoFuncionario();
    this.prestador = this.novoPrestador();
    this.chave = { codigo: '', descricao: '', local: '' };
    this.atualizarTela();
  }

  salvarVisitante(): Promise<void> {
    if (!this.cpfValido(this.visitante.cpf)) { this.erro = this.cpfStatus(this.visitante.cpf); this.sucesso = ''; return Promise.resolve(); }
    return this.salvar('/api/visitantes-autorizados', this.visitante, this.editId, () => this.visitante = this.novoVisitante());
  }

  salvarFuncionario(): Promise<void> {
    if (!this.cpfValido(this.funcionario.cpf)) { this.erro = this.cpfStatus(this.funcionario.cpf); this.sucesso = ''; return Promise.resolve(); }
    return this.salvar('/api/funcionarios', this.funcionario, this.editId, () => this.funcionario = this.novoFuncionario());
  }

  salvarPrestador(): Promise<void> {
    if (!this.cpfValido(this.prestador.cpf)) { this.erro = this.cpfStatus(this.prestador.cpf); this.sucesso = ''; return Promise.resolve(); }
    return this.salvar('/api/prestadores-servicos', this.prestador, this.editId, () => this.prestador = this.novoPrestador());
  }

  async excluir(tipo: 'visitante' | 'funcionario' | 'prestador', x: any): Promise<void> {
    if (this.operacaoEmAndamento || !confirm(`Excluir o cadastro de ${x.nome}?`)) return;
    this.operacaoEmAndamento = true;
    const base = {
      visitante: '/api/visitantes-autorizados',
      funcionario: '/api/funcionarios',
      prestador: '/api/prestadores-servicos'
    }[tipo];
    try {
      await firstValueFrom(this.http.delete(`${base}/${x.id}`));
      await this.concluirOperacao('Cadastro excluído.');
    } catch (e: any) {
      this.falha(e, 'Não foi possível excluir.');
    } finally {
      this.operacaoEmAndamento = false;
      this.atualizarTela();
    }
  }

  async receberEncomenda(): Promise<void> {
    if (this.operacaoEmAndamento) return;
    this.operacaoEmAndamento = true;
    try {
      await firstValueFrom(this.http.post('/api/encomendas', this.encomenda));
      this.encomenda = { destinatario: '', identificacaoEntregador: '', descricao: '', recebidaPor: '', observacoes: '' };
      await this.concluirOperacao('Encomenda registrada.');
    } catch (e: any) {
      this.falha(e, 'Não foi possível registrar a encomenda.');
    } finally {
      this.operacaoEmAndamento = false;
      this.atualizarTela();
    }
  }

  async retirarEncomenda(x: any): Promise<void> {
    if (this.operacaoEmAndamento) return;
    const nome = (this.retiradaPor[x.id] || '').trim();
    if (!nome) { this.erro = 'Informe quem está retirando a encomenda.'; return; }
    this.operacaoEmAndamento = true;
    try {
      await firstValueFrom(this.http.patch(`/api/encomendas/${x.id}/retirada`, { retiradaPor: nome }));
      delete this.retiradaPor[x.id];
      await this.concluirOperacao('Retirada registrada.');
    } catch (e: any) {
      this.falha(e, 'Não foi possível registrar a retirada.');
    } finally {
      this.operacaoEmAndamento = false;
      this.atualizarTela();
    }
  }

  async salvarChave(): Promise<void> {
    if (this.operacaoEmAndamento) return;
    this.operacaoEmAndamento = true;
    try {
      if (this.editId !== null) {
        const situacao = this.chaves.find(x => x.id === this.editId)?.situacao || 'DISPONIVEL';
        await firstValueFrom(this.http.put(`/api/chaves/${this.editId}`, { ...this.chave, situacao }));
      } else {
        await firstValueFrom(this.http.post('/api/chaves', this.chave));
      }
      this.chave = { codigo: '', descricao: '', local: '' };
      this.editId = null;
      await this.concluirOperacao('Chave salva com sucesso.');
    } catch (e: any) {
      this.falha(e, 'Não foi possível salvar a chave.');
    } finally {
      this.operacaoEmAndamento = false;
      this.atualizarTela();
    }
  }

  editarChave(x: any): void {
    this.editId = x.id;
    this.chave = { codigo: x.codigo, descricao: x.descricao, local: x.local || '' };
    window.scrollTo({ top: 0, behavior: 'smooth' });
    this.atualizarTela();
  }

  async emprestar(x: any): Promise<void> {
    if (this.operacaoEmAndamento) return;
    if (!this.emprestimo.responsavelRetirada.trim()) {
      this.erro = 'Informe quem está retirando a chave.';
      this.sucesso = '';
      return;
    }
    this.operacaoEmAndamento = true;
    try {
      await firstValueFrom(this.http.post(`/api/chaves/${x.id}/emprestimos`, this.emprestimo));
      this.emprestimo = { responsavelRetirada: '', documentoResponsavel: '', autorizadoPor: '', observacoes: '' };
      await this.concluirOperacao(`Empréstimo da chave ${x.codigo} registrado.`);
    } catch (e: any) {
      this.falha(e, 'Não foi possível emprestar a chave.');
    } finally {
      this.operacaoEmAndamento = false;
      this.atualizarTela();
    }
  }

  async devolver(x: any): Promise<void> {
    if (this.operacaoEmAndamento) return;
    const recebido = (this.devolucaoPor[x.id] || '').trim();
    if (!recebido) { this.erro = 'Informe quem recebeu a chave.'; return; }
    this.operacaoEmAndamento = true;
    try {
      await firstValueFrom(this.http.patch(`/api/chaves/${x.id}/devolucao`, { recebidaPor: recebido }));
      delete this.devolucaoPor[x.id];
      await this.concluirOperacao(`Devolução da chave ${x.codigo} registrada.`);
    } catch (e: any) {
      this.falha(e, 'Não foi possível registrar a devolução.');
    } finally {
      this.operacaoEmAndamento = false;
      this.atualizarTela();
    }
  }

  voltar(): void {
    this.router.navigate(['/']);
  }
}
