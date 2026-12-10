package fr.exemple.bibliotheque.patterns.commandes;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** L'invocateur : il exécute, empile et sait défaire la dernière action. */
public final class JournalCommandes {

    private final Deque<Commande> historique = new ArrayDeque<>();

    public void executer(Commande commande) {
        commande.executer();
        historique.push(commande);
    }

    public Commande annulerDerniere() {
        if (historique.isEmpty()) {
            throw new IllegalStateException("aucune commande à annuler");
        }
        Commande commande = historique.pop();
        try {
            commande.annuler();
        } catch (RuntimeException e) {
            historique.push(commande);
            throw e;
        }
        return commande;
    }

    public List<String> descriptions() {
        return historique.stream().map(Commande::description).toList();
    }

    public int taille() {
        return historique.size();
    }
}
