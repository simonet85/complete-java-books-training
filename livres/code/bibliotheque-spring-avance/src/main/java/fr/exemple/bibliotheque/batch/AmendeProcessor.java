package fr.exemple.bibliotheque.batch;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import org.springframework.batch.infrastructure.item.ItemProcessor;

@Component
public class AmendeProcessor implements ItemProcessor<EmpruntRetard, Amende> {

    private final AmendeRepository amendes;
    private final Clock horloge;
    private final BigDecimal penaliteParJour;
    private LocalDate reference;

    public AmendeProcessor(AmendeRepository amendes, Clock horloge,
            @Value("${bibliotheque.penalite-par-jour}") BigDecimal penaliteParJour) {
        this.amendes = amendes;
        this.horloge = horloge;
        this.penaliteParJour = penaliteParJour;
    }

    public void setReference(LocalDate reference) {
        this.reference = reference;
    }

    @Override
    public Amende process(EmpruntRetard emprunt) {
        if (amendes.existsByEmpruntId(emprunt.id())) {
            return null;
        }
        LocalDate date = reference != null ? reference : LocalDate.now(horloge);
        long jours = ChronoUnit.DAYS.between(emprunt.finPrevue(), date);
        BigDecimal montant = penaliteParJour.multiply(BigDecimal.valueOf(jours));
        return new Amende(emprunt.id(), emprunt.isbn(), emprunt.membreId(), jours, montant,
                LocalDateTime.now(horloge));
    }
}
