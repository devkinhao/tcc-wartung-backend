package com.engenhariamaas.wartung.infra.exception;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Escreve corpos de erro JSON simples para pontos que rodam fora do
 * {@code @RestControllerAdvice} (filtros de segurança, antes do MVC assumir
 * a requisição), mantendo o mesmo formato title/status/detail usado por
 * {@link ApiExceptionHandler}.
 */
public final class JsonErrorResponseWriter {

    private JsonErrorResponseWriter() {
    }

    public static void write(HttpServletResponse response, int status, String title, String detail) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("""
                {
                  "title": "%s",
                  "status": %d,
                  "detail": "%s"
                }
                """.formatted(title, status, detail));
    }
}
