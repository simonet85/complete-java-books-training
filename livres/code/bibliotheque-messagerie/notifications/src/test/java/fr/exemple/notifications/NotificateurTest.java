package fr.exemple.notifications;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.kafka.autoconfigure.KafkaConnectionDetails;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;

/** L'application entière sur un vrai Kafka (Testcontainers) : on écrit dans le sujet, elle lit. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class NotificateurTest {

    static final String SUJET = "bibliotheque.emprunts";

    @Autowired
    KafkaTemplate<String, String> kafka;

    @Autowired
    BoiteEnvoi boite;

    @Autowired
    KafkaConnectionDetails connexion;

    @Test
    void un_message_devient_une_notification() {
        kafka.send(SUJET, "2", """
                {"type": "RETARD", "idEmprunt": 1, "idMembre": 2, "isbn": "9782253004226",
                 "titre": "Germinal", "date": "2026-11-23", "joursDeRetard": 8}""");

        // la lecture est asynchrone : on attend (au plus 30 secondes) que la notification arrive
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(boite.toutes()).contains(
                        "membre 2 : rappel : « Germinal » devait revenir le 2026-11-23 (8 jours de retard)"));
    }

    @Test
    void un_message_illisible_part_dans_le_sujet_des_erreurs() {
        kafka.send(SUJET, "1", "pas du json");

        Map<String, Object> config = KafkaTestUtils.consumerProps(
                String.join(",", connexion.getBootstrapServers()), "test-erreurs");
        config.put("auto.offset.reset", "earliest");
        try (Consumer<String, String> lecteur = new DefaultKafkaConsumerFactory<>(config,
                new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            lecteur.subscribe(List.of(KafkaConfiguration.SUJET_ERREURS));
            assertThat(KafkaTestUtils.getSingleRecord(lecteur, KafkaConfiguration.SUJET_ERREURS,
                    Duration.ofSeconds(30)).value()).isEqualTo("pas du json");
        }
    }
}
