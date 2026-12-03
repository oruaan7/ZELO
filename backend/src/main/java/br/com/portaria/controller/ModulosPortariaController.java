package br.com.portaria.controller;

import br.com.portaria.dto.ModulosRequests.*;
import br.com.portaria.entity.*;
import br.com.portaria.service.ModulosPortariaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ModulosPortariaController {
 private final ModulosPortariaService service;
 public ModulosPortariaController(ModulosPortariaService service){this.service=service;}
 @GetMapping("/visitantes-autorizados") public List<VisitanteAutorizado> visitantes(@RequestParam(required=false) String busca){return service.listarVisitantes(busca);}
 @PostMapping("/visitantes-autorizados") @ResponseStatus(HttpStatus.CREATED) public VisitanteAutorizado criarVisitante(@Valid @RequestBody Visitante r){return service.criarVisitante(r);}
 @PutMapping("/visitantes-autorizados/{id}") public VisitanteAutorizado atualizarVisitante(@PathVariable Long id,@Valid @RequestBody Visitante r){return service.atualizarVisitante(id,r);}
 @PreAuthorize("hasRole('ADMIN')") @DeleteMapping("/visitantes-autorizados/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluirVisitante(@PathVariable Long id){service.excluirVisitante(id);}

 @GetMapping("/funcionarios") public List<br.com.portaria.entity.Funcionario> funcionarios(){return service.listarFuncionarios();}
 @PostMapping("/funcionarios") @ResponseStatus(HttpStatus.CREATED) public br.com.portaria.entity.Funcionario criarFuncionario(@Valid @RequestBody br.com.portaria.dto.ModulosRequests.Funcionario r){return service.criarFuncionario(r);}
 @PutMapping("/funcionarios/{id}") public br.com.portaria.entity.Funcionario atualizarFuncionario(@PathVariable Long id,@Valid @RequestBody br.com.portaria.dto.ModulosRequests.Funcionario r){return service.atualizarFuncionario(id,r);}
 @PreAuthorize("hasRole('ADMIN')") @DeleteMapping("/funcionarios/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluirFuncionario(@PathVariable Long id){service.excluirFuncionario(id);}

 @GetMapping("/prestadores-servicos") public List<PrestadorServico> prestadores(@RequestParam(required=false) String busca){return service.listarPrestadores(busca);}
 @PostMapping("/prestadores-servicos") @ResponseStatus(HttpStatus.CREATED) public PrestadorServico criarPrestador(@Valid @RequestBody Prestador r){return service.criarPrestador(r);}
 @PutMapping("/prestadores-servicos/{id}") public PrestadorServico atualizarPrestador(@PathVariable Long id,@Valid @RequestBody Prestador r){return service.atualizarPrestador(id,r);}
 @PreAuthorize("hasRole('ADMIN')") @DeleteMapping("/prestadores-servicos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluirPrestador(@PathVariable Long id){service.excluirPrestador(id);}

 @GetMapping("/encomendas") public List<Encomenda> encomendas(@RequestParam(required=false) String destinatario){return service.listarEncomendas(destinatario);}
 @PostMapping("/encomendas") @ResponseStatus(HttpStatus.CREATED) public Encomenda receberEncomenda(@Valid @RequestBody NovaEncomenda r){return service.receberEncomenda(r);}
 @PatchMapping("/encomendas/{id}/retirada") public Encomenda retirarEncomenda(@PathVariable Long id,@Valid @RequestBody RetiradaEncomenda r){return service.retirarEncomenda(id,r);}

 @GetMapping("/chaves") public List<Chave> chaves(){return service.listarChaves();}
 @PostMapping("/chaves") @ResponseStatus(HttpStatus.CREATED) public Chave criarChave(@Valid @RequestBody NovaChave r){return service.criarChave(r);}
 @PutMapping("/chaves/{id}") public Chave atualizarChave(@PathVariable Long id,@Valid @RequestBody AtualizarChave r){return service.atualizarChave(id,r);}
 @PostMapping("/chaves/{id}/emprestimos") @ResponseStatus(HttpStatus.CREATED) public MovimentacaoChave emprestarChave(@PathVariable Long id,@Valid @RequestBody EmprestimoChave r){return service.emprestarChave(id,r);}
 @PatchMapping("/chaves/{id}/devolucao") public MovimentacaoChave devolverChave(@PathVariable Long id,@Valid @RequestBody DevolucaoChave r){return service.devolverChave(id,r);}
 @GetMapping("/movimentacoes-chaves") public List<MovimentacaoChave> historicoChaves(){return service.historicoChaves();}
}
