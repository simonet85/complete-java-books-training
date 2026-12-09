package fr.exemple.bibliotheque.cloud;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.iam.model.AccessKeyMetadata;
import software.amazon.awssdk.services.iam.model.CreateAccessKeyResponse;
import software.amazon.awssdk.services.iam.model.CreateRoleRequest;
import software.amazon.awssdk.services.iam.model.CreateUserRequest;
import software.amazon.awssdk.services.iam.model.GetRoleRequest;
import software.amazon.awssdk.services.iam.model.NoSuchEntityException;
import software.amazon.awssdk.services.iam.model.PutRolePolicyRequest;
import software.amazon.awssdk.services.iam.model.PutUserPolicyRequest;
import software.amazon.awssdk.services.iam.model.Role;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Les identites de l'atelier : role Lambda, utilisateur de publication, audit. */
public final class Identites implements AutoCloseable {

    private static final Path CLE_CI = Path.of("target", "ci-access-key.txt");

    private final IamClient iam;

    public Identites() {
        this.iam = Config.iam();
    }

    public String creerRoleLambda() {
        Role role;
        try {
            role = iam.getRole(GetRoleRequest.builder()
                    .roleName(Config.ROLE_LAMBDA).build()).role();
        } catch (NoSuchEntityException e) {
            role = iam.createRole(CreateRoleRequest.builder()
                    .roleName(Config.ROLE_LAMBDA)
                    .assumeRolePolicyDocument(Politiques.confianceLambda())
                    .description("Execution de la fonction de retour")
                    .build()).role();
        }
        iam.putRolePolicy(PutRolePolicyRequest.builder()
                .roleName(Config.ROLE_LAMBDA)
                .policyName("moindre-privilege")
                .policyDocument(Politiques.roleLambda())
                .build());
        return role.arn();
    }

    public String creerUtilisateurPublication() {
        try {
            iam.createUser(CreateUserRequest.builder()
                    .userName(Config.UTILISATEUR_CI).build());
        } catch (Exception e) {
            // l'utilisateur existe deja : on met seulement la politique a jour
        }
        iam.putUserPolicy(PutUserPolicyRequest.builder()
                .userName(Config.UTILISATEUR_CI)
                .policyName("publication-exports")
                .policyDocument(Politiques.utilisateurPublication())
                .build());
        CreateAccessKeyResponse cle = iam.createAccessKey(b -> b.userName(Config.UTILISATEUR_CI));
        try {
            Files.createDirectories(CLE_CI.getParent());
            Files.writeString(CLE_CI,
                    cle.accessKey().accessKeyId() + "\n" + cle.accessKey().secretAccessKey() + "\n",
                    StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return cle.accessKey().accessKeyId();
    }

    public List<String> utilisateurs() {
        return iam.listUsers().users().stream().map(u -> u.userName()).toList();
    }

    public List<String> roles() {
        return iam.listRoles().roles().stream().map(Role::roleName).toList();
    }

    public List<AccessKeyMetadata> clesUtilisateur() {
        return iam.listAccessKeys(b -> b.userName(Config.UTILISATEUR_CI)).accessKeyMetadata();
    }

    public String politiqueRole() throws Exception {
        String document = iam.getRolePolicy(b -> b
                .roleName(Config.ROLE_LAMBDA)
                .policyName("moindre-privilege")).policyDocument();
        return Json.joli(Json.MAPPER.readTree(URLDecoder.decode(document, StandardCharsets.UTF_8)));
    }

    public String politiqueUtilisateur() throws Exception {
        String document = iam.getUserPolicy(b -> b
                .userName(Config.UTILISATEUR_CI)
                .policyName("publication-exports")).policyDocument();
        return Json.joli(Json.MAPPER.readTree(URLDecoder.decode(document, StandardCharsets.UTF_8)));
    }

    public String matriceDroits() {
        return """
                role Lambda        : s3:GetObject(retours/*), dynamodb:UpdateItem/GetItem(emprunts), logs
                utilisateur CI     : s3:PutObject(exports/*), Deny s3:DeleteObject(*)
                aucun des deux     : Action "*" ni Resource "*"
                """;
    }

    public String testerLimite() {
        if (!Files.exists(CLE_CI)) {
            return "cle absente : lancer d'abord iam-utilisateur";
        }
        try {
            List<String> lignes = Files.readAllLines(CLE_CI, StandardCharsets.UTF_8);
            StaticCredentialsProvider limite = StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(lignes.get(0), lignes.get(1)));
            try (S3Client s3 = S3Client.builder()
                    .endpointOverride(Config.endpoint())
                    .region(Config.region())
                    .credentialsProvider(limite)
                    .forcePathStyle(true)
                    .build()) {
                s3.putObject(PutObjectRequest.builder()
                        .bucket(Config.BUCKET)
                        .key("exports/essai-ci.txt")
                        .build(), software.amazon.awssdk.core.sync.RequestBody.fromString("ci"));
                String depot = "put autorise";
                try {
                    s3.deleteObject(b -> b.bucket(Config.BUCKET).key("exports/essai-ci.txt"));
                    return depot + " ; delete accepte (LocalStack ne fait pas respecter IAM)";
                } catch (S3Exception e) {
                    return depot + " ; delete refuse (" + e.statusCode() + ")";
                }
            }
        } catch (Exception e) {
            return "essai impossible : " + e.getMessage();
        }
    }

    public IamClient client() {
        return iam;
    }

    @Override
    public void close() {
        iam.close();
    }
}
