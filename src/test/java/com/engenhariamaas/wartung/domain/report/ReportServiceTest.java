package com.engenhariamaas.wartung.domain.report;

import com.engenhariamaas.wartung.domain.company.Company;
import com.engenhariamaas.wartung.domain.company.CompanyService;
import com.engenhariamaas.wartung.domain.report.dto.CompanyReportItemDTO;
import com.engenhariamaas.wartung.domain.report.dto.InspectionExpiringReportItemDTO;
import com.engenhariamaas.wartung.domain.report.dto.InspectionOverdueReportItemDTO;
import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;
import jakarta.persistence.EntityNotFoundException;
import net.sf.jasperreports.engine.JasperReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;
    @Mock
    private CompanyService companyService;

    @InjectMocks
    private ReportService reportService;

    @Test
    void reportsShouldProducePdfWhenThereIsNoData() {
        Company company = new Company();
        company.setId(1L);
        company.setLegalName("Wartung");
        company.setCnpj("00.000.000/0001-00");

        when(companyService.getCompanyEntity()).thenReturn(company);
        when(reportRepository.findCompanyReport(true, null, null, null)).thenReturn(List.of());
        when(reportRepository.findExpiringInspectionsReport(any(), any())).thenReturn(List.of());
        when(reportRepository.findOverdueInspectionsReport()).thenReturn(List.of());

        assertThat(new String(reportService.generateCompanyReport(true, null, null, null), 0, 4)).isEqualTo("%PDF");
        assertThat(new String(reportService.generateExpiringInspectionsReport(), 0, 4)).isEqualTo("%PDF");
        assertThat(new String(reportService.generateOverdueInspectionsReport(), 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void warmUpShouldCompileEveryTemplateBeforeTheFirstReport() {
        Company company = new Company();
        company.setLegalName("Wartung");
        company.setCnpj("00.000.000/0001-00");
        when(companyService.getCompanyEntity()).thenReturn(company);

        reportService.warmUp();

        @SuppressWarnings("unchecked")
        Map<String, JasperReport> cache =
                (Map<String, JasperReport>) ReflectionTestUtils.getField(reportService, "compiledReportsCache");
        assertThat(cache).containsOnlyKeys(
                "report_companies.jrxml", "report_expiring_inspections.jrxml", "report_overdue_inspections.jrxml");
    }

    @Test
    void warmUpShouldNotFailTheStartupWhenItCannotRun() {
        when(companyService.getCompanyEntity()).thenThrow(new EntityNotFoundException("Company not found"));

        assertThatCode(() -> reportService.warmUp()).doesNotThrowAnyException();
    }

    @Test
    void generateCompanyReportShouldQueryInactiveCompaniesWhenNotActive() {
        Company company = new Company();
        company.setLegalName("Wartung");
        company.setCnpj("00.000.000/0001-00");
        when(companyService.getCompanyEntity()).thenReturn(company);
        when(reportRepository.findCompanyReport(false, null, null, null)).thenReturn(List.of());

        assertThat(new String(reportService.generateCompanyReport(false, null, null, null), 0, 4)).isEqualTo("%PDF");

        verify(reportRepository).findCompanyReport(false, null, null, null);
    }

    @Test
    void generateCompanyReportShouldThrowWhenCompanyNotFound() {
        when(reportRepository.findCompanyReport(true, null, null, null)).thenReturn(List.of());
        when(companyService.getCompanyEntity()).thenThrow(new EntityNotFoundException("Company not found"));

        assertThatThrownBy(() -> reportService.generateCompanyReport(true, null, null, null))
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

        when(reportRepository.findCompanyReport(true, null, null, null)).thenReturn(List.of(item));
        when(companyService.getCompanyEntity()).thenReturn(company);

        byte[] firstCall = reportService.generateCompanyReport(true, null, null, null);

        @SuppressWarnings("unchecked")
        Map<String, JasperReport> cacheAfterFirstCall =
                (Map<String, JasperReport>) ReflectionTestUtils.getField(reportService, "compiledReportsCache");
        JasperReport compiledAfterFirstCall = cacheAfterFirstCall.get("report_companies.jrxml");

        byte[] secondCall = reportService.generateCompanyReport(true, null, null, null);

        assertThat(firstCall).isNotEmpty();
        assertThat(new String(firstCall, 0, 4)).isEqualTo("%PDF");
        assertThat(secondCall).isNotEmpty();
        assertThat(new String(secondCall, 0, 4)).isEqualTo("%PDF");

        // A segunda chamada deve reaproveitar o mesmo JasperReport compilado, não recompilar o template.
        assertThat(cacheAfterFirstCall).hasSize(1);
        assertThat(cacheAfterFirstCall.get("report_companies.jrxml")).isSameAs(compiledAfterFirstCall);
    }

    @Test
    void generateExpiringInspectionsReportShouldRenderEquipmentFields() {
        InspectionExpiringReportItemDTO withEquipment = new InspectionExpiringReportItemDTO();
        withEquipment.setExpirationYear(2026);
        withEquipment.setExpirationMonth(3);
        withEquipment.setCustomerName("Acme Ltda");
        withEquipment.setInspectionDate(LocalDate.of(2026, 1, 10));
        withEquipment.setServiceName("Compressor");
        withEquipment.setServiceCategory(ServiceCategory.COMPRESSOR);
        withEquipment.setNotes("Revisão anual");
        withEquipment.setExpirationDate(LocalDate.of(2026, 3, 10));
        withEquipment.setArtNumber("ART-12345");
        withEquipment.setManufacturer("Atlas Copco");
        withEquipment.setModel("GA 55");
        withEquipment.setCapacity("200");
        withEquipment.setCylinderCount(null);
        withEquipment.setBtu(null);

        // Sem campos de equipamento (ex.: Elevador): a linha fica em branco, sem erro de expressão.
        InspectionExpiringReportItemDTO withoutEquipment = new InspectionExpiringReportItemDTO();
        withoutEquipment.setExpirationYear(2026);
        withoutEquipment.setExpirationMonth(3);
        withoutEquipment.setCustomerName("Beta S.A.");
        withoutEquipment.setInspectionDate(LocalDate.of(2026, 1, 15));
        withoutEquipment.setServiceName("Elevador");
        withoutEquipment.setExpirationDate(LocalDate.of(2026, 3, 15));

        Company company = new Company();
        company.setId(1L);
        company.setLegalName("Wartung");
        company.setCnpj("00.000.000/0001-00");

        when(reportRepository.findExpiringInspectionsReport(any(), any()))
                .thenReturn(List.of(withEquipment, withoutEquipment));
        when(companyService.getCompanyEntity()).thenReturn(company);

        byte[] pdf = reportService.generateExpiringInspectionsReport();

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void generateOverdueInspectionsReportShouldRenderEquipmentFields() {
        InspectionOverdueReportItemDTO withEquipment = new InspectionOverdueReportItemDTO();
        withEquipment.setCustomerName("Acme Ltda");
        withEquipment.setInspectionDate(LocalDate.of(2025, 1, 10));
        withEquipment.setServiceName("Gás");
        withEquipment.setServiceCategory(ServiceCategory.GAS);
        withEquipment.setExpirationDate(LocalDate.of(2025, 3, 10));
        withEquipment.setArtNumber("ART-99999");
        withEquipment.setCylinderCount(4);

        InspectionOverdueReportItemDTO withoutEquipment = new InspectionOverdueReportItemDTO();
        withoutEquipment.setCustomerName("Beta S.A.");
        withoutEquipment.setInspectionDate(LocalDate.of(2025, 1, 15));
        withoutEquipment.setServiceName("Mangueira de Incêndio");
        withoutEquipment.setExpirationDate(LocalDate.of(2025, 3, 15));

        Company company = new Company();
        company.setId(1L);
        company.setLegalName("Wartung");
        company.setCnpj("00.000.000/0001-00");

        when(reportRepository.findOverdueInspectionsReport())
                .thenReturn(List.of(withEquipment, withoutEquipment));
        when(companyService.getCompanyEntity()).thenReturn(company);

        byte[] pdf = reportService.generateOverdueInspectionsReport();

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }
}
