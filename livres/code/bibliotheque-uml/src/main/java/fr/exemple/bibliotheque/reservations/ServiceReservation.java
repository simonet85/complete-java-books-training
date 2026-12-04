package fr.exemple.bibliotheque.reservations;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Projet de synthèse (chapitre 8) : la file d'attente des réservations, premier arrivé, premier servi. */
public class ServiceReservation {

    private final List<Reservation> reservations = new ArrayList<>();

    public Reservation reserver(Membre membre, Livre livre, LocalDate aujourdhui) {
        boolean dejaReserve = reservations.stream().anyMatch(r -> r.membre() == membre
                && r.livre() == livre && r.etat() == EtatReservation.EN_ATTENTE);
        if (dejaReserve) {
            throw new IllegalStateException("ce membre a déjà réservé " + livre.titre());
        }
        Reservation reservation = new Reservation(membre, livre, aujourdhui);
        reservations.add(reservation);
        return reservation;
    }

    /** Appelé quand un exemplaire de ce livre est rendu : prévient la première réservation en attente. */
    public Optional<Reservation> exemplaireRendu(Livre livre, LocalDate aujourdhui) {
        Optional<Reservation> premiere = premiereEnAttente(livre);
        premiere.ifPresent(r -> r.signalerDisponible(aujourdhui));
        return premiere;
    }

    private Optional<Reservation> premiereEnAttente(Livre livre) {
        return reservations.stream()
                .filter(r -> r.livre() == livre && r.etat() == EtatReservation.EN_ATTENTE)
                .findFirst();                       // la liste garde l'ordre d'arrivée
    }
}
