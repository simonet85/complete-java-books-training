package fr.exemple.bibliotheque.bases;

import java.util.Map;

/** Adresses de l'atelier, surchargeables par l'environnement. */
public final class Config {

    private Config() {
    }

    public static String valeur(String nom, String defaut) {
        String v = System.getenv(nom);
        return v == null || v.isBlank() ? defaut : v;
    }

    public static String postgres() {
        return valeur("PG_URL", "jdbc:postgresql://127.0.0.1:17432/bibliotheque");
    }

    public static String postgresUtilisateur() {
        return valeur("PG_USER", "bibliotheque");
    }

    public static String postgresMotDePasse() {
        return valeur("PG_PASSWORD", "bibliotheque");
    }

    public static String oracle() {
        return valeur("ORACLE_URL", "jdbc:oracle:thin:@//127.0.0.1:1523/XEPDB1");
    }

    public static String oracleUtilisateur() {
        return valeur("ORACLE_USER", "bases");
    }

    public static String oracleMotDePasse() {
        return valeur("ORACLE_PASSWORD", "bases");
    }

    public static String redis() {
        return valeur("REDIS_URL", "redis://127.0.0.1:16381");
    }

    public static String elastic() {
        return valeur("ES_URL", "http://127.0.0.1:17200");
    }

    public static int ttlCache() {
        return Integer.parseInt(valeur("CACHE_TTL", "300"));
    }

    static Map<String, String> resume() {
        return Map.of(
                "postgres", postgres(),
                "oracle", oracle(),
                "redis", redis(),
                "elastic", elastic());
    }
}
