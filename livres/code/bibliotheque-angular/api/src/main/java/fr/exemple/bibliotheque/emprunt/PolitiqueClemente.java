package fr.exemple.bibliotheque.emprunt;

import fr.exemple.bibliotheque.commun.BibliothequeProprietes;
import java.math.BigDecimal;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Les trois premiers jours de retard sont offerts. Choisie par bibliotheque.politique=clemente. */
@Component
@ConditionalOnProperty(name = "bibliotheque.politique", havingValue = "clemente")
public class PolitiqueClemente implements PolitiqueRetard {

    static final int JOURS_OFFERTS = 3;

    private final BigDecimal parJour;

    PolitiqueClemente(BibliothequeProprietes proprietes) {
        this.parJour = proprietes.penaliteParJour();
    }

    @Override
    public BigDecimal penalite(long joursDeRetard) {
        return parJour.multiply(BigDecimal.valueOf(Math.max(0, joursDeRetard - JOURS_OFFERTS)));
    }
}
