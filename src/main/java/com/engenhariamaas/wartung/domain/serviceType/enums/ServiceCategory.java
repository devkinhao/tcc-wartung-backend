package com.engenhariamaas.wartung.domain.serviceType.enums;

public enum ServiceCategory {

    CALDEIRA("L"),
    COMPRESSOR("L"),
    GAS("BOTIJÃO", "BOTIJÕES"),
    ELEVADOR("KG"),
    MANGUEIRA_INCENDIO,
    PMOC("BTUs"),
    TROCA_OLEO,
    CESTO_SUSPENSO;

    private final String capacityUnitSingular;
    private final String capacityUnitPlural;

    ServiceCategory() {
        this(null);
    }

    ServiceCategory(String capacityUnit) {
        this(capacityUnit, capacityUnit);
    }

    ServiceCategory(String capacityUnitSingular, String capacityUnitPlural) {
        this.capacityUnitSingular = capacityUnitSingular;
        this.capacityUnitPlural = capacityUnitPlural;
    }

    /**
     * Unidade da capacidade para a quantidade informada ("1 BOTIJÃO", "3 BOTIJÕES"). Conforme a
     * categoria, a quantidade vem de capacidade, botijões ou BTUs; null nas que não a registram.
     */
    public String getCapacityUnit(String amount) {
        return "1".equals(amount) ? capacityUnitSingular : capacityUnitPlural;
    }

}
