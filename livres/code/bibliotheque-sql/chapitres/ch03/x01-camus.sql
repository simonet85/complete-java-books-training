-- Corrigé, exercice 1 : les livres d'Albert Camus, du plus récent au plus ancien
SELECT titre, annee FROM livre WHERE auteur = 'Albert Camus' ORDER BY annee DESC;
