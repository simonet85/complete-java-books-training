-- La fiche d'emprunt recopiée telle quelle dans une seule table : une ligne par emprunt.
CREATE TABLE fiche_emprunt (
    num_membre    NUMBER(6)     NOT NULL,
    nom_membre    VARCHAR2(40)  NOT NULL,
    telephone     VARCHAR2(20),
    code_barre    VARCHAR2(10)  NOT NULL,
    isbn          VARCHAR2(13)  NOT NULL,
    titre         VARCHAR2(80)  NOT NULL,
    date_emprunt  DATE          NOT NULL,
    date_retour   DATE,
    CONSTRAINT pk_fiche_emprunt PRIMARY KEY (num_membre, code_barre, date_emprunt)
);
SET FEEDBACK OFF
INSERT INTO fiche_emprunt VALUES (101, 'Diallo',  '0701020304', 'EX-0001', '9782070612758', 'Le Petit Prince',                  DATE '2026-09-02', DATE '2026-09-18');
INSERT INTO fiche_emprunt VALUES (102, 'Kouassi', '0505060708', 'EX-0002', '9782253096337', 'Les Misérables',                   DATE '2026-09-02', DATE '2026-09-25');
INSERT INTO fiche_emprunt VALUES (103, 'Diallo',  '0102030405', 'EX-0003', '9782253010692', 'Vingt mille lieues sous les mers', DATE '2026-09-05', NULL);
INSERT INTO fiche_emprunt VALUES (101, 'Diallo',  '0701020304', 'EX-0004', '9782070409228', 'Les Misérables',                   DATE '2026-09-10', DATE '2026-09-30');
INSERT INTO fiche_emprunt VALUES (104, 'Traoré',  '0708091011', 'EX-0001', '9782070612758', 'Le Petit Prince',                  DATE '2026-09-20', NULL);
INSERT INTO fiche_emprunt VALUES (102, 'Kouassi', '0505060708', 'EX-0005', '9782253009689', 'Notre-Dame de Paris',              DATE '2026-09-21', NULL);
COMMIT;
SET FEEDBACK ON
