package com.engenhariamaas.wartung.domain.serviceType.enums;

/**
 * Classificação do tipo de serviço, separada do nome de exibição (livremente
 * editável pelo admin em {@code ServiceTypesPage}). Determina quais campos de
 * equipamento a inspeção exige — ver {@code InspectionService#requireServiceFields}.
 *
 * Um {@code ServiceType} sem categoria (null) é tratado como genérico: nenhum
 * campo de equipamento é exigido. É o caso de qualquer serviço customizado
 * criado pelo admin além dos 8 catalogados aqui.
 */
public enum ServiceCategory {

    CALDEIRA,
    COMPRESSOR,
    GAS,
    ELEVADOR,
    MANGUEIRA_INCENDIO,
    PMOC,
    TROCA_OLEO,
    CESTO_SUSPENSO;

}
