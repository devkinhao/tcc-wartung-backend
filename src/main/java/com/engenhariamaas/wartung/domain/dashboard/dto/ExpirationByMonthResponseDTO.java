package com.engenhariamaas.wartung.domain.dashboard.dto;

/** Inspeções com vencimento no mês/ano, nos próximos 12 meses. */
public record ExpirationByMonthResponseDTO(
        int year,
        int month,
        long count
) {
    public ExpirationByMonthResponseDTO(ExpirationByMonthProjection p) {
        this(p.getYear(), p.getMonth(), p.getCount());
    }
}
