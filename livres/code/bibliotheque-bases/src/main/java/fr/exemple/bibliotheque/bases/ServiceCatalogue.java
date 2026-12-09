package fr.exemple.bibliotheque.bases;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Optional;

/** Le lecteur qui decide d'ou vient la fiche : cache, base, puis index. */
public final class ServiceCatalogue implements AutoCloseable {

    private final Postgres postgres = new Postgres();
    private final CacheRedis cache = new CacheRedis();
    private final Elastic elastic = new Elastic();
    private final ObjectMapper mapper = new ObjectMapper();

    public ServiceCatalogue() throws Exception {
    }

    public Fiche fiche(String isbn) throws Exception {
        Optional<String> enCache = cache.lire(isbn);
        if (enCache.isPresent()) {
            return new Fiche(enCache.get(), "cache");
        }
        Optional<Livre> livre = postgres.parIsbn(isbn);
        if (livre.isEmpty()) {
            throw new IllegalArgumentException("livre introuvable : " + isbn);
        }
        String json = livre.get().versJson(mapper);
        cache.ecrire(isbn, json, Config.ttlCache());
        return new Fiche(json, "base");
    }

    public boolean mettreAJour(String isbn, String titre) throws Exception {
        boolean modifie = postgres.mettreAJourTitre(isbn, titre) > 0;
        if (modifie) {
            cache.invalider(isbn);
            postgres.parIsbn(isbn).ifPresent(l -> {
                try {
                    elastic.reindexer(l);
                } catch (Exception e) {
                    throw new IllegalStateException("reindexation impossible", e);
                }
            });
        }
        return modifie;
    }

    public long resynchroniser(int tailleLot) throws Exception {
        cache.vider();
        elastic.recreerIndex();
        return elastic.indexer(postgres, tailleLot);
    }

    public Etat etat() throws Exception {
        try (Oracle oracle = new Oracle()) {
            return new Etat(postgres.compter(), elastic.compter(), cache.taille(), oracle.compter());
        }
    }

    public Postgres postgres() {
        return postgres;
    }

    public CacheRedis cache() {
        return cache;
    }

    public Elastic elastic() {
        return elastic;
    }

    @Override
    public void close() throws Exception {
        postgres.close();
        cache.close();
    }

    public record Fiche(String json, String source) {
    }

    public record Etat(long postgres, long elastic, long redis, long oracle) {
    }
}
