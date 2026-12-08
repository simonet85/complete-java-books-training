package fr.exemple.bibliotheque.adaptateurs.jdbc;

import fr.exemple.bibliotheque.application.port.sortie.DepotAdherents;
import fr.exemple.bibliotheque.domaine.adherent.Adherent;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.adherent.Formule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class DepotAdherentsJdbc implements DepotAdherents {

    private final Connection connexion;

    public DepotAdherentsJdbc(Connection connexion) {
        this.connexion = connexion;
    }

    @Override
    public void enregistrer(Adherent adherent) {
        String sql = "MERGE INTO adherent (id, nom, email, formule, actif) KEY(id) VALUES (?,?,?,?,?)";
        try (PreparedStatement p = connexion.prepareStatement(sql)) {
            p.setString(1, adherent.id().valeur());
            p.setString(2, adherent.nom());
            p.setString(3, adherent.email());
            p.setString(4, adherent.formule().name());
            p.setBoolean(5, adherent.actif());
            p.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("écriture de l'adhérent " + adherent.id(), e);
        }
    }

    @Override
    public Optional<Adherent> parId(AdherentId id) {
        try (PreparedStatement p = connexion.prepareStatement(
                "SELECT id, nom, email, formule, actif FROM adherent WHERE id = ?")) {
            p.setString(1, id.valeur());
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? Optional.of(mapper(r)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("lecture de l'adhérent " + id, e);
        }
    }

    @Override
    public List<Adherent> tous() {
        List<Adherent> adherents = new ArrayList<>();
        try (PreparedStatement p = connexion.prepareStatement(
                "SELECT id, nom, email, formule, actif FROM adherent ORDER BY id");
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                adherents.add(mapper(r));
            }
            return adherents;
        } catch (SQLException e) {
            throw new IllegalStateException("lecture des adhérents", e);
        }
    }

    private static Adherent mapper(ResultSet r) throws SQLException {
        return new Adherent(new AdherentId(r.getString("id")), r.getString("nom"),
                r.getString("email"), Formule.valueOf(r.getString("formule")), r.getBoolean("actif"));
    }
}
