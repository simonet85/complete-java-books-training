package fr.exemple.bibliotheque.charge;

/**
 * Charge CPU déterministe : trigonométrie et racines, sans allocation notable.
 * Elle alimente les enregistrements JFR et les profils async-profiler.
 */
public final class ChargeCpu {

    private ChargeCpu() {
    }

    static double calcul(int iter, int tours) {
        double somme = 0;
        for (int j = 0; j < tours; j++) {
            double x = iter * 0.000_001 + j * 0.000_000_1;
            somme += Math.sin(x) * Math.cos(x) + Math.sqrt(x + 1);
        }
        return somme;
    }

    public static void main(String[] args) {
        int iterations = args.length > 0 ? Integer.parseInt(args[0]) : 60;
        int tours = args.length > 1 ? Integer.parseInt(args[1]) : 2_000_000;
        long debut = System.nanoTime();
        double somme = 0;
        for (int i = 0; i < iterations; i++) {
            somme += calcul(i, tours);
        }
        long dureeMs = (System.nanoTime() - debut) / 1_000_000;
        System.out.printf("calculs=%d somme_arrondie=%.3f duree_ms=%d%n",
                (long) iterations * tours, somme, dureeMs);
    }
}
