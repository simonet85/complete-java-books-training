package fr.exemple.bibliotheque.livre;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Ce que le client envoie et reçoit en JSON : un record, validé par Bean Validation. */
public record LivreDto(
        @NotBlank @Pattern(regexp = "\\d{13}", message = "doit contenir 13 chiffres") String isbn,
        @NotBlank @Size(max = 200) String titre,
        @NotBlank String auteur,
        String genre,
        @Positive int annee) {

    public static LivreDto depuis(Livre l) {
        return new LivreDto(l.isbn, l.titre, l.auteur, l.genre, l.annee);
    }

    public void copierDans(Livre l) {
        l.isbn = isbn;
        l.titre = titre;
        l.auteur = auteur;
        l.genre = genre;
        l.annee = annee;
    }
}
