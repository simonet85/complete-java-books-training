package fr.exemple.resilience;

import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Les démonstrations exécutées par les scripts du tome 21. Chaque commande imprime des faits mesurés. */
public final class Demo {

    private static final String ISBN = "978-2-1234-5678-9";

    private Demo() {}

    public static void main(String[] args) throws Exception {
        String commande = args.length == 0 ? "aide" : args[0];
        switch (commande) {
            case "idempotence" -> idempotence();
            case "retry" -> retry();
            case "circuit" -> circuit();
            case "bulkhead" -> bulkhead();
            case "timeout" -> timeout();
            case "outbox" -> outbox();
            case "consommateur" -> consommateur();
            case "saga" -> saga();
            case "kafka" -> kafka();
            case "campagne" -> campagne();
            default -> aide();
        }
    }

    private static void idempotence() throws Exception {
        titre("Idempotence : la clé absorbe le rejeu");
        try (BaseDonnees base = BaseDonnees.memoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            ServiceEmprunts.ResultatIdempotent premier = service.emprunterIdempotent("cle-001", ISBN, "A-001");
            ServiceEmprunts.ResultatIdempotent second = service.emprunterIdempotent("cle-001", ISBN, "A-001");
            ServiceEmprunts.ResultatIdempotent autre = service.emprunterIdempotent("cle-002", ISBN, "A-002");
            System.out.printf("appel 1 cle-001 : nouveau=%s emprunt=%d%n", premier.nouveau(), premier.emprunt().id());
            System.out.printf("appel 2 cle-001 : nouveau=%s emprunt=%d%n", second.nouveau(), second.emprunt().id());
            System.out.printf("appel 3 cle-002 : nouveau=%s emprunt=%d%n", autre.nouveau(), autre.emprunt().id());
            System.out.println("lignes emprunt : " + base.compter("emprunt"));
        }
    }

    private static void retry() throws Exception {
        titre("Réessai : deux pannes puis succès");
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = ServiceAdherents.standard(new ClientAdherentsHttp(stub.port()))) {
            Adherents.Adherent a = service.chercher("A-004");
            System.out.printf("A-004 : %s (%s), appels HTTP=%d%n", a.nom(), a.id(), stub.appels("A-004"));
            try {
                service.chercher("A-002");
            } catch (Exception e) {
                System.out.printf("A-002 : %s, appels HTTP=%d%n", nom(e), stub.appels("A-002"));
            }
        }
    }

    private static void circuit() throws Exception {
        titre("Disjoncteur : après quatre échecs, on ne frappe plus");
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = ServiceAdherents.standard(new ClientAdherentsHttp(stub.port()))) {
            for (int i = 1; i <= 6; i++) {
                String resultat;
                try {
                    service.chercher("A-005");
                    resultat = "succès inattendu";
                } catch (Exception e) {
                    resultat = nom(e);
                }
                System.out.printf("appel %d : %-28s etat=%s%n", i, resultat, service.disjoncteur().getState());
            }
            System.out.println("appels HTTP reçus par le stub : " + stub.appels("A-005"));
        }
    }

    private static void bulkhead() throws Exception {
        titre("Cloison : deux appels lents, le reste est refusé tout de suite");
        ExecutorService executeur = Executors.newFixedThreadPool(6);
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = new ServiceAdherents(new ClientAdherentsHttp(stub.port()),
                     PolitiquesResilience.cloison(2),
                     PolitiquesResilience.disjoncteur(),
                     PolitiquesResilience.reessai(1, Duration.ZERO),
                     PolitiquesResilience.delai(Duration.ofSeconds(5)))) {
            CountDownLatch depart = new CountDownLatch(1);
            List<Future<String>> taches = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                taches.add(executeur.submit(() -> {
                    depart.await();
                    try {
                        service.chercher("A-003");
                        return "accepte";
                    } catch (BulkheadFullException e) {
                        return "rejeté (cloison pleine)";
                    }
                }));
            }
            depart.countDown();
            List<String> resultats = new ArrayList<>();
            for (Future<String> t : taches) {
                resultats.add(t.get(10, TimeUnit.SECONDS));
            }
            Collections.sort(resultats);
            resultats.forEach(r -> System.out.println("tâche : " + r));
            System.out.println("acceptés=" + resultats.stream().filter("accepte"::equals).count()
                    + " rejetés=" + resultats.stream().filter(r -> r.startsWith("rejete")).count());
        } finally {
            executeur.shutdownNow();
        }
    }

    private static void timeout() throws Exception {
        titre("Délai : une réponse trop lente est abandonnée");
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = new ServiceAdherents(new ClientAdherentsHttp(stub.port()),
                     PolitiquesResilience.cloison(2),
                     PolitiquesResilience.disjoncteur(),
                     PolitiquesResilience.reessai(1, Duration.ZERO),
                     PolitiquesResilience.delai(Duration.ofMillis(250)))) {
            try {
                service.chercher("A-003");
                System.out.println("succès inattendu");
            } catch (Exception e) {
                System.out.println("A-003 : " + nom(e) + " (le serveur dort 800 ms, limite 250 ms)");
            }
            System.out.println("appels HTTP lancés : " + stub.appels("A-003"));
        }
    }

    private static void outbox() throws Exception {
        titre("Outbox : l'emprunt et son événement naissent ensemble");
        try (BaseDonnees base = BaseDonnees.memoire();
             BusEnMemoire bus = new BusEnMemoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            long premier = service.emprunterAvecOutbox(ISBN, "A-001");
            long second = service.emprunterAvecOutbox("978-2-0000-0000-1", "A-002");
            EditeurOutbox editeur = new EditeurOutbox(base, bus);
            System.out.println("emprunts créés : " + premier + ", " + second);
            System.out.println("outbox avant publication : " + editeur.restants());
            EditeurOutbox.Bilan bilan = editeur.publierLot(10);
            System.out.println("publiés=" + bilan.publies() + " restants=" + bilan.restants());
            for (BusEvenements.Evenement e : bus.publies()) {
                System.out.println("événement " + e.evenementId() + " " + e.type() + " " + e.payload());
            }
        }
    }

    private static void consommateur() throws Exception {
        titre("Consommateur idempotent : le même événement deux fois, un seul traitement");
        try (BaseDonnees base = BaseDonnees.memoire();
             BusEnMemoire bus = new BusEnMemoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            service.emprunterAvecOutbox(ISBN, "A-001");
            service.emprunterAvecOutbox("978-2-0000-0000-1", "A-002");
            new EditeurOutbox(base, bus).publierLot(10);
            ConsommateurIdempotent consommateur = new ConsommateurIdempotent(base);
            List<BusEvenements.Evenement> lot = bus.publies();
            ConsommateurIdempotent.Bilan premier = consommateur.traiter(lot);
            ConsommateurIdempotent.Bilan rejeu = consommateur.traiter(lot);
            System.out.printf("passage 1 : traités=%d ignorés=%d%n", premier.traites(), premier.ignores());
            System.out.printf("passage 2 : traités=%d ignorés=%d%n", rejeu.traites(), rejeu.ignores());
            System.out.println("lignes consommation : " + base.compter("consommation"));
        }
    }

    private static void saga() throws Exception {
        titre("Saga : succès confirmé, échec compensé");
        try (StubAdherents stub = StubAdherents.demarrer(0);
             BaseDonnees base = BaseDonnees.memoire()) {
            ServiceEmprunts emprunts = new ServiceEmprunts(base);
            OrchestrateurSaga saga = new OrchestrateurSaga(base, emprunts, new ClientAdherentsHttp(stub.port()));
            OrchestrateurSaga.Resultat succes = saga.derouler(ISBN, "A-001", "A-001");
            succes.journal().forEach(l -> System.out.println("succès | " + l));
            System.out.println("résultat : " + (succes.reussie() ? "confirmée" : "échouée"));
            OrchestrateurSaga.Resultat echec = saga.derouler("978-2-0000-0000-1", "A-001", "A-005");
            echec.journal().forEach(l -> System.out.println("échec  | " + l));
            System.out.println("résultat : " + (echec.reussie() ? "confirmée" : "échouée"));
            System.out.println("réservation " + succes.reservationId() + " : " + base.statutReservation(succes.reservationId()));
            System.out.println("emprunt " + succes.empruntId() + " : " + base.statutEmprunt(succes.empruntId()));
            System.out.println("réservation " + echec.reservationId() + " : " + base.statutReservation(echec.reservationId()));
            System.out.println("emprunt " + echec.empruntId() + " : " + base.statutEmprunt(echec.empruntId()));
        }
    }

    private static void kafka() throws Exception {
        String bootstrap = System.getenv().getOrDefault("KAFKA_BOOTSTRAP", "localhost:9092");
        titre("Kafka : publication puis deux lectures du même flux");
        try (BaseDonnees base = BaseDonnees.memoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            service.emprunterAvecOutbox(ISBN, "A-001");
            service.emprunterAvecOutbox("978-2-0000-0000-1", "A-002");
            String suffixe = UUID.randomUUID().toString().substring(0, 8);
            try (BusKafka editeur = new BusKafka(bootstrap, BusKafka.TOPIC, "editeur-" + suffixe)) {
                EditeurOutbox.Bilan bilan = new EditeurOutbox(base, editeur).publierLot(10);
                System.out.printf("publication : publiés=%d restants=%d%n", bilan.publies(), bilan.restants());
            }
            ConsommateurIdempotent consommateur = new ConsommateurIdempotent(base);
            try (BusKafka premier = new BusKafka(bootstrap, BusKafka.TOPIC, "notifications-1-" + suffixe)) {
                ConsommateurIdempotent.Bilan b = consommateur.traiter(premier.recevoir(2, Duration.ofSeconds(8)));
                System.out.printf("groupe 1 : traités=%d ignorés=%d%n", b.traites(), b.ignores());
            }
            try (BusKafka second = new BusKafka(bootstrap, BusKafka.TOPIC, "notifications-2-" + suffixe)) {
                ConsommateurIdempotent.Bilan b = consommateur.traiter(second.recevoir(2, Duration.ofSeconds(8)));
                System.out.printf("groupe 2 : traités=%d ignorés=%d%n", b.traites(), b.ignores());
            }
            System.out.println("lignes consommation : " + base.compter("consommation"));
        }
    }

    private static void campagne() throws Exception {
        idempotence();
        retry();
        circuit();
        bulkhead();
        timeout();
        outbox();
        consommateur();
        saga();
        titre("Campagne terminée");
    }

    private static void aide() {
        System.out.println("""
                Usage : Demo <commande>
                  idempotence   cle d'idempotence et rejeu
                  retry         deux pannes puis succes
                  circuit       ouverture du disjoncteur
                  bulkhead      cloison saturee
                  timeout       reponse abandonnee
                  outbox        emprunt et evenement dans une transaction
                  consommateur  doublon acquitte sans retraitement
                  saga          confirmation et compensation
                  kafka         outbox vers un courtier Kafka (localhost:9092)
                  campagne      toutes les demonstrations locales
                """);
    }

    private static void titre(String texte) {
        System.out.println();
        System.out.println("== " + texte + " ==");
    }

    static String nom(Throwable t) {
        Throwable cause = t;
        while ((cause instanceof java.util.concurrent.ExecutionException
                || cause instanceof java.util.concurrent.CompletionException)
                && cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getClass().getSimpleName();
    }
}
