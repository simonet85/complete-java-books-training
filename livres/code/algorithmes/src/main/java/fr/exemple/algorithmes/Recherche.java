package fr.exemple.algorithmes;

/** Recherche linéaire et recherche dichotomique, toutes deux comptées. */
public final class Recherche {
    private Recherche() {
    }

    public static int lineaire(int[] valeurs, int cible, Compteur compteur) {
        for (int i = 0; i < valeurs.length; i++) {
            compteur.comparer();
            if (valeurs[i] == cible) {
                return i;
            }
        }
        return -1;
    }

    public static int binaire(int[] valeursTriees, int cible, Compteur compteur) {
        int debut = 0;
        int fin = valeursTriees.length - 1;
        while (debut <= fin) {
            int milieu = debut + (fin - debut) / 2;
            compteur.comparer();
            if (valeursTriees[milieu] == cible) {
                return milieu;
            }
            if (valeursTriees[milieu] < cible) {
                debut = milieu + 1;
            } else {
                fin = milieu - 1;
            }
        }
        return -1;
    }
}
