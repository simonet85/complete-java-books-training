package fr.exemple.bibliotheque.patterns.pret;

import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.math.BigDecimal;

public final class RegleEtudiant implements ReglePret {

    @Override
    public int dureeJours(Membre membre) {
        return 30;
    }

    @Override
    public BigDecimal penaliteParJour(Membre membre) {
        return new BigDecimal("0.10");
    }

    @Override
    public int maximumEmprunts(Membre membre) {
        return 5;
    }

    @Override
    public String nom() {
        return "étudiant";
    }
}
