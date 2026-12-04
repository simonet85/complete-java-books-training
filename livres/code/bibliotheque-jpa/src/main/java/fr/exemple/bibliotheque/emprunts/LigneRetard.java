package fr.exemple.bibliotheque.emprunts;

import java.time.LocalDate;

/** Une ligne de la liste des relances : un résultat de requête, pas une entité. */
public record LigneRetard(String nom, String titre, LocalDate finPrevue) {
}
