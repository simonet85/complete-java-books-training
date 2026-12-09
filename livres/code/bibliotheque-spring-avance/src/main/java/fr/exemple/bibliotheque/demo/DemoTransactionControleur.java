package fr.exemple.bibliotheque.demo;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.exemple.bibliotheque.audit.JournalAuditRepository;
import fr.exemple.bibliotheque.audit.ServiceTransactionDemo;
import fr.exemple.bibliotheque.commun.RegleMetierException;

@RestController
@RequestMapping("/demo/transactions")
public class DemoTransactionControleur {

    private final ServiceTransactionDemo demo;
    private final JournalAuditRepository journal;

    public DemoTransactionControleur(ServiceTransactionDemo demo, JournalAuditRepository journal) {
        this.demo = demo;
        this.journal = journal;
    }

    @PostMapping("/{mode}")
    public BilanTransaction lancer(@PathVariable String mode) {
        String type = switch (mode) {
            case "nouvelle" -> "DEMO_REQUIRES_NEW";
            case "courante" -> "DEMO_REQUIRED";
            case "auto" -> "DEMO_AUTO_INVOCATION";
            default -> throw new IllegalArgumentException("Mode inconnu : " + mode);
        };
        long avant = journal.countByType(type);
        String message = "aucune exception";
        try {
            switch (mode) {
                case "nouvelle" -> demo.nouvelleTransactionSurvit();
                case "courante" -> demo.transactionCouranteDisparait();
                case "auto" -> demo.autoInvocationIgnoreLeProxy();
                default -> throw new IllegalArgumentException("Mode inconnu : " + mode);
            }
        } catch (RegleMetierException erreur) {
            message = erreur.getCode() + " : " + erreur.getMessage();
        }
        long apres = journal.countByType(type);
        return new BilanTransaction(mode, type, apres - avant, message);
    }

    public record BilanTransaction(String mode, String type, long lignesConservees, String message) {
    }
}
