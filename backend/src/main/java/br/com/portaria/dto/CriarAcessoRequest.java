package br.com.portaria.dto;
import br.com.portaria.entity.TipoAcesso;
import jakarta.validation.constraints.*;
public record CriarAcessoRequest(@NotBlank @Size(max=120) String nome, @NotNull TipoAcesso tipo, @Size(max=200) String destino, @Size(max=200) String pessoaVisitada, @Size(max=200) String motivo, @Size(max=5000) String observacoes) {}
