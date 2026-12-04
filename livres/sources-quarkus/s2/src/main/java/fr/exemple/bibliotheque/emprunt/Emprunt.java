package fr.exemple.bibliotheque.emprunt;

import fr.exemple.bibliotheque.livre.Livre;
import fr.exemple.bibliotheque.membre.Membre;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "emprunt")
public class Emprunt {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(optional = false)          // plusieurs emprunts pour un même livre
    private Livre livre;

    @ManyToOne(optional = false)          // plusieurs emprunts pour un même membre
    private Membre membre;

    private LocalDate debut;
    private LocalDate finPrevue;
    private LocalDate retour;             // null tant que le livre n'est pas rendu

    protected Emprunt() { }

    public Emprunt(Livre livre, Membre membre, LocalDate debut, int dureeJours) {
        this.livre = livre;
        this.membre = membre;
        this.debut = debut;
        this.finPrevue = debut.plusDays(dureeJours);
    }

    public boolean enCours() {
        return retour == null;
    }

    public long joursDeRetard(LocalDate aujourdhui) {
        LocalDate reference = enCours() ? aujourdhui : retour;
        return Math.max(0, ChronoUnit.DAYS.between(finPrevue, reference));
    }

    public boolean dejaProlonge(int dureeNormale) {
        return finPrevue.isAfter(debut.plusDays(dureeNormale));
    }

    public void prolonger(int jours) {
        this.finPrevue = finPrevue.plusDays(jours);
    }

    public void rendre(LocalDate date) {
        this.retour = date;
    }

    public Long getId() { return id; }
    public Livre getLivre() { return livre; }
    public Membre getMembre() { return membre; }
    public LocalDate getDebut() { return debut; }
    public LocalDate getFinPrevue() { return finPrevue; }
    public LocalDate getRetour() { return retour; }
}
