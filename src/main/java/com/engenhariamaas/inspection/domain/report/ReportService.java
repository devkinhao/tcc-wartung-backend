package com.engenhariamaas.inspection.domain.report;

import com.engenhariamaas.inspection.domain.company.Company;
import com.engenhariamaas.inspection.domain.company.CompanyRepository;
import com.engenhariamaas.inspection.domain.report.dto.CompanyReportItemDTO;
import com.engenhariamaas.inspection.domain.report.dto.InspectionExpiringReportItemDTO;
import com.engenhariamaas.inspection.domain.report.dto.InspectionOverdueReportItemDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço de geração de relatórios PDF via JasperReports.
 *
 * <p>Fluxo por relatório:
 * <ol>
 *   <li>Busca dados via {@link ReportRepository}</li>
 *   <li>Carrega o template {@code .jrxml} compilado ({@code .jasper}) do classpath</li>
 *   <li>Injeta os dados via {@link JRBeanCollectionDataSource}</li>
 *   <li>Injeta parâmetros de cabeçalho (nome da empresa, CNPJ, data de emissão)</li>
 *   <li>Exporta para {@code byte[]} e devolve ao controller</li>
 * </ol>
 *
 * <p><b>Pré-requisito:</b> os arquivos {@code .jrxml} devem ser compilados
 * para {@code .jasper} via Jaspersoft Studio e colocados em
 * {@code src/main/resources/reports/}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final Long        COMPANY_ID           = 1L;
    private static final String      REPORTS_PATH         = "reports/";
    private static final DateTimeFormatter DATE_FORMATTER     = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ReportRepository  reportRepository;
    private final CompanyRepository companyRepository;

    // ── Relatório 1 — Empresas ───────────────────────────────────────────────

    /**
     * @param isCustomer  {@code null} = todas | {@code true} = clientes |
     *                    {@code false} = não-clientes
     * @param abvtexSeal  valor do enum como String ou {@code null}
     * @param city        nome da cidade ou {@code null}
     */
    @Transactional(readOnly = true)
    public byte[] generateCompanyReport(Boolean isCustomer, String abvtexSeal, String city) {

        List<CompanyReportItemDTO> data =
                reportRepository.findCompanyReport(isCustomer, abvtexSeal, city);

        Map<String, Object> params = buildHeaderParams();

        return fillAndExport("report_companies.jrxml", data, params);
    }

    // ── Relatório 2 — Vencimentos por mês e cliente ──────────────────────────

    @Transactional(readOnly = true)
    public byte[] generateExpiringInspectionsReport() {

        List<InspectionExpiringReportItemDTO> data =
                reportRepository.findExpiringInspectionsReport(
                        LocalDate.now(),
                        LocalDate.now().plusMonths(12)
                );

        Map<String, Object> params = buildHeaderParams();
        params.put("REPORT_PERIOD", "Próximos 12 meses");

        return fillAndExport("report_expiring_inspections.jrxml", data, params);
    }

    // ── Relatório 3 — Inspeções vencidas ─────────────────────────────────────

    @Transactional(readOnly = true)
    public byte[] generateOverdueInspectionsReport() {

        List<InspectionOverdueReportItemDTO> data =
                reportRepository.findOverdueInspectionsReport();

        Map<String, Object> params = buildHeaderParams();
        params.put("REPORT_DATE", LocalDateTime.now().format(DATETIME_FORMATTER));

        return fillAndExport("report_overdue_inspections.jrxml", data, params);
    }

    // ── Helpers privados ─────────────────────────────────────────────────────

    /**
     * Parâmetros comuns injetados em todos os relatórios:
     * nome da empresa, CNPJ e data/hora de emissão.
     * O template os referencia via {@code $P{COMPANY_NAME}} etc.
     */
    private Map<String, Object> buildHeaderParams() {
        Company company = companyRepository.findById(COMPANY_ID)
                .orElseThrow(() -> new EntityNotFoundException("Company not found"));

        Map<String, Object> params = new HashMap<>();
        params.put("COMPANY_NAME", company.getLegalName());
        params.put("COMPANY_CNPJ", company.getCnpj());
        params.put("GENERATED_AT", LocalDateTime.now().format(DATETIME_FORMATTER));
        return params;
    }

    /**
     * Carrega o template {@code .jrxml} do classpath, compila em memória
     * e exporta para {@code byte[]}.
     *
     * <p>Compilar em runtime elimina incompatibilidades de versão entre o
     * Jaspersoft Studio e a dependência do projeto. O custo de compilação
     * é pequeno (milissegundos) e ocorre apenas uma vez por requisição.
     *
     * @param jrxmlFile nome do arquivo fonte (ex: {@code "report_companies.jrxml"})
     * @param data       lista de DTOs que alimenta o {@link JRBeanCollectionDataSource}
     * @param params     parâmetros adicionais injetados no relatório
     */
    private byte[] fillAndExport(String jrxmlFile, List<?> data, Map<String, Object> params) {
        try {
            ClassPathResource resource = new ClassPathResource(REPORTS_PATH + jrxmlFile);

            if (!resource.exists()) {
                throw new IllegalStateException(
                        "Template não encontrado: " + REPORTS_PATH + jrxmlFile +
                                ". Verifique se o arquivo .jrxml está em src/main/resources/reports/"
                );
            }

            try (InputStream is = resource.getInputStream()) {

                // Compila o .jrxml em memória — sem dependência de versão do Studio
                JasperReport jasperReport = JasperCompileManager.compileReport(is);

                JRBeanCollectionDataSource dataSource =
                        new JRBeanCollectionDataSource(data.isEmpty() ? List.of(new Object()) : data);

                JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);

                return JasperExportManager.exportReportToPdf(jasperPrint);
            }

        } catch (JRException | java.io.IOException e) {
            log.error("Erro ao gerar relatório {}: {}", jrxmlFile, e.getMessage(), e);
            throw new RuntimeException("Falha ao gerar o relatório PDF: " + e.getMessage(), e);
        }
    }

}