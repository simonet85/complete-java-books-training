package fr.exemple.bibliotheque.adaptateurs.jdbc;

import fr.exemple.bibliotheque.application.port.sortie.DepotEmprunts;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.emprunt.Emprunt;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;
import fr.exemple.bibliotheque.domaine.emprunt.Periode;
import fr.exemple.bibliotheque.domaine.livre.Isbn;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class DepotEmpruntsJdbc implements DepotEmprunts {

    private static final String COLONNES =
            "id, isbn, adherent_id, numero, debut, fin_prevue, retour";

    private final Connection connexion;

    public DepotEmpruntsJdbc(Connection connexion) {
        this.connexion = connexion;
    }

    @Override
    public void enregistrer(Emprunt emprunt) {
        String sql = "MERGE INTO emprunt (" + COLONNES + ") KEY(id) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement p = connexion.prepareStatement(sql)) {
            p.setLong(1, emprunt.id().valeur());
            p.setString(2, emprunt.isbn().valeur());
            p.setString(3, emprunt.adherent().valeur());
            p.setInt(4, emprunt.numeroExemplaire());
            p.setDate(5, Date.valueOf(emprunt.periode().debut()));
            p.setDate(6, Date.valueOf(emprunt.periode().finPrevue()));
            p.setDate(7, emprunt.retour() == null ? null : Date.valueOf(emprunt.retour()));
            p.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("écriture de l'emprunt " + emprunt.id(), e);
        }
    }

    @Override
    public Optional<Emprunt> parId(EmpruntId id) {
        try (PreparedStatement p = connexion.prepareStatement(
                "SELECT " + COLONNES + " FROM emprunt WHERE id = ?")) {
            p.setLong(1, id.valeur());
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? Optional.of(mapper(r)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("lecture de l'emprunt " + id, e);
        }
    }

    @Override
    public List<Emprunt> actifsPour(Isbn isbn) {
        return liste("SELECT " + COLONNES + " FROM emprunt WHERE isbn = ? AND retour IS NULL ORDER BY id",
                isbn.valeur());
    }

    @Override
    public List<Emprunt> actifsPour(AdherentId adherent) {
        return liste("SELECT " + COLONNES + " FROM emprunt WHERE adherent_id = ? AND retour IS NULL ORDER BY id",
                adherent.valeur());
    }

    @Override
    public List<Emprunt> historiquePour(AdherentId adherent) {
        return liste("SELECT " + COLONNES + " FROM emprunt WHERE adherent_id = ? ORDER BY id",
                adherent.valeur());
    }

    private List<Emprunt> liste(String sql, String valeur) {
        List<Emprunt> emprunts = new ArrayList<>();
        try (PreparedStatement p = connexion.prepareStatement(sql)) {
            p.setString(1, valeur);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    emprunts.add(mapper(r));
                }
            }
            return emprunts;
        } catch (SQLException e) {
            throw new IllegalStateException("lecture des emprunts", e);
        }
    }

    @Override
    public long compterActifs(Isbn isbn) {
        try (PreparedStatement p = connexion.prepareStatement(
                "SELECT COUNT(*) FROM emprunt WHERE isbn = ? AND retour IS NULL")) {
            p.setString(1, isbn.valeur());
            try (ResultSet r = p.executeQuery()) {
                r.next();
                return r.getLong(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("comptage des emprunts", e);
        }
    }

    @Override
    public List<Emprunt> tous() {
        List<Emprunt> emprunts = new ArrayList<>();
        try (PreparedStatement p = connexion.prepareStatement(
                "SELECT " + COLONNES + " FROM emprunt ORDER BY id");
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                emprunts.add(mapper(r));
            }
            return emprunts;
        } catch (SQLException e) {
            throw new IllegalStateException("lecture des emprunts", e);
        }
    }

    private static Emprunt mapper(ResultSet r) throws SQLException {
        Date retour = r.getDate("retour");
        return Emprunt.reconstituer(new EmpruntId(r.getLong("id")),
                new Isbn(r.getString("isbn")), new AdherentId(r.getString("adherent_id")),
                r.getInt("numero"),
                new Periode(r.getDate("debut").toLocalDate(), r.getDate("fin_prevue").toLocalDate()),
                retour == null ? null : retour.toLocalDate());
    }
}
