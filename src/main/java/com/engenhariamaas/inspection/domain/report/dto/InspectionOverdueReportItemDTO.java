package com.engenhariamaas.inspection.domain.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Linha do Relatório 3 — Inspeções vencidas por cliente.
 *
 * A lista é ordenada por customerName para que o grupo do .jrxml
 * funcione corretamente.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InspectionOverdueReportItemDTO {

    // Campo de agrupamento
    private String    customerName;

    // Detalhes da inspeção
    private LocalDate inspectionDate;
    private String    serviceName;
    private String    notes;
    private LocalDate expirationDate;
}
