-- Corrigé, mini-projet 6 : durée de chaque prêt rendu, comparée à la moyenne du membre
SELECT membre_id, id AS emprunt, retour - debut AS duree,
       ROUND(AVG(retour - debut) OVER (PARTITION BY membre_id), 1) AS moyenne_membre
FROM emprunt
WHERE retour IS NOT NULL
ORDER BY membre_id, debut;
