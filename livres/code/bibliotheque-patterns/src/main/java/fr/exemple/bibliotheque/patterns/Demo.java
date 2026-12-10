package fr.exemple.bibliotheque.patterns;

import fr.exemple.bibliotheque.patterns.adaptateur.AdaptateurCatalogueLegacy;
import fr.exemple.bibliotheque.patterns.adaptateur.CatalogueEnMemoire;
import fr.exemple.bibliotheque.patterns.adaptateur.ServiceCatalogueLegacy;
import fr.exemple.bibliotheque.patterns.avant.GestionAvant;
import fr.exemple.bibliotheque.patterns.commandes.CommandeEmprunter;
import fr.exemple.bibliotheque.patterns.commandes.CommandeRendre;
import fr.exemple.bibliotheque.patterns.commandes.JournalCommandes;
import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.creation.FabriqueNotifications;
import fr.exemple.bibliotheque.patterns.creation.Notification;
import fr.exemple.bibliotheque.patterns.creation.TypeNotification;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import fr.exemple.bibliotheque.patterns.evenements.BusEmprunts;
import fr.exemple.bibliotheque.patterns.evenements.JournalEvenements;
import fr.exemple.bibliotheque.patterns.evenements.NotificateurEvenements;
import fr.exemple.bibliotheque.patterns.evenements.ServiceEmprunts;
import fr.exemple.bibliotheque.patterns.facade.BibliothequeFacade;
import fr.exemple.bibliotheque.patterns.notification.Notificateur;
import fr.exemple.bibliotheque.patterns.notification.NotificateurAudit;
import fr.exemple.bibliotheque.patterns.notification.NotificateurConsole;
import fr.exemple.bibliotheque.patterns.notification.NotificateurHorodate;
import fr.exemple.bibliotheque.patterns.notification.NotificateurMemoire;
import fr.exemple.bibliotheque.patterns.pret.ReglePret;
import fr.exemple.bibliotheque.patterns.pret.ReglesPret;
import fr.exemple.bibliotheque.patterns.validation.ChaineEmprunt;
import fr.exemple.bibliotheque.patterns.validation.DemandeEmprunt;
import fr.exemple.bibliotheque.patterns.validation.Validateur;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Démonstrations exécutables, une par chapitre. */
public final class Demo {

    private Demo() {
    }

    public static void main(String[] args) {
        EmpruntBuilder.reinitialiserCompteur();
        String choix = args.length == 0 ? "aide" : args[0];
        switch (choix) {
            case "aide" -> aide();
            case "avant" -> avant();
            case "strategie" -> strategie();
            case "builder" -> builder();
            case "fabrique" -> fabrique();
            case "adaptateur" -> adaptateur();
            case "decorateur" -> decorateur();
            case "observateur" -> observateur();
            case "commande" -> commande();
            case "etat" -> etat();
            case "chaine" -> chaine();
            case "facade" -> facade();
            default -> {
                System.out.println("commande inconnue : " + choix);
                aide();
            }
        }
    }

    private static void aide() {
        System.out.println("Démonstrations disponibles :");
        System.out.println("  avant        le service procédural du départ");
        System.out.println("  strategie    une règle de prêt par catégorie");
        System.out.println("  builder      construire un emprunt par étapes");
        System.out.println("  fabrique     choisir la classe de notification");
        System.out.println("  adaptateur   brancher l'ancien catalogue");
        System.out.println("  decorateur   empiler date et audit sur un canal");
        System.out.println("  observateur  journal et notifications abonnés au bus");
        System.out.println("  commande     exécuter puis annuler des actions");
        System.out.println("  etat         suivre un emprunt de l'ouverture au retour");
        System.out.println("  chaine       refuser avant d'écrire");
        System.out.println("  facade       emprunter et rendre par un seul point d'entrée");
    }

    private static void titre(String texte) {
        System.out.println();
        System.out.println("== " + texte + " ==");
    }

    private static void avant() {
        titre("Version avant : un service qui sait tout");
        GestionAvant gestion = new GestionAvant();
        gestion.ajouter(Donnees.germinal());
        gestion.ajouter(Donnees.candide());
        gestion.ajouter(Donnees.miserables());
        gestion.inscrire(Donnees.alice());
        gestion.inscrire(Donnees.bilal());
        gestion.inscrire(Donnees.chloe());

        String e1 = gestion.emprunter(Donnees.germinal().isbn(), Donnees.alice().id(), Donnees.EMPRUNT);
        String e2 = gestion.emprunter(Donnees.candide().isbn(), Donnees.bilal().id(), Donnees.EMPRUNT);
        System.out.println("après deux emprunts : " + e1 + "=" + gestion.etat(e1)
                + ", " + e2 + "=" + gestion.etat(e2));

        gestion.rendre(e1, Donnees.RETOUR_EN_RETARD);
        System.out.println("après retour tardif : " + e1 + "=" + gestion.etat(e1)
                + ", pénalité=" + String.format(Locale.ROOT, "%.2f", gestion.penalite(e1)) + " €");
        System.out.println(gestion.rapport());

        try {
            gestion.emprunter(Donnees.miserables().isbn(), Donnees.inactif().id(), Donnees.EMPRUNT);
        } catch (RuntimeException e) {
            System.out.println("membre inactif refusé : " + e.getMessage());
        }
        System.out.println("défauts : switches dupliqués, notifications imprimées, état en chaîne, aucune annulation.");
    }

    private static void strategie() {
        titre("Stratégie : une règle par catégorie");
        for (Membre membre : List.of(Donnees.alice(), Donnees.bilal(), Donnees.chloe())) {
            ReglePret regle = ReglesPret.pour(membre);
            BigDecimal quatreJours = regle.penaliteParJour(membre)
                    .multiply(BigDecimal.valueOf(4));
            System.out.printf(Locale.ROOT,
                    "%-6s : règle %-8s | %2d jours | %s €/jour | max %d | 4 jours = %s €%n",
                    membre.nom(), regle.nom(), regle.dureeJours(membre),
                    regle.penaliteParJour(membre), regle.maximumEmprunts(membre), quatreJours);
        }
        Emprunt adulte = EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-A").construire();
        Emprunt etudiant = EmpruntBuilder.pour(Donnees.candide(), Donnees.bilal())
                .le(Donnees.EMPRUNT).identifiant("E-B").construire();
        Emprunt senior = EmpruntBuilder.pour(Donnees.miserables(), Donnees.chloe())
                .le(Donnees.EMPRUNT).identifiant("E-C").construire();
        System.out.println("échéances : " + adulte.resume() + " ; " + etudiant.resume()
                + " ; " + senior.resume());
    }

    private static void builder() {
        titre("Builder : un emprunt complet, sans constructeur à rallonge");
        Emprunt standard = EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).construire();
        System.out.println("standard : " + standard.resume()
                + " | échéance " + standard.dateRetourPrevue());
        Emprunt court = EmpruntBuilder.pour(Donnees.candide(), Donnees.bilal())
                .le(Donnees.EMPRUNT).duree(7).identifiant("E-PROMO").construire();
        System.out.println("sur mesure : " + court.resume()
                + " | échéance " + court.dateRetourPrevue());

        try {
            EmpruntBuilder.pour(Donnees.miserables(), Donnees.inactif())
                    .le(Donnees.EMPRUNT).construire();
        } catch (RuntimeException e) {
            System.out.println("refus : " + e.getMessage());
        }
        try {
            EmpruntBuilder.pour(Donnees.miserables(), Donnees.alice())
                    .le(Donnees.EMPRUNT).duree(0).construire();
        } catch (RuntimeException e) {
            System.out.println("refus : " + e.getMessage());
        }
    }

    private static void fabrique() {
        titre("Fabrique : chaque type de message a son créateur");
        Emprunt emprunt = EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-1").construire();
        FabriqueNotifications fabrique = new FabriqueNotifications();

        Notification confirmation = fabrique.creer(
                TypeNotification.CONFIRMATION, emprunt, Donnees.EMPRUNT);
        System.out.println("confirmation : " + confirmation.sujet());
        System.out.println("  " + confirmation.message());

        emprunt.constater(Donnees.RETOUR_EN_RETARD);
        Notification rappel = fabrique.creer(
                TypeNotification.RAPPEL, emprunt, Donnees.RETOUR_EN_RETARD);
        System.out.println("rappel : " + rappel.sujet());
        System.out.println("  " + rappel.message());

        emprunt.rendre(Donnees.RETOUR_EN_RETARD);
        Notification retour = fabrique.creer(
                TypeNotification.RETOUR, emprunt, Donnees.RETOUR_EN_RETARD);
        System.out.println("retour : " + retour.sujet());
        System.out.println("  " + retour.message());
    }

    private static void adaptateur() {
        titre("Adaptateur : l'ancien catalogue vu par l'interface neuve");
        ServiceCatalogueLegacy legacy = new ServiceCatalogueLegacy();
        legacy.enregistrer("9782070412153|Germinal|Émile Zola");
        legacy.enregistrer("9782253004229|Candide|Voltaire");
        legacy.enregistrer("ligne corrompue sans séparateur");

        AdaptateurCatalogueLegacy adapte = new AdaptateurCatalogueLegacy(legacy);
        System.out.println("brut legacy : " + legacy.chercher("9782070412153"));
        System.out.println("adapté      : " + adapte.parIsbn("9782070412153").orElseThrow().resume());
        System.out.println("absent      : " + adapte.parIsbn("0000000000000").isEmpty());
        System.out.println("lisibles    : " + adapte.tous().size() + " sur "
                + legacy.lignes().size() + " lignes, sans lever d'exception");
        try {
            legacy.chercher("0000000000000");
        } catch (RuntimeException e) {
            System.out.println("l'ancien service lève : " + e.getClass().getSimpleName()
                    + " — " + e.getMessage());
        }
    }

    private static void decorateur() {
        titre("Décorateur : date et audit autour du même canal");
        NotificateurMemoire memoire = new NotificateurMemoire();
        NotificateurAudit audit = new NotificateurAudit(
                new NotificateurHorodate(memoire, Donnees.RETOUR_EN_RETARD));
        audit.envoyer("Alice", "Retour en retard", "4 jours de retard.");
        System.out.println("message reçu : " + memoire.envois().get(0));
        System.out.println("journal      : " + audit.journal().get(0));

        Notificateur console = new NotificateurAudit(
                new NotificateurHorodate(new NotificateurConsole(), Donnees.RETOUR_EN_RETARD));
        console.envoyer("Bilal", "Retour en retard", "Le livre est attendu.");
        System.out.println("même décorateur, autre canal : console ci-dessus.");
    }

    private static void observateur() {
        titre("Observateur : le service publie, les abonnés réagissent");
        CatalogueEnMemoire catalogue = new CatalogueEnMemoire(
                List.of(Donnees.germinal(), Donnees.candide()));
        Emprunts emprunts = new Emprunts();
        BusEmprunts bus = new BusEmprunts();
        JournalEvenements journal = new JournalEvenements();
        NotificateurMemoire messages = new NotificateurMemoire();
        bus.abonner(journal);
        bus.abonner(new NotificateurEvenements(
                emprunts, new FabriqueNotifications(), messages));
        ServiceEmprunts service = new ServiceEmprunts(catalogue, emprunts, bus);

        Emprunt emprunt = service.emprunter(
                Donnees.germinal().isbn(), Donnees.alice(), Donnees.EMPRUNT);
        service.constaterRetards(Donnees.RETOUR_EN_RETARD);
        service.rendre(emprunt.id(), Donnees.RETOUR_EN_RETARD);

        System.out.println("abonnés : " + bus.nombreAbonnes());
        System.out.println("journal :");
        journal.lignes().forEach(l -> System.out.println("  - " + l));
        System.out.println("messages :");
        messages.envois().forEach(m -> System.out.println("  - " + m));
    }

    private static void commande() {
        titre("Commande : exécuter, empiler, annuler");
        EmpruntBuilder.reinitialiserCompteur();
        CatalogueEnMemoire catalogue = new CatalogueEnMemoire(
                List.of(Donnees.germinal(), Donnees.candide(), Donnees.miserables()));
        Emprunts emprunts = new Emprunts();
        ServiceEmprunts service = new ServiceEmprunts(catalogue, emprunts, new BusEmprunts());
        JournalCommandes journal = new JournalCommandes();

        CommandeEmprunter emprunterGerminal = new CommandeEmprunter(
                service, Donnees.germinal(), Donnees.alice(), Donnees.EMPRUNT);
        journal.executer(emprunterGerminal);
        CommandeEmprunter emprunterCandide = new CommandeEmprunter(
                service, Donnees.candide(), Donnees.alice(), Donnees.EMPRUNT);
        journal.executer(emprunterCandide);
        String idGerminal = emprunterGerminal.id();
        journal.executer(new CommandeRendre(service, idGerminal, Donnees.RETOUR_EN_RETARD));

        System.out.println("après retour : " + emprunts.exiger(idGerminal).resume());
        System.out.println("Germinal emprunté : " + emprunts.estEmprunte(Donnees.germinal().isbn()));
        System.out.println("historique (" + journal.taille() + ") :");
        journal.descriptions().forEach(d -> System.out.println("  - " + d));

        CommandeRendre retour = (CommandeRendre) journal.annulerDerniere();
        System.out.println("annulée : " + retour.description());
        System.out.println("après annulation : " + emprunts.exiger(idGerminal).resume()
                + " | retour effectif=" + emprunts.exiger(idGerminal).dateRetourEffective());
        System.out.println("Germinal emprunté : " + emprunts.estEmprunte(Donnees.germinal().isbn()));

        journal.annulerDerniere();
        System.out.println("emprunts restants : " + emprunts.taille()
                + " | historique=" + journal.taille());
    }

    private static void etat() {
        titre("État : les transitions portent les règles");
        Emprunt emprunt = EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-1").construire();
        System.out.println("ouverture : " + emprunt.resume()
                + " | échéance " + emprunt.dateRetourPrevue());
        emprunt.constater(Donnees.RETOUR_A_TEMPS);
        System.out.println("le 20/11 : " + emprunt.etat() + " (pas encore en retard)");
        emprunt.constater(Donnees.RETOUR_EN_RETARD);
        System.out.println("le 27/11 : " + emprunt.etat() + " (retard de "
                + emprunt.joursRetard(Donnees.RETOUR_EN_RETARD) + " jours)");
        emprunt.rendre(Donnees.RETOUR_EN_RETARD);
        System.out.println("retour : " + emprunt.resume());
        try {
            emprunt.rendre(LocalDate.of(2026, 11, 28));
        } catch (RuntimeException e) {
            System.out.println("second retour : " + e.getMessage());
        }

        Emprunt direct = EmpruntBuilder.pour(Donnees.candide(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-2").construire();
        direct.rendre(Donnees.RETOUR_EN_RETARD);
        System.out.println("retour direct tardif : " + direct.etat()
                + ", pénalité " + direct.penalite() + " €");
    }

    private static void chaine() {
        titre("Chaîne : chaque maillon peut refuser");
        CatalogueEnMemoire catalogue = new CatalogueEnMemoire(List.of(
                Donnees.germinal(), Donnees.candide(), Donnees.miserables(), Donnees.etranger()));
        Emprunts emprunts = new Emprunts();
        emprunts.ajouter(EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-1").construire());
        emprunts.ajouter(EmpruntBuilder.pour(Donnees.candide(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-2").construire());
        emprunts.ajouter(EmpruntBuilder.pour(Donnees.miserables(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-3").construire());
        Validateur chaine = ChaineEmprunt.standard();

        chaine.valider(new DemandeEmprunt(
                Donnees.etranger(), Donnees.bilal(), Donnees.EMPRUNT), emprunts.actifs());
        System.out.println("Bilal, L'Étranger : chaîne franchie");

        essayer(chaine, Donnees.etranger(), Donnees.inactif(), emprunts);
        essayer(chaine, Donnees.germinal(), Donnees.bilal(), emprunts);
        essayer(chaine, Donnees.etranger(), Donnees.alice(), emprunts);
    }

    private static void essayer(Validateur chaine, Livre livre, Membre membre, Emprunts emprunts) {
        try {
            chaine.valider(new DemandeEmprunt(livre, membre, Donnees.EMPRUNT), emprunts.actifs());
            System.out.println(membre.nom() + ", " + livre.titre() + " : accepté");
        } catch (RuntimeException e) {
            System.out.println(membre.nom() + ", " + livre.titre() + " : refusé — " + e.getMessage());
        }
    }

    private static void facade() {
        titre("Façade : un seul appel pour tout l'assemblage");
        CatalogueEnMemoire catalogue = new CatalogueEnMemoire(
                List.of(Donnees.germinal(), Donnees.candide(), Donnees.miserables()));
        Emprunts depot = new Emprunts();
        BusEmprunts bus = new BusEmprunts();
        JournalEvenements journal = new JournalEvenements();
        NotificateurMemoire messages = new NotificateurMemoire();
        bus.abonner(journal);
        bus.abonner(new NotificateurEvenements(
                depot, new FabriqueNotifications(), messages));
        BibliothequeFacade facade = new BibliothequeFacade(catalogue, depot, bus);

        Emprunt emprunt = facade.emprunter(
                Donnees.germinal().isbn(), Donnees.alice(), Donnees.EMPRUNT);
        System.out.println("emprunt : " + emprunt.resume());
        Emprunt rendu = facade.rendre(emprunt.id(), Donnees.RETOUR_EN_RETARD);
        System.out.println("retour : " + rendu.resume());
        System.out.println("commandes : " + facade.journal().descriptions());

        facade.annulerDerniere();
        System.out.println("après annulation du retour : " + facade.emprunt(emprunt.id()).resume()
                + " | retour effectif=" + facade.emprunt(emprunt.id()).dateRetourEffective());
        System.out.println("journal des événements :");
        journal.lignes().forEach(l -> System.out.println("  - " + l));
        System.out.println("messages envoyés :");
        messages.envois().forEach(m -> System.out.println("  - " + m));

        try {
            facade.emprunter(Donnees.candide().isbn(), Donnees.inactif(), Donnees.EMPRUNT);
        } catch (RuntimeException e) {
            System.out.println("refus de la façade : " + e.getMessage());
        }
    }
}
