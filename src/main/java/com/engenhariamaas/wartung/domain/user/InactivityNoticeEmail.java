package com.engenhariamaas.wartung.domain.user;

import com.engenhariamaas.wartung.domain.user.preference.PreferenceNames;

record InactivityNoticeEmail(String subject, String body) {

    /** Idioma vem da preferência LANGUAGE do usuário; qualquer valor desconhecido cai em pt_BR. */
    static InactivityNoticeEmail of(String language, String recipientName, long daysAway, int alertDays,
                                    long expired, long nearExpiration, long reminders) {
        if (PreferenceNames.LANGUAGE_EN_US.equals(language)) {
            return new InactivityNoticeEmail(
                    "You have pending items - Wartung",
                    "Hello, " + recipientName + "!\n\n"
                            + "It has been " + daysAway + " days since you last used Wartung. Here is what is pending:\n\n"
                            + "- " + expired + " expired inspection(s)\n"
                            + "- " + nearExpiration + " inspection(s) expiring in the next " + alertDays + " days\n"
                            + "- " + reminders + " pending reminder(s)\n\n"
                            + "Open the system to follow up.");
        }
        return new InactivityNoticeEmail(
                "Você tem pendências - Wartung",
                "Olá, " + recipientName + "!\n\n"
                        + "Faz " + daysAway + " dias que você não acessa o Wartung. Veja o que está pendente:\n\n"
                        + "- " + expired + " inspeção(ões) vencida(s)\n"
                        + "- " + nearExpiration + " inspeção(ões) vencendo nos próximos " + alertDays + " dias\n"
                        + "- " + reminders + " lembrete(s) pendente(s)\n\n"
                        + "Acesse o sistema para acompanhar.");
    }
}
