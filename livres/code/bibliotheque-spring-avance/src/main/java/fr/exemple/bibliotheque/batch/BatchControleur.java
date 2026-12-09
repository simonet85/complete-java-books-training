package fr.exemple.bibliotheque.batch;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.explore.JobExplorer;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch")
public class BatchControleur {

    private final JobLauncher lanceur;
    private final Job amendesJob;
    private final AmendeRepository amendes;
    private final JobExplorer explorateur;
    private final Clock horloge;

    public BatchControleur(JobLauncher lanceur, Job amendesJob, AmendeRepository amendes,
            JobExplorer explorateur, Clock horloge) {
        this.lanceur = lanceur;
        this.amendesJob = amendesJob;
        this.amendes = amendes;
        this.explorateur = explorateur;
        this.horloge = horloge;
    }

    @PostMapping("/amendes")
    public BilanBatch lancer(@RequestParam(required = false) String date) throws Exception {
        String reference = date != null ? date : LocalDate.now(horloge).toString();
        JobParameters parametres = new JobParametersBuilder()
                .addString("date", reference)
                .addLong("run.id", System.nanoTime())
                .toJobParameters();
        JobExecution execution = lanceur.run(amendesJob, parametres);
        StepExecution etape = execution.getStepExecutions().iterator().next();
        return new BilanBatch("amendesJob", reference, execution.getStatus().name(),
                execution.getExitStatus().getExitCode(), etape.getReadCount(), etape.getWriteCount(),
                amendes.count());
    }

    @GetMapping("/amendes")
    public List<Amende> amendes() {
        return amendes.findAllByOrderByIdAsc();
    }

    @GetMapping("/executions")
    public List<ExecutionBatch> executions() {
        return explorateur.getJobInstances("amendesJob", 0, 20).stream()
                .flatMap(instance -> explorateur.getJobExecutions(instance).stream())
                .map(execution -> new ExecutionBatch(execution.getId(), execution.getStatus().name(),
                        execution.getStepExecutions().stream().mapToLong(StepExecution::getReadCount).sum(),
                        execution.getStepExecutions().stream().mapToLong(StepExecution::getWriteCount).sum()))
                .toList();
    }

    public record BilanBatch(String job, String reference, String statut, String sortie,
            long lus, long ecrits, long totalAmendes) {
    }

    public record ExecutionBatch(Long execution, String statut, long lus, long ecrits) {
    }
}
