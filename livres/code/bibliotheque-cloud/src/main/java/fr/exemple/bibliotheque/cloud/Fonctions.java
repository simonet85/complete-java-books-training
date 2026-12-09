package fr.exemple.bibliotheque.cloud;

import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.cloudwatchlogs.model.FilterLogEventsRequest;
import software.amazon.awssdk.services.cloudwatchlogs.model.ResourceNotFoundException;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.CreateEventSourceMappingRequest;
import software.amazon.awssdk.services.lambda.model.CreateFunctionRequest;
import software.amazon.awssdk.services.lambda.model.Environment;
import software.amazon.awssdk.services.lambda.model.FunctionCode;
import software.amazon.awssdk.services.lambda.model.FunctionConfiguration;
import software.amazon.awssdk.services.lambda.model.GetFunctionRequest;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;
import software.amazon.awssdk.services.lambda.model.LastUpdateStatus;
import software.amazon.awssdk.services.lambda.model.ListEventSourceMappingsRequest;
import software.amazon.awssdk.services.lambda.model.State;
import software.amazon.awssdk.services.lambda.model.UpdateFunctionCodeRequest;
import software.amazon.awssdk.services.lambda.model.UpdateFunctionConfigurationRequest;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Deploiement, invocation et journaux de la fonction de retour. */
public final class Fonctions implements AutoCloseable {

    private final LambdaClient lambda;
    private final S3Client s3;
    private final CloudWatchLogsClient logs;
    private final String roleArn;

    public Fonctions(String roleArn) {
        this.lambda = Config.lambda();
        this.s3 = Config.s3();
        this.logs = Config.logs();
        this.roleArn = roleArn;
    }

    public String deployer() throws Exception {
        Path jar = Path.of("target", "fonction-retour.jar");
        if (!Files.exists(jar)) {
            throw new IllegalStateException("target/fonction-retour.jar absent : lancer mvn package");
        }
        byte[] zip = zipper(jar);
        String cle = "code/fonction-retour-" + Instant.now().toEpochMilli() + ".zip";
        s3.putObject(PutObjectRequest.builder()
                        .bucket(Config.BUCKET)
                        .key(cle)
                        .contentType("application/zip")
                        .build(),
                RequestBody.fromBytes(zip));

        Environment environnement = Environment.builder()
                .variables(Map.of(
                        "LOCALSTACK_ENDPOINT", "http://host.docker.internal:4566",
                        "TABLE_EMPRUNTS", Config.TABLE_EMPRUNTS,
                        "BUCKET", Config.BUCKET,
                        "AWS_ACCESS_KEY_ID", "test",
                        "AWS_SECRET_ACCESS_KEY", "test",
                        "AWS_REGION", Config.REGION))
                .build();

        boolean existe = existe();
        if (!existe) {
            lambda.createFunction(CreateFunctionRequest.builder()
                    .functionName(Config.FONCTION)
                    .runtime("java17")
                    .role(roleArn)
                    .handler("fr.exemple.bibliotheque.cloud.FonctionRetour::handleRequest")
                    .code(FunctionCode.builder().s3Bucket(Config.BUCKET).s3Key(cle).build())
                    .timeout(60)
                    .memorySize(1024)
                    .environment(environnement)
                    .build());
        } else {
            lambda.updateFunctionCode(UpdateFunctionCodeRequest.builder()
                    .functionName(Config.FONCTION)
                    .s3Bucket(Config.BUCKET)
                    .s3Key(cle)
                    .build());
            attendreEtat();
            lambda.updateFunctionConfiguration(UpdateFunctionConfigurationRequest.builder()
                    .functionName(Config.FONCTION)
                    .role(roleArn)
                    .timeout(60)
                    .environment(environnement)
                    .build());
        }
        attendreEtat();
        FunctionConfiguration configuration = fonction();
        return "fonction " + configuration.functionName()
                + " : " + configuration.stateAsString()
                + ", " + configuration.runtimeAsString()
                + ", " + configuration.memorySize() + " Mo, "
                + zip.length + " octets";
    }

    public String invoquer(String payload) {
        InvokeResponse reponse = lambda.invoke(InvokeRequest.builder()
                .functionName(Config.FONCTION)
                .payload(SdkBytes.fromUtf8String(payload))
                .logType("Tail")
                .build());
        String corps = reponse.payload().asUtf8String();
        String fin = reponse.functionError() == null ? "succes" : "erreur " + reponse.functionError();
        return "invocation " + fin + " (HTTP " + reponse.statusCode() + ") : " + corps;
    }

    public String invoquerEmprunt(Emprunt emprunt) {
        String corps = Json.ecrire(emprunt);
        String echappe = corps.replace("\\", "\\\\").replace("\"", "\\\"");
        String evenement = "{\"Records\":[{\"messageId\":\"" + emprunt.empruntId()
                + "\",\"receiptHandle\":\"local\",\"body\":\"" + echappe
                + "\",\"attributes\":{},\"messageAttributes\":{},\"eventSource\":\"aws:sqs\"}]}";
        return invoquer(evenement);
    }

    public void declencher(String queueArn) {
        List<software.amazon.awssdk.services.lambda.model.EventSourceMappingConfiguration> existants =
                lambda.listEventSourceMappings(ListEventSourceMappingsRequest.builder()
                        .functionName(Config.FONCTION).build()).eventSourceMappings();
        boolean deja = existants.stream().anyMatch(m -> m.eventSourceArn().equals(queueArn));
        if (!deja) {
            lambda.createEventSourceMapping(CreateEventSourceMappingRequest.builder()
                    .functionName(Config.FONCTION)
                    .eventSourceArn(queueArn)
                    .batchSize(1)
                    .enabled(true)
                    .build());
        }
    }

    public List<String> journaux(int minutes) {
        long debut = Instant.now().minusSeconds(minutes * 60L).toEpochMilli();
        try {
            return logs.filterLogEvents(FilterLogEventsRequest.builder()
                            .logGroupName("/aws/lambda/" + Config.FONCTION)
                            .startTime(debut)
                            .limit(50)
                            .build())
                    .events().stream()
                    .map(e -> e.message().strip())
                    .filter(m -> !m.isBlank())
                    .toList();
        } catch (ResourceNotFoundException e) {
            return List.of("(aucun journal : la fonction n'a pas encore ete invoquee)");
        }
    }

    public String etat() {
        FunctionConfiguration configuration = fonction();
        int mappings = lambda.listEventSourceMappings(ListEventSourceMappingsRequest.builder()
                .functionName(Config.FONCTION).build()).eventSourceMappings().size();
        return Config.FONCTION + " : " + configuration.stateAsString()
                + ", code " + configuration.codeSize() + " octets, "
                + mappings + " declencheur(s) SQS";
    }

    private FunctionConfiguration fonction() {
        return lambda.getFunction(GetFunctionRequest.builder()
                .functionName(Config.FONCTION).build()).configuration();
    }

    private boolean existe() {
        try {
            fonction();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void attendreEtat() {
        for (int i = 0; i < 60; i++) {
            FunctionConfiguration configuration = fonction();
            boolean actif = configuration.state() == State.ACTIVE;
            boolean stable = configuration.lastUpdateStatus() == null
                    || configuration.lastUpdateStatus() == LastUpdateStatus.SUCCESSFUL;
            if (actif && stable) {
                return;
            }
            try {
                Thread.sleep(1_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
        }
        throw new IllegalStateException("fonction non active apres 60 s");
    }

    private static byte[] zipper(Path jar) throws Exception {
        ByteArrayOutputStream octets = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(octets, StandardCharsets.UTF_8)) {
            zip.putNextEntry(new ZipEntry("lib/fonction-retour.jar"));
            zip.write(Files.readAllBytes(jar));
            zip.closeEntry();
        }
        return octets.toByteArray();
    }

    @Override
    public void close() {
        logs.close();
        s3.close();
        lambda.close();
    }
}
