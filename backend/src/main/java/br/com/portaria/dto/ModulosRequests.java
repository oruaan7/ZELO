package br.com.portaria.dto;

import br.com.portaria.entity.SituacaoCadastro;
import br.com.portaria.entity.SituacaoChave;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class ModulosRequests {
 private ModulosRequests() {}
 public record Visitante(@NotBlank @Size(max=120) String nome,@NotBlank @Size(max=14) String cpf,@Size(max=20) String telefone,@NotBlank @Size(max=120) String pessoaAutorizadora,@NotBlank @Size(max=200) String destino,@NotNull LocalDate validadeInicio,@NotNull LocalDate validadeFim,SituacaoCadastro situacao) {}
 public record Funcionario(@NotBlank @Size(max=120) String nome,@NotBlank @Size(max=14) String cpf,@Size(max=20) String telefone,@NotBlank @Size(max=80) String setor,@NotBlank @Size(max=80) String funcao,SituacaoCadastro situacao) {}
 public record Prestador(@NotBlank @Size(max=120) String nome,@NotBlank @Size(max=14) String cpf,@Size(max=20) String telefone,@NotBlank @Size(max=120) String empresa,@NotBlank @Size(max=160) String servicoPrestado,@NotBlank @Size(max=120) String responsavelAutorizacao,SituacaoCadastro situacao) {}
 public record NovaEncomenda(@NotBlank @Size(max=120) String destinatario,@NotBlank @Size(max=120) String identificacaoEntregador,@NotBlank @Size(max=200) String descricao,@NotBlank @Size(max=120) String recebidaPor,@Size(max=2000) String observacoes) {}
 public record RetiradaEncomenda(@NotBlank @Size(max=120) String retiradaPor) {}
 public record NovaChave(@NotBlank @Size(max=40) String codigo,@NotBlank @Size(max=120) String descricao,@Size(max=120) String local) {}
 public record AtualizarChave(@NotBlank @Size(max=40) String codigo,@NotBlank @Size(max=120) String descricao,@Size(max=120) String local,@NotNull SituacaoChave situacao) {}
 public record EmprestimoChave(@NotBlank @Size(max=120) String responsavelRetirada,@Size(max=20) String documentoResponsavel,@Size(max=120) String autorizadoPor,@Size(max=2000) String observacoes) {}
 public record DevolucaoChave(@NotBlank @Size(max=120) String recebidaPor) {}
}
