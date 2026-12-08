package bibliotheque.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import bibliotheque.domaine.Livre;
import bibliotheque.domaine.Membre;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServiceEmpruntMockitoTest {

    private static final LocalDate LUNDI = LocalDate.of(2026, 12, 7);

    @Mock
    PolitiqueRetard politique;

    @InjectMocks
    ServiceEmprunt service;

    @BeforeEach
    void preparer() {
        service.ajouterLivre(new Livre("111", "Germinal", "Zola", "roman", 1885));
        service.ajouterLivre(new Livre("222", "Candide", "Voltaire", "conte", 1759));
        service.inscrire(new Membre(1L, "Awa", "awa@exemple.fr"));
    }

    @Test
    void leServiceAppelleLaPolitiqueAvecLeBonRetard() throws Exception {
        service.emprunter("111", 1L, LUNDI);
        service.penalites(1L, LocalDate.of(2027, 1, 1));
        verify(politique).penalite(4L);
    }

    @Test
    void unCapteurRelitLArgument() throws Exception {
        when(politique.penalite(4L)).thenReturn(2.0);
        service.emprunter("111", 1L, LUNDI);

        assertEquals(2.0, service.penalites(1L, LocalDate.of(2027, 1, 1)));

        ArgumentCaptor<Long> capteur = ArgumentCaptor.forClass(Long.class);
        verify(politique).penalite(capteur.capture());
        assertEquals(4L, capteur.getValue());
    }

    @Test
    void deuxEmpruntsFontDeuxAppels() throws Exception {
        when(politique.penalite(anyLong())).thenReturn(1.0);
        service.emprunter("111", 1L, LUNDI);
        service.emprunter("222", 1L, LUNDI);

        assertEquals(2.0, service.penalites(1L, LocalDate.of(2027, 1, 1)));
        verify(politique, times(2)).penalite(anyLong());
    }
}
