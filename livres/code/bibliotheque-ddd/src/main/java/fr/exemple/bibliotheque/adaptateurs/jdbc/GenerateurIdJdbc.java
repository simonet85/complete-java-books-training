package fr.exemple.bibliotheque.adaptateurs.jdbc;

import fr.exemple.bibliotheque.application.port.sortie.GenerateurId;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class GenerateurIdJdbc implements GenerateurId {

    private final Connection connexion;

    public GenerateurIdJdbc(Connection connexion) {
        this.connexion = connexion;
    }

    @Override
    public EmpruntId prochainEmprunt() {
        try (PreparedStatement p = connexion.prepareStatement("SELECT NEXT VALUE FOR emprunt_seq");
             ResultSet r = p.executeQuery()) {
            r.next();
            return EmpruntId.de(r.getLong(1));
        } catch (SQLException e) {
            throw new IllegalStateException("génération d'un identifiant d'emprunt", e);
        }
    }
}
