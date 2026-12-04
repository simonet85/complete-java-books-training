INSERT INTO livre (isbn, titre, auteur, genre, annee)
VALUES ('9782000000136', 'Allah n''est pas obligé', 'Ahmadou Kourouma', 'roman', 2000);

SELECT id, titre FROM livre WHERE isbn = '9782000000136';
