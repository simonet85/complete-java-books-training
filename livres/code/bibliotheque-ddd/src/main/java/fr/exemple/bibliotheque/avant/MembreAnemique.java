package fr.exemple.bibliotheque.avant;

/** Version anémique : aucun contrôle sur l'identifiant ni sur l'e-mail. */
public record MembreAnemique(Long id, String nom, String email) {
}
