package fr.exemple.bibliotheque.api.grpc;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import fr.exemple.bibliotheque.api.catalogue.Catalogue;
import io.grpc.Server;
import io.grpc.netty.NettyServerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
public class ServeurGrpc implements SmartLifecycle {

    private final Catalogue catalogue;
    private final int port;
    private Server serveur;

    public ServeurGrpc(Catalogue catalogue, @Value("${bibliotheque.grpc.port:9092}") int port) {
        this.catalogue = catalogue;
        this.port = port;
    }

    @Override
    public void start() {
        if (port <= 0) {
            return;
        }
        try {
            serveur = NettyServerBuilder.forPort(port)
                    .addService(new LivreGrpcService(catalogue))
                    .build()
                    .start();
        } catch (IOException ex) {
            throw new IllegalStateException("Démarrage gRPC impossible sur le port " + port, ex);
        }
    }

    @Override
    public void stop() {
        if (serveur == null) {
            return;
        }
        serveur.shutdownNow();
        try {
            serveur.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public boolean isRunning() {
        return serveur != null && !serveur.isShutdown();
    }

    int port() {
        return port;
    }
}
