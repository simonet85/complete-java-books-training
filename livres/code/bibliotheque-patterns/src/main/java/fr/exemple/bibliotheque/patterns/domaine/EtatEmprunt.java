package fr.exemple.bibliotheque.patterns.domaine;

import java.time.LocalDate;

/** Les états d'un emprunt et les transitions autorisées. */
public interface EtatEmprunt {

    String nom();

    boolean estRendu();

    boolean estEnRetard(Emprunt emprunt, LocalDate date);

    EtatEmprunt constater(Emprunt emprunt, LocalDate date);

    EtatEmprunt rendre(Emprunt emprunt, LocalDate date);
}
