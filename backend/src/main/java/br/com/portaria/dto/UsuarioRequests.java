package br.com.portaria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UsuarioRequests {
    public record CriarUsuario(
        @NotBlank @Size(min=3,max=80) @Pattern(regexp="[A-Za-z0-9._-]+") String username,
        @NotBlank @Size(min=12,max=72) String senha,
        @NotBlank @Pattern(regexp="ADMIN|OPERADOR") String role
    ) {}
    public record AtualizarPerfil(@NotBlank @Pattern(regexp="ADMIN|OPERADOR") String role) {}
    public record AtualizarStatus(boolean ativo) {}
    public record RedefinirSenha(@NotBlank @Size(min=12,max=72) String novaSenha) {}
    public record UsuarioResumo(Long id, String username, String role, boolean ativo) {}
}
