package fr.exemple.bibliotheque.patterns.avant;

import fr.exemple.bibliotheque.patterns.domaine.CategorieAdherent;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * La version « avant » : un service procédural qui marche pour le scénario nominal,
 * mais répète les mêmes décisions et imprime ses notifications lui-même.
 */
public final class GestionAvant {

    private static final class EmpruntAvant {
        String id;
        String isbn;
        String idMembre;
        LocalDate debut;
        LocalDate echeance;
        LocalDate retour;
        String etat = "EN_COURS";
        double penalite;
    }

    private final Map<String, Livre> livres = new LinkedHashMap<>();
    private final Map<String, Membre> membres = new LinkedHashMap<>();
    private final Map<String, EmpruntAvant> emprunts = new LinkedHashMap<>();
    private int compteur;

    public void ajouter(Livre livre) {
        livres.put(livre.isbn(), livre);
    }

    public void inscrire(Membre membre) {
        membres.put(membre.id(), membre);
    }

    public String emprunter(String isbn, String idMembre, LocalDate date) {
        if (!livres.containsKey(isbn)) {
            throw new IllegalArgumentException("livre inconnu");
        }
        Membre membre = membres.get(idMembre);
        if (membre == null || !membre.actif()) {
            throw new IllegalArgumentException("membre inconnu ou inactif");
        }
        for (EmpruntAvant e : emprunts.values()) {
            if (e.isbn.equals(isbn) && e.etat.equals("EN_COURS")) {
                throw new IllegalStateException("livre déjà emprunté");
            }
        }

        long actifs = emprunts.values().stream()
                .filter(e -> e.idMembre.equals(idMembre) && e.etat.equals("EN_COURS"))
                .count();
        int maximum;
        int duree;
        switch (membre.categorie()) {
            case ADULTE:
                maximum = 3;
                duree = 21;
                break;
            case ETUDIANT:
                maximum = 5;
                duree = 30;
                break;
            case SENIOR:
                maximum = 4;
                duree = 45;
                break;
            default:
                throw new IllegalStateException("catégorie inconnue");
        }
        if (actifs >= maximum) {
            throw new IllegalStateException("limite de " + maximum + " emprunts atteinte");
        }

        EmpruntAvant emprunt = new EmpruntAvant();
        emprunt.id = "E-" + (++compteur);
        emprunt.isbn = isbn;
        emprunt.idMembre = idMembre;
        emprunt.debut = date;
        emprunt.echeance = date.plusDays(duree);
        emprunts.put(emprunt.id, emprunt);
        System.out.println("Notification envoyée à " + membre.nom()
                + " : emprunt de " + livres.get(isbn).titre()
                + " jusqu'au " + emprunt.echeance);
        return emprunt.id;
    }

    public void rendre(String id, LocalDate date) {
        EmpruntAvant emprunt = emprunts.get(id);
        if (emprunt == null) {
            throw new IllegalArgumentException("emprunt inconnu");
        }
        if (emprunt.etat.equals("RENDU")) {
            throw new IllegalStateException("déjà rendu");
        }
        emprunt.retour = date;
        if (date.isAfter(emprunt.echeance)) {
            emprunt.etat = "RENDU_EN_RETARD";
            long jours = ChronoUnit.DAYS.between(emprunt.echeance, date);
            CategorieAdherent categorie = membres.get(emprunt.idMembre).categorie();
            double tarif;
            switch (categorie) {
                case ADULTE:
                    tarif = 0.15;
                    break;
                case ETUDIANT:
                    tarif = 0.10;
                    break;
                case SENIOR:
                    tarif = 0.05;
                    break;
                default:
                    throw new IllegalStateException("catégorie inconnue");
            }
            emprunt.penalite = tarif * jours;
            System.out.println("Notification envoyée à " + membres.get(emprunt.idMembre).nom()
                    + " : retard de " + jours + " jours, pénalité de "
                    + String.format(Locale.ROOT, "%.2f", emprunt.penalite) + " €");
        } else {
            emprunt.etat = "RENDU";
            System.out.println("Notification envoyée à " + membres.get(emprunt.idMembre).nom()
                    + " : retour enregistré");
        }
    }

    public String etat(String id) {
        return emprunts.get(id).etat;
    }

    public double penalite(String id) {
        return emprunts.get(id).penalite;
    }

    public String rapport() {
        StringBuilder texte = new StringBuilder("Rapport : ");
        for (EmpruntAvant e : emprunts.values()) {
            texte.append(e.id).append(' ').append(e.etat);
            if (e.etat.equals("RENDU_EN_RETARD")) {
                texte.append(" (").append(String.format(Locale.ROOT, "%.2f", e.penalite))
                        .append(" €)");
            }
            texte.append(" ; ");
        }
        return texte.toString();
    }
}
