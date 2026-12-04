SELECT membre_id, id AS emprunt, debut,
       ROW_NUMBER() OVER (PARTITION BY membre_id ORDER BY debut) AS rang
FROM emprunt
WHERE membre_id IN (1, 4)
ORDER BY membre_id, debut;
