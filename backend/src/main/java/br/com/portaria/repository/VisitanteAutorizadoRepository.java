package br.com.portaria.repository;
import br.com.portaria.entity.VisitanteAutorizado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface VisitanteAutorizadoRepository extends JpaRepository<VisitanteAutorizado,Long> {
 List<VisitanteAutorizado> findByNomeContainingIgnoreCaseOrCpfContaining(String nome,String cpf);
 boolean existsByCpf(String cpf);
 boolean existsByCpfAndIdNot(String cpf, Long id);
}
