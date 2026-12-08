package fr.exemple.bibliotheque.adaptateurs.memoire;

import fr.exemple.bibliotheque.application.port.sortie.BusEvenements;
import fr.exemple.bibliotheque.domaine.commun.EvenementDomaine;

import java.util.ArrayList;
import java.util.List;

public final class BusEvenementsEnMemoire implements BusEvenements {

    private final List<EvenementDomaine> publies = new ArrayList<>();

    @Override
    public void publier(List<EvenementDomaine> evenements) {
        publies.addAll(evenements);
    }

    public List<EvenementDomaine> publies() {
        return List.copyOf(publies);
    }
}
