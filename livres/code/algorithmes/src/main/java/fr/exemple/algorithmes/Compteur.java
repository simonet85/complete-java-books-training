package fr.exemple.algorithmes;

/** Compte les opérations élémentaires : une mesure reproductible, contrairement au chronomètre. */
public final class Compteur {
    private long comparaisons;
    private long affectations;
    private long appels;

    public void comparer() {
        comparaisons++;
    }

    public void affecter() {
        affectations++;
    }

    public void affecter(long nombre) {
        affectations += nombre;
    }

    public void appeler() {
        appels++;
    }

    public long comparaisons() {
        return comparaisons;
    }

    public long affectations() {
        return affectations;
    }

    public long appels() {
        return appels;
    }

    @Override
    public String toString() {
        return "comparaisons=" + comparaisons + ", affectations=" + affectations + ", appels=" + appels;
    }
}
