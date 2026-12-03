package br.com.portaria.dto;

public record LoginResponse(String token, String tipo, long expiresIn, UsuarioResumo usuario) {
    public record UsuarioResumo(Long id, String username, String role) {}
}
