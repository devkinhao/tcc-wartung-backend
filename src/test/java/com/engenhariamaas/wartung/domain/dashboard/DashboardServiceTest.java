package com.engenhariamaas.wartung.domain.dashboard;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.dashboard.dto.CompanyCountsProjection;
import com.engenhariamaas.wartung.domain.dashboard.dto.DashboardResponseDTO;
import com.engenhariamaas.wartung.domain.dashboard.dto.InspectionStatusProjection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private DashboardRepository dashboardRepository;
    @Mock
    private ConfigurationService configurationService;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getDashboardShouldComputeAlertThresholdFromConfiguredDays() {
        when(configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS)).thenReturn(15);

        InspectionStatusProjection projection = new InspectionStatusProjection() {
            public Long getExpired() { return 2L; }
            public Long getNearExpiration() { return 3L; }
            public Long getOnTrack() { return 7L; }
            public Long getRenewed() { return 4L; }
            public Long getInactive() { return 1L; }
        };

        CompanyCountsProjection companyCounts = new CompanyCountsProjection() {
            public Long getTotal() { return 40L; }
            public Long getClients() { return 33L; }
            public Long getNonClients() { return 7L; }
            public Long getInactive() { return 5L; }
        };

        ArgumentCaptor<LocalDate> thresholdCaptor = ArgumentCaptor.forClass(LocalDate.class);
        when(dashboardRepository.findInspectionStatus(thresholdCaptor.capture())).thenReturn(projection);
        when(dashboardRepository.findCompanyCounts()).thenReturn(companyCounts);
        when(dashboardRepository.findExpirationsByMonth()).thenReturn(List.of());
        when(dashboardRepository.findServiceRanking()).thenReturn(List.of());
        when(dashboardRepository.findCustomersByCity()).thenReturn(List.of());

        DashboardResponseDTO result = dashboardService.getDashboard();

        assertThat(thresholdCaptor.getValue()).isEqualTo(LocalDate.now().plusDays(15));
        assertThat(result.inspectionStatus().expired()).isEqualTo(2L);
        assertThat(result.inspectionStatus().nearExpiration()).isEqualTo(3L);
        assertThat(result.inspectionStatus().onTrack()).isEqualTo(7L);
        assertThat(result.inspectionStatus().renewed()).isEqualTo(4L);
        assertThat(result.inspectionStatus().inactive()).isEqualTo(1L);
        assertThat(result.companyCounts().total()).isEqualTo(40L);
        assertThat(result.companyCounts().clients()).isEqualTo(33L);
        assertThat(result.companyCounts().nonClients()).isEqualTo(7L);
        assertThat(result.companyCounts().inactive()).isEqualTo(5L);
    }
}
