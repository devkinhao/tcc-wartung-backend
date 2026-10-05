package com.engenhariamaas.wartung.infra.util;

import java.util.Locale;

public final class StringUtils {

    private StringUtils() {
    }

    public static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    /** Caixa alta com {@link Locale#ROOT}, para não depender do locale da máquina. */
    public static String upperOrNull(String value) {
        String normalized = blankToNull(value);
        return normalized == null ? null : normalized.toUpperCase(Locale.ROOT);
    }
}
