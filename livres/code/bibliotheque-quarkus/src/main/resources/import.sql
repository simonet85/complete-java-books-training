-- Données de démonstration (dev et test uniquement)
INSERT INTO Livre (id, isbn, titre, auteur, genre, annee) VALUES (1, '9782070360024', 'L''Étranger', 'Albert Camus', 'roman', 1942);
INSERT INTO Livre (id, isbn, titre, auteur, genre, annee) VALUES (2, '9782253004226', 'Germinal', 'Émile Zola', 'roman', 1885);
INSERT INTO Livre (id, isbn, titre, auteur, genre, annee) VALUES (3, '9782070408504', 'Candide', 'Voltaire', 'conte', 1759);
ALTER SEQUENCE Livre_SEQ RESTART WITH 100;

INSERT INTO Membre (id, nom, email) VALUES (1, 'Awa Koné', 'awa@exemple.fr');
INSERT INTO Membre (id, nom, email) VALUES (2, 'Koffi Yao', 'koffi@exemple.fr');
ALTER SEQUENCE Membre_SEQ RESTART WITH 100;
