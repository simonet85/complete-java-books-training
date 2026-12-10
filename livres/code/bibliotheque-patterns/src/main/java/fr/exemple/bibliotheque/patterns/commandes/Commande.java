package fr.exemple.bibliotheque.patterns.commandes;

/** Une action réifiée : elle peut être exécutée et annulée. */
public interface Commande {

    String description();

    void executer();

    void annuler();
}
