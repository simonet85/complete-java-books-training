package fr.exemple.bibliotheque.livre;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import fr.exemple.bibliotheque.emprunt.EmpruntRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Une « tranche » web : seuls LivreController, la gestion des erreurs et Jackson sont chargés.
 * Pas de base de données : le repository est remplacé par une doublure Mockito.
 * @WithMockUser : la sécurité est active, chaque requête porte l'identité d'un bibliothécaire.
 */
@WebMvcTest(LivreController.class)
@WithMockUser(roles = "BIBLIOTHECAIRE")
class LivreControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    LivreRepository livres;

    @MockitoBean
    EmpruntRepository emprunts;

    @Test
    void trouve_un_livre() {
        when(livres.findByIsbn("9782070360024")).thenReturn(Optional.of(
                new Livre("9782070360024", "L'Étranger", "Albert Camus", "roman", 1942)));

        assertThat(mvc.get().uri("/livres/9782070360024"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.titre").isEqualTo("L'Étranger");
    }

    @Test
    void livre_inconnu_404() {
        when(livres.findByIsbn("0000000000000")).thenReturn(Optional.empty());

        assertThat(mvc.get().uri("/livres/0000000000000"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson().extractingPath("$.detail").isEqualTo("aucun livre avec l'ISBN 0000000000000");
    }

    @Test
    void isbn_invalide_400_sans_toucher_a_la_base() {
        assertThat(mvc.post().uri("/livres").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"isbn": "123", "titre": "Essai", "auteur": "Moi", "annee": 2026}"""))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.champs.isbn").isEqualTo("doit contenir 13 chiffres");

        verify(livres, never()).save(any());
    }
}
