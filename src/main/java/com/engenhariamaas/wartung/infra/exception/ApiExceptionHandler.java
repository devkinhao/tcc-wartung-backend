package com.engenhariamaas.wartung.infra.exception;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex, HttpServletRequest request) {
        // Exceções previstas (o cliente pediu algo que não existe) são registradas apenas
        // com a mensagem, sem stack trace: a pilha não acrescenta nada ao diagnóstico e
        // ocuparia dezenas de linhas no arquivo a cada ocorrência.
        log.warn("Recurso não encontrado: {}", ex.getMessage());
        return problem(HttpStatus.NOT_FOUND, "Resource not found", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        log.debug("Requisição inválida: {} campo(s) com erro", ex.getFieldErrors().size());
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Validation error", "Invalid request fields", request);

        var errors = ex.getFieldErrors().stream()
                .map(err -> Map.of(
                        "field", err.getField(),
                        "message", err.getDefaultMessage()
                ))
                .toList();

        problem.setProperty("errors", errors);
        return problem;
    }

    /**
     * Corpo da requisição ilegível (JSON malformado, tipo incompatível). É erro do
     * cliente, não do servidor: antes caía na rede de segurança genérica e virava 500
     * com stack trace completo no log de erros, dando a impressão de defeito na
     * aplicação quando alguém apenas enviou uma requisição inválida.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.warn("Corpo de requisição ilegível em {} {}: {}",
                request.getMethod(), request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.BAD_REQUEST, "Malformed request",
                "Request body is missing or malformed", request);
    }

    /**
     * Parâmetro com tipo inválido (ex.: "?page=abc" onde se espera um número).
     * Mesmo raciocínio do handler acima: 400, e não 500.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        log.warn("Parâmetro '{}' com valor inválido em {} {}",
                ex.getName(), request.getMethod(), request.getRequestURI());
        return problem(HttpStatus.BAD_REQUEST, "Invalid parameter",
                "Parameter '%s' has an invalid value".formatted(ex.getName()), request);
    }

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessRule(BusinessException ex, HttpServletRequest request) {
        log.warn("Regra de negócio violada [{}]: {}", ex.getCode(), ex.getMessage());
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Business rule violation", ex.getMessage(), request);
        if (ex.getCode() != null) {
            problem.setProperty("code", ex.getCode());
        }
        return problem;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        log.warn("Upload rejeitado por exceder o tamanho máximo permitido");
        ProblemDetail problem = problem(HttpStatus.PAYLOAD_TOO_LARGE, "File too large",
                "Uploaded file exceeds the maximum allowed size", request);
        problem.setProperty("code", "FILE_TOO_LARGE");
        return problem;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException ex, HttpServletRequest request) {
        // A resposta ao cliente é genérica de propósito (não expõe estrutura do banco),
        // mas o log guarda a causa raiz: é ela que identifica qual constraint falhou.
        log.warn("Violação de integridade no banco: {}",
                ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "Data integrity violation",
                "Operation violates database constraints", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        // Relevante para segurança: usuário autenticado tentando acessar algo fora da
        // sua permissão. O usuário responsável vem do MDC, no próprio padrão de log.
        log.warn("Acesso negado a {} {}", request.getMethod(), request.getRequestURI());
        return problem(HttpStatus.FORBIDDEN, "Access denied",
                "You do not have permission to access this resource", request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        log.warn("Falha de autenticação em {} {}: {}",
                request.getMethod(), request.getRequestURI(), ex.getMessage());
        return problem(HttpStatus.UNAUTHORIZED, "Authentication failed",
                "Invalid credentials or authentication required", request);
    }

    /**
     * Lançada pelo Spring quando nenhum recurso estático nem rota de fallback da SPA
     * (ver SpaWebConfig) casa com o caminho pedido — ex.: "/api/rota-inexistente", ou
     * a raiz "/" quando o backend foi empacotado sem o build do frontend. Sem este
     * handler, cairia no catch-all genérico abaixo e voltaria como 500.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail handleNoResourceFound(NoResourceFoundException ex, HttpServletRequest request) {
        // DEBUG: caminho inexistente é rotina (favicon, varredura de bots, link antigo)
        // e não indica problema na aplicação.
        log.debug("Caminho sem recurso correspondente: {}", request.getRequestURI());
        return problem(HttpStatus.NOT_FOUND, "Resource not found",
                "No resource found for this path", request);
    }

    /**
     * Rede de segurança: só chega aqui o que não foi previsto acima. Este é o único
     * ponto que registra o stack trace completo, porque aqui ele é justamente o que
     * permite descobrir a origem de um defeito na máquina do cliente.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Exceção não tratada em {} {}", request.getMethod(), request.getRequestURI(), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error",
                "An unexpected error occurred", request);
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setTitle(title);
        problem.setDetail(detail);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
