package com.engenhariamaas.wartung.domain.report;

import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Formatação compartilhada pelos .jrxml de inspeções. Os campos de equipamento variam por
 * categoria de serviço (ver InspectionService#requireServiceFields); só os preenchidos aparecem.
 */
public final class ReportFormatUtils {

    private ReportFormatUtils() {
    }

    /**
     * Equipamento corrido, sem rótulos, como no resumo das tabelas do sistema: "SCHULZ CSL 20BR 200 L".
     * A ART vai no fim com prefixo, já que o número sozinho não diria o que é: "... - ART 12345".
     */
    public static String formatEquipmentDetails(ServiceCategory category, String artNumber, String manufacturer,
                                                String model, String capacity, Integer cylinderCount, Integer btu) {
        String equipment = Stream.of(
                        manufacturer,
                        model,
                        withCapacityUnit(category, capacity),
                        withCapacityUnit(category, Objects.toString(cylinderCount, null)),
                        withCapacityUnit(category, Objects.toString(btu, null)))
                .filter(ReportFormatUtils::isPresent)
                .map(String::trim)
                .collect(Collectors.joining(" "));
        String art = isPresent(artNumber) ? "ART " + artNumber.trim() : null;

        if (art == null) return equipment.isEmpty() ? null : equipment;
        return equipment.isEmpty() ? art : equipment + " - " + art;
    }

    /** Sem categoria (serviço customizado) não há unidade conhecida: mostra só o número. */
    private static String withCapacityUnit(ServiceCategory category, String amount) {
        if (!isPresent(amount)) return null;
        String trimmed = amount.trim();
        String unit = category != null ? category.getCapacityUnit(trimmed) : null;
        return unit != null ? trimmed + " " + unit : trimmed;
    }

    private static boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
