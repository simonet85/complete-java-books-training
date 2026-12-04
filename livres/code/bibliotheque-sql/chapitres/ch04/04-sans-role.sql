SELECT p.nom
FROM personne p
LEFT JOIN membre m ON m.personne_id = p.id
WHERE m.id IS NULL
ORDER BY p.nom;
