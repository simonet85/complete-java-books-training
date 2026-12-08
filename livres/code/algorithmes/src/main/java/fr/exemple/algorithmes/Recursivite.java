package fr.exemple.algorithmes;

/** Récursivité : factorielle, Fibonacci naïf et mémoïsé, puissance rapide. */
public final class Recursivite {
    private Recursivite() {
    }

    public static long factorielle(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n positif attendu");
        }
        return n <= 1 ? 1 : n * factorielle(n - 1);
    }

    public static long fibonacciNaif(int n, Compteur compteur) {
        compteur.appeler();
        if (n < 2) {
            return n;
        }
        return fibonacciNaif(n - 1, compteur) + fibonacciNaif(n - 2, compteur);
    }

    public static long fibonacciMemo(int n, Compteur compteur) {
        return fibonacciMemo(n, new long[n + 1], compteur);
    }

    private static long fibonacciMemo(int n, long[] cache, Compteur compteur) {
        compteur.appeler();
        if (n < 2) {
            return n;
        }
        if (cache[n] != 0) {
            return cache[n];
        }
        cache[n] = fibonacciMemo(n - 1, cache, compteur) + fibonacciMemo(n - 2, cache, compteur);
        return cache[n];
    }

    public static long puissance(long base, int exposant) {
        if (exposant < 0) {
            throw new IllegalArgumentException("exposant positif attendu");
        }
        if (exposant == 0) {
            return 1;
        }
        long moitie = puissance(base, exposant / 2);
        return exposant % 2 == 0 ? moitie * moitie : moitie * moitie * base;
    }
}
