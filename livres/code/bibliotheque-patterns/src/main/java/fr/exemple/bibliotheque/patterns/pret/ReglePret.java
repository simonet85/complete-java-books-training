package fr.exemple.bibliotheque.patterns.pret;

import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.math.BigDecimal;

/** Une politique de prêt : trois décisions qui varient selon l'adhérent. */
public interface ReglePret {

    int dureeJours(Membre membre);

    BigDecimal penaliteParJour(Membre membre);

    int maximumEmprunts(Membre membre);

    String nom();
}
