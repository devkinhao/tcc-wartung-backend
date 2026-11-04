package com.engenhariamaas.wartung.domain.config;

import java.util.Set;

public final class ConfigNames {

    private ConfigNames() {}

    public static final String EXPIRATION_ALERT_DAYS = "EXPIRATION_ALERT_DAYS";
    public static final String MAX_FILE_SIZE_MB = "MAX_FILE_SIZE_MB";
    public static final String ALLOWED_FILE_EXTENSIONS = "ALLOWED_FILE_EXTENSIONS";
    public static final String REMINDER_DELETE_AFTER_DAYS = "REMINDER_DELETE_AFTER_DAYS";
    public static final String REMINDER_ALERT_DAYS = "REMINDER_ALERT_DAYS";
    public static final String SUPPORT_EMAIL = "SUPPORT_EMAIL";

    public static final String MAIL_HOST = "MAIL_HOST";
    public static final String MAIL_PORT = "MAIL_PORT";
    public static final String MAIL_USERNAME = "MAIL_USERNAME";
    public static final String MAIL_PASSWORD = "MAIL_PASSWORD";
    public static final String MAIL_FROM = "MAIL_FROM";
    public static final String MAIL_SEND_COPY_TO_SENDER = "MAIL_SEND_COPY_TO_SENDER";

    public static final Set<String> EMAIL_CONFIG_NAMES = Set.of(
            MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD, MAIL_FROM, MAIL_SEND_COPY_TO_SENDER
    );
}
