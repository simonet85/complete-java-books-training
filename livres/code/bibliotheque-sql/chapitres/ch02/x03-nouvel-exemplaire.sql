-- Corrigé, exercice 1 : un quatrième exemplaire de Germinal
INSERT INTO exemplaire (code_barre, livre_id) VALUES ('GER-004', 2);

SELECT code_barre FROM exemplaire WHERE livre_id = 2 ORDER BY code_barre;
