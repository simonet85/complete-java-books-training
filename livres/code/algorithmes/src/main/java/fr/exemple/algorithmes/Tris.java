package fr.exemple.algorithmes;

/** Trois tris classiques, instrumentés pour compter comparaisons et affectations. */
public final class Tris {
    private Tris() {
    }

    public static void insertion(int[] valeurs, Compteur compteur) {
        for (int i = 1; i < valeurs.length; i++) {
            int courante = valeurs[i];
            compteur.affecter();
            int j = i - 1;
            while (j >= 0) {
                compteur.comparer();
                if (valeurs[j] <= courante) {
                    break;
                }
                valeurs[j + 1] = valeurs[j];
                compteur.affecter();
                j--;
            }
            valeurs[j + 1] = courante;
            compteur.affecter();
        }
    }

    public static void selection(int[] valeurs, Compteur compteur) {
        for (int i = 0; i < valeurs.length - 1; i++) {
            int plusPetit = i;
            for (int j = i + 1; j < valeurs.length; j++) {
                compteur.comparer();
                if (valeurs[j] < valeurs[plusPetit]) {
                    plusPetit = j;
                }
            }
            if (plusPetit != i) {
                int temporaire = valeurs[i];
                valeurs[i] = valeurs[plusPetit];
                valeurs[plusPetit] = temporaire;
                compteur.affecter(3);
            }
        }
    }

    public static void fusion(int[] valeurs, Compteur compteur) {
        fusion(valeurs, 0, valeurs.length - 1, compteur);
    }

    private static void fusion(int[] valeurs, int debut, int fin, Compteur compteur) {
        if (debut >= fin) {
            return;
        }
        int milieu = (debut + fin) / 2;
        fusion(valeurs, debut, milieu, compteur);
        fusion(valeurs, milieu + 1, fin, compteur);
        fusionner(valeurs, debut, milieu, fin, compteur);
    }

    private static void fusionner(int[] valeurs, int debut, int milieu, int fin, Compteur compteur) {
        int[] gauche = new int[milieu - debut + 1];
        int[] droite = new int[fin - milieu];
        for (int i = 0; i < gauche.length; i++) {
            gauche[i] = valeurs[debut + i];
            compteur.affecter();
        }
        for (int i = 0; i < droite.length; i++) {
            droite[i] = valeurs[milieu + 1 + i];
            compteur.affecter();
        }
        int i = 0;
        int j = 0;
        int k = debut;
        while (i < gauche.length && j < droite.length) {
            compteur.comparer();
            if (gauche[i] <= droite[j]) {
                valeurs[k++] = gauche[i++];
            } else {
                valeurs[k++] = droite[j++];
            }
            compteur.affecter();
        }
        while (i < gauche.length) {
            valeurs[k++] = gauche[i++];
            compteur.affecter();
        }
        while (j < droite.length) {
            valeurs[k++] = droite[j++];
            compteur.affecter();
        }
    }

    public static void rapide(int[] valeurs, Compteur compteur) {
        rapide(valeurs, 0, valeurs.length - 1, compteur);
    }

    private static void rapide(int[] valeurs, int debut, int fin, Compteur compteur) {
        if (debut >= fin) {
            return;
        }
        int pivot = partitionner(valeurs, debut, fin, compteur);
        rapide(valeurs, debut, pivot - 1, compteur);
        rapide(valeurs, pivot + 1, fin, compteur);
    }

    private static int partitionner(int[] valeurs, int debut, int fin, Compteur compteur) {
        int pivot = valeurs[fin];
        compteur.affecter();
        int i = debut - 1;
        for (int j = debut; j < fin; j++) {
            compteur.comparer();
            if (valeurs[j] <= pivot) {
                i++;
                int temporaire = valeurs[i];
                valeurs[i] = valeurs[j];
                valeurs[j] = temporaire;
                compteur.affecter(3);
            }
        }
        i++;
        int temporaire = valeurs[i];
        valeurs[i] = valeurs[fin];
        valeurs[fin] = temporaire;
        compteur.affecter(3);
        return i;
    }

    public static boolean estTrie(int[] valeurs) {
        for (int i = 1; i < valeurs.length; i++) {
            if (valeurs[i - 1] > valeurs[i]) {
                return false;
            }
        }
        return true;
    }
}
