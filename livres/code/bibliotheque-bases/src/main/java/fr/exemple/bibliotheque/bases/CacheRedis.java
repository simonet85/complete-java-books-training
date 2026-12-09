package fr.exemple.bibliotheque.bases;

import io.lettuce.core.RedisClient;
import io.lettuce.core.ScoredValue;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Le cache et les structures d'index : Redis. */
public final class CacheRedis implements AutoCloseable {

    private final RedisClient client;
    private final StatefulRedisConnection<String, String> connexion;
    private final RedisCommands<String, String> commandes;

    public CacheRedis() {
        this.client = RedisClient.create(Config.redis());
        this.connexion = client.connect();
        this.commandes = connexion.sync();
    }

    public Optional<String> lire(String isbn) {
        return Optional.ofNullable(commandes.get(CleCache.cle(isbn)));
    }

    public void ecrire(String isbn, String json, int ttlSecondes) {
        commandes.setex(CleCache.cle(isbn), ttlSecondes, json);
    }

    public void invalider(String isbn) {
        commandes.del(CleCache.cle(isbn));
    }

    public long ttl(String isbn) {
        return commandes.ttl(CleCache.cle(isbn));
    }

    public long taille() {
        return commandes.dbsize();
    }

    public String info(String section) {
        return commandes.info(section);
    }

    public void vider() {
        commandes.flushdb();
    }

    public void structures(Livre livre) {
        Map<String, String> champs = new LinkedHashMap<>();
        champs.put("titre", livre.titre());
        champs.put("auteur", livre.auteur());
        champs.put("annee", Integer.toString(livre.annee()));
        commandes.hset("livre:" + livre.isbn(), champs);
        commandes.zadd(CleCache.NOUVEAUTES, livre.annee(), livre.isbn());
        commandes.sadd(CleCache.GENRES, livre.genre());
    }

    public List<ScoredValue<String>> nouveautes(int nombre) {
        return commandes.zrevrangeWithScores(CleCache.NOUVEAUTES, 0, nombre - 1);
    }

    public List<String> genres() {
        return new java.util.ArrayList<>(commandes.smembers(CleCache.GENRES));
    }

    @Override
    public void close() {
        connexion.close();
        client.shutdown();
    }
}
