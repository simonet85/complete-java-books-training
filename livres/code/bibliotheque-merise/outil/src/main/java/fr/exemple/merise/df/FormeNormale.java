package fr.exemple.merise.df;

/** Les formes normales, de la plus faible à la plus forte. */
public enum FormeNormale {
    PREMIERE("1FN"), DEUXIEME("2FN"), TROISIEME("3FN"), BOYCE_CODD("FNBC");

    private final String sigle;

    FormeNormale(String sigle) {
        this.sigle = sigle;
    }

    public String sigle() {
        return sigle;
    }
}
