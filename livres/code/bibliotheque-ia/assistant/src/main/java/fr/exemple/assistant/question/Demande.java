package fr.exemple.assistant.question;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Ce que le lecteur écrit. Limité à 500 caractères : chaque caractère envoyé à Claude se paie. */
public record Demande(@NotBlank @Size(max = 500) String texte) { }
