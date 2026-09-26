package com.engenhariamaas.wartung.domain.dashboard.dto;

/**
 * Contagem consolidada da base de empresas:
 * <ul>
 *   <li>{@code total}      – todas as empresas, ativas ou não ({@code total = clients + nonClients + inactive})</li>
 *   <li>{@code clients}    – ativas marcadas como cliente ({@code LOG_CLIENTE})</li>
 *   <li>{@code nonClients} – ativas ainda não convertidas em cliente</li>
 *   <li>{@code inactive}   – empresas inativas (soft delete)</li>
 * </ul>
 */
public record CompanyCountsResponseDTO(
        long total,
        long clients,
        long nonClients,
        long inactive
) {
    public CompanyCountsResponseDTO(CompanyCountsProjection p) {
        this(
                p.getTotal()      != null ? p.getTotal()      : 0L,
                p.getClients()    != null ? p.getClients()    : 0L,
                p.getNonClients() != null ? p.getNonClients() : 0L,
                p.getInactive()   != null ? p.getInactive()   : 0L
        );
    }
}
