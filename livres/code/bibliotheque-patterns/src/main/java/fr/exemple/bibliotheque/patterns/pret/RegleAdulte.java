package fr.exemple.bibliotheque.patterns.pret;

import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.math.BigDecimal;

public final class RegleAdulte implements ReglePret {

    @Override
    public int dureeJours(Membre membre) {
        return 21;
    }

    @Override
    public BigDecimal penaliteParJour(Membre membre) {
        return new BigDecimal("0.15");
    }

    @Override
    public int maximumEmprunts(Membre membre) {
        return 3;
    }

    @Override
    public String nom() {
        return "adulte";
    }
}
