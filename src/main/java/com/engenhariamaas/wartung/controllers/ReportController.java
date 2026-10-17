package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Relatórios em PDF para download direto. Acesso restrito a {@code ROLE_ACCESS_REPORTS}. */
@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ACCESS_REPORTS')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/companies")
    public ResponseEntity<byte[]> companies(
            @RequestParam(defaultValue = "true") boolean isActive,
            @RequestParam(required = false) Boolean isCustomer,
            @RequestParam(required = false) String  abvtexSeal,
            @RequestParam(required = false) String  city
    ) {
        byte[] pdf = reportService.generateCompanyReport(isActive, isCustomer, abvtexSeal, city);
        return FileResponses.attachment(MediaType.APPLICATION_PDF, "relatorio_empresas.pdf", pdf);
    }

    @GetMapping("/expiring-inspections")
    public ResponseEntity<byte[]> expiringInspections() {
        byte[] pdf = reportService.generateExpiringInspectionsReport();
        return FileResponses.attachment(MediaType.APPLICATION_PDF, "relatorio_vencimentos.pdf", pdf);
    }

    @GetMapping("/overdue-inspections")
    public ResponseEntity<byte[]> overdueInspections() {
        byte[] pdf = reportService.generateOverdueInspectionsReport();
        return FileResponses.attachment(MediaType.APPLICATION_PDF, "relatorio_vencidas.pdf", pdf);
    }
}
