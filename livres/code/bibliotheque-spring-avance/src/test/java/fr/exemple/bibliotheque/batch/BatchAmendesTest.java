package fr.exemple.bibliotheque.batch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = "bibliotheque.tache.delai=600000")
@ActiveProfiles("test")
class BatchAmendesTest {

    @Autowired
    private JobLauncher lanceur;
    @Autowired
    private Job amendesJob;
    @Autowired
    private AmendeRepository amendes;

    @Test
    void produitLesAmendesEtResteIdempotent() throws Exception {
        long premierRun = System.nanoTime();
        JobExecution premier = lanceur.run(amendesJob, parametres(premierRun));
        StepExecution etape = premier.getStepExecutions().iterator().next();

        assertEquals("COMPLETED", premier.getStatus().name());
        assertEquals(2, etape.getReadCount());
        assertEquals(2, etape.getWriteCount());
        assertEquals(2, amendes.count());
        assertEquals(14.00, amendes.findAllByOrderByIdAsc().get(0).getMontant().doubleValue(), 0.001);

        JobExecution second = lanceur.run(amendesJob, parametres(premierRun + 1));
        StepExecution etape2 = second.getStepExecutions().iterator().next();

        assertEquals("COMPLETED", second.getStatus().name());
        assertEquals(2, etape2.getReadCount());
        assertEquals(0, etape2.getWriteCount());
        assertEquals(2, amendes.count());
    }

    private JobParameters parametres(long runId) {
        return new JobParametersBuilder()
                .addString("date", "2026-12-20")
                .addLong("run.id", runId)
                .toJobParameters();
    }
}
