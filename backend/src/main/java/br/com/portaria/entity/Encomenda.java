package br.com.portaria.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="encomendas", indexes={@Index(name="idx_encomendas_destinatario",columnList="destinatario"),@Index(name="idx_encomendas_recebida",columnList="recebida_em"),@Index(name="idx_encomendas_status",columnList="situacao")})
public class Encomenda {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String destinatario;
 @Column(name="identificacao_entregador",nullable=false,length=120) private String identificacaoEntregador;
 @Column(nullable=false,length=200) private String descricao;
 @Column(name="recebida_por",nullable=false,length=120) private String recebidaPor;
 @Column(name="recebida_em",nullable=false) private LocalDateTime recebidaEm=LocalDateTime.now();
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private SituacaoEncomenda situacao=SituacaoEncomenda.AGUARDANDO_RETIRADA;
 @Column(name="retirada_por",length=120) private String retiradaPor;
 @Column(name="retirada_em") private LocalDateTime retiradaEm;
 @Column(columnDefinition="text") private String observacoes="";
 protected Encomenda(){}
 public Encomenda(String destinatario,String identificacaoEntregador,String descricao,String recebidaPor,String observacoes){this.destinatario=destinatario;this.identificacaoEntregador=identificacaoEntregador;this.descricao=descricao;this.recebidaPor=recebidaPor;this.observacoes=observacoes==null?"":observacoes;}
 public void registrarRetirada(String retiradaPor,LocalDateTime momento){if(situacao!=SituacaoEncomenda.AGUARDANDO_RETIRADA)throw new IllegalStateException("Esta encomenda não está aguardando retirada.");if(momento.isBefore(recebidaEm))throw new IllegalArgumentException("A retirada não pode ser anterior ao recebimento.");this.retiradaPor=retiradaPor;this.retiradaEm=momento;this.situacao=SituacaoEncomenda.RETIRADA;}
 public Long getId(){return id;} public String getDestinatario(){return destinatario;} public String getIdentificacaoEntregador(){return identificacaoEntregador;} public String getDescricao(){return descricao;} public String getRecebidaPor(){return recebidaPor;} public LocalDateTime getRecebidaEm(){return recebidaEm;} public SituacaoEncomenda getSituacao(){return situacao;} public String getRetiradaPor(){return retiradaPor;} public LocalDateTime getRetiradaEm(){return retiradaEm;} public String getObservacoes(){return observacoes;}
}
