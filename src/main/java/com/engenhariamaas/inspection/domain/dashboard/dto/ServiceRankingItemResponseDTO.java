package com.engenhariamaas.inspection.domain.dashboard.dto;

/** Quantidade de inspeções realizadas por tipo de serviço, em ordem decrescente. */
public record ServiceRankingItemResponseDTO(
        String serviceName,
        long count
) {
    public ServiceRankingItemResponseDTO(ServiceRankingProjection p) {
        this(p.getServiceName(), p.getCount());
    }
}
