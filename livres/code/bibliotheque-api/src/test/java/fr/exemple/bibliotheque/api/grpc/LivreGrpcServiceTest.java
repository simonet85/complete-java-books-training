package fr.exemple.bibliotheque.api.grpc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import fr.exemple.bibliotheque.api.catalogue.Catalogue;
import fr.exemple.bibliotheque.api.grpc.proto.DemandeLivre;
import fr.exemple.bibliotheque.api.grpc.proto.DemandeListe;
import fr.exemple.bibliotheque.api.grpc.proto.DemandeSuivi;
import fr.exemple.bibliotheque.api.grpc.proto.FicheLivre;
import fr.exemple.bibliotheque.api.grpc.proto.LivreServiceGrpc;
import fr.exemple.bibliotheque.api.grpc.proto.ReponseListe;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LivreGrpcServiceTest {

    private Server serveur;
    private ManagedChannel canal;
    private LivreServiceGrpc.LivreServiceBlockingStub client;

    @BeforeEach
    void demarrer() throws Exception {
        String nom = InProcessServerBuilder.generateName();
        serveur = InProcessServerBuilder.forName(nom)
                .directExecutor()
                .addService(new LivreGrpcService(new Catalogue()))
                .build()
                .start();
        canal = InProcessChannelBuilder.forName(nom).directExecutor().build();
        client = LivreServiceGrpc.newBlockingStub(canal);
    }

    @AfterEach
    void arreter() {
        canal.shutdownNow();
        serveur.shutdownNow();
    }

    @Test
    void litUnLivre() {
        FicheLivre livre = client.lire(DemandeLivre.newBuilder()
                .setIsbn("978-2-0000-0001-3").build());

        assertEquals("Les Jardins de l'aube", livre.getTitre());
        assertEquals("roman", livre.getGenre());
        assertTrue(livre.getDisponible());
    }

    @Test
    void listeFiltreEtCompte() {
        ReponseListe liste = client.lister(DemandeListe.newBuilder()
                .setRecherche("jardins").setTaille(3).build());

        assertEquals(5, liste.getTotal());
        assertEquals(3, liste.getLivresCount());
    }

    @Test
    void diffuseUnFluxDeNouveautes() {
        Iterator<FicheLivre> flux = client.suivreNouveautes(DemandeSuivi.newBuilder()
                .setGenre("roman").setLimite(4).build());

        List<FicheLivre> recus = new ArrayList<>();
        flux.forEachRemaining(recus::add);

        assertEquals(4, recus.size());
        assertTrue(recus.get(0).getAnnee() >= recus.get(1).getAnnee());
        assertFalse(recus.get(0).getTitre().isBlank());
    }

    @Test
    void rendNotFoundPourUnIsbnInconnu() {
        StatusRuntimeException erreur = assertThrows(StatusRuntimeException.class,
                () -> client.lire(DemandeLivre.newBuilder().setIsbn("inconnu").build()));

        assertEquals(Status.Code.NOT_FOUND, erreur.getStatus().getCode());
        assertTrue(erreur.getStatus().getDescription().contains("inconnu"));
    }
}
