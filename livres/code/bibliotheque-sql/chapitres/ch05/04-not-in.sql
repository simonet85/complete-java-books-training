-- Les livres jamais empruntés
SELECT titre
FROM livre
WHERE id NOT IN (SELECT x.livre_id
                 FROM exemplaire x JOIN emprunt e ON e.exemplaire_id = x.id)
ORDER BY titre;
