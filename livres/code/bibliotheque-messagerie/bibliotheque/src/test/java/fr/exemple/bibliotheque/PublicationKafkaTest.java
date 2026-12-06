package fr.exemple.bibliotheque;

import static org.assertj.core.api.Assertions.assertThat;

import fr.exemple.bibliotheque.emprunt.PublicationKafka;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * De la requête HTTP jusqu'au message dans Kafka, sur un vrai Oracle et un vrai Kafka.
 * Pas de @Transactional ici : le message ne part qu'après la validation de la transaction.
 */
@SpringBootTest(properties = "bibliotheque.aujourdhui=2026-12-01")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PublicationKafkaTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void un_emprunt_devient_un_message() {
        assertThat(mvc.post().uri("/emprunts").contentType(MediaType.APPLICATION_JSON)
                .content("{\"isbn\": \"9782070408504\", \"idMembre\": 1}"))
                .hasStatus(HttpStatus.CREATED);

        // un lecteur de test, qui lit le sujet depuis le début
        Map<String, Object> config = KafkaTestUtils.consumerProps(
                TestcontainersConfiguration.KAFKA.getBootstrapServers(), "test-publication");
        config.put("auto.offset.reset", "earliest");
        try (Consumer<String, String> lecteur = new DefaultKafkaConsumerFactory<>(config,
                new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            lecteur.subscribe(List.of(PublicationKafka.SUJET));
            ConsumerRecord<String, String> message =
                    KafkaTestUtils.getSingleRecord(lecteur, PublicationKafka.SUJET, Duration.ofSeconds(30));

            assertThat(message.key()).isEqualTo("1");                       // la clé : le membre
            assertThat(message.value())
                    .contains("\"type\":\"EMPRUNT\"")
                    .contains("\"titre\":\"Candide\"")
                    .contains("\"date\":\"2026-12-22\"");
        }
    }
}
