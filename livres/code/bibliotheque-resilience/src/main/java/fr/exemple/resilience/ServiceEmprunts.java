package fr.exemple.resilience;

import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public final class ServiceEmprunts {

    public record ResultatIdempotent(boolean nouveau, BaseDonnees.Emprunt emprunt) {}

    private final BaseDonnees base;

    public ServiceEmprunts(BaseDonnees base) {
        this.base = base;
    }

    /**
     * La clé est la barrière : un rejeu renvoie l'emprunt existant au lieu d'en créer un second.
     * L'unicité en base protège aussi deux appels concurrents.
     */
    public ResultatIdempotent emprunterIdempotent(String cle, String isbn, String adherent) throws SQLException {
        Optional<BaseDonnees.Emprunt> existant = base.empruntParCle(cle);
        if (existant.isPresent()) {
            return new ResultatIdempotent(false, existant.get());
        }
        try {
            return new ResultatIdempotent(true, base.insererEmprunt(cle, isbn, adherent));
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                return new ResultatIdempotent(false, base.empruntParCle(cle).orElseThrow());
            }
            throw e;
        }
    }

    /** Emprunt et événement outbox dans une seule transaction. */
    public long emprunterAvecOutbox(String isbn, String adherent) throws SQLException {
        String evenementId = UUID.randomUUID().toString();
        return base.creerEmpruntAvecEvenement(
                isbn, adherent, Evenements.EMPRUNT_CREE,
                id -> Evenements.empruntCree(id, isbn, adherent), evenementId);
    }

    public long emprunterPourSaga(String isbn, String adherent) throws SQLException {
        return base.insererEmprunt("saga-" + UUID.randomUUID(), isbn, adherent).id();
    }
}
