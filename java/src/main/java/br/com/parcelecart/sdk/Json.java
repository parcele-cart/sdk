package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.ApiEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.core.StreamWriteFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.io.IOException;

/** Configuração do Jackson usada pelo SDK. */
final class Json {

    private Json() {
    }

    static ObjectMapper newMapper() {
        SimpleModule module = new SimpleModule("parcelecart-sdk");
        module.addSerializer(ApiEnum.class, new ApiEnumSerializer());
        return JsonMapper.builder()
                // A API pode crescer sem quebrar o SDK.
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                // BigDecimal sai como 15075, nunca como 1.5075E+4.
                .enable(StreamWriteFeature.WRITE_BIGDECIMAL_AS_PLAIN)
                // Mensagens de erro do Jackson não podem trazer trechos do JSON (token, cartão).
                .disable(StreamReadFeature.INCLUDE_SOURCE_IN_LOCATION)
                .defaultPropertyInclusion(JsonInclude.Value.construct(JsonInclude.Include.NON_NULL,
                        JsonInclude.Include.NON_NULL))
                .addModule(module)
                .build();
    }

    /** Valor que não pode ir para a API (por exemplo, {@code UNKNOWN} de um enum). */
    static final class UnsendableValueException extends IllegalArgumentException {
        private static final long serialVersionUID = 1L;

        UnsendableValueException(String message) {
            super(message);
        }
    }

    /** Escreve o texto exato da API e recusa {@code UNKNOWN}, que só existe em respostas. */
    static final class ApiEnumSerializer extends StdSerializer<ApiEnum> {
        private static final long serialVersionUID = 1L;

        ApiEnumSerializer() {
            super(ApiEnum.class);
        }

        @Override
        public void serialize(ApiEnum value, JsonGenerator generator, SerializerProvider provider) throws IOException {
            String text = value.getValue();
            if (text == null) {
                throw new UnsendableValueException("O valor UNKNOWN de " + enumName(value)
                        + " não pode ser enviado à API: use um dos valores conhecidos.");
            }
            generator.writeString(text);
        }

        private static String enumName(ApiEnum value) {
            Class<?> type = value.getClass();
            Class<?> outer = type.getEnclosingClass();
            return outer == null ? type.getSimpleName() : outer.getSimpleName() + "." + type.getSimpleName();
        }
    }
}
