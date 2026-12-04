package fr.exemple.bibliotheque.emprunts;

import fr.exemple.bibliotheque.catalogue.Exemplaire;
import fr.exemple.bibliotheque.membres.Membre;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Archétype « moment-intervalle » (rose) : un événement qui a lieu à une date, sur une durée.
 * Seul le retour est enregistré ; « en retard » se calcule à partir de la date du jour.
 */
public class Emprunt {

    private final Exemplaire exemplaire;
    private final Membre membre;
    private final LocalDate debut;
    private LocalDate finPrevue;
    private LocalDate retour;                       // null tant que le livre n'est pas rendu

    public Emprunt(Exemplaire exemplaire, Membre membre, LocalDate debut, int dureeJours) {
        this.exemplaire = exemplaire;
        this.membre = membre;
        this.debut = debut;
        this.finPrevue = debut.plusDays(dureeJours);
    }

    public EtatEmprunt etat(LocalDate aujourdhui) {
        if (retour != null) {
            return EtatEmprunt.RENDU;
        }
        return aujourdhui.isAfter(finPrevue) ? EtatEmprunt.EN_RETARD : EtatEmprunt.EN_COURS;
    }

    public void rendre(LocalDate date) {
        if (retour != null) {
            throw new IllegalStateException("emprunt déjà rendu");
        }
        retour = date;
    }

    public void prolonger(int jours, LocalDate aujourdhui) {
        if (etat(aujourdhui) != EtatEmprunt.EN_COURS) {
            throw new IllegalStateException("seul un emprunt en cours, sans retard, se prolonge");
        }
        finPrevue = finPrevue.plusDays(jours);
    }

    public long joursDeRetard(LocalDate aujourdhui) {
        LocalDate fin = retour != null ? retour : aujourdhui;
        return Math.max(0, ChronoUnit.DAYS.between(finPrevue, fin));
    }

    public Exemplaire exemplaire() {
        return exemplaire;
    }

    public Membre membre() {
        return membre;
    }

    public LocalDate debut() {
        return debut;
    }

    public LocalDate finPrevue() {
        return finPrevue;
    }
}
