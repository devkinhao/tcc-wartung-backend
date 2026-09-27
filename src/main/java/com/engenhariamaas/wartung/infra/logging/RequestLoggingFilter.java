package com.engenhariamaas.wartung.infra.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

/**
 * Registra uma linha por requisição de API e correlaciona todos os logs emitidos
 * durante ela.
 *
 * <p>Cada requisição recebe um identificador curto, publicado no MDC como
 * {@code requestId} e incluído no padrão de log (ver logback-spring.xml). Assim,
 * ao investigar um erro, é possível filtrar o arquivo por esse id e ver exatamente
 * o que aconteceu naquela requisição, mesmo com várias em paralelo.
 *
 * <p>Roda antes da cadeia do Spring Security (HIGHEST_PRECEDENCE) para que respostas
 * negadas (401/403) e erros lançados dentro dos filtros de segurança também apareçam
 * no log com o mesmo id.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    public static final String REQUEST_ID_MDC_KEY = "requestId";
    public static final String USER_MDC_KEY = "user";

    /** Cabeçalho opcional: se o cliente já enviar um id, ele é reaproveitado. */
    private static final String REQUEST_ID_HEADER = "X-Request-Id";

    /** Acima disso, a requisição é registrada como lenta, para investigação. */
    private static final long SLOW_REQUEST_THRESHOLD_MS = 2000;

    /**
     * Endpoints consultados em intervalo fixo pelo frontend (polling). Quando respondem
     * normalmente, são registrados em DEBUG: o contador de notificações sozinho é
     * chamado a cada 30s, o que geraria cerca de 2.900 linhas por dia sem valor de
     * diagnóstico, soterrando os eventos que importam. Falhas continuam em WARN/ERROR.
     */
    private static final Set<String> POLLING_PATHS = Set.of(
            "/api/notifications/unread-count"
    );

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String requestId = resolveRequestId(request);
        MDC.put(REQUEST_ID_MDC_KEY, requestId);
        response.setHeader(REQUEST_ID_HEADER, requestId);

        long startedAt = System.currentTimeMillis();

        try {
            filterChain.doFilter(request, response);
        } finally {
            logCompletion(request, response, System.currentTimeMillis() - startedAt);
            // Obrigatório: as threads são reaproveitadas pelo pool do Tomcat, e um MDC
            // não limpo vazaria o id (e o usuário) para a próxima requisição atendida
            // por esta mesma thread.
            MDC.clear();
        }
    }

    /**
     * Ignora o que não é chamada de API: o backend também serve o build do frontend
     * (index.html, JS, CSS, imagens), e uma única tela carrega dezenas desses arquivos.
     * Registrá-los encheria o log de ruído sem valor diagnóstico.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!request.getRequestURI().startsWith("/api/")) {
            return true;
        }
        // Preflight de CORS: o navegador dispara um OPTIONS antes de cada chamada em
        // desenvolvimento (frontend na 5173, backend na 8080), dobrando o volume do log
        // sem dizer nada sobre a operação em si. Em produção nem chega a existir, já que
        // tudo é servido da mesma origem.
        return HttpMethod.OPTIONS.matches(request.getMethod());
    }

    private void logCompletion(HttpServletRequest request, HttpServletResponse response, long durationMs) {
        String method = request.getMethod();
        String path = request.getRequestURI();
        int status = response.getStatus();

        if (status >= 500) {
            log.error("{} {} -> {} ({}ms)", method, path, status, durationMs);
        } else if (status >= 400) {
            log.warn("{} {} -> {} ({}ms)", method, path, status, durationMs);
        } else if (durationMs >= SLOW_REQUEST_THRESHOLD_MS) {
            log.warn("{} {} -> {} ({}ms) - requisição lenta", method, path, status, durationMs);
        } else if (POLLING_PATHS.contains(path)) {
            log.debug("{} {} -> {} ({}ms)", method, path, status, durationMs);
        } else {
            log.info("{} {} -> {} ({}ms)", method, path, status, durationMs);
        }
    }

    private String resolveRequestId(HttpServletRequest request) {
        String provided = request.getHeader(REQUEST_ID_HEADER);
        if (provided != null && !provided.isBlank()) {
            // Limita o tamanho: o valor vem do cliente e vai para dentro do arquivo de log.
            return provided.length() > 36 ? provided.substring(0, 36) : provided;
        }
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
