package fr.exemple.bibliotheque.api.grpc;

import fr.exemple.bibliotheque.api.catalogue.Catalogue;
import fr.exemple.bibliotheque.api.catalogue.Livre;
import fr.exemple.bibliotheque.api.grpc.proto.DemandeLivre;
import fr.exemple.bibliotheque.api.grpc.proto.DemandeListe;
import fr.exemple.bibliotheque.api.grpc.proto.DemandeSuivi;
import fr.exemple.bibliotheque.api.grpc.proto.FicheLivre;
import fr.exemple.bibliotheque.api.grpc.proto.LivreServiceGrpc;
import fr.exemple.bibliotheque.api.grpc.proto.ReponseListe;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

public class LivreGrpcService extends LivreServiceGrpc.LivreServiceImplBase {

    private final Catalogue catalogue;

    public LivreGrpcService(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    @Override
    public void lire(DemandeLivre demande, StreamObserver<FicheLivre> reponse) {
        catalogue.parIsbn(demande.getIsbn()).ifPresentOrElse(
                livre -> {
                    reponse.onNext(versFiche(livre));
                    reponse.onCompleted();
                },
                () -> reponse.onError(Status.NOT_FOUND
                        .withDescription("Aucun livre pour l'ISBN " + demande.getIsbn())
                        .asRuntimeException()));
    }

    @Override
    public void lister(DemandeListe demande, StreamObserver<ReponseListe> reponse) {
        int taille = demande.getTaille() <= 0 ? 10 : Math.min(demande.getTaille(), 50);
        Catalogue.PageLivre page = catalogue.page(demande.getRecherche(), "", 0, taille);
        ReponseListe.Builder liste = ReponseListe.newBuilder().setTotal(page.total());
        page.contenu().forEach(livre -> liste.addLivres(versFiche(livre)));
        reponse.onNext(liste.build());
        reponse.onCompleted();
    }

    @Override
    public void suivreNouveautes(DemandeSuivi demande, StreamObserver<FicheLivre> reponse) {
        int limite = demande.getLimite() <= 0 ? 3 : Math.min(demande.getLimite(), 10);
        catalogue.nouveautes(demande.getGenre(), limite)
                .forEach(livre -> reponse.onNext(versFiche(livre)));
        reponse.onCompleted();
    }

    static FicheLivre versFiche(Livre livre) {
        return FicheLivre.newBuilder()
                .setIsbn(livre.isbn())
                .setTitre(livre.titre())
                .setAuteur(livre.auteur())
                .setAnnee(livre.annee())
                .setGenre(livre.genre())
                .setDisponible(livre.disponible())
                .build();
    }
}
