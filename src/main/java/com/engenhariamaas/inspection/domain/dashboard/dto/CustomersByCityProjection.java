package com.engenhariamaas.inspection.domain.dashboard.dto;

/** Projeção para a query de clientes agrupados por cidade. */
public interface CustomersByCityProjection {
    String getCity();
    Long getCount();
}
