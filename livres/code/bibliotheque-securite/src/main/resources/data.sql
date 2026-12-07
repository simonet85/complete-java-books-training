-- Données de démonstration (développement et tests), chargées après la création des tables.
INSERT INTO livre (isbn, titre, auteur, genre, annee) VALUES ('9782070360024', 'L''Étranger', 'Albert Camus', 'roman', 1942);
INSERT INTO livre (isbn, titre, auteur, genre, annee) VALUES ('9782253004226', 'Germinal', 'Émile Zola', 'roman', 1885);
INSERT INTO livre (isbn, titre, auteur, genre, annee) VALUES ('9782070408504', 'Candide', 'Voltaire', 'conte', 1759);
INSERT INTO livre (isbn, titre, auteur, genre, annee) VALUES ('9782253096337', 'Les Misérables', 'Victor Hugo', 'roman', 1862);
INSERT INTO livre (isbn, titre, auteur, genre, annee) VALUES ('9782253009689', 'Notre-Dame de Paris', 'Victor Hugo', 'roman', 1831);

-- identifiant : le compte Keycloak (awa et koffi existent dans le realm importé)
INSERT INTO membre (nom, email, identifiant) VALUES ('Awa Koné', 'awa@exemple.fr', 'awa');
INSERT INTO membre (nom, email, identifiant) VALUES ('Koffi Yao', 'koffi@exemple.fr', 'koffi');

-- un emprunt ancien, pour les retards : Germinal, par Koffi, à rendre le 23 novembre 2026
INSERT INTO emprunt (livre_id, membre_id, debut, fin_prevue) VALUES (2, 2, DATE '2026-11-02', DATE '2026-11-23');
