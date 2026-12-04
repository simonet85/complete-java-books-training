-- Corrigé, mini-projet 8 : une procédure rendre, qui refuse un emprunt déjà rendu
CREATE OR REPLACE PROCEDURE rendre (p_emprunt_id IN NUMBER) IS
    v_retour      emprunt.retour%TYPE;
    v_aujourdhui  DATE;
BEGIN
    SELECT retour INTO v_retour FROM emprunt WHERE id = p_emprunt_id;
    IF v_retour IS NOT NULL THEN
        RAISE_APPLICATION_ERROR(-20003, 'l''emprunt n° ' || p_emprunt_id || ' est déjà rendu');
    END IF;
    SELECT aujourdhui INTO v_aujourdhui FROM horloge;
    UPDATE emprunt SET retour = v_aujourdhui WHERE id = p_emprunt_id;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-20004, 'aucun emprunt n° ' || p_emprunt_id);
END;
/

EXECUTE rendre(9)
SELECT id, retour FROM emprunt WHERE id = 9;
