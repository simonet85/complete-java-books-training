package fr.exemple.algorithmes;

/** Pile LIFO sur un tableau : le sommet est la dernière case occupée. */
public final class PileTableau<T> {
    private Object[] cases = new Object[4];
    private int taille;

    public void empiler(T valeur) {
        if (taille == cases.length) {
            Object[] plusGrand = new Object[cases.length * 2];
            System.arraycopy(cases, 0, plusGrand, 0, taille);
            cases = plusGrand;
        }
        cases[taille++] = valeur;
    }

    @SuppressWarnings("unchecked")
    public T depiler() {
        if (estVide()) {
            throw new IllegalStateException("pile vide");
        }
        T valeur = (T) cases[--taille];
        cases[taille] = null;
        return valeur;
    }

    @SuppressWarnings("unchecked")
    public T sommet() {
        if (estVide()) {
            throw new IllegalStateException("pile vide");
        }
        return (T) cases[taille - 1];
    }

    public boolean estVide() {
        return taille == 0;
    }

    public int taille() {
        return taille;
    }
}
