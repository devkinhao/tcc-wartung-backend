package com.engenhariamaas.wartung.domain.report;

import java.util.ArrayList;
import java.util.List;

/**
 * Formatação compartilhada pelos relatórios .jrxml de inspeções (chamada diretamente
 * das expressions via &lt;import&gt;). Os campos de equipamento são mutuamente
 * exclusivos por categoria de serviço (ver InspectionService#requireServiceFields),
 * então só os preenchidos para aquela inspeção aparecem na linha.
 */
public final class ReportFormatUtils {

    private ReportFormatUtils() {
    }

    public static String formatEquipmentDetails(String artNumber, String manufacturer, String model,
                                                  String capacity, Integer cylinderCount, Integer btu) {
        List<String> parts = new ArrayList<>();

        if (artNumber != null && !artNumber.isBlank()) parts.add("ART: " + artNumber);
        if (manufacturer != null && !manufacturer.isBlank()) parts.add("Fabricante: " + manufacturer);
        if (model != null && !model.isBlank()) parts.add("Modelo: " + model);
        if (capacity != null && !capacity.isBlank()) parts.add("Capacidade: " + capacity);
        if (cylinderCount != null) parts.add("Botijões: " + cylinderCount);
        if (btu != null) parts.add("BTU: " + btu);

        return parts.isEmpty() ? null : String.join("  ·  ", parts);
    }
}
