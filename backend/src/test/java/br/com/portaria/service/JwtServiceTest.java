package br.com.portaria.service;

import br.com.portaria.entity.Usuario;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "ZELO-test-secret-key-with-at-least-32-bytes".getBytes());

    @Test
    void tokenAssinadoEValidoParaUsuarioEVersaoCorretos() {
        JwtService service = new JwtService(SECRET, 3_600_000);
        Usuario usuario = new Usuario();
        usuario.setUsername("operador.teste");
        usuario.setRole("OPERADOR");

        String token = service.gerarToken(usuario);

        assertEquals("operador.teste", service.extrairUsername(token));
        assertTrue(service.validar(token, "operador.teste", 0));
        assertFalse(service.validar(token, "operador.teste", 1));
        assertFalse(service.validar(token, "outro.usuario", 0));
    }

    @Test
    void rejeitaChaveJwtMenorQue256Bits() {
        String curta = Base64.getEncoder().encodeToString("chave-curta".getBytes());
        assertThrows(IllegalArgumentException.class, () -> new JwtService(curta, 3_600_000));
    }

    @Test
    void rejeitaExpiracaoMuitoCurta() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService(SECRET, 30_000));
    }
}
