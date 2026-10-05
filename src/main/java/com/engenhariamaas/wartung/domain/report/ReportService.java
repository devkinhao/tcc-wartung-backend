package com.engenhariamaas.wartung.domain.report;

import com.engenhariamaas.wartung.domain.company.Company;
import com.engenhariamaas.wartung.domain.company.CompanyService;
import com.engenhariamaas.wartung.domain.report.dto.CompanyReportItemDTO;
import com.engenhariamaas.wartung.domain.report.dto.InspectionExpiringReportItemDTO;
import com.engenhariamaas.wartung.domain.report.dto.InspectionOverdueReportItemDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final String REPORTS_PATH = "reports/";
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ReportRepository reportRepository;
    private final CompanyService companyService;

    // Compilar o .jrxml é caro e o template não muda em execução.
    private final Map<String, JasperReport> compiledReportsCache = new ConcurrentHashMap<>();

    @Transactional(readOnly = true)
    public byte[] generateCompanyReport(Boolean isCustomer, String abvtexSeal, String city) {

        List<CompanyReportItemDTO> data =
                reportRepository.findCompanyReport(isCustomer, abvtexSeal, city);

        Map<String, Object> params = buildHeaderParams();

        return fillAndExport("report_companies.jrxml", data, params);
    }

    @Transactional(readOnly = true)
    public byte[] generateExpiringInspectionsReport() {

        List<InspectionExpiringReportItemDTO> data =
                reportRepository.findExpiringInspectionsReport(
                        LocalDate.now(),
                        LocalDate.now().plusMonths(12)
                );

        Map<String, Object> params = buildHeaderParams();

        return fillAndExport("report_expiring_inspections.jrxml", data, params);
    }

    @Transactional(readOnly = true)
    public byte[] generateOverdueInspectionsReport() {

        List<InspectionOverdueReportItemDTO> data =
                reportRepository.findOverdueInspectionsReport();

        Map<String, Object> params = buildHeaderParams();

        return fillAndExport("report_overdue_inspections.jrxml", data, params);
    }

    private Map<String, Object> buildHeaderParams() {
        Company company = companyService.getCompanyEntity();

        Map<String, Object> params = new HashMap<>();
        params.put("COMPANY_NAME", company.getLegalName());
        params.put("COMPANY_CNPJ", company.getCnpj());
        params.put("GENERATED_AT", LocalDateTime.now().format(DATETIME_FORMATTER));
        return params;
    }

    private byte[] fillAndExport(String jrxmlFile, List<?> data, Map<String, Object> params) {
        try {
            JasperReport jasperReport = compiledReportsCache.computeIfAbsent(jrxmlFile, this::compileReport);

            JRBeanCollectionDataSource dataSource =
                    new JRBeanCollectionDataSource(data.isEmpty() ? List.of(new Object()) : data);

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);

            return JasperExportManager.exportReportToPdf(jasperPrint);

        } catch (JRException e) {
            log.error("Error generating report {}: {}", jrxmlFile, e.getMessage(), e);
            throw new RuntimeException("Failed to generate PDF report: " + e.getMessage(), e);
        }
    }

    private JasperReport compileReport(String jrxmlFile) {
        ClassPathResource resource = new ClassPathResource(REPORTS_PATH + jrxmlFile);

        if (!resource.exists()) {
            throw new IllegalStateException(
                    "Template not found: " + REPORTS_PATH + jrxmlFile +
                            ". Check if the .jrxml file is in src/main/resources/reports/"
            );
        }

        try (InputStream is = resource.getInputStream()) {
            return JasperCompileManager.compileReport(is);
        } catch (JRException | IOException e) {
            log.error("Error compiling template {}: {}", jrxmlFile, e.getMessage(), e);
            throw new IllegalStateException("Failed to compile template: " + jrxmlFile, e);
        }
    }

}