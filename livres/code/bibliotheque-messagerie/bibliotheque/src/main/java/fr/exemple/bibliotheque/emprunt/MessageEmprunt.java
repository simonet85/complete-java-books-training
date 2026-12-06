package fr.exemple.bibliotheque.emprunt;

import java.time.LocalDate;

/**
 * Le message envoyé dans Kafka : le contrat avec les autres applications.
 * Il est écrit en JSON ; ceux qui le lisent n'ont pas besoin de cette classe.
 *
 * @param type          EMPRUNT, RETOUR ou RETARD
 * @param date          fin prévue (EMPRUNT, RETARD) ou date du retour (RETOUR)
 * @param joursDeRetard 0 pour un emprunt
 */
public record MessageEmprunt(String type, Long idEmprunt, Long idMembre, String isbn, String titre,
                             LocalDate date, long joursDeRetard) {

    static MessageEmprunt de(EmpruntEffectue e) {
        return new MessageEmprunt("EMPRUNT", e.idEmprunt(), e.idMembre(), e.isbn(), e.titre(), e.finPrevue(), 0);
    }

    static MessageEmprunt de(RetourEffectue e) {
        return new MessageEmprunt("RETOUR", e.idEmprunt(), e.idMembre(), e.isbn(), e.titre(), e.retour(),
                e.joursDeRetard());
    }

    static MessageEmprunt de(RetardConstate e) {
        return new MessageEmprunt("RETARD", e.idEmprunt(), e.idMembre(), e.isbn(), e.titre(), e.finPrevue(),
                e.joursDeRetard());
    }
}
