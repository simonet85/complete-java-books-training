package fr.exemple.bibliotheque.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import fr.exemple.bibliotheque.catalogue.CatalogueService;
import fr.exemple.bibliotheque.emprunt.ServiceEmprunt;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.cache.type=simple")
class CacheLocalTest {

    @Autowired
    private CatalogueService catalogue;
    @Autowired
    private ServiceEmprunt emprunts;
    @Autowired
    private CacheManager caches;

    @BeforeEach
    void vider() {
        caches.getCache("livres").clear();
        caches.getCache("catalogue").clear();
        catalogue.remettreAZero();
    }

    @Test
    void laDeuxiemeLectureVientDuCache() {
        catalogue.parIsbn("9782221256107");
        catalogue.parIsbn("9782221256107");

        assertEquals(1, catalogue.lecturesBase());
    }

    @Test
    void unEmpruntInvalideLeCacheApresCommit() {
        catalogue.parIsbn("9782221256107");
        catalogue.parIsbn("9782221256107");
        assertEquals(1, catalogue.lecturesBase());

        var emprunt = emprunts.emprunter("9782221256107", "A-002");
        catalogue.parIsbn("9782221256107");
        assertEquals(2, catalogue.lecturesBase());

        emprunts.rendre(emprunt.id());
        catalogue.parIsbn("9782221256107");
        assertEquals(3, catalogue.lecturesBase());
    }
}
