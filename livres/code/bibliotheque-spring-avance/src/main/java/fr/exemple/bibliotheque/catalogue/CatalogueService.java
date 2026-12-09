package fr.exemple.bibliotheque.catalogue;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.exemple.bibliotheque.aop.Surveille;
import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.livre.Livre;
import fr.exemple.bibliotheque.livre.LivreRepository;
import fr.exemple.bibliotheque.livre.LivreVue;

@Service
public class CatalogueService {

    private final LivreRepository livres;
    private final AtomicLong lecturesBase = new AtomicLong();

    public CatalogueService(LivreRepository livres) {
        this.livres = livres;
    }

    @Cacheable(cacheNames = "livres", key = "#isbn")
    @Surveille("catalogue.parIsbn")
    @Transactional(readOnly = true)
    public LivreVue parIsbn(String isbn) {
        lecturesBase.incrementAndGet();
        Livre livre = livres.findById(isbn)
                .orElseThrow(() -> new RegleMetierException("LIVRE_INTROUVABLE",
                        "Aucun livre avec l'ISBN " + isbn));
        return new LivreVue(livre.getIsbn(), livre.getTitre(), livre.getAuteur(),
                livre.getExemplaires(), livre.getDisponibles());
    }

    @Cacheable(cacheNames = "catalogue", key = "'tous'")
    @Transactional(readOnly = true)
    public List<LivreVue> tous() {
        lecturesBase.incrementAndGet();
        return livres.findAllByOrderByIsbnAsc().stream()
                .map(l -> new LivreVue(l.getIsbn(), l.getTitre(), l.getAuteur(),
                        l.getExemplaires(), l.getDisponibles()))
                .toList();
    }

    public long lecturesBase() {
        return lecturesBase.get();
    }

    public void remettreAZero() {
        lecturesBase.set(0);
    }
}
