package fr.exemple.bibliotheque.cloud;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemRequest;
import software.amazon.awssdk.services.dynamodb.model.DeleteTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.Put;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.dynamodb.model.Select;
import software.amazon.awssdk.services.dynamodb.model.TableStatus;
import software.amazon.awssdk.services.dynamodb.model.TimeToLiveSpecification;
import software.amazon.awssdk.services.dynamodb.model.TransactWriteItem;
import software.amazon.awssdk.services.dynamodb.model.TransactWriteItemsRequest;
import software.amazon.awssdk.services.dynamodb.model.TransactionCanceledException;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;
import software.amazon.awssdk.services.dynamodb.model.UpdateTimeToLiveRequest;
import software.amazon.awssdk.services.dynamodb.model.WriteRequest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Les deux tables : le catalogue (genre + isbn) et les emprunts (empruntId). */
public final class DynamoBiblio implements AutoCloseable {

    private final DynamoDbClient dynamo;

    public DynamoBiblio() {
        this.dynamo = Config.dynamo();
    }

    public void creerTables() {
        creerTable(Config.TABLE_LIVRES, "genre", "isbn",
                GlobalSecondaryIndex.builder()
                        .indexName("par_annee")
                        .keySchema(cle("annee", KeyType.HASH), cle("isbn", KeyType.RANGE))
                        .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                        .build(),
                new AttributeDefinition[]{
                        attribut("genre", ScalarAttributeType.S),
                        attribut("isbn", ScalarAttributeType.S),
                        attribut("annee", ScalarAttributeType.N)
                });
        creerTable(Config.TABLE_EMPRUNTS, "empruntId", null, null,
                attribut("empruntId", ScalarAttributeType.S));
        dynamo.updateTimeToLive(UpdateTimeToLiveRequest.builder()
                .tableName(Config.TABLE_EMPRUNTS)
                .timeToLiveSpecification(TimeToLiveSpecification.builder()
                        .attributeName("expireLe")
                        .enabled(true)
                        .build())
                .build());
    }

    private void creerTable(String nom, String partition, String tri, GlobalSecondaryIndex index,
                            AttributeDefinition... attributs) {
        try {
            dynamo.describeTable(DescribeTableRequest.builder().tableName(nom).build());
            return;
        } catch (Exception e) {
            // table absente : on la cree
        }
        List<KeySchemaElement> schema = new ArrayList<>();
        schema.add(cle(partition, KeyType.HASH));
        if (tri != null) {
            schema.add(cle(tri, KeyType.RANGE));
        }
        CreateTableRequest.Builder requete = CreateTableRequest.builder()
                .tableName(nom)
                .keySchema(schema)
                .attributeDefinitions(attributs)
                .billingMode(BillingMode.PAY_PER_REQUEST);
        if (index != null) {
            requete.globalSecondaryIndexes(index);
        }
        dynamo.createTable(requete.build());
        attendreTable(nom);
    }

    private void attendreTable(String nom) {
        for (int i = 0; i < 40; i++) {
            TableStatus etat = dynamo.describeTable(DescribeTableRequest.builder()
                    .tableName(nom).build()).table().tableStatus();
            if (etat == TableStatus.ACTIVE) {
                return;
            }
            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
        }
        throw new IllegalStateException("table non active : " + nom);
    }

    public void charger(List<Livre> livres) {
        for (int debut = 0; debut < livres.size(); debut += 25) {
            List<WriteRequest> ecritures = new ArrayList<>();
            for (Livre livre : livres.subList(debut, Math.min(debut + 25, livres.size()))) {
                ecritures.add(WriteRequest.builder()
                        .putRequest(b -> b.item(itemLivre(livre)))
                        .build());
            }
            dynamo.batchWriteItem(b -> b.requestItems(Map.of(Config.TABLE_LIVRES, ecritures)));
        }
    }

    public Optional<Livre> fiche(String genre, String isbn) {
        GetItemRequest requete = GetItemRequest.builder()
                .tableName(Config.TABLE_LIVRES)
                .key(Map.of("genre", AttributeValue.fromS(genre),
                        "isbn", AttributeValue.fromS(isbn)))
                .build();
        Map<String, AttributeValue> item = dynamo.getItem(requete).item();
        return item.isEmpty() ? Optional.empty() : Optional.of(livre(item));
    }

    public List<Livre> parGenre(String genre, int limite) {
        return dynamo.query(QueryRequest.builder()
                        .tableName(Config.TABLE_LIVRES)
                        .keyConditionExpression("#g = :g")
                        .expressionAttributeNames(Map.of("#g", "genre"))
                        .expressionAttributeValues(Map.of(":g", AttributeValue.fromS(genre)))
                        .limit(limite)
                        .build())
                .items().stream().map(this::livre).toList();
    }

    public List<Livre> parAnnee(int annee) {
        return dynamo.query(QueryRequest.builder()
                        .tableName(Config.TABLE_LIVRES)
                        .indexName("par_annee")
                        .keyConditionExpression("#a = :a")
                        .expressionAttributeNames(Map.of("#a", "annee"))
                        .expressionAttributeValues(Map.of(":a", AttributeValue.fromN(Integer.toString(annee))))
                        .build())
                .items().stream().map(this::livre).toList();
    }

    public String doublon(Livre livre) {
        try {
            dynamo.putItem(PutItemRequest.builder()
                    .tableName(Config.TABLE_LIVRES)
                    .item(itemLivre(livre))
                    .conditionExpression("attribute_not_exists(isbn)")
                    .build());
            return "ecrit";
        } catch (ConditionalCheckFailedException e) {
            Optional<Livre> existant = fiche(livre.genre(), livre.isbn());
            return "refuse : " + existant.map(Livre::titre).orElse("(illisible)");
        }
    }

    public void supprimer(String genre, String isbn) {
        dynamo.deleteItem(DeleteItemRequest.builder()
                .tableName(Config.TABLE_LIVRES)
                .key(Map.of("genre", AttributeValue.fromS(genre),
                        "isbn", AttributeValue.fromS(isbn)))
                .build());
    }

    public String versionner(String genre, String isbn) {
        Map<String, AttributeValue> item = dynamo.getItem(GetItemRequest.builder()
                .tableName(Config.TABLE_LIVRES)
                .key(Map.of("genre", AttributeValue.fromS(genre),
                        "isbn", AttributeValue.fromS(isbn)))
                .consistentRead(true)
                .build()).item();
        if (item.isEmpty()) {
            return "livre introuvable";
        }
        int version = Integer.parseInt(item.get("version").n());
        String titre = item.get("titre").s();
        String premier = modifierTitre(genre, isbn, titre + " (relu)", version);
        String second = modifierTitre(genre, isbn, titre + " (encore)", version);
        return "version " + version + " : " + premier + " ; rejeu : " + second;
    }

    private String modifierTitre(String genre, String isbn, String titre, int versionAttendue) {
        try {
            dynamo.updateItem(UpdateItemRequest.builder()
                    .tableName(Config.TABLE_LIVRES)
                    .key(Map.of("genre", AttributeValue.fromS(genre),
                            "isbn", AttributeValue.fromS(isbn)))
                    .updateExpression("SET titre = :t, version = :nouvelle")
                    .conditionExpression("version = :attendue")
                    .expressionAttributeValues(Map.of(
                            ":t", AttributeValue.fromS(titre),
                            ":nouvelle", AttributeValue.fromN(Integer.toString(versionAttendue + 1)),
                            ":attendue", AttributeValue.fromN(Integer.toString(versionAttendue))))
                    .build());
            return "accepte (version " + (versionAttendue + 1) + ")";
        } catch (ConditionalCheckFailedException e) {
            return "refuse (version devenue obsolete)";
        }
    }

    public String transaction() {
        String genre = "Essai";
        Livre premier = new Livre("9789999999901", "Transaction A", "Awa Koffi", genre, 2020);
        Livre second = new Livre("9789999999902", "Transaction B", "Awa Koffi", genre, 2021);
        try {
            dynamo.transactWriteItems(TransactWriteItemsRequest.builder()
                    .transactItems(
                            TransactWriteItem.builder()
                                    .put(Put.builder()
                                            .tableName(Config.TABLE_LIVRES)
                                            .item(itemLivre(premier))
                                            .conditionExpression("attribute_not_exists(isbn)")
                                            .build())
                                    .build(),
                            TransactWriteItem.builder()
                                    .put(Put.builder()
                                            .tableName(Config.TABLE_LIVRES)
                                            .item(itemLivre(second))
                                            .conditionExpression("attribute_exists(isbn)")
                                            .build())
                                    .build())
                    .build());
            return "transaction acceptee";
        } catch (TransactionCanceledException e) {
            boolean a = fiche(genre, premier.isbn()).isPresent();
            boolean b = fiche(genre, second.isbn()).isPresent();
            return "transaction annulee ; A present=" + a + ", B present=" + b;
        }
    }

    public void creerEmprunt(Emprunt emprunt) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("empruntId", AttributeValue.fromS(emprunt.empruntId()));
        item.put("isbn", AttributeValue.fromS(emprunt.isbn()));
        item.put("adherent", AttributeValue.fromS(emprunt.adherent()));
        item.put("retourLe", AttributeValue.fromS(emprunt.retourLe()));
        item.put("statut", AttributeValue.fromS("EN_COURS"));
        item.put("traitements", AttributeValue.fromN("0"));
        item.put("expireLe", AttributeValue.fromN(
                Long.toString(Instant.parse(emprunt.retourLe()).plusSeconds(86_400).getEpochSecond())));
        dynamo.putItem(PutItemRequest.builder()
                .tableName(Config.TABLE_EMPRUNTS)
                .item(item)
                .build());
    }

    public Optional<Map<String, String>> emprunt(String empruntId) {
        Map<String, AttributeValue> item = dynamo.getItem(GetItemRequest.builder()
                .tableName(Config.TABLE_EMPRUNTS)
                .key(Map.of("empruntId", AttributeValue.fromS(empruntId)))
                .consistentRead(true)
                .build()).item();
        if (item.isEmpty()) {
            return Optional.empty();
        }
        Map<String, String> lisible = new HashMap<>();
        item.forEach((cle, valeur) -> lisible.put(cle,
                valeur.s() != null ? valeur.s() : valeur.n() != null ? valeur.n() : valeur.toString()));
        return Optional.of(lisible);
    }

    public int compter(String table) {
        return dynamo.scan(ScanRequest.builder()
                        .tableName(table)
                        .select(Select.COUNT)
                        .build())
                .count();
    }

    public void supprimerTable(String nom) {
        try {
            dynamo.deleteTable(DeleteTableRequest.builder().tableName(nom).build());
        } catch (Exception e) {
            // absente : rien a faire
        }
    }

    private Map<String, AttributeValue> itemLivre(Livre livre) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("genre", AttributeValue.fromS(livre.genre()));
        item.put("isbn", AttributeValue.fromS(livre.isbn()));
        item.put("titre", AttributeValue.fromS(livre.titre()));
        item.put("auteur", AttributeValue.fromS(livre.auteur()));
        item.put("annee", AttributeValue.fromN(Integer.toString(livre.annee())));
        item.put("version", AttributeValue.fromN("1"));
        return item;
    }

    private Livre livre(Map<String, AttributeValue> item) {
        return new Livre(item.get("isbn").s(), item.get("titre").s(),
                item.get("auteur").s(), item.get("genre").s(),
                Integer.parseInt(item.get("annee").n()));
    }

    private static KeySchemaElement cle(String nom, KeyType type) {
        return KeySchemaElement.builder().attributeName(nom).keyType(type).build();
    }

    private static AttributeDefinition attribut(String nom, ScalarAttributeType type) {
        return AttributeDefinition.builder().attributeName(nom).attributeType(type).build();
    }

    public DynamoDbClient client() {
        return dynamo;
    }

    @Override
    public void close() {
        dynamo.close();
    }
}
