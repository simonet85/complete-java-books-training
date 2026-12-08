package fr.exemple.bibliotheque.application.port.entree;

import fr.exemple.bibliotheque.application.resultat.EmpruntVue;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;

public interface RendreLivre {

    record Commande(EmpruntId emprunt) {
    }

    EmpruntVue executer(Commande commande);
}
