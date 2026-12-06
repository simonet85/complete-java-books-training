package fr.exemple.bibliotheque.emprunt;

import java.time.LocalDate;

/** Événement publié à chaque retour de livre. */
public record RetourEffectue(Long idEmprunt, String isbn, String titre, Long idMembre,
                             LocalDate retour, long joursDeRetard) {

    static RetourEffectue depuis(Emprunt e) {
        return new RetourEffectue(e.getId(), e.getLivre().getIsbn(), e.getLivre().getTitre(),
                e.getMembre().getId(), e.getRetour(), e.joursDeRetard(e.getRetour()));
    }
}
