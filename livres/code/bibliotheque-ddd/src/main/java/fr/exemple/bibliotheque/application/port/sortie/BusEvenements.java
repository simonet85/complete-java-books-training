package fr.exemple.bibliotheque.application.port.sortie;

import fr.exemple.bibliotheque.domaine.commun.EvenementDomaine;

import java.util.List;

@FunctionalInterface
public interface BusEvenements {

    void publier(List<EvenementDomaine> evenements);
}
