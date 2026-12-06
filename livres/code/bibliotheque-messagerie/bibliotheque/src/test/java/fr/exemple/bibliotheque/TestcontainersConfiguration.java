package fr.exemple.bibliotheque;

import java.time.Duration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.OracleContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Pour les tests : Oracle et Kafka neufs, dans des conteneurs, démarrés par Testcontainers.
 * @ServiceConnection donne leurs adresses à Spring Boot : aucune configuration.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    // « static » : un seul conteneur de chaque pour toute la série de tests
    static final OracleContainer ORACLE =
            new OracleContainer(DockerImageName.parse("gvenzl/oracle-xe:21-slim-faststart")
                    .asCompatibleSubstituteFor("gvenzl/oracle-xe"))
                    // sur un poste chargé (Oracle et Kafka ensemble), le démarrage dépasse le délai par défaut
                    .withStartupTimeout(Duration.ofMinutes(8));

    static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:4.4.0");

    // destroyMethod = "" : ce n'est pas Spring qui les ferme, mais Spring Boot (son module
    // Testcontainers), à la fin de la série de tests ; voir aussi pom.xml (maven-surefire-plugin)
    @Bean(destroyMethod = "")
    @ServiceConnection
    OracleContainer oracle() {
        return ORACLE;
    }

    @Bean(destroyMethod = "")
    @ServiceConnection
    KafkaContainer kafka() {
        return KAFKA;
    }
}
