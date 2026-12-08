package fr.exemple.bibliotheque.domaine.emprunt;

import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.commun.EvenementDomaine;
import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import fr.exemple.bibliotheque.domaine.livre.Isbn;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public final class Emprunt {

    private final EmpruntId id;
    private final Isbn isbn;
    private final AdherentId adherent;
    private final int numeroExemplaire;
    private final Periode periode;
    private final LocalDate retour;
    private final List<EvenementDomaine> evenements;

    private Emprunt(EmpruntId id, Isbn isbn, AdherentId adherent, int numeroExemplaire,
                    Periode periode, LocalDate retour, List<EvenementDomaine> evenements) {
        if (numeroExemplaire < 1) {
            throw new RegleMetierException("EXEMPLAIRE_INVALIDE",
                    "numéro d'exemplaire strictement positif attendu : " + numeroExemplaire);
        }
        this.id = id;
        this.isbn = isbn;
        this.adherent = adherent;
        this.numeroExemplaire = numeroExemplaire;
        this.periode = periode;
        this.retour = retour;
        this.evenements = new ArrayList<>(evenements);
    }

    public static Emprunt ouvrir(EmpruntId id, Isbn isbn, AdherentId adherent,
                                 int numeroExemplaire, Periode periode) {
        Emprunt emprunt = new Emprunt(id, isbn, adherent, numeroExemplaire, periode, null, List.of());
        emprunt.evenements.add(new EmpruntOuvert(id, isbn, adherent, numeroExemplaire, periode.debut()));
        return emprunt;
    }

    /** Reconstitue un emprunt depuis la persistance, sans rejouer d'événement. */
    public static Emprunt reconstituer(EmpruntId id, Isbn isbn, AdherentId adherent,
                                      int numeroExemplaire, Periode periode, LocalDate retour) {
        return new Emprunt(id, isbn, adherent, numeroExemplaire, periode, retour, List.of());
    }

    public Emprunt rendre(LocalDate date) {
        if (retour != null) {
            throw new RegleMetierException("DEJA_RENDU", "emprunt déjà rendu : " + id);
        }
        if (date == null || date.isBefore(periode.debut())) {
            throw new RegleMetierException("DATE_RETOUR_INVALIDE",
                    "date de retour invalide : " + date);
        }
        long retard = Math.max(0, ChronoUnit.DAYS.between(periode.finPrevue(), date));
        Emprunt rendu = new Emprunt(id, isbn, adherent, numeroExemplaire, periode, date,
                List.of(new EmpruntRendu(id, isbn, adherent, date, retard)));
        return rendu;
    }

    public long joursDeRetard(LocalDate reference) {
        LocalDate fin = enCours() ? reference : retour;
        return Math.max(0, ChronoUnit.DAYS.between(periode.finPrevue(), fin));
    }

    public boolean enCours() {
        return retour == null;
    }

    public List<EvenementDomaine> evenements() {
        return List.copyOf(evenements);
    }

    public EmpruntId id() {
        return id;
    }

    public Isbn isbn() {
        return isbn;
    }

    public AdherentId adherent() {
        return adherent;
    }

    public int numeroExemplaire() {
        return numeroExemplaire;
    }

    public Periode periode() {
        return periode;
    }

    public LocalDate retour() {
        return retour;
    }
}
