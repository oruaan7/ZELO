package br.com.portaria.repository;

import br.com.portaria.entity.RegistroAuditoria;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
@Transactional(readOnly = true)
public class RegistroAuditoriaRepositoryImpl implements RegistroAuditoriaRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<RegistroAuditoria> filtrar(String usuario, String modulo, String operacao,
                                           LocalDateTime inicio, LocalDateTime fim) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<RegistroAuditoria> query = cb.createQuery(RegistroAuditoria.class);
        Root<RegistroAuditoria> registro = query.from(RegistroAuditoria.class);
        List<Predicate> filtros = new ArrayList<>();

        if (usuario != null && !usuario.isBlank()) {
            filtros.add(cb.like(cb.lower(registro.<String>get("usuario")),
                    "%" + usuario.trim().toLowerCase() + "%"));
        }
        if (modulo != null && !modulo.isBlank()) {
            filtros.add(cb.equal(registro.<String>get("modulo"), modulo.trim()));
        }
        if (operacao != null && !operacao.isBlank()) {
            filtros.add(cb.equal(registro.<String>get("operacao"), operacao.trim()));
        }
        if (inicio != null) {
            filtros.add(cb.greaterThanOrEqualTo(registro.<LocalDateTime>get("criadoEm"), inicio));
        }
        if (fim != null) {
            filtros.add(cb.lessThanOrEqualTo(registro.<LocalDateTime>get("criadoEm"), fim));
        }

        query.select(registro).where(filtros.toArray(Predicate[]::new))
                .orderBy(cb.desc(registro.<LocalDateTime>get("criadoEm")));
        return entityManager.createQuery(query).setMaxResults(500).getResultList();
    }
}
