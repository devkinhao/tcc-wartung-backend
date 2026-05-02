package com.engenhariamaas.inspection.domain.dashboard.dto;

/** Projeção para a query de serviços mais solicitados. */
public interface ServiceRankingProjection {
    String getServiceName();
    Long getCount();
}
