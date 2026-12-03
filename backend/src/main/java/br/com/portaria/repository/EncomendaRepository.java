package br.com.portaria.repository;
import br.com.portaria.entity.Encomenda;
import br.com.portaria.entity.SituacaoEncomenda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EncomendaRepository extends JpaRepository<Encomenda,Long> { List<Encomenda> findByDestinatarioContainingIgnoreCase(String destinatario); List<Encomenda> findBySituacao(SituacaoEncomenda situacao); }
