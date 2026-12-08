package fr.exemple.resilience;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;

import java.time.Duration;

/** Les quatre politiques de l'atelier, avec des réglages volontairement courts pour être observables. */
public final class PolitiquesResilience {

    private PolitiquesResilience() {}

    public static Retry reessai(int tentatives, Duration attente) {
        return Retry.of("adherents", RetryConfig.custom()
                .maxAttempts(tentatives)
                .waitDuration(attente)
                .ignoreExceptions(Adherents.IntrouvableException.class)
                .build());
    }

    public static CircuitBreaker disjoncteur() {
        return CircuitBreaker.of("adherents", CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(4)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMillis(800))
                .permittedNumberOfCallsInHalfOpenState(2)
                .build());
    }

    public static Bulkhead cloison(int appelsSimultanes) {
        return Bulkhead.of("adherents", BulkheadConfig.custom()
                .maxConcurrentCalls(appelsSimultanes)
                .maxWaitDuration(Duration.ZERO)
                .build());
    }

    public static TimeLimiter delai(Duration limite) {
        return TimeLimiter.of("adherents", TimeLimiterConfig.custom()
                .timeoutDuration(limite)
                .cancelRunningFuture(true)
                .build());
    }
}
