package br.com.portaria.repository;

import br.com.portaria.entity.RegistroAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroAuditoriaRepository extends JpaRepository<RegistroAuditoria, Long>, RegistroAuditoriaRepositoryCustom {
}
