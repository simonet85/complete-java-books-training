package fr.exemple.bibliotheque.configuration;

import fr.exemple.bibliotheque.application.port.entree.ConsulterEmprunts;
import fr.exemple.bibliotheque.application.port.entree.EmprunterLivre;
import fr.exemple.bibliotheque.application.port.entree.InscrireAdherent;
import fr.exemple.bibliotheque.application.port.entree.RendreLivre;
import fr.exemple.bibliotheque.application.port.sortie.DepotAdherents;
import fr.exemple.bibliotheque.application.port.sortie.DepotEmprunts;
import fr.exemple.bibliotheque.application.port.sortie.DepotLivres;
import fr.exemple.bibliotheque.application.port.sortie.Horloge;

import java.sql.Connection;
import java.sql.SQLException;

/** Le cœur assemblé avec un jeu d'adaptateurs ; c'est le seul endroit qui les connaît tous. */
public final class Bibliotheque implements AutoCloseable {

    private final InscrireAdherent inscrire;
    private final EmprunterLivre emprunter;
    private final RendreLivre rendre;
    private final ConsulterEmprunts consulter;
    private final DepotLivres livres;
    private final DepotAdherents adherents;
    private final DepotEmprunts emprunts;
    private final Horloge horloge;
    private final Connection connexion;
    private final boolean fermerConnexion;

    Bibliotheque(InscrireAdherent inscrire, EmprunterLivre emprunter, RendreLivre rendre,
                 ConsulterEmprunts consulter, DepotLivres livres, DepotAdherents adherents,
                 DepotEmprunts emprunts, Horloge horloge, Connection connexion,
                 boolean fermerConnexion) {
        this.inscrire = inscrire;
        this.emprunter = emprunter;
        this.rendre = rendre;
        this.consulter = consulter;
        this.livres = livres;
        this.adherents = adherents;
        this.emprunts = emprunts;
        this.horloge = horloge;
        this.connexion = connexion;
        this.fermerConnexion = fermerConnexion;
    }

    public InscrireAdherent inscrire() {
        return inscrire;
    }

    public EmprunterLivre emprunter() {
        return emprunter;
    }

    public RendreLivre rendre() {
        return rendre;
    }

    public ConsulterEmprunts consulter() {
        return consulter;
    }

    public DepotLivres livres() {
        return livres;
    }

    public DepotAdherents adherents() {
        return adherents;
    }

    public DepotEmprunts emprunts() {
        return emprunts;
    }

    public Horloge horloge() {
        return horloge;
    }

    /** Connexion JDBC pour les vues d'atelier ; absente en mémoire. */
    public Connection connexion() {
        return connexion;
    }

    @Override
    public void close() {
        if (fermerConnexion && connexion != null) {
            try {
                connexion.close();
            } catch (SQLException e) {
                throw new IllegalStateException("fermeture de la base", e);
            }
        }
    }
}
