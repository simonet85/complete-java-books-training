package fr.exemple.bibliotheque.commun;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import java.net.InetAddress;
import java.net.UnknownHostException;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/** Quelle version répond, et depuis quel conteneur : utile pour voir Kubernetes répartir et remplacer. */
@Path("/version")
public class VersionResource {

    public record Version(String version, String conteneur) {
    }

    @ConfigProperty(name = "bibliotheque.version")
    String version;

    @GET
    public Version version() throws UnknownHostException {
        return new Version(version, InetAddress.getLocalHost().getHostName());
    }
}
