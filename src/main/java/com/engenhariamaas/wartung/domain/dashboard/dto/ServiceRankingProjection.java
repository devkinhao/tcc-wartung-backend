package com.engenhariamaas.wartung.domain.dashboard.dto;

/** Projeção para a query de serviços mais solicitados. */
public interface ServiceRankingProjection {
    String getServiceName();
    Long getCount();
}
