CREATE OR REPLACE VIEW emprunt_etat AS
SELECT e.id, e.exemplaire_id, e.membre_id, e.debut, e.fin_prevue, e.retour,
       CASE
           WHEN e.retour IS NOT NULL        THEN 'RENDU'
           WHEN e.fin_prevue < h.aujourdhui THEN 'EN_RETARD'
           ELSE 'EN_COURS'
       END AS etat,
       GREATEST(0, NVL(e.retour, h.aujourdhui) - e.fin_prevue) AS jours_retard
FROM emprunt e CROSS JOIN horloge h;

SELECT id, etat, jours_retard FROM emprunt_etat WHERE etat <> 'RENDU' ORDER BY id;
