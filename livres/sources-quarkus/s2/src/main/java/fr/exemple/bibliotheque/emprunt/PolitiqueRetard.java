package fr.exemple.bibliotheque.emprunt;

/** Un contrat : le service ne dépend que de cette interface, CDI lui fournit l'implémentation. */
public interface PolitiqueRetard {
    double penalite(long joursDeRetard);
}
