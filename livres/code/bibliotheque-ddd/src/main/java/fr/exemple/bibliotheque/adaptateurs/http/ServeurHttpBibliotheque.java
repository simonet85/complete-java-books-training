package fr.exemple.bibliotheque.adaptateurs.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import fr.exemple.bibliotheque.application.port.entree.ConsulterEmprunts;
import fr.exemple.bibliotheque.application.port.entree.EmprunterLivre;
import fr.exemple.bibliotheque.application.port.entree.InscrireAdherent;
import fr.exemple.bibliotheque.application.port.entree.RendreLivre;
import fr.exemple.bibliotheque.application.port.sortie.Horloge;
import fr.exemple.bibliotheque.application.resultat.EmpruntVue;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.adherent.Formule;
import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;
import fr.exemple.bibliotheque.domaine.livre.Isbn;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Adaptateur primaire HTTP : les mêmes cas d'usage, exposés en JSON. */
public final class ServeurHttpBibliotheque implements AutoCloseable {

    private final InscrireAdherent inscrire;
    private final EmprunterLivre emprunter;
    private final RendreLivre rendre;
    private final ConsulterEmprunts consulter;
    private final Horloge horloge;
    private final HttpServer serveur;
    private final ExecutorService executeur;
    private final ObjectMapper json;

    public ServeurHttpBibliotheque(InscrireAdherent inscrire, EmprunterLivre emprunter,
                                   RendreLivre rendre, ConsulterEmprunts consulter,
                                   Horloge horloge, int port) throws IOException {
        this.inscrire = inscrire;
        this.emprunter = emprunter;
        this.rendre = rendre;
        this.consulter = consulter;
        this.horloge = horloge;
        this.serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        this.executeur = Executors.newSingleThreadExecutor(tache -> {
            Thread fil = new Thread(tache, "http-bibliotheque");
            fil.setDaemon(true);
            return fil;
        });
        this.serveur.setExecutor(executeur);
        this.json = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.serveur.createContext("/", this::router);
    }

    public int port() {
        return serveur.getAddress().getPort();
    }

    public void demarrer() {
        serveur.start();
    }

    private void router(HttpExchange echange) throws IOException {
        try {
            String methode = echange.getRequestMethod();
            String chemin = echange.getRequestURI().getPath();
            if (chemin.equals("/livres") && methode.equals("GET")) {
                envoyer(echange, 200, consulter.catalogue());
            } else if (chemin.startsWith("/livres/") && chemin.endsWith("/disponibilite")
                    && methode.equals("GET")) {
                String isbn = segment(chemin, 2);
                envoyer(echange, 200, new Disponibilite(isbn,
                        consulter.disponibles(new Isbn(isbn))));
            } else if (chemin.equals("/adherents") && methode.equals("POST")) {
                InscriptionJson corps = lire(echange, InscriptionJson.class);
                InscrireAdherent.Vue vue = inscrire.executer(
                        new InscrireAdherent.Commande(new AdherentId(corps.id()), corps.nom(),
                                corps.email(), Formule.depuis(corps.formule())));
                envoyer(echange, 201, AdherentReponse.de(vue));
            } else if (chemin.startsWith("/adherents/") && chemin.endsWith("/emprunts")
                    && methode.equals("GET")) {
                AdherentId adherent = new AdherentId(segment(chemin, 2));
                envoyer(echange, 200, consulter.enCours(adherent).stream()
                        .map(EmpruntReponse::de).toList());
            } else if (chemin.startsWith("/adherents/") && chemin.endsWith("/penalites")
                    && methode.equals("GET")) {
                AdherentId adherent = new AdherentId(segment(chemin, 2));
                LocalDate date = date(echange);
                envoyer(echange, 200, new Penalites(adherent.toString(), date.toString(),
                        consulter.penalites(adherent, date)));
            } else if (chemin.equals("/emprunts") && methode.equals("POST")) {
                EmpruntJson corps = lire(echange, EmpruntJson.class);
                EmpruntVue vue = emprunter.executer(new EmprunterLivre.Commande(
                        new Isbn(corps.isbn()), new AdherentId(corps.adherent())));
                envoyer(echange, 201, EmpruntReponse.de(vue));
            } else if (chemin.startsWith("/emprunts/") && chemin.endsWith("/retour")
                    && methode.equals("POST")) {
                EmpruntVue vue = rendre.executer(
                        new RendreLivre.Commande(new EmpruntId(numero(segment(chemin, 2)))));
                envoyer(echange, 200, EmpruntReponse.de(vue));
            } else {
                envoyer(echange, 404, new Erreur("RESSOURCE_INCONNUE",
                        "route inconnue : " + methode + " " + chemin));
            }
        } catch (RegleMetierException e) {
            envoyer(echange, statut(e.code()), new Erreur(e.code(), e.getMessage()));
        } catch (DateTimeParseException e) {
            envoyer(echange, 400, new Erreur("DATE_INVALIDE", "date attendue au format AAAA-MM-JJ"));
        } catch (Exception e) {
            envoyer(echange, 500, new Erreur("ERREUR_INTERNE", String.valueOf(e.getMessage())));
        } finally {
            echange.close();
        }
    }

    private static int statut(String code) {
        if (code.endsWith("INTROUVABLE")) {
            return 404;
        }
        if (List.of("INDISPONIBLE", "QUOTA_ATTEINT", "DEJA_RENDU", "ADHERENT_EXISTANT",
                "ADHERENT_INACTIF").contains(code)) {
            return 409;
        }
        return 400;
    }

    private static String segment(String chemin, int position) {
        String[] morceaux = chemin.split("/");
        return URLDecoder.decode(morceaux[position], StandardCharsets.UTF_8);
    }

    private static long numero(String emprunt) {
        if (!emprunt.matches("E-\\d+")) {
            throw new RegleMetierException("EMPRUNT_ID_INVALIDE", "emprunt attendu E-<numéro> : " + emprunt);
        }
        return Long.parseLong(emprunt.substring(2));
    }

    private LocalDate date(HttpExchange echange) {
        String requete = echange.getRequestURI().getQuery();
        if (requete == null) {
            return horloge.aujourdhui();
        }
        for (String morceau : requete.split("&")) {
            String[] paire = morceau.split("=", 2);
            if (paire.length == 2 && paire[0].equals("date")) {
                return LocalDate.parse(URLDecoder.decode(paire[1], StandardCharsets.UTF_8));
            }
        }
        return horloge.aujourdhui();
    }

    private <T> T lire(HttpExchange echange, Class<T> type) throws IOException {
        return json.readValue(echange.getRequestBody().readAllBytes(), type);
    }

    private void envoyer(HttpExchange echange, int statut, Object corps) throws IOException {
        byte[] octets = json.writeValueAsBytes(corps);
        echange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        echange.sendResponseHeaders(statut, octets.length);
        echange.getResponseBody().write(octets);
    }

    @Override
    public void close() {
        serveur.stop(0);
        executeur.shutdownNow();
    }

    private record InscriptionJson(String id, String nom, String email, String formule) {
    }

    private record EmpruntJson(String isbn, String adherent) {
    }

    private record AdherentReponse(String id, String nom, String email, String formule, boolean actif) {
        static AdherentReponse de(InscrireAdherent.Vue vue) {
            return new AdherentReponse(vue.id().toString(), vue.nom(), vue.email(),
                    vue.formule().name(), vue.actif());
        }
    }

    private record EmpruntReponse(String id, String isbn, String adherent, int numeroExemplaire,
                                  LocalDate debut, LocalDate finPrevue, LocalDate retour) {
        static EmpruntReponse de(EmpruntVue vue) {
            return new EmpruntReponse(vue.id().toString(), vue.isbn(), vue.adherent(),
                    vue.numeroExemplaire(), vue.debut(), vue.finPrevue(), vue.retour());
        }
    }

    private record Disponibilite(String isbn, int disponibles) {
    }

    private record Erreur(String erreur, String message) {
    }

    private record Penalites(String adherent, String date, double total) {
    }
}
