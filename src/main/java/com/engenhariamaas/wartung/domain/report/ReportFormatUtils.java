package com.engenhariamaas.wartung.domain.report;

import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;
import net.sf.jasperreports.engine.util.JRStringUtil;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Formatação compartilhada pelos .jrxml dos relatórios. Os campos de equipamento variam por
 * categoria de serviço (ver InspectionService#requireServiceFields); só os preenchidos aparecem.
 */
public final class ReportFormatUtils {

    /** Itálico no cinza do texto secundário dos templates, para o que não foi preenchido. */
    private static final String NOT_INFORMED_HTML = "<i><font color=\"#707070\">Não informado</font></i>";

    private ReportFormatUtils() {
    }

    /**
     * Valor de um campo para elementos com markup HTML: o texto escapado ou, se vazio, "Não informado"
     * em itálico. O itálico só se obtém por markup, pois o estilo do Jasper não varia com o valor.
     */
    public static String orNotInformed(String value) {
        return isPresent(value) ? JRStringUtil.htmlEncode(value.trim()) : NOT_INFORMED_HTML;
    }

    /** Endereço corrido do cartão de empresa: "Rua X, 105 — Galpão 3". Devolve null se nada foi preenchido. */
    public static String formatStreetAddress(String street, String number, String complement) {
        String address = Stream.of(street, number)
                .filter(ReportFormatUtils::isPresent)
                .map(String::trim)
                .collect(Collectors.joining(", "));

        if (!isPresent(complement)) return address.isEmpty() ? null : address;
        return address.isEmpty() ? complement.trim() : address + " — " + complement.trim();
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

    /**
     * Coluna de observações dos relatórios: o equipamento no topo e, quando houver, as observações na
     * linha de baixo. Devolve null se nenhum dos dois estiver preenchido.
     */
    public static String formatObservations(String equipmentDetails, String notes) {
        String trimmedNotes = isPresent(notes) ? notes.trim() : null;

        if (!isPresent(equipmentDetails)) return trimmedNotes;
        return trimmedNotes == null ? equipmentDetails : equipmentDetails + "\n" + trimmedNotes;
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
