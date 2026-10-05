package com.engenhariamaas.wartung.domain.dashboard.dto;

public interface CompanyCountsProjection {
    Long getTotal();
    Long getClients();
    Long getNonClients();
    Long getInactive();
}
