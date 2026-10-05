package com.engenhariamaas.wartung.domain.dashboard.dto;

import java.util.List;

public record DashboardResponseDTO(
        InspectionStatusResponseDTO         inspectionStatus,
        CompanyCountsResponseDTO             companyCounts,
        List<ExpirationByMonthResponseDTO>   expirationsByMonth,
        List<ServiceRankingItemResponseDTO>  serviceRanking,
        List<CustomersByCityItemResponseDTO> customersByCity
) {}
