package com.engenhariamaas.inspection.domain.dashboard;

import com.engenhariamaas.inspection.domain.config.ConfigNames;
import com.engenhariamaas.inspection.domain.config.ConfigurationService;
import com.engenhariamaas.inspection.domain.dashboard.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardRepository dashboardRepository;
    private final ConfigurationService configurationService;

    @Transactional(readOnly = true)
    public DashboardResponseDTO getDashboard() {

        int alertDays = configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS);
        LocalDate alertThreshold = LocalDate.now().plusDays(alertDays);

        InspectionStatusResponseDTO inspectionStatus =
                new InspectionStatusResponseDTO(dashboardRepository.findInspectionStatus(alertThreshold));

        List<ExpirationByMonthResponseDTO> expirationsByMonth =
                dashboardRepository.findExpirationsByMonth()
                        .stream()
                        .map(ExpirationByMonthResponseDTO::new)
                        .toList();

        List<ServiceRankingItemResponseDTO> serviceRanking =
                dashboardRepository.findServiceRanking()
                        .stream()
                        .map(ServiceRankingItemResponseDTO::new)
                        .toList();

        List<CustomersByCityItemResponseDTO> customersByCity =
                dashboardRepository.findCustomersByCity()
                        .stream()
                        .map(CustomersByCityItemResponseDTO::new)
                        .toList();

        return new DashboardResponseDTO(
                inspectionStatus,
                expirationsByMonth,
                serviceRanking,
                customersByCity
        );
    }
}
