-- Les opérations du MCT, programmées dans la base : chaque règle d'émission donne un message.
CREATE OR REPLACE PROCEDURE emprunter(p_membre IN NUMBER, p_exemplaire IN VARCHAR2, p_date IN DATE) AS
    v_nombre  NUMBER;
    v_numero  NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_nombre FROM membre WHERE num_membre = p_membre;
    IF v_nombre = 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : le membre ' || p_membre || ' n''existe pas');
        RETURN;
    END IF;
    SELECT COUNT(*) INTO v_nombre FROM exemplaire WHERE code_barre = p_exemplaire;
    IF v_nombre = 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : l''exemplaire ' || p_exemplaire || ' n''existe pas');
        RETURN;
    END IF;
    SELECT COUNT(*) INTO v_nombre FROM emprunt WHERE num_membre = p_membre AND date_retour IS NULL;
    IF v_nombre >= 3 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : le membre ' || p_membre || ' a déjà 3 emprunts en cours');
        RETURN;
    END IF;
    SELECT COUNT(*) INTO v_nombre FROM emprunt WHERE code_barre = p_exemplaire AND date_retour IS NULL;
    IF v_nombre > 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : l''exemplaire ' || p_exemplaire || ' est déjà emprunté');
        RETURN;
    END IF;
    INSERT INTO emprunt (num_emprunt, date_emprunt, date_retour, num_membre, code_barre)
    VALUES (seq_emprunt.NEXTVAL, p_date, NULL, p_membre, p_exemplaire)
    RETURNING num_emprunt INTO v_numero;
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('accepté : emprunt ' || v_numero || ', retour prévu le '
                         || TO_CHAR(p_date + 21, 'YYYY-MM-DD'));
END;
/

CREATE OR REPLACE PROCEDURE rendre(p_exemplaire IN VARCHAR2, p_date IN DATE) AS
    v_numero  NUMBER;
    v_debut   DATE;
    v_retard  NUMBER;
BEGIN
    SELECT num_emprunt, date_emprunt INTO v_numero, v_debut
      FROM emprunt WHERE code_barre = p_exemplaire AND date_retour IS NULL;
    UPDATE emprunt SET date_retour = p_date WHERE num_emprunt = v_numero;
    COMMIT;
    v_retard := p_date - (v_debut + 21);
    IF v_retard > 0 THEN
        DBMS_OUTPUT.PUT_LINE('rendu : emprunt ' || v_numero || ', avec ' || v_retard || ' jours de retard');
    ELSE
        DBMS_OUTPUT.PUT_LINE('rendu : emprunt ' || v_numero || ', à temps');
    END IF;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        DBMS_OUTPUT.PUT_LINE('refusé : l''exemplaire ' || p_exemplaire || ' n''est pas emprunté');
END;
/
