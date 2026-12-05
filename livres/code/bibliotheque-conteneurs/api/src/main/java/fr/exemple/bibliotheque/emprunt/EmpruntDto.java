package fr.exemple.bibliotheque.emprunt;

import java.time.LocalDate;

public record EmpruntDto(Long id, String isbn, String titre, Long idMembre,
                         LocalDate debut, LocalDate finPrevue, LocalDate retour) {

    public static EmpruntDto depuis(Emprunt e) {
        return new EmpruntDto(e.getId(), e.getLivre().isbn, e.getLivre().titre, e.getMembre().getId(),
                e.getDebut(), e.getFinPrevue(), e.getRetour());
    }
}
