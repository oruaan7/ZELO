package br.com.portaria.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="funcionarios", indexes={@Index(name="idx_funcionarios_cpf",columnList="cpf"),@Index(name="idx_funcionarios_nome",columnList="nome")})
public class Funcionario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String nome;
 @Column(nullable=false,length=11,unique=true) private String cpf;
 @Column(length=20) private String telefone;
 @Column(nullable=false,length=80) private String setor;
 @Column(nullable=false,length=80) private String funcao;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=10) private SituacaoCadastro situacao=SituacaoCadastro.ATIVO;
 @Column(name="criado_em",nullable=false) private LocalDateTime criadoEm=LocalDateTime.now();
 protected Funcionario(){}
 public Funcionario(String nome,String cpf,String telefone,String setor,String funcao){this.nome=nome;this.cpf=cpf;this.telefone=telefone;this.setor=setor;this.funcao=funcao;}
 public Long getId(){return id;} public String getNome(){return nome;} public String getCpf(){return cpf;} public String getTelefone(){return telefone;} public String getSetor(){return setor;} public String getFuncao(){return funcao;} public SituacaoCadastro getSituacao(){return situacao;} public LocalDateTime getCriadoEm(){return criadoEm;}
 public void atualizar(String nome,String cpf,String telefone,String setor,String funcao,SituacaoCadastro situacao){this.nome=nome;this.cpf=cpf;this.telefone=telefone;this.setor=setor;this.funcao=funcao;this.situacao=situacao;}
}
