package fr.exemple.bibliotheque.emprunt;

import fr.exemple.bibliotheque.commun.BibliothequeProprietes;
import java.math.BigDecimal;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Chaque jour de retard coûte bibliotheque.penalite-par-jour. Choisie par défaut. */
@Component
@ConditionalOnProperty(name = "bibliotheque.politique", havingValue = "standard", matchIfMissing = true)
public class PolitiqueStandard implements PolitiqueRetard {

    private final BigDecimal parJour;

    PolitiqueStandard(BibliothequeProprietes proprietes) {
        this.parJour = proprietes.penaliteParJour();
    }

    @Override
    public BigDecimal penalite(long joursDeRetard) {
        return parJour.multiply(BigDecimal.valueOf(joursDeRetard));
    }
}
