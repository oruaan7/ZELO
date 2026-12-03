package br.com.portaria.repository;
import br.com.portaria.entity.Chave;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ChaveRepository extends JpaRepository<Chave,Long> { boolean existsByCodigoIgnoreCase(String codigo); boolean existsByCodigoIgnoreCaseAndIdNot(String codigo,Long id); }
