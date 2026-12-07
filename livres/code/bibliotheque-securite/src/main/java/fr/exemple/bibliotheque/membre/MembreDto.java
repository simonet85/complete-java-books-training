package fr.exemple.bibliotheque.membre;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** L'id est donné par la base : le client ne l'envoie pas, il le reçoit. */
public record MembreDto(Long id, @NotBlank String nom, @NotBlank @Email String email,
                        @NotBlank @Pattern(regexp = "[a-z0-9._-]{3,30}",
                                message = "3 à 30 caracteres : minuscules, chiffres, point, tiret, souligne")
                        String identifiant) {

    public static MembreDto depuis(Membre m) {
        return new MembreDto(m.getId(), m.getNom(), m.getEmail(), m.getIdentifiant());
    }
}
