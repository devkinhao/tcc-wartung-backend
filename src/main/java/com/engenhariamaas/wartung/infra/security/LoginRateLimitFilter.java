package com.engenhariamaas.wartung.infra.security;

import com.engenhariamaas.wartung.infra.exception.JsonErrorResponseWriter;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final int LIMIT = 5;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    // Chave IP + caminho: /login e /forgot-password têm limites independentes. Usa getRemoteAddr()
    // porque não há proxy reverso; confiar em X-Forwarded-For permitiria forjar o IP.
    private final ConcurrentMap<String, Bucket> bucketsByIpAndPath = new ConcurrentHashMap<>();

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

        String bucketKey = request.getRemoteAddr() + ":" + request.getRequestURI();

        Bucket bucket = bucketsByIpAndPath.computeIfAbsent(bucketKey, key ->
                Bucket.builder()
                        .addLimit(Bandwidth.builder().capacity(LIMIT).refillGreedy(LIMIT, WINDOW).build())
                        .build());

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            filterChain.doFilter(request, response);
            return;
        }

        long nanosToWait = probe.getNanosToWaitForRefill();
        long retryAfterSeconds = Math.max(1, (nanosToWait + 999_999_999) / 1_000_000_000);
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));

        // Sem este registro, o bloqueio seria invisível (força bruta ou usuário legítimo travado).
        log.warn("Attempt limit reached at {} for origin {} - released in {}s",
                request.getRequestURI(), request.getRemoteAddr(), retryAfterSeconds);

        JsonErrorResponseWriter.write(response, 429, "Too Many Requests",
                "Too many login attempts. Try again in " + retryAfterSeconds + " seconds.");
    }

    private boolean isRateLimitedRequest(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        return "/api/auth/login".equals(uri) || "/api/auth/forgot-password".equals(uri);
    }

    // Bucket cheio = sem histórico recente; descartar evita o mapa crescer indefinidamente.
    @Scheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
    void evictStaleBuckets() {
        bucketsByIpAndPath.values().removeIf(bucket -> bucket.getAvailableTokens() >= LIMIT);
    }
}
