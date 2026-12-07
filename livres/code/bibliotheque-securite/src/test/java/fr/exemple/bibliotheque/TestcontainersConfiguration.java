package fr.exemple.bibliotheque;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.OracleContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Pour les tests : une base Oracle neuve, dans un conteneur, démarrée par Testcontainers.
 * @ServiceConnection donne son adresse et ses identifiants à Spring Boot : aucune configuration.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    // « static » : un seul conteneur pour toute la série de tests, même si plusieurs
    // contextes Spring l'importent (@DataJpaTest, @SpringBootTest...)
    static final OracleContainer ORACLE =
            new OracleContainer(DockerImageName.parse("gvenzl/oracle-xe:21-slim-faststart")
                    .asCompatibleSubstituteFor("gvenzl/oracle-xe"));

    // destroyMethod = "" : Spring ne l'arrête pas à la fermeture d'un contexte (un autre peut encore
    // s'en servir) ; Testcontainers le supprime à la fin des tests
    @Bean(destroyMethod = "")
    @ServiceConnection
    OracleContainer oracle() {
        return ORACLE;
    }
}
