package bibliotheque.service;

import bibliotheque.depot.Depot;
import bibliotheque.domaine.Emprunt;
import bibliotheque.domaine.Livre;
import bibliotheque.domaine.Membre;
import bibliotheque.outils.Calendrier;
import bibliotheque.validation.Validateur;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/** La logique métier de la bibliothèque : tout le livre réuni en une classe. */
public class ServiceEmprunt {

    public static final int DUREE_JOURS = 21;
    public static final int MAX_EMPRUNTS = 3;

    private final Depot<Livre, String> livres = new Depot<>();
    private final Depot<Membre, Long> membres = new Depot<>();
    private final Depot<Emprunt, Long> emprunts = new Depot<>();
    private final AtomicLong sequence = new AtomicLong();
    private final PolitiqueRetard politique;

    public ServiceEmprunt(PolitiqueRetard politique) {
        this.politique = politique;
    }

    public Livre ajouterLivre(Livre livre) {
        verifier(livre);
        return livres.sauver(livre);
    }

    public Membre inscrire(Membre membre) {
        verifier(membre);
        return membres.sauver(membre);
    }

    public Emprunt emprunter(String isbn, long idMembre, LocalDate date) throws EmpruntImpossibleException {
        Livre livre = livres.trouver(isbn).orElseThrow(() -> new LivreIntrouvableException(isbn));
        if (membres.trouver(idMembre).isEmpty()) {
            throw new EmpruntImpossibleException("membre inconnu : " + idMembre);
        }
        if (!estDisponible(isbn)) {
            throw new EmpruntImpossibleException(livre.titre() + " est déjà emprunté");
        }
        if (empruntsEnCours(idMembre).size() >= MAX_EMPRUNTS) {
            throw new EmpruntImpossibleException("limite de " + MAX_EMPRUNTS + " emprunts atteinte");
        }
        Emprunt emprunt = new Emprunt(sequence.incrementAndGet(), isbn, idMembre,
                date, Calendrier.dateRetour(date, DUREE_JOURS), null);
        return emprunts.sauver(emprunt);
    }

    public Emprunt rendre(long idEmprunt, LocalDate date) {
        Emprunt emprunt = emprunts.trouver(idEmprunt)
                .orElseThrow(() -> new IllegalArgumentException("emprunt inconnu : " + idEmprunt));
        if (!emprunt.enCours()) {
            throw new IllegalStateException("emprunt déjà rendu : " + idEmprunt);
        }
        return emprunts.sauver(emprunt.rendu(date));
    }

    public boolean estDisponible(String isbn) {
        return emprunts.filtrer(e -> e.isbn().equals(isbn) && e.enCours()).isEmpty();
    }

    public List<Emprunt> empruntsEnCours(long idMembre) {
        return emprunts.filtrer(e -> e.idMembre() == idMembre && e.enCours());
    }

    public double penalites(long idMembre, LocalDate aujourdhui) {
        return emprunts.filtrer(e -> e.idMembre() == idMembre).stream()
                .mapToDouble(e -> politique.penalite(e.joursDeRetard(aujourdhui)))
                .sum();
    }

    /** Les n titres les plus empruntés, du plus au moins populaire. */
    public List<String> plusEmpruntes(int n) {
        return emprunts.tous().stream()
                .collect(Collectors.groupingBy(Emprunt::isbn, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .map(e -> livres.trouver(e.getKey()).map(Livre::titre).orElse(e.getKey()))
                .toList();
    }

    public Map<String, Long> empruntsParGenre() {
        return emprunts.tous().stream()
                .map(e -> livres.trouver(e.isbn()).map(Livre::genre).orElse("inconnu"))
                .collect(Collectors.groupingBy(g -> g, TreeMap::new, Collectors.counting()));
    }

    private static void verifier(Object objet) {
        List<String> erreurs = Validateur.valider(objet);
        if (!erreurs.isEmpty()) {
            throw new IllegalArgumentException(String.join(", ", erreurs));
        }
    }
}
