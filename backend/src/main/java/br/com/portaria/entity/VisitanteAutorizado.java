package br.com.portaria.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "visitantes_autorizados", indexes = {@Index(name="idx_visitantes_cpf", columnList="cpf"), @Index(name="idx_visitantes_validade", columnList="validade_fim")})
public class VisitanteAutorizado {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String nome;
 @Column(nullable=false,length=11) private String cpf;
 @Column(length=20) private String telefone;
 @Column(name="pessoa_autorizadora",nullable=false,length=120) private String pessoaAutorizadora;
 @Column(nullable=false,length=200) private String destino;
 @Column(nullable=false) private LocalDate validadeInicio;
 @Column(nullable=false) private LocalDate validadeFim;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=10) private SituacaoCadastro situacao=SituacaoCadastro.ATIVO;
 @Column(name="criado_em",nullable=false) private LocalDateTime criadoEm=LocalDateTime.now();
 protected VisitanteAutorizado() {}
 public VisitanteAutorizado(String nome,String cpf,String telefone,String pessoaAutorizadora,String destino,LocalDate validadeInicio,LocalDate validadeFim){this.nome=nome;this.cpf=cpf;this.telefone=telefone;this.pessoaAutorizadora=pessoaAutorizadora;this.destino=destino;this.validadeInicio=validadeInicio;this.validadeFim=validadeFim;validarPeriodo();}
 @PrePersist @PreUpdate private void validarPeriodo(){if(validadeInicio!=null&&validadeFim!=null&&validadeFim.isBefore(validadeInicio))throw new IllegalArgumentException("A validade final não pode ser anterior à inicial.");}
 public boolean estaValido(LocalDate data){return situacao==SituacaoCadastro.ATIVO&&!data.isBefore(validadeInicio)&&!data.isAfter(validadeFim);}
 public Long getId(){return id;} public String getNome(){return nome;} public String getCpf(){return cpf;} public String getTelefone(){return telefone;} public String getPessoaAutorizadora(){return pessoaAutorizadora;} public String getDestino(){return destino;} public LocalDate getValidadeInicio(){return validadeInicio;} public LocalDate getValidadeFim(){return validadeFim;} public SituacaoCadastro getSituacao(){return situacao;} public LocalDateTime getCriadoEm(){return criadoEm;}
 public void atualizar(String nome,String cpf,String telefone,String pessoaAutorizadora,String destino,LocalDate inicio,LocalDate fim,SituacaoCadastro situacao){this.nome=nome;this.cpf=cpf;this.telefone=telefone;this.pessoaAutorizadora=pessoaAutorizadora;this.destino=destino;this.validadeInicio=inicio;this.validadeFim=fim;this.situacao=situacao;validarPeriodo();}
}
