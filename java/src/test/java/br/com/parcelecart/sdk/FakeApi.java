package br.com.parcelecart.sdk;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * API falsa sobre o {@link HttpServer} do JDK, numa porta livre de 127.0.0.1. Cada rota responde
 * com a lista configurada, na ordem (a última se repete), e toda requisição fica registrada.
 */
final class FakeApi implements AutoCloseable {

    static final String LOGIN = "POST /v1/auth/login";

    /** Como responder a uma requisição. */
    @FunctionalInterface
    interface Responder {
        void respond(HttpExchange exchange) throws IOException;
    }

    /** Requisição recebida. */
    static final class Recorded {
        final String method;
        final String rawPath;
        final String rawQuery;
        final String decodedQuery;
        final Map<String, List<String>> headers;
        final String body;

        Recorded(String method, String rawPath, String rawQuery, String decodedQuery,
                Map<String, List<String>> headers, String body) {
            this.method = method;
            this.rawPath = rawPath;
            this.rawQuery = rawQuery;
            this.decodedQuery = decodedQuery;
            this.headers = headers;
            this.body = body;
        }

        String header(String name) {
            List<String> values = headers.get(name.toLowerCase(Locale.ROOT));
            return values == null || values.isEmpty() ? null : values.get(0);
        }

        String route() {
            return method + " " + rawPath;
        }
    }

    private final HttpServer server;
    private final ExecutorService executor;
    private final Map<String, Deque<Responder>> routes = new HashMap<>();
    private final List<Recorded> requests = Collections.synchronizedList(new ArrayList<>());

    FakeApi() {
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        executor = Executors.newCachedThreadPool();
        server.setExecutor(executor);
        server.createContext("/", this::handle);
        server.start();
    }

    String baseUrl() {
        return "http://" + server.getAddress().getAddress().getHostAddress() + ":" + server.getAddress().getPort();
    }

    /** Configura a rota ({@code "GET /v1/sale/1"}); as respostas saem na ordem e a última se repete. */
    FakeApi on(String route, Responder... responders) {
        synchronized (routes) {
            routes.put(route, new ArrayDeque<>(List.of(responders)));
        }
        return this;
    }

    /** Login que devolve o token do fixture {@code auth-login.json}. */
    FakeApi withLogin() {
        return on(LOGIN, fixture(200, "auth-login"));
    }

    List<Recorded> requests() {
        synchronized (requests) {
            return new ArrayList<>(requests);
        }
    }

    List<Recorded> requests(String route) {
        return requests().stream().filter(r -> r.route().equals(route)).collect(Collectors.toList());
    }

    int count(String route) {
        return requests(route).size();
    }

    @Override
    public void close() {
        server.stop(0);
        executor.shutdownNow();
    }

    private void handle(HttpExchange exchange) throws IOException {
        byte[] body;
        try (InputStream in = exchange.getRequestBody()) {
            body = in.readAllBytes();
        }
        Map<String, List<String>> headers = new HashMap<>();
        exchange.getRequestHeaders().forEach((k, v) -> headers.put(k.toLowerCase(Locale.ROOT), v));
        Recorded recorded = new Recorded(exchange.getRequestMethod(), exchange.getRequestURI().getRawPath(),
                exchange.getRequestURI().getRawQuery(), exchange.getRequestURI().getQuery(), headers,
                new String(body, StandardCharsets.UTF_8));
        requests.add(recorded);

        Responder responder;
        synchronized (routes) {
            Deque<Responder> queue = routes.get(recorded.route());
            if (queue == null || queue.isEmpty()) {
                responder = json(418, "{\"message\":[\"rota não configurada no teste: " + recorded.route() + "\"]}");
            } else {
                responder = queue.size() > 1 ? queue.removeFirst() : queue.peekFirst();
            }
        }
        try {
            responder.respond(exchange);
        } catch (IOException e) {
            // O cliente desistiu (tempo esgotado): nada a fazer.
        } finally {
            exchange.close();
        }
    }

    // ------------------------------------------------------------------ respostas

    static Responder json(int status, String body) {
        return exchange -> {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
            if (bytes.length > 0) {
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            }
        };
    }

    static Responder text(int status, String body) {
        return exchange -> {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        };
    }

    static Responder empty(int status) {
        return exchange -> exchange.sendResponseHeaders(status, -1);
    }

    static Responder fixture(int status, String name) {
        return json(status, fixtureText(name));
    }

    /** Fecha a conexão sem responder (simula rede fora). */
    static Responder drop() {
        return exchange -> {
            exchange.getResponseHeaders().set("Connection", "close");
            exchange.close();
        };
    }

    /**
     * Manda status e cabeçalhos com {@code Content-Length} de {@code declaredLength}, só um pedaço
     * do corpo, e para (simula conexão que trava no meio da resposta).
     */
    static Responder stallMidBody(int declaredLength, String partial, Duration stall) {
        return exchange -> {
            byte[] bytes = partial.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, declaredLength);
            OutputStream out = exchange.getResponseBody();
            out.write(bytes);
            out.flush();
            try {
                Thread.sleep(stall.toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
    }

    /** Espera antes de responder (simula API lenta). */
    static Responder delayed(Duration delay, Responder then) {
        return exchange -> {
            try {
                Thread.sleep(delay.toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            then.respond(exchange);
        };
    }

    // ------------------------------------------------------------------ fixtures e JWT

    static String fixtureText(String name) {
        Path dir = Paths.get(System.getProperty("parcelecart.fixtures.dir", "../fixtures"));
        try {
            return Files.readString(dir.resolve(name + ".json"), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** JWT falso com {@code exp} em segundos (a assinatura não é conferida pelo SDK). */
    static String jwt(String sub, long expSeconds) {
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String header = encoder.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = encoder.encodeToString(
                ("{\"sub\":\"" + sub + "\",\"exp\":" + expSeconds + "}").getBytes(StandardCharsets.UTF_8));
        return header + "." + payload + ".assinatura-falsa";
    }
}
