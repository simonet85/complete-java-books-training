package fr.exemple.bibliotheque.cloud;

import software.amazon.awssdk.services.dynamodb.model.ListTablesResponse;
import software.amazon.awssdk.services.iam.model.AccessKeyMetadata;
import software.amazon.awssdk.services.lambda.model.ListFunctionsResponse;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.s3.model.ListBucketsResponse;
import software.amazon.awssdk.services.sqs.model.ListQueuesResponse;
import software.amazon.awssdk.services.sts.model.GetCallerIdentityResponse;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Point d'entree de l'atelier : un sous-commandement par geste du livre. */
public final class Principal {

    public static void main(String[] args) {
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
            case "sante" -> sante();
            case "preparer" -> preparer();
            case "objets" -> objets();
            case "versions" -> versions();
            case "presigner" -> presigner();
            case "fiche" -> fiche(args[1], args[2]);
            case "genre" -> genre(args[1], args.length > 2 ? Integer.parseInt(args[2]) : 5);
            case "annee" -> annee(Integer.parseInt(args[1]));
            case "doublon" -> doublon();
            case "versionner" -> {
                try (DynamoBiblio dynamo = new DynamoBiblio()) {
                    System.out.println(dynamo.versionner(args[1], args[2]));
                }
            }
            case "transaction" -> {
                try (DynamoBiblio dynamo = new DynamoBiblio()) {
                    System.out.println(dynamo.transaction());
                }
            }
            case "envoyer" -> envoyer(args[1]);
            case "recevoir" -> recevoir();
            case "visibilite" -> {
                try (Files files = new Files()) {
                    System.out.println(files.visibilite());
                }
            }
            case "fifo" -> {
                try (Files files = new Files()) {
                    System.out.println(files.fifo());
                }
            }
            case "pannes" -> {
                try (Files files = new Files()) {
                    System.out.println(files.pannes());
                }
            }
            case "rejouer" -> {
                try (Files files = new Files()) {
                    System.out.println(files.rejouerPannes());
                    System.out.println(files.etat(Config.FILE_PANNES));
                    System.out.println(files.etat(Config.FILE_PANNES_DLQ));
                }
            }
            case "iam-role" -> iamRole();
            case "iam-utilisateur" -> iamUtilisateur();
            case "iam-audit" -> iamAudit();
            case "lambda-deployer" -> lambdaDeployer();
            case "lambda-invoquer" -> lambdaInvoquer(args[1]);
            case "lambda-trigger" -> lambdaTrigger();
            case "lambda-journaux" -> lambdaJournaux();
            case "notifier" -> notifier();
            case "creer-emprunt" -> {
                try (DynamoBiblio dynamo = new DynamoBiblio()) {
                    dynamo.creerEmprunt(Generateur.emprunt(args[1],
                            "9780000000042", "A-900"));
                    System.out.println("emprunt " + args[1] + " : EN_COURS");
                }
            }
            case "declencher" -> declencher(args[1]);
            case "attendre" -> attendre(args[1],
                    args.length > 2 ? Integer.parseInt(args[2]) : 120);
            case "doublon-retour" -> doublonRetour(args[1]);
            case "etat" -> etat();
            case "porte" -> new Gate().executer();
            default -> {
                aide();
                System.exit(2);
            }
        }
    }

    private static void sante() {
        try (var sts = Config.sts(); var s3 = Config.s3(); var dynamo = Config.dynamo();
             var sqs = Config.sqs(); var lambda = Config.lambda(); var iam = Config.iam()) {
            GetCallerIdentityResponse identite = sts.getCallerIdentity();
            ListBucketsResponse buckets = s3.listBuckets();
            ListTablesResponse tables = dynamo.listTables();
            ListQueuesResponse files = sqs.listQueues();
            ListFunctionsResponse fonctions = lambda.listFunctions();
            System.out.println("endpoint : " + Config.endpoint());
            System.out.println("region   : " + Config.REGION);
            System.out.println("compte   : " + identite.account());
            System.out.println("identite : " + identite.arn());
            System.out.println("bucket(s): " + buckets.buckets().stream().map(Bucket::name).toList());
            System.out.println("table(s) : " + tables.tableNames());
            System.out.println("file(s)  : " + files.queueUrls().size());
            System.out.println("lambda(s): " + fonctions.functions().stream()
                    .map(f -> f.functionName()).toList());
            System.out.println("role(s)  : " + iam.listRoles().roles().stream()
                    .map(r -> r.roleName()).toList());
        }
    }

    private static void preparer() throws Exception {
        try (Stockage stockage = new Stockage(); DynamoBiblio dynamo = new DynamoBiblio();
             Files files = new Files(); Identites identites = new Identites()) {
            stockage.creerBucket();
            stockage.activerVersions();
            dynamo.creerTables();
            files.creerFiles();
            String role = identites.creerRoleLambda();
            List<Livre> livres = Generateur.livres(60);
            dynamo.charger(livres);
            for (Livre livre : livres) {
                stockage.deposer(livre);
            }
            System.out.println("bucket    : " + Config.BUCKET + " (versionne)");
            System.out.println("objets    : " + stockage.compter("livres/") + " livres");
            System.out.println("table     : " + Config.TABLE_LIVRES + " ("
                    + dynamo.compter(Config.TABLE_LIVRES) + " livres)");
            System.out.println("table     : " + Config.TABLE_EMPRUNTS + " (TTL active)");
            System.out.println("files     : " + String.join(", ", List.of(
                    Config.FILE_EMPRUNTS, Config.FILE_EMPRUNTS_DLQ,
                    Config.FILE_DEMONSTRATION, Config.FILE_RETOURS_FIFO,
                    Config.FILE_PANNES, Config.FILE_PANNES_DLQ, Config.FILE_DEPOTS)));
            System.out.println("role      : " + role);
        }
    }

    private static void objets() {
        try (Stockage stockage = new Stockage()) {
            Livre livre = Generateur.livres(60).stream()
                    .filter(l -> l.isbn().equals("9780000000042")).findFirst().orElseThrow();
            var reponse = stockage.deposer(livre);
            System.out.println("cle      : " + livre.cleObjet());
            System.out.println("etag     : " + reponse.eTag());
            System.out.println("version  : " + reponse.versionId());
            System.out.println("metadata : genre=" + livre.genre().toLowerCase()
                    + ", annee=" + livre.annee() + ", source=bibliotheque");
            var lu = stockage.lire(livre.cleObjet());
            System.out.println("type     : " + lu.response().contentType());
            System.out.println("contenu  : " + Json.joli(Json.MAPPER.readTree(lu.asByteArray())));
            stockage.lister("livres/").stream().limit(3)
                    .forEach(l -> System.out.println("liste    : " + l));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static void versions() {
        try (Stockage stockage = new Stockage()) {
            Livre base = Generateur.livres(60).stream()
                    .filter(l -> l.isbn().equals("9780000000042")).findFirst().orElseThrow();
            stockage.deposer(base);
            stockage.deposer(new Livre(base.isbn(), base.titre() + " (edition 2)",
                    base.auteur(), base.genre(), base.annee()));
            stockage.deposer(new Livre(base.isbn(), base.titre() + " (edition 3)",
                    base.auteur(), base.genre(), base.annee()));
            var versions = stockage.versions(base.cleObjet());
            System.out.println("versions : " + versions.versions().size());
            versions.versions().stream().limit(5).forEach(v ->
                    System.out.println("  " + v.versionId() + "  " + v.lastModified()
                            + "  " + (v.isLatest() ? "courante" : "ancienne")));
        }
    }

    private static void presigner() {
        try (Stockage stockage = new Stockage()) {
            var longUrl = stockage.presigner("livres/9780000000042.json", Duration.ofSeconds(60));
            var court = stockage.presigner("livres/9780000000042.json", Duration.ofSeconds(5));
            System.out.println("URL 60 s : " + longUrl.url());
            System.out.println("URL 5 s  : " + court.url());
        }
    }

    private static void fiche(String genre, String isbn) {
        try (DynamoBiblio dynamo = new DynamoBiblio()) {
            var livre = dynamo.fiche(genre, isbn);
            if (livre.isEmpty()) {
                System.out.println("aucun livre " + genre + "/" + isbn);
            } else {
                System.out.println(Json.joli(livre.get()));
            }
        }
    }

    private static void genre(String genre, int limite) {
        try (DynamoBiblio dynamo = new DynamoBiblio()) {
            var livres = dynamo.parGenre(genre, limite);
            System.out.println(genre + " : " + livres.size() + " livre(s) lus");
            livres.forEach(l -> System.out.println("  " + l.isbn() + "  " + l.annee()
                    + "  " + l.titre()));
        }
    }

    private static void annee(int annee) {
        try (DynamoBiblio dynamo = new DynamoBiblio()) {
            var livres = dynamo.parAnnee(annee);
            System.out.println("annee " + annee + " : " + livres.size() + " livre(s) via par_annee");
            livres.forEach(l -> System.out.println("  " + l.genre() + "  " + l.isbn()
                    + "  " + l.titre()));
        }
    }

    private static void doublon() {
        try (DynamoBiblio dynamo = new DynamoBiblio()) {
            Livre livre = new Livre("9780000000999", "Le doublon", "Awa Koffi", "Essai", 2022);
            System.out.println("premier : " + dynamo.doublon(livre));
            System.out.println("second  : " + dynamo.doublon(livre));
            dynamo.supprimer(livre.genre(), livre.isbn());
            System.out.println("menage  : fiche de test supprimee");
        }
    }

    private static void envoyer(String corps) {
        try (Files files = new Files()) {
            String id = files.envoyer(Config.FILE_DEMONSTRATION, corps);
            System.out.println("message  : " + id);
            System.out.println(files.etat(Config.FILE_DEMONSTRATION));
        }
    }

    private static void recevoir() {
        try (Files files = new Files()) {
            var messages = files.recevoir(Config.FILE_DEMONSTRATION, 5, 2);
            System.out.println("recus    : " + messages.size());
            for (var message : messages) {
                System.out.println("  " + message.messageId() + "  " + message.body());
                files.supprimer(Config.FILE_DEMONSTRATION, message);
            }
            System.out.println(files.etat(Config.FILE_DEMONSTRATION));
        }
    }

    private static void iamRole() throws Exception {
        try (Identites identites = new Identites()) {
            String arn = identites.creerRoleLambda();
            System.out.println("role     : " + arn);
            System.out.println("confiance: " + Json.joli(Json.MAPPER.readTree(Politiques.confianceLambda())));
            System.out.println("politique: " + identites.politiqueRole());
        }
    }

    private static void iamUtilisateur() throws Exception {
        try (Identites identites = new Identites()) {
            String cle = identites.creerUtilisateurPublication();
            System.out.println("utilisateur : " + Config.UTILISATEUR_CI);
            System.out.println("acces       : " + cle + " (secret dans target/ci-access-key.txt)");
            System.out.println("politique   : " + identites.politiqueUtilisateur());
        }
    }

    private static void iamAudit() throws Exception {
        try (Identites identites = new Identites()) {
            System.out.println("utilisateurs : " + identites.utilisateurs());
            System.out.println("roles        : " + identites.roles());
            System.out.println("cles CI      : " + identites.clesUtilisateur().stream()
                    .map(AccessKeyMetadata::accessKeyId).toList());
            System.out.println(identites.matriceDroits());
            System.out.println("essai reel   : " + identites.testerLimite());
        }
    }

    private static void lambdaDeployer() throws Exception {
        try (Identites identites = new Identites()) {
            String role = identites.creerRoleLambda();
            try (Fonctions fonctions = new Fonctions(role)) {
                System.out.println(fonctions.deployer());
            }
        }
    }

    private static void lambdaInvoquer(String empruntId) {
        try (DynamoBiblio dynamo = new DynamoBiblio(); Identites identites = new Identites()) {
            Emprunt emprunt = Generateur.emprunt(empruntId, "9780000000042", "A-901");
            dynamo.creerEmprunt(emprunt);
            try (Fonctions fonctions = new Fonctions(identites.creerRoleLambda())) {
                System.out.println(fonctions.invoquerEmprunt(emprunt));
            }
            System.out.println("emprunt : " + dynamo.emprunt(empruntId).orElseThrow());
        }
    }

    private static void lambdaJournaux() {
        try (Identites identites = new Identites();
             Fonctions fonctions = new Fonctions(identites.creerRoleLambda())) {
            fonctions.journaux(10).forEach(l -> System.out.println("journal : " + l));
        }
    }

    private static void lambdaTrigger() {
        try (Files files = new Files(); Identites identites = new Identites();
             Fonctions fonctions = new Fonctions(identites.creerRoleLambda())) {
            fonctions.declencher(files.arn(Config.FILE_EMPRUNTS));
            System.out.println("declencheur : " + Config.FILE_EMPRUNTS + " -> " + Config.FONCTION);
        }
    }

    private static void notifier() {
        try (Stockage stockage = new Stockage(); Files files = new Files()) {
            stockage.configurerNotifications(files.arn(Config.FILE_DEPOTS),
                    files.arn(Config.FILE_EMPRUNTS));
            System.out.println("depots/  -> " + Config.FILE_DEPOTS);
            System.out.println("retours/ -> " + Config.FILE_EMPRUNTS);
        }
    }

    private static void declencher(String empruntId) {
        try (DynamoBiblio dynamo = new DynamoBiblio(); Stockage stockage = new Stockage()) {
            Emprunt emprunt = Generateur.emprunt(empruntId, "9780000000042", "A-900");
            dynamo.creerEmprunt(emprunt);
            stockage.deposerEmprunt(emprunt);
            System.out.println("depot    : " + emprunt.cleObjet());
            System.out.println("emprunt  : " + emprunt.empruntId() + " EN_COURS");
        }
    }

    private static void attendre(String empruntId, int secondes) {
        try (DynamoBiblio dynamo = new DynamoBiblio()) {
            long fin = System.currentTimeMillis() + secondes * 1000L;
            while (System.currentTimeMillis() < fin) {
                var item = dynamo.emprunt(empruntId);
                if (item.isPresent() && "RETOURNE".equals(item.get().get("statut"))) {
                    System.out.println("emprunt : " + new TreeMap<>(item.get()));
                    return;
                }
                try {
                    Thread.sleep(2_000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            System.out.println("emprunt : toujours EN_COURS apres " + secondes + " s");
        }
    }

    private static void doublonRetour(String empruntId) {
        try (DynamoBiblio dynamo = new DynamoBiblio(); Stockage stockage = new Stockage();
             Identites identites = new Identites();
             Fonctions fonctions = new Fonctions(identites.creerRoleLambda())) {
            Emprunt emprunt = Generateur.emprunt(empruntId, "9780000000042", "A-900");
            stockage.deposerEmprunt(emprunt);
            System.out.println("rejeu    : " + emprunt.cleObjet() + " redepose");
            long fin = System.currentTimeMillis() + 60_000;
            while (System.currentTimeMillis() < fin) {
                if (fonctions.journaux(10).stream().anyMatch(l -> l.contains("deja traite " + empruntId))) {
                    break;
                }
                try {
                    Thread.sleep(2_000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("emprunt : " + new TreeMap<>(dynamo.emprunt(empruntId).orElseThrow()));
            fonctions.journaux(10).stream()
                    .filter(l -> l.contains(empruntId))
                    .forEach(l -> System.out.println("journal : " + l));
        }
    }

    private static void etat() {
        try (Stockage stockage = new Stockage(); DynamoBiblio dynamo = new DynamoBiblio();
             Files files = new Files(); Identites identites = new Identites()) {
            System.out.println("s3       : " + stockage.compter("livres/") + " livres, "
                    + stockage.compter("retours/") + " retours, "
                    + stockage.compter("exports/") + " exports");
            System.out.println("dynamo   : " + dynamo.compter(Config.TABLE_LIVRES) + " livres, "
                    + dynamo.compter(Config.TABLE_EMPRUNTS) + " emprunts");
            for (String file : List.of(Config.FILE_EMPRUNTS, Config.FILE_EMPRUNTS_DLQ,
                    Config.FILE_DEPOTS, Config.FILE_PANNES, Config.FILE_PANNES_DLQ)) {
                System.out.println("file     : " + files.etat(file));
            }
            try (Fonctions fonctions = new Fonctions(identites.creerRoleLambda())) {
                System.out.println("lambda   : " + fonctions.etat());
            } catch (Exception e) {
                System.out.println("lambda   : absente");
            }
        }
    }

    private static void aide() {
        System.out.println("""
                Atelier du cloud local (LocalStack)
                  sante                      montre l'endpoint, le compte et les ressources
                  preparer                   cree bucket, tables, files, role et 60 livres
                  objets                     depose, relit et liste un livre dans S3
                  versions                   depose trois versions et liste l'historique
                  presigner                  produit deux URL signees (60 s et 1 s)
                  fiche <genre> <isbn>       lit un livre par sa cle composite
                  genre <genre> [n]          interroge la table par genre
                  annee <annee>              interroge l'index par_annee
                  doublon                    essaie d'ecrire deux fois le meme livre
                  versionner <genre> <isbn>  met a jour avec verrou optimiste puis rejoue
                  transaction                ecrit deux livres, dont un en echec
                  envoyer <texte>            envoie dans demonstration-file
                  recevoir                   lit et supprime les messages
                  visibilite                 montre la fenetre de visibilite
                  fifo                       montre la deduplication FIFO
                  pannes                     epuise les lectures puis montre la DLQ
                  rejouer                    replace les messages de la DLQ
                  iam-role                   cree le role Lambda et sa politique
                  iam-utilisateur            cree l'utilisateur de publication
                  iam-audit                  liste les identites et teste la cle limitee
                  lambda-deployer            construit et deploie la fonction Java
                  lambda-invoquer <id>       invoque la fonction avec un emprunt
                  lambda-trigger             branche emprunts-file sur la fonction
                  lambda-journaux            lit les journaux CloudWatch
                  notifier                   branche S3 depots/ et retours/ sur SQS
                  creer-emprunt <id>         cree un emprunt EN_COURS
                  declencher <id>            depose l'emprunt dans S3 retours/
                  attendre <id> [s]          attend le statut RETOURNE
                  doublon-retour <id>        redepose le meme objet et verifie l'idempotence
                  etat                       compte objets, tables, files et fonction
                  porte                      execute les six controles de fin
                """);
    }

    private Principal() {
    }
}
