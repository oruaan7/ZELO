package br.com.portaria.service;

import br.com.portaria.dto.ModulosRequests.Visitante;
import br.com.portaria.repository.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ModulosPortariaServiceTest {
    private final VisitanteAutorizadoRepository visitantes = mock(VisitanteAutorizadoRepository.class);
    private final ModulosPortariaService service = new ModulosPortariaService(
            visitantes, mock(FuncionarioRepository.class), mock(PrestadorServicoRepository.class),
            mock(EncomendaRepository.class), mock(ChaveRepository.class), mock(MovimentacaoChaveRepository.class));

    @Test
    void rejeitaCpfInvalidoAntesDeConsultarBanco() {
        LocalDate hoje = LocalDate.now();
        Visitante request = new Visitante("Pessoa Teste", "111.111.111-11", null,
                "Responsável", "Bloco A", hoje, hoje, null);

        assertThrows(IllegalArgumentException.class, () -> service.criarVisitante(request));
        verifyNoInteractions(visitantes);
    }

    @Test
    void rejeitaPeriodoDeAutorizacaoInvertido() {
        Visitante request = new Visitante("Pessoa Teste", "529.982.247-25", null,
                "Responsável", "Bloco A", LocalDate.now(), LocalDate.now().minusDays(1), null);

        assertThrows(IllegalArgumentException.class, () -> service.criarVisitante(request));
        verifyNoInteractions(visitantes);
    }
}
