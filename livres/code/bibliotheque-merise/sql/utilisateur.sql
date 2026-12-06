-- À exécuter en tant que SYSTEM : (re)crée l'utilisateur merise, vide.
-- La première fois, le DROP échoue (ORA-01918 : l'utilisateur n'existe pas) : c'est normal.
DROP USER merise CASCADE;
CREATE USER merise IDENTIFIED BY merise QUOTA UNLIMITED ON users;
GRANT CREATE SESSION, CREATE TABLE, CREATE VIEW, CREATE SEQUENCE, CREATE PROCEDURE TO merise;
EXIT
