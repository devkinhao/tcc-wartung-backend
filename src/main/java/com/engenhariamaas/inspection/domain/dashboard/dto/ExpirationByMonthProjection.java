package com.engenhariamaas.inspection.domain.dashboard.dto;

/** Projeção para a query de vencimentos agrupados por mês. */
public interface ExpirationByMonthProjection {
    Integer getYear();
    Integer getMonth();
    Long getCount();
}
