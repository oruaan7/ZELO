package br.com.portaria.controller;

import br.com.portaria.dto.UsuarioRequests.*;
import br.com.portaria.entity.Usuario;
import br.com.portaria.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    public UsuarioController(UsuarioRepository usuarios, PasswordEncoder encoder) { this.usuarios = usuarios; this.encoder = encoder; }

    @GetMapping
    public List<UsuarioResumo> listar() {
        return usuarios.findAll().stream().map(this::resumo).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResumo criar(@Valid @RequestBody CriarUsuario request) {
        String username = request.username().trim();
        if (usuarios.existsByUsernameIgnoreCase(username)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse login.");
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPasswordHash(encoder.encode(request.senha()));
        usuario.setRole(request.role());
        usuario.setAtivo(true);
        return resumo(usuarios.save(usuario));
    }

    @PatchMapping("/{id}/perfil")
    @Transactional
    public UsuarioResumo alterarPerfil(@PathVariable Long id, @Valid @RequestBody AtualizarPerfil request, Authentication auth) {
        List<Usuario> administradoresAtivos = usuarios.findAtivosPorPerfilParaAtualizacao("ADMIN");
        Usuario usuario = obter(id);
        if (usuario.getUsername().equalsIgnoreCase(auth.getName()) && !"ADMIN".equals(request.role()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é permitido remover o próprio perfil ADMIN.");
        if ("ADMIN".equals(usuario.getRole()) && usuario.isAtivo()
                && !"ADMIN".equals(request.role()) && administradoresAtivos.size() <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível remover o último administrador ativo do sistema.");
        }
        usuario.setRole(request.role());
        usuario.incrementarTokenVersion();
        return resumo(usuarios.save(usuario));
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public UsuarioResumo alterarStatus(@PathVariable Long id, @Valid @RequestBody AtualizarStatus request, Authentication auth) {
        List<Usuario> administradoresAtivos = usuarios.findAtivosPorPerfilParaAtualizacao("ADMIN");
        Usuario usuario = obter(id);
        if (usuario.getUsername().equalsIgnoreCase(auth.getName()) && !request.ativo())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é permitido desativar o próprio usuário.");
        if ("ADMIN".equals(usuario.getRole()) && usuario.isAtivo() && !request.ativo()
                && administradoresAtivos.size() <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível desativar o último administrador ativo do sistema.");
        }
        usuario.setAtivo(request.ativo());
        usuario.incrementarTokenVersion();
        return resumo(usuarios.save(usuario));
    }

    @PutMapping("/{id}/senha")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void redefinirSenha(@PathVariable Long id, @Valid @RequestBody RedefinirSenha request) {
        Usuario usuario = obter(id);
        usuario.setPasswordHash(encoder.encode(request.novaSenha()));
        usuario.incrementarTokenVersion();
        usuarios.save(usuario);
    }

    private Usuario obter(Long id) { return usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado.")); }
    private UsuarioResumo resumo(Usuario u) { return new UsuarioResumo(u.getId(), u.getUsername(), u.getRole(), u.isAtivo()); }
}
