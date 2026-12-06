-- Ce que le MCD ne dit pas : ajouté à la main au modèle physique.
-- 1. Les valeurs permises
ALTER TABLE exemplaire ADD CONSTRAINT ck_exemplaire_etat
    CHECK (etat IN ('neuf', 'bon', 'abîmé', 'perdu'));
ALTER TABLE emprunt ADD CONSTRAINT ck_emprunt_dates
    CHECK (date_retour IS NULL OR date_retour >= date_emprunt);
-- 2. Les numéros d'emprunt, attribués par la base
CREATE SEQUENCE seq_emprunt START WITH 1000;
-- 3. Des index sur les clés étrangères les plus consultées
CREATE INDEX ix_emprunt_membre ON emprunt (num_membre);
CREATE INDEX ix_emprunt_exemplaire ON emprunt (code_barre);
