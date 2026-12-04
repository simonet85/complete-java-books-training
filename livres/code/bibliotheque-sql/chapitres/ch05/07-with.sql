WITH en_cours AS (
    SELECT membre_id, COUNT(*) AS nb
    FROM emprunt
    WHERE retour IS NULL
    GROUP BY membre_id
)
SELECT p.nom, c.nb
FROM en_cours c
JOIN membre m   ON m.id = c.membre_id
JOIN personne p ON p.id = m.personne_id
ORDER BY c.nb DESC, p.nom;
