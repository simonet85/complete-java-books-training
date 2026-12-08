package fr.exemple.bibliotheque.commun;

import fr.exemple.bibliotheque.livre.LivreRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Ce que Micrometer ne peut pas deviner : l'état du catalogue, lu au moment du scrape. */
@Configuration(proxyBeanMethods = false)
public class ObservabiliteConfiguration {

    @Bean
    Gauge livresEnRayon(LivreRepository livres, MeterRegistry metres) {
        return Gauge.builder("bibliotheque.livres", livres, depot -> depot.count())
                .description("nombre de livres au catalogue")
                .register(metres);
    }
}
