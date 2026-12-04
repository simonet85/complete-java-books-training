WITH occupes AS (
    SELECT exemplaire_id FROM emprunt WHERE retour IS NULL
)
SELECT l.titre,
       COUNT(x.id)                                     AS exemplaires,
       COUNT(x.id) - COUNT(o.exemplaire_id)            AS disponibles,
       (SELECT COUNT(*) FROM reservation r
         WHERE r.livre_id = l.id AND r.etat = 'EN_ATTENTE') AS en_attente
FROM livre l
LEFT JOIN exemplaire x ON x.livre_id = l.id
LEFT JOIN occupes o    ON o.exemplaire_id = x.id
GROUP BY l.id, l.titre
HAVING COUNT(x.id) - COUNT(o.exemplaire_id) = 0
    OR (SELECT COUNT(*) FROM reservation r WHERE r.livre_id = l.id AND r.etat = 'EN_ATTENTE') > 0
ORDER BY l.titre;
