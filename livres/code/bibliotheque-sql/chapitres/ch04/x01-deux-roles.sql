-- Corrigé, exercice 2 : les personnes à la fois membre et bibliothécaire
SELECT p.nom, m.numero_carte, b.matricule
FROM personne p
JOIN membre m         ON m.personne_id = p.id
JOIN bibliothecaire b ON b.personne_id = p.id;
