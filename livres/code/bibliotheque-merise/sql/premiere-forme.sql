-- Une colonne qui contient une liste : la table n'est pas en première forme normale.
CREATE TABLE livre_a_plat (
    isbn     VARCHAR2(13) CONSTRAINT pk_livre_a_plat PRIMARY KEY,
    titre    VARCHAR2(80) NOT NULL,
    auteurs  VARCHAR2(200)
);
SET FEEDBACK OFF
INSERT INTO livre_a_plat VALUES ('9782253008095', 'Les Trois Mousquetaires', 'Alexandre Dumas');
INSERT INTO livre_a_plat VALUES ('9782253012078', 'La Dame aux camélias',    'Alexandre Dumas fils');
INSERT INTO livre_a_plat VALUES ('9791090000017', 'Guide du lecteur',        'Awa Diallo, Koffi Kouassi');
COMMIT;
SET FEEDBACK ON
-- Les livres d'Alexandre Dumas (le père) ?
SELECT titre, auteurs FROM livre_a_plat WHERE auteurs LIKE '%Alexandre Dumas%';
-- Combien d'auteurs pour chaque livre ? Il faudrait compter les virgules...
SELECT titre, REGEXP_COUNT(auteurs, ',') + 1 AS nb_auteurs FROM livre_a_plat;
