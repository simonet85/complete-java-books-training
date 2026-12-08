package fr.exemple.bibliotheque.application.port.entree;

import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.adherent.Formule;

public interface InscrireAdherent {

    record Commande(AdherentId id, String nom, String email, Formule formule) {
    }

    record Vue(AdherentId id, String nom, String email, Formule formule, boolean actif) {
    }

    Vue executer(Commande commande);
}
