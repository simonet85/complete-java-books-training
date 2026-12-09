package fr.exemple.bibliotheque.batch;

import java.time.LocalDate;

import javax.sql.DataSource;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfiguration {

    @Bean
    public Job amendesJob(JobRepository depotJobs, Step amendesStep) {
        return new JobBuilder("amendesJob", depotJobs)
                .start(amendesStep)
                .build();
    }

    @Bean
    public Step amendesStep(JobRepository depotJobs, PlatformTransactionManager transactions,
            JdbcCursorItemReader<EmpruntRetard> lecteurRetards, AmendeProcessor processeur,
            AmendeRepository amendes) {
        return new StepBuilder("amendesStep", depotJobs)
                .<EmpruntRetard, Amende>chunk(10, transactions)
                .reader(lecteurRetards)
                .processor(processeur)
                .writer(amendes::saveAll)
                .build();
    }

    @Bean
    @StepScope
    public JdbcCursorItemReader<EmpruntRetard> lecteurRetards(DataSource source,
            @Value("#{jobParameters['date']}") String date) {
        return new JdbcCursorItemReaderBuilder<EmpruntRetard>()
                .name("lecteurRetards")
                .dataSource(source)
                .sql("""
                        SELECT id, isbn, membre_id, debut, fin_prevue
                        FROM emprunt
                        WHERE retour IS NULL AND fin_prevue < ?
                        ORDER BY id
                        """)
                .preparedStatementSetter(ps -> ps.setString(1, date))
                .rowMapper((rs, numero) -> new EmpruntRetard(
                        rs.getLong("id"),
                        rs.getString("isbn"),
                        rs.getString("membre_id"),
                        rs.getObject("debut", LocalDate.class),
                        rs.getObject("fin_prevue", LocalDate.class)))
                .build();
    }
}
