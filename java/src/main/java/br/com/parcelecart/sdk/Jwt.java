package br.com.parcelecart.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/** Lê o {@code exp} de um JWT, sem validar a assinatura (só para saber quando renovar). */
final class Jwt {

    private Jwt() {
    }

    static Optional<Instant> expiration(String token, ObjectMapper mapper) {
        if (token == null) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            return Optional.empty();
        }
        try {
            byte[] payload = Base64.getUrlDecoder().decode(parts[1]);
            JsonNode exp = mapper.readTree(payload).get("exp");
            if (exp == null || !exp.isNumber()) {
                return Optional.empty();
            }
            return Optional.of(Instant.ofEpochSecond(exp.asLong()));
        } catch (RuntimeException | java.io.IOException e) {
            return Optional.empty();
        }
    }
}
