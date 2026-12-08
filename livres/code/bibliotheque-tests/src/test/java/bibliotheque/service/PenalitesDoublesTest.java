package bibliotheque.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bibliotheque.domaine.Emprunt;
import bibliotheque.domaine.Livre;
import bibliotheque.domaine.Membre;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PenalitesDoublesTest {

    private static final LocalDate LUNDI = LocalDate.of(2026, 12, 7);

    private static ServiceEmprunt service(PolitiqueRetard politique) {
        ServiceEmprunt service = new ServiceEmprunt(politique);
        service.ajouterLivre(new Livre("111", "Germinal", "Zola", "roman", 1885));
        service.ajouterLivre(new Livre("222", "Candide", "Voltaire", "conte", 1759));
        service.inscrire(new Membre(1L, "Awa", "awa@exemple.fr"));
        return service;
    }

    @Test
    void unStubFixeLaPenalite() throws Exception {
        ServiceEmprunt service = service(jours -> 2.0);
        service.emprunter("111", 1L, LUNDI);
        assertEquals(2.0, service.penalites(1L, LocalDate.of(2027, 1, 1)));
    }

    @Test
    void unEspionEnregistreLesJours() throws Exception {
        PolitiqueEspion espion = new PolitiqueEspion();
        ServiceEmprunt service = service(espion);
        Emprunt rendu = service.emprunter("111", 1L, LUNDI);
        service.emprunter("222", 1L, LUNDI);
        service.rendre(rendu.id(), LUNDI.plusDays(4));

        service.penalites(1L, LocalDate.of(2027, 1, 1));

        assertEquals(List.of(0L, 4L), espion.appels);
    }

    @Test
    void unFauxSuitUnTarifParJour() throws Exception {
        PolitiqueRetard faux = jours -> Map.of(0L, 0.0, 4L, 9.0).getOrDefault(jours, 1.0);
        ServiceEmprunt service = service(faux);
        service.emprunter("111", 1L, LUNDI);

        assertEquals(9.0, service.penalites(1L, LocalDate.of(2027, 1, 1)));
    }

    static class PolitiqueEspion implements PolitiqueRetard {
        final List<Long> appels = new ArrayList<>();

        @Override
        public double penalite(long joursDeRetard) {
            appels.add(joursDeRetard);
            return joursDeRetard * 0.5;
        }
    }
}
