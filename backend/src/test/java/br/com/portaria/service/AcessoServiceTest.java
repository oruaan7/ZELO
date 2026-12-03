package br.com.portaria.service;

import br.com.portaria.repository.AcessoRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class AcessoServiceTest {
    private final AcessoRepository repository = mock(AcessoRepository.class);
    private final AcessoService service = new AcessoService(repository);

    @Test
    void rejeitaIntervaloDeDatasInvertido() {
        assertThrows(IllegalArgumentException.class, () -> service.listar(
                null, null, "TODOS", LocalDate.of(2026, 11, 20),
                LocalDate.of(2026, 11, 19), 0, 50));
    }

    @Test
    void rejeitaTamanhoDePaginaForaDoLimite() {
        assertThrows(IllegalArgumentException.class, () -> service.listar(
                null, null, "TODOS", null, null, 0, 201));
    }

    @Test
    void rejeitaNumeroDePaginaNegativo() {
        assertThrows(IllegalArgumentException.class, () -> service.listar(
                null, null, "TODOS", null, null, -1, 50));
    }
}
