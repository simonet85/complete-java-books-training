package fr.exemple.bibliotheque.emprunt;

import java.time.LocalDate;

/** Événement publié dans l'application à chaque emprunt réussi : un simple record. */
public record EmpruntEffectue(Long idEmprunt, String isbn, String titre, Long idMembre, LocalDate finPrevue) {

    static EmpruntEffectue depuis(Emprunt e) {
        return new EmpruntEffectue(e.getId(), e.getLivre().getIsbn(), e.getLivre().getTitre(),
                e.getMembre().getId(), e.getFinPrevue());
    }
}
