package fr.exemple.bibliotheque.emprunt;

import java.math.BigDecimal;

/** Un contrat : le service ne dépend que de cette interface ; Spring lui fournit l'implémentation. */
public interface PolitiqueRetard {

    BigDecimal penalite(long joursDeRetard);
}
