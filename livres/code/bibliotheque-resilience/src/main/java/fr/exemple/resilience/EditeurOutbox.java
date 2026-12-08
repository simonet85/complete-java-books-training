package fr.exemple.resilience;

import java.sql.SQLException;
import java.util.List;

/**
 * Publie les lignes de l'outbox dans l'ordre, puis les marque publiées. Entre les deux, un
 * arrêt brutal provoque un doublon, jamais une perte : le consommateur doit être idempotent.
 */
public final class EditeurOutbox {

    public record Bilan(int publies, int restants) {}

    private final BaseDonnees base;
    private final BusEvenements bus;

    public EditeurOutbox(BaseDonnees base, BusEvenements bus) {
        this.base = base;
        this.bus = bus;
    }

    public Bilan publierLot(int maximum) throws Exception {
        List<BaseDonnees.EvenementOutbox> lot = base.outboxNonPublies(maximum);
        for (BaseDonnees.EvenementOutbox ligne : lot) {
            bus.publier(new BusEvenements.Evenement(ligne.evenementId(), ligne.type(), ligne.payload()));
            base.marquerPublie(ligne.id());
        }
        return new Bilan(lot.size(), restants());
    }

    public int restants() throws SQLException {
        return base.outboxNonPublies(Integer.MAX_VALUE).size();
    }
}
