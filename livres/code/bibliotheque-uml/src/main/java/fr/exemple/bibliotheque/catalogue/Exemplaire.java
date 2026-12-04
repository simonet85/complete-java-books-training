package fr.exemple.bibliotheque.catalogue;

/** Archétype « chose » (vert) : un exemplaire physique, rangé sur une étagère. */
public class Exemplaire {

    private final String codeBarre;
    private final Livre livre;

    Exemplaire(String codeBarre, Livre livre) {     // visibilité package : seul Livre crée des exemplaires
        this.codeBarre = codeBarre;
        this.livre = livre;
    }

    public String codeBarre() {
        return codeBarre;
    }

    public Livre livre() {
        return livre;
    }
}
