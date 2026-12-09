package fr.exemple.bibliotheque.cloud;

import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.BucketVersioningStatus;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.Delete;
import software.amazon.awssdk.services.s3.model.Event;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.ListObjectVersionsRequest;
import software.amazon.awssdk.services.s3.model.ListObjectVersionsResponse;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.NotificationConfiguration;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.services.s3.model.PutBucketNotificationConfigurationRequest;
import software.amazon.awssdk.services.s3.model.PutBucketVersioningRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.model.QueueConfiguration;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.VersioningConfiguration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Le catalogue objet par objet : depots, lectures, versions et URL signee. */
public final class Stockage implements AutoCloseable {

    private final S3Client s3;
    private final S3Presigner presigner;

    public Stockage() {
        this.s3 = Config.s3();
        this.presigner = Config.presigner();
    }

    public void creerBucket() {
        try {
            s3.headBucket(HeadBucketRequest.builder().bucket(Config.BUCKET).build());
        } catch (S3Exception e) {
            if (e.statusCode() != 404) {
                throw e;
            }
            s3.createBucket(CreateBucketRequest.builder().bucket(Config.BUCKET).build());
        }
    }

    public void activerVersions() {
        s3.putBucketVersioning(PutBucketVersioningRequest.builder()
                .bucket(Config.BUCKET)
                .versioningConfiguration(VersioningConfiguration.builder()
                        .status(BucketVersioningStatus.ENABLED)
                        .build())
                .build());
    }

    public PutObjectResponse deposer(Livre livre) {
        PutObjectRequest requete = PutObjectRequest.builder()
                .bucket(Config.BUCKET)
                .key(livre.cleObjet())
                .contentType("application/json")
                .metadata(Map.of(
                        "genre", livre.genre().toLowerCase(),
                        "annee", Integer.toString(livre.annee()),
                        "source", "bibliotheque"))
                .build();
        return s3.putObject(requete,
                RequestBody.fromString(Json.ecrire(livre), StandardCharsets.UTF_8));
    }

    public PutObjectResponse deposer(String cle, String contenu, String type) {
        return s3.putObject(PutObjectRequest.builder()
                        .bucket(Config.BUCKET)
                        .key(cle)
                        .contentType(type)
                        .build(),
                RequestBody.fromString(contenu, StandardCharsets.UTF_8));
    }

    public void deposerEmprunt(Emprunt emprunt) {
        deposer(emprunt.cleObjet(), Json.ecrire(emprunt), "application/json");
    }

    public ResponseBytes<GetObjectResponse> lire(String cle) {
        return s3.getObjectAsBytes(GetObjectRequest.builder()
                .bucket(Config.BUCKET)
                .key(cle)
                .build());
    }

    public List<String> lister(String prefixe) {
        return s3.listObjectsV2(ListObjectsV2Request.builder()
                        .bucket(Config.BUCKET)
                        .prefix(prefixe)
                        .build())
                .contents().stream()
                .map(o -> o.key() + " (" + o.size() + " o)")
                .toList();
    }

    public ListObjectVersionsResponse versions(String cle) {
        return s3.listObjectVersions(ListObjectVersionsRequest.builder()
                .bucket(Config.BUCKET)
                .prefix(cle)
                .build());
    }

    public PresignedGetObjectRequest presigner(String cle, Duration duree) {
        return presigner.presignGetObject(GetObjectPresignRequest.builder()
                .signatureDuration(duree)
                .getObjectRequest(GetObjectRequest.builder()
                        .bucket(Config.BUCKET)
                        .key(cle)
                        .build())
                .build());
    }

    public void configurerNotifications(String queueDepotsArn, String queueRetoursArn) {
        QueueConfiguration depots = QueueConfiguration.builder()
                .queueArn(queueDepotsArn)
                .events(Event.S3_OBJECT_CREATED)
                .filter(f -> f.key(k -> k.filterRules(
                        r -> r.name("prefix").value("depots/"))))
                .build();
        QueueConfiguration retours = QueueConfiguration.builder()
                .queueArn(queueRetoursArn)
                .events(Event.S3_OBJECT_CREATED)
                .filter(f -> f.key(k -> k.filterRules(
                        r -> r.name("prefix").value("retours/"))))
                .build();
        s3.putBucketNotificationConfiguration(PutBucketNotificationConfigurationRequest.builder()
                .bucket(Config.BUCKET)
                .notificationConfiguration(NotificationConfiguration.builder()
                        .queueConfigurations(depots, retours)
                        .build())
                .build());
    }

    public void supprimer(String cle) {
        s3.deleteObjects(b -> b.bucket(Config.BUCKET)
                .delete(Delete.builder()
                        .objects(ObjectIdentifier.builder().key(cle).build())
                        .build()));
    }

    public int compter(String prefixe) {
        return s3.listObjectsV2(ListObjectsV2Request.builder()
                        .bucket(Config.BUCKET)
                        .prefix(prefixe)
                        .build())
                .contents().size();
    }

    public S3Client s3() {
        return s3;
    }

    @Override
    public void close() {
        presigner.close();
        s3.close();
    }
}
