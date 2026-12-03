package br.com.portaria.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="chaves", indexes={@Index(name="idx_chaves_codigo",columnList="codigo",unique=true)})
public class Chave {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=40,unique=true) private String codigo;
 @Column(nullable=false,length=120) private String descricao;
 @Column(length=120) private String local;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) private SituacaoChave situacao=SituacaoChave.DISPONIVEL;
 @Column(name="criado_em",nullable=false) private LocalDateTime criadoEm=LocalDateTime.now();
 protected Chave(){} public Chave(String codigo,String descricao,String local){this.codigo=codigo;this.descricao=descricao;this.local=local;}
 public void atualizar(String codigo,String descricao,String local,SituacaoChave situacao){this.codigo=codigo;this.descricao=descricao;this.local=local;this.situacao=situacao;}
 public Long getId(){return id;} public String getCodigo(){return codigo;} public String getDescricao(){return descricao;} public String getLocal(){return local;} public SituacaoChave getSituacao(){return situacao;} public LocalDateTime getCriadoEm(){return criadoEm;}
 public void marcarEmprestada(){if(situacao!=SituacaoChave.DISPONIVEL)throw new IllegalStateException("A chave não está disponível.");situacao=SituacaoChave.EMPRESTADA;} public void marcarDisponivel(){situacao=SituacaoChave.DISPONIVEL;}
}
