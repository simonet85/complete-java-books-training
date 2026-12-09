package fr.exemple.bibliotheque.cloud;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

/**
 * Fonction Lambda : un retour d'emprunt arrive par SQS, directement ou via
 * un evenement S3, puis marque l'emprunt RETOURNE une seule fois.
 */
public class FonctionRetour implements RequestHandler<SQSEvent, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public String handleRequest(SQSEvent evenement, Context contexte) {
        String endpoint = System.getenv().getOrDefault("LOCALSTACK_ENDPOINT",
                "http://host.docker.internal:4566");
        String table = System.getenv().getOrDefault("TABLE_EMPRUNTS", "bibliotheque_emprunts");
        String bucket = System.getenv().getOrDefault("BUCKET", "bibliotheque-cloud");
        StaticCredentialsProvider identifiants = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                        System.getenv().getOrDefault("AWS_ACCESS_KEY_ID", "test"),
                        System.getenv().getOrDefault("AWS_SECRET_ACCESS_KEY", "test")));

        int traites = 0;
        int deja = 0;
        try (DynamoDbClient dynamo = DynamoDbClient.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("eu-west-3"))
                .credentialsProvider(identifiants)
                .build();
             S3Client s3 = S3Client.builder()
                     .endpointOverride(URI.create(endpoint))
                     .region(Region.of("eu-west-3"))
                     .credentialsProvider(identifiants)
                     .forcePathStyle(true)
                     .build()) {
            for (SQSEvent.SQSMessage message : evenement.getRecords()) {
                try {
                    JsonNode corps = MAPPER.readTree(message.getBody());
                    if ("s3:TestEvent".equals(corps.path("Event").asText())) {
                        System.out.println("ignore s3:TestEvent");
                        continue;
                    }
                    Emprunt emprunt = extraire(corps, s3, bucket, message.getMessageId());
                    String resultat = traiter(dynamo, table, emprunt);
                    if (resultat.equals("traite")) {
                        traites++;
                    } else {
                        deja++;
                    }
                } catch (Exception e) {
                    System.out.println("ECHEC message " + message.getMessageId() + " : " + e.getMessage());
                    throw new IllegalStateException(e);
                }
            }
        }
        String bilan = "{\"traites\":" + traites + ",\"dejaTraites\":" + deja + "}";
        System.out.println("fin : " + bilan);
        return bilan;
    }

    private Emprunt extraire(JsonNode corps, S3Client s3, String bucket, String messageId)
            throws Exception {
        if (corps.has("Records") && corps.path("Records").get(0).has("s3")) {
            String cle = URLDecoder.decode(corps.path("Records").get(0)
                    .path("s3").path("object").path("key").asText(), StandardCharsets.UTF_8);
            try {
                byte[] octets = s3.getObjectAsBytes(GetObjectRequest.builder()
                        .bucket(bucket).key(cle).build()).asByteArray();
                return MAPPER.readValue(octets, Emprunt.class);
            } catch (NoSuchKeyException e) {
                throw new IllegalStateException("objet S3 introuvable : " + cle, e);
            }
        }
        return MAPPER.treeToValue(corps, Emprunt.class);
    }

    private String traiter(DynamoDbClient dynamo, String table, Emprunt emprunt) {
        String maintenant = Instant.now().toString();
        try {
            dynamo.updateItem(UpdateItemRequest.builder()
                    .tableName(table)
                    .key(Map.of("empruntId", AttributeValue.fromS(emprunt.empruntId())))
                    .updateExpression("SET statut = :retourne, traiteLe = :maintenant, "
                            + "traitements = if_not_exists(traitements, :zero) + :un")
                    .conditionExpression("attribute_exists(empruntId) AND attribute_not_exists(traiteLe)")
                    .expressionAttributeValues(Map.of(
                            ":retourne", AttributeValue.fromS("RETOURNE"),
                            ":maintenant", AttributeValue.fromS(maintenant),
                            ":zero", AttributeValue.fromN("0"),
                            ":un", AttributeValue.fromN("1")))
                    .build());
            System.out.println("traite " + emprunt.empruntId() + " (isbn " + emprunt.isbn() + ")");
            return "traite";
        } catch (ConditionalCheckFailedException e) {
            boolean existe = !dynamo.getItem(GetItemRequest.builder()
                    .tableName(table)
                    .key(Map.of("empruntId", AttributeValue.fromS(emprunt.empruntId())))
                    .consistentRead(true)
                    .build()).item().isEmpty();
            if (!existe) {
                throw new IllegalStateException("emprunt inconnu : " + emprunt.empruntId());
            }
            System.out.println("deja traite " + emprunt.empruntId());
            return "deja";
        }
    }
}
