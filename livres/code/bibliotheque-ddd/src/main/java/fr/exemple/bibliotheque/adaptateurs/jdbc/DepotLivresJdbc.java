package fr.exemple.bibliotheque.adaptateurs.jdbc;

import fr.exemple.bibliotheque.application.port.sortie.DepotLivres;
import fr.exemple.bibliotheque.domaine.livre.Isbn;
import fr.exemple.bibliotheque.domaine.livre.Livre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class DepotLivresJdbc implements DepotLivres {

    private final Connection connexion;

    public DepotLivresJdbc(Connection connexion) {
        this.connexion = connexion;
    }

    @Override
    public void enregistrer(Livre livre) {
        String sql = "MERGE INTO livre (isbn, titre, auteur, genre, exemplaires) KEY(isbn) VALUES (?,?,?,?,?)";
        try (PreparedStatement p = connexion.prepareStatement(sql)) {
            p.setString(1, livre.isbn().valeur());
            p.setString(2, livre.titre());
            p.setString(3, livre.auteur());
            p.setString(4, livre.genre());
            p.setInt(5, livre.exemplaires());
            p.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("écriture du livre " + livre.isbn(), e);
        }
    }

    @Override
    public Optional<Livre> parIsbn(Isbn isbn) {
        return lire("SELECT isbn, titre, auteur, genre, exemplaires FROM livre WHERE isbn = ?",
                isbn.valeur(), false);
    }

    @Override
    public Optional<Livre> parIsbnVerrouille(Isbn isbn) {
        return lire("SELECT isbn, titre, auteur, genre, exemplaires FROM livre WHERE isbn = ? FOR UPDATE",
                isbn.valeur(), true);
    }

    private Optional<Livre> lire(String sql, String isbn, boolean verrou) {
        try (PreparedStatement p = connexion.prepareStatement(sql)) {
            p.setString(1, isbn);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? Optional.of(mapper(r)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("lecture du livre " + isbn, e);
        }
    }

    @Override
    public List<Livre> tous() {
        List<Livre> livres = new ArrayList<>();
        try (PreparedStatement p = connexion.prepareStatement(
                "SELECT isbn, titre, auteur, genre, exemplaires FROM livre ORDER BY isbn");
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                livres.add(mapper(r));
            }
            return livres;
        } catch (SQLException e) {
            throw new IllegalStateException("lecture du catalogue", e);
        }
    }

    private static Livre mapper(ResultSet r) throws SQLException {
        return new Livre(new Isbn(r.getString("isbn")), r.getString("titre"),
                r.getString("auteur"), r.getString("genre"), r.getInt("exemplaires"));
    }
}
