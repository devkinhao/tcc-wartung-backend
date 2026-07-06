package com.engenhariamaas.wartung.domain.dashboard.dto;

/** Projeção para a query de vencimentos agrupados por mês. */
public interface ExpirationByMonthProjection {
    Integer getYear();
    Integer getMonth();
    Long getCount();
}
