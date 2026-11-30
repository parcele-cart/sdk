package br.com.parcelecart.sdk;

import java.time.Duration;

/** Espera entre retentativas. Existe para os testes não dormirem de verdade. */
@FunctionalInterface
interface Sleeper {

    Sleeper REAL = duration -> Thread.sleep(duration.toMillis());

    void sleep(Duration duration) throws InterruptedException;
}
