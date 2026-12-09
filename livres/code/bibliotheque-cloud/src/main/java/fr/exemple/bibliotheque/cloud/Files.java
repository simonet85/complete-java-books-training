package fr.exemple.bibliotheque.cloud;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueAttributesRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Les files : production, demonstration, FIFO, pannes et lettre morte. */
public final class Files implements AutoCloseable {

    private final SqsClient sqs;
    private final Map<String, String> urls = new HashMap<>();

    public Files() {
        this.sqs = Config.sqs();
    }

    public void creerFiles() {
        creerFile(Config.FILE_EMPRUNTS_DLQ, Map.of());
        creerFile(Config.FILE_EMPRUNTS, Map.of(
                QueueAttributeName.VISIBILITY_TIMEOUT, "30",
                QueueAttributeName.REDRIVE_POLICY, redrive(arn(Config.FILE_EMPRUNTS_DLQ), 2)));
        creerFile(Config.FILE_DEMONSTRATION, Map.of(
                QueueAttributeName.VISIBILITY_TIMEOUT, "2"));
        creerFile(Config.FILE_RETOURS_FIFO, Map.of(
                QueueAttributeName.FIFO_QUEUE, "true",
                QueueAttributeName.CONTENT_BASED_DEDUPLICATION, "false"));
        creerFile(Config.FILE_PANNES_DLQ, Map.of());
        creerFile(Config.FILE_PANNES, Map.of(
                QueueAttributeName.VISIBILITY_TIMEOUT, "1",
                QueueAttributeName.REDRIVE_POLICY, redrive(arn(Config.FILE_PANNES_DLQ), 2)));
        creerFile(Config.FILE_DEPOTS, Map.of());
    }

    private void creerFile(String nom, Map<QueueAttributeName, String> attributs) {
        CreateQueueRequest.Builder requete = CreateQueueRequest.builder().queueName(nom);
        if (!attributs.isEmpty()) {
            requete.attributes(attributs);
        }
        String url = sqs.createQueue(requete.build()).queueUrl();
        urls.put(nom, url);
    }

    public String url(String nom) {
        return urls.computeIfAbsent(nom, n -> sqs.getQueueUrl(
                GetQueueUrlRequest.builder().queueName(n).build()).queueUrl());
    }

    public String arn(String nom) {
        return attributs(nom).get(QueueAttributeName.QUEUE_ARN);
    }

    public Map<QueueAttributeName, String> attributs(String nom) {
        return sqs.getQueueAttributes(GetQueueAttributesRequest.builder()
                        .queueUrl(url(nom))
                        .attributeNames(QueueAttributeName.ALL)
                        .build())
                .attributes();
    }

    public String envoyer(String nom, String corps) {
        return envoyer(nom, corps, Map.of());
    }

    public String envoyer(String nom, String corps, Map<String, String> attributs) {
        SendMessageRequest.Builder requete = SendMessageRequest.builder()
                .queueUrl(url(nom))
                .messageBody(corps);
        if (nom.endsWith(".fifo")) {
            requete.messageGroupId("retours");
        }
        if (!attributs.isEmpty()) {
            Map<String, MessageAttributeValue> valeurs = new HashMap<>();
            attributs.forEach((cle, valeur) -> valeurs.put(cle,
                    MessageAttributeValue.builder().dataType("String").stringValue(valeur).build()));
            requete.messageAttributes(valeurs);
        }
        return sqs.sendMessage(requete.build()).messageId();
    }

    public String envoyerFifo(String corps, String deduplicationId) {
        return sqs.sendMessage(SendMessageRequest.builder()
                .queueUrl(url(Config.FILE_RETOURS_FIFO))
                .messageBody(corps)
                .messageGroupId("retours")
                .messageDeduplicationId(deduplicationId)
                .build()).messageId();
    }

    public List<Message> recevoir(String nom, int maximum, int attenteSecondes) {
        return sqs.receiveMessage(ReceiveMessageRequest.builder()
                .queueUrl(url(nom))
                .maxNumberOfMessages(maximum)
                .waitTimeSeconds(attenteSecondes)
                .messageAttributeNames("All")
                .build()).messages();
    }

    public void supprimer(String nom, Message message) {
        sqs.deleteMessage(b -> b.queueUrl(url(nom)).receiptHandle(message.receiptHandle()));
    }

    public void rendreVisible(String nom, Message message, int secondes) {
        sqs.changeMessageVisibility(b -> b.queueUrl(url(nom))
                .receiptHandle(message.receiptHandle())
                .visibilityTimeout(secondes));
    }

    public String visibilite() {
        String id = envoyer(Config.FILE_DEMONSTRATION, "relance E-777");
        List<Message> premier = recevoir(Config.FILE_DEMONSTRATION, 1, 1);
        List<Message> immediat = recevoir(Config.FILE_DEMONSTRATION, 1, 1);
        try {
            Thread.sleep(2_500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        List<Message> apres = recevoir(Config.FILE_DEMONSTRATION, 1, 2);
        if (!apres.isEmpty()) {
            supprimer(Config.FILE_DEMONSTRATION, apres.get(0));
        }
        return "envoi " + id + " ; 1re lecture " + premier.size()
                + " ; 2e lecture immediate " + immediat.size()
                + " ; apres 2,5 s " + apres.size();
    }

    public String fifo() {
        String premier = envoyerFifo("retour E-778", "retour-E-778");
        String second = envoyerFifo("retour E-778", "retour-E-778");
        List<Message> recus = recevoir(Config.FILE_RETOURS_FIFO, 2, 1);
        if (!recus.isEmpty()) {
            supprimer(Config.FILE_RETOURS_FIFO, recus.get(0));
        }
        return "envoi 1 " + premier + " ; envoi 2 " + second
                + " ; messages recus " + recus.size();
    }

    public String pannes() {
        String id = envoyer(Config.FILE_PANNES, "poison E-779");
        int lectures = 0;
        for (int i = 0; i < 3; i++) {
            List<Message> messages = recevoir(Config.FILE_PANNES, 1, 1);
            if (messages.isEmpty()) {
                continue;
            }
            lectures++;
            rendreVisible(Config.FILE_PANNES, messages.get(0), 0);
        }
        List<Message> morts = recevoir(Config.FILE_PANNES_DLQ, 1, 1);
        String corps = morts.isEmpty() ? "(vide)" : morts.get(0).body();
        if (!morts.isEmpty()) {
            rendreVisible(Config.FILE_PANNES_DLQ, morts.get(0), 0);
        }
        return "envoi " + id + " ; lectures utiles " + lectures
                + " ; messages en lettre morte " + morts.size()
                + " ; corps " + corps;
    }

    public String rejouerPannes() {
        int rejoues = 0;
        for (Message message : recevoir(Config.FILE_PANNES_DLQ, 10, 2)) {
            envoyer(Config.FILE_PANNES, message.body());
            supprimer(Config.FILE_PANNES_DLQ, message);
            rejoues++;
        }
        int consommes = 0;
        if (rejoues > 0) {
            for (Message message : recevoir(Config.FILE_PANNES, rejoues, 2)) {
                supprimer(Config.FILE_PANNES, message);
                consommes++;
            }
        }
        return rejoues + " message(s) rejoues, " + consommes + " consomme(s)";
    }

    public String etat(String nom) {
        Map<QueueAttributeName, String> a = attributs(nom);
        return nom + " : visibles=" + a.getOrDefault(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES, "0")
                + ", en vol=" + a.getOrDefault(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_NOT_VISIBLE, "0")
                + ", differees=" + a.getOrDefault(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_DELAYED, "0");
    }

    public int compter(String nom) {
        return Integer.parseInt(attributs(nom)
                .getOrDefault(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES, "0"));
    }

    private static String redrive(String arn, int maximum) {
        return "{\"deadLetterTargetArn\":\"" + arn + "\",\"maxReceiveCount\":\"" + maximum + "\"}";
    }

    public SqsClient client() {
        return sqs;
    }

    @Override
    public void close() {
        sqs.close();
    }
}
