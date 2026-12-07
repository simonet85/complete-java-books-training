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
        return new LivreDto(l.getIsbn(), l.getTitre(), l.getAuteur(), l.getGenre(), l.getAnnee());
    }

    public Livre versEntite() {
        return new Livre(isbn, titre, auteur, genre, annee);
    }

    public void copierDans(Livre l) {
        l.modifier(isbn, titre, auteur, genre, annee);
    }
}
