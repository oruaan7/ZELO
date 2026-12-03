package br.com.portaria.service;
import br.com.portaria.dto.CriarAcessoRequest; import br.com.portaria.entity.Acesso; import br.com.portaria.repository.AcessoRepository;
import jakarta.persistence.criteria.Predicate; import org.springframework.data.domain.*; import org.springframework.data.jpa.domain.Specification; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.*; import java.util.*;
@Service public class AcessoService {
 private final AcessoRepository repo; public AcessoService(AcessoRepository repo){this.repo=repo;}
 @Transactional(readOnly=true) public Page<Acesso> listar(String busca,String tipo,String situacao,LocalDate inicio,LocalDate fim,int pagina,int tamanho){
  if (inicio != null && fim != null && fim.isBefore(inicio)) throw new IllegalArgumentException("A data final não pode ser anterior à data inicial.");
  if (pagina < 0 || pagina > 100000) throw new IllegalArgumentException("Número de página inválido.");
  if (tamanho < 1 || tamanho > 200) throw new IllegalArgumentException("O tamanho da página deve estar entre 1 e 200.");
  Specification<Acesso> spec=(root,q,cb)->{List<Predicate> ps=new ArrayList<>(); if(busca!=null&&!busca.isBlank()){String like="%"+busca.trim().toLowerCase()+"%"; ps.add(cb.or(cb.like(cb.lower(root.get("nome")),like),cb.like(cb.lower(root.get("destino")),like),cb.like(cb.lower(root.get("pessoaVisitada")),like),cb.like(root.get("id").as(String.class),like)));} if(tipo!=null&&!tipo.isBlank()){try{ps.add(cb.equal(root.get("tipo"),br.com.portaria.entity.TipoAcesso.valueOf(tipo.toUpperCase())));}catch(IllegalArgumentException e){ps.add(cb.disjunction());}} if("PRESENTES".equalsIgnoreCase(situacao))ps.add(cb.isNull(root.get("saida"))); if("ENCERRADOS".equalsIgnoreCase(situacao))ps.add(cb.isNotNull(root.get("saida"))); if(inicio!=null)ps.add(cb.greaterThanOrEqualTo(root.get("entrada"),inicio.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime())); if(fim!=null)ps.add(cb.lessThan(root.get("entrada"),fim.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime())); return cb.and(ps.toArray(Predicate[]::new));};
  return repo.findAll(spec,PageRequest.of(pagina,tamanho,Sort.by(Sort.Direction.DESC,"entrada"))); }
 @Transactional public Acesso criar(CriarAcessoRequest r){String nome=normalizar(r.nome()); if(nome.isBlank()||nome.codePoints().noneMatch(Character::isLetter))throw new IllegalArgumentException("Informe um nome válido."); if(repo.existsBySaidaIsNullAndNomeIgnoreCaseAndTipo(nome,r.tipo()))throw new IllegalStateException("Já existe um acesso aberto para esta pessoa e tipo. Confira os registros antes de continuar."); return repo.save(new Acesso(nome,r.tipo(),OffsetDateTime.now(),normalizar(r.destino()),normalizar(r.pessoaVisitada()),normalizar(r.motivo()),r.observacoes()==null?"":r.observacoes().trim())); }

 @Transactional public Acesso editar(Long id, CriarAcessoRequest r){
  Acesso a=repo.findById(id).orElseThrow(()->new NoSuchElementException("Acesso não encontrado."));
  String nome=normalizar(r.nome());
  if(nome.isBlank()||nome.codePoints().noneMatch(Character::isLetter))throw new IllegalArgumentException("Informe um nome válido.");
  boolean duplicado=repo.existsBySaidaIsNullAndNomeIgnoreCaseAndTipoAndIdNot(nome,r.tipo(),id);
  if(duplicado)throw new IllegalStateException("Já existe outro acesso aberto para esta pessoa e tipo.");
  a.atualizarDados(nome,r.tipo(),normalizar(r.destino()),normalizar(r.pessoaVisitada()),normalizar(r.motivo()),r.observacoes()==null?"":r.observacoes().trim());
  return repo.save(a);
 }
 @Transactional public void excluir(Long id){Acesso a=repo.findById(id).orElseThrow(()->new NoSuchElementException("Acesso não encontrado."));repo.delete(a);}
 @Transactional public Acesso encerrar(Long id){Acesso a=repo.findById(id).orElseThrow(()->new NoSuchElementException("Acesso não encontrado."));a.encerrar(OffsetDateTime.now());return a;}
 @Transactional(readOnly=true) public Map<String,Object> indicadores(){LocalDate hoje=LocalDate.now(); OffsetDateTime ini=hoje.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime(), fim=hoje.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime(); return Map.of("entradasHoje",repo.countByEntradaGreaterThanEqualAndEntradaLessThan(ini,fim),"presentes",repo.countBySaidaIsNull(),"saidasHoje",repo.countBySaidaGreaterThanEqualAndSaidaLessThan(ini,fim));}

 @Transactional(readOnly=true) public Map<String,Object> presentes(){
  List<Acesso> lista=repo.findTop100BySaidaIsNullOrderByEntradaAsc();
  return Map.of("total",repo.countBySaidaIsNull(),"registros",lista);
 }
 @Transactional(readOnly=true) public Map<String,Object> alertas(long limiteHoras){
  long horas=Math.max(1,Math.min(limiteHoras,168)); OffsetDateTime limite=OffsetDateTime.now().minusHours(horas);
  List<Acesso> pendentes=repo.findBySaidaIsNullAndEntradaBeforeOrderByEntradaAsc(limite);
  return Map.of("limiteHoras",horas,"total",pendentes.size(),"registros",pendentes);
 }
 @Transactional(readOnly=true) public Map<String,Object> movimentacao(String periodo){
  LocalDate hoje=LocalDate.now(); LocalDate inicio; String bucket; LocalDate fim=hoje.plusDays(1);
  switch(periodo==null?"semana":periodo.toLowerCase()){
   case "dia" -> {inicio=hoje.minusDays(6);bucket="day";}
   case "mes" -> {inicio=hoje.withDayOfMonth(1).minusMonths(5);bucket="month";}
   default -> {inicio=hoje.with(java.time.DayOfWeek.MONDAY).minusWeeks(7);bucket="week";periodo="semana";}
  }
  OffsetDateTime ini=inicio.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime(), end=fim.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
  List<Map<String,Object>> serie=repo.movimentacao(bucket,ini,end).stream().map(r->{Map<String,Object> m=new LinkedHashMap<>();m.put("periodo",r[0].toString());m.put("total",((Number)r[1]).longValue());return m;}).toList();
  List<Map<String,Object>> picos=repo.horariosPico(ini,end).stream().map(r->{Map<String,Object> m=new LinkedHashMap<>();m.put("hora",((Number)r[0]).intValue());m.put("total",((Number)r[1]).longValue());return m;}).toList();
  return Map.of("periodo",periodo,"serie",serie,"horariosPico",picos,"inicio",inicio.toString(),"fim",hoje.toString());
 }

 private String normalizar(String s){return s==null?"":" ".equals(s)?"":s.trim().replaceAll("\\s+"," ");}
}
