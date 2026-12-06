package fr.exemple.bibliotheque.emprunt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DemandeEmprunt(@NotBlank String isbn, @NotNull Long idMembre) { }
