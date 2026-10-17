package com.engenhariamaas.wartung.domain.user.preference;

public final class PreferenceNames {

    private PreferenceNames() {}

    public static final String LANGUAGE = "LANGUAGE";
    /** Valores aceitos pela preferência LANGUAGE. */
    public static final String LANGUAGE_PT_BR = "pt_BR";
    public static final String LANGUAGE_EN_US = "en_US";
    public static final String THEME = "THEME";
    public static final String SHOW_NOTIFICATIONS = "SHOW_NOTIFICATIONS";
    public static final String CHATBOT_ENABLED = "CHATBOT_ENABLED";

    /** Subconfiguração de SHOW_NOTIFICATIONS: só vale com notificações ativadas. */
    public static final String NOTIFICATION_SOUND_ENABLED = "NOTIFICATION_SOUND_ENABLED";
}
