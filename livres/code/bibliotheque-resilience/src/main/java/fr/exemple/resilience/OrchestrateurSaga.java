package fr.exemple.resilience;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Une saga orchestrée : réserver, créer l'emprunt, prévenir. Chaque étape réussie a une
 * compensation ; si la prévention échoue, l'emprunt est annulé puis la réservation libérée.
 */
public final class OrchestrateurSaga {

    public record Resultat(boolean reussie, long reservationId, Long empruntId,
                           List<String> journal, String motif) {}

    private final BaseDonnees base;
    private final ServiceEmprunts emprunts;
    private final Adherents adherents;

    public OrchestrateurSaga(BaseDonnees base, ServiceEmprunts emprunts, Adherents adherents) {
        this.base = base;
        this.emprunts = emprunts;
        this.adherents = adherents;
    }

    public Resultat derouler(String isbn, String adherent, String contact) throws SQLException {
        BaseDonnees.Reservation reservation = base.reserver(isbn);
        List<String> journal = new ArrayList<>();
        journal.add("réservation " + reservation.id() + " : RESERVEE");
        Long empruntId = null;
        try {
            Adherents.Adherent a = adherents.chercher(adherent);
            journal.add("adhérent " + a.id() + " : " + a.nom());
            empruntId = emprunts.emprunterPourSaga(isbn, adherent);
            journal.add("emprunt " + empruntId + " : ACTIF");
            Adherents.Adherent c = adherents.chercher(contact);
            journal.add("notification " + c.id() + " : envoyée");
            base.changerStatutReservation(reservation.id(), "CONFIRMEE");
            journal.add("réservation " + reservation.id() + " : CONFIRMEE");
            return new Resultat(true, reservation.id(), empruntId, journal, null);
        } catch (Exception e) {
            journal.add("échec : " + e.getMessage());
            if (empruntId != null) {
                base.annulerEmprunt(empruntId);
                journal.add("compensation emprunt " + empruntId + " : ANNULE");
            }
            base.changerStatutReservation(reservation.id(), "ANNULEE");
            journal.add("compensation réservation " + reservation.id() + " : ANNULEE");
            return new Resultat(false, reservation.id(), empruntId, journal, e.getMessage());
        }
    }
}
