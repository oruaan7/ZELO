package br.com.portaria.entity;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="auditoria_atividades")
public class RegistroAuditoria {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=80) private String usuario;
 @Column(nullable=false,length=20) private String operacao;
 @Column(nullable=false,length=80) private String modulo;
 @Column(nullable=false,length=500) private String descricao;
 @Column(name="metodo_http",nullable=false,length=10) private String metodoHttp;
 @Column(name="caminho",nullable=false,length=500) private String caminho;
 @Column(name="status_http",nullable=false) private int statusHttp;
 @Column(name="criado_em",nullable=false) private LocalDateTime criadoEm;
 protected RegistroAuditoria(){}
 public RegistroAuditoria(String usuario,String operacao,String modulo,String descricao,String metodoHttp,String caminho,int statusHttp){this.usuario=usuario;this.operacao=operacao;this.modulo=modulo;this.descricao=descricao;this.metodoHttp=metodoHttp;this.caminho=caminho;this.statusHttp=statusHttp;this.criadoEm=LocalDateTime.now();}
 public Long getId(){return id;} public String getUsuario(){return usuario;} public String getOperacao(){return operacao;} public String getModulo(){return modulo;} public String getDescricao(){return descricao;} public String getMetodoHttp(){return metodoHttp;} public String getCaminho(){return caminho;} public int getStatusHttp(){return statusHttp;} public LocalDateTime getCriadoEm(){return criadoEm;}
}
