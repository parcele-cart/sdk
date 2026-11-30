package br.com.parcelecart.sdk.exception;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mascara números de cartão (13 a 19 dígitos que passam no algoritmo de Luhn, com ou sem espaços
 * e hífens) em textos que vão parar em exceções. Defesa extra: o SDK nunca coloca o corpo da
 * requisição no erro, mas a API poderia ecoar o número numa mensagem.
 */
final class CardNumberMask {

    private static final Pattern CANDIDATE = Pattern.compile("(?<![0-9])[0-9](?:[ -]?[0-9]){12,18}(?![0-9])");

    private CardNumberMask() {
    }

    static String mask(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Matcher matcher = CANDIDATE.matcher(text);
        StringBuffer out = null;
        while (matcher.find()) {
            String digits = matcher.group().replaceAll("[^0-9]", "");
            if (digits.length() < 13 || digits.length() > 19 || !passesLuhn(digits)) {
                continue;
            }
            if (out == null) {
                out = new StringBuffer(text.length());
            }
            String masked = "****" + digits.substring(digits.length() - 4);
            matcher.appendReplacement(out, Matcher.quoteReplacement(masked));
        }
        if (out == null) {
            return text;
        }
        matcher.appendTail(out);
        return out.toString();
    }

    static List<String> mask(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<>(texts.size());
        for (String text : texts) {
            out.add(mask(text));
        }
        return Collections.unmodifiableList(out);
    }

    private static boolean passesLuhn(String digits) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubleIt) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }
}
