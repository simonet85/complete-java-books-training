package fr.exemple.bibliotheque;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Les règles de prêt de la bibliothèque. */
public class Bibliotheque {

    public static final int DUREE_EMPRUNT_JOURS = 21;
    public static final int EMPRUNTS_MAXIMUM = 3;

    private final Map<String, Livre> livres = new HashMap<>();
    private final Map<String, Adherent> adherents = new HashMap<>();
    private final List<Emprunt> emprunts = new ArrayList<>();

    public void ajouter(Livre livre) {
        livres.put(livre.isbn(), livre);
    }

    public void inscrire(Adherent adherent) {
        adherents.put(adherent.numero(), adherent);
    }

    public Emprunt emprunter(String isbn, String numeroAdherent, LocalDate date) {
        Livre livre = livres.get(isbn);
        if (livre == null) {
            throw new EmpruntImpossibleException("livre inconnu : " + isbn);
        }
        Adherent adherent = adherents.get(numeroAdherent);
        if (adherent == null) {
            throw new EmpruntImpossibleException("adhérent inconnu : " + numeroAdherent);
        }
        if (disponibles(isbn) == 0) {
            throw new EmpruntImpossibleException("plus d'exemplaire disponible : " + livre.titre());
        }
        List<Emprunt> enCours = empruntsEnCours(numeroAdherent);
        if (enCours.size() >= EMPRUNTS_MAXIMUM) {
            throw new EmpruntImpossibleException(adherent.nom() + " a déjà " + EMPRUNTS_MAXIMUM + " emprunts");
        }
        if (aUnRetard(numeroAdherent, date)) {
            throw new EmpruntImpossibleException(adherent.nom() + " a un emprunt en retard");
        }
        Emprunt emprunt = new Emprunt(livre, adherent, date, date.plusDays(DUREE_EMPRUNT_JOURS));
        emprunts.add(emprunt);
        return emprunt;
    }

    public void rendre(String isbn, String numeroAdherent, LocalDate date) {
        Emprunt emprunt = emprunts.stream()
                .filter(e -> !e.estRendu())
                .filter(e -> e.livre().isbn().equals(isbn))
                .filter(e -> e.adherent().numero().equals(numeroAdherent))
                .findFirst()
                .orElseThrow(() -> new EmpruntImpossibleException("aucun emprunt en cours de " + isbn
                        + " par " + numeroAdherent));
        emprunt.rendre(date);
    }

    /** Le nombre d'exemplaires d'un livre qui sont en rayon. */
    public int disponibles(String isbn) {
        Livre livre = livres.get(isbn);
        if (livre == null) {
            return 0;
        }
        long sortis = emprunts.stream()
                .filter(e -> !e.estRendu() && e.livre().isbn().equals(isbn))
                .count();
        return livre.exemplaires() - (int) sortis;
    }

    public List<Emprunt> empruntsEnCours(String numeroAdherent) {
        return emprunts.stream()
                .filter(e -> !e.estRendu() && e.adherent().numero().equals(numeroAdherent))
                .toList();
    }

    /** Un adhérent a un retard s'il garde un livre au-delà de la date prévue, ou s'il l'a rendu en retard. */
    public boolean aUnRetard(String numeroAdherent, LocalDate aujourdhui) {
        return emprunts.stream()
                .filter(e -> e.adherent().numero().equals(numeroAdherent))
                .anyMatch(e -> e.estEnRetard(aujourdhui));
    }

    /** Les emprunts non rendus dont la date de retour est passée. */
    public List<Emprunt> enRetard(LocalDate aujourdhui) {
        return emprunts.stream()
                .filter(e -> !e.estRendu() && e.estEnRetard(aujourdhui))
                .toList();
    }
}
