package fr.exemple.bibliotheque.domaine.commun;

import java.time.LocalDate;

public interface EvenementDomaine {

    String type();

    LocalDate date();

    String resume();
}
