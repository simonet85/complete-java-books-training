-- Corrigé, exercice 2 : pénalités dues par chaque membre, avec la fonction penalite
CREATE OR REPLACE FUNCTION penalite (p_jours_retard IN NUMBER) RETURN NUMBER IS
BEGIN
    RETURN GREATEST(p_jours_retard, 0) * 0.50;
END;
/

SELECT e.membre_id,
       SUM(penalite(NVL(e.retour, h.aujourdhui) - e.fin_prevue)) AS total
FROM emprunt e CROSS JOIN horloge h
GROUP BY e.membre_id
HAVING SUM(penalite(NVL(e.retour, h.aujourdhui) - e.fin_prevue)) > 0
ORDER BY total DESC;
