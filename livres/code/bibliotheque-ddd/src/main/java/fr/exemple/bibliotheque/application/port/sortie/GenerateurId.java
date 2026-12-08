package fr.exemple.bibliotheque.application.port.sortie;

import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;

@FunctionalInterface
public interface GenerateurId {

    EmpruntId prochainEmprunt();
}
