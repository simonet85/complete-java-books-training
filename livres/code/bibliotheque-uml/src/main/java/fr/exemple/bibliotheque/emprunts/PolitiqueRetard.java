package fr.exemple.bibliotheque.emprunts;

/**
 * Contrat : pour 0 jour de retard la pénalité est 0, et elle n'est jamais négative
 * ni décroissante quand le retard augmente.
 */
public interface PolitiqueRetard {

    double penalite(long joursDeRetard);
}
