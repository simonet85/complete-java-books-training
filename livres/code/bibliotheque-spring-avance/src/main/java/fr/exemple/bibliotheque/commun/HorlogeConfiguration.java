package fr.exemple.bibliotheque.commun;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HorlogeConfiguration {

    @Bean
    public Clock horloge(@Value("${bibliotheque.date}") String date) {
        ZoneId zone = ZoneId.of("Europe/Paris");
        return Clock.fixed(LocalDate.parse(date).atStartOfDay(zone).toInstant(), zone);
    }
}
