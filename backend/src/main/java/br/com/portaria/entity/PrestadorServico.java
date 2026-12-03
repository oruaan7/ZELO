package br.com.portaria.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="prestadores_servicos", indexes={@Index(name="idx_prestadores_cpf",columnList="cpf"),@Index(name="idx_prestadores_empresa",columnList="empresa")})
public class PrestadorServico {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String nome;
 @Column(nullable=false,length=11) private String cpf;
 @Column(length=20) private String telefone;
 @Column(nullable=false,length=120) private String empresa;
 @Column(name="servico_prestado",nullable=false,length=160) private String servicoPrestado;
 @Column(name="responsavel_autorizacao",nullable=false,length=120) private String responsavelAutorizacao;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=10) private SituacaoCadastro situacao=SituacaoCadastro.ATIVO;
 @Column(name="criado_em",nullable=false) private LocalDateTime criadoEm=LocalDateTime.now();
 protected PrestadorServico(){}
 public PrestadorServico(String nome,String cpf,String telefone,String empresa,String servicoPrestado,String responsavelAutorizacao){this.nome=nome;this.cpf=cpf;this.telefone=telefone;this.empresa=empresa;this.servicoPrestado=servicoPrestado;this.responsavelAutorizacao=responsavelAutorizacao;}
 public Long getId(){return id;} public String getNome(){return nome;} public String getCpf(){return cpf;} public String getTelefone(){return telefone;} public String getEmpresa(){return empresa;} public String getServicoPrestado(){return servicoPrestado;} public String getResponsavelAutorizacao(){return responsavelAutorizacao;} public SituacaoCadastro getSituacao(){return situacao;} public LocalDateTime getCriadoEm(){return criadoEm;}
 public void atualizar(String nome,String cpf,String telefone,String empresa,String servicoPrestado,String responsavelAutorizacao,SituacaoCadastro situacao){this.nome=nome;this.cpf=cpf;this.telefone=telefone;this.empresa=empresa;this.servicoPrestado=servicoPrestado;this.responsavelAutorizacao=responsavelAutorizacao;this.situacao=situacao;}
}
