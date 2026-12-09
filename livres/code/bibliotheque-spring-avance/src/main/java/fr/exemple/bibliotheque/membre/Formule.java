package fr.exemple.bibliotheque.membre;

public enum Formule {
    STANDARD(3),
    ETUDIANT(5);

    private final int quota;

    Formule(int quota) {
        this.quota = quota;
    }

    public int quota() {
        return quota;
    }
}
