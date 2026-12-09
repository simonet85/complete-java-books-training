package fr.exemple.bibliotheque.emprunt;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmpruntVue(Long id, String isbn, String membre, LocalDate debut, LocalDate finPrevue,
        LocalDate retour, long joursRetard, BigDecimal penalite) {

    public static EmpruntVue de(Emprunt emprunt, LocalDate reference, BigDecimal penalite) {
        return new EmpruntVue(emprunt.getId(), emprunt.getIsbn(), emprunt.getMembreId(),
                emprunt.getDebut(), emprunt.getFinPrevue(), emprunt.getRetour(),
                emprunt.joursRetard(reference), penalite);
    }
}
