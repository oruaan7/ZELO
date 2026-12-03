package br.com.portaria.config;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<?> naoEncontrado(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", mensagem(ex, "Registro não encontrado.")));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> status(ResponseStatusException ex) {
        String mensagem = ex.getReason() == null ? "Não foi possível concluir a solicitação." : ex.getReason();
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("erro", mensagem));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<?> regra(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("erro", mensagem(ex, "Dados ou operação inválidos.")));
    }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<?> conflitoEstado(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("erro", mensagem(ex, "A operação não é permitida no estado atual do registro.")));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validacao(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(x -> x.getField() + ": valor inválido")
                .findFirst().orElse("Dados inválidos.");
        return ResponseEntity.badRequest().body(Map.of("erro", msg));
    }

    @ExceptionHandler({ConstraintViolationException.class, HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    ResponseEntity<?> requisicaoInvalida(Exception ex) {
        return ResponseEntity.badRequest().body(Map.of("erro", "Parâmetros ou formato da requisição inválidos."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<?> acessoNegado(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("erro", "Seu perfil não possui permissão para esta operação."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> conflito(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro",
                "A operação viola uma restrição de integridade dos dados. Verifique duplicidades e registros vinculados."));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<?> erroInterno(Exception ex) {
        log.error("Erro não tratado durante o processamento da requisição", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("erro", "Ocorreu um erro interno. Tente novamente ou contate o administrador."));
    }

    private String mensagem(Exception ex, String padrao) {
        return ex.getMessage() == null || ex.getMessage().isBlank() ? padrao : ex.getMessage();
    }
}
