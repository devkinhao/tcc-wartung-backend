package com.engenhariamaas.inspection.domain.dashboard.dto;

import java.util.List;

/**
 * Payload único retornado por {@code GET /dashboard}.
 * Agrega os 4 conjuntos de dados em uma única chamada HTTP,
 * evitando múltiplos round-trips do frontend.
 */
public record DashboardResponseDTO(
        InspectionStatusResponseDTO         inspectionStatus,
        List<ExpirationByMonthResponseDTO>   expirationsByMonth,
        List<ServiceRankingItemResponseDTO>  serviceRanking,
        List<CustomersByCityItemResponseDTO> customersByCity
) {}
