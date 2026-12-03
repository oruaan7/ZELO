package br.com.portaria.repository;

import br.com.portaria.entity.RegistroAuditoria;
import java.time.LocalDateTime;
import java.util.List;

public interface RegistroAuditoriaRepositoryCustom {
    List<RegistroAuditoria> filtrar(String usuario, String modulo, String operacao,
                                   LocalDateTime inicio, LocalDateTime fim);
}
