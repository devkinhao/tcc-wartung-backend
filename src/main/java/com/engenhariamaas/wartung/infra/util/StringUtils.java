package com.engenhariamaas.wartung.infra.util;

import java.util.Locale;

public final class StringUtils {

    private StringUtils() {
    }

    public static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    /**
     * Normaliza texto livre digitado pelo usuário para caixa alta, padronizando o
     * que é gravado no banco (ex: fabricante e modelo de equipamento). Usa
     * {@link Locale#ROOT} para que a conversão não dependa do locale da máquina
     * que roda a aplicação.
     */
    public static String upperOrNull(String value) {
        String normalized = blankToNull(value);
        return normalized == null ? null : normalized.toUpperCase(Locale.ROOT);
    }
}
