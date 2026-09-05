package com.engenhariamaas.wartung.domain.dashboard.dto;

import java.util.List;

/**
 * Payload único retornado por {@code GET /dashboard}.
 * Agrega os conjuntos de dados em uma única chamada HTTP,
 * evitando múltiplos round-trips do frontend.
 */
public record DashboardResponseDTO(
        InspectionStatusResponseDTO         inspectionStatus,
        CompanyCountsResponseDTO             companyCounts,
        List<ExpirationByMonthResponseDTO>   expirationsByMonth,
        List<ServiceRankingItemResponseDTO>  serviceRanking,
        List<CustomersByCityItemResponseDTO> customersByCity
) {}
