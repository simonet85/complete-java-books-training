package fr.exemple.algorithmes;

/** Tas binaire minimal : la plus petite valeur est toujours à la racine. */
public final class TasMin {
    private int[] valeurs = new int[8];
    private int taille;

    public void ajouter(int valeur) {
        if (taille == valeurs.length) {
            int[] plusGrand = new int[valeurs.length * 2];
            System.arraycopy(valeurs, 0, plusGrand, 0, taille);
            valeurs = plusGrand;
        }
        valeurs[taille] = valeur;
        remonter(taille++);
    }

    public int extraireMin() {
        if (estVide()) {
            throw new IllegalStateException("tas vide");
        }
        int minimum = valeurs[0];
        valeurs[0] = valeurs[--taille];
        descendre(0);
        return minimum;
    }

    public int sommet() {
        if (estVide()) {
            throw new IllegalStateException("tas vide");
        }
        return valeurs[0];
    }

    public boolean estVide() {
        return taille == 0;
    }

    public int taille() {
        return taille;
    }

    private void remonter(int indice) {
        while (indice > 0) {
            int parent = (indice - 1) / 2;
            if (valeurs[parent] <= valeurs[indice]) {
                return;
            }
            echanger(parent, indice);
            indice = parent;
        }
    }

    private void descendre(int indice) {
        while (true) {
            int gauche = 2 * indice + 1;
            int droit = gauche + 1;
            int plusPetit = indice;
            if (gauche < taille && valeurs[gauche] < valeurs[plusPetit]) {
                plusPetit = gauche;
            }
            if (droit < taille && valeurs[droit] < valeurs[plusPetit]) {
                plusPetit = droit;
            }
            if (plusPetit == indice) {
                return;
            }
            echanger(indice, plusPetit);
            indice = plusPetit;
        }
    }

    private void echanger(int i, int j) {
        int temporaire = valeurs[i];
        valeurs[i] = valeurs[j];
        valeurs[j] = temporaire;
    }
}
