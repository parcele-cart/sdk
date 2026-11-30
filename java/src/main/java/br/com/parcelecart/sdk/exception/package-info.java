/**
 * Erros lançados pelo SDK.
 *
 * <p>Todos estendem {@link br.com.parcelecart.sdk.exception.ParceleCartException}, que é
 * unchecked. Respostas fora da faixa 2xx viram exceção; resultado de negócio que chega numa
 * resposta 2xx (status da cobrança, {@code errors} do Pix) é devolvido no objeto de resposta, não
 * lançado.
 *
 * <p>Nenhum erro carrega o corpo da requisição (dados de cartão), o token ou o
 * {@code clientSecret}. Números que parecem de cartão nas mensagens e no corpo da resposta são
 * mascarados.
 */
package br.com.parcelecart.sdk.exception;
