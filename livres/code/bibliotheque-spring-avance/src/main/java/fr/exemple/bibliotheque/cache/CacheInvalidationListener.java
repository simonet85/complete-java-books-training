package fr.exemple.bibliotheque.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import fr.exemple.bibliotheque.emprunt.EmpruntEffectue;

@Component
public class CacheInvalidationListener {

    private static final Logger journal = LoggerFactory.getLogger(CacheInvalidationListener.class);

    private final CacheManager caches;

    public CacheInvalidationListener(CacheManager caches) {
        this.caches = caches;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void surEmprunt(EmpruntEffectue evenement) {
        evict("livres", evenement.isbn());
        evict("catalogue", "tous");
        journal.info("[cache] invalidation apres commit isbn={} type={}",
                evenement.isbn(), evenement.type());
    }

    private void evict(String nom, String cle) {
        Cache cache = caches.getCache(nom);
        if (cache != null) {
            cache.evict(cle);
        }
    }
}
