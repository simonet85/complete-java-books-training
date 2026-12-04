-- À exécuter en tant que SYSTEM : (re)crée l'utilisateur biblio, vide, avec les droits du livre.
-- La première fois, le DROP échoue (ORA-01918 : l'utilisateur n'existe pas) : c'est normal.
DROP USER biblio CASCADE;
CREATE USER biblio IDENTIFIED BY biblio QUOTA UNLIMITED ON users;
GRANT CREATE SESSION, CREATE TABLE, CREATE VIEW, CREATE SEQUENCE,
      CREATE PROCEDURE, CREATE TRIGGER TO biblio;
