package fr.exemple.bibliotheque.patterns.commandes;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import fr.exemple.bibliotheque.patterns.evenements.ServiceEmprunts;
import java.time.LocalDate;

/** Exécute l'ouverture d'un emprunt ; l'annulation retire l'emprunt créé. */
public final class CommandeEmprunter implements Commande {

    private final ServiceEmprunts service;
    private final Livre livre;
    private final Membre membre;
    private final LocalDate date;
    private String id;
    private boolean executee;

    public CommandeEmprunter(ServiceEmprunts service, Livre livre, Membre membre, LocalDate date) {
        this.service = service;
        this.livre = livre;
        this.membre = membre;
        this.date = date;
    }

    @Override
    public String description() {
        return "emprunter « " + livre.titre() + " » par " + membre.nom();
    }

    @Override
    public void executer() {
        if (executee) {
            throw new IllegalStateException("commande déjà exécutée");
        }
        Emprunt emprunt = service.emprunter(livre.isbn(), membre, date);
        id = emprunt.id();
        executee = true;
    }

    @Override
    public void annuler() {
        if (!executee) {
            throw new IllegalStateException("commande non exécutée");
        }
        service.retirer(id);
        id = null;
        executee = false;
    }

    public String id() {
        if (id == null) {
            throw new IllegalStateException("aucun emprunt créé");
        }
        return id;
    }
}
