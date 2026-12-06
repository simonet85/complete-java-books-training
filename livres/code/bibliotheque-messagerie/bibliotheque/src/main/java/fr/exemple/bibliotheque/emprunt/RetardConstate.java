package fr.exemple.bibliotheque.emprunt;

import java.time.LocalDate;

/** Événement publié pour chaque emprunt en retard, au moment des rappels. */
public record RetardConstate(Long idEmprunt, String isbn, String titre, Long idMembre,
                             LocalDate finPrevue, long joursDeRetard) {

    static RetardConstate depuis(Emprunt e, LocalDate aujourdhui) {
        return new RetardConstate(e.getId(), e.getLivre().getIsbn(), e.getLivre().getTitre(),
                e.getMembre().getId(), e.getFinPrevue(), e.joursDeRetard(aujourdhui));
    }
}
