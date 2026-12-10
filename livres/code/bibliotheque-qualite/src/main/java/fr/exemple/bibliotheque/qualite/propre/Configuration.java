package fr.exemple.bibliotheque.qualite.propre;

/** Lit la configuration sensible dans l'environnement, jamais dans le code. */
public final class Configuration {

    public static final String VARIABLE_MOT_DE_PASSE = "BIBLIO_MOT_DE_PASSE";

    private final String secret;

    public Configuration(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("secret absent");
        }
        this.secret = secret;
    }

    public static Configuration depuisEnvironnement() {
        String valeur = System.getenv(VARIABLE_MOT_DE_PASSE);
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalStateException("variable " + VARIABLE_MOT_DE_PASSE + " absente");
        }
        return new Configuration(valeur);
    }

    public boolean verifier(String essai) {
        return secret.equals(essai);
    }
}
