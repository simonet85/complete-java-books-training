package fr.exemple.bibliotheque.membre;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record MembreDto(Long id, @NotBlank String nom, @NotBlank @Email String email) {

    public static MembreDto depuis(Membre m) {
        return new MembreDto(m.getId(), m.getNom(), m.getEmail());
    }
}
