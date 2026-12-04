package fr.exemple.bibliotheque.emprunts;

import fr.exemple.bibliotheque.catalogue.Exemplaire;
import fr.exemple.bibliotheque.membres.Membre;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "emprunt")
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exemplaire_id")
    private Exemplaire exemplaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membre_id")
    private Membre membre;

    @Column(nullable = false)
    private LocalDate debut;

    @Column(name = "fin_prevue", nullable = false)
    private LocalDate finPrevue;

    private LocalDate retour;

    protected Emprunt() {
        // exigé par JPA
    }

    public Emprunt(Exemplaire exemplaire, Membre membre, LocalDate debut, int dureeJours) {
        this.exemplaire = exemplaire;
        this.membre = membre;
        this.debut = debut;
        this.finPrevue = debut.plusDays(dureeJours);
    }

    /** L'état n'est pas stocké : il se calcule (tome UML, chapitre 5 ; tome SQL, chapitre 7). */
    public EtatEmprunt etat(LocalDate aujourdhui) {
        if (retour != null) {
            return EtatEmprunt.RENDU;
        }
        return aujourdhui.isAfter(finPrevue) ? EtatEmprunt.EN_RETARD : EtatEmprunt.EN_COURS;
    }

    public long joursDeRetard(LocalDate aujourdhui) {
        LocalDate fin = retour != null ? retour : aujourdhui;
        return Math.max(0, ChronoUnit.DAYS.between(finPrevue, fin));
    }

    public void rendre(LocalDate date) {
        if (retour != null) {
            throw new EmpruntImpossibleException("l'emprunt n° " + id + " est déjà rendu");
        }
        this.retour = date;
    }

    public Long id() { return id; }
    public Exemplaire exemplaire() { return exemplaire; }
    public Membre membre() { return membre; }
    public LocalDate debut() { return debut; }
    public LocalDate finPrevue() { return finPrevue; }
    public LocalDate retour() { return retour; }
}
