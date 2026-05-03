package com.engenhariamaas.inspection.domain.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Linha do Relatório 2 — Vencimentos por mês e cliente (próximos 12 meses).
 *
 * A lista é ordenada por (year, month, customerName) para que os grupos
 * do .jrxml funcionem corretamente sem nenhuma lógica extra no Java.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InspectionExpiringReportItemDTO {

    // Campos de agrupamento (usados como Group Expression no .jrxml)
    private Integer expirationYear;
    private Integer expirationMonth;
    private String  customerName;

    // Detalhes da inspeção
    private LocalDate inspectionDate;
    private String    serviceName;
    private String    notes;
    private LocalDate expirationDate;
}
