package fr.exemple.bibliotheque.k8s;

/** Une charge CPU calibrée : le même calcul pour tout le monde, pendant la durée demandée. */
public final class Travaux {

    private static volatile double resultat;

    private Travaux() {
    }

    public static long duree(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return 200;
        }
        long ms;
        try {
            ms = Long.parseLong(valeur);
        } catch (NumberFormatException e) {
            return 200;
        }
        return Math.max(1, Math.min(2000, ms));
    }

    public static void occuper(long millisecondes) {
        long fin = System.nanoTime() + millisecondes * 1_000_000L;
        double x = 1;
        while (System.nanoTime() < fin) {
            for (int i = 0; i < 250; i++) {
                x += Math.sqrt(x + i);
            }
        }
        resultat = x;
    }

    public static double resultat() {
        return resultat;
    }
}
