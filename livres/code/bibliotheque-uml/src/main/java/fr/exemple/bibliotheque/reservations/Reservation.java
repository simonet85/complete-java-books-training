package fr.exemple.bibliotheque.reservations;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import java.time.LocalDate;

/**
 * Projet de synthèse (chapitre 8) : un moment-intervalle dont l'état est enregistré.
 * Chaque méthode est une transition du diagramme d'états ; une transition absente du
 * diagramme lève IllegalStateException.
 */
public class Reservation {

    static final int JOURS_POUR_VENIR = 7;

    private final Membre membre;
    private final Livre livre;                     // on réserve un livre, pas un exemplaire précis
    private final LocalDate date;
    private EtatReservation etat = EtatReservation.EN_ATTENTE;
    private LocalDate limiteRetrait;

    public Reservation(Membre membre, Livre livre, LocalDate date) {
        this.membre = membre;
        this.livre = livre;
        this.date = date;
    }

    /** Un exemplaire vient d'être rendu : le membre a 7 jours pour venir le chercher. */
    public void signalerDisponible(LocalDate aujourdhui) {
        exiger(EtatReservation.EN_ATTENTE, "signaler disponible");
        etat = EtatReservation.DISPONIBLE;
        limiteRetrait = aujourdhui.plusDays(JOURS_POUR_VENIR);
    }

    public void honorer(LocalDate aujourdhui) {
        exiger(EtatReservation.DISPONIBLE, "honorer");
        if (aujourdhui.isAfter(limiteRetrait)) {
            etat = EtatReservation.EXPIREE;
            throw new IllegalStateException("réservation expirée le " + limiteRetrait);
        }
        etat = EtatReservation.HONOREE;
    }

    public void annuler() {
        if (etat != EtatReservation.EN_ATTENTE && etat != EtatReservation.DISPONIBLE) {
            throw new IllegalStateException("impossible d'annuler une réservation " + etat);
        }
        etat = EtatReservation.ANNULEE;
    }

    private void exiger(EtatReservation attendu, String action) {
        if (etat != attendu) {
            throw new IllegalStateException("impossible de " + action + " une réservation " + etat);
        }
    }

    public EtatReservation etat() {
        return etat;
    }

    public Membre membre() {
        return membre;
    }

    public Livre livre() {
        return livre;
    }

    public LocalDate date() {
        return date;
    }

    public LocalDate limiteRetrait() {
        return limiteRetrait;
    }
}
