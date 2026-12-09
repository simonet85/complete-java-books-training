package fr.exemple.bibliotheque.api.rest;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record NouveauLivre(
        @NotBlank
        @Pattern(regexp = "978-2-\\d{4}-\\d{4}-\\d", message = "ISBN attendu : 978-2-XXXX-XXXX-X")
        String isbn,
        @NotBlank String titre,
        @NotBlank String auteur,
        @Min(1900) @Max(2100) int annee,
        @NotBlank String genre) {
}
