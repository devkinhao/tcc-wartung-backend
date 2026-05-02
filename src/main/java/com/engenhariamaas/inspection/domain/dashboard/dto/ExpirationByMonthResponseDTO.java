package com.engenhariamaas.inspection.domain.dashboard.dto;

/**
 * Total de inspeções com vencimento em um determinado mês/ano.
 * Cobre os próximos 12 meses a partir da data atual.
 */
public record ExpirationByMonthResponseDTO(
        int year,
        int month,
        long count
) {
    public ExpirationByMonthResponseDTO(ExpirationByMonthProjection p) {
        this(p.getYear(), p.getMonth(), p.getCount());
    }
}
