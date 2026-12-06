package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BibliothequeTest {

    static final String PETIT_PRINCE = "9782070612758";
    static final String ETRANGER = "9782070360024";
    static final LocalDate LE_1ER_DECEMBRE = LocalDate.of(2026, 12, 1);

    Bibliotheque bibliotheque;

    @BeforeEach
    void preparer() {
        bibliotheque = new Bibliotheque();
        bibliotheque.ajouter(new Livre(PETIT_PRINCE, "Le Petit Prince", "Antoine de Saint-Exupéry", 2));
        bibliotheque.ajouter(new Livre(ETRANGER, "L'Étranger", "Albert Camus", 1));
        bibliotheque.inscrire(new Adherent("A001", "Awa"));
        bibliotheque.inscrire(new Adherent("A002", "Koffi"));
    }

    @Test
    void unEmpruntDure21Jours() {
        Emprunt emprunt = bibliotheque.emprunter(PETIT_PRINCE, "A001", LE_1ER_DECEMBRE);
        assertEquals(LocalDate.of(2026, 12, 22), emprunt.retourPrevu());
        assertEquals(1, bibliotheque.disponibles(PETIT_PRINCE));
    }

    @Test
    void onNePeutPasEmprunterUnLivreSansExemplaireDisponible() {
        bibliotheque.emprunter(ETRANGER, "A001", LE_1ER_DECEMBRE);
        var erreur = assertThrows(EmpruntImpossibleException.class,
                () -> bibliotheque.emprunter(ETRANGER, "A002", LE_1ER_DECEMBRE));
        assertEquals("plus d'exemplaire disponible : L'Étranger", erreur.getMessage());
    }

    @Test
    void troisEmpruntsAuMaximum() {
        bibliotheque.ajouter(new Livre("9782253010692", "Les Misérables", "Victor Hugo", 1));
        bibliotheque.ajouter(new Livre("9782070413119", "Notre-Dame de Paris", "Victor Hugo", 1));
        bibliotheque.emprunter(PETIT_PRINCE, "A001", LE_1ER_DECEMBRE);
        bibliotheque.emprunter(ETRANGER, "A001", LE_1ER_DECEMBRE);
        bibliotheque.emprunter("9782253010692", "A001", LE_1ER_DECEMBRE);
        assertThrows(EmpruntImpossibleException.class,
                () -> bibliotheque.emprunter("9782070413119", "A001", LE_1ER_DECEMBRE));
    }

    @Test
    void rendreRemetLExemplaireEnRayon() {
        bibliotheque.emprunter(ETRANGER, "A001", LE_1ER_DECEMBRE);
        bibliotheque.rendre(ETRANGER, "A001", LE_1ER_DECEMBRE.plusDays(10));
        assertEquals(1, bibliotheque.disponibles(ETRANGER));
    }

    @Test
    void unEmpruntNonRenduApresLaDatePrevueEstEnRetard() {
        bibliotheque.emprunter(PETIT_PRINCE, "A002", LE_1ER_DECEMBRE);
        assertEquals(1, bibliotheque.enRetard(LocalDate.of(2026, 12, 25)).size());
        assertEquals(3, bibliotheque.enRetard(LocalDate.of(2026, 12, 25)).get(0)
                .joursDeRetard(LocalDate.of(2026, 12, 25)));
    }

    @Test
    void unAdherentEnRetardNePeutPlusEmprunter() {
        bibliotheque.emprunter(PETIT_PRINCE, "A002", LE_1ER_DECEMBRE);
        LocalDate apres = LocalDate.of(2026, 12, 28);
        assertTrue(bibliotheque.aUnRetard("A002", apres));
        assertThrows(EmpruntImpossibleException.class,
                () -> bibliotheque.emprunter(ETRANGER, "A002", apres));
        assertFalse(bibliotheque.aUnRetard("A001", apres));
    }
}
