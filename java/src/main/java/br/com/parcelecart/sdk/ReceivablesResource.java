package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.ReceivableDaily;
import br.com.parcelecart.sdk.model.ReceivableMonthlyItem;
import java.util.Collections;
import java.util.List;

/**
 * Relatórios de recebíveis por dia e por mês.
 *
 * <p>Obtido por {@link ParceleCart#receivables()}. Ano, mês e dia aceitam número (completado com
 * zeros: {@code 9} vira {@code "09"}) ou texto, que vai como está (sem espaços nas pontas e codificado para URL).
 */
public class ReceivablesResource {

    private final ApiClient api;

    ReceivablesResource(ApiClient api) {
        this.api = api;
    }

    /**
     * Recebíveis de um dia ({@code GET /v1/receivable/date/{year}/{month}/{day}}).
     * Exemplo: {@code getDaily(2026, 9, 2)} chama {@code /v1/receivable/date/2026/09/02}.
     *
     * @param year ano (1 a 9999), enviado com 4 dígitos
     * @param month mês (1 a 12), enviado com 2 dígitos
     * @param day dia (1 a 31), enviado com 2 dígitos
     * @return os recebíveis de cartão por bandeira e o total de Pix
     * @throws IllegalArgumentException se algum número estiver fora da faixa
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public ReceivableDaily getDaily(int year, int month, int day) {
        return getDaily(pad(year, 4, 1, 9999, "o ano"), pad(month, 2, 1, 12, "o mês"), pad(day, 2, 1, 31, "o dia"));
    }

    /**
     * Recebíveis de um dia, com ano, mês e dia em texto ({@code AAAA}, {@code MM}, {@code DD}),
     * enviados como estão.
     *
     * @param year ano, por exemplo {@code "2026"}
     * @param month mês, por exemplo {@code "09"}
     * @param day dia, por exemplo {@code "02"}
     * @return os recebíveis de cartão por bandeira e o total de Pix
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public ReceivableDaily getDaily(String year, String month, String day) {
        String path = "/v1/receivable/date/" + ApiClient.pathSegment(year, "o ano") + "/"
                + ApiClient.pathSegment(month, "o mês") + "/" + ApiClient.pathSegment(day, "o dia");
        return api.get(path, Collections.emptyMap(), api.type(ReceivableDaily.class));
    }

    /**
     * Recebíveis do mês, um item por dia ({@code GET /v1/receivable/{year}/{month}}).
     * Exemplo: {@code getMonthly(2026, 9)} chama {@code /v1/receivable/2026/09}.
     *
     * @param year ano (1 a 9999), enviado com 4 dígitos
     * @param month mês (1 a 12), enviado com 2 dígitos
     * @return a lista {@code ReceivableMonthly}, um item por dia
     * @throws IllegalArgumentException se algum número estiver fora da faixa
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public List<ReceivableMonthlyItem> getMonthly(int year, int month) {
        return getMonthly(pad(year, 4, 1, 9999, "o ano"), pad(month, 2, 1, 12, "o mês"));
    }

    /**
     * Recebíveis do mês, com ano e mês em texto ({@code AAAA}, {@code MM}), enviados como estão.
     *
     * @param year ano, por exemplo {@code "2026"}
     * @param month mês, por exemplo {@code "09"}
     * @return a lista {@code ReceivableMonthly}, um item por dia
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public List<ReceivableMonthlyItem> getMonthly(String year, String month) {
        String path = "/v1/receivable/" + ApiClient.pathSegment(year, "o ano") + "/"
                + ApiClient.pathSegment(month, "o mês");
        return api.get(path, Collections.emptyMap(), api.listOf(ReceivableMonthlyItem.class));
    }

    private static String pad(int value, int digits, int min, int max, String name) {
        if (value < min || value > max) {
            throw new IllegalArgumentException("Informe " + name + " entre " + min + " e " + max + ".");
        }
        String text = Integer.toString(value);
        StringBuilder out = new StringBuilder(digits);
        for (int i = text.length(); i < digits; i++) {
            out.append('0');
        }
        return out.append(text).toString();
    }
}
