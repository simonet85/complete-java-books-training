package fr.exemple.bibliotheque.demo;

import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.exemple.bibliotheque.catalogue.CatalogueService;
import fr.exemple.bibliotheque.emprunt.EmpruntVue;
import fr.exemple.bibliotheque.emprunt.ServiceEmprunt;
import fr.exemple.bibliotheque.livre.LivreVue;

@RestController
@RequestMapping("/demo/cache")
public class DemoCacheControleur {

    private final CatalogueService catalogue;
    private final ServiceEmprunt emprunts;
    private final CacheManager caches;

    public DemoCacheControleur(CatalogueService catalogue, ServiceEmprunt emprunts, CacheManager caches) {
        this.catalogue = catalogue;
        this.emprunts = emprunts;
        this.caches = caches;
    }

    @GetMapping("/{isbn}")
    public BilanCache lireDeuxFois(@PathVariable String isbn) {
        evict("livres", isbn);
        long avant = catalogue.lecturesBase();
        LivreVue premier = catalogue.parIsbn(isbn);
        attendreCache(isbn, true);
        LivreVue second = catalogue.parIsbn(isbn);
        return new BilanCache(premier, second, catalogue.lecturesBase() - avant);
    }

    @GetMapping("/invalidation")
    public BilanInvalidation invaliderParEmprunt() {
        String isbn = "9782221256107";
        evict("livres", isbn);
        long avant = catalogue.lecturesBase();

        catalogue.parIsbn(isbn);
        catalogue.parIsbn(isbn);
        long apresDeuxLectures = catalogue.lecturesBase() - avant;

        EmpruntVue emprunt = emprunts.emprunter(isbn, "A-001");
        attendreCache(isbn, false);
        catalogue.parIsbn(isbn);
        long apresEmprunt = catalogue.lecturesBase() - avant;

        emprunts.rendre(emprunt.id());
        attendreCache(isbn, false);
        boolean enCacheApresRetour = caches.getCache("livres").get(isbn) != null;
        catalogue.parIsbn(isbn);
        long apresRetour = catalogue.lecturesBase() - avant;

        return new BilanInvalidation(isbn, emprunt.id(), apresDeuxLectures, apresEmprunt,
                enCacheApresRetour, apresRetour);
    }

    private void evict(String nom, String cle) {
        var cache = caches.getCache(nom);
        if (cache != null) {
            cache.evict(cle);
        }
    }

    private void attendreCache(String isbn, boolean presente) {
        var cache = caches.getCache("livres");
        long limite = System.nanoTime() + 2_000_000_000L;
        while (cache != null && (cache.get(isbn) != null) != presente && System.nanoTime() < limite) {
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public record BilanCache(LivreVue premier, LivreVue second, long lecturesBase) {
    }

    public record BilanInvalidation(String isbn, Long emprunt, long lecturesApresDeuxLectures,
            long lecturesApresEmprunt, boolean enCacheApresRetour, long lecturesApresRetour) {
    }
}
