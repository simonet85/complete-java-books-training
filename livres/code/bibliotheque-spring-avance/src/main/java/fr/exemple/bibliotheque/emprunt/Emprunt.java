package fr.exemple.bibliotheque.emprunt;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import fr.exemple.bibliotheque.commun.RegleMetierException;

@Entity
@Table(name = "emprunt")
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String isbn;
    @Column(name = "membre_id")
    private String membreId;
    private LocalDate debut;
    @Column(name = "fin_prevue")
    private LocalDate finPrevue;
    private LocalDate retour;

    protected Emprunt() {
    }

    public static Emprunt ouvrir(String isbn, String membreId, LocalDate debut, int dureeJours) {
        Emprunt emprunt = new Emprunt();
        emprunt.isbn = isbn;
        emprunt.membreId = membreId;
        emprunt.debut = debut;
        emprunt.finPrevue = debut.plusDays(dureeJours);
        return emprunt;
    }

    public void rendre(LocalDate dateRetour) {
        if (retour != null) {
            throw new RegleMetierException("DEJA_RENDU", "L'emprunt " + id + " est déjà rendu");
        }
        if (dateRetour.isBefore(debut)) {
            throw new RegleMetierException("PERIODE_INVALIDE",
                    "Le retour ne peut pas précéder le début de l'emprunt");
        }
        this.retour = dateRetour;
    }

    public long joursRetard(LocalDate reference) {
        LocalDate fin = retour != null ? retour : reference;
        return Math.max(0, ChronoUnit.DAYS.between(finPrevue, fin));
    }

    public boolean enCours() {
        return retour == null;
    }

    public Long getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getMembreId() {
        return membreId;
    }

    public LocalDate getDebut() {
        return debut;
    }

    public LocalDate getFinPrevue() {
        return finPrevue;
    }

    public LocalDate getRetour() {
        return retour;
    }
}
