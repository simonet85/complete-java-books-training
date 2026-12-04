-- Ajouts du tome JPA au schéma du tome SQL, à exécuter après schema.sql et donnees.sql.

-- 1. Une colonne de version, pour le verrouillage optimiste (chapitre 6).
ALTER TABLE livre ADD version NUMBER(10) DEFAULT 0 NOT NULL;

-- 2. La vue du tome SQL (chapitre 7) : l'état calculé de chaque emprunt.
CREATE OR REPLACE VIEW emprunt_etat AS
SELECT e.id, e.exemplaire_id, e.membre_id, e.debut, e.fin_prevue, e.retour,
       CASE
           WHEN e.retour IS NOT NULL        THEN 'RENDU'
           WHEN e.fin_prevue < h.aujourdhui THEN 'EN_RETARD'
           ELSE 'EN_COURS'
       END AS etat,
       GREATEST(0, NVL(e.retour, h.aujourdhui) - e.fin_prevue) AS jours_retard
FROM emprunt e CROSS JOIN horloge h;
