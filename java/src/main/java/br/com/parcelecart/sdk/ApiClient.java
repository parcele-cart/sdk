package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.exception.AuthenticationException;
import br.com.parcelecart.sdk.exception.BadRequestException;
import br.com.parcelecart.sdk.exception.ConnectionException;
import br.com.parcelecart.sdk.exception.NotFoundException;
import br.com.parcelecart.sdk.exception.ParceleCartException;
import br.com.parcelecart.sdk.model.AuthLoginRequest;
import br.com.parcelecart.sdk.model.AuthLoginResponse;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Faz as chamadas HTTP: monta URL e cabeçalhos, faz login quando precisa, repete {@code GET} em
 * falhas passageiras, refaz o login uma vez em 401 e converte erros em exceções.
 */
final class ApiClient {

    static final String LOGIN_PATH = "/v1/auth/login";

    private static final Set<Integer> RETRYABLE_STATUS = new HashSet<>(Arrays.asList(429, 502, 503, 504));
    private static final long FIRST_RETRY_DELAY_MS = 500;
    private static final long MAX_RETRY_DELAY_MS = 8000;
    private static final int MAX_TEXT_MESSAGE = 500;

    private final HttpClient http;
    private final String baseUrl;
    private final Duration timeout;
    private final int maxRetries;
    private final Sleeper sleeper;
    private final ObjectMapper mapper;
    private final TokenManager tokens;

    ApiClient(String baseUrl, String clientId, String clientSecret, Duration timeout, int maxRetries,
            Sleeper sleeper, Clock clock) {
        this.baseUrl = baseUrl;
        this.timeout = timeout;
        this.maxRetries = maxRetries;
        this.sleeper = sleeper;
        this.mapper = Json.newMapper();
        this.http = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        this.tokens = new TokenManager(
                () -> login(new AuthLoginRequest().clientId(clientId).clientSecret(clientSecret)),
                clock, mapper);
    }

    ObjectMapper mapper() {
        return mapper;
    }

    TokenManager tokens() {
        return tokens;
    }

    JavaType type(Class<?> type) {
        return mapper.getTypeFactory().constructType(type);
    }

    JavaType listOf(Class<?> itemType) {
        return mapper.getTypeFactory().constructCollectionType(List.class, itemType);
    }

    // ------------------------------------------------------------------ chamadas

    /** {@code GET} autenticado; repete em erro de rede, 429, 502, 503 e 504. */
    <T> T get(String path, Map<String, String> query, JavaType responseType) {
        return execute("GET", path, query, null, responseType, true);
    }

    /** {@code POST} autenticado; nunca repetido (exceto o único reenvio depois de um 401). */
    <T> T post(String path, Object body, JavaType responseType) {
        return execute("POST", path, Collections.emptyMap(), body, responseType, true);
    }

    /** {@code POST} sem token (rotas de autenticação). */
    <T> T postWithoutToken(String path, Object body, JavaType responseType) {
        return execute("POST", path, Collections.emptyMap(), body, responseType, false);
    }

    AuthLoginResponse login(AuthLoginRequest request) {
        return postWithoutToken(LOGIN_PATH, request, type(AuthLoginResponse.class));
    }

    private <T> T execute(String method, String path, Map<String, String> query, Object body,
            JavaType responseType, boolean authenticated) {
        byte[] payload = body == null ? null : serialize(body);
        URI uri = buildUri(path, query);
        boolean loggedInAgain = false;
        while (true) {
            String token = authenticated ? tokens.validToken() : null;
            HttpResponse<byte[]> response = send(method, uri, payload, token);
            int status = response.statusCode();
            if (status == 401 && authenticated && !loggedInAgain) {
                // Token recusado: descarta, faz login de novo e repete uma única vez.
                tokens.invalidate(token);
                loggedInAgain = true;
                continue;
            }
            if (status >= 200 && status < 300) {
                return parse(response, responseType);
            }
            throw errorFor(status, response.body());
        }
    }

    private HttpResponse<byte[]> send(String method, URI uri, byte[] payload, String token) {
        boolean retryable = "GET".equals(method);
        int attempt = 0;
        while (true) {
            HttpRequest request = buildRequest(method, uri, payload, token);
            try {
                HttpResponse<byte[]> response = exchange(request);
                if (retryable && attempt < maxRetries && RETRYABLE_STATUS.contains(response.statusCode())) {
                    pause(attempt++);
                    continue;
                }
                return response;
            } catch (IOException e) {
                if (retryable && attempt < maxRetries) {
                    pause(attempt++);
                    continue;
                }
                throw connectionError(e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ConnectionException("Chamada à ParceleCart interrompida", e);
            }
        }
    }

    /**
     * Envia e espera a resposta inteira (conexão, cabeçalhos e corpo) por no máximo {@code timeout}.
     * O {@code HttpRequest.timeout} sozinho só cobre a chegada dos cabeçalhos: um corpo que trava
     * no meio deixaria a chamada presa para sempre.
     */
    private HttpResponse<byte[]> exchange(HttpRequest request) throws IOException, InterruptedException {
        CompletableFuture<HttpResponse<byte[]>> future =
                http.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray());
        try {
            return future.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new HttpTimeoutException("tempo esgotado esperando a resposta completa");
        } catch (InterruptedException e) {
            future.cancel(true);
            throw e;
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            while ((cause instanceof CompletionException || cause instanceof ExecutionException)
                    && cause.getCause() != null) {
                cause = cause.getCause();
            }
            if (cause instanceof IOException) {
                throw (IOException) cause;
            }
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw new IOException(cause);
        }
    }

    private HttpRequest buildRequest(String method, URI uri, byte[] payload, String token) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                .timeout(timeout)
                .header("Accept", "application/json")
                .header("User-Agent", SdkVersion.USER_AGENT);
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        if (payload != null) {
            builder.header("Content-Type", "application/json");
            builder.method(method, HttpRequest.BodyPublishers.ofByteArray(payload));
        } else {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        }
        return builder.build();
    }

    private void pause(int attempt) {
        long base = Math.min(FIRST_RETRY_DELAY_MS << Math.min(attempt, 10), MAX_RETRY_DELAY_MS);
        // Variação aleatória de ±20% para várias instâncias não repetirem ao mesmo tempo.
        double jitter = 0.8 + ThreadLocalRandom.current().nextDouble() * 0.4;
        try {
            sleeper.sleep(Duration.ofMillis(Math.round(base * jitter)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConnectionException("Chamada à ParceleCart interrompida", e);
        }
    }

    // ------------------------------------------------------------------ corpo e erros

    private byte[] serialize(Object body) {
        try {
            return mapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            // UNKNOWN num enum: repassa o erro claro do SDK, antes de qualquer chamada à API.
            for (Throwable cause = e; cause != null; cause = cause.getCause()) {
                if (cause instanceof Json.UnsendableValueException) {
                    throw (Json.UnsendableValueException) cause;
                }
            }
            // Sem a causa: a mensagem do Jackson poderia citar valores do corpo (dados de cartão).
            throw new IllegalArgumentException("Não foi possível converter o corpo da requisição em JSON ("
                    + e.getClass().getSimpleName() + ")");
        }
    }

    private <T> T parse(HttpResponse<byte[]> response, JavaType responseType) {
        byte[] body = response.body();
        if (responseType == null || body == null || isBlank(body)) {
            return null;
        }
        try {
            return mapper.readValue(body, responseType);
        } catch (IOException e) {
            // Sem a causa e sem o corpo: a resposta pode trazer o token (login).
            String detail = e instanceof JsonParseException
                    ? " com um corpo que não é JSON"
                    : " com um corpo em formato inesperado"
                            + (e instanceof JsonMappingException ? " (" + ((JsonMappingException) e).getPathReference() + ")" : "");
            throw new ParceleCartException("ParceleCart respondeu " + response.statusCode() + detail,
                    response.statusCode(), Collections.emptyList(), null, null, null);
        }
    }

    ParceleCartException errorFor(int status, byte[] rawBody) {
        String body = rawBody == null || rawBody.length == 0 ? null : new String(rawBody, StandardCharsets.UTF_8);
        List<String> messages = new ArrayList<>();
        String path = null;
        if (body != null && !body.trim().isEmpty()) {
            JsonNode root = null;
            try {
                root = mapper.readTree(body);
            } catch (IOException | RuntimeException e) {
                // Corpo que não é JSON (página de erro de proxy, por exemplo): vira a mensagem.
                messages.add(shorten(body.trim()));
            }
            if (root != null && root.isObject()) {
                collectMessages(root, messages);
                JsonNode apiPath = root.get("path");
                if (apiPath != null && apiPath.isTextual()) {
                    path = apiPath.asText();
                }
            } else if (root != null && root.isTextual() && !root.asText().trim().isEmpty()) {
                messages.add(shorten(root.asText().trim()));
            }
        }
        switch (status) {
            case 400:
                return new BadRequestException(messages, path, body);
            case 401:
                return new AuthenticationException(messages, path, body);
            case 404:
                return new NotFoundException(messages, path, body);
            default:
                return new ParceleCartException(status, messages, path, body);
        }
    }

    /**
     * Mensagens do envelope de erro, como no SDK Node: {@code message} em lista (mesmo vazia) é
     * usada como veio; {@code message} em texto não vazio vira uma mensagem; só sem nenhum dos dois
     * o campo {@code error} (texto) é usado.
     */
    private static void collectMessages(JsonNode root, List<String> out) {
        JsonNode message = root.get("message");
        if (message != null && message.isArray()) {
            for (JsonNode item : message) {
                if (item.isValueNode() && !item.isNull()) {
                    out.add(item.asText());
                }
            }
            return;
        }
        if (message != null && message.isTextual() && !message.asText().isEmpty()) {
            out.add(message.asText());
            return;
        }
        JsonNode error = root.get("error");
        if (error != null && error.isTextual() && !error.asText().isEmpty()) {
            out.add(error.asText());
        }
    }

    private static String shorten(String text) {
        return text.length() <= MAX_TEXT_MESSAGE ? text : text.substring(0, MAX_TEXT_MESSAGE);
    }

    private ConnectionException connectionError(IOException e) {
        if (e instanceof HttpTimeoutException) {
            String seconds = BigDecimal.valueOf(timeout.toMillis(), 3).stripTrailingZeros().toPlainString();
            return new ConnectionException("Sem resposta da ParceleCart em " + seconds + " s", e);
        }
        String detail = e.getMessage();
        String reason = detail == null || detail.trim().isEmpty() ? e.getClass().getSimpleName() : detail;
        return new ConnectionException("Não foi possível conectar à ParceleCart: " + reason, e);
    }

    private static boolean isBlank(byte[] body) {
        for (byte b : body) {
            if (b != ' ' && b != '\n' && b != '\r' && b != '\t') {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ URL

    private URI buildUri(String path, Map<String, String> query) {
        StringBuilder url = new StringBuilder(baseUrl).append(path);
        String separator = "?";
        for (Map.Entry<String, String> entry : query.entrySet()) {
            String value = entry.getValue();
            if (value == null || value.isEmpty()) {
                continue;
            }
            url.append(separator).append(encode(entry.getKey())).append('=').append(encode(value));
            separator = "&";
        }
        return URI.create(url.toString());
    }

    /**
     * Codifica um parâmetro de caminho (sem espaços nas pontas); recusa vazio, "." e "..".
     *
     * @param description o que é o valor, para a mensagem (ex.: "o id da venda")
     */
    static String pathSegment(String value, String description) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Informe " + description + ".");
        }
        if (".".equals(text) || "..".equals(text)) {
            throw new IllegalArgumentException("Valor inválido para " + description + ".");
        }
        return encode(text);
    }

    /** Codificação de URL com espaço como %20 (não "+"). */
    static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
