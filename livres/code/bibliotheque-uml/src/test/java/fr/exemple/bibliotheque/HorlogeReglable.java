package fr.exemple.bibliotheque;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Une horloge de test qu'on fait avancer à la main. */
public class HorlogeReglable extends Clock {

    private LocalDate jour;

    public HorlogeReglable(LocalDate jour) {
        this.jour = jour;
    }

    public void avancerDe(int jours) {
        jour = jour.plusDays(jours);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return jour.atStartOfDay().toInstant(ZoneOffset.UTC);
    }
}
