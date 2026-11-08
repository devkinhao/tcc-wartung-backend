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
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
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
    private static final String LOGO_FILE = "logo.png";
    private static final String COMPANIES_TEMPLATE = "report_companies.jrxml";
    private static final String EXPIRING_TEMPLATE = "report_expiring_inspections.jrxml";
    private static final String OVERDUE_TEMPLATE = "report_overdue_inspections.jrxml";
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");

    private final ReportRepository reportRepository;
    private final CompanyService companyService;

    // Compilar o .jrxml é caro e o template não muda em execução.
    private final Map<String, JasperReport> compiledReportsCache = new ConcurrentHashMap<>();

    /**
     * Compila os templates e gera um relatório vazio de cada um assim que a aplicação sobe. A primeira
     * geração leva alguns segundos (compilação e fontes), tempo em que o navegador já não aceita abrir a
     * guia do relatório depois do clique do usuário.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void warmUp() {
        long start = System.nanoTime();

        try {
            for (String template : List.of(COMPANIES_TEMPLATE, EXPIRING_TEMPLATE, OVERDUE_TEMPLATE)) {
                fillAndExport(template, List.of(), buildHeaderParams());
            }
            log.info("Report templates ready in {} ms", (System.nanoTime() - start) / 1_000_000);
        } catch (RuntimeException e) {
            // Falhar aqui não impede a subida: o template é compilado na primeira geração do usuário.
            log.warn("Report warm-up failed: {}", e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public byte[] generateCompanyReport(boolean active, Boolean isCustomer, String abvtexSeal, String city) {

        List<CompanyReportItemDTO> data =
                reportRepository.findCompanyReport(active, isCustomer, abvtexSeal, city);

        Map<String, Object> params = buildHeaderParams();

        return fillAndExport(COMPANIES_TEMPLATE, data, params);
    }

    @Transactional(readOnly = true)
    public byte[] generateExpiringInspectionsReport() {

        List<InspectionExpiringReportItemDTO> data =
                reportRepository.findExpiringInspectionsReport(
                        LocalDate.now(),
                        LocalDate.now().plusMonths(12)
                );

        Map<String, Object> params = buildHeaderParams();

        return fillAndExport(EXPIRING_TEMPLATE, data, params);
    }

    @Transactional(readOnly = true)
    public byte[] generateOverdueInspectionsReport() {

        List<InspectionOverdueReportItemDTO> data =
                reportRepository.findOverdueInspectionsReport();

        Map<String, Object> params = buildHeaderParams();

        return fillAndExport(OVERDUE_TEMPLATE, data, params);
    }

    private Map<String, Object> buildHeaderParams() {
        Company company = companyService.getCompanyEntity();

        Map<String, Object> params = new HashMap<>();
        params.put("COMPANY_NAME", company.getLegalName());
        params.put("COMPANY_CNPJ", company.getCnpj());
        params.put("GENERATED_AT", LocalDateTime.now().format(DATETIME_FORMATTER));
        params.put("LOGO", loadLogo());
        return params;
    }

    /**
     * Cópia do favicon do frontend (public/favicon.png, já com os cantos arredondados do sistema), mantida
     * aqui para o relatório não depender do empacotamento. O Jasper consome o stream ao preencher, então
     * cada geração recebe um novo.
     */
    private InputStream loadLogo() {
        ClassPathResource resource = new ClassPathResource(REPORTS_PATH + LOGO_FILE);

        try {
            return new ByteArrayInputStream(resource.getContentAsByteArray());
        } catch (IOException e) {
            log.error("Error loading report logo {}: {}", LOGO_FILE, e.getMessage(), e);
            throw new IllegalStateException("Failed to load report logo: " + LOGO_FILE, e);
        }
    }

    private byte[] fillAndExport(String jrxmlFile, List<?> data, Map<String, Object> params) {
        try {
            JasperReport jasperReport = compiledReportsCache.computeIfAbsent(jrxmlFile, this::compileReport);

            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);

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