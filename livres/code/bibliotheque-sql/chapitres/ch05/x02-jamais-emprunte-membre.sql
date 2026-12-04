-- Corrigé, exercice 2 : les membres qui n'ont jamais emprunté
SELECT m.numero_carte
FROM membre m
WHERE NOT EXISTS (SELECT 1 FROM emprunt e WHERE e.membre_id = m.id);
