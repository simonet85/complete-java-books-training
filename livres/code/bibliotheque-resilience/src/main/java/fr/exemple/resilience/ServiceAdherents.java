package fr.exemple.resilience;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.core.functions.CheckedSupplier;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.timelimiter.TimeLimiter;

import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Le client décoré : cloisons à l'extérieur, disjoncteur, réessai, puis délai autour de chaque
 * tentative. Une seule politique ne suffit jamais : chacune répond à un mode de panne différent.
 */
public final class ServiceAdherents implements AutoCloseable {

    private final Adherents client;
    private final Bulkhead cloison;
    private final CircuitBreaker disjoncteur;
    private final Retry reessai;
    private final TimeLimiter delai;
    private final ScheduledExecutorService planificateur;

    public ServiceAdherents(Adherents client, Bulkhead cloison, CircuitBreaker disjoncteur,
                            Retry reessai, TimeLimiter delai) {
        this.client = client;
        this.cloison = cloison;
        this.disjoncteur = disjoncteur;
        this.reessai = reessai;
        this.delai = delai;
        this.planificateur = Executors.newSingleThreadScheduledExecutor();
    }

    public static ServiceAdherents standard(Adherents client) {
        return new ServiceAdherents(client,
                PolitiquesResilience.cloison(4),
                PolitiquesResilience.disjoncteur(),
                PolitiquesResilience.reessai(3, java.time.Duration.ofMillis(50)),
                PolitiquesResilience.delai(java.time.Duration.ofMillis(400)));
    }

    public Adherents.Adherent chercher(String id) throws Exception {
        CheckedSupplier<Adherents.Adherent> appel = () -> client.chercher(id);
        Callable<Adherents.Adherent> avecDelai =
                delai.decorateFutureSupplier(() -> planificateur.submit(() -> executer(appel)));
        CheckedSupplier<Adherents.Adherent> protege = () -> avecDelai.call();
        protege = Retry.decorateCheckedSupplier(reessai, protege);
        protege = CircuitBreaker.decorateCheckedSupplier(disjoncteur, protege);
        protege = Bulkhead.decorateCheckedSupplier(cloison, protege);
        try {
            return protege.get();
        } catch (Exception e) {
            throw e;
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
    }

    public CircuitBreaker disjoncteur() {
        return disjoncteur;
    }

    private static <T> T executer(CheckedSupplier<T> appel) throws Exception {
        try {
            return appel.get();
        } catch (Exception e) {
            throw e;
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
    }

    public Bulkhead cloison() {
        return cloison;
    }

    public Retry reessai() {
        return reessai;
    }

    @Override
    public void close() {
        planificateur.shutdownNow();
    }
}
