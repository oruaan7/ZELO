package br.com.portaria.repository;
import br.com.portaria.entity.Acesso; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
public interface AcessoRepository extends JpaRepository<Acesso,Long>, JpaSpecificationExecutor<Acesso> {
 boolean existsBySaidaIsNullAndNomeIgnoreCaseAndTipo(String nome, br.com.portaria.entity.TipoAcesso tipo);
 boolean existsBySaidaIsNullAndNomeIgnoreCaseAndTipoAndIdNot(String nome, br.com.portaria.entity.TipoAcesso tipo, Long id);
 @org.springframework.data.jpa.repository.Query(value="select date_trunc(cast(:bucket as text), entrada) as periodo, count(*) as total from acessos where entrada >= :inicio and entrada < :fim group by 1 order by 1", nativeQuery=true)
 java.util.List<Object[]> movimentacao(@org.springframework.data.repository.query.Param("bucket") String bucket,@org.springframework.data.repository.query.Param("inicio") java.time.OffsetDateTime inicio,@org.springframework.data.repository.query.Param("fim") java.time.OffsetDateTime fim);
 @org.springframework.data.jpa.repository.Query(value="select extract(hour from entrada) as hora, count(*) as total from acessos where entrada >= :inicio and entrada < :fim group by extract(hour from entrada) order by total desc, hora asc limit 5", nativeQuery=true)
 java.util.List<Object[]> horariosPico(@org.springframework.data.repository.query.Param("inicio") java.time.OffsetDateTime inicio,@org.springframework.data.repository.query.Param("fim") java.time.OffsetDateTime fim);
 java.util.List<Acesso> findTop100BySaidaIsNullOrderByEntradaAsc();
 java.util.List<Acesso> findBySaidaIsNullAndEntradaBeforeOrderByEntradaAsc(java.time.OffsetDateTime limite); long countBySaidaIsNull(); long countByEntradaGreaterThanEqualAndEntradaLessThan(java.time.OffsetDateTime inicio, java.time.OffsetDateTime fim); long countBySaidaGreaterThanEqualAndSaidaLessThan(java.time.OffsetDateTime inicio, java.time.OffsetDateTime fim); }
