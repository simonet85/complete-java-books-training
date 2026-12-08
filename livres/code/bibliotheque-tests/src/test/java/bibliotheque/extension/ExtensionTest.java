package bibliotheque.extension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bibliotheque.domaine.Emprunt;
import bibliotheque.service.ServiceEmprunt;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

@ExtendWith(JeuDeDonneesExtension.class)
class ExtensionTest {

    @RegisterExtension
    static final JournalExtension JOURNAL = new JournalExtension();

    @Test
    void empruntAvecJeuDeDonnees(ServiceEmprunt service) throws Exception {
        Emprunt emprunt = service.emprunter("111", 1L, LocalDate.of(2026, 12, 7));
        assertEquals(LocalDate.of(2026, 12, 28), emprunt.finPrevue());
    }

    @Test
    @Timeout(2)
    void leServiceRepondSansAttendre(ServiceEmprunt service) {
        assertTrue(service.estDisponible("222"));
    }
}
