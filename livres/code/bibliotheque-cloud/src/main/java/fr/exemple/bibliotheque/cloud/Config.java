package fr.exemple.bibliotheque.cloud;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sts.StsClient;

import java.net.URI;

/** Adresses et identifiants de l'atelier : tout pointe vers LocalStack. */
public final class Config {

    public static final String REGION = "eu-west-3";
    public static final String BUCKET = "bibliotheque-cloud";
    public static final String TABLE_LIVRES = "bibliotheque_livres";
    public static final String TABLE_EMPRUNTS = "bibliotheque_emprunts";
    public static final String FILE_EMPRUNTS = "emprunts-file";
    public static final String FILE_EMPRUNTS_DLQ = "emprunts-dlq";
    public static final String FILE_DEMONSTRATION = "demonstration-file";
    public static final String FILE_RETOURS_FIFO = "retours.fifo";
    public static final String FILE_PANNES = "pannes-file";
    public static final String FILE_PANNES_DLQ = "pannes-dlq";
    public static final String FILE_DEPOTS = "depots-file";
    public static final String FONCTION = "bibliotheque-retours";
    public static final String ROLE_LAMBDA = "bibliotheque-lambda";
    public static final String UTILISATEUR_CI = "ci-publication";

    private static final URI ENDPOINT = URI.create(
            System.getenv().getOrDefault("AWS_ENDPOINT_URL", "http://127.0.0.1:4566"));

    public static URI endpoint() {
        return ENDPOINT;
    }

    public static Region region() {
        return Region.of(REGION);
    }

    public static StaticCredentialsProvider identifiants() {
        String cle = System.getenv().getOrDefault("AWS_ACCESS_KEY_ID", "test");
        String secret = System.getenv().getOrDefault("AWS_SECRET_ACCESS_KEY", "test");
        return StaticCredentialsProvider.create(AwsBasicCredentials.create(cle, secret));
    }

    public static S3Client s3() {
        return S3Client.builder()
                .endpointOverride(ENDPOINT)
                .region(region())
                .credentialsProvider(identifiants())
                .forcePathStyle(true)
                .build();
    }

    public static S3Presigner presigner() {
        return S3Presigner.builder()
                .endpointOverride(ENDPOINT)
                .region(region())
                .credentialsProvider(identifiants())
                .build();
    }

    public static DynamoDbClient dynamo() {
        return DynamoDbClient.builder()
                .endpointOverride(ENDPOINT)
                .region(region())
                .credentialsProvider(identifiants())
                .build();
    }

    public static SqsClient sqs() {
        return SqsClient.builder()
                .endpointOverride(ENDPOINT)
                .region(region())
                .credentialsProvider(identifiants())
                .build();
    }

    public static LambdaClient lambda() {
        return LambdaClient.builder()
                .endpointOverride(ENDPOINT)
                .region(region())
                .credentialsProvider(identifiants())
                .build();
    }

    public static IamClient iam() {
        return IamClient.builder()
                .endpointOverride(ENDPOINT)
                .region(region())
                .credentialsProvider(identifiants())
                .build();
    }

    public static StsClient sts() {
        return StsClient.builder()
                .endpointOverride(ENDPOINT)
                .region(region())
                .credentialsProvider(identifiants())
                .build();
    }

    public static CloudWatchLogsClient logs() {
        return CloudWatchLogsClient.builder()
                .endpointOverride(ENDPOINT)
                .region(region())
                .credentialsProvider(identifiants())
                .build();
    }

    private Config() {
    }
}
