package fr.exemple.bibliotheque.patterns.validation;

import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.time.LocalDate;

public record DemandeEmprunt(Livre livre, Membre membre, LocalDate date) {
}
