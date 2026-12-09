package fr.exemple.bibliotheque.api.catalogue;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Component;

@Component
public class Catalogue {

    private final List<Livre> livres = new ArrayList<>();

    public Catalogue() {
        String[] titres = {
                "Les Jardins de l'aube", "Le Dernier Bibliothécaire", "Algorithmes du quotidien",
                "La Mémoire des cartes", "Nuits de papier", "Le Compilateur patient",
                "Rives lointaines", "L'Art de la mesure", "Les Clés du domaine",
                "Horizons partagés", "Le Silence des serveurs", "Contes de la machine"
        };
        String[] auteurs = {
                "Alice Moreau", "Boris Tanguy", "Clara Fontaine", "David Ndiaye", "Emma Rossi"
        };
        String[] genres = {"roman", "essai", "informatique", "poesie", "histoire"};
        int compteur = 1;
        for (int i = 0; i < titres.length; i++) {
            for (int j = 0; j < auteurs.length; j++) {
                String isbn = isbn(compteur);
                livres.add(new Livre(isbn, titres[i], auteurs[j], 2000 + (compteur % 24),
                        genres[(i + j) % genres.length], compteur % 3 != 0));
                compteur++;
            }
        }
    }

    private static String isbn(int numero) {
        String douze = String.format("97820000%04d", numero);
        int somme = 0;
        for (int i = 0; i < 12; i++) {
            int chiffre = douze.charAt(i) - '0';
            somme += (i % 2 == 0) ? chiffre : chiffre * 3;
        }
        int cle = (10 - somme % 10) % 10;
        return douze.substring(0, 3) + "-" + douze.substring(3, 4) + "-"
                + douze.substring(4, 8) + "-" + douze.substring(8, 12) + "-" + cle;
    }

    public List<Livre> tous() {
        return List.copyOf(livres);
    }

    public Optional<Livre> parIsbn(String isbn) {
        return livres.stream().filter(l -> l.isbn().equals(isbn)).findFirst();
    }

    public PageLivre page(String recherche, String genre, int page, int taille) {
        List<Livre> filtres = rechercher(recherche, genre);
        int total = filtres.size();
        int pages = (total + taille - 1) / taille;
        int debut = Math.min(page * taille, total);
        int fin = Math.min(debut + taille, total);
        return new PageLivre(List.copyOf(filtres.subList(debut, fin)), page, taille, total, pages);
    }

    public List<Livre> rechercher(String recherche, String genre) {
        String texte = normaliser(recherche);
        String famille = normaliser(genre);
        return livres.stream()
                .filter(l -> texte.isEmpty()
                        || normaliser(l.titre()).contains(texte)
                        || normaliser(l.auteur()).contains(texte))
                .filter(l -> famille.isEmpty() || normaliser(l.genre()).equals(famille))
                .sorted((a, b) -> a.isbn().compareTo(b.isbn()))
                .toList();
    }

    public synchronized Livre ajouter(Livre livre) {
        if (parIsbn(livre.isbn()).isPresent()) {
            throw new LivreDejaPresentException(livre.isbn());
        }
        livres.add(livre);
        return livre;
    }

    public List<Livre> nouveautes(String genre, int limite) {
        return rechercher("", genre).stream()
                .sorted((a, b) -> Integer.compare(b.annee(), a.annee()))
                .limit(limite)
                .toList();
    }

    private static String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }
        return Normalizer.normalize(valeur.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    public record PageLivre(List<Livre> contenu, int page, int taille, int total, int pages) {
    }
}
