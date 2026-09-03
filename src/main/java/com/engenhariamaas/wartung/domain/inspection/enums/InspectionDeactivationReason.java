package com.engenhariamaas.wartung.domain.inspection.enums;

/**
 * Motivo pelo qual uma inspeção foi encerrada sem renovação. Registrado para
 * rastreabilidade — permite, por exemplo, um relatório de perdas de contrato.
 */
public enum InspectionDeactivationReason {

    /** O cliente optou por não renovar a inspeção. */
    CLIENT_DECLINED,

    /** O equipamento foi retirado de operação. */
    EQUIPMENT_DECOMMISSIONED,

    /**
     * A empresa deixou de ser cliente. Desmarca {@code LOG_CLIENTE} e desativa
     * em massa as demais inspeções da empresa; {@code LOG_ATIVO} é preservado.
     */
    CUSTOMER_INACTIVATED,

    /**
     * A empresa encerrou as atividades. Soft delete: desmarca {@code LOG_CLIENTE}
     * e {@code LOG_ATIVO} e desativa em massa as demais inspeções da empresa.
     */
    COMPANY_CLOSED,

    /** Outro motivo. */
    OTHER;

}
