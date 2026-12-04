SELECT membre_id, emprunt, debut
FROM (SELECT membre_id, id AS emprunt, debut,
             ROW_NUMBER() OVER (PARTITION BY membre_id ORDER BY debut DESC) AS rang
      FROM emprunt)
WHERE rang = 1
ORDER BY membre_id;
