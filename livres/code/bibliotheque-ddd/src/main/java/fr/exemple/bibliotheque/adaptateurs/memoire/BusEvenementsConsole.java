package fr.exemple.bibliotheque.adaptateurs.memoire;

import fr.exemple.bibliotheque.application.port.sortie.BusEvenements;
import fr.exemple.bibliotheque.domaine.commun.EvenementDomaine;

import java.util.List;

public final class BusEvenementsConsole implements BusEvenements {

    @Override
    public void publier(List<EvenementDomaine> evenements) {
        for (EvenementDomaine evenement : evenements) {
            System.out.println("ÉVÉNEMENT " + evenement.type() + " " + evenement.date()
                    + " — " + evenement.resume());
        }
    }
}
