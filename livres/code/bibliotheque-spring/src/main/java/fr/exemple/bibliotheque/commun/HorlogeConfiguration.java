package fr.exemple.bibliotheque.commun;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Clock n'est pas une classe à nous : on ne peut pas l'annoter @Component.
 * Une méthode @Bean dit à Spring comment en fabriquer une ; partout où l'on demande
 * une Clock dans un constructeur, Spring passe celle-ci.
 */
@Configuration(proxyBeanMethods = false)
public class HorlogeConfiguration {

    @Bean
    Clock horloge(BibliothequeProprietes proprietes) {
        if (proprietes.aujourdhui() != null) {      // date imposée : démonstrations et tests
            return Clock.fixed(proprietes.aujourdhui().atStartOfDay(ZoneId.systemDefault()).toInstant(),
                    ZoneId.systemDefault());
        }
        return Clock.systemDefaultZone();
    }
}
