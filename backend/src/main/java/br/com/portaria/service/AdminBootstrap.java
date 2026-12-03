package br.com.portaria.service;

import br.com.portaria.entity.Usuario;
import br.com.portaria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {
    private final UsuarioRepository repository; private final PasswordEncoder encoder;
    @Value("${app.admin.username:admin}") private String username;
    @Value("${app.admin.password:}") private String password;
    public AdminBootstrap(UsuarioRepository repository, PasswordEncoder encoder) { this.repository = repository; this.encoder = encoder; }
    @Override public void run(String... args) {
        if (password == null || password.length() < 12) throw new IllegalStateException("Configure PORTARIA_ADMIN_PASSWORD com pelo menos 12 caracteres no arquivo .env.");
        if (!repository.existsByUsernameIgnoreCase(username)) {
            Usuario admin = new Usuario(); admin.setUsername(username); admin.setPasswordHash(encoder.encode(password)); admin.setRole("ADMIN"); admin.setAtivo(true); repository.save(admin);
        }
    }
}
