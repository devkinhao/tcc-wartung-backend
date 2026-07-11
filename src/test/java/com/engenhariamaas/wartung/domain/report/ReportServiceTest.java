package com.engenhariamaas.wartung.domain.report;

import com.engenhariamaas.wartung.domain.company.Company;
import com.engenhariamaas.wartung.domain.company.CompanyRepository;
import com.engenhariamaas.wartung.domain.report.dto.CompanyReportItemDTO;
import jakarta.persistence.EntityNotFoundException;
import net.sf.jasperreports.engine.JasperReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;
    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    void generateCompanyReportShouldThrowWhenCompanyNotFound() {
        when(reportRepository.findCompanyReport(null, null, null)).thenReturn(List.of());
        when(companyRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reportService.generateCompanyReport(null, null, null))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Company not found");
    }

    @Test
    void generateCompanyReportShouldProducePdfAndReuseCompiledTemplateAcrossCalls() {
        CompanyReportItemDTO item = new CompanyReportItemDTO();
        item.setLegalName("Acme Ltda");
        item.setCnpj("12.345.678/0001-90");

        Company company = new Company();
        company.setId(1L);
        company.setLegalName("Wartung");
        company.setCnpj("00.000.000/0001-00");

        when(reportRepository.findCompanyReport(null, null, null)).thenReturn(List.of(item));
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));

        byte[] firstCall = reportService.generateCompanyReport(null, null, null);

        @SuppressWarnings("unchecked")
        Map<String, JasperReport> cacheAfterFirstCall =
                (Map<String, JasperReport>) ReflectionTestUtils.getField(reportService, "compiledReportsCache");
        JasperReport compiledAfterFirstCall = cacheAfterFirstCall.get("report_companies.jrxml");

        byte[] secondCall = reportService.generateCompanyReport(null, null, null);

        assertThat(firstCall).isNotEmpty();
        assertThat(new String(firstCall, 0, 4)).isEqualTo("%PDF");
        assertThat(secondCall).isNotEmpty();
        assertThat(new String(secondCall, 0, 4)).isEqualTo("%PDF");

        // A segunda chamada deve reaproveitar o mesmo JasperReport compilado, não recompilar o template.
        assertThat(cacheAfterFirstCall).hasSize(1);
        assertThat(cacheAfterFirstCall.get("report_companies.jrxml")).isSameAs(compiledAfterFirstCall);
    }
}
