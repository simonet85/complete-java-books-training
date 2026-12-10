package fr.exemple.bibliotheque.patterns.creation;

/** Un message prêt à envoyer, indépendant du canal. */
public interface Notification {

    String sujet();

    String message();
}
