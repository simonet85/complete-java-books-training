package fr.exemple.bibliotheque.emprunt;

public record EmpruntEffectue(String isbn, Long empruntId, TypeEmprunt type) {

    public enum TypeEmprunt {
        OUVERT, RENDU
    }
}
