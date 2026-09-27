package com.engenhariamaas.wartung.infra.logging;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Acumula as diferenças entre os valores antigos e novos de uma alteração, para que o
 * log registre <em>o que mudou</em>, e não apenas que "algo foi alterado".
 *
 * <p>Sem isso, um log de edição não acrescentaria nada à linha que o
 * {@link RequestLoggingFilter} já produz ("PATCH /api/customers/1062/general -> 200"):
 * saber que o registro foi tocado é bem menos útil do que saber que o vencimento passou
 * de 10/01/2027 para 10/01/2028.
 *
 * <p>Campos sem alteração são ignorados, de modo que uma edição que salva a tela inteira
 * mas muda um único campo gera uma linha curta, com esse campo apenas.
 *
 * <p>Uso:
 * <pre>
 * FieldChanges changes = new FieldChanges()
 *         .compare("razão social", customer.getLegalName(), dto.legalName())
 *         .compare("CNPJ", customer.getCnpj(), dto.cnpj());
 *
 * if (changes.hasChanges()) {
 *     log.info("Empresa '{}' (id={}) alterada: {}", customer.getLegalName(), id, changes);
 * }
 * </pre>
 */
public class FieldChanges {

    /** Evita que um campo de texto longo (ex.: observações) domine a linha de log. */
    private static final int MAX_VALUE_LENGTH = 60;

    private final List<String> changes = new ArrayList<>();

    /**
     * Registra a mudança do campo, caso os valores sejam diferentes.
     *
     * @param label nome do campo como aparecerá no log, em linguagem de negócio
     */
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
