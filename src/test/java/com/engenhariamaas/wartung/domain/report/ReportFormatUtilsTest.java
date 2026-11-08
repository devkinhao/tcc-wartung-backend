package com.engenhariamaas.wartung.domain.report;

import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReportFormatUtilsTest {

    @Test
    void shouldJoinEquipmentFieldsWithoutLabelsLikeTheSystemTables() {
        assertThat(ReportFormatUtils.formatEquipmentDetails(
                ServiceCategory.COMPRESSOR, null, "SCHULZ", "CSL 20BR", "200", null, null))
                .isEqualTo("SCHULZ CSL 20BR 200 L");
    }

    @Test
    void artShouldGoLastWithPrefix() {
        assertThat(ReportFormatUtils.formatEquipmentDetails(
                ServiceCategory.COMPRESSOR, " 12345 ", "SCHULZ", null, "200", null, null))
                .isEqualTo("SCHULZ 200 L - ART 12345");
        assertThat(ReportFormatUtils.formatEquipmentDetails(
                ServiceCategory.MANGUEIRA_INCENDIO, "12345", null, null, null, null, null))
                .isEqualTo("ART 12345");
    }

    @Test
    void capacityShouldCarryTheUnitOfTheServiceCategory() {
        assertThat(capacityOf(ServiceCategory.COMPRESSOR, "200", null, null)).isEqualTo("200 L");
        assertThat(capacityOf(ServiceCategory.CALDEIRA, "500", null, null)).isEqualTo("500 L");
        assertThat(capacityOf(ServiceCategory.ELEVADOR, "800", null, null)).isEqualTo("800 KG");
        assertThat(capacityOf(ServiceCategory.GAS, null, 1, null)).isEqualTo("1 BOTIJÃO");
        assertThat(capacityOf(ServiceCategory.GAS, null, 3, null)).isEqualTo("3 BOTIJÕES");
        assertThat(capacityOf(ServiceCategory.PMOC, null, null, 12000)).isEqualTo("12000 BTUs");
    }

    @Test
    void unitsWithoutPluralShouldNotChangeWithTheAmount() {
        assertThat(capacityOf(ServiceCategory.COMPRESSOR, "1", null, null)).isEqualTo("1 L");
        assertThat(capacityOf(ServiceCategory.PMOC, null, null, 1)).isEqualTo("1 BTUs");
    }

    @Test
    void capacityWithoutCategoryShouldKeepTheBareValue() {
        assertThat(capacityOf(null, "200", null, null)).isEqualTo("200");
    }

    @Test
    void shouldReturnNullWhenNothingIsFilled() {
        assertThat(ReportFormatUtils.formatEquipmentDetails(ServiceCategory.COMPRESSOR, " ", null, " ", " ", null, null))
                .isNull();
    }

    @Test
    void observationsShouldPutEquipmentOnTopAndNotesOnTheNextLine() {
        assertThat(ReportFormatUtils.formatObservations("Metalplan Sla 97 L", " Troca da válvula "))
                .isEqualTo("Metalplan Sla 97 L\nTroca da válvula");
    }

    @Test
    void observationsShouldKeepOnlyWhatIsFilled() {
        assertThat(ReportFormatUtils.formatObservations("Metalplan Sla 97 L", null)).isEqualTo("Metalplan Sla 97 L");
        assertThat(ReportFormatUtils.formatObservations("Metalplan Sla 97 L", " ")).isEqualTo("Metalplan Sla 97 L");
        assertThat(ReportFormatUtils.formatObservations(null, " Troca da válvula ")).isEqualTo("Troca da válvula");
        assertThat(ReportFormatUtils.formatObservations(" ", null)).isNull();
    }

    @Test
    void orNotInformedShouldEscapeTheValueAndFlagEmptyOnesInItalic() {
        assertThat(ReportFormatUtils.orNotInformed(" Rua A & B <1> ")).isEqualTo("Rua A &amp; B &lt;1&gt;");
        assertThat(ReportFormatUtils.orNotInformed(null)).contains("<i>").contains("Não informado");
        assertThat(ReportFormatUtils.orNotInformed("  ")).contains("<i>").contains("Não informado");
    }

    @Test
    void streetAddressShouldJoinStreetNumberAndComplement() {
        assertThat(ReportFormatUtils.formatStreetAddress("Rua Getúlio Vargas", " 105 ", "Galpão 3"))
                .isEqualTo("Rua Getúlio Vargas, 105 — Galpão 3");
        assertThat(ReportFormatUtils.formatStreetAddress("Rua Getúlio Vargas", "105", null))
                .isEqualTo("Rua Getúlio Vargas, 105");
        assertThat(ReportFormatUtils.formatStreetAddress("Rua Getúlio Vargas", null, " "))
                .isEqualTo("Rua Getúlio Vargas");
    }

    @Test
    void streetAddressShouldNotLeaveStraySeparatorsWhenPartsAreMissing() {
        assertThat(ReportFormatUtils.formatStreetAddress(null, "105", null)).isEqualTo("105");
        assertThat(ReportFormatUtils.formatStreetAddress(null, null, "Galpão 3")).isEqualTo("Galpão 3");
        assertThat(ReportFormatUtils.formatStreetAddress(" ", null, null)).isNull();
    }

    private static String capacityOf(ServiceCategory category, String capacity, Integer cylinderCount, Integer btu) {
        return ReportFormatUtils.formatEquipmentDetails(category, null, null, null, capacity, cylinderCount, btu);
    }
}
