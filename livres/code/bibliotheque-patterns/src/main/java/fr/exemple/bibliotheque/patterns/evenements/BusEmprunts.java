package fr.exemple.bibliotheque.patterns.evenements;

import java.util.ArrayList;
import java.util.List;

/** Le sujet du patron Observateur : il ne connaît que l'interface des abonnés. */
public final class BusEmprunts {

    private final List<EcouteurEmprunt> ecouteurs = new ArrayList<>();

    public void abonner(EcouteurEmprunt ecouteur) {
        ecouteurs.add(ecouteur);
    }

    public void publier(EvenementEmprunt evenement) {
        for (EcouteurEmprunt ecouteur : List.copyOf(ecouteurs)) {
            ecouteur.recevoir(evenement);
        }
    }

    public int nombreAbonnes() {
        return ecouteurs.size();
    }
}
