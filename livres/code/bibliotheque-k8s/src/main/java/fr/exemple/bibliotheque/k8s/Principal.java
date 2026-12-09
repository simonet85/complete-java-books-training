package fr.exemple.bibliotheque.k8s;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/** Le service de la bibliothèque pour l'atelier Kubernetes : catalogue, sondes et charge CPU. */
public final class Principal {

    private static final Etat ETAT = new Etat();
    private static final String VERSION = System.getenv().getOrDefault("BIBLIOTHEQUE_VERSION", "1.0");

    private Principal() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("export")) {
            exporter();
            return;
        }
        if (args.length > 0 && args[0].equals("echec")) {
            System.err.println("export impossible : la source est indisponible");
            System.exit(2);
        }

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer serveur = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        serveur.createContext("/sante", e -> sonde(e, ETAT.vivant(), "liveness"));
        serveur.createContext("/pret", e -> sonde(e, ETAT.pret(), "readiness"));
        serveur.createContext("/panne", e -> basculer(e, false));
        serveur.createContext("/panne-totale", e -> basculer(e, true));
        serveur.createContext("/retour", e -> {
            ETAT.retour();
            repondre(e, 200, Json.objet("etat", Json.chaine("ok"), "message", Json.chaine("service de nouveau pret")));
        });
        serveur.createContext("/version", Principal::version);
        serveur.createContext("/livres", e -> repondre(e, 200, Catalogue.json()));
        serveur.createContext("/travail", Principal::travail);
        serveur.setExecutor(Executors.newFixedThreadPool(8));
        serveur.start();

        System.out.println("bibliotheque-k8s " + VERSION + " demarre sur le port " + port
                + " (pod " + hote() + ", " + adresse() + ")");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("arret du service " + hote());
            serveur.stop(0);
        }));
    }

    private static void exporter() throws IOException {
        String dossier = System.getenv().getOrDefault("EXPORT_DIR", "/export");
        String fichier = Catalogue.exporter(Path.of(dossier));
        System.out.println("exporte " + Catalogue.LIVRES.size() + " livres vers " + fichier);
        System.out.println("instant " + Instant.now());
    }

    private static void sonde(HttpExchange e, boolean ok, String nom) throws IOException {
        String corps = Json.objet("etat", Json.chaine(ok ? "ok" : "ko"), "sonde", Json.chaine(nom),
                "pod", Json.chaine(hote()));
        repondre(e, ok ? 200 : 503, corps);
    }

    private static void basculer(HttpExchange e, boolean totale) throws IOException {
        if (totale) {
            ETAT.panneTotale();
        } else {
            ETAT.panneDePreparation();
        }
        String quoi = totale ? "panne-totale" : "panne";
        System.out.println("bascule " + quoi + " demandee sur " + hote());
        repondre(e, 200, Json.objet("etat", Json.chaine("bascule"), "mode", Json.chaine(quoi),
                "pod", Json.chaine(hote())));
    }

    private static void version(HttpExchange e) throws IOException {
        String corps = Json.objet("version", Json.chaine(VERSION), "pod", Json.chaine(hote()),
                "adresse", Json.chaine(adresse()), "depuis", Json.chaine(Instant.now().toString()));
        repondre(e, 200, corps);
    }

    private static void travail(HttpExchange e) throws IOException {
        Map<String, String> parametres = parametres(e.getRequestURI());
        long duree = Travaux.duree(parametres.get("ms"));
        Travaux.occuper(duree);
        repondre(e, 200, Json.objet("travail", Json.chaine("termine"), "ms", Long.toString(duree),
                "pod", Json.chaine(hote()), "resultat", Double.toString(Travaux.resultat())));
    }

    private static Map<String, String> parametres(URI uri) {
        Map<String, String> sortie = new HashMap<>();
        String requete = uri.getRawQuery();
        if (requete == null || requete.isBlank()) {
            return sortie;
        }
        for (String morceau : requete.split("&")) {
            int egal = morceau.indexOf('=');
            if (egal > 0) {
                sortie.put(morceau.substring(0, egal), morceau.substring(egal + 1));
            }
        }
        return sortie;
    }

    private static String hote() {
        String nom = System.getenv("HOSTNAME");
        return nom == null || nom.isBlank() ? "local" : nom;
    }

    private static String adresse() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "inconnue";
        }
    }

    private static void repondre(HttpExchange e, int code, String corps) throws IOException {
        byte[] octets = corps.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        e.sendResponseHeaders(code, octets.length);
        try (OutputStream sortie = e.getResponseBody()) {
            sortie.write(octets);
        }
    }
}
