package fr.exemple.bibliotheque;

import fr.exemple.bibliotheque.adaptateurs.http.ServeurHttpBibliotheque;
import fr.exemple.bibliotheque.adaptateurs.jdbc.ConnexionH2;
import fr.exemple.bibliotheque.adaptateurs.memoire.BusEvenementsConsole;
import fr.exemple.bibliotheque.adaptateurs.memoire.HorlogeReglable;
import fr.exemple.bibliotheque.application.port.entree.EmprunterLivre;
import fr.exemple.bibliotheque.application.port.entree.InscrireAdherent;
import fr.exemple.bibliotheque.application.port.entree.RendreLivre;
import fr.exemple.bibliotheque.application.resultat.EmpruntVue;
import fr.exemple.bibliotheque.configuration.Assemblage;
import fr.exemple.bibliotheque.configuration.Bibliotheque;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.adherent.Formule;
import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import fr.exemple.bibliotheque.domaine.emprunt.Emprunt;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;
import fr.exemple.bibliotheque.domaine.emprunt.Periode;
import fr.exemple.bibliotheque.domaine.livre.Isbn;
import fr.exemple.bibliotheque.domaine.livre.Livre;
import fr.exemple.bibliotheque.domaine.service.PolitiquePret;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Adaptateur primaire en ligne de commande : chaque commande est un scénario réel. */
public final class Demo {

    private static final LocalDate JOUR = LocalDate.of(2026, 12, 7);
    private static final LocalDate RETOUR = LocalDate.of(2026, 12, 29);
    private static final Path BASE_JDBC = Path.of("donnees", "bibliotheque");
    private static final Path BASE_HTTP = Path.of("donnees", "http");

    public static void main(String[] args) {
        String commande = args.length == 0 ? "aide" : args[0];
        try {
            switch (commande) {
                case "aide" -> aide();
                case "isbn" -> isbn(args);
                case "domaine" -> domaine();
                case "memoire", "scenario" -> scenarioMemoire();
                case "jdbc", "scenario-jdbc" -> scenarioJdbc();
                case "etat-jdbc" -> etatJdbc();
                case "http" -> http(args);
                case "campagne" -> campagne();
                default -> {
                    System.out.println("commande inconnue : " + commande);
                    aide();
                }
            }
        } catch (RegleMetierException e) {
            System.out.println("REFUS " + e.code() + " — " + e.getMessage());
            System.exit(2);
        } catch (Exception e) {
            System.out.println("ERREUR — " + e.getMessage());
            System.exit(1);
        }
    }

    private static void aide() {
        System.out.println("""
                Commandes de l'atelier DDD :
                  isbn VALEUR        normalise et valide un ISBN
                  domaine            value objects, agrégat et événements, sans base
                  memoire            scénario complet avec les adaptateurs en mémoire
                  jdbc               même scénario sur une base H2 (donnees/bibliotheque)
                  etat-jdbc          contenu des tables H2 écrites par jdbc
                  http [PORT]        serveur JSON (8096 par défaut)
                  campagne           vérification courte de bout en bout
                """);
    }

    private static void isbn(String[] args) {
        if (args.length < 2) {
            System.out.println("usage : isbn VALEUR");
            return;
        }
        Isbn isbn = new Isbn(args[1]);
        System.out.println("saisie     : " + args[1]);
        System.out.println("normalisé  : " + isbn);
        System.out.println("longueur   : " + isbn.valeur().length());
    }

    private static void domaine() {
        Isbn isbn = new Isbn("2-1234-5678-9");
        System.out.println("ISBN normalisé : " + isbn);
        try {
            new Isbn("123");
        } catch (RegleMetierException e) {
            System.out.println("refus " + e.code() + " : " + e.getMessage());
        }
        Periode periode = new PolitiquePret().periodeDe(JOUR);
        System.out.println("période : " + periode.debut() + " → " + periode.finPrevue());
        Emprunt emprunt = Emprunt.ouvrir(EmpruntId.de(1), isbn, AdherentId.de("A-001"), 1, periode);
        emprunt.evenements().forEach(e -> System.out.println("événement : " + e.resume()));
        Emprunt rendu = emprunt.rendre(RETOUR);
        rendu.evenements().forEach(e -> System.out.println("événement : " + e.resume()));
        long retard = rendu.joursDeRetard(RETOUR);
        System.out.printf(Locale.FRANCE, "retard : %d jour(s) ; pénalité standard : %.2f €%n",
                retard, new PolitiquePret().penalite(Formule.STANDARD, retard));
        System.out.printf(Locale.FRANCE, "pénalité étudiante plafonnée : %.2f €%n",
                new PolitiquePret().penalite(Formule.ETUDIANT, 40));
    }

    private static void scenarioMemoire() {
        HorlogeReglable horloge = new HorlogeReglable(JOUR);
        try (Bibliotheque b = Assemblage.memoire(horloge, new BusEvenementsConsole())) {
            amorcer(b);
            scenario(b, horloge, "mémoire");
        }
    }

    private static void scenarioJdbc() throws Exception {
        supprimerBase(BASE_JDBC);
        HorlogeReglable horloge = new HorlogeReglable(JOUR);
        try (Bibliotheque b = Assemblage.jdbc(BASE_JDBC, horloge, new BusEvenementsConsole())) {
            amorcer(b);
            scenario(b, horloge, "JDBC/H2");
        }
    }

    private static void scenario(Bibliotheque b, HorlogeReglable horloge, String support) {
        System.out.println("== Support : " + support + " ==");
        InscrireAdherent.Vue alice = b.inscrire().executer(new InscrireAdherent.Commande(
                AdherentId.de("A-001"), "Alice Martin", "alice@exemple.fr", Formule.STANDARD));
        InscrireAdherent.Vue bob = b.inscrire().executer(new InscrireAdherent.Commande(
                AdherentId.de("A-002"), "Bob Diallo", "bob@exemple.fr", Formule.ETUDIANT));
        System.out.println("inscription : " + alice.id() + " " + alice.nom() + " (" + alice.formule().libelle() + ")");
        System.out.println("inscription : " + bob.id() + " " + bob.nom() + " (" + bob.formule().libelle() + ")");

        System.out.println("== Emprunts d'Alice ==");
        EmpruntVue e1 = b.emprunter().executer(new EmprunterLivre.Commande(
                Isbn.de("978-2-1234-5678-9"), alice.id()));
        EmpruntVue e2 = b.emprunter().executer(new EmprunterLivre.Commande(
                Isbn.de("978-2-9876-5432-1"), alice.id()));
        EmpruntVue e3 = b.emprunter().executer(new EmprunterLivre.Commande(
                Isbn.de("978-2-1111-2222-3"), alice.id()));
        afficher(e1);
        afficher(e2);
        afficher(e3);
        refuser(() -> b.emprunter().executer(new EmprunterLivre.Commande(
                Isbn.de("978-2-3333-4444-5"), alice.id())));

        System.out.println("== Bob et l'exemplaire unique ==");
        refuser(() -> b.emprunter().executer(new EmprunterLivre.Commande(
                Isbn.de("978-2-1234-5678-9"), bob.id())));

        horloge.regler(RETOUR);
        System.out.println("== Retour le " + RETOUR + " ==");
        afficher(b.rendre().executer(new RendreLivre.Commande(e1.id())));
        EmpruntVue e4 = b.emprunter().executer(new EmprunterLivre.Commande(
                Isbn.de("978-2-1234-5678-9"), bob.id()));
        afficher(e4);

        System.out.println("== État au " + horloge.aujourdhui() + " ==");
        for (AdherentId id : List.of(alice.id(), bob.id())) {
            b.consulter().enCours(id).forEach(e -> System.out.println("en cours " + id + " : "
                    + e.id() + " " + e.isbn() + " exemplaire " + e.numeroExemplaire()));
            System.out.printf(Locale.FRANCE, "pénalités %s : %.2f €%n", id,
                    b.consulter().penalites(id, horloge.aujourdhui()));
        }
        System.out.println("== Catalogue ==");
        b.consulter().catalogue().forEach(l -> System.out.println(
                l.isbn() + " | " + l.titre() + " | " + l.disponibles() + "/" + l.exemplaires() + " libre(s)"));
    }

    private static void amorcer(Bibliotheque b) {
        b.livres().enregistrer(new Livre(Isbn.de("978-2-1234-5678-9"), "Le Petit Prince",
                "Antoine de Saint-Exupéry", "jeunesse", 1));
        b.livres().enregistrer(new Livre(Isbn.de("978-2-9876-5432-1"), "Clean Code",
                "Robert C. Martin", "informatique", 1));
        b.livres().enregistrer(new Livre(Isbn.de("978-2-1111-2222-3"), "Dune",
                "Frank Herbert", "science-fiction", 1));
        b.livres().enregistrer(new Livre(Isbn.de("978-2-3333-4444-5"), "Le Nom de la rose",
                "Umberto Eco", "roman", 1));
    }

    private static void afficher(EmpruntVue emprunt) {
        System.out.println(emprunt.id() + " : " + emprunt.isbn() + " exemplaire "
                + emprunt.numeroExemplaire() + " du " + emprunt.debut() + " au " + emprunt.finPrevue()
                + (emprunt.enCours() ? " (en cours)" : " (rendu le " + emprunt.retour() + ")"));
    }

    private static void refuser(Runnable action) {
        try {
            action.run();
            System.out.println("ATTENDU : un refus, mais l'action a réussi");
        } catch (RegleMetierException e) {
            System.out.println("refus " + e.code() + " : " + e.getMessage());
        }
    }

    private static void etatJdbc() throws Exception {
        try (Connection c = ConnexionH2.fichier(BASE_JDBC); Statement s = c.createStatement()) {
            System.out.println("== table livre ==");
            imprimer(s.executeQuery("SELECT isbn, titre, exemplaires FROM livre ORDER BY isbn"),
                    "isbn", "titre", "exemplaires");
            System.out.println("== table adherent ==");
            imprimer(s.executeQuery("SELECT id, nom, formule, actif FROM adherent ORDER BY id"),
                    "id", "nom", "formule", "actif");
            System.out.println("== table emprunt ==");
            imprimer(s.executeQuery("""
                    SELECT id, isbn, adherent_id, numero, debut, fin_prevue, retour
                    FROM emprunt ORDER BY id
                    """), "id", "isbn", "adherent_id", "numero", "debut", "fin_prevue", "retour");
        }
    }

    private static void imprimer(ResultSet r, String... colonnes) throws Exception {
        while (r.next()) {
            StringBuilder ligne = new StringBuilder();
            for (String colonne : colonnes) {
                if (!ligne.isEmpty()) {
                    ligne.append(" | ");
                }
                ligne.append(r.getString(colonne));
            }
            System.out.println(ligne);
        }
    }

    private static void http(String[] args) throws Exception {
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8096;
        supprimerBase(BASE_HTTP);
        try (Bibliotheque b = Assemblage.jdbc(BASE_HTTP, JOUR, new BusEvenementsConsole());
             ServeurHttpBibliotheque serveur = new ServeurHttpBibliotheque(b.inscrire(), b.emprunter(),
                     b.rendre(), b.consulter(), b.horloge(), port)) {
            amorcer(b);
            serveur.demarrer();
            System.out.println("serveur http : http://127.0.0.1:" + serveur.port());
            System.out.flush();
            new java.util.concurrent.CountDownLatch(1).await();
        }
    }

    private static void campagne() {
        Horizons compteurs = new Horizons();
        try (Bibliotheque b = Assemblage.memoire(new HorlogeReglable(JOUR),
                evenements -> evenements.forEach(e -> compteurs.evenements++))) {
            b.livres().enregistrer(new Livre(Isbn.de("978-2-1234-5678-9"), "Le Petit Prince",
                    "Antoine de Saint-Exupéry", "jeunesse", 1));
            InscrireAdherent.Vue a = b.inscrire().executer(new InscrireAdherent.Commande(
                    AdherentId.de("A-001"), "Alice Martin", "alice@exemple.fr", Formule.STANDARD));
            compteurs.inscriptions++;
            EmpruntVue e = b.emprunter().executer(new EmprunterLivre.Commande(
                    Isbn.de("978-2-1234-5678-9"), a.id()));
            compteurs.emprunts++;
            try {
                b.emprunter().executer(new EmprunterLivre.Commande(
                        Isbn.de("978-2-1234-5678-9"), AdherentId.de("A-002")));
            } catch (RegleMetierException refus) {
                compteurs.refus++;
            }
            b.rendre().executer(new RendreLivre.Commande(e.id()));
            compteurs.retours++;
            double penalites = b.consulter().penalites(a.id(), JOUR);
            if (penalites != 0.0 || compteurs.inscriptions != 1 || compteurs.emprunts != 1
                    || compteurs.refus != 1 || compteurs.retours != 1 || compteurs.evenements != 2) {
                throw new IllegalStateException("campagne incohérente");
            }
        }
        System.out.println("campagne locale : OK");
        System.out.println("inscriptions : " + compteurs.inscriptions);
        System.out.println("emprunts : " + compteurs.emprunts);
        System.out.println("refus vérifié : " + compteurs.refus);
        System.out.println("retours : " + compteurs.retours);
        System.out.println("événements publiés : " + compteurs.evenements);
        System.out.println("pénalités : 0.00 €");
    }

    private static void supprimerBase(Path base) throws Exception {
        Files.deleteIfExists(Path.of(base + ".mv.db"));
        Files.deleteIfExists(Path.of(base + ".trace.db"));
    }

    private static final class Horizons {
        int inscriptions;
        int emprunts;
        int refus;
        int retours;
        int evenements;
    }
}
