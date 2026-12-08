package fr.exemple.algorithmes;

import java.util.Objects;

/**
 * Table de hachage à chaînage séparé. Volontairement sans redimensionnement :
 * l'atelier veut rendre les collisions visibles, pas les cacher.
 */
public final class TableHachage<K, V> {
    private static final class Entree<K, V> {
        private final K cle;
        private V valeur;
        private Entree<K, V> suivant;

        private Entree(K cle, V valeur, Entree<K, V> suivant) {
            this.cle = cle;
            this.valeur = valeur;
            this.suivant = suivant;
        }
    }

    private final Entree<K, V>[] seaux;
    private int taille;
    private long collisions;
    private int plusLongueChaine;

    @SuppressWarnings("unchecked")
    public TableHachage(int nombreDeSeaux) {
        if (nombreDeSeaux < 1) {
            throw new IllegalArgumentException("nombre de seaux positif attendu");
        }
        seaux = (Entree<K, V>[]) new Entree[nombreDeSeaux];
    }

    public void put(K cle, V valeur) {
        int indice = indice(cle);
        int traverses = 0;
        for (Entree<K, V> entree = seaux[indice]; entree != null; entree = entree.suivant) {
            if (Objects.equals(entree.cle, cle)) {
                entree.valeur = valeur;
                return;
            }
            traverses++;
        }
        seaux[indice] = new Entree<>(cle, valeur, seaux[indice]);
        taille++;
        collisions += traverses;
        int longueur = 0;
        for (Entree<K, V> entree = seaux[indice]; entree != null; entree = entree.suivant) {
            longueur++;
        }
        plusLongueChaine = Math.max(plusLongueChaine, longueur);
    }

    public V obtenir(K cle) {
        int indice = indice(cle);
        for (Entree<K, V> entree = seaux[indice]; entree != null; entree = entree.suivant) {
            if (Objects.equals(entree.cle, cle)) {
                return entree.valeur;
            }
        }
        return null;
    }

    public boolean contientCle(K cle) {
        return obtenir(cle) != null;
    }

    public int taille() {
        return taille;
    }

    public long collisions() {
        return collisions;
    }

    public int plusLongueChaine() {
        return plusLongueChaine;
    }

    public int nombreDeSeaux() {
        return seaux.length;
    }

    private int indice(K cle) {
        return Math.floorMod(Objects.hashCode(cle), seaux.length);
    }
}
