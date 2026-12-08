package fr.exemple.bibliotheque.configuration;

import fr.exemple.bibliotheque.adaptateurs.jdbc.ConnexionH2;
import fr.exemple.bibliotheque.adaptateurs.jdbc.DepotAdherentsJdbc;
import fr.exemple.bibliotheque.adaptateurs.jdbc.DepotEmpruntsJdbc;
import fr.exemple.bibliotheque.adaptateurs.jdbc.DepotLivresJdbc;
import fr.exemple.bibliotheque.adaptateurs.jdbc.GenerateurIdJdbc;
import fr.exemple.bibliotheque.adaptateurs.jdbc.UniteDeTravailJdbc;
import fr.exemple.bibliotheque.adaptateurs.memoire.BusEvenementsConsole;
import fr.exemple.bibliotheque.adaptateurs.memoire.DepotAdherentsEnMemoire;
import fr.exemple.bibliotheque.adaptateurs.memoire.DepotEmpruntsEnMemoire;
import fr.exemple.bibliotheque.adaptateurs.memoire.DepotLivresEnMemoire;
import fr.exemple.bibliotheque.adaptateurs.memoire.GenerateurIdEnMemoire;
import fr.exemple.bibliotheque.adaptateurs.memoire.HorlogeFixe;
import fr.exemple.bibliotheque.adaptateurs.memoire.UniteDeTravailSimple;
import fr.exemple.bibliotheque.application.port.sortie.BusEvenements;
import fr.exemple.bibliotheque.application.port.sortie.DepotAdherents;
import fr.exemple.bibliotheque.application.port.sortie.DepotEmprunts;
import fr.exemple.bibliotheque.application.port.sortie.DepotLivres;
import fr.exemple.bibliotheque.application.port.sortie.GenerateurId;
import fr.exemple.bibliotheque.application.port.sortie.Horloge;
import fr.exemple.bibliotheque.application.port.sortie.UniteDeTravail;
import fr.exemple.bibliotheque.application.service.ServiceAdherents;
import fr.exemple.bibliotheque.application.service.ServiceEmprunts;
import fr.exemple.bibliotheque.domaine.service.AttributionExemplaire;
import fr.exemple.bibliotheque.domaine.service.PolitiquePret;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public final class Assemblage {

    private Assemblage() {
    }

    public static Bibliotheque memoire(LocalDate aujourdhui) {
        return memoire(new HorlogeFixe(aujourdhui), new BusEvenementsConsole());
    }

    public static Bibliotheque memoire(Horloge horloge, BusEvenements bus) {
        DepotLivres livres = new DepotLivresEnMemoire();
        DepotAdherents adherents = new DepotAdherentsEnMemoire();
        DepotEmprunts emprunts = new DepotEmpruntsEnMemoire();
        GenerateurId generateur = new GenerateurIdEnMemoire();
        UniteDeTravail unite = new UniteDeTravailSimple();
        return assembler(livres, adherents, emprunts, generateur, horloge, bus, unite, null, false);
    }

    public static Bibliotheque jdbc(Path fichier, LocalDate aujourdhui, BusEvenements bus)
            throws SQLException {
        return jdbc(fichier, new HorlogeFixe(aujourdhui), bus);
    }

    public static Bibliotheque jdbc(Path fichier, Horloge horloge, BusEvenements bus)
            throws SQLException {
        try {
            Files.createDirectories(fichier.toAbsolutePath().getParent());
        } catch (java.io.IOException e) {
            throw new IllegalStateException("création du dossier de base", e);
        }
        Connection connexion = ConnexionH2.fichier(fichier);
        ConnexionH2.creerSchema(connexion);
        return jdbc(connexion, horloge, bus, true);
    }

    public static Bibliotheque jdbc(Connection connexion, Horloge horloge, BusEvenements bus)
            throws SQLException {
        ConnexionH2.creerSchema(connexion);
        return jdbc(connexion, horloge, bus, false);
    }

    private static Bibliotheque jdbc(Connection connexion, Horloge horloge, BusEvenements bus,
                                     boolean fermerConnexion) {
        return assembler(new DepotLivresJdbc(connexion), new DepotAdherentsJdbc(connexion),
                new DepotEmpruntsJdbc(connexion), new GenerateurIdJdbc(connexion),
                horloge, bus, new UniteDeTravailJdbc(connexion), connexion, fermerConnexion);
    }

    private static Bibliotheque assembler(DepotLivres livres, DepotAdherents adherents,
                                          DepotEmprunts emprunts, GenerateurId generateur,
                                          Horloge horloge, BusEvenements bus, UniteDeTravail unite,
                                          Connection connexion, boolean fermerConnexion) {
        ServiceAdherents serviceAdherents = new ServiceAdherents(adherents, unite);
        ServiceEmprunts serviceEmprunts = new ServiceEmprunts(livres, adherents, emprunts,
                generateur, horloge, bus, unite, new PolitiquePret(), new AttributionExemplaire());
        return new Bibliotheque(serviceAdherents, serviceEmprunts, serviceEmprunts, serviceEmprunts,
                livres, adherents, emprunts, horloge, connexion, fermerConnexion);
    }
}
