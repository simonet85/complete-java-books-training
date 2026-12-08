package fr.exemple.algorithmes;

/** File FIFO circulaire : le tableau ne se décale pas, les indices reviennent au début. */
public final class FileCirculaire<T> {
    private Object[] cases = new Object[4];
    private int debut;
    private int taille;

    public void enfiler(T valeur) {
        if (taille == cases.length) {
            agrandir();
        }
        cases[(debut + taille) % cases.length] = valeur;
        taille++;
    }

    private void agrandir() {
        Object[] plusGrand = new Object[cases.length * 2];
        for (int i = 0; i < taille; i++) {
            plusGrand[i] = cases[(debut + i) % cases.length];
        }
        cases = plusGrand;
        debut = 0;
    }

    @SuppressWarnings("unchecked")
    public T defiler() {
        if (estVide()) {
            throw new IllegalStateException("file vide");
        }
        T valeur = (T) cases[debut];
        cases[debut] = null;
        debut = (debut + 1) % cases.length;
        taille--;
        return valeur;
    }

    @SuppressWarnings("unchecked")
    public T tete() {
        if (estVide()) {
            throw new IllegalStateException("file vide");
        }
        return (T) cases[debut];
    }

    public boolean estVide() {
        return taille == 0;
    }

    public int taille() {
        return taille;
    }

    public int capacite() {
        return cases.length;
    }
}
