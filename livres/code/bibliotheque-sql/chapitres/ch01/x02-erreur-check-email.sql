-- Corrigé, exercice 2 : un email doit contenir une arobase
ALTER TABLE personne ADD CONSTRAINT personne_email_ck CHECK (email LIKE '%_@_%');

INSERT INTO personne (nom, email) VALUES ('Sans Arobase', 'sans-arobase.fr');
