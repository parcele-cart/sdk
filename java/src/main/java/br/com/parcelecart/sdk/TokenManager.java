package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.exception.AuthenticationException;
import br.com.parcelecart.sdk.exception.ConnectionException;
import br.com.parcelecart.sdk.model.AuthLoginResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

/**
 * Guarda o token em memória e faz login quando precisa.
 *
 * <p>Um login por vez: chamadas simultâneas esperam o mesmo login em andamento (um único
 * {@link CompletableFuture} compartilhado). Se esse login falhar, todas recebem o mesmo erro; a
 * próxima chamada, depois disso, tenta de novo.
 */
final class TokenManager {

    static final Duration DEFAULT_TTL = Duration.ofMinutes(240);
    static final Duration RENEW_BEFORE = Duration.ofSeconds(60);

    private final Supplier<AuthLoginResponse> login;
    private final Clock clock;
    private final ObjectMapper mapper;
    private final Object monitor = new Object();

    private volatile CachedToken current;
    /** Login em andamento, compartilhado por quem chegar enquanto ele não termina. Guardado por {@code monitor}. */
    private CompletableFuture<CachedToken> inFlight;

    TokenManager(Supplier<AuthLoginResponse> login, Clock clock, ObjectMapper mapper) {
        this.login = login;
        this.clock = clock;
        this.mapper = mapper;
    }

    /** Devolve um token válido por pelo menos mais 60 s, fazendo login se for preciso. */
    String validToken() {
        CachedToken token = current;
        if (token != null && token.isFresh(clock)) {
            return token.value;
        }
        return awaitLogin(false).value;
    }

    /** Faz um login novo agora, mesmo que o token atual ainda valha (ou junta-se ao que já está em andamento). */
    AuthLoginResponse forceLogin() {
        return awaitLogin(true).response;
    }

    /** Descarta o token, se ainda for o mesmo que a chamada usou (outra thread pode já ter renovado). */
    void invalidate(String used) {
        synchronized (monitor) {
            CachedToken token = current;
            if (token != null && token.value.equals(used)) {
                current = null;
            }
        }
    }

    /** Momento em que o token atual vence, ou {@code null} sem token. Usado nos testes. */
    Instant currentExpiration() {
        CachedToken token = current;
        return token == null ? null : token.expiresAt;
    }

    private CachedToken awaitLogin(boolean force) {
        CompletableFuture<CachedToken> future;
        boolean owner = false;
        synchronized (monitor) {
            CachedToken token = current;
            if (!force && token != null && token.isFresh(clock)) {
                return token;
            }
            if (inFlight == null) {
                inFlight = new CompletableFuture<>();
                owner = true;
            }
            future = inFlight;
        }
        if (owner) {
            runLogin(future);
        }
        return await(future);
    }

    /** Faz o login na thread de quem chegou primeiro e entrega o resultado a todos. */
    private void runLogin(CompletableFuture<CachedToken> future) {
        CachedToken token = null;
        Throwable failure = null;
        try {
            token = loginOnce();
        } catch (RuntimeException | Error e) {
            failure = e;
        }
        synchronized (monitor) {
            if (token != null) {
                current = token;
            }
            // Libera antes de completar: quem chegar depois de uma falha faz um login novo.
            inFlight = null;
        }
        if (failure == null) {
            future.complete(token);
        } else {
            future.completeExceptionally(failure);
        }
    }

    private CachedToken loginOnce() {
        AuthLoginResponse response = login.get();
        String value = response == null ? null : response.getToken();
        if (value == null || value.trim().isEmpty()) {
            throw new AuthenticationException("ParceleCart não devolveu o token no login", 200);
        }
        Instant expiresAt = Jwt.expiration(value, mapper).orElseGet(() -> clock.instant().plus(DEFAULT_TTL));
        return new CachedToken(value, expiresAt, response);
    }

    /** Espera o login compartilhado; repassa a mesma exceção que o login lançou. */
    private static CachedToken await(CompletableFuture<CachedToken> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConnectionException("Chamada à ParceleCart interrompida", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw new IllegalStateException("Falha inesperada no login", cause);
        }
    }

    /** Token, validade e resposta do login. Sem {@code toString}, para o token nunca ir parar num log. */
    private static final class CachedToken {
        final String value;
        final Instant expiresAt;
        final AuthLoginResponse response;

        CachedToken(String value, Instant expiresAt, AuthLoginResponse response) {
            this.value = value;
            this.expiresAt = expiresAt;
            this.response = response;
        }

        boolean isFresh(Clock clock) {
            return clock.instant().plus(RENEW_BEFORE).isBefore(expiresAt);
        }
    }
}
