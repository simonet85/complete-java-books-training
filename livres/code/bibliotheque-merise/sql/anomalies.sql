-- 1. Modification : Awa Diallo (101) change de numéro ; on ne corrige qu'une de ses lignes.
UPDATE fiche_emprunt SET telephone = '0799999999'
 WHERE num_membre = 101 AND code_barre = 'EX-0001';
SELECT DISTINCT num_membre, telephone FROM fiche_emprunt WHERE num_membre = 101;

-- 2. Suppression : on efface le seul emprunt de Fatou Traoré (104)...
DELETE FROM fiche_emprunt WHERE num_membre = 104;
-- ... et la bibliothèque ne sait plus qu'elle a une membre de ce numéro.
SELECT COUNT(*) AS lignes_du_membre_104 FROM fiche_emprunt WHERE num_membre = 104;
