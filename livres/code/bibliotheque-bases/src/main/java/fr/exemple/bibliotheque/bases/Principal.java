package fr.exemple.bibliotheque.bases;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/** Point d'entree de l'atelier : un sous-commandement par geste du livre. */
public final class Principal {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true,
                StandardCharsets.UTF_8));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true,
                StandardCharsets.UTF_8));
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "error");

        if (args.length == 0 || args[0].equals("aide")) {
            aide();
            return;
        }
        try {
            executer(args);
        } catch (Exception e) {
            System.err.println("ERREUR : " + e.getMessage());
            System.exit(1);
        }
    }

    private static void executer(String[] args) throws Exception {
        switch (args[0]) {
            case "charger-postgres" -> {
                int nombre = args.length > 1 ? Integer.parseInt(args[1]) : 200_000;
                try (Postgres pg = new Postgres()) {
                    System.out.printf("postgres : %d livres charges%n", pg.charger(nombre));
                }
            }
            case "charger-oracle" -> {
                int nombre = args.length > 1 ? Integer.parseInt(args[1]) : 48_000;
                try (Oracle oracle = new Oracle()) {
                    System.out.printf("oracle   : %d emprunts charges%n", oracle.charger(nombre));
                }
            }
            case "indexer-elastic" -> {
                int lot = args.length > 1 ? Integer.parseInt(args[1]) : 2000;
                try (Postgres pg = new Postgres()) {
                    Elastic elastic = new Elastic();
                    elastic.recreerIndex();
                    long n = elastic.indexer(pg, lot);
                    System.out.printf("elastic  : %d documents indexes%n", n);
                }
            }
            case "fiche" -> fiche(args[1]);
            case "invalider" -> {
                try (CacheRedis cache = new CacheRedis()) {
                    cache.invalider(args[1]);
                }
                System.out.println("cache    : " + args[1] + " invalide");
            }
            case "mettre-a-jour" -> {
                String isbn = args[1];
                String titre = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                try (ServiceCatalogue service = new ServiceCatalogue()) {
                    boolean modifie = service.mettreAJour(isbn, titre);
                    System.out.println("postgres : " + (modifie ? "1 ligne mise a jour" : "0 ligne"));
                    System.out.println("cache    : fiche " + isbn + " invalidee");
                    System.out.println("elastic  : document " + isbn + " reindexe");
                }
            }
            case "reindexer" -> {
                try (ServiceCatalogue service = new ServiceCatalogue()) {
                    service.postgres().parIsbn(args[1]).ifPresent(livre -> {
                        try {
                            service.elastic().reindexer(livre);
                        } catch (Exception e) {
                            throw new IllegalStateException(e);
                        }
                    });
                    System.out.println("elastic  : " + args[1] + " reindexe");
                }
            }
            case "resynchroniser" -> {
                try (ServiceCatalogue service = new ServiceCatalogue()) {
                    long n = service.resynchroniser(2000);
                    System.out.printf("elastic  : index reconstruit (%d documents)%n", n);
                    System.out.println("redis    : cache vide");
                    Etat(service);
                }
            }
            case "etat" -> {
                try (ServiceCatalogue service = new ServiceCatalogue()) {
                    Etat(service);
                }
            }
            case "structures" -> structures(args[1]);
            case "nplusun" -> nplusun();
            case "recherche" -> {
                int taille = args.length > 2 ? Integer.parseInt(args[2]) : 5;
                try (ServiceCatalogue service = new ServiceCatalogue()) {
                    System.out.println(service.elastic().rechercher(args[1], taille));
                }
            }
            case "recherche-apres" -> {
                int taille = Integer.parseInt(args[2]);
                double score = Double.parseDouble(args[3]);
                try (ServiceCatalogue service = new ServiceCatalogue()) {
                    System.out.println(service.elastic()
                            .rechercherApres(args[1], taille, score, args[4]));
                }
            }
            case "agregation" -> {
                try (ServiceCatalogue service = new ServiceCatalogue()) {
                    System.out.println(service.elastic().agreger());
                }
            }
            case "analyser" -> {
                try (ServiceCatalogue service = new ServiceCatalogue()) {
                    System.out.println(service.elastic().analyser(args[1]));
                }
            }
            default -> {
                aide();
                System.exit(2);
            }
        }
    }

    private static void fiche(String isbn) throws Exception {
        try (ServiceCatalogue service = new ServiceCatalogue()) {
            long debut = System.nanoTime();
            ServiceCatalogue.Fiche fiche = service.fiche(isbn);
            long micros = (System.nanoTime() - debut) / 1_000;
            System.out.println("source   : " + fiche.source());
            System.out.println("duree    : " + micros + " us");
            System.out.println("ttl      : " + service.cache().ttl(isbn) + " s");
            System.out.println("json     : " + fiche.json());
        }
    }

    private static void nplusun() throws Exception {
        try (Postgres pg = new Postgres()) {
            List<String> isbn = new java.util.ArrayList<>();
            try (java.sql.Statement s = pg.connexion().createStatement();
                 java.sql.ResultSet rs = s.executeQuery(
                         "SELECT isbn FROM livres ORDER BY isbn LIMIT 100")) {
                while (rs.next()) {
                    isbn.add(rs.getString(1).trim());
                }
            }
            for (int tour = 0; tour < 3; tour++) {
                long debut = System.nanoTime();
                try (java.sql.PreparedStatement ps = pg.connexion().prepareStatement(
                        "SELECT * FROM livres WHERE isbn = ?")) {
                    for (String valeur : isbn) {
                        ps.setString(1, valeur);
                        try (java.sql.ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                rs.getString("titre");
                            }
                        }
                    }
                }
                double nplusun = (System.nanoTime() - debut) / 1_000_000.0;

                debut = System.nanoTime();
                try (java.sql.PreparedStatement ps = pg.connexion().prepareStatement(
                        "SELECT * FROM livres WHERE isbn = ANY (?)")) {
                    ps.setArray(1, pg.connexion().createArrayOf("varchar", isbn.toArray()));
                    try (java.sql.ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            rs.getString("titre");
                        }
                    }
                }
                double une = (System.nanoTime() - debut) / 1_000_000.0;
                System.out.printf("tour %d : 100 requetes %.1f ms | 1 requete %.1f ms%n",
                        tour + 1, nplusun, une);
            }
        }
    }

    private static void structures(String isbn) throws Exception {
        try (ServiceCatalogue service = new ServiceCatalogue()) {
            Livre livre = service.postgres().parIsbn(isbn)
                    .orElseThrow(() -> new IllegalArgumentException("livre introuvable : " + isbn));
            service.cache().structures(livre);
            System.out.println("hash     : livre:" + isbn + " -> " + livre.titre()
                    + " (" + livre.annee() + ")");
            String recents = service.cache().nouveautes(3).stream()
                    .map(v -> v.getValue() + "=" + (long) v.getScore())
                    .collect(java.util.stream.Collectors.joining(", "));
            System.out.println("zset     : " + CleCache.NOUVEAUTES + " -> " + recents);
            List<String> genres = service.cache().genres();
            genres.sort(String::compareTo);
            System.out.println("set      : " + CleCache.GENRES + " -> " + genres);
        }
    }

    private static void Etat(ServiceCatalogue service) throws Exception {
        ServiceCatalogue.Etat etat = service.etat();
        System.out.printf("postgres : %d livres%n", etat.postgres());
        System.out.printf("elastic  : %d documents%n", etat.elastic());
        System.out.printf("redis    : %d cles%n", etat.redis());
        System.out.printf("oracle   : %d emprunts%n", etat.oracle());
    }

    private static void aide() {
        System.out.println("""
                Atelier des bases de donnees avancees
                  charger-postgres [n]       cree la table et charge n livres (200000 par defaut)
                  charger-oracle [n]         cree la table partitionnee et charge n emprunts
                  indexer-elastic [lot]      reconstruit l'index Elasticsearch depuis PostgreSQL
                  fiche <isbn>               lit la fiche (cache, sinon base) et affiche la source
                  invalider <isbn>           supprime la fiche du cache
                  mettre-a-jour <isbn> <titre...>
                  reindexer <isbn>           remet le document Elasticsearch a jour
                  resynchroniser             reconstruit l'index et vide le cache
                  etat                       compte les lignes et documents des quatre moteurs
                  structures <isbn>          alimente hash, zset et set dans Redis
                  nplusun                     compare 100 lectures unitaires et une lecture groupee
                  recherche <texte> [n]      interroge Elasticsearch
                  recherche-apres <texte> <n> <score> <isbn>
                  agregation                 agrege les genres et les annees
                  analyser <texte>           montre l'analyse francais d'Elasticsearch
                """);
    }

    private Principal() {
    }
}
