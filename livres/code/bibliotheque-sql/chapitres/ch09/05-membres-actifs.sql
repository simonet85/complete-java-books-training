SELECT p.nom,
       COUNT(e.id)  AS emprunts,
       MAX(e.debut) AS dernier,
       RANK() OVER (ORDER BY COUNT(e.id) DESC) AS rang
FROM membre m
JOIN personne p     ON p.id = m.personne_id
LEFT JOIN emprunt e ON e.membre_id = m.id
GROUP BY p.nom
ORDER BY rang, p.nom;
