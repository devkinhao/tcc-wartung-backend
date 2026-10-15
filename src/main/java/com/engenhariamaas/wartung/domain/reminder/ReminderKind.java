package com.engenhariamaas.wartung.domain.reminder;

/** Para que serve o lembrete. Os dois últimos são criados pelo acompanhamento da inspeção. */
public enum ReminderKind {
    GENERAL,
    /** Falar com o cliente mais tarde, quando ele deixou a renovação para depois. */
    CONTACT,
    /** O dia combinado para o serviço da inspeção agendada. */
    SERVICE
}
