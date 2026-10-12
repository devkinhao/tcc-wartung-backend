package com.engenhariamaas.wartung.domain.inspection.enums;

/**
 * Etapa do contato com o cliente para renovar a inspeção.
 *
 * Não há etapa final: renovar ou encerrar já inativa a inspeção, e o valor que
 * fica registra até onde o acompanhamento chegou.
 */
public enum InspectionFollowUpStatus {

    NO_FOLLOW_UP,
    CUSTOMER_NOTIFIED,
    SERVICE_SCHEDULED,
    /** Serviço feito em campo; falta o laudo para registrar a renovação. */
    SERVICE_DONE;

}
