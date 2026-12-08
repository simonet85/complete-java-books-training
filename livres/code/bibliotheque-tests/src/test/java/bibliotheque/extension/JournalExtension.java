package bibliotheque.extension;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

/** Une extension d'observation : elle écrit le cycle d'un test, sans le modifier. */
public class JournalExtension implements BeforeTestExecutionCallback,
        AfterTestExecutionCallback, TestWatcher {

    @Override
    public void beforeTestExecution(ExtensionContext contexte) {
        noter("avant", contexte);
    }

    @Override
    public void afterTestExecution(ExtensionContext contexte) {
        noter("après", contexte);
    }

    @Override
    public void testSuccessful(ExtensionContext contexte) {
        noter("succès", contexte);
    }

    @Override
    public void testFailed(ExtensionContext contexte, Throwable cause) {
        noter("échec", contexte);
    }

    private static void noter(String moment, ExtensionContext contexte) {
        System.out.println("[journal] " + moment + " : " + contexte.getDisplayName());
    }
}
