package com.engenhariamaas.inspection.controllers;

import com.engenhariamaas.inspection.domain.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller de geração de relatórios PDF.
 *
 * <p>Todos os endpoints retornam {@code application/pdf} com
 * {@code Content-Disposition: attachment} para download direto.
 *
 * <p>Acesso restrito a {@code ROLE_ACCESS_REPORTS}.
 */
@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ACCESS_REPORTS')")
public class ReportController {

    private final ReportService reportService;

    // ── Relatório 1 — Empresas ───────────────────────────────────────────────

    /**
     * {@code GET /reports/companies}
     *
     * <p>Parâmetros opcionais:
     * <ul>
     *   <li>{@code isCustomer} — {@code true} = clientes | {@code false} = não-clientes
     *       | ausente = todas</li>
     *   <li>{@code abvtexSeal} — {@code NAO_POSSUI} | {@code COBRE} | {@code BRONZE} |
     *       {@code PRATA} | {@code OURO} | ausente = todos</li>
     *   <li>{@code city} — nome da cidade | ausente = todas</li>
     * </ul>
     */
    @GetMapping("/companies")
    public ResponseEntity<byte[]> companies(
            @RequestParam(required = false) Boolean isCustomer,
            @RequestParam(required = false) String  abvtexSeal,
            @RequestParam(required = false) String  city
    ) {
        byte[] pdf = reportService.generateCompanyReport(isCustomer, abvtexSeal, city);
        return pdfResponse(pdf, "relatorio_empresas.pdf");
    }

    // ── Relatório 2 — Vencimentos por mês e cliente ──────────────────────────

    /**
     * {@code GET /reports/expiring-inspections}
     *
     * <p>Sem parâmetros. Cobre os próximos 12 meses automaticamente.
     */
    @GetMapping("/expiring-inspections")
    public ResponseEntity<byte[]> expiringInspections() {
        byte[] pdf = reportService.generateExpiringInspectionsReport();
        return pdfResponse(pdf, "relatorio_vencimentos.pdf");
    }

    // ── Relatório 3 — Inspeções vencidas ─────────────────────────────────────

    /**
     * {@code GET /reports/overdue-inspections}
     *
     * <p>Sem parâmetros. Retorna todas as inspeções vencidas de clientes ativos.
     */
    @GetMapping("/overdue-inspections")
    public ResponseEntity<byte[]> overdueInspections() {
        byte[] pdf = reportService.generateOverdueInspectionsReport();
        return pdfResponse(pdf, "relatorio_vencidas.pdf");
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(pdf.length))
                .body(pdf);
    }
}
