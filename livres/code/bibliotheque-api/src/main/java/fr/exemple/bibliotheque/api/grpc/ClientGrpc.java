package fr.exemple.bibliotheque.api.grpc;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

import fr.exemple.bibliotheque.api.grpc.proto.DemandeLivre;
import fr.exemple.bibliotheque.api.grpc.proto.DemandeListe;
import fr.exemple.bibliotheque.api.grpc.proto.DemandeSuivi;
import fr.exemple.bibliotheque.api.grpc.proto.FicheLivre;
import fr.exemple.bibliotheque.api.grpc.proto.LivreServiceGrpc;
import fr.exemple.bibliotheque.api.grpc.proto.ReponseListe;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;

public final class ClientGrpc {

    private ClientGrpc() {
    }

    public static void main(String[] args) {
        String cible = args.length > 0 ? args[0] : "127.0.0.1:9092";
        ManagedChannel canal = Grpc.newChannelBuilder(cible, InsecureChannelCredentials.create()).build();
        try {
            LivreServiceGrpc.LivreServiceBlockingStub client = LivreServiceGrpc.newBlockingStub(canal)
                    .withDeadlineAfter(2, TimeUnit.SECONDS);

            FicheLivre livre = client.lire(DemandeLivre.newBuilder()
                    .setIsbn("978-2-0000-0001-3").build());
            System.out.println("Lire " + livre.getIsbn() + " :");
            System.out.println("  " + livre.getTitre() + " — " + livre.getAuteur()
                    + " (" + livre.getAnnee() + ", " + livre.getGenre()
                    + (livre.getDisponible() ? ", disponible)" : ", emprunté)"));

            ReponseListe liste = client.lister(DemandeListe.newBuilder()
                    .setRecherche("jardins").setTaille(3).build());
            System.out.println("Lister « jardins », " + liste.getLivresCount()
                    + " sur " + liste.getTotal() + " :");
            liste.getLivresList().forEach(f -> System.out.println("  " + f.getIsbn() + "  " + f.getTitre()));

            System.out.println("Suivre les nouveautés roman, 3 :");
            Iterator<FicheLivre> flux = client.suivreNouveautes(DemandeSuivi.newBuilder()
                    .setGenre("roman").setLimite(3).build());
            while (flux.hasNext()) {
                FicheLivre f = flux.next();
                System.out.println("  " + f.getAnnee() + "  " + f.getTitre());
            }

            try {
                client.lire(DemandeLivre.newBuilder().setIsbn("978-0-0000-0000-0").build());
            } catch (StatusRuntimeException ex) {
                System.out.println("Livre inconnu : " + ex.getStatus().getCode()
                        + " — " + ex.getStatus().getDescription());
            }
        } finally {
            canal.shutdownNow();
        }
    }
}
