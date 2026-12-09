package fr.exemple.bibliotheque.cloud;

import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

import java.util.Map;
import java.util.concurrent.Callable;

/** Six affirmations executables : la porte de fin du tome. */
public final class Gate {

    private int reussis;
    private int total;

    public void executer() {
        verifier("objet S3", () -> {
            try (Stockage stockage = new Stockage()) {
                var octets = stockage.lire("livres/9780000000042.json").asByteArray();
                Livre livre = Json.MAPPER.readValue(octets, Livre.class);
                if (!livre.titre().startsWith("La mer au bout de la nuit")) {
                    throw new IllegalStateException("titre inattendu : " + livre.titre());
                }
                return "livres/9780000000042.json « " + livre.titre() + " »";
            }
        });

        verifier("table", () -> {
            try (DynamoBiblio dynamo = new DynamoBiblio()) {
                int livres = dynamo.compter(Config.TABLE_LIVRES);
                var fiche = dynamo.fiche("Fantasy", "9780000000042").orElseThrow();
                if (livres != 60) {
                    throw new IllegalStateException("attendu 60 livres, trouve " + livres);
                }
                return livres + " livres, Fantasy/" + fiche.isbn() + " lisible";
            }
        });

        verifier("files", () -> {
            try (Files files = new Files()) {
                String redrive = files.attributs(Config.FILE_EMPRUNTS)
                        .getOrDefault(QueueAttributeName.REDRIVE_POLICY, "");
                int principales = files.compter(Config.FILE_EMPRUNTS);
                int mortes = files.compter(Config.FILE_EMPRUNTS_DLQ);
                if (!redrive.contains("\"maxReceiveCount\":\"2\"")
                        || principales != 0 || mortes != 0) {
                    throw new IllegalStateException("redrive=" + redrive
                            + ", principales=" + principales + ", dlq=" + mortes);
                }
                return "maxReceiveCount=2, file=0, dlq=0";
            }
        });

        verifier("lambda", () -> {
            try (Identites identites = new Identites();
                 Fonctions fonctions = new Fonctions(identites.creerRoleLambda())) {
                String etat = fonctions.etat();
                boolean trace = attendreJournal(fonctions, "traite E-900", 30);
                if (!etat.contains("Active") || !trace) {
                    throw new IllegalStateException(etat + ", journal=" + trace);
                }
                return "Active, journal traite E-900 present";
            }
        });

        verifier("iam", () -> {
            try (Identites identites = new Identites()) {
                String role = identites.politiqueRole();
                String utilisateur = identites.politiqueUtilisateur();
                boolean roleOk = role.contains("s3:GetObject")
                        && role.contains("dynamodb:UpdateItem")
                        && !role.contains("\"*\"");
                boolean utilisateurOk = utilisateur.contains("\"Deny\"")
                        && utilisateur.contains("s3:DeleteObject")
                        && !utilisateur.contains("\"*\"");
                if (!roleOk || !utilisateurOk) {
                    throw new IllegalStateException("politique trop large");
                }
                return "role lecture+update, utilisateur sans suppression";
            }
        });

        verifier("chaine", () -> {
            try (DynamoBiblio dynamo = new DynamoBiblio(); Identites identites = new Identites();
                 Fonctions fonctions = new Fonctions(identites.creerRoleLambda())) {
                Map<String, String> emprunt = dynamo.emprunt("E-900").orElseThrow();
                boolean rejeu = attendreJournal(fonctions, "deja traite E-900", 30);
                if (!"RETOURNE".equals(emprunt.get("statut"))
                        || !"1".equals(emprunt.get("traitements")) || !rejeu) {
                    throw new IllegalStateException("emprunt=" + emprunt + ", rejeu=" + rejeu);
                }
                return "E-900 RETOURNE, traitements=1, rejeu ignore";
            }
        });

        System.out.printf("porte : %d/%d%n", reussis, total);
        if (reussis != total) {
            System.exit(1);
        }
    }

    private static boolean attendreJournal(Fonctions fonctions, String texte, int secondes) {
        long fin = System.currentTimeMillis() + secondes * 1000L;
        while (System.currentTimeMillis() < fin) {
            if (fonctions.journaux(10).stream().anyMatch(l -> l.contains(texte))) {
                return true;
            }
            try {
                Thread.sleep(2_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    private void verifier(String nom, Callable<String> controle) {
        total++;
        try {
            String detail = controle.call();
            reussis++;
            System.out.printf("%d. %-16s ok     %s%n", total, nom, detail);
        } catch (Exception e) {
            System.out.printf("%d. %-16s echec  %s%n", total, nom,
                    e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        }
    }
}
