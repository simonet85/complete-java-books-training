package fr.exemple.resilience;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Un bus de test : ce qui est publié reste disponible pour les démonstrations et les tests. */
public final class BusEnMemoire implements BusEvenements {

    private final BlockingQueue<Evenement> file = new LinkedBlockingQueue<>();
    private final List<Evenement> publies = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void publier(Evenement evenement) {
        publies.add(evenement);
        file.add(evenement);
    }

    @Override
    public List<Evenement> recevoir(int maximum, Duration attente) throws InterruptedException {
        List<Evenement> lot = new ArrayList<>();
        long limite = System.nanoTime() + attente.toNanos();
        while (lot.size() < maximum) {
            long restant = limite - System.nanoTime();
            if (restant <= 0) {
                break;
            }
            Evenement e = file.poll(restant, TimeUnit.NANOSECONDS);
            if (e == null) {
                break;
            }
            lot.add(e);
        }
        return lot;
    }

    public List<Evenement> publies() {
        synchronized (publies) {
            return List.copyOf(publies);
        }
    }

    @Override
    public void close() {}
}
