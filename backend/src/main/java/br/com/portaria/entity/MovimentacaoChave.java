package br.com.portaria.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="movimentacoes_chaves", indexes={@Index(name="idx_mov_chave_status",columnList="devolvida_em"),@Index(name="idx_mov_chave_retirada",columnList="retirada_em")})
public class MovimentacaoChave {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="chave_id",nullable=false) private Chave chave;
 @Column(name="responsavel_retirada",nullable=false,length=120) private String responsavelRetirada;
 @Column(name="documento_responsavel",length=20) private String documentoResponsavel;
 @Column(name="autorizado_por",length=120) private String autorizadoPor;
 @Column(name="retirada_em",nullable=false) private LocalDateTime retiradaEm=LocalDateTime.now();
 @Column(name="devolvida_em") private LocalDateTime devolvidaEm;
 @Column(name="recebida_por",length=120) private String recebidaPor;
 @Column(columnDefinition="text") private String observacoes="";
 protected MovimentacaoChave(){} public MovimentacaoChave(Chave chave,String responsavelRetirada,String documentoResponsavel,String autorizadoPor,String observacoes){this.chave=chave;this.responsavelRetirada=responsavelRetirada;this.documentoResponsavel=documentoResponsavel;this.autorizadoPor=autorizadoPor;this.observacoes=observacoes==null?"":observacoes;}
 public void registrarDevolucao(String recebidaPor,LocalDateTime momento){if(devolvidaEm!=null)throw new IllegalStateException("Esta chave já foi devolvida.");if(momento.isBefore(retiradaEm))throw new IllegalArgumentException("A devolução não pode ser anterior à retirada.");devolvidaEm=momento;this.recebidaPor=recebidaPor;chave.marcarDisponivel();}
 public Long getId(){return id;} public Chave getChave(){return chave;} public String getResponsavelRetirada(){return responsavelRetirada;} public String getDocumentoResponsavel(){return documentoResponsavel;} public String getAutorizadoPor(){return autorizadoPor;} public LocalDateTime getRetiradaEm(){return retiradaEm;} public LocalDateTime getDevolvidaEm(){return devolvidaEm;} public String getRecebidaPor(){return recebidaPor;} public String getObservacoes(){return observacoes;}
}
