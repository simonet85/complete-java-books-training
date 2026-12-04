CREATE OR REPLACE VIEW emprunt_etat AS
SELECT e.id, e.exemplaire_id, e.membre_id, e.debut, e.fin_prevue, e.retour,
       CASE
           WHEN e.retour IS NOT NULL        THEN 'RENDU'
           WHEN e.fin_prevue < h.aujourdhui THEN 'EN_RETARD'
           ELSE 'EN_COURS'
       END AS etat,
       GREATEST(0, NVL(e.retour, h.aujourdhui) - e.fin_prevue) AS jours_retard
FROM emprunt e CROSS JOIN horloge h;

-- Corrigé, mini-projet 7 : la vue catalogue (exemplaires et exemplaires disponibles par livre)
CREATE OR REPLACE VIEW catalogue AS
SELECT l.id, l.titre,
       COUNT(x.id) AS exemplaires,
       COUNT(x.id) - COUNT(v.id) AS disponibles
FROM livre l
LEFT JOIN exemplaire x   ON x.livre_id = l.id
LEFT JOIN emprunt_etat v ON v.exemplaire_id = x.id AND v.etat <> 'RENDU'
GROUP BY l.id, l.titre;

SELECT titre, exemplaires, disponibles FROM catalogue WHERE disponibles = 0 ORDER BY titre;
