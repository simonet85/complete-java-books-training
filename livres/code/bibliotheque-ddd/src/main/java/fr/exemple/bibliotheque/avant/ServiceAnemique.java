package fr.exemple.bibliotheque.avant;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Le service du tome 20, avant refactorisation : il porte toutes les règles,
 * connaît ses stockages et accepte des objets incomplets.
 */
public class ServiceAnemique {

    public static final int DUREE = 21;
    public static final int MAX = 3;

    private final Map<String, LivreAnemique> livres = new LinkedHashMap<>();
    private final Map<Long, MembreAnemique> membres = new LinkedHashMap<>();
    private final Map<Long, EmpruntAnemique> emprunts = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public void ajouterLivre(LivreAnemique livre) {
        livres.put(livre.isbn(), livre);
    }

    public void inscrire(MembreAnemique membre) {
        membres.put(membre.id(), membre);
    }

    public EmpruntAnemique emprunter(String isbn, long idMembre, LocalDate date) {
        if (!livres.containsKey(isbn)) {
            throw new IllegalArgumentException("livre inconnu");
        }
        if (!membres.containsKey(idMembre)) {
            throw new IllegalArgumentException("membre inconnu");
        }
        long actifs = emprunts.values().stream()
                .filter(e -> e.isbn().equals(isbn) && e.enCours()).count();
        if (actifs >= livres.get(isbn).exemplaires()) {
            throw new IllegalStateException("aucun exemplaire");
        }
        long chezMembre = emprunts.values().stream()
                .filter(e -> e.membre() == idMembre && e.enCours()).count();
        if (chezMembre >= MAX) {
            throw new IllegalStateException("quota atteint");
        }
        EmpruntAnemique emprunt = new EmpruntAnemique(sequence.incrementAndGet(), isbn, idMembre,
                date, date.plusDays(DUREE), null);
        emprunts.put(emprunt.id(), emprunt);
        return emprunt;
    }

    public EmpruntAnemique rendre(long id, LocalDate date) {
        EmpruntAnemique emprunt = emprunts.get(id);
        if (emprunt == null || !emprunt.enCours()) {
            throw new IllegalStateException("emprunt inconnu ou déjà rendu");
        }
        EmpruntAnemique rendu = new EmpruntAnemique(emprunt.id(), emprunt.isbn(), emprunt.membre(),
                emprunt.debut(), emprunt.finPrevue(), date);
        emprunts.put(id, rendu);
        return rendu;
    }

    public double penalites(long idMembre, LocalDate aujourdhui) {
        return emprunts.values().stream()
                .filter(e -> e.membre() == idMembre)
                .mapToDouble(e -> e.retard(aujourdhui) * 0.50)
                .sum();
    }

    public List<EmpruntAnemique> emprunts() {
        return new ArrayList<>(emprunts.values());
    }
}
