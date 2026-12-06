package fr.exemple.merise.mld;

import fr.exemple.merise.mcd.Mcd;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraducteurTest {

    private static Mcd mcd(String texte) {
        return Mcd.de(texte.lines().toList());
    }

    private final Mcd modele = mcd("""
            entite LIVRE
              *isbn        VARCHAR2(13)
              titre        VARCHAR2(80)
            entite EXEMPLAIRE
              *code_barre  VARCHAR2(10)
            entite MEMBRE
              *num_membre  NUMBER(6)
              telephone    VARCHAR2(20) ?
            association CORRESPONDRE
              - EXEMPLAIRE 1,1
              - LIVRE      1,n
            association RESERVER
              - MEMBRE 0,n
              - LIVRE  0,n
              date_reservation DATE
            association PARRAINER
              - MEMBRE 0,1 filleul
              - MEMBRE 0,n parrain
            """);

    @Test
    void unePatteUnUnDonneUneCleEtrangereObligatoire() {
        Mld.Table exemplaire = Traducteur.traduire(modele).table("EXEMPLAIRE");
        assertEquals("EXEMPLAIRE ([code_barre], #isbn)", exemplaire.toString());
        assertTrue(exemplaire.colonnes().get(1).obligatoire());
    }

    @Test
    void uneAssociationNNDevientUneTable() {
        Mld.Table reserver = Traducteur.traduire(modele).table("RESERVER");
        assertEquals(List.of("num_membre", "isbn"), reserver.cle());
        assertEquals("RESERVER ([#num_membre, #isbn], date_reservation)", reserver.toString());
    }

    @Test
    void uneAssociationReflexiveUtiliseLeRoleDansLeNomDeColonne() {
        Mld.Table membre = Traducteur.traduire(modele).table("MEMBRE");
        assertEquals("MEMBRE ([num_membre], telephone, #num_membre_parrain)", membre.toString());
        assertTrue(!membre.colonnes().get(2).obligatoire(), "0,1 : clé étrangère facultative");
    }

    @Test
    void lesTablesSontRangeesDansLOrdreDeCreation() {
        List<String> noms = Traducteur.traduire(modele).tables().stream().map(Mld.Table::nom).toList();
        assertTrue(noms.indexOf("LIVRE") < noms.indexOf("EXEMPLAIRE"));
        assertTrue(noms.indexOf("MEMBRE") < noms.indexOf("RESERVER"));
    }

    @Test
    void unMcdIncorrectEstRefuse() {
        Mcd faux = mcd("""
                entite MEMBRE
                  *num_membre NUMBER(6)
                  nom VARCHAR2(40)
                entite AUTEUR
                  *num_auteur NUMBER(6)
                  nom VARCHAR2(40)
                """);
        assertEquals(1, faux.verifier().size());
        assertThrows(IllegalArgumentException.class, () -> Traducteur.traduire(faux));
    }

    @Test
    void leSqlNommeSesContraintes() {
        String sql = Oracle.ddl(Traducteur.traduire(modele));
        assertTrue(sql.contains("CONSTRAINT fk_exemplaire_isbn FOREIGN KEY (isbn) REFERENCES livre (isbn)"), sql);
        assertTrue(sql.contains("CONSTRAINT pk_reserver PRIMARY KEY (num_membre, isbn)"), sql);
    }
}
