package br.com.portaria.entity;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
@Entity @Table(name="acessos", indexes={@Index(name="idx_acessos_nome",columnList="nome"),@Index(name="idx_acessos_entrada",columnList="entrada"),@Index(name="idx_acessos_tipo",columnList="tipo")})
public class Acesso {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String nome;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private TipoAcesso tipo;
 @Column(nullable=false) private OffsetDateTime entrada;
 private OffsetDateTime saida;
 @Column(nullable=false,length=200) private String destino="";
 @Column(name="pessoa_visitada",nullable=false,length=200) private String pessoaVisitada="";
 @Column(nullable=false,length=200) private String motivo="";
 @Column(nullable=false,columnDefinition="text") private String observacoes="";
 protected Acesso() {}
 public Acesso(String nome, TipoAcesso tipo, OffsetDateTime entrada, String destino, String pessoaVisitada, String motivo, String observacoes) { this.nome=nome;this.tipo=tipo;this.entrada=entrada;this.destino=destino;this.pessoaVisitada=pessoaVisitada;this.motivo=motivo;this.observacoes=observacoes; }
 public Long getId(){return id;} public String getNome(){return nome;} public TipoAcesso getTipo(){return tipo;} public OffsetDateTime getEntrada(){return entrada;} public OffsetDateTime getSaida(){return saida;} public String getDestino(){return destino;} public String getPessoaVisitada(){return pessoaVisitada;} public String getMotivo(){return motivo;} public String getObservacoes(){return observacoes;}
 public void atualizarDados(String nome, TipoAcesso tipo, String destino, String pessoaVisitada, String motivo, String observacoes){this.nome=nome;this.tipo=tipo;this.destino=destino;this.pessoaVisitada=pessoaVisitada;this.motivo=motivo;this.observacoes=observacoes;}
 public void encerrar(OffsetDateTime momento){if(saida!=null) throw new IllegalStateException("Este acesso já foi encerrado."); if(momento.isBefore(entrada)) throw new IllegalArgumentException("A saída não pode ser anterior à entrada."); saida=momento;}
}
