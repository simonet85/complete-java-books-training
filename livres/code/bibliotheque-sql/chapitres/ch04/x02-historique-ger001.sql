-- Corrigé, exercice 3 : l'historique de l'exemplaire GER-001
SELECT e.debut, e.retour, p.nom
FROM emprunt e
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN membre m     ON m.id = e.membre_id
JOIN personne p   ON p.id = m.personne_id
WHERE x.code_barre = 'GER-001'
ORDER BY e.debut;
