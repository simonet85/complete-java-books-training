package fr.exemple.bibliotheque.k8s;

/** L'état que les sondes interrogent ; il vit en mémoire, donc un redémarrage le remet à zéro. */
public final class Etat {

    private volatile boolean pret = true;
    private volatile boolean vivant = true;

    public boolean pret() {
        return pret;
    }

    public boolean vivant() {
        return vivant;
    }

    public void panneDePreparation() {
        pret = false;
    }

    public void panneTotale() {
        pret = false;
        vivant = false;
    }

    public void retour() {
        pret = true;
        vivant = true;
    }
}
