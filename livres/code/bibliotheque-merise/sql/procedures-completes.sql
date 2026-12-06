-- Les opérations du chapitre 8 : les règles des pénalités et des réservations s'ajoutent.
CREATE SEQUENCE seq_penalite;

CREATE OR REPLACE PROCEDURE emprunter(p_membre IN NUMBER, p_exemplaire IN VARCHAR2, p_date IN DATE) AS
    v_nombre  NUMBER;
    v_montant NUMBER;
    v_isbn    exemplaire.isbn%TYPE;
    v_numero  NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_nombre FROM membre WHERE num_membre = p_membre;
    IF v_nombre = 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : le membre ' || p_membre || ' n''existe pas');
        RETURN;
    END IF;
    SELECT MAX(isbn) INTO v_isbn FROM exemplaire WHERE code_barre = p_exemplaire;
    IF v_isbn IS NULL THEN
        DBMS_OUTPUT.PUT_LINE('refusé : l''exemplaire ' || p_exemplaire || ' n''existe pas');
        RETURN;
    END IF;
    -- nouvelle règle : pas d'emprunt tant qu'une pénalité n'est pas payée
    SELECT NVL(SUM(p.montant), 0) INTO v_montant
      FROM penalite p JOIN emprunt e ON e.num_emprunt = p.num_emprunt
     WHERE e.num_membre = p_membre AND p.date_paiement IS NULL;
    IF v_montant > 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : pénalité impayée de ' || TO_CHAR(v_montant, 'FM990D00') || ' €');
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
    -- nouvelle règle : un livre réservé par un autre membre lui est gardé
    SELECT COUNT(*) INTO v_nombre FROM reserver WHERE isbn = v_isbn AND num_membre <> p_membre;
    IF v_nombre > 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : ce livre est réservé par un autre membre');
        RETURN;
    END IF;
    DELETE FROM reserver WHERE isbn = v_isbn AND num_membre = p_membre;
    IF SQL%ROWCOUNT > 0 THEN
        DBMS_OUTPUT.PUT_LINE('réservation levée');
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
    v_retard := p_date - (v_debut + 21);
    IF v_retard > 0 THEN
        -- nouvelle règle : 0,50 € par jour de retard
        INSERT INTO penalite (num_penalite, montant, date_paiement, num_emprunt)
        VALUES (seq_penalite.NEXTVAL, v_retard * 0.5, NULL, v_numero);
        DBMS_OUTPUT.PUT_LINE('rendu : emprunt ' || v_numero || ', ' || v_retard || ' jours de retard, pénalité de '
                             || TO_CHAR(v_retard * 0.5, 'FM990D00') || ' €');
    ELSE
        DBMS_OUTPUT.PUT_LINE('rendu : emprunt ' || v_numero || ', à temps');
    END IF;
    COMMIT;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        DBMS_OUTPUT.PUT_LINE('refusé : l''exemplaire ' || p_exemplaire || ' n''est pas emprunté');
END;
/

CREATE OR REPLACE PROCEDURE payer(p_penalite IN NUMBER, p_date IN DATE) AS
BEGIN
    UPDATE penalite SET date_paiement = p_date WHERE num_penalite = p_penalite AND date_paiement IS NULL;
    IF SQL%ROWCOUNT = 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : pas de pénalité ' || p_penalite || ' à payer');
    ELSE
        COMMIT;
        DBMS_OUTPUT.PUT_LINE('payée : pénalité ' || p_penalite);
    END IF;
END;
/
