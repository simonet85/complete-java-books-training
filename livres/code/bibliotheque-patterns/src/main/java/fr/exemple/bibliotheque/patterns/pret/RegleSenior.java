package fr.exemple.bibliotheque.patterns.pret;

import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.math.BigDecimal;

public final class RegleSenior implements ReglePret {

    @Override
    public int dureeJours(Membre membre) {
        return 45;
    }

    @Override
    public BigDecimal penaliteParJour(Membre membre) {
        return new BigDecimal("0.05");
    }

    @Override
    public int maximumEmprunts(Membre membre) {
        return 4;
    }

    @Override
    public String nom() {
        return "senior";
    }
}
