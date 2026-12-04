package fr.exemple.bibliotheque.membres;

import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RolesTest {

    @Test
    void unePersonneDeuxRoles() {
        Personne awa = new Personne("Awa Koné", "awa@exemple.fr");
        Membre membre = new Membre("C-001", awa, LocalDate.of(2026, 12, 1));
        Bibliothecaire agent = new Bibliothecaire("B-07", awa);

        assertSame(membre.personne(), agent.personne());   // une seule personne, deux « chapeaux »
    }
}
