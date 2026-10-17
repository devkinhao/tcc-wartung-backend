package com.engenhariamaas.wartung.domain.user.passwordreset;

import com.engenhariamaas.wartung.domain.user.preference.PreferenceNames;

record PasswordResetEmail(String subject, String body) {

    /** Idioma vem da preferência LANGUAGE do usuário; qualquer valor desconhecido cai em pt_BR. */
    static PasswordResetEmail of(String language, String recipientName, String link, long validityMinutes) {
        if (PreferenceNames.LANGUAGE_EN_US.equals(language)) {
            return new PasswordResetEmail(
                    "Password reset - Wartung",
                    "Hello, " + recipientName + "!\n\n"
                            + "We received a request to reset your account password.\n"
                            + "Click the link below to create a new password:\n\n"
                            + link + "\n\n"
                            + "This link expires in " + validityMinutes + " minutes. If you did not request this change, "
                            + "please ignore this email.");
        }
        return new PasswordResetEmail(
                "Redefinição de senha - Wartung",
                "Olá, " + recipientName + "!\n\n"
                        + "Recebemos uma solicitação para redefinir a senha da sua conta.\n"
                        + "Clique no link abaixo para criar uma nova senha:\n\n"
                        + link + "\n\n"
                        + "Esse link expira em " + validityMinutes + " minutos. Se você não solicitou essa alteração, "
                        + "ignore este e-mail.");
    }
}
