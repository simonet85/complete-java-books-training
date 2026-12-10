package fr.exemple.bibliotheque.patterns.domaine;

import fr.exemple.bibliotheque.patterns.pret.ReglePret;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Le contexte du patron État : il délègue chaque transition à son état courant. */
public final class Emprunt {

    private final String id;
    private final Livre livre;
    private final Membre membre;
    private final LocalDate dateEmprunt;
    private final LocalDate dateRetourPrevue;
    private final ReglePret regle;

    private EtatEmprunt etat = new EtatEnCours();
    private LocalDate dateRetourEffective;
    private BigDecimal penalite = BigDecimal.ZERO.setScale(2);

    public Emprunt(String id, Livre livre, Membre membre, LocalDate dateEmprunt,
                   LocalDate dateRetourPrevue, ReglePret regle) {
        this.id = Objects.requireNonNull(id, "id");
        this.livre = Objects.requireNonNull(livre, "livre");
        this.membre = Objects.requireNonNull(membre, "membre");
        this.dateEmprunt = Objects.requireNonNull(dateEmprunt, "dateEmprunt");
        this.dateRetourPrevue = Objects.requireNonNull(dateRetourPrevue, "dateRetourPrevue");
        this.regle = Objects.requireNonNull(regle, "regle");
        if (dateRetourPrevue.isBefore(dateEmprunt)) {
            throw new IllegalArgumentException("la date de retour précède l'emprunt");
        }
    }

    public String id() {
        return id;
    }

    public Livre livre() {
        return livre;
    }

    public Membre membre() {
        return membre;
    }

    public LocalDate dateEmprunt() {
        return dateEmprunt;
    }

    public LocalDate dateRetourPrevue() {
        return dateRetourPrevue;
    }

    public LocalDate dateRetourEffective() {
        return dateRetourEffective;
    }

    public ReglePret regle() {
        return regle;
    }

    public String etat() {
        return etat.nom();
    }

    public boolean estRendu() {
        return etat.estRendu();
    }

    public boolean estEnRetard(LocalDate date) {
        return etat.estEnRetard(this, date);
    }

    public BigDecimal penalite() {
        return penalite;
    }

    public long joursRetard(LocalDate date) {
        long jours = ChronoUnit.DAYS.between(dateRetourPrevue, date);
        return Math.max(0, jours);
    }

    public void constater(LocalDate date) {
        Objects.requireNonNull(date, "date");
        etat = etat.constater(this, date);
    }

    public void rendre(LocalDate date) {
        Objects.requireNonNull(date, "date");
        etat = etat.rendre(this, date);
    }

    public Instantane instantane() {
        return new Instantane(etat, dateRetourEffective, penalite);
    }

    public void restaurer(Instantane instantane) {
        this.etat = instantane.etat();
        this.dateRetourEffective = instantane.dateRetourEffective();
        this.penalite = instantane.penalite();
    }

    public String resume() {
        StringBuilder texte = new StringBuilder(id).append(" · ").append(livre.titre())
                .append(" · ").append(membre.nom()).append(" · ").append(etat.nom());
        if (dateRetourEffective != null) {
            texte.append(" le ").append(dateRetourEffective);
        }
        if (penalite.signum() > 0) {
            texte.append(" · ").append(penalite).append(" €");
        }
        return texte.toString();
    }

    void enregistrerRetour(LocalDate date) {
        this.dateRetourEffective = date;
    }

    void enregistrerPenalite(BigDecimal montant) {
        this.penalite = montant.setScale(2, RoundingMode.HALF_UP);
    }

    /** Une photographie utilisée par le patron Commande pour annuler un retour. */
    public record Instantane(EtatEmprunt etat, LocalDate dateRetourEffective, BigDecimal penalite) {
    }
}
