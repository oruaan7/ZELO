package br.com.portaria.controller;
import br.com.portaria.entity.RegistroAuditoria; import br.com.portaria.repository.RegistroAuditoriaRepository; import org.springframework.format.annotation.DateTimeFormat; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import java.time.LocalDate; import java.time.LocalTime; import java.util.List;
@RestController @RequestMapping("/api/auditoria") @PreAuthorize("hasRole('ADMIN')")
public class AuditoriaController {
 private final RegistroAuditoriaRepository repo; public AuditoriaController(RegistroAuditoriaRepository repo){this.repo=repo;}
 @GetMapping public List<RegistroAuditoria> listar(@RequestParam(required=false) String usuario,@RequestParam(required=false) String modulo,@RequestParam(required=false) String operacao,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate inicio,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fim){if(inicio!=null&&fim!=null&&fim.isBefore(inicio))throw new IllegalArgumentException("A data final não pode ser anterior à data inicial.");return repo.filtrar(vazio(usuario),vazio(modulo),vazio(operacao),inicio==null?null:inicio.atStartOfDay(),fim==null?null:fim.atTime(LocalTime.MAX));}
 private String vazio(String s){return s==null||s.isBlank()?null:s.trim();}
}
