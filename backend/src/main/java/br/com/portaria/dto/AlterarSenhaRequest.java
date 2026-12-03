package br.com.portaria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlterarSenhaRequest(
    @NotBlank(message = "Informe a senha atual.") String senhaAtual,
    @NotBlank(message = "Informe a nova senha.") @Size(min = 12, max = 72, message = "A nova senha deve ter entre 12 e 72 caracteres.") String novaSenha
) {}
