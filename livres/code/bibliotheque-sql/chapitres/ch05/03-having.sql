SELECT p.nom, COUNT(*) AS emprunts
FROM emprunt e
JOIN membre m   ON m.id = e.membre_id
JOIN personne p ON p.id = m.personne_id
GROUP BY p.nom
HAVING COUNT(*) >= 3
ORDER BY emprunts DESC, p.nom;
