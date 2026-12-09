package fr.exemple.bibliotheque.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import fr.exemple.bibliotheque.catalogue.CatalogueService;
import fr.exemple.bibliotheque.emprunt.ServiceEmprunt;
import fr.exemple.bibliotheque.planification.VerrouRedis;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.cache.type=redis")
@Testcontainers
class CacheRedisTest {

    private static final String ISBN = "9782221256107";

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7.0.0"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void proprietesRedis(DynamicPropertyRegistry proprietes) {
        proprietes.add("spring.data.redis.host", redis::getHost);
        proprietes.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private CatalogueService catalogue;
    @Autowired
    private ServiceEmprunt emprunts;
    @Autowired
    private CacheManager caches;
    @Autowired
    private StringRedisTemplate redisClient;
    @Autowired
    private VerrouRedis verrou;

    @BeforeEach
    void vider() {
        caches.getCache("livres").evict(ISBN);
        caches.getCache("catalogue").evict("tous");
        catalogue.remettreAZero();
    }

    @Test
    void serialiseEnJsonEtRelitLeRecordDepuisRedis() {
        String cle = "biblio:livres::" + ISBN;
        catalogue.parIsbn(ISBN);
        attendreCle(cle, true);
        catalogue.parIsbn(ISBN);

        assertEquals(1, catalogue.lecturesBase());
        assertTrue(redisClient.opsForValue().get(cle).contains("fr.exemple.bibliotheque.livre.LivreVue"));
    }

    @Test
    void invalideLaCleApresLeCommitDeLEmprunt() {
        String cle = "biblio:livres::" + ISBN;
        catalogue.parIsbn(ISBN);
        attendreCle(cle, true);

        var emprunt = emprunts.emprunter(ISBN, "A-002");
        attendreCle(cle, false);

        catalogue.parIsbn(ISBN);
        attendreCle(cle, true);

        emprunts.rendre(emprunt.id());
        attendreCle(cle, false);
    }

    @Test
    void unSeulClientObtientLeVerrou() {
        String cle = "biblio:verrou:test";
        String premier = verrou.acquerir(cle, Duration.ofSeconds(5));
        String second = verrou.acquerir(cle, Duration.ofSeconds(5));

        assertNotNull(premier);
        assertNull(second);
        assertTrue(verrou.liberer(cle, premier));
        assertFalse(verrou.liberer(cle, premier));
    }

    private void attendreCle(String cle, boolean presente) {
        long limite = System.nanoTime() + Duration.ofSeconds(3).toNanos();
        while (System.nanoTime() < limite) {
            if (Boolean.TRUE.equals(redisClient.hasKey(cle)) == presente) {
                return;
            }
            try {
                Thread.sleep(25);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        assertEquals(presente, Boolean.TRUE.equals(redisClient.hasKey(cle)),
                "la clé " + cle + " devrait être " + (presente ? "présente" : "absente"));
    }
}
