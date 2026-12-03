package br.com.portaria.controller;
import br.com.portaria.dto.CriarAcessoRequest; import br.com.portaria.entity.Acesso; import br.com.portaria.service.AcessoService; import jakarta.validation.Valid; import org.springframework.data.domain.Page; import org.springframework.validation.annotation.Validated; import jakarta.validation.constraints.Min; import jakarta.validation.constraints.Max; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.format.annotation.DateTimeFormat; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.time.LocalDate; import java.util.Map;
@RestController @RequestMapping("/api/acessos") @Validated
public class AcessoController { private final AcessoService service; public AcessoController(AcessoService service){this.service=service;}
 @GetMapping public Page<Acesso> listar(@RequestParam(required=false) String busca,@RequestParam(required=false) String tipo,@RequestParam(defaultValue="TODOS") String situacao,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate inicio,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fim,@RequestParam(defaultValue="0") @Min(0) @Max(100000) int pagina,@RequestParam(defaultValue="50") @Min(1) @Max(200) int tamanho){return service.listar(busca,tipo,situacao,inicio,fim,pagina,tamanho);}
 @PostMapping public ResponseEntity<Acesso> criar(@Valid @RequestBody CriarAcessoRequest req){return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(req));}
 @PutMapping("/{id}") public Acesso editar(@PathVariable Long id,@Valid @RequestBody CriarAcessoRequest req){return service.editar(id,req);}
 @PreAuthorize("hasRole('ADMIN')") @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Long id){service.excluir(id);return ResponseEntity.noContent().build();}
 @PostMapping("/{id}/saida") public Acesso encerrar(@PathVariable Long id){return service.encerrar(id);}
 @GetMapping("/indicadores") public Map<String,Object> indicadores(){return service.indicadores();}
 @GetMapping("/presentes") public Map<String,Object> presentes(){return service.presentes();}
 @GetMapping("/alertas") public Map<String,Object> alertas(@RequestParam(defaultValue="8") long limiteHoras){return service.alertas(limiteHoras);}
 @GetMapping("/movimentacao") public Map<String,Object> movimentacao(@RequestParam(defaultValue="semana") String periodo){return service.movimentacao(periodo);}
}
