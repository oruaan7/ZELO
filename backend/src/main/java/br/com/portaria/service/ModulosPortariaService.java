package br.com.portaria.service;

import br.com.portaria.dto.ModulosRequests.Visitante;
import br.com.portaria.dto.ModulosRequests.Prestador;
import br.com.portaria.dto.ModulosRequests.NovaEncomenda;
import br.com.portaria.dto.ModulosRequests.RetiradaEncomenda;
import br.com.portaria.dto.ModulosRequests.NovaChave;
import br.com.portaria.dto.ModulosRequests.AtualizarChave;
import br.com.portaria.dto.ModulosRequests.EmprestimoChave;
import br.com.portaria.dto.ModulosRequests.DevolucaoChave;
import br.com.portaria.entity.*;
import br.com.portaria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ModulosPortariaService {
 private final VisitanteAutorizadoRepository visitantes; private final FuncionarioRepository funcionarios; private final PrestadorServicoRepository prestadores;
 private final EncomendaRepository encomendas; private final ChaveRepository chaves; private final MovimentacaoChaveRepository movimentacoes;
 public ModulosPortariaService(VisitanteAutorizadoRepository v,FuncionarioRepository f,PrestadorServicoRepository p,EncomendaRepository e,ChaveRepository c,MovimentacaoChaveRepository m){visitantes=v;funcionarios=f;prestadores=p;encomendas=e;chaves=c;movimentacoes=m;}
 private static String cpf(String value){String n=value==null?"":value.replaceAll("\\D","");if(n.length()!=11||n.matches("(\\d)\\1{10}"))throw new IllegalArgumentException("CPF inválido.");int s=0;for(int i=0;i<9;i++)s+=(n.charAt(i)-48)*(10-i);int d=(s*10)%11;if(d==10)d=0;if(d!=n.charAt(9)-48)throw new IllegalArgumentException("CPF inválido.");s=0;for(int i=0;i<10;i++)s+=(n.charAt(i)-48)*(11-i);d=(s*10)%11;if(d==10)d=0;if(d!=n.charAt(10)-48)throw new IllegalArgumentException("CPF inválido.");return n;}
 private static <T> T exigir(T x,String tipo){if(x==null)throw new NoSuchElementException(tipo+" não encontrado(a).");return x;}
 @Transactional(readOnly=true) public List<VisitanteAutorizado> listarVisitantes(String q){return q==null||q.isBlank()?visitantes.findAll():visitantes.findByNomeContainingIgnoreCaseOrCpfContaining(q,q.replaceAll("\\D",""));}
 @Transactional public VisitanteAutorizado criarVisitante(Visitante r){if(r.validadeFim()==null||r.validadeInicio()==null)throw new IllegalArgumentException("Informe o período de validade do visitante.");if(r.validadeFim().isBefore(r.validadeInicio()))throw new IllegalArgumentException("A validade final não pode ser anterior à inicial.");String doc=cpf(r.cpf());if(visitantes.existsByCpf(doc))throw new IllegalArgumentException("Já existe visitante autorizado cadastrado com este CPF.");return visitantes.save(new VisitanteAutorizado(r.nome().trim(),doc,r.telefone(),r.pessoaAutorizadora().trim(),r.destino().trim(),r.validadeInicio(),r.validadeFim()));}
 @Transactional public VisitanteAutorizado atualizarVisitante(Long id,Visitante r){var x=exigir(visitantes.findById(id).orElse(null),"Visitante autorizado");if(r.validadeFim()==null||r.validadeInicio()==null)throw new IllegalArgumentException("Informe o período de validade do visitante.");if(r.validadeFim().isBefore(r.validadeInicio()))throw new IllegalArgumentException("A validade final não pode ser anterior à inicial.");String doc=cpf(r.cpf());if(visitantes.existsByCpfAndIdNot(doc,id))throw new IllegalArgumentException("Este CPF já está vinculado a outro visitante autorizado.");x.atualizar(r.nome().trim(),doc,r.telefone(),r.pessoaAutorizadora().trim(),r.destino().trim(),r.validadeInicio(),r.validadeFim(),r.situacao()==null?SituacaoCadastro.ATIVO:r.situacao());return x;}
 @Transactional public void excluirVisitante(Long id){visitantes.delete(exigir(visitantes.findById(id).orElse(null),"Visitante autorizado"));}
 @Transactional(readOnly=true) public List<Funcionario> listarFuncionarios(){return funcionarios.findAll();}
 @Transactional public Funcionario criarFuncionario(br.com.portaria.dto.ModulosRequests.Funcionario r){String doc=cpf(r.cpf());if(funcionarios.findByCpf(doc).isPresent())throw new IllegalArgumentException("Já existe funcionário cadastrado com este CPF.");return funcionarios.save(new Funcionario(r.nome().trim(),doc,r.telefone(),r.setor().trim(),r.funcao().trim()));}
 @Transactional public Funcionario atualizarFuncionario(Long id,br.com.portaria.dto.ModulosRequests.Funcionario r){var x=exigir(funcionarios.findById(id).orElse(null),"Funcionário");String doc=cpf(r.cpf());if(funcionarios.existsByCpfAndIdNot(doc,id))throw new IllegalArgumentException("Este CPF já está vinculado a outro funcionário.");x.atualizar(r.nome().trim(),doc,r.telefone(),r.setor().trim(),r.funcao().trim(),r.situacao()==null?SituacaoCadastro.ATIVO:r.situacao());return x;}
 @Transactional public void excluirFuncionario(Long id){funcionarios.delete(exigir(funcionarios.findById(id).orElse(null),"Funcionário"));}
 @Transactional(readOnly=true) public List<PrestadorServico> listarPrestadores(String q){return q==null||q.isBlank()?prestadores.findAll():prestadores.findByNomeContainingIgnoreCaseOrCpfContaining(q,q.replaceAll("\\D",""));}
 @Transactional public PrestadorServico criarPrestador(Prestador r){String doc=cpf(r.cpf());if(prestadores.existsByCpf(doc))throw new IllegalArgumentException("Já existe prestador cadastrado com este CPF.");return prestadores.save(new PrestadorServico(r.nome().trim(),doc,r.telefone(),r.empresa().trim(),r.servicoPrestado().trim(),r.responsavelAutorizacao().trim()));}
 @Transactional public PrestadorServico atualizarPrestador(Long id,Prestador r){var x=exigir(prestadores.findById(id).orElse(null),"Prestador");String doc=cpf(r.cpf());if(prestadores.existsByCpfAndIdNot(doc,id))throw new IllegalArgumentException("Este CPF já está vinculado a outro prestador.");x.atualizar(r.nome().trim(),doc,r.telefone(),r.empresa().trim(),r.servicoPrestado().trim(),r.responsavelAutorizacao().trim(),r.situacao()==null?SituacaoCadastro.ATIVO:r.situacao());return x;}
 @Transactional public void excluirPrestador(Long id){prestadores.delete(exigir(prestadores.findById(id).orElse(null),"Prestador"));}
 @Transactional(readOnly=true) public List<Encomenda> listarEncomendas(String destinatario){return destinatario==null||destinatario.isBlank()?encomendas.findAll():encomendas.findByDestinatarioContainingIgnoreCase(destinatario);}
 @Transactional public Encomenda receberEncomenda(NovaEncomenda r){return encomendas.save(new Encomenda(r.destinatario().trim(),r.identificacaoEntregador().trim(),r.descricao().trim(),r.recebidaPor().trim(),r.observacoes()));}
 @Transactional public Encomenda retirarEncomenda(Long id,RetiradaEncomenda r){var e=exigir(encomendas.findById(id).orElse(null),"Encomenda");e.registrarRetirada(r.retiradaPor().trim(),LocalDateTime.now());return e;}
 @Transactional(readOnly=true) public List<Chave> listarChaves(){return chaves.findAll();}
 @Transactional public Chave criarChave(NovaChave r){if(chaves.existsByCodigoIgnoreCase(r.codigo().trim()))throw new IllegalArgumentException("Já existe uma chave com este código.");return chaves.save(new Chave(r.codigo().trim(),r.descricao().trim(),r.local()));}
 @Transactional public Chave atualizarChave(Long id,AtualizarChave r){var c=exigir(chaves.findById(id).orElse(null),"Chave");if(chaves.existsByCodigoIgnoreCaseAndIdNot(r.codigo().trim(),id))throw new IllegalArgumentException("Já existe uma chave com este código.");if(movimentacoes.findFirstByChaveIdAndDevolvidaEmIsNull(id).isPresent()&&r.situacao()!=SituacaoChave.EMPRESTADA)throw new IllegalStateException("Não é possível alterar a situação de uma chave emprestada.");c.atualizar(r.codigo().trim(),r.descricao().trim(),r.local(),r.situacao());return c;}
 @Transactional public MovimentacaoChave emprestarChave(Long id,EmprestimoChave r){Chave c=exigir(chaves.findById(id).orElse(null),"Chave");if(c.getSituacao()!=SituacaoChave.DISPONIVEL)throw new IllegalStateException("A chave não está disponível para empréstimo.");c.marcarEmprestada();return movimentacoes.save(new MovimentacaoChave(c,r.responsavelRetirada().trim(),r.documentoResponsavel(),r.autorizadoPor(),r.observacoes()));}
 @Transactional public MovimentacaoChave devolverChave(Long id,DevolucaoChave r){var m=exigir(movimentacoes.findFirstByChaveIdAndDevolvidaEmIsNull(id).orElse(null),"Empréstimo em aberto para esta chave");m.registrarDevolucao(r.recebidaPor().trim(),LocalDateTime.now());return m;}
 @Transactional(readOnly=true) public List<MovimentacaoChave> historicoChaves(){return movimentacoes.findAllByOrderByRetiradaEmDesc();}
}
