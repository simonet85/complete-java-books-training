package fr.exemple.bibliotheque.cli;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BuildInfoTest {

    private final BuildInfo info = new BuildInfo();

    @Test
    void versionFiltreeParMaven() {
        assertTrue(info.version().matches("\\d+\\.\\d+\\.\\d+"), info.version());
    }

    @Test
    void profilFiltreParMaven() {
        assertTrue(info.profil().equals("dev") || info.profil().equals("prod"), info.profil());
        assertTrue(info.resume().contains("version " + info.version()));
    }
}
