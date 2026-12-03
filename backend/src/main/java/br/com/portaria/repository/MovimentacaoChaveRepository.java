package br.com.portaria.repository;

import br.com.portaria.entity.MovimentacaoChave;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MovimentacaoChaveRepository extends JpaRepository<MovimentacaoChave, Long> {
    @EntityGraph(attributePaths = "chave")
    Optional<MovimentacaoChave> findFirstByChaveIdAndDevolvidaEmIsNull(Long chaveId);

    @EntityGraph(attributePaths = "chave")
    List<MovimentacaoChave> findAllByOrderByRetiradaEmDesc();
}
