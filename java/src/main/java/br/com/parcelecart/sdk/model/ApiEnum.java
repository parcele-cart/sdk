// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

/**
 * Implementada por todos os enums da API. Cada valor guarda o texto exato da API; o valor
 * {@code UNKNOWN} representa um texto que esta versão do SDK ainda não conhece.
 *
 * <p>{@code UNKNOWN} só aparece em respostas. O SDK recusa enviá-lo numa requisição
 * ({@link IllegalArgumentException} antes de chamar a API). Com um {@code ObjectMapper} próprio,
 * ele é escrito como {@code null}, para que repassar uma resposta não quebre.
 */
public interface ApiEnum {

    /**
     * Devolve o texto exato usado pela API.
     *
     * @return o valor na API, ou {@code null} para {@code UNKNOWN}
     */
    String getValue();
}
