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

    private static String capacityOf(ServiceCategory category, String capacity, Integer cylinderCount, Integer btu) {
        return ReportFormatUtils.formatEquipmentDetails(category, null, null, null, capacity, cylinderCount, btu);
    }
}
