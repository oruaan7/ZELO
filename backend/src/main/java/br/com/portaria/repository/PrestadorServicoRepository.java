package br.com.portaria.repository;
import br.com.portaria.entity.PrestadorServico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PrestadorServicoRepository extends JpaRepository<PrestadorServico,Long> { List<PrestadorServico> findByNomeContainingIgnoreCaseOrCpfContaining(String nome,String cpf); boolean existsByCpf(String cpf); boolean existsByCpfAndIdNot(String cpf,Long id); }
