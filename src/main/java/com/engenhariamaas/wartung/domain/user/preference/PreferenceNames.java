package com.engenhariamaas.wartung.domain.user.preference;

public final class PreferenceNames {

    private PreferenceNames() {}

    public static final String LANGUAGE = "LANGUAGE";
    public static final String THEME = "THEME";
    public static final String SHOW_NOTIFICATIONS = "SHOW_NOTIFICATIONS";
    public static final String CHATBOT_ENABLED = "CHATBOT_ENABLED";

    /** Subconfiguração de SHOW_NOTIFICATIONS — só faz sentido (e só aparece habilitada
     * na tela) com notificações ativadas; ver NotificationsPage. */
    public static final String NOTIFICATION_SOUND_ENABLED = "NOTIFICATION_SOUND_ENABLED";
}
