package fr.exemple.bibliotheque.cli;

import fr.exemple.bibliotheque.application.Bilan;
import fr.exemple.bibliotheque.application.Emprunt;
import fr.exemple.bibliotheque.application.ServiceEmprunt;
import fr.exemple.bibliotheque.domaine.Catalogue;
import fr.exemple.bibliotheque.domaine.Categorie;
import fr.exemple.bibliotheque.domaine.Isbn;
import fr.exemple.bibliotheque.domaine.Livre;
import fr.exemple.bibliotheque.regles.ReglesPret;
import java.io.PrintStream;
import java.util.Locale;
import org.apache.commons.lang3.StringUtils;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        afficher(System.out);
    }

    public static void afficher(PrintStream sortie) {
        BuildInfo info = new BuildInfo();
        String ligne = StringUtils.repeat("=", 60);
        sortie.println(ligne);
        sortie.println("Bibliotheque " + info.resume());
        sortie.println(ligne);

        Catalogue catalogue = new Catalogue();
        catalogue.ajouter(new Livre(Isbn.depuis("9782070413119"), "Le Petit Prince", Categorie.ROMAN));
        catalogue.ajouter(new Livre(Isbn.depuis("9782070360024"), "L'Etranger", Categorie.ESSAI));
        catalogue.ajouter(new Livre(Isbn.depuis("9782800123456"), "Largo Winch", Categorie.BD));

        sortie.println("Catalogue : " + catalogue.taille() + " livres");
        for (Livre livre : catalogue.tous()) {
            sortie.printf(Locale.ROOT, "  %s | %-18s | %-5s | %2d j%n",
                    livre.isbn(), livre.titre(), livre.categorie(), livre.dureePretJours());
        }

        ServiceEmprunt service = new ServiceEmprunt(catalogue, new ReglesPret());
        service.emprunter(Isbn.depuis("9782070413119"), 26);
        service.emprunter(Isbn.depuis("9782070360024"), 14);
        service.emprunter(Isbn.depuis("9782800123456"), 12);

        sortie.println();
        sortie.println("Emprunts :");
        for (Emprunt emprunt : service.emprunts()) {
            sortie.printf(Locale.ROOT, "  %-18s | retenu %2d j | retard %d j | %.2f EUR%n",
                    emprunt.livre().titre(), emprunt.joursConserves(),
                    emprunt.joursRetard(), emprunt.penalite());
        }

        sortie.println();
        sortie.println("Bilan : " + Bilan.de(service).resume());
    }
}
