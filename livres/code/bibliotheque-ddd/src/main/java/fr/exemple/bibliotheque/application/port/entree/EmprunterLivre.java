package fr.exemple.bibliotheque.application.port.entree;

import fr.exemple.bibliotheque.application.resultat.EmpruntVue;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.livre.Isbn;

public interface EmprunterLivre {

    record Commande(Isbn isbn, AdherentId adherent) {
    }

    EmpruntVue executer(Commande commande);
}
