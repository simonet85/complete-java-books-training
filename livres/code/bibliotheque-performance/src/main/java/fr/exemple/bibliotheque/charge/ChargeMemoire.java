package fr.exemple.bibliotheque.charge;

/**
 * Alloue des blocs éphémères de 256 Ko (sous le seuil « humongous » de G1)
 * pour provoquer des collectes jeunes observables.
 * Le résultat métier (somme de contrôle) empêche le JIT de supprimer les allocations.
 */
public final class ChargeMemoire {

    private ChargeMemoire() {
    }

    public static void main(String[] args) {
        String collecteur = args.length > 0 ? args[0] : "G1";
        int blocs = args.length > 1 ? Integer.parseInt(args[1]) : 32_000;
        int kiloOctets = args.length > 2 ? Integer.parseInt(args[2]) : 256;
        long debut = System.nanoTime();
        long somme = 0;
        for (int i = 0; i < blocs; i++) {
            byte[] bloc = new byte[kiloOctets * 1_024];
            bloc[0] = (byte) i;
            bloc[bloc.length - 1] = (byte) (i * 31);
            somme += bloc[0] + bloc[bloc.length - 1];
        }
        long dureeMs = (System.nanoTime() - debut) / 1_000_000;
        System.out.printf("collecteur=%s blocs=%d octets_alloues=%d somme=%d duree_ms=%d%n",
                collecteur, blocs, (long) blocs * kiloOctets * 1_024, somme, dureeMs);
    }
}
