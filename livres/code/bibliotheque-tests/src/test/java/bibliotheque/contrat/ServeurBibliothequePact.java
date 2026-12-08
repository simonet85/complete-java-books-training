package bibliotheque.contrat;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import java.io.IOException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

@Provider("bibliotheque-api")
@PactFolder("pacts")
class ServeurBibliothequePact {

    static ServeurBibliotheque serveur;

    @BeforeAll
    static void demarrer() throws IOException {
        serveur = new ServeurBibliotheque(0, ServeurBibliotheque.catalogueStandard());
        serveur.demarrer();
        System.out.println("[pact] fournisseur démarré sur un port libre");
    }

    @AfterAll
    static void arreter() {
        serveur.close();
    }

    @BeforeEach
    void cible(PactVerificationContext contexte) {
        contexte.setTarget(new HttpTestTarget("127.0.0.1", serveur.port()));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifierLeContrat(PactVerificationContext contexte) {
        contexte.verifyInteraction();
    }

    @State("le catalogue contient Germinal")
    void germinalExiste() {
        // le catalogue standard contient déjà Germinal : rien à préparer
    }

    @State("le catalogue ne contient pas l'ISBN 999")
    void isbn999Absent() {
        // le catalogue standard ne contient pas 999 : rien à préparer
    }
}
