package fr.exemple.bibliotheque;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * L'API de la bibliothèque, instrumentée : Actuator, métriques Micrometer,
 * journaux JSON et traces OpenTelemetry. Le métier est celui du tome 10.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class BibliothequeObservabiliteApplication {

    public static void main(String[] args) {
        SpringApplication.run(BibliothequeObservabiliteApplication.class, args);
    }
}
