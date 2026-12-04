-- Corrigé, exercice 3 : rendre GER-001 (emprunt 12) déclenche le trigger
EXECUTE rendre(12)

SELECT id, membre_id, etat, limite_retrait FROM reservation WHERE livre_id = 2 ORDER BY id;
