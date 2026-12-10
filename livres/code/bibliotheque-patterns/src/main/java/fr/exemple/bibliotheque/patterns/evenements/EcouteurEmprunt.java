package fr.exemple.bibliotheque.patterns.evenements;

@FunctionalInterface
public interface EcouteurEmprunt {

    void recevoir(EvenementEmprunt evenement);
}
