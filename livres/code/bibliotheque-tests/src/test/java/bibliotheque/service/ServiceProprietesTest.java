package bibliotheque.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bibliotheque.domaine.Emprunt;
import bibliotheque.domaine.Livre;
import bibliotheque.domaine.Membre;
import java.time.LocalDate;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.time.api.constraints.DateRange;
import net.jqwik.api.constraints.IntRange;

class ServiceProprietesTest {

    private static ServiceEmprunt service() {
        ServiceEmprunt service = new ServiceEmprunt(PolitiqueRetard.STANDARD);
        service.ajouterLivre(new Livre("111", "Germinal", "Zola", "roman", 1885));
        service.ajouterLivre(new Livre("222", "Candide", "Voltaire", "conte", 1759));
        service.ajouterLivre(new Livre("333", "Nana", "Zola", "roman", 1880));
        service.ajouterLivre(new Livre("444", "Zadig", "Voltaire", "conte", 1747));
        service.inscrire(new Membre(1L, "Awa", "awa@exemple.fr"));
        return service;
    }

    @Property
    void unLivreRenduEstToujoursDisponible(
            @ForAll @DateRange(min = "2026-01-01", max = "2027-12-31") LocalDate date,
            @ForAll @IntRange(min = 0, max = 30) int jours) throws Exception {
        ServiceEmprunt service = service();
        Emprunt emprunt = service.emprunter("111", 1L, date);
        service.rendre(emprunt.id(), date.plusDays(jours));
        assertTrue(service.estDisponible("111"));
    }

    @Property
    void laLimiteDeTroisEmpruntsEstRespectee(
            @ForAll @DateRange(min = "2026-01-01", max = "2027-12-31") LocalDate date) throws Exception {
        ServiceEmprunt service = service();
        service.emprunter("111", 1L, date);
        service.emprunter("222", 1L, date);
        service.emprunter("333", 1L, date);
        assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter("444", 1L, date));
    }

    @Property
    void lesPenalitesSontToujoursPositives(
            @ForAll @DateRange(min = "2026-01-01", max = "2027-12-31") LocalDate date,
            @ForAll @DateRange(min = "2026-01-01", max = "2027-12-31") LocalDate aujourdhui) throws Exception {
        ServiceEmprunt service = service();
        service.emprunter("111", 1L, date);
        assertTrue(service.penalites(1L, aujourdhui) >= 0);
    }
}
