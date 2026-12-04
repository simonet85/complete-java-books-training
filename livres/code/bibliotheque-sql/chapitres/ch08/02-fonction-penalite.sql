CREATE OR REPLACE FUNCTION penalite (p_jours_retard IN NUMBER) RETURN NUMBER IS
BEGIN
    RETURN GREATEST(p_jours_retard, 0) * 0.50;
END;
/

SELECT penalite(4) AS quatre_jours, penalite(0) AS a_l_heure FROM dual;
