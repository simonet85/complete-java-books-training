SET SERVEROUTPUT ON
DECLARE
    v_en_cours NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_en_cours FROM emprunt WHERE retour IS NULL;
    DBMS_OUTPUT.PUT_LINE('Emprunts en cours : ' || v_en_cours);
END;
/
