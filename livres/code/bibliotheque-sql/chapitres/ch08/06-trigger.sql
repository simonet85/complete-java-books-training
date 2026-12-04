CREATE OR REPLACE TRIGGER emprunt_rendu_trg
AFTER UPDATE OF retour ON emprunt
FOR EACH ROW
WHEN (OLD.retour IS NULL AND NEW.retour IS NOT NULL)
BEGIN
    -- La première réservation en attente pour ce livre devient disponible (tome UML, chapitre 8).
    UPDATE reservation
    SET etat = 'DISPONIBLE', limite_retrait = :NEW.retour + 7
    WHERE id = (SELECT r.id
                FROM reservation r JOIN exemplaire x ON x.livre_id = r.livre_id
                WHERE x.id = :NEW.exemplaire_id AND r.etat = 'EN_ATTENTE'
                ORDER BY r.date_reservation
                FETCH FIRST 1 ROW ONLY);
END;
/

UPDATE emprunt SET retour = DATE '2026-12-10' WHERE id = 8;

SELECT id, membre_id, etat, limite_retrait FROM reservation WHERE livre_id = 2 ORDER BY id;
