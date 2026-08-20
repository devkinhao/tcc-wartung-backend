package com.engenhariamaas.wartung.infra.security;

import com.engenhariamaas.wartung.infra.exception.JsonErrorResponseWriter;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Limita tentativas por IP em endpoints sensíveis de autenticação, para dificultar
 * ataques de força bruta em POST /auth/login e de spam/enumeração de e-mail em
 * POST /auth/forgot-password (ver SecurityConfig).
 *
 * <p>A chave é {@link HttpServletRequest#getRemoteAddr()}, não um cabeçalho
 * como {@code X-Forwarded-For}: sem um proxy reverso confiável na frente da
 * aplicação que sobrescreva esse header, ele é livremente forjável pelo
 * cliente e anularia o próprio limite.
 */
@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final int      LIMIT  = 5;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final ConcurrentMap<String, Bucket> bucketsByIp = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        if (!isRateLimitedRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Buckets separados por rota (mesmo IP não compartilha limite entre
        // /auth/login e /auth/forgot-password).
        String bucketKey = request.getRemoteAddr() + ":" + request.getRequestURI();

        Bucket bucket = bucketsByIp.computeIfAbsent(bucketKey, key ->
                Bucket.builder()
                        .addLimit(Bandwidth.builder().capacity(LIMIT).refillGreedy(LIMIT, WINDOW).build())
                        .build());

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            filterChain.doFilter(request, response);
            return;
        }

        // Arredonda pra cima: o cliente deve esperar pelo menos esse tanto antes de
        // reenviar, nunca menos (arredondar pra baixo liberaria o retry cedo demais).
        long nanosToWait = probe.getNanosToWaitForRefill();
        long retryAfterSeconds = Math.max(1, (nanosToWait + 999_999_999) / 1_000_000_000);
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));

        JsonErrorResponseWriter.write(response, 429, "Too Many Requests",
                "Too many login attempts. Try again in " + retryAfterSeconds + " seconds.");
    }

    private boolean isRateLimitedRequest(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        return "/auth/login".equals(uri) || "/auth/forgot-password".equals(uri);
    }

    /**
     * Remove buckets já totalmente recarregados (sem tentativas recentes),
     * evitando que o mapa cresça indefinidamente com o tempo de vida do bean.
     */
    @Scheduled(fixedRate = 10, timeUnit = java.util.concurrent.TimeUnit.MINUTES)
    void evictStaleBuckets() {
        bucketsByIp.values().removeIf(bucket -> bucket.getAvailableTokens() >= LIMIT);
    }
}
