package br.com.portaria.service;

import br.com.portaria.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {
    private final UsuarioRepository repository;
    public UsuarioDetailsService(UsuarioRepository repository) { this.repository = repository; }
    @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var usuario = repository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas."));
        if (!usuario.isAtivo()) throw new DisabledException("Usuário inativo.");
        return User.withUsername(usuario.getUsername()).password(usuario.getPasswordHash())
            .roles(usuario.getRole()).build();
    }
}
