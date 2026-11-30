package br.com.parcelecart.sdk;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Monta os parâmetros de consulta na ordem da documentação, deixando de fora os vazios. */
final class QueryBuilder {

    private final Map<String, String> values = new LinkedHashMap<>();

    QueryBuilder add(String name, String value) {
        if (value != null && !value.isEmpty()) {
            values.put(name, value);
        }
        return this;
    }

    QueryBuilder add(String name, Integer value) {
        return value == null ? this : add(name, value.toString());
    }

    /** Valor de enum: usa o texto exato da API. {@code UNKNOWN} não pode ser enviado. */
    QueryBuilder add(String name, Enum<?> value, String apiValue) {
        if (value == null) {
            return this;
        }
        if (apiValue == null) {
            throw new IllegalArgumentException(name + ": o valor " + value.name() + " não pode ser enviado à API");
        }
        return add(name, apiValue);
    }

    /** Recusa filtro obrigatório ausente (nulo ou texto em branco), antes de chamar a API. */
    static void require(Object value, String message) {
        if (value == null || (value instanceof String && ((String) value).trim().isEmpty())) {
            throw new IllegalArgumentException(message);
        }
    }

    Map<String, String> build() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }
}
