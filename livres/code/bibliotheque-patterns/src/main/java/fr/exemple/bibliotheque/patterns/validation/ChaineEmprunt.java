package fr.exemple.bibliotheque.patterns.validation;

/** Assemble la chaîne standard, du contrôle le moins coûteux au plus coûteux. */
public final class ChaineEmprunt {

    private ChaineEmprunt() {
    }

    public static Validateur standard() {
        Validateur membre = new ValidateurMembreActif();
        Validateur livre = new ValidateurLivreDisponible();
        Validateur limite = new ValidateurLimite();
        membre.puis(livre).puis(limite);
        return membre;
    }
}
