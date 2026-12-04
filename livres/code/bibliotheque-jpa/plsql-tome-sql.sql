-- Les objets PL/SQL du tome SQL (chapitre 8), repris tels quels.
CREATE OR REPLACE FUNCTION penalite (p_jours_retard IN NUMBER) RETURN NUMBER IS
BEGIN
    RETURN GREATEST(p_jours_retard, 0) * 0.50;
END;
/
CREATE OR REPLACE PROCEDURE emprunter (p_membre_id IN NUMBER, p_livre_id IN NUMBER) IS
    c_duree       CONSTANT NUMBER := 21;
    c_max         CONSTANT NUMBER := 3;
    v_en_cours    NUMBER;
    v_exemplaire  exemplaire.id%TYPE;
    v_aujourdhui  DATE;
    v_titre       livre.titre%TYPE;
BEGIN
    SELECT aujourdhui INTO v_aujourdhui FROM horloge;

    SELECT COUNT(*) INTO v_en_cours
    FROM emprunt WHERE membre_id = p_membre_id AND retour IS NULL;
    IF v_en_cours >= c_max THEN
        RAISE_APPLICATION_ERROR(-20001, 'limite de ' || c_max || ' emprunts atteinte');
    END IF;

    BEGIN
        SELECT x.id INTO v_exemplaire
        FROM exemplaire x
        WHERE x.livre_id = p_livre_id
          AND NOT EXISTS (SELECT 1 FROM emprunt e
                          WHERE e.exemplaire_id = x.id AND e.retour IS NULL)
        ORDER BY x.code_barre
        FETCH FIRST 1 ROW ONLY;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            SELECT titre INTO v_titre FROM livre WHERE id = p_livre_id;
            RAISE_APPLICATION_ERROR(-20002, 'aucun exemplaire disponible de ' || v_titre);
    END;

    INSERT INTO emprunt (exemplaire_id, membre_id, debut, fin_prevue)
    VALUES (v_exemplaire, p_membre_id, v_aujourdhui, v_aujourdhui + c_duree);
END;
/
CREATE OR REPLACE TRIGGER emprunt_rendu_trg
AFTER UPDATE OF retour ON emprunt
FOR EACH ROW
WHEN (OLD.retour IS NULL AND NEW.retour IS NOT NULL)
BEGIN
    UPDATE reservation
    SET etat = 'DISPONIBLE', limite_retrait = :NEW.retour + 7
    WHERE id = (SELECT r.id
                FROM reservation r JOIN exemplaire x ON x.livre_id = r.livre_id
                WHERE x.id = :NEW.exemplaire_id AND r.etat = 'EN_ATTENTE'
                ORDER BY r.date_reservation
                FETCH FIRST 1 ROW ONLY);
END;
/
