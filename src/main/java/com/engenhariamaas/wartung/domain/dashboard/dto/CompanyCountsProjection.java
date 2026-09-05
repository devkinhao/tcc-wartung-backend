package com.engenhariamaas.wartung.domain.dashboard.dto;

/** Projeção para a query de contagem de empresas. */
public interface CompanyCountsProjection {
    Long getTotal();
    Long getClients();
    Long getNonClients();
    Long getInactive();
}
