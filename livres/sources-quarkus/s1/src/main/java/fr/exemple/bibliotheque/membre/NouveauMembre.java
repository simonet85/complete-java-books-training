package fr.exemple.bibliotheque.membre;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record NouveauMembre(@NotBlank String nom, @NotBlank @Email String email) { }
