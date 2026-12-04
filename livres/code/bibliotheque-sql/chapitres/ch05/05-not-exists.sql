-- Les livres dont tous les exemplaires sont prêtés
SELECT l.titre
FROM livre l
WHERE EXISTS (SELECT 1 FROM exemplaire x WHERE x.livre_id = l.id)
  AND NOT EXISTS (SELECT 1
                  FROM exemplaire x
                  WHERE x.livre_id = l.id
                    AND NOT EXISTS (SELECT 1 FROM emprunt e
                                    WHERE e.exemplaire_id = x.id AND e.retour IS NULL))
ORDER BY l.titre;
