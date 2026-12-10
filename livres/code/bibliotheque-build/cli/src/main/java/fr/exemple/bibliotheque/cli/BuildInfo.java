package fr.exemple.bibliotheque.cli;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** Lit les informations injectees par le filtrage de ressources Maven. */
public final class BuildInfo {

    private final Properties proprietes = new Properties();

    public BuildInfo() {
        try (InputStream flux = BuildInfo.class.getResourceAsStream("/build.properties")) {
            if (flux == null) {
                throw new IllegalStateException("build.properties absent du classpath");
            }
            proprietes.load(flux);
        } catch (IOException echec) {
            throw new UncheckedIOException(echec);
        }
    }

    public String version() {
        return proprietes.getProperty("version", "inconnue");
    }

    public String profil() {
        return proprietes.getProperty("profil", "inconnu");
    }

    public String resume() {
        return "version " + version() + " (profil " + profil() + ")";
    }
}
