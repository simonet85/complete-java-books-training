SELECT titre, genre, annee
FROM livre
WHERE annee BETWEEN 1940 AND 1960
  AND genre IN ('roman', 'conte')
ORDER BY annee DESC;
