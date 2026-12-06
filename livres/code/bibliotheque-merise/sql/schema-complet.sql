CREATE TABLE membre (
    num_membre              NUMBER(6) NOT NULL,
    nom_membre              VARCHAR2(40) NOT NULL,
    prenom_membre           VARCHAR2(40) NOT NULL,
    telephone               VARCHAR2(20),
    date_inscription        DATE NOT NULL,
    num_membre_responsable  NUMBER(6),
    CONSTRAINT pk_membre PRIMARY KEY (num_membre),
    CONSTRAINT fk_membre_num_membre_responsable FOREIGN KEY (num_membre_responsable) REFERENCES membre (num_membre)
);

CREATE TABLE auteur (
    num_auteur     NUMBER(6) NOT NULL,
    nom_auteur     VARCHAR2(40) NOT NULL,
    prenom_auteur  VARCHAR2(40),
    CONSTRAINT pk_auteur PRIMARY KEY (num_auteur)
);

CREATE TABLE editeur (
    num_editeur  NUMBER(4) NOT NULL,
    nom_editeur  VARCHAR2(40) NOT NULL,
    CONSTRAINT pk_editeur PRIMARY KEY (num_editeur)
);

CREATE TABLE livre (
    isbn         VARCHAR2(13) NOT NULL,
    titre        VARCHAR2(80) NOT NULL,
    annee        NUMBER(4) NOT NULL,
    num_editeur  NUMBER(4) NOT NULL,
    CONSTRAINT pk_livre PRIMARY KEY (isbn),
    CONSTRAINT fk_livre_num_editeur FOREIGN KEY (num_editeur) REFERENCES editeur (num_editeur)
);

CREATE TABLE exemplaire (
    code_barre  VARCHAR2(10) NOT NULL,
    etat        VARCHAR2(10) NOT NULL,
    isbn        VARCHAR2(13) NOT NULL,
    CONSTRAINT pk_exemplaire PRIMARY KEY (code_barre),
    CONSTRAINT fk_exemplaire_isbn FOREIGN KEY (isbn) REFERENCES livre (isbn)
);

CREATE TABLE emprunt (
    num_emprunt   NUMBER(8) NOT NULL,
    date_emprunt  DATE NOT NULL,
    date_retour   DATE,
    num_membre    NUMBER(6) NOT NULL,
    code_barre    VARCHAR2(10) NOT NULL,
    CONSTRAINT pk_emprunt PRIMARY KEY (num_emprunt),
    CONSTRAINT fk_emprunt_num_membre FOREIGN KEY (num_membre) REFERENCES membre (num_membre),
    CONSTRAINT fk_emprunt_code_barre FOREIGN KEY (code_barre) REFERENCES exemplaire (code_barre)
);

CREATE TABLE penalite (
    num_penalite   NUMBER(8) NOT NULL,
    montant        NUMBER(6,2) NOT NULL,
    date_paiement  DATE,
    num_emprunt    NUMBER(8) NOT NULL,
    CONSTRAINT pk_penalite PRIMARY KEY (num_penalite),
    CONSTRAINT uq_penalite_num_emprunt UNIQUE (num_emprunt),
    CONSTRAINT fk_penalite_num_emprunt FOREIGN KEY (num_emprunt) REFERENCES emprunt (num_emprunt)
);

CREATE TABLE ecrire (
    isbn        VARCHAR2(13) NOT NULL,
    num_auteur  NUMBER(6) NOT NULL,
    CONSTRAINT pk_ecrire PRIMARY KEY (isbn, num_auteur),
    CONSTRAINT fk_ecrire_isbn FOREIGN KEY (isbn) REFERENCES livre (isbn),
    CONSTRAINT fk_ecrire_num_auteur FOREIGN KEY (num_auteur) REFERENCES auteur (num_auteur)
);

CREATE TABLE reserver (
    num_membre        NUMBER(6) NOT NULL,
    isbn              VARCHAR2(13) NOT NULL,
    date_reservation  DATE NOT NULL,
    CONSTRAINT pk_reserver PRIMARY KEY (num_membre, isbn),
    CONSTRAINT fk_reserver_num_membre FOREIGN KEY (num_membre) REFERENCES membre (num_membre),
    CONSTRAINT fk_reserver_isbn FOREIGN KEY (isbn) REFERENCES livre (isbn)
);
