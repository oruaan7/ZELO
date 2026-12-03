package br.com.portaria.controller;

import br.com.portaria.dto.UsuarioRequests.AtualizarPerfil;
import br.com.portaria.dto.UsuarioRequests.AtualizarStatus;
import br.com.portaria.entity.Usuario;
import br.com.portaria.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class UsuarioControllerTest {
    private final UsuarioRepository repository = mock(UsuarioRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final UsuarioController controller = new UsuarioController(repository, encoder);

    @Test
    void impedeDesativarUltimoAdministradorAtivo() {
        Usuario admin = usuarioAdmin("admin.principal");
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.findAtivosPorPerfilParaAtualizacao("ADMIN")).thenReturn(List.of(admin));
        var auth = new UsernamePasswordAuthenticationToken("outro.admin", "n/a", List.of());

        assertThrows(ResponseStatusException.class,
                () -> controller.alterarStatus(1L, new AtualizarStatus(false), auth));
        verify(repository, never()).save(any());
    }

    @Test
    void permiteDesativarUmAdministradorQuandoOutroPermaneceAtivo() {
        Usuario adminPrincipal = usuarioAdmin("admin.principal");
        Usuario adminSecundario = usuarioAdmin("admin.secundario");
        when(repository.findById(2L)).thenReturn(Optional.of(adminSecundario));
        when(repository.findAtivosPorPerfilParaAtualizacao("ADMIN"))
                .thenReturn(List.of(adminPrincipal, adminSecundario));
        when(repository.save(adminSecundario)).thenReturn(adminSecundario);
        var auth = new UsernamePasswordAuthenticationToken("admin.principal", "n/a", List.of());

        var resultado = controller.alterarStatus(2L, new AtualizarStatus(false), auth);

        org.junit.jupiter.api.Assertions.assertFalse(adminSecundario.isAtivo());
        org.junit.jupiter.api.Assertions.assertEquals("ADMIN", resultado.role());
        verify(repository).save(adminSecundario);
    }

    @Test
    void impedeRebaixarUltimoAdministradorAtivo() {
        Usuario admin = usuarioAdmin("admin.principal");
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.findAtivosPorPerfilParaAtualizacao("ADMIN")).thenReturn(List.of(admin));
        var auth = new UsernamePasswordAuthenticationToken("outro.admin", "n/a", List.of());

        assertThrows(ResponseStatusException.class,
                () -> controller.alterarPerfil(1L, new AtualizarPerfil("OPERADOR"), auth));
        verify(repository, never()).save(any());
    }

    private Usuario usuarioAdmin(String username) {
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setRole("ADMIN");
        usuario.setAtivo(true);
        return usuario;
    }
}
