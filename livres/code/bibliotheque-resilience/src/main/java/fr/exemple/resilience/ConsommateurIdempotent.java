package fr.exemple.resilience;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Le doublon est normal sur un bus « au moins une fois ». La table de consommation est la
 * mémoire du consommateur : un identifiant déjà vu est acquitté sans être retraité.
 */
public final class ConsommateurIdempotent {

    public record Bilan(int traites, int ignores) {}

    private final BaseDonnees base;

    public ConsommateurIdempotent(BaseDonnees base) {
        this.base = base;
    }

    /** Vrai si l'événement a été traité, faux s'il était déjà connu. */
    public boolean traiter(BusEvenements.Evenement evenement) throws SQLException {
        if (base.dejaConsomme(evenement.evenementId())) {
            return false;
        }
        base.marquerConsomme(evenement.evenementId());
        return true;
    }

    public Bilan traiter(List<BusEvenements.Evenement> lot) throws SQLException {
        List<Boolean> resultats = new ArrayList<>();
        for (BusEvenements.Evenement evenement : lot) {
            resultats.add(traiter(evenement));
        }
        int traites = (int) resultats.stream().filter(Boolean::booleanValue).count();
        return new Bilan(traites, resultats.size() - traites);
    }
}
