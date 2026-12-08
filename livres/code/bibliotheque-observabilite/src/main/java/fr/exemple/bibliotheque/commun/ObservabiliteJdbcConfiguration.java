package fr.exemple.bibliotheque.commun;

import javax.sql.DataSource;

import io.micrometer.observation.ObservationRegistry;
import net.ttddyy.dsproxy.support.ProxyDataSource;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;
import net.ttddyy.observation.tracing.DataSourceObservationListener;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Enveloppe la source de données pour que chaque requête JDBC soit observée.
 *
 * <p>Le collecteur datasource-micrometer (net.ttddyy) écoute le proxy et alimente
 * le registre d'observations : avec le pont OpenTelemetry, chaque requête devient
 * un span enfant de la requête HTTP.</p>
 */
@Configuration(proxyBeanMethods = false)
public class ObservabiliteJdbcConfiguration {

	@Bean
	static BeanPostProcessor sourceDeDonneesObservee(ObjectProvider<ObservationRegistry> observations) {
		return new BeanPostProcessor() {
			@Override
			public Object postProcessAfterInitialization(Object bean, String nom) {
				if (bean instanceof DataSource source && !(bean instanceof ProxyDataSource)) {
					return ProxyDataSourceBuilder.create(source)
							.name("bibliotheque")
							.listener(new DataSourceObservationListener(observations.getObject()))
							.build();
				}
				return bean;
			}
		};
	}
}
