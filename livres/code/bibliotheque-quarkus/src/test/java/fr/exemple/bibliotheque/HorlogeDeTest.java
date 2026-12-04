package fr.exemple.bibliotheque;

import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Alternative;
import jakarta.inject.Singleton;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

/**
 * Horloge réglable, uniquement pour les tests.
 * @Alternative + @Priority : partout où l'application demande un Clock, CDI fournit celle-ci
 * à la place de celle de HorlogeProducteur. Le code métier ne change pas d'une ligne.
 */
@Alternative
@Priority(1)
@Singleton
public class HorlogeDeTest extends Clock {

    private final Clock reelle = Clock.systemDefaultZone();
    private volatile Duration decalage = Duration.ZERO;

    public void avancerDe(int jours) {
        decalage = decalage.plusDays(jours);
    }

    public void remettreAZero() {
        decalage = Duration.ZERO;
    }

    @Override
    public Instant instant() {
        return reelle.instant().plus(decalage);
    }

    @Override
    public ZoneId getZone() {
        return reelle.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        throw new UnsupportedOperationException();
    }
}
