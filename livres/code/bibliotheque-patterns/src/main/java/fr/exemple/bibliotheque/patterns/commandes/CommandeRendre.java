package fr.exemple.bibliotheque.patterns.commandes;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.evenements.ServiceEmprunts;
import java.time.LocalDate;

/** Exécute un retour et garde la photographie nécessaire pour l'annuler. */
public final class CommandeRendre implements Commande {

    private final ServiceEmprunts service;
    private final String idEmprunt;
    private final LocalDate date;
    private Emprunt.Instantane avant;
    private boolean executee;

    public CommandeRendre(ServiceEmprunts service, String idEmprunt, LocalDate date) {
        this.service = service;
        this.idEmprunt = idEmprunt;
        this.date = date;
    }

    @Override
    public String description() {
        return "rendre l'emprunt " + idEmprunt + " le " + date;
    }

    @Override
    public void executer() {
        if (executee) {
            throw new IllegalStateException("commande déjà exécutée");
        }
        avant = service.exiger(idEmprunt).instantane();
        service.rendre(idEmprunt, date);
        executee = true;
    }

    @Override
    public void annuler() {
        if (!executee) {
            throw new IllegalStateException("commande non exécutée");
        }
        service.restaurer(idEmprunt, avant);
        executee = false;
    }
}
