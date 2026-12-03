package br.com.portaria.controller;

import br.com.portaria.dto.LoginRequest;
import br.com.portaria.dto.AlterarSenhaRequest;
import br.com.portaria.dto.LoginResponse;
import br.com.portaria.repository.UsuarioRepository;
import br.com.portaria.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager; private final JwtService jwt; private final UsuarioRepository usuarios; private final PasswordEncoder passwordEncoder;
    public AuthController(AuthenticationManager authenticationManager, JwtService jwt, UsuarioRepository usuarios, PasswordEncoder passwordEncoder) { this.authenticationManager = authenticationManager; this.jwt = jwt; this.usuarios = usuarios; this.passwordEncoder = passwordEncoder; }
    @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));
            var usuario = usuarios.findByUsernameIgnoreCase(auth.getName()).orElseThrow();
            String token = jwt.gerarToken(usuario);
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .header(HttpHeaders.PRAGMA, "no-cache")
                    .body(new LoginResponse(token, "Bearer", jwt.getExpirationMs(),
                            new LoginResponse.UsuarioResumo(usuario.getId(), usuario.getUsername(), usuario.getRole())));
        } catch (AuthenticationException ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", "Usuário ou senha inválidos.")); }
    }
    @PutMapping("/senha") @Transactional public ResponseEntity<?> alterarSenha(@Valid @RequestBody AlterarSenhaRequest request, Authentication authentication) {
        try { authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authentication.getName(), request.senhaAtual())); }
        catch (AuthenticationException ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", "A senha atual está incorreta.")); }
        var usuario = usuarios.findByUsernameIgnoreCase(authentication.getName()).orElseThrow();
        if (request.senhaAtual().equals(request.novaSenha())) return ResponseEntity.badRequest().body(Map.of("erro", "A nova senha deve ser diferente da senha atual."));
        usuario.setPasswordHash(passwordEncoder.encode(request.novaSenha())); usuario.incrementarTokenVersion(); usuarios.save(usuario);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/me") public ResponseEntity<?> me(Authentication authentication) {
        var usuario = usuarios.findByUsernameIgnoreCase(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(new LoginResponse.UsuarioResumo(usuario.getId(), usuario.getUsername(), usuario.getRole()));
    }
}
