package fr.exemple.bibliotheque.regles;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Bareme de penalite : 0,15 EUR par jour de retard, plafonne a 15 EUR. */
public final class ReglesPret {

    public static final BigDecimal TARIF_JOUR = new BigDecimal("0.15");
    public static final BigDecimal PLAFOND = new BigDecimal("15.00");

    public BigDecimal penalite(int joursRetard) {
        if (joursRetard < 0) {
            throw new IllegalArgumentException("jours de retard negatifs : " + joursRetard);
        }
        return TARIF_JOUR.multiply(BigDecimal.valueOf(joursRetard))
                .min(PLAFOND)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
