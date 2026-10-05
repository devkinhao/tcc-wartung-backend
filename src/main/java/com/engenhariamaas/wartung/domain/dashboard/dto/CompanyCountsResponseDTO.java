package com.engenhariamaas.wartung.domain.dashboard.dto;

/**
 * {@code total = clients + nonClients + inactive}. Clientes e não-clientes consideram só empresas
 * ativas; {@code inactive} são as desativadas (soft delete).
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
