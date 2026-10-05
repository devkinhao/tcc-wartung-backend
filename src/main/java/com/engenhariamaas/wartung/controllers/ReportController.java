package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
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
            @RequestParam(required = false) Boolean isCustomer,
            @RequestParam(required = false) String  abvtexSeal,
            @RequestParam(required = false) String  city
    ) {
        byte[] pdf = reportService.generateCompanyReport(isCustomer, abvtexSeal, city);
        return pdfResponse(pdf, "relatorio_empresas.pdf");
    }

    @GetMapping("/expiring-inspections")
    public ResponseEntity<byte[]> expiringInspections() {
        byte[] pdf = reportService.generateExpiringInspectionsReport();
        return pdfResponse(pdf, "relatorio_vencimentos.pdf");
    }

    @GetMapping("/overdue-inspections")
    public ResponseEntity<byte[]> overdueInspections() {
        byte[] pdf = reportService.generateOverdueInspectionsReport();
        return pdfResponse(pdf, "relatorio_vencidas.pdf");
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(pdf.length))
                .body(pdf);
    }
}
