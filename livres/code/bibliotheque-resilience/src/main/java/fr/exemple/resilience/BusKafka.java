package fr.exemple.resilience;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Le même contrat, porté par Kafka : la clé du message est l'identifiant de l'événement, le
 * type voyage dans un en-tête. Deux groupes différents relisent les mêmes messages.
 */
public final class BusKafka implements BusEvenements {

    public static final String TOPIC = "emprunts";

    private final KafkaProducer<String, String> producteur;
    private final KafkaConsumer<String, String> consommateur;
    private final String topic;

    public BusKafka(String bootstrap, String topic, String groupe) {
        this.topic = topic;
        Properties commun = new Properties();
        commun.put("bootstrap.servers", bootstrap);
        commun.put("key.serializer", StringSerializer.class.getName());
        commun.put("value.serializer", StringSerializer.class.getName());
        commun.put("max.block.ms", "5000");
        commun.put("request.timeout.ms", "3000");
        commun.put("delivery.timeout.ms", "5000");
        this.producteur = new KafkaProducer<>(commun);

        Properties lecture = new Properties();
        lecture.put("bootstrap.servers", bootstrap);
        lecture.put("group.id", groupe);
        lecture.put("key.deserializer", StringDeserializer.class.getName());
        lecture.put("value.deserializer", StringDeserializer.class.getName());
        lecture.put("auto.offset.reset", "earliest");
        lecture.put("default.api.timeout.ms", "5000");
        lecture.put("request.timeout.ms", "4000");
        this.consommateur = new KafkaConsumer<>(lecture);
    }

    @Override
    public void publier(Evenement evenement) throws Exception {
        ProducerRecord<String, String> message = new ProducerRecord<>(
                topic, evenement.evenementId(), evenement.payload());
        message.headers().add("type", evenement.type().getBytes(StandardCharsets.UTF_8));
        producteur.send(message).get();
    }

    @Override
    public List<Evenement> recevoir(int maximum, Duration attente) {
        consommateur.subscribe(List.of(topic));
        int essais = Math.max(1, (int) (attente.toMillis() / 200));
        List<Evenement> lot = new ArrayList<>();
        for (int i = 0; i < essais && lot.size() < maximum; i++) {
            ConsumerRecords<String, String> messages = consommateur.poll(Duration.ofMillis(200));
            for (ConsumerRecord<String, String> m : messages) {
                lot.add(new Evenement(m.key(), type(m), m.value()));
                if (lot.size() == maximum) {
                    break;
                }
            }
        }
        return lot;
    }

    private static String type(ConsumerRecord<String, String> message) {
        Header entete = message.headers().lastHeader("type");
        return entete == null ? "" : new String(entete.value(), StandardCharsets.UTF_8);
    }

    @Override
    public void close() {
        try {
            producteur.close(Duration.ofSeconds(2));
        } finally {
            consommateur.close(Duration.ofSeconds(2));
        }
    }
}
