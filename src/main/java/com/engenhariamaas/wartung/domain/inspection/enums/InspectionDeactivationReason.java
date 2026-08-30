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

    /** A empresa deixou de ser cliente — desativação automática em massa. */
    CUSTOMER_INACTIVATED,

    /** Outro motivo. */
    OTHER;

}
