package com.engenhariamaas.wartung.infra.logging;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Acumula as diferenças entre valores antigos e novos para o log registrar <em>o que mudou</em>
 * (ex.: vencimento de 10/01/2027 para 10/01/2028). Campos sem alteração são ignorados.
 */
public class FieldChanges {

    /** Evita que um campo de texto longo (ex.: observações) domine a linha de log. */
    private static final int MAX_VALUE_LENGTH = 60;

    private final List<String> changes = new ArrayList<>();

    public FieldChanges compare(String label, Object oldValue, Object newValue) {
        if (!Objects.equals(oldValue, newValue)) {
            changes.add("%s: %s -> %s".formatted(label, format(oldValue), format(newValue)));
        }
        return this;
    }

    public boolean hasChanges() {
        return !changes.isEmpty();
    }

    @Override
    public String toString() {
        return String.join("; ", changes);
    }

    private static String format(Object value) {
        if (value == null) {
            return "(vazio)";
        }
        String text = value.toString();
        if (text.isBlank()) {
            return "(vazio)";
        }
        return text.length() > MAX_VALUE_LENGTH
                ? text.substring(0, MAX_VALUE_LENGTH) + "..."
                : text;
    }
}
