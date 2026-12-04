% SQL et Oracle
<style>
/* propre au tome SQL : étiquette « Résultat » et sorties de SQL*Plus */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; }
p.res + .hl pre { font-size: 7.6pt; line-height: 1.25; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">SQL et Oracle<br>parler à une base de données</div>
  <div class="s">Tables et contraintes, requêtes, jointures, regroupements,<br>fonctions analytiques, vues, index et PL/SQL</div>
  <div class="rule"></div>
  <div class="m">Oracle Database 21c XE dans Docker · SQL écrit pour 19c · SQL*Plus<br>Projet fil rouge : la bibliothèque, suite des livres <em>Core Java</em>, <em>Apprendre Quarkus</em> et <em>UML et modélisation</em></div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le quatrième de la série. Le tome *UML et modélisation* a dessiné le **modèle de référence** de la bibliothèque : livres et exemplaires, personnes et rôles, emprunts et réservations. Ce livre le transforme en **tables Oracle**, puis apprend à les interroger avec **SQL**, le langage de toutes les bases de données relationnelles. Aucune connaissance préalable des bases de données n'est nécessaire.

Chaque chapitre suit le même plan que les livres précédents : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les requêtes de ce livre ont été exécutées sur Oracle Database 21c Express Edition, et chaque tableau marqué **Résultat** est la sortie réelle de SQL*Plus, copiée par programme (seules les lignes vides en double sont retirées). Les scripts, un par requête, sont dans `code/bibliotheque-sql/chapitres` ; chaque chapitre repart du schéma et des données d'origine, et les scripts d'un chapitre s'exécutent dans l'ordre. Les messages d'Oracle, en anglais, sont traduits dans le texte.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Pour démarrer</p>
<p><span class="n">0</span>L'atelier : Oracle dans Docker et SQL*Plus</p>
<p><span class="n">1</span>Créer les tables : du modèle UML au schéma</p>
<p><span class="n">2</span>Modifier les données : INSERT, UPDATE, DELETE et transactions</p>
<p class="tp-part">Interroger</p>
<p><span class="n">3</span>Interroger une table : SELECT, WHERE, ORDER BY</p>
<p><span class="n">4</span>Les jointures : relier les tables</p>
<p><span class="n">5</span>Regrouper et imbriquer : GROUP BY et sous-requêtes</p>
<p><span class="n">6</span>Les fonctions analytiques : classer sans regrouper</p>
<p class="tp-part">Aller plus loin</p>
<p><span class="n">7</span>Vues, index et plans d'exécution</p>
<p><span class="n">8</span>PL/SQL : procédures, fonctions et triggers</p>
<p><span class="n">9</span>Projet de synthèse : le tableau de bord de la bibliothèque</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : SQL, SQL*Plus et versions d'Oracle</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Dans *Apprendre Quarkus*, Hibernate écrivait le SQL à notre place. Ici, on crée les tables du modèle de référence (chapitres 1 et 2), on les interroge pour savoir qui est en retard, quels livres dorment et qui emprunte le plus (chapitres 3 à 6), on accélère et on range les calculs dans des vues (chapitre 7), on confie les règles d'emprunt et les réservations à la base (chapitre 8), et l'on termine par le tableau de bord du bibliothécaire (chapitre 9).

</section>

# L'atelier : Oracle dans Docker et SQL*Plus {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'est une base de données relationnelle et ce que fait SQL ;
- lancer Oracle Database Express Edition dans un conteneur Docker ;
- se connecter avec SQL*Plus, créer le schéma de la bibliothèque et lancer une première requête.
</div>

<div class="box clair" markdown="1">
En clair

Une **base de données relationnelle** range les informations dans des **tables** : des tableaux à colonnes fixes, comme une feuille de calcul très disciplinée. On lui parle en **SQL** (*Structured Query Language*) : on lui dit **ce que l'on veut** (« les romans, triés par année »), et c'est elle qui trouve **comment** l'obtenir. Oracle Database est l'un des systèmes de bases de données les plus utilisés en entreprise et dans les administrations.
</div>

## Tables, lignes, colonnes

Une table décrit **une sorte de chose** : la table `livre` décrit les livres. Chaque **colonne** est une information (titre, auteur, année), avec un **type** ; chaque **ligne** est un livre. Une colonne particulière, la **clé primaire** (`id`), identifie chaque ligne sans ambiguïté. Les tables se répondent par des **clés étrangères** : la colonne `livre_id` d'un exemplaire contient l'`id` de son livre.

C'est exactement le modèle de référence du tome UML, mis à plat : une classe devient une table, un attribut une colonne, une association une clé étrangère. Le chapitre 1 détaille cette traduction.

## Quelle version d'Oracle ?

| Version | Statut | Dans ce livre |
|---|---|---|
| 12c (12.1, 12.2) | ancienne, encore très répandue | le SQL du livre vise 12.1 et plus (voir l'annexe B) |
| 19c | version à support long : la plus courante en production | **tout le SQL du livre est écrit pour 19c** (non exécuté sur 19c) |
| 21c | version d'innovation ; existe en édition gratuite **XE** | la base utilisée pour exécuter le livre |
| 23ai | version à support long suivante | non utilisée ici |

L'édition **Express (XE)** est gratuite, y compris en production, mais limitée (en 21c : 2 processeurs, 2 Go de mémoire, 12 Go de données) : largement assez pour apprendre. Quand une notion dépend de la version, un encadré le signale.

## Lancer Oracle dans Docker

On utilise l'image communautaire `gvenzl/oracle-xe`, très répandue pour développer et tester. La variante `21-slim-faststart` contient une base déjà créée : elle démarre en une vingtaine de secondes au lieu de plusieurs minutes.

```text
docker run -d --name biblio-oracle -p 1522:1521 -e ORACLE_PASSWORD=biblio_system gvenzl/oracle-xe:21-slim-faststart
docker logs -f biblio-oracle
```

Attendez la ligne `DATABASE IS READY TO USE!`, puis quittez l'affichage des journaux avec `Ctrl + C` (le conteneur continue de tourner).

| Option | Rôle |
|---|---|
| `--name biblio-oracle` | le nom du conteneur, utilisé par toutes les commandes suivantes |
| `-p 1522:1521` | Oracle écoute sur le port 1521 **dans** le conteneur ; on le publie sur le port 1522 du poste, pour ne pas gêner une autre base Oracle déjà installée |
| `-e ORACLE_PASSWORD=…` | le mot de passe des comptes d'administration `SYS` et `SYSTEM` |

Une instance Oracle contient une ou plusieurs bases « enfichables » (*pluggable databases*, PDB). Dans l'image XE, la nôtre s'appelle **`XEPDB1`** : c'est elle qu'on vise, jamais la base racine.

## SQL*Plus, le client en ligne de commande

**SQL*Plus** est le client historique d'Oracle : austère, mais présent partout, y compris dans le conteneur. On s'y connecte avec la chaîne `utilisateur/motdepasse@//machine/service` :

```text
docker exec -it -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 biblio-oracle sqlplus biblio/biblio@//localhost/XEPDB1
```

La variable `NLS_LANG` indique à SQL*Plus que le terminal parle UTF-8 : sans elle, les accents de « L'Étranger » arrivent abîmés. Dans SQL*Plus, une requête se termine par un **point-virgule** ; `EXIT` quitte ; `@fichier.sql` exécute un script.

<div class="box clair" markdown="1">
Et avec une interface graphique ?

**SQL Developer**, l'outil graphique gratuit d'Oracle, et **SQLcl**, une ligne de commande plus moderne, se connectent à la même base avec : machine `localhost`, port `1522`, nom de service `XEPDB1`, utilisateur `biblio`. Ce livre s'en tient à SQL*Plus pour pouvoir copier les résultats tels quels ; ces deux outils n'ont pas servi à le vérifier.
</div>

## Le projet `bibliotheque-sql`

| Fichier | Contenu |
|---|---|
| `utilisateur.sql` | à lancer en `SYSTEM` : (re)crée l'utilisateur `biblio`, vide |
| `schema.sql` | les tables du modèle de référence (chapitre 1) |
| `donnees.sql` | les données de démonstration : 12 livres, 16 exemplaires, 8 personnes, 15 emprunts, 5 réservations |
| `reglages.sql` | les réglages d'affichage de SQL*Plus utilisés dans tout le livre |
| `chapitres/chNN/*.sql` | une requête par fichier, dans l'ordre du chapitre |
| `executer.py` | le programme qui a exécuté tous les scripts et enregistré leurs sorties dans `sorties/` |

Les dates des données sont fixes : pour la bibliothèque, **aujourd'hui, c'est le 10 décembre 2026**. Plutôt que la date du jour (`SYSDATE`), qui changerait tous les résultats d'un jour à l'autre, les requêtes lisent cette date dans une petite table d'une ligne, `horloge`. C'est la même idée que l'horloge réglable des tests du tome UML.

Les réglages d'affichage, à recoller au début de chaque session SQL*Plus :

```sql
-- Réglages de session utilisés dans tout le livre (à coller au début d'une session sqlplus).
SET SQLBLANKLINES ON
SET LINESIZE 100
SET PAGESIZE 200
SET TAB OFF
SET FEEDBACK OFF
SET NULL "(null)"
ALTER SESSION SET NLS_DATE_FORMAT = 'YYYY-MM-DD';
ALTER SESSION SET NLS_NUMERIC_CHARACTERS = '.,';
COLUMN titre      FORMAT A32
COLUMN auteur     FORMAT A24
COLUMN genre      FORMAT A8
COLUMN nom        FORMAT A16
COLUMN email      FORMAT A20
COLUMN code_barre FORMAT A10
COLUMN isbn       FORMAT A13
COLUMN etat       FORMAT A10
COLUMN id              FORMAT 999
COLUMN annee           FORMAT 9999
COLUMN table_name      FORMAT A16
COLUMN constraint_name FORMAT A24
COLUMN constraint_type FORMAT A15
COLUMN index_name      FORMAT A24
COLUMN uniqueness      FORMAT A10
COLUMN plan_table_output FORMAT A80
COLUMN livre_1         FORMAT A16
COLUMN livre_2         FORMAT A16
COLUMN view_name       FORMAT A16
SET FEEDBACK ON
```

`SET NULL "(null)"` affiche les valeurs absentes ; les commandes `COLUMN … FORMAT` fixent la largeur des colonnes pour que les résultats tiennent sur la page. Ce sont des commandes de SQL*Plus, pas du SQL : elles ne changent rien aux données.

<div class="box tp" markdown="1">
TP guidé 0 — Installer la bibliothèque

1. Lancez le conteneur comme ci-dessus et attendez `DATABASE IS READY TO USE!`.
2. Copiez les scripts dans le conteneur, depuis le dossier `bibliotheque-sql` : `docker exec biblio-oracle mkdir -p /tmp/biblio`, puis, pour chaque fichier, `docker cp schema.sql biblio-oracle:/tmp/biblio/` (de même pour `utilisateur.sql`, `donnees.sql`, `reglages.sql`). Sous Git Bash, préfixez ces commandes de `MSYS_NO_PATHCONV=1`, sinon le chemin `/tmp/...` est transformé en chemin Windows.
3. Créez l'utilisateur, en `SYSTEM` : `docker exec -it -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 biblio-oracle sqlplus system/biblio_system@//localhost/XEPDB1 @/tmp/biblio/utilisateur.sql`. La première fois, `DROP USER` échoue (ORA-01918, l'utilisateur n'existe pas encore) : c'est normal. Tapez `EXIT`.
4. Connectez-vous en `biblio` (commande de la section précédente), puis tapez `@/tmp/biblio/schema.sql`, `@/tmp/biblio/donnees.sql` et `@/tmp/biblio/reglages.sql`.
5. Lancez les trois requêtes ci-dessous. Pour **repartir de zéro** à tout moment (au début de chaque chapitre, par exemple), recommencez aux étapes 3 et 4.
</div>

Quelle base est-on en train d'utiliser ? La vue système `v$version` le dit :

```sql
SELECT banner FROM v$version;
```

<p class="res">Résultat</p>

```text
BANNER
--------------------------------------------------------------------------------
Oracle Database 21c Express Edition Release 21.0.0.0.0 - Production

1 row selected.
```

Une première vraie question : les romans de la bibliothèque, du plus ancien au plus récent.

```sql
SELECT titre, auteur, annee
FROM livre
WHERE genre = 'roman'
ORDER BY annee;
```

<p class="res">Résultat</p>

```text
TITRE                            AUTEUR                   ANNEE
-------------------------------- ------------------------ -----
Les Misérables                   Victor Hugo               1862
Germinal                         Émile Zola                1885
L'Étranger                       Albert Camus              1942
La Peste                         Albert Camus              1947
L'Enfant noir                    Camara Laye               1953
Les Soleils des indépendances    Ahmadou Kourouma          1968
Une si longue lettre             Mariama Bâ                1979

7 rows selected.
```

Remarquez la forme de la requête : **quelles colonnes** (`SELECT`), **dans quelle table** (`FROM`), **quelles lignes** (`WHERE`), **dans quel ordre** (`ORDER BY`). Tout le chapitre 3 développe ces quatre lignes.

Enfin, la date « d'aujourd'hui » lue dans la table `horloge`, avec un texte calculé :

```sql
SELECT 'Bienvenue à la bibliothèque' AS message, aujourdhui
FROM horloge;
```

<p class="res">Résultat</p>

```text
MESSAGE                       AUJOURDHUI
----------------------------- ----------
Bienvenue à la bibliothèque   2026-12-10

1 row selected.
```

<div class="box piege" markdown="1">
Piège : les guillemets

En SQL, une **chaîne** s'écrit entre apostrophes simples : `'roman'`. Pour mettre une apostrophe **dans** une chaîne, on la double : `'L''Étranger'`. Les guillemets doubles `"…"` servent à autre chose (des noms de colonnes ou de tables) : `WHERE genre = "roman"` provoque une erreur, car Oracle cherche une colonne nommée `roman`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que font les options `-d` et `-p 1522:1521` de `docker run` ? Que se passe-t-il si l'on oublie `-p` ?
2. ★ Écrivez, sans l'exécuter, la commande qui connecte SQL*Plus en `system` à la base `XEPDB1`.
3. ★★ Pourquoi les requêtes de ce livre lisent-elles la date dans une table `horloge` plutôt que d'utiliser `SYSDATE` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Votre propre atelier

Arrêtez le conteneur (`docker stop biblio-oracle`), relancez-le (`docker start biblio-oracle`) et vérifiez que les livres sont toujours là. Puis cherchez dans la documentation de l'image `gvenzl/oracle-xe` comment conserver les données même si le conteneur est **supprimé** (indice : un volume Docker).
</div>

<div class="box retenir" markdown="1">
À retenir

- Une base relationnelle range les données dans des tables ; SQL dit **ce qu'on veut**, la base trouve **comment**.
- Oracle XE est gratuit ; dans Docker, la base à viser s'appelle `XEPDB1`.
- SQL*Plus : `utilisateur/motdepasse@//localhost/XEPDB1`, une requête finit par `;`, `@fichier.sql` lance un script.
- Chaînes entre apostrophes simples ; une apostrophe dans une chaîne se double.
</div>

# Créer les tables : du modèle UML au schéma {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- traduire un diagramme de classes en tables, colonnes et clés ;
- choisir les types Oracle courants : `NUMBER`, `VARCHAR2`, `DATE` ;
- faire respecter les règles par la base, avec des contraintes nommées ;
- inspecter un schéma avec `DESCRIBE` et le dictionnaire de données.
</div>

<div class="box clair" markdown="1">
En clair

Le diagramme de classes dit **ce qui existe** ; le schéma SQL le dit **à la base**. Mais une base fait plus que ranger : elle **refuse** ce qui viole les règles qu'on lui a données. Un ISBN en double, un exemplaire d'un livre qui n'existe pas, deux emprunts en cours du même exemplaire : la base dit non, quel que soit le programme qui essaie.
</div>

## Du diagramme aux tables

| Dans le modèle UML | Dans le schéma Oracle | Exemple |
|---|---|---|
| une classe | une table | `Livre` → `livre` |
| un attribut | une colonne typée | `titre : String` → `titre VARCHAR2(200)` |
| l'identité d'un objet | une clé primaire | `id … PRIMARY KEY` |
| une association `*` — `1` | une clé étrangère, du côté `*` | `exemplaire.livre_id` → `livre.id` |
| une composition | une clé étrangère `ON DELETE CASCADE` | supprimer un livre supprime ses exemplaires |
| un rôle `0..1` (personne / membre) | une clé étrangère **unique** | une personne est au plus une fois membre |
| une énumération | une contrainte `CHECK … IN (…)` | les états d'une réservation |
| un état **calculé** | aucune colonne | l'état d'un emprunt se calcule (chapitre 7) |

Les types Oracle de ce livre :

| Type | Contenu | Exemple |
|---|---|---|
| `NUMBER` | un nombre, entier ou décimal ; `NUMBER(4)` : quatre chiffres au plus | `annee NUMBER(4)` |
| `VARCHAR2(n)` | un texte de longueur variable, `n` octets au plus | `titre VARCHAR2(200)` |
| `DATE` | une date **et** une heure (à la seconde) | `debut DATE` |

## Le livre et ses exemplaires

```sql
CREATE TABLE livre (
    id      NUMBER GENERATED BY DEFAULT AS IDENTITY (START WITH 100) CONSTRAINT livre_pk PRIMARY KEY,
    isbn    VARCHAR2(13)  NOT NULL CONSTRAINT livre_isbn_uk UNIQUE,
    titre   VARCHAR2(200) NOT NULL,
    auteur  VARCHAR2(100) NOT NULL,
    genre   VARCHAR2(30),
    annee   NUMBER(4)     CONSTRAINT livre_annee_ck CHECK (annee > 0)
);

-- Composition : supprimer un livre supprime ses exemplaires.
CREATE TABLE exemplaire (
    id          NUMBER GENERATED BY DEFAULT AS IDENTITY (START WITH 100) CONSTRAINT exemplaire_pk PRIMARY KEY,
    code_barre  VARCHAR2(20) NOT NULL CONSTRAINT exemplaire_code_uk UNIQUE,
    livre_id    NUMBER       NOT NULL
                CONSTRAINT exemplaire_livre_fk REFERENCES livre (id) ON DELETE CASCADE
);
```

Lisons la table `livre` colonne par colonne :

- `id … GENERATED BY DEFAULT AS IDENTITY` : Oracle fournit lui-même un numéro si on n'en donne pas (`START WITH 100` : nos données de démonstration utilisent les numéros 1 à 16, les numéros automatiques commencent plus loin) ;
- `CONSTRAINT livre_pk PRIMARY KEY` : la clé primaire, **nommée** `livre_pk` ;
- `NOT NULL` : la colonne est obligatoire ; `genre`, lui, peut rester vide ;
- `livre_isbn_uk UNIQUE` : deux livres ne peuvent pas avoir le même ISBN ;
- `livre_annee_ck CHECK (annee > 0)` : une règle quelconque, vérifiée à chaque écriture.

Dans `exemplaire`, la clé étrangère `exemplaire_livre_fk` relie l'exemplaire à son livre ; `ON DELETE CASCADE` traduit la composition du tome UML : l'exemplaire n'existe pas sans son livre.

<div class="box clair" markdown="1">
Selon la version

Les colonnes `IDENTITY` existent depuis Oracle 12c. Avant, on écrivait une **séquence** (chapitre 7) et un trigger qui la lisait ; vous en croiserez dans les bases anciennes.
</div>

## Personnes et rôles

```sql
-- Rôles : une personne est au plus une fois membre, au plus une fois bibliothécaire (0..1).
CREATE TABLE membre (
    id            NUMBER GENERATED BY DEFAULT AS IDENTITY (START WITH 100) CONSTRAINT membre_pk PRIMARY KEY,
    numero_carte  VARCHAR2(10) NOT NULL CONSTRAINT membre_carte_uk UNIQUE,
    personne_id   NUMBER       NOT NULL CONSTRAINT membre_personne_uk UNIQUE
                  CONSTRAINT membre_personne_fk REFERENCES personne (id),
    adhesion      DATE         NOT NULL
);

CREATE TABLE bibliothecaire (
    id           NUMBER GENERATED BY DEFAULT AS IDENTITY (START WITH 100) CONSTRAINT biblio_pk PRIMARY KEY,
    matricule    VARCHAR2(10) NOT NULL CONSTRAINT biblio_matricule_uk UNIQUE,
    personne_id  NUMBER       NOT NULL CONSTRAINT biblio_personne_uk UNIQUE
                 CONSTRAINT biblio_personne_fk REFERENCES personne (id)
);
```

Le tome UML séparait la **personne** de ses **rôles** : Awa Koné est à la fois membre et bibliothécaire. Chaque rôle est une table qui pointe vers la personne ; la contrainte `UNIQUE` sur `personne_id` garantit le `0..1` : une personne n'a qu'une carte de membre.

## Emprunts et réservations

```sql
-- Pas de colonne d'état : « en cours », « en retard », « rendu » se calculent (tome UML, chapitre 5).
CREATE TABLE emprunt (
    id             NUMBER GENERATED BY DEFAULT AS IDENTITY (START WITH 100) CONSTRAINT emprunt_pk PRIMARY KEY,
    exemplaire_id  NUMBER NOT NULL CONSTRAINT emprunt_exemplaire_fk REFERENCES exemplaire (id),
    membre_id      NUMBER NOT NULL CONSTRAINT emprunt_membre_fk REFERENCES membre (id),
    debut          DATE   NOT NULL,
    fin_prevue     DATE   NOT NULL,
    retour         DATE,
    CONSTRAINT emprunt_dates_ck CHECK (fin_prevue > debut AND (retour IS NULL OR retour >= debut))
);

-- Un seul emprunt EN COURS par exemplaire : les lignes rendues (retour non nul) ne comptent pas.
CREATE UNIQUE INDEX emprunt_un_en_cours_ux
    ON emprunt (CASE WHEN retour IS NULL THEN exemplaire_id END);

CREATE TABLE reservation (
    id                NUMBER GENERATED BY DEFAULT AS IDENTITY (START WITH 100) CONSTRAINT reservation_pk PRIMARY KEY,
    membre_id         NUMBER       NOT NULL CONSTRAINT reservation_membre_fk REFERENCES membre (id),
    livre_id          NUMBER       NOT NULL CONSTRAINT reservation_livre_fk REFERENCES livre (id),
    date_reservation  DATE         NOT NULL,
    etat              VARCHAR2(10) DEFAULT 'EN_ATTENTE' NOT NULL
                      CONSTRAINT reservation_etat_ck
                      CHECK (etat IN ('EN_ATTENTE', 'DISPONIBLE', 'HONOREE', 'ANNULEE', 'EXPIREE')),
    limite_retrait    DATE
);
```

Deux choix méritent une explication.

**Pas de colonne d'état dans `emprunt`.** Le tome UML l'a montré : « en cours », « en retard » et « rendu » se **déduisent** des dates. Une colonne `etat` serait une deuxième vérité, qui finirait par contredire la première (un emprunt « en cours » avec une date de retour). On calculera l'état au chapitre 3, puis dans une vue au chapitre 7. La réservation, elle, a une colonne `etat` : son état résulte de **décisions** (annuler, honorer), pas seulement du calendrier.

**Un seul emprunt en cours par exemplaire.** Une contrainte `UNIQUE (exemplaire_id)` interdirait tout historique : GER-001 n'aurait pu être emprunté qu'une fois dans sa vie. L'astuce est un **index unique sur une expression** : `CASE WHEN retour IS NULL THEN exemplaire_id END` vaut l'exemplaire pour un emprunt en cours, et `NULL` pour un emprunt rendu. Or Oracle ne range pas dans un index les lignes dont toute la clé est `NULL` : les emprunts rendus ne comptent donc pas, et deux emprunts en cours du même exemplaire sont refusés.

## Inspecter le schéma

`DESCRIBE` (commande SQL*Plus) montre les colonnes d'une table :

```sql
DESCRIBE livre
```

<p class="res">Résultat</p>

```text
 Name                                                  Null?    Type
 ----------------------------------------------------- -------- ------------------------------------
 ID                                                    NOT NULL NUMBER
 ISBN                                                  NOT NULL VARCHAR2(13)
 TITRE                                                 NOT NULL VARCHAR2(200)
 AUTEUR                                                NOT NULL VARCHAR2(100)
 GENRE                                                          VARCHAR2(30)
 ANNEE                                                          NUMBER(4)
```

Oracle décrit tout ce qu'il contient dans le **dictionnaire de données**, un ensemble de vues que l'on interroge en SQL comme n'importe quelle table. `user_tables` liste nos tables :

```sql
SELECT table_name
FROM user_tables
ORDER BY table_name;
```

<p class="res">Résultat</p>

```text
TABLE_NAME
----------------
BIBLIOTHECAIRE
EMPRUNT
EXEMPLAIRE
HORLOGE
LIVRE
MEMBRE
PERSONNE
RESERVATION

8 rows selected.
```

`user_constraints` liste les contraintes. On écarte celles dont le nom commence par `SYS` : ce sont les `NOT NULL`, qu'Oracle nomme lui-même.

```sql
-- Types : P = clé primaire, R = clé étrangère, U = unicité, C = vérification (CHECK)
SELECT constraint_name, constraint_type
FROM user_constraints
WHERE table_name = 'EMPRUNT'
  AND constraint_name NOT LIKE 'SYS%'
ORDER BY constraint_type, constraint_name;
```

<p class="res">Résultat</p>

```text
CONSTRAINT_NAME          CONSTRAINT_TYPE
------------------------ ---------------
EMPRUNT_DATES_CK         C
EMPRUNT_PK               P
EMPRUNT_EXEMPLAIRE_FK    R
EMPRUNT_MEMBRE_FK        R

4 rows selected.
```

<div class="box piege" markdown="1">
Piège : les contraintes sans nom

Sans `CONSTRAINT nom`, Oracle invente un nom comme `SYS_C008123`, différent sur chaque base. Le jour où une insertion échoue, le message cite ce nom, et personne ne sait de quelle règle il s'agit. Nommez vos contraintes : `table_colonne_pk`, `_fk`, `_uk`, `_ck`.
</div>

## Modifier et supprimer une table

`ALTER TABLE` change une table existante, par exemple pour ajouter une colonne facultative :

```sql
ALTER TABLE personne ADD telephone VARCHAR2(20);

DESCRIBE personne
```

<p class="res">Résultat</p>

```text
Table altered.

 Name                                                  Null?    Type
 ----------------------------------------------------- -------- ------------------------------------
 ID                                                    NOT NULL NUMBER
 NOM                                                   NOT NULL VARCHAR2(100)
 EMAIL                                                 NOT NULL VARCHAR2(100)
 TELEPHONE                                                      VARCHAR2(20)
```

`DROP TABLE` supprime une table et son contenu. Oracle refuse de supprimer `livre` tant que des exemplaires y font référence :

```sql
DROP TABLE livre;
```

<p class="res">Résultat</p>

```text
DROP TABLE livre
           *
ERROR at line 1:
ORA-02449: unique/primary keys in table referenced by foreign keys
```

`ORA-02449` : « des clés étrangères désignent la clé primaire de cette table ». La base protège la cohérence.

<div class="box tp" markdown="1">
TP guidé 1 — Lire le schéma

1. Repartez de zéro (TP 0, étapes 3 et 4), puis lancez `DESCRIBE` sur chacune des huit tables.
2. Pour chaque contrainte de `user_constraints` (sans filtre sur `emprunt`), retrouvez la règle du modèle UML qu'elle traduit.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle contrainte empêche : (a) deux livres de même ISBN ; (b) un exemplaire d'un livre inexistant ; (c) une réservation dans l'état `PERDUE` ; (d) deux emprunts en cours du même exemplaire ?
2. ★★ Ajoutez une contrainte `personne_email_ck` qui oblige l'email à contenir une arobase, puis vérifiez qu'une insertion sans arobase est refusée.
3. ★★ Un collègue propose d'ajouter une colonne `etat` à la table `emprunt`, « pour aller plus vite ». Que lui répondez-vous ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Plusieurs auteurs

Le tome UML a montré qu'un livre peut avoir plusieurs auteurs (association `*` — `*`). Créez une table `auteur` et une table d'**association** `livre_auteur` dont la clé primaire est le couple `(livre_id, auteur_id)`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Classe → table, attribut → colonne, association → clé étrangère du côté `*`, composition → `ON DELETE CASCADE`, rôle `0..1` → clé étrangère `UNIQUE`.
- Les contraintes (`PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK`, `NOT NULL`) sont vérifiées par la base, quel que soit le programme ; nommez-les.
- Ne stockez pas ce qui se calcule : l'état d'un emprunt se déduit de ses dates.
- Le dictionnaire de données (`user_tables`, `user_constraints`, `user_indexes`…) s'interroge en SQL.
</div>

# Modifier les données : INSERT, UPDATE, DELETE et transactions {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- ajouter, modifier et supprimer des lignes ;
- lire les messages d'erreur d'Oracle et retrouver la règle violée ;
- valider ou annuler un ensemble de modifications avec `COMMIT` et `ROLLBACK`.
</div>

<div class="box clair" markdown="1">
En clair

Trois instructions modifient les données : `INSERT` ajoute des lignes, `UPDATE` les change, `DELETE` les retire. Aucune n'est définitive tout de suite : elles font partie d'une **transaction**, que l'on **valide** (`COMMIT`) ou que l'on **annule** (`ROLLBACK`). Tant qu'elle n'est pas validée, personne d'autre ne voit vos modifications.
</div>

## Ajouter une ligne

On nomme les colonnes, puis on donne les valeurs dans le même ordre. On ne donne pas d'`id` : la colonne `IDENTITY` s'en charge.

```sql
INSERT INTO livre (isbn, titre, auteur, genre, annee)
VALUES ('9782000000136', 'Allah n''est pas obligé', 'Ahmadou Kourouma', 'roman', 2000);

SELECT id, titre FROM livre WHERE isbn = '9782000000136';
```

<p class="res">Résultat</p>

```text
1 row created.

  ID TITRE
---- --------------------------------
 100 Allah n'est pas obligé

1 row selected.
```

## Quand la base dit non

Chaque contrainte du chapitre 1 a son message. Un ISBN déjà utilisé (celui de Germinal) :

```sql
INSERT INTO livre (isbn, titre, auteur, genre, annee)
VALUES ('9782253004226', 'Germinal (2e édition)', 'Émile Zola', 'roman', 1885);
```

<p class="res">Résultat</p>

```text
INSERT INTO livre (isbn, titre, auteur, genre, annee)
*
ERROR at line 1:
ORA-00001: unique constraint (BIBLIO.LIVRE_ISBN_UK) violated
```

Un exemplaire d'un livre qui n'existe pas (« clé parente introuvable ») :

```sql
INSERT INTO exemplaire (code_barre, livre_id) VALUES ('XXX-001', 999);
```

<p class="res">Résultat</p>

```text
INSERT INTO exemplaire (code_barre, livre_id) VALUES ('XXX-001', 999)
*
ERROR at line 1:
ORA-02291: integrity constraint (BIBLIO.EXEMPLAIRE_LIVRE_FK) violated - parent key not found
```

Un état de réservation qui ne fait pas partie de la liste :

```sql
INSERT INTO reservation (membre_id, livre_id, date_reservation, etat)
VALUES (1, 2, DATE '2026-12-10', 'PERDUE');
```

<p class="res">Résultat</p>

```text
INSERT INTO reservation (membre_id, livre_id, date_reservation, etat)
*
ERROR at line 1:
ORA-02290: check constraint (BIBLIO.RESERVATION_ETAT_CK) violated
```

Et la règle la plus intéressante : GER-001 est déjà prêté, on ne peut pas le prêter une deuxième fois. C'est l'index unique sur expression du chapitre 1 qui répond :

```sql
-- GER-001 (exemplaire 3) est déjà prêté : l'emprunt 12 n'est pas rendu.
INSERT INTO emprunt (exemplaire_id, membre_id, debut, fin_prevue)
VALUES (3, 6, DATE '2026-12-10', DATE '2026-12-31');
```

<p class="res">Résultat</p>

```text
INSERT INTO emprunt (exemplaire_id, membre_id, debut, fin_prevue)
*
ERROR at line 1:
ORA-00001: unique constraint (BIBLIO.EMPRUNT_UN_EN_COURS_UX) violated
```

| Code | Sens | Règle |
|---|---|---|
| ORA-00001 | contrainte d'unicité violée | `PRIMARY KEY`, `UNIQUE`, index unique |
| ORA-02290 | contrainte de vérification violée | `CHECK` |
| ORA-02291 | clé parente introuvable | `FOREIGN KEY`, à l'insertion d'un enfant |
| ORA-02292 | une ligne enfant existe | `FOREIGN KEY`, à la suppression d'un parent |
| ORA-01400 | impossible d'insérer `NULL` | `NOT NULL` |

Le nom de la contrainte entre parenthèses dit **quelle** règle a été violée : c'est là que les noms choisis au chapitre 1 paient.

## Modifier des lignes

Awa Koné rapporte Germinal (emprunt 8) : on renseigne la date de retour, puis on valide.

```sql
UPDATE emprunt
SET retour = DATE '2026-12-10'
WHERE id = 8;

SELECT id, fin_prevue, retour FROM emprunt WHERE id = 8;

COMMIT;
```

<p class="res">Résultat</p>

```text
1 row updated.

  ID FIN_PREVUE RETOUR
---- ---------- ----------
   8 2026-12-01 2026-12-10

1 row selected.

Commit complete.
```

## Valider ou annuler

Une transaction commence à la première modification et se termine par `COMMIT` (tout est gardé) ou `ROLLBACK` (tout est annulé). Démonstration, sans risque :

```sql
DELETE FROM reservation;
SELECT COUNT(*) AS reservations FROM reservation;

ROLLBACK;
SELECT COUNT(*) AS reservations FROM reservation;
```

<p class="res">Résultat</p>

```text
5 rows deleted.

RESERVATIONS
------------
           0

1 row selected.

Rollback complete.

RESERVATIONS
------------
           5

1 row selected.
```

Après le `DELETE`, la table semble vide, mais seulement pour **notre** session ; après le `ROLLBACK`, les cinq réservations sont revenues.

<div class="box piege" markdown="1">
Piège : le `WHERE` oublié, et le `COMMIT` implicite

`UPDATE emprunt SET retour = …` **sans** `WHERE` modifie toutes les lignes de la table. Écrivez toujours le `WHERE` en premier, et vérifiez le nombre de lignes annoncé (« 1 row updated ») avant de valider. Attention aussi : quitter SQL*Plus normalement (`EXIT`) **valide** la transaction en cours, et toute instruction `CREATE`, `ALTER` ou `DROP` valide implicitement ce qui précède.
</div>

## Supprimer des lignes

La composition joue son rôle : supprimer un livre supprime ses exemplaires. Démonstration sur un livre créé pour l'occasion :

```sql
INSERT INTO livre (id, isbn, titre, auteur, genre, annee)
VALUES (50, '9782000000501', 'Livre de démonstration', 'Anonyme', 'roman', 2026);
INSERT INTO exemplaire (code_barre, livre_id) VALUES ('DEM-001', 50);
INSERT INTO exemplaire (code_barre, livre_id) VALUES ('DEM-002', 50);
SELECT COUNT(*) AS exemplaires FROM exemplaire WHERE livre_id = 50;

DELETE FROM livre WHERE id = 50;
SELECT COUNT(*) AS exemplaires FROM exemplaire WHERE livre_id = 50;
```

<p class="res">Résultat</p>

```text
1 row created.

1 row created.

1 row created.

EXEMPLAIRES
-----------
          2

1 row selected.

1 row deleted.

EXEMPLAIRES
-----------
          0

1 row selected.
```

Mais un exemplaire qui a déjà été emprunté a un **historique**, que la base protège : `emprunt_exemplaire_fk` n'a pas d'`ON DELETE CASCADE`. Supprimer le *Cahier d'un retour au pays natal*, dont l'exemplaire a été emprunté une fois, est refusé :

```sql
-- Cahier d'un retour au pays natal : son exemplaire CAH-001 a un historique d'emprunt.
DELETE FROM livre WHERE id = 12;
```

<p class="res">Résultat</p>

```text
DELETE FROM livre WHERE id = 12
            *
ERROR at line 1:
ORA-02292: integrity constraint (BIBLIO.EMPRUNT_EXEMPLAIRE_FK) violated - child record found
```

C'est voulu : on ne veut pas effacer l'historique des prêts en retirant un livre du catalogue. Une vraie bibliothèque **désactive** plutôt un livre (une colonne `retire_le DATE`, par exemple) qu'elle ne le supprime.

<div class="box tp" markdown="1">
TP guidé 2 — Une journée au guichet

1. Repartez de zéro, puis insérez un nouveau livre de votre choix et deux exemplaires.
2. Enregistrez le retour de l'emprunt 9 (*Le Petit Prince*, Fatou Traoré) avec la date du 10 décembre 2026, sans valider.
3. Ouvrez une **deuxième** session SQL*Plus et vérifiez que l'emprunt 9 n'y est **pas** encore rendu.
4. Validez dans la première session (`COMMIT`), puis relancez la requête dans la deuxième.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Ajoutez un quatrième exemplaire de Germinal, `GER-004`.
2. ★ Que se passe-t-il si l'on supprime la personne 1, Awa Koné ? Prévoyez le code d'erreur avant d'essayer.
3. ★★ Prolongez de 7 jours l'emprunt 10, à condition qu'il soit encore en cours ; vérifiez, puis annulez.
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★ — Une nouvelle inscription

Paul N'Guessan (personne 8) s'inscrit à la bibliothèque le 10 décembre 2026 : créez sa carte `C-007`, vérifiez avec une requête qui affiche son nom et son numéro de carte, et validez.
</div>

<div class="box retenir" markdown="1">
À retenir

- `INSERT INTO t (colonnes) VALUES (…)`, `UPDATE t SET … WHERE …`, `DELETE FROM t WHERE …`.
- Toujours un `WHERE` dans `UPDATE` et `DELETE` ; lisez le nombre de lignes touchées.
- `COMMIT` valide, `ROLLBACK` annule ; une instruction `CREATE`/`ALTER`/`DROP` valide implicitement.
- Le message d'erreur nomme la contrainte violée : ORA-00001, ORA-02290, ORA-02291, ORA-02292.
</div>

# Interroger une table : SELECT, WHERE, ORDER BY {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- choisir les colonnes et les lignes d'une table, et les trier ;
- filtrer avec `LIKE`, `BETWEEN`, `IN` et `IS NULL` ;
- calculer avec les fonctions de texte et de date, et avec `CASE` ;
- limiter le nombre de lignes et éliminer les doublons.
</div>

<div class="box clair" markdown="1">
En clair

Une requête `SELECT` ne modifie rien : elle **fabrique un tableau** à partir des tables. Elle se lit presque comme une phrase : « sélectionne le titre et l'année, dans la table des livres, pour les contes parus après 1900, triés par année ».
</div>

## Tout voir, puis choisir

`SELECT *` affiche toutes les colonnes. Pratique pour découvrir une table, à éviter dans un programme : la requête change de sens si l'on ajoute une colonne.

```sql
SELECT * FROM livre ORDER BY id;
```

<p class="res">Résultat</p>

```text
  ID ISBN          TITRE                            AUTEUR                   GENRE    ANNEE
---- ------------- -------------------------------- ------------------------ -------- -----
   1 9782070360024 L'Étranger                       Albert Camus             roman     1942
   2 9782253004226 Germinal                         Émile Zola               roman     1885
   3 9782070408504 Candide                          Voltaire                 conte     1759
   4 9782070413119 Le Petit Prince                  Antoine de Saint-Exupéry conte     1943
   5 9782000000051 Les Misérables                   Victor Hugo              roman     1862
   6 9782000000068 La Peste                         Albert Camus             roman     1947
   7 9782000000075 L'Enfant noir                    Camara Laye              roman     1953
   8 9782000000082 Les Soleils des indépendances    Ahmadou Kourouma         roman     1968
   9 9782000000099 Une si longue lettre             Mariama Bâ               roman     1979
  10 9782000000105 Les Contes d'Amadou Koumba       Birago Diop              conte     1947
  11 9782000000112 Les Fleurs du mal                Charles Baudelaire       poésie    1857
  12 9782000000129 Cahier d'un retour au pays natal Aimé Césaire             poésie    1939

12 rows selected.
```

## Filtrer les lignes

`WHERE` garde les lignes pour lesquelles la condition est vraie ; `AND`, `OR` et `NOT` combinent les conditions.

```sql
SELECT titre, auteur, annee
FROM livre
WHERE genre = 'conte' AND annee > 1900;
```

<p class="res">Résultat</p>

```text
TITRE                            AUTEUR                   ANNEE
-------------------------------- ------------------------ -----
Le Petit Prince                  Antoine de Saint-Exupéry  1943
Les Contes d'Amadou Koumba       Birago Diop               1947

2 rows selected.
```

`LIKE` compare à un **motif** : `%` remplace n'importe quelle suite de caractères, `_` un seul caractère.

```sql
SELECT titre
FROM livre
WHERE titre LIKE 'Les %'
ORDER BY titre;
```

<p class="res">Résultat</p>

```text
TITRE
--------------------------------
Les Contes d'Amadou Koumba
Les Fleurs du mal
Les Misérables
Les Soleils des indépendances

4 rows selected.
```

`BETWEEN a AND b` (bornes incluses) et `IN (…)` (une liste de valeurs) raccourcissent les conditions ; `ORDER BY … DESC` trie dans l'ordre décroissant.

```sql
SELECT titre, genre, annee
FROM livre
WHERE annee BETWEEN 1940 AND 1960
  AND genre IN ('roman', 'conte')
ORDER BY annee DESC;
```

<p class="res">Résultat</p>

```text
TITRE                            GENRE    ANNEE
-------------------------------- -------- -----
L'Enfant noir                    roman     1953
La Peste                         roman     1947
Les Contes d'Amadou Koumba       conte     1947
Le Petit Prince                  conte     1943
L'Étranger                       roman     1942

5 rows selected.
```

## Les valeurs absentes

Un emprunt en cours n'a pas de date de retour : la colonne `retour` contient `NULL`, c'est-à-dire « pas de valeur ». On le teste avec `IS NULL` :

```sql
SELECT id, debut, fin_prevue, retour
FROM emprunt
WHERE retour IS NULL
ORDER BY fin_prevue;
```

<p class="res">Résultat</p>

```text
  ID DEBUT      FIN_PREVUE RETOUR
---- ---------- ---------- ----------
   7 2026-11-02 2026-11-23 (null)
   8 2026-11-10 2026-12-01 (null)
   9 2026-11-15 2026-12-06 (null)
  10 2026-11-20 2026-12-11 (null)
  11 2026-11-25 2026-12-16 (null)
  12 2026-12-01 2026-12-22 (null)
  13 2026-12-02 2026-12-23 (null)
  14 2026-12-05 2026-12-26 (null)

8 rows selected.
```

<div class="box piege" markdown="1">
Piège : `= NULL` ne trouve jamais rien

`NULL` veut dire « inconnu ». « Inconnu = inconnu » n'est pas vrai, c'est… inconnu. La condition `retour = NULL` n'est donc vraie pour **aucune** ligne, et Oracle ne signale aucune erreur :

```sql
SELECT id FROM emprunt WHERE retour = NULL;
```

<p class="res">Résultat</p>

```text
no rows selected
```

Pour tester une valeur absente : `IS NULL` et `IS NOT NULL`, toujours.
</div>

## Calculer

Les fonctions de texte transforment une valeur ; `AS` donne un nom à la colonne calculée.

```sql
SELECT titre, LENGTH(titre) AS longueur, UPPER(auteur) AS auteur
FROM livre
WHERE genre = 'poésie';
```

<p class="res">Résultat</p>

```text
TITRE                              LONGUEUR AUTEUR
-------------------------------- ---------- ------------------------
Les Fleurs du mal                        17 CHARLES BAUDELAIRE
Cahier d'un retour au pays natal         32 AIMÉ CÉSAIRE

2 rows selected.
```

Avec les dates, on compte en **jours** : `fin_prevue - debut` donne le nombre de jours entre deux dates, `date + 7` la date une semaine plus tard. `TO_CHAR` met une date en forme, `ADD_MONTHS` ajoute des mois.

```sql
SELECT id,
       debut,
       fin_prevue - debut             AS duree,
       TO_CHAR(debut, 'DD/MM/YYYY')   AS debut_fr,
       ADD_MONTHS(debut, 1)           AS un_mois_apres
FROM emprunt
WHERE id <= 3;
```

<p class="res">Résultat</p>

```text
  ID DEBUT           DUREE DEBUT_FR   UN_MOIS_AP
---- ---------- ---------- ---------- ----------
   1 2026-09-01         21 01/09/2026 2026-10-01
   2 2026-09-05         21 05/09/2026 2026-10-05
   3 2026-09-15         21 15/09/2026 2026-10-15

3 rows selected.
```

## Calculer l'état d'un emprunt

Voici la requête la plus importante du chapitre : elle **calcule** l'état de chaque emprunt, exactement comme la méthode `etat(LocalDate)` de la classe `Emprunt` dans le tome UML. `CASE` choisit une valeur selon des conditions, testées dans l'ordre ; `NVL(x, y)` remplace un `NULL` par `y`. La table `horloge` fournit « aujourd'hui » ; `CROSS JOIN` l'accole à chaque emprunt (elle n'a qu'une ligne, le chapitre 4 explique les jointures).

```sql
SELECT e.id,
       e.fin_prevue,
       NVL(TO_CHAR(e.retour), 'pas rendu') AS retour,
       CASE
           WHEN e.retour IS NOT NULL   THEN 'RENDU'
           WHEN e.fin_prevue < h.aujourdhui THEN 'EN_RETARD'
           ELSE 'EN_COURS'
       END AS etat
FROM emprunt e CROSS JOIN horloge h
ORDER BY e.id;
```

<p class="res">Résultat</p>

```text
  ID FIN_PREVUE RETOUR     ETAT
---- ---------- ---------- ----------
   1 2026-09-22 2026-09-20 RENDU
   2 2026-09-26 2026-10-01 RENDU
   3 2026-10-06 2026-10-06 RENDU
   4 2026-10-22 2026-10-20 RENDU
   5 2026-10-31 2026-11-12 RENDU
   6 2026-11-05 2026-11-03 RENDU
   7 2026-11-23 pas rendu  EN_RETARD
   8 2026-12-01 pas rendu  EN_RETARD
   9 2026-12-06 pas rendu  EN_RETARD
  10 2026-12-11 pas rendu  EN_COURS
  11 2026-12-16 pas rendu  EN_COURS
  12 2026-12-22 pas rendu  EN_COURS
  13 2026-12-23 pas rendu  EN_COURS
  14 2026-12-26 pas rendu  EN_COURS
  15 2026-12-29 2026-12-09 RENDU

15 rows selected.
```

Trois emprunts en retard (7, 8 et 9), cinq en cours, sept rendus : aucune colonne `etat` n'était nécessaire.

## Limiter et dédoublonner

`FETCH FIRST n ROWS ONLY`, placé après `ORDER BY`, garde les `n` premières lignes : ici, les trois livres les plus anciens.

```sql
SELECT titre, annee
FROM livre
ORDER BY annee
FETCH FIRST 3 ROWS ONLY;
```

<p class="res">Résultat</p>

```text
TITRE                            ANNEE
-------------------------------- -----
Candide                           1759
Les Fleurs du mal                 1857
Les Misérables                    1862

3 rows selected.
```

<div class="box clair" markdown="1">
Selon la version

`FETCH FIRST` existe depuis Oracle 12c. Dans les bases plus anciennes, on écrit une sous-requête triée filtrée par la pseudo-colonne `ROWNUM` ; vous la croiserez souvent dans du code existant.
</div>

`DISTINCT` supprime les lignes en double du résultat : la requête suivante donne les trois genres présents, `conte`, `poésie` et `roman`, chacun une seule fois.

```sql
SELECT DISTINCT genre FROM livre ORDER BY genre;
```

<div class="box tp" markdown="1">
TP guidé 3 — Explorer le catalogue

1. Affichez les livres parus au XX<sup>e</sup> siècle (`BETWEEN 1901 AND 2000`), du plus récent au plus ancien.
2. Affichez les titres qui contiennent le mot « lettre » ou « Prince ».
3. Affichez les emprunts **rendus en retard** : la date de retour est postérieure à la date de fin prévue.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Les livres d'Albert Camus, du plus récent au plus ancien.
2. ★★ Les titres de plus de 20 caractères, en majuscules, avec leur longueur, du plus long au plus court.
3. ★ Pourquoi `WHERE retour = NULL` ne renvoie-t-il aucune ligne, alors que huit emprunts ne sont pas rendus ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — Les plus gros retards

Pour chaque emprunt, calculez le nombre de jours de retard : la date de retour (ou, s'il n'est pas rendu, aujourd'hui) moins la date de fin prévue, et 0 si l'emprunt n'est pas en retard (indice : `GREATEST`). Affichez les cinq plus gros retards.
</div>

<div class="box retenir" markdown="1">
À retenir

- `SELECT colonnes FROM table WHERE condition ORDER BY colonnes` ; `AS` nomme une colonne calculée.
- `LIKE '%…'`, `BETWEEN … AND …` (bornes incluses), `IN (…)`.
- `NULL` se teste avec `IS NULL` ; `NVL` remplace un `NULL`.
- Les dates se soustraient en jours ; `CASE WHEN … THEN … ELSE … END` choisit une valeur.
- `FETCH FIRST n ROWS ONLY` (12c et plus) ; `DISTINCT` supprime les doublons.
</div>

# Les jointures : relier les tables {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- relier deux tables, puis cinq, par leurs clés ;
- garder les lignes sans correspondance avec la jointure externe ;
- trouver ce qui **manque** (les personnes qui ne sont pas membres) ;
- reconnaître l'ancienne notation Oracle `(+)`.
</div>

<div class="box clair" markdown="1">
En clair

Un emprunt ne contient que des numéros : `exemplaire_id = 4`, `membre_id = 1`. Pour lire « Awa Koné a emprunté Germinal », il faut **suivre** ces numéros jusqu'aux tables `exemplaire`, `livre`, `membre` et `personne`. C'est le rôle de la **jointure** : elle accole les lignes de deux tables qui se correspondent.
</div>

## La jointure interne

`JOIN … ON condition` accole à chaque exemplaire la ligne du livre dont l'`id` est égal à son `livre_id`. Les lettres `x` et `l` sont des **alias** : des noms courts pour les tables.

```sql
SELECT x.code_barre, l.titre
FROM exemplaire x
JOIN livre l ON l.id = x.livre_id
WHERE l.genre = 'conte'
ORDER BY x.code_barre;
```

<p class="res">Résultat</p>

```text
CODE_BARRE TITRE
---------- --------------------------------
AMA-001    Les Contes d'Amadou Koumba
CAN-001    Candide
PPR-001    Le Petit Prince
PPR-002    Le Petit Prince

4 rows selected.
```

Une jointure suit les associations du modèle UML, une par une. Pour afficher les emprunts en cours avec le nom du membre et le titre du livre, on traverse cinq tables :

```sql
SELECT p.nom, l.titre, e.fin_prevue
FROM emprunt e
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
JOIN membre m     ON m.id = e.membre_id
JOIN personne p   ON p.id = m.personne_id
WHERE e.retour IS NULL
ORDER BY e.fin_prevue;
```

<p class="res">Résultat</p>

```text
NOM              TITRE                            FIN_PREVUE
---------------- -------------------------------- ----------
Aminata Diallo   Une si longue lettre             2026-11-23
Awa Koné         Germinal                         2026-12-01
Fatou Traoré     Le Petit Prince                  2026-12-06
Koffi Yao        Les Soleils des indépendances    2026-12-11
Jean Kouassi     Candide                          2026-12-16
Aminata Diallo   Germinal                         2026-12-22
Fatou Traoré     Germinal                         2026-12-23
Awa Koné         L'Enfant noir                    2026-12-26

8 rows selected.
```

Chaque `JOIN` correspond à une flèche du diagramme de classes : emprunt → exemplaire → livre, emprunt → membre → personne.

## La jointure externe

La jointure interne ne garde que les lignes qui ont un partenaire. *Les Fleurs du mal* n'a aucun exemplaire : une jointure interne le ferait disparaître. `LEFT JOIN` garde **toutes** les lignes de la table de gauche, et met `NULL` là où il n'y a pas de partenaire :

```sql
SELECT l.titre, x.code_barre
FROM livre l
LEFT JOIN exemplaire x ON x.livre_id = l.id
WHERE l.genre = 'poésie'
ORDER BY l.titre;
```

<p class="res">Résultat</p>

```text
TITRE                            CODE_BARRE
-------------------------------- ----------
Cahier d'un retour au pays natal CAH-001
Les Fleurs du mal                (null)

2 rows selected.
```

En filtrant ensuite les lignes **sans** partenaire, on trouve ce qui manque : les personnes qui ne sont pas membres. C'est une **anti-jointure**.

```sql
SELECT p.nom
FROM personne p
LEFT JOIN membre m ON m.personne_id = p.id
WHERE m.id IS NULL
ORDER BY p.nom;
```

<p class="res">Résultat</p>

```text
NOM
----------------
Marie Konan
Paul N'Guessan

2 rows selected.
```

Marie Konan n'est pas membre (elle est bibliothécaire), Paul N'Guessan n'a encore aucun rôle.

<div class="box piege" markdown="1">
Piège : filtrer la table de droite dans le `WHERE`

Dans un `LEFT JOIN`, une condition sur la table de **droite** écrite dans le `WHERE` (par exemple `WHERE x.code_barre LIKE 'C%'`) élimine les lignes complétées par `NULL`, et la jointure externe redevient interne sans prévenir. Une condition qui doit seulement choisir le partenaire se met dans le `ON`.
</div>

## L'ancienne notation Oracle

Oracle n'accepte la syntaxe `JOIN … ON` que depuis sa version 9i (2001). Auparavant, on écrivait les jointures dans le `WHERE`, et l'on marquait le côté facultatif d'une jointure externe par `(+)`. Même résultat que plus haut :

```sql
-- Même requête que 03-left, avec l'ancienne notation Oracle (+)
SELECT l.titre, x.code_barre
FROM livre l, exemplaire x
WHERE x.livre_id (+) = l.id
  AND l.genre = 'poésie'
ORDER BY l.titre;
```

<p class="res">Résultat</p>

```text
TITRE                            CODE_BARRE
-------------------------------- ----------
Cahier d'un retour au pays natal CAH-001
Les Fleurs du mal                (null)

2 rows selected.
```

Vous la rencontrerez dans beaucoup de bases existantes. Pour du code nouveau, préférez `JOIN … ON` : la condition de jointure y est séparée des filtres, et l'on ne risque pas d'oublier un `(+)`.

## Une table jointe à elle-même

Rien n'interdit de joindre une table à elle-même, avec deux alias. Les paires de livres d'un même auteur (`b.id > a.id` évite d'avoir chaque paire deux fois, et un livre avec lui-même) :

```sql
SELECT a.titre AS livre_1, b.titre AS livre_2, a.auteur
FROM livre a
JOIN livre b ON b.auteur = a.auteur AND b.id > a.id;
```

<p class="res">Résultat</p>

```text
LIVRE_1          LIVRE_2          AUTEUR
---------------- ---------------- ------------------------
L'Étranger       La Peste         Albert Camus

1 row selected.
```

<div class="box tp" markdown="1">
TP guidé 4 — Suivre les flèches

1. Affichez chaque exemplaire avec le titre et l'auteur de son livre, triés par code-barre.
2. Ajoutez une jointure externe vers `emprunt` limitée aux emprunts en cours (condition `e.retour IS NULL` dans le `ON`) : les exemplaires dont l'emprunt est `NULL` sont disponibles.
3. Affichez les bibliothécaires avec leur nom (jointure `bibliothecaire` → `personne`).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Dans la requête `03-left`, que donnerait `JOIN` à la place de `LEFT JOIN` ?
2. ★ Affichez les personnes qui sont à la fois membre et bibliothécaire, avec leur numéro de carte et leur matricule.
3. ★★ Affichez l'historique de l'exemplaire GER-001 : date de début, date de retour et nom de l'emprunteur.
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — La liste des réservations

Affichez toutes les réservations avec le nom du membre, le titre du livre, la date et l'état, de la plus ancienne à la plus récente.
</div>

<div class="box retenir" markdown="1">
À retenir

- `FROM a JOIN b ON b.cle = a.cle` : une jointure suit une association du modèle.
- `LEFT JOIN` garde toutes les lignes de gauche ; `WHERE droite.id IS NULL` trouve ce qui manque.
- Une condition sur la table facultative se met dans le `ON`, pas dans le `WHERE`.
- La notation `(+)` est l'ancienne syntaxe Oracle : à lire, pas à écrire.
</div>

# Regrouper et imbriquer : GROUP BY et sous-requêtes {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- compter, additionner et chercher le minimum ou le maximum ;
- regrouper les lignes avec `GROUP BY`, et filtrer les groupes avec `HAVING` ;
- écrire des sous-requêtes avec `IN`, `EXISTS` et `WITH` ;
- éviter le piège de `NOT IN` face à un `NULL`.
</div>

<div class="box clair" markdown="1">
En clair

Jusqu'ici, une ligne du résultat correspondait à une ligne d'une table. Les **fonctions d'agrégat** font l'inverse : elles résument **plusieurs lignes en une seule** (« combien d'emprunts ? »). Et une **sous-requête** est une requête rangée à l'intérieur d'une autre, comme une question posée pour répondre à une autre question.
</div>

## Résumer une table

`COUNT(*)` compte les lignes ; `COUNT(colonne)` compte les valeurs **non nulles** ; `MIN`, `MAX`, `SUM` et `AVG` font ce que leur nom indique.

```sql
SELECT COUNT(*)      AS emprunts,
       COUNT(retour) AS rendus,
       MIN(debut)    AS premier,
       MAX(debut)    AS dernier
FROM emprunt;
```

<p class="res">Résultat</p>

```text
  EMPRUNTS     RENDUS PREMIER    DERNIER
---------- ---------- ---------- ----------
        15          7 2026-09-01 2026-12-08

1 row selected.
```

Quinze emprunts, sept rendus : `COUNT(retour)` a ignoré les huit `NULL`.

## Regrouper

`GROUP BY genre` fabrique un groupe par genre, et les agrégats se calculent **dans chaque groupe** :

```sql
SELECT genre, COUNT(*) AS livres, MIN(annee) AS plus_ancien
FROM livre
GROUP BY genre
ORDER BY livres DESC;
```

<p class="res">Résultat</p>

```text
GENRE        LIVRES PLUS_ANCIEN
-------- ---------- -----------
roman             7        1862
conte             3        1759
poésie            2        1857

3 rows selected.
```

`HAVING` filtre les **groupes**, comme `WHERE` filtre les lignes. Les membres qui ont emprunté au moins trois fois :

```sql
SELECT p.nom, COUNT(*) AS emprunts
FROM emprunt e
JOIN membre m   ON m.id = e.membre_id
JOIN personne p ON p.id = m.personne_id
GROUP BY p.nom
HAVING COUNT(*) >= 3
ORDER BY emprunts DESC, p.nom;
```

<p class="res">Résultat</p>

```text
NOM                EMPRUNTS
---------------- ----------
Awa Koné                  4
Aminata Diallo            3
Jean Kouassi              3
Koffi Yao                 3

4 rows selected.
```

<div class="box piege" markdown="1">
Piège : une colonne ni groupée ni agrégée

Dans une requête avec `GROUP BY`, chaque colonne du `SELECT` doit être soit dans le `GROUP BY`, soit dans un agrégat. `SELECT genre, titre, COUNT(*) FROM livre GROUP BY genre` est refusé (ORA-00979) : quel titre afficher pour un groupe de sept romans ? De même, `WHERE COUNT(*) > 2` est impossible : `WHERE` agit avant le regroupement, c'est le travail de `HAVING`.
</div>

## Les sous-requêtes

Une sous-requête dans un `IN` fournit une liste de valeurs. Les livres jamais empruntés : ceux dont l'`id` n'est pas dans la liste des livres empruntés.

```sql
-- Les livres jamais empruntés
SELECT titre
FROM livre
WHERE id NOT IN (SELECT x.livre_id
                 FROM exemplaire x JOIN emprunt e ON e.exemplaire_id = x.id)
ORDER BY titre;
```

<p class="res">Résultat</p>

```text
TITRE
--------------------------------
La Peste
Les Contes d'Amadou Koumba
Les Fleurs du mal

3 rows selected.
```

`EXISTS (sous-requête)` est vrai si la sous-requête renvoie au moins une ligne. La sous-requête peut citer la ligne en cours de la requête principale (ici `l.id`) : on dit qu'elle est **corrélée**. Les livres dont **tous** les exemplaires sont prêtés se lisent « il existe un exemplaire, et il n'existe aucun exemplaire sans emprunt en cours » :

```sql
-- Les livres dont tous les exemplaires sont prêtés
SELECT l.titre
FROM livre l
WHERE EXISTS (SELECT 1 FROM exemplaire x WHERE x.livre_id = l.id)
  AND NOT EXISTS (SELECT 1
                  FROM exemplaire x
                  WHERE x.livre_id = l.id
                    AND NOT EXISTS (SELECT 1 FROM emprunt e
                                    WHERE e.exemplaire_id = x.id AND e.retour IS NULL))
ORDER BY l.titre;
```

<p class="res">Résultat</p>

```text
TITRE
--------------------------------
Candide
Germinal
Les Soleils des indépendances
Une si longue lettre

4 rows selected.
```

Une sous-requête qui renvoie une seule valeur, dite **scalaire**, peut même servir de colonne :

```sql
SELECT l.titre,
       (SELECT COUNT(*) FROM exemplaire x WHERE x.livre_id = l.id) AS exemplaires
FROM livre l
WHERE l.genre = 'roman'
ORDER BY exemplaires DESC, l.titre;
```

<p class="res">Résultat</p>

```text
TITRE                            EXEMPLAIRES
-------------------------------- -----------
Germinal                                   3
L'Enfant noir                              2
L'Étranger                                 2
La Peste                                   1
Les Misérables                             1
Les Soleils des indépendances              1
Une si longue lettre                       1

7 rows selected.
```

## Nommer une étape avec `WITH`

Quand une requête se complique, `WITH` nomme une étape intermédiaire, que la suite utilise comme une table. Le nombre d'emprunts en cours de chaque membre :

```sql
WITH en_cours AS (
    SELECT membre_id, COUNT(*) AS nb
    FROM emprunt
    WHERE retour IS NULL
    GROUP BY membre_id
)
SELECT p.nom, c.nb
FROM en_cours c
JOIN membre m   ON m.id = c.membre_id
JOIN personne p ON p.id = m.personne_id
ORDER BY c.nb DESC, p.nom;
```

<p class="res">Résultat</p>

```text
NOM                      NB
---------------- ----------
Aminata Diallo            2
Awa Koné                  2
Fatou Traoré              2
Jean Kouassi              1
Koffi Yao                 1

5 rows selected.
```

La requête se lit de haut en bas : d'abord « les emprunts en cours par membre », ensuite « avec le nom ».

## Le piège de `NOT IN`

```sql
SELECT COUNT(*) AS livres FROM livre WHERE annee NOT IN (1942, 1947);
SELECT COUNT(*) AS livres FROM livre WHERE annee NOT IN (1942, 1947, NULL);
```

<p class="res">Résultat</p>

```text
    LIVRES
----------
         9

1 row selected.

    LIVRES
----------
         0

1 row selected.
```

Neuf livres ne sont parus ni en 1942 ni en 1947… mais dès qu'un `NULL` entre dans la liste, il n'y en a plus aucun ! `annee NOT IN (1942, 1947, NULL)` signifie `annee <> 1942 AND annee <> 1947 AND annee <> NULL`, et la dernière comparaison n'est jamais vraie (chapitre 3). Le danger est réel avec une sous-requête : `NOT IN (SELECT colonne …)` ne renvoie plus rien dès que la colonne contient un seul `NULL`. `NOT EXISTS` n'a pas ce défaut.

<div class="box tp" markdown="1">
TP guidé 5 — Les chiffres du mois

1. Comptez les emprunts commencés en novembre 2026 (`debut BETWEEN DATE '2026-11-01' AND DATE '2026-11-30'`).
2. Comptez les exemplaires de chaque livre (jointure, `GROUP BY l.titre`), puis gardez ceux qui en ont plus d'un.
3. Réécrivez la requête `04-not-in` avec `NOT EXISTS`, et vérifiez qu'elle donne les trois mêmes livres.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Les auteurs présents avec plus d'un livre.
2. ★★ Les membres qui n'ont jamais emprunté (numéro de carte).
3. ★★ Expliquez pourquoi `NOT IN (1942, 1947, NULL)` ne renvoie aucune ligne, et donnez une façon sûre d'écrire « les livres qui ne sont dans aucune liste ».
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★ — La durée réelle des prêts

Pour les emprunts rendus, calculez par genre la durée moyenne du prêt (retour moins début), arrondie à une décimale, et le nombre d'emprunts rendus.
</div>

<div class="box retenir" markdown="1">
À retenir

- `COUNT(*)` compte les lignes, `COUNT(col)` les valeurs non nulles ; `SUM`, `AVG`, `MIN`, `MAX`.
- `GROUP BY` regroupe ; `HAVING` filtre les groupes ; toute colonne du `SELECT` est groupée ou agrégée.
- `IN (sous-requête)`, `EXISTS` (souvent corrélée), sous-requête scalaire, `WITH` pour nommer une étape.
- `NOT IN` + `NULL` = aucune ligne : préférez `NOT EXISTS`.
</div>

# Les fonctions analytiques : classer sans regrouper {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- numéroter et classer des lignes avec `ROW_NUMBER`, `RANK` et `DENSE_RANK` ;
- comparer une ligne à la précédente avec `LAG` ;
- calculer un cumul et une part du total ;
- garder « le dernier de chaque groupe ».
</div>

<div class="box clair" markdown="1">
En clair

`GROUP BY` résume : sept romans deviennent une ligne. Une **fonction analytique** calcule aussi sur un groupe de lignes, mais **garde toutes les lignes** : chaque emprunt reste visible, avec en plus son rang parmi les emprunts du même membre. Le groupe s'appelle une **fenêtre**, décrite par `OVER (…)`.
</div>

## Numéroter

`OVER (PARTITION BY membre_id ORDER BY debut)` : pour chaque membre séparément, les emprunts dans l'ordre chronologique. `ROW_NUMBER` les numérote 1, 2, 3…

```sql
SELECT membre_id, id AS emprunt, debut,
       ROW_NUMBER() OVER (PARTITION BY membre_id ORDER BY debut) AS rang
FROM emprunt
WHERE membre_id IN (1, 4)
ORDER BY membre_id, debut;
```

<p class="res">Résultat</p>

```text
 MEMBRE_ID    EMPRUNT DEBUT            RANG
---------- ---------- ---------- ----------
         1          1 2026-09-01          1
         1          4 2026-10-01          2
         1          8 2026-11-10          3
         1         14 2026-12-05          4
         4          5 2026-10-10          1
         4         11 2026-11-25          2
         4         15 2026-12-08          3

7 rows selected.
```

## Classer, avec ou sans ex æquo

`RANK` et `DENSE_RANK` donnent le même rang aux ex æquo ; ils diffèrent **après** : `RANK` saute les places occupées (1, 2, 2, 4), `DENSE_RANK` non (1, 2, 2, 3). Le classement des livres les plus empruntés :

```sql
SELECT l.titre, COUNT(*) AS emprunts,
       RANK()       OVER (ORDER BY COUNT(*) DESC) AS rang,
       DENSE_RANK() OVER (ORDER BY COUNT(*) DESC) AS rang_dense
FROM emprunt e
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
GROUP BY l.titre
ORDER BY emprunts DESC, l.titre;
```

<p class="res">Résultat</p>

```text
TITRE                              EMPRUNTS       RANG RANG_DENSE
-------------------------------- ---------- ---------- ----------
Germinal                                  5          1          1
L'Enfant noir                             2          2          2
Le Petit Prince                           2          2          2
Cahier d'un retour au pays natal          1          4          3
Candide                                   1          4          3
L'Étranger                                1          4          3
Les Misérables                            1          4          3
Les Soleils des indépendances             1          4          3
Une si longue lettre                      1          4          3

9 rows selected.
```

Une fonction analytique peut s'appliquer à un agrégat : ici, `RANK() OVER (ORDER BY COUNT(*) DESC)` classe les groupes produits par `GROUP BY`.

## Comparer à la ligne précédente

`LAG(colonne)` lit la valeur de la ligne **précédente** dans la fenêtre (`LEAD`, la suivante). Combien de jours chaque exemplaire est-il resté sur l'étagère entre deux prêts ?

```sql
SELECT exemplaire_id, debut, retour,
       LAG(retour) OVER (PARTITION BY exemplaire_id ORDER BY debut) AS retour_precedent,
       debut - LAG(retour) OVER (PARTITION BY exemplaire_id ORDER BY debut) AS jours_sur_etagere
FROM emprunt
WHERE exemplaire_id IN (3, 7, 11)
ORDER BY exemplaire_id, debut;
```

<p class="res">Résultat</p>

```text
EXEMPLAIRE_ID DEBUT      RETOUR     RETOUR_PRE JOURS_SUR_ETAGERE
------------- ---------- ---------- ---------- -----------------
            3 2026-09-01 2026-09-20 (null)     (null)
            3 2026-10-15 2026-11-03 2026-09-20                25
            3 2026-12-01 (null)     2026-11-03                28
            7 2026-09-05 2026-10-01 (null)     (null)
            7 2026-11-15 (null)     2026-10-01                45
           11 2026-09-15 2026-10-06 (null)     (null)
           11 2026-12-05 (null)     2026-10-06                60

7 rows selected.
```

La première ligne de chaque exemplaire n'a pas de précédente : `LAG` y renvoie `NULL`, et le calcul aussi.

## Cumuler

`SUM(…) OVER (ORDER BY …)` additionne de la première ligne jusqu'à la ligne en cours : un **cumul**. Le nombre d'emprunts par mois, et le total depuis septembre :

```sql
SELECT TO_CHAR(debut, 'YYYY-MM') AS mois,
       COUNT(*) AS emprunts,
       SUM(COUNT(*)) OVER (ORDER BY TO_CHAR(debut, 'YYYY-MM')) AS cumul
FROM emprunt
GROUP BY TO_CHAR(debut, 'YYYY-MM')
ORDER BY mois;
```

<p class="res">Résultat</p>

```text
MOIS      EMPRUNTS      CUMUL
------- ---------- ----------
2026-09          3          3
2026-10          3          6
2026-11          5         11
2026-12          4         15

4 rows selected.
```

## Le dernier de chaque groupe

Problème classique : le **dernier** emprunt de chaque membre. On numérote les emprunts de chaque membre du plus récent au plus ancien, puis on garde le numéro 1 :

```sql
SELECT membre_id, emprunt, debut
FROM (SELECT membre_id, id AS emprunt, debut,
             ROW_NUMBER() OVER (PARTITION BY membre_id ORDER BY debut DESC) AS rang
      FROM emprunt)
WHERE rang = 1
ORDER BY membre_id;
```

<p class="res">Résultat</p>

```text
 MEMBRE_ID    EMPRUNT DEBUT
---------- ---------- ----------
         1         14 2026-12-05
         2         10 2026-11-20
         3         12 2026-12-01
         4         15 2026-12-08
         5         13 2026-12-02

5 rows selected.
```

<div class="box piege" markdown="1">
Piège : filtrer sur une fonction analytique

Les fonctions analytiques sont calculées **après** le `WHERE` : `WHERE ROW_NUMBER() OVER (…) = 1` est refusé (ORA-30483). On calcule le rang dans une sous-requête, puis on filtre à l'extérieur. (Le membre 6, qui n'a jamais emprunté, n'apparaît pas.)
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Le palmarès

1. Classez les membres par nombre d'emprunts avec `RANK`, puis avec `DENSE_RANK`, et comparez.
2. Gardez, pour chaque genre, le livre le plus ancien (`ROW_NUMBER` + `PARTITION BY genre`).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Dans le classement `02-rank`, quel rang `RANK` et `DENSE_RANK` donnent-ils à Candide ? Pourquoi sont-ils différents ?
2. ★★ Affichez la part de chaque genre dans le catalogue, en pourcentage arrondi à une décimale (indice : `SUM(COUNT(*)) OVER ()`, une fenêtre vide = toutes les lignes).
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Prêts courts et prêts longs

Pour chaque emprunt rendu, affichez sa durée et, à côté, la durée moyenne des prêts rendus **du même membre** (`AVG(…) OVER (PARTITION BY membre_id)`).
</div>

<div class="box retenir" markdown="1">
À retenir

- `fonction() OVER (PARTITION BY … ORDER BY …)` calcule sur une fenêtre sans supprimer de lignes.
- `ROW_NUMBER` numérote ; `RANK` saute des places après des ex æquo, `DENSE_RANK` non.
- `LAG`/`LEAD` lisent la ligne précédente/suivante ; `SUM(…) OVER (ORDER BY …)` cumule.
- Pour filtrer sur une fonction analytique : sous-requête, puis `WHERE` à l'extérieur.
</div>

# Vues, index et plans d'exécution {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- ranger une requête utile dans une **vue** ;
- comprendre à quoi sert un **index**, et lire un **plan d'exécution** ;
- créer un index, et constater qu'Oracle s'en sert ;
- produire des numéros avec une **séquence**.
</div>

<div class="box clair" markdown="1">
En clair

Une **vue** est une requête à laquelle on donne un nom : on l'interroge ensuite comme une table, sans réécrire la requête. Un **index** est comme l'index à la fin d'un livre : au lieu de lire toutes les pages pour trouver un mot, on va directement à la bonne page. Le **plan d'exécution** montre comment Oracle a décidé d'obtenir le résultat : tout lire, ou passer par un index.
</div>

## Une vue pour l'état des emprunts

Le calcul de l'état d'un emprunt (chapitre 3) servira partout. On le range une fois pour toutes dans une vue, `emprunt_etat`, avec en plus le nombre de jours de retard :

```sql
CREATE OR REPLACE VIEW emprunt_etat AS
SELECT e.id, e.exemplaire_id, e.membre_id, e.debut, e.fin_prevue, e.retour,
       CASE
           WHEN e.retour IS NOT NULL        THEN 'RENDU'
           WHEN e.fin_prevue < h.aujourdhui THEN 'EN_RETARD'
           ELSE 'EN_COURS'
       END AS etat,
       GREATEST(0, NVL(e.retour, h.aujourdhui) - e.fin_prevue) AS jours_retard
FROM emprunt e CROSS JOIN horloge h;

SELECT id, etat, jours_retard FROM emprunt_etat WHERE etat <> 'RENDU' ORDER BY id;
```

<p class="res">Résultat</p>

```text
View created.

  ID ETAT       JOURS_RETARD
---- ---------- ------------
   7 EN_RETARD            17
   8 EN_RETARD             9
   9 EN_RETARD             4
  10 EN_COURS              0
  11 EN_COURS              0
  12 EN_COURS              0
  13 EN_COURS              0
  14 EN_COURS              0

8 rows selected.
```

Une vue ne stocke **rien** : à chaque interrogation, Oracle exécute la requête qu'elle contient, sur les données du moment. Elle est donc toujours à jour, et c'est la bonne façon d'offrir un état « comme s'il était stocké » sans le stocker. Les retards, avec les noms, deviennent une requête simple :

```sql
SELECT p.nom, l.titre, v.jours_retard
FROM emprunt_etat v
JOIN exemplaire x ON x.id = v.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
JOIN membre m     ON m.id = v.membre_id
JOIN personne p   ON p.id = m.personne_id
WHERE v.etat = 'EN_RETARD'
ORDER BY v.jours_retard DESC;
```

<p class="res">Résultat</p>

```text
NOM              TITRE                            JOURS_RETARD
---------------- -------------------------------- ------------
Aminata Diallo   Une si longue lettre                       17
Awa Koné         Germinal                                    9
Fatou Traoré     Le Petit Prince                             4

3 rows selected.
```

## Lire un plan d'exécution

`EXPLAIN PLAN FOR requête` demande à Oracle **comment** il exécuterait la requête, sans l'exécuter ; `DBMS_XPLAN.DISPLAY` affiche le plan. Chercher un livre par son ISBN :

```sql
EXPLAIN PLAN FOR
SELECT titre FROM livre WHERE isbn = '9782253004226';

SELECT plan_table_output FROM TABLE(DBMS_XPLAN.DISPLAY(format => 'BASIC'));
```

<p class="res">Résultat</p>

```text
Explained.

PLAN_TABLE_OUTPUT
--------------------------------------------------------------------------------
Plan hash value: 898495875

-----------------------------------------------------
| Id  | Operation                   | Name          |
-----------------------------------------------------
|   0 | SELECT STATEMENT            |               |
|   1 |  TABLE ACCESS BY INDEX ROWID| LIVRE         |
|   2 |   INDEX UNIQUE SCAN         | LIVRE_ISBN_UK |
-----------------------------------------------------

9 rows selected.
```

Le plan se lit de la ligne la plus décalée vers la moins décalée : Oracle parcourt l'index `LIVRE_ISBN_UK` (créé automatiquement par la contrainte `UNIQUE`) pour trouver l'adresse de la ligne (son *rowid*), puis lit cette seule ligne dans la table.

Chercher les emprunts d'un membre, en revanche :

```sql
EXPLAIN PLAN FOR
SELECT * FROM emprunt WHERE membre_id = 1;

SELECT plan_table_output FROM TABLE(DBMS_XPLAN.DISPLAY(format => 'BASIC'));
```

<p class="res">Résultat</p>

```text
Explained.

PLAN_TABLE_OUTPUT
--------------------------------------------------------------------------------
Plan hash value: 1362202881

-------------------------------------
| Id  | Operation         | Name    |
-------------------------------------
|   0 | SELECT STATEMENT  |         |
|   1 |  TABLE ACCESS FULL| EMPRUNT |
-------------------------------------

8 rows selected.
```

`TABLE ACCESS FULL` : Oracle lit **toute** la table. Avec quinze emprunts, c'est instantané ; avec quinze millions, c'est une autre histoire.

<div class="box piege" markdown="1">
Piège : les clés étrangères ne sont pas indexées

Oracle crée un index pour chaque clé primaire et chaque contrainte `UNIQUE`, mais **pas** pour les clés étrangères. Or on cherche très souvent « les emprunts de tel membre » ou « les exemplaires de tel livre ». Pensez à indexer les clés étrangères des grosses tables.
</div>

## Créer un index

```sql
CREATE INDEX emprunt_membre_ix ON emprunt (membre_id);

EXPLAIN PLAN FOR
SELECT * FROM emprunt WHERE membre_id = 1;

SELECT plan_table_output FROM TABLE(DBMS_XPLAN.DISPLAY(format => 'BASIC'));
```

<p class="res">Résultat</p>

```text
Index created.

Explained.

PLAN_TABLE_OUTPUT
--------------------------------------------------------------------------------
Plan hash value: 1217578609

-----------------------------------------------------------------
| Id  | Operation                           | Name              |
-----------------------------------------------------------------
|   0 | SELECT STATEMENT                    |                   |
|   1 |  TABLE ACCESS BY INDEX ROWID BATCHED| EMPRUNT           |
|   2 |   INDEX RANGE SCAN                  | EMPRUNT_MEMBRE_IX |
-----------------------------------------------------------------

9 rows selected.
```

Oracle passe maintenant par l'index : `INDEX RANGE SCAN` (plusieurs lignes peuvent correspondre, ce n'est pas un index unique), puis lit les lignes trouvées (`BATCHED` : il regroupe les lectures dans la table). Sur une table aussi petite, l'optimiseur aurait aussi bien pu préférer tout lire : c'est **lui** qui choisit, d'après ce qu'il sait des données. Un index n'est pas gratuit : il accélère les lectures mais ralentit un peu chaque `INSERT`, `UPDATE` et `DELETE`, qui doit le tenir à jour.

Le dictionnaire montre les index de la table :

```sql
SELECT index_name, uniqueness
FROM user_indexes
WHERE table_name = 'EMPRUNT'
ORDER BY index_name;
```

<p class="res">Résultat</p>

```text
INDEX_NAME               UNIQUENESS
------------------------ ----------
EMPRUNT_MEMBRE_IX        NONUNIQUE
EMPRUNT_PK               UNIQUE
EMPRUNT_UN_EN_COURS_UX   UNIQUE

3 rows selected.
```

<div class="box clair" markdown="1">
Plus de détails

Le format `'BASIC'` n'affiche que les opérations ; le format par défaut (`'TYPICAL'`) ajoute le nombre de lignes estimé et le **coût** calculé par l'optimiseur. Ce livre s'en tient à `'BASIC'`, dont l'affichage ne dépend pas des statistiques de la base.
</div>

## Les séquences

Une **séquence** fournit des numéros uniques, sans doublon même si mille sessions en demandent en même temps. `NEXTVAL` donne le numéro suivant. Pour fabriquer les numéros de carte des nouveaux membres :

```sql
CREATE SEQUENCE carte_seq START WITH 7;

SELECT 'C-' || LPAD(carte_seq.NEXTVAL, 3, '0') AS nouvelle_carte FROM dual;
SELECT 'C-' || LPAD(carte_seq.NEXTVAL, 3, '0') AS nouvelle_carte FROM dual;
```

<p class="res">Résultat</p>

```text
Sequence created.

NOUVELLE_CARTE
--------------
C-007

1 row selected.

NOUVELLE_CARTE
--------------
C-008

1 row selected.
```

`dual` est une table d'Oracle à une seule ligne, utile pour calculer une valeur sans lire de vraie table. Une séquence peut laisser des **trous** (un numéro pris puis abandonné par un `ROLLBACK` est perdu) : elle garantit l'unicité, pas la continuité. Les colonnes `IDENTITY` du chapitre 1 utilisent d'ailleurs une séquence en coulisse.

<div class="box tp" markdown="1">
TP guidé 7 — Accélérer la recherche par titre

1. Affichez le plan de `SELECT * FROM livre WHERE titre = 'Germinal'`.
2. Créez un index `livre_titre_ix` sur `livre (titre)`, puis affichez de nouveau le plan.
3. Affichez le plan de `WHERE UPPER(titre) = 'GERMINAL'` : l'index sert-il encore ? (Un index sur `titre` ne sait pas chercher `UPPER(titre)` ; il faudrait un index sur l'expression, comme celui des emprunts en cours au chapitre 1.)
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Une vue prend-elle de la place sur le disque ? Pourquoi `emprunt_etat` donne-t-elle toujours l'état à jour ?
2. ★★ Pourquoi le plan de la requête par ISBN contient-il `INDEX UNIQUE SCAN`, et celui de la requête par membre `INDEX RANGE SCAN` ?
3. ★ Quelle vue du dictionnaire liste les vues de l'utilisateur ? Écrivez la requête.
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★ — La vue catalogue

Créez une vue `catalogue` qui donne, pour chaque livre, son nombre d'exemplaires et son nombre d'exemplaires **disponibles** (sans emprunt en cours), en vous appuyant sur `emprunt_etat`. Affichez les livres sans aucun exemplaire disponible.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une vue est une requête nommée ; elle ne stocke rien et est toujours à jour.
- `EXPLAIN PLAN FOR …` puis `DBMS_XPLAN.DISPLAY` : `TABLE ACCESS FULL` lit tout, `INDEX … SCAN` passe par un index.
- Clés primaires et `UNIQUE` sont indexées automatiquement, pas les clés étrangères.
- Un index accélère les lectures et ralentit un peu les écritures ; l'optimiseur décide de s'en servir.
- Une séquence donne des numéros uniques, pas forcément continus.
</div>

# PL/SQL : procédures, fonctions et triggers {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un bloc PL/SQL avec variables, conditions et exceptions ;
- ranger une règle dans une **fonction** et dans une **procédure** stockées ;
- signaler une erreur métier avec `RAISE_APPLICATION_ERROR` ;
- réagir à une modification avec un **trigger**.
</div>

<div class="box clair" markdown="1">
En clair

SQL dit **quoi** ; il ne sait pas dire « si le membre a déjà trois emprunts, refuse ; sinon, cherche un exemplaire libre ». **PL/SQL** est le langage de programmation d'Oracle : des variables, des `IF`, des boucles et des exceptions, autour d'instructions SQL. Le code PL/SQL est rangé **dans la base**, et s'exécute au plus près des données.
</div>

## Un bloc

Un bloc PL/SQL a trois parties : `DECLARE` (les variables), `BEGIN` (les instructions), `EXCEPTION` (facultative, le traitement des erreurs), et se termine par `END;`. Dans SQL*Plus, une ligne contenant seulement `/` l'exécute. `SELECT … INTO` range le résultat d'une requête dans une variable ; `DBMS_OUTPUT.PUT_LINE` affiche un texte, si l'on a tapé `SET SERVEROUTPUT ON`.

```sql
SET SERVEROUTPUT ON
DECLARE
    v_en_cours NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_en_cours FROM emprunt WHERE retour IS NULL;
    DBMS_OUTPUT.PUT_LINE('Emprunts en cours : ' || v_en_cours);
END;
/
```

<p class="res">Résultat</p>

```text
Emprunts en cours : 8

PL/SQL procedure successfully completed.
```

## Une fonction : la pénalité

La pénalité de retard du tome UML (`PolitiqueStandard` : 0,50 par jour) devient une fonction stockée, utilisable dans n'importe quelle requête :

```sql
CREATE OR REPLACE FUNCTION penalite (p_jours_retard IN NUMBER) RETURN NUMBER IS
BEGIN
    RETURN GREATEST(p_jours_retard, 0) * 0.50;
END;
/

SELECT penalite(4) AS quatre_jours, penalite(0) AS a_l_heure FROM dual;
```

<p class="res">Résultat</p>

```text
Function created.

QUATRE_JOURS  A_L_HEURE
------------ ----------
           2          0

1 row selected.
```

## Une procédure : emprunter

Certaines règles ne s'écrivent pas comme une contrainte : « pas plus de trois emprunts en cours par membre » porte sur **plusieurs lignes**, alors qu'un `CHECK` ne voit que la ligne qu'il vérifie. On l'écrit dans une **procédure**, qui reprend pas à pas `ServiceEmprunt.emprunter` du tome UML, avec les mêmes messages :

```sql
CREATE OR REPLACE PROCEDURE emprunter (p_membre_id IN NUMBER, p_livre_id IN NUMBER) IS
    c_duree       CONSTANT NUMBER := 21;
    c_max         CONSTANT NUMBER := 3;
    v_en_cours    NUMBER;
    v_exemplaire  exemplaire.id%TYPE;
    v_aujourdhui  DATE;
    v_titre       livre.titre%TYPE;
BEGIN
    SELECT aujourdhui INTO v_aujourdhui FROM horloge;

    SELECT COUNT(*) INTO v_en_cours
    FROM emprunt WHERE membre_id = p_membre_id AND retour IS NULL;
    IF v_en_cours >= c_max THEN
        RAISE_APPLICATION_ERROR(-20001, 'limite de ' || c_max || ' emprunts atteinte');
    END IF;

    BEGIN
        SELECT x.id INTO v_exemplaire
        FROM exemplaire x
        WHERE x.livre_id = p_livre_id
          AND NOT EXISTS (SELECT 1 FROM emprunt e
                          WHERE e.exemplaire_id = x.id AND e.retour IS NULL)
        ORDER BY x.code_barre
        FETCH FIRST 1 ROW ONLY;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            SELECT titre INTO v_titre FROM livre WHERE id = p_livre_id;
            RAISE_APPLICATION_ERROR(-20002, 'aucun exemplaire disponible de ' || v_titre);
    END;

    INSERT INTO emprunt (exemplaire_id, membre_id, debut, fin_prevue)
    VALUES (v_exemplaire, p_membre_id, v_aujourdhui, v_aujourdhui + c_duree);
END;
/

EXECUTE emprunter(6, 1)

SELECT e.id, x.code_barre, e.debut, e.fin_prevue
FROM emprunt e JOIN exemplaire x ON x.id = e.exemplaire_id
WHERE e.membre_id = 6;
```

Quelques nouveautés :

- `exemplaire.id%TYPE` : « le même type que la colonne `exemplaire.id` » ; si la colonne change, la variable suit ;
- `RAISE_APPLICATION_ERROR(-20001, 'message')` interrompt la procédure avec une erreur **à nous** ; les numéros de -20000 à -20999 sont réservés à cet usage ;
- `SELECT … INTO` qui ne trouve aucune ligne lève l'exception `NO_DATA_FOUND` : le bloc intérieur l'attrape et la transforme en erreur métier.

Moussa Bamba (membre 6) emprunte L'Étranger :

<p class="res">Résultat</p>

```text
Procedure created.

PL/SQL procedure successfully completed.

  ID CODE_BARRE DEBUT      FIN_PREVUE
---- ---------- ---------- ----------
 100 ETR-001    2026-12-10 2026-12-31

1 row selected.
```

L'emprunt reçoit le numéro 100, fourni par la colonne `IDENTITY`. Puis il demande Germinal, dont les trois exemplaires sont sortis :

```sql
EXECUTE emprunter(6, 2)
```

<p class="res">Résultat</p>

```text
BEGIN emprunter(6, 2); END;

*
ERROR at line 1:
ORA-20002: aucun exemplaire disponible de Germinal
ORA-06512: at "BIBLIO.EMPRUNTER", line 28
ORA-06512: at line 1
```

Les lignes `ORA-06512` donnent la **pile d'appels** : la ligne de la procédure qui a levé l'erreur, puis l'appel. Enfin Awa Koné, qui a deux emprunts en cours, emprunte La Peste (le troisième passe), puis Candide (le quatrième est refusé) :

```sql
-- Awa Koné (membre 1) a deux emprunts en cours : le troisième passe, le quatrième non.
EXECUTE emprunter(1, 6)
EXECUTE emprunter(1, 3)
```

<p class="res">Résultat</p>

```text
PL/SQL procedure successfully completed.

BEGIN emprunter(1, 3); END;

*
ERROR at line 1:
ORA-20001: limite de 3 emprunts atteinte
ORA-06512: at "BIBLIO.EMPRUNTER", line 14
ORA-06512: at line 1
```

<div class="box piege" markdown="1">
Piège : deux guichets en même temps

Si deux sessions appellent `emprunter` pour le même membre au même instant, chacune peut compter deux emprunts et accepter le sien : le membre en aura quatre. L'index unique, lui, empêche toujours de prêter deux fois le même exemplaire. Pour la limite, il faudrait verrouiller la ligne du membre au début de la procédure (`SELECT … FROM membre WHERE id = p_membre_id FOR UPDATE`), afin que la deuxième session attende la fin de la première.
</div>

## Un trigger : prévenir la réservation suivante

Un **trigger** est un bloc PL/SQL qu'Oracle exécute **automatiquement** lors d'une modification. Le tome UML (chapitre 8) prévoyait qu'au retour d'un exemplaire, la plus ancienne réservation en attente de ce livre devienne `DISPONIBLE`, avec 7 jours pour venir la retirer :

```sql
CREATE OR REPLACE TRIGGER emprunt_rendu_trg
AFTER UPDATE OF retour ON emprunt
FOR EACH ROW
WHEN (OLD.retour IS NULL AND NEW.retour IS NOT NULL)
BEGIN
    -- La première réservation en attente pour ce livre devient disponible (tome UML, chapitre 8).
    UPDATE reservation
    SET etat = 'DISPONIBLE', limite_retrait = :NEW.retour + 7
    WHERE id = (SELECT r.id
                FROM reservation r JOIN exemplaire x ON x.livre_id = r.livre_id
                WHERE x.id = :NEW.exemplaire_id AND r.etat = 'EN_ATTENTE'
                ORDER BY r.date_reservation
                FETCH FIRST 1 ROW ONLY);
END;
/

UPDATE emprunt SET retour = DATE '2026-12-10' WHERE id = 8;

SELECT id, membre_id, etat, limite_retrait FROM reservation WHERE livre_id = 2 ORDER BY id;
```

<p class="res">Résultat</p>

```text
Trigger created.

1 row updated.

  ID  MEMBRE_ID ETAT       LIMITE_RET
---- ---------- ---------- ----------
   1          4 DISPONIBLE 2026-12-17
   2          2 EN_ATTENTE (null)

2 rows selected.
```

Germinal (emprunt 8) est rendu le 10 décembre : la réservation 1 de Jean Kouassi, la plus ancienne, devient disponible jusqu'au 17 ; celle de Koffi Yao attend toujours. `:OLD` et `:NEW` désignent la ligne avant et après la modification ; la clause `WHEN` limite le trigger aux vrais retours.

<div class="box clair" markdown="1">
Java ou base de données ?

Mettre une règle dans la base la protège de **tous** les programmes, y compris d'un `UPDATE` tapé à la main ; la mettre en Java la rend plus facile à tester et à faire évoluer. En pratique : les règles d'intégrité (clés, unicité, `CHECK`) toujours dans la base ; les règles métier plutôt dans l'application, sauf besoin précis. Les triggers, invisibles quand on lit le code de l'application, sont à employer avec parcimonie.
</div>

<div class="box tp" markdown="1">
TP guidé 8 — Rendre un livre

1. Écrivez un bloc anonyme qui affiche, pour chaque emprunt en retard, le titre et le nombre de jours de retard (boucle `FOR r IN (SELECT …) LOOP … END LOOP;`).
2. Faites emprunter *Les Misérables* (livre 5) à Jean Kouassi (membre 4) avec `emprunter`, et regardez le numéro attribué au nouvel emprunt.
3. Enregistrez le retour de l'emprunt 7 (*Une si longue lettre*) par un `UPDATE`, et vérifiez qu'aucune réservation ne change : personne n'attend ce livre.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi la limite de trois emprunts ne peut-elle pas être une contrainte `CHECK` ?
2. ★★ Avec la fonction `penalite` et la date de la table `horloge`, calculez les pénalités dues par chaque membre (retards rendus et en cours), du plus gros total au plus petit.
3. ★★ Après le trigger du chapitre, on rend aussi l'emprunt 12 (GER-001), le 10 décembre. Quelle réservation change, et quelle sera sa date limite de retrait ?
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — La procédure `rendre`

Écrivez une procédure `rendre(p_emprunt_id)` qui enregistre la date du jour (table `horloge`) comme date de retour. Elle refuse un emprunt déjà rendu (erreur -20003) et un emprunt qui n'existe pas (erreur -20004). Vérifiez qu'un deuxième appel sur le même emprunt est refusé.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un bloc : `DECLARE … BEGIN … EXCEPTION … END;` puis `/` dans SQL*Plus.
- `SELECT … INTO` lit une valeur ; aucune ligne → `NO_DATA_FOUND`.
- `CREATE OR REPLACE FUNCTION` / `PROCEDURE` ; `EXECUTE proc(…)` dans SQL*Plus.
- `RAISE_APPLICATION_ERROR(-20000 à -20999, message)` signale une erreur métier.
- Un trigger `AFTER UPDATE … FOR EACH ROW` réagit à chaque ligne modifiée, avec `:OLD` et `:NEW`.
</div>

# Projet de synthèse : le tableau de bord de la bibliothèque {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- combiner jointures, regroupements, sous-requêtes et fonctions analytiques ;
- répondre aux vraies questions d'un bibliothécaire, une requête par question.
</div>

<div class="box clair" markdown="1">
En clair

Chaque matin, la bibliothécaire Marie Konan veut cinq réponses. Chacune tient en une requête, qui réutilise tout ce que vous avez appris.
</div>

## Les chiffres du jour

Une ligne, six sous-requêtes scalaires, et la table `dual` pour les porter :

```sql
SELECT (SELECT COUNT(*) FROM livre)                           AS livres,
       (SELECT COUNT(*) FROM exemplaire)                      AS exemplaires,
       (SELECT COUNT(*) FROM membre)                          AS membres,
       (SELECT COUNT(*) FROM emprunt WHERE retour IS NULL)    AS en_cours,
       (SELECT COUNT(*) FROM emprunt e CROSS JOIN horloge h
         WHERE e.retour IS NULL AND e.fin_prevue < h.aujourdhui) AS en_retard,
       (SELECT COUNT(*) FROM reservation WHERE etat = 'EN_ATTENTE') AS reservations
FROM dual;
```

<p class="res">Résultat</p>

```text
    LIVRES EXEMPLAIRES    MEMBRES   EN_COURS  EN_RETARD RESERVATIONS
---------- ----------- ---------- ---------- ---------- ------------
        12          16          6          8          3            2

1 row selected.
```

## Les relances

Les emprunts en retard, avec l'email du membre et la pénalité à ce jour : tout ce qu'il faut pour écrire les messages.

```sql
SELECT p.nom, p.email, l.titre,
       h.aujourdhui - e.fin_prevue          AS jours_retard,
       (h.aujourdhui - e.fin_prevue) * 0.50 AS penalite
FROM emprunt e
CROSS JOIN horloge h
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
JOIN membre m     ON m.id = e.membre_id
JOIN personne p   ON p.id = m.personne_id
WHERE e.retour IS NULL AND e.fin_prevue < h.aujourdhui
ORDER BY jours_retard DESC;
```

<p class="res">Résultat</p>

```text
NOM              EMAIL                TITRE                            JOURS_RETARD   PENALITE
---------------- -------------------- -------------------------------- ------------ ----------
Aminata Diallo   aminata@exemple.fr   Une si longue lettre                       17        8.5
Awa Koné         awa@exemple.fr       Germinal                                    9        4.5
Fatou Traoré     fatou@exemple.fr     Le Petit Prince                             4          2

3 rows selected.
```

## Quels genres circulent ?

Le **taux de rotation** : nombre d'emprunts divisé par nombre d'exemplaires. `COUNT(DISTINCT x.id)` évite de compter un exemplaire autant de fois qu'il a été emprunté ; `NULLIF(n, 0)` transforme un 0 en `NULL`, pour éviter une division par zéro.

```sql
SELECT l.genre,
       COUNT(DISTINCT x.id) AS exemplaires,
       COUNT(e.id)          AS emprunts,
       ROUND(COUNT(e.id) / NULLIF(COUNT(DISTINCT x.id), 0), 2) AS emprunts_par_exemplaire
FROM livre l
LEFT JOIN exemplaire x ON x.livre_id = l.id
LEFT JOIN emprunt e    ON e.exemplaire_id = x.id
GROUP BY l.genre
ORDER BY emprunts_par_exemplaire DESC NULLS LAST;
```

<p class="res">Résultat</p>

```text
GENRE    EXEMPLAIRES   EMPRUNTS EMPRUNTS_PAR_EXEMPLAIRE
-------- ----------- ---------- -----------------------
roman             11         11                       1
poésie             1          1                       1
conte              4          3                     .75

3 rows selected.
```

SQL*Plus affiche `.75` sans le zéro de tête : c'est seulement un choix d'affichage, la valeur est bien 0,75. Les contes tournent un peu moins que le reste : *Les Contes d'Amadou Koumba* n'a jamais été emprunté.

## Les livres qui manquent

Les livres sans exemplaire disponible, ou réservés par quelqu'un : la liste des achats à envisager.

```sql
WITH occupes AS (
    SELECT exemplaire_id FROM emprunt WHERE retour IS NULL
)
SELECT l.titre,
       COUNT(x.id)                                     AS exemplaires,
       COUNT(x.id) - COUNT(o.exemplaire_id)            AS disponibles,
       (SELECT COUNT(*) FROM reservation r
         WHERE r.livre_id = l.id AND r.etat = 'EN_ATTENTE') AS en_attente
FROM livre l
LEFT JOIN exemplaire x ON x.livre_id = l.id
LEFT JOIN occupes o    ON o.exemplaire_id = x.id
GROUP BY l.id, l.titre
HAVING COUNT(x.id) - COUNT(o.exemplaire_id) = 0
    OR (SELECT COUNT(*) FROM reservation r WHERE r.livre_id = l.id AND r.etat = 'EN_ATTENTE') > 0
ORDER BY l.titre;
```

<p class="res">Résultat</p>

```text
TITRE                            EXEMPLAIRES DISPONIBLES EN_ATTENTE
-------------------------------- ----------- ----------- ----------
Candide                                    1           0          0
Germinal                                   3           0          2
Les Fleurs du mal                          0           0          0
Les Soleils des indépendances              1           0          0
Une si longue lettre                       1           0          0

5 rows selected.
```

Germinal cumule les deux problèmes : aucun exemplaire libre et deux réservations en attente. Un quatrième exemplaire (exercice 2.1) ne serait pas de trop.

## Les lecteurs les plus fidèles

Tous les membres, même ceux qui n'ont jamais emprunté (`LEFT JOIN`), classés avec `RANK` :

```sql
SELECT p.nom,
       COUNT(e.id)  AS emprunts,
       MAX(e.debut) AS dernier,
       RANK() OVER (ORDER BY COUNT(e.id) DESC) AS rang
FROM membre m
JOIN personne p     ON p.id = m.personne_id
LEFT JOIN emprunt e ON e.membre_id = m.id
GROUP BY p.nom
ORDER BY rang, p.nom;
```

<p class="res">Résultat</p>

```text
NOM                EMPRUNTS DERNIER          RANG
---------------- ---------- ---------- ----------
Awa Koné                  4 2026-12-05          1
Aminata Diallo            3 2026-12-01          2
Jean Kouassi              3 2026-12-08          2
Koffi Yao                 3 2026-11-20          2
Fatou Traoré              2 2026-12-02          5
Moussa Bamba              0 (null)              6

6 rows selected.
```

<div class="box tp" markdown="1">
TP guidé 9 — Votre tableau de bord

1. Rassemblez les cinq requêtes dans un script `tableau_de_bord.sql`, précédé de `@reglages.sql`, et lancez-le d'un seul coup avec `@`.
2. Changez la date de la table `horloge` (`UPDATE horloge SET aujourdhui = DATE '2026-12-20'`) et relancez : quels emprunts sont passés en retard ? Puis `ROLLBACK`.
</div>

<div class="box projet" markdown="1">
Défis ★★★

1. **Le planning des retours** : pour chacun des sept prochains jours, le nombre d'exemplaires qui doivent revenir (indice : générer les jours avec `CONNECT BY LEVEL <= 7` sur `dual`, puis une jointure externe vers les emprunts en cours).
2. **Les réservations expirées** : une procédure `expirer` qui passe en `EXPIREE` les réservations `DISPONIBLE` dont la date limite est dépassée, et rend disponible la suivante en attente.
3. **Le relevé du membre** : une fonction `releve(p_membre_id)` qui renvoie « 2 emprunts en cours, 1 en retard, 4,50 de pénalités ».
</div>

<div class="box retenir" markdown="1">
À retenir

- Une question métier = une requête ; découpez-la avec `WITH` quand elle grandit.
- `COUNT(DISTINCT …)` après une jointure qui multiplie les lignes ; `NULLIF` contre la division par zéro.
- Une vue (`emprunt_etat`) et une fonction (`penalite`) évitent de recopier les mêmes calculs dans chaque requête.
- Le tome suivant, *JPA approfondi*, reliera ces tables aux classes Java : en partant de ce schéma.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés en SQL ont été exécutés sur Oracle Database 21c XE, à la suite des scripts du chapitre, et les résultats sont les sorties réelles. Une requête n'a pas de « bonne réponse » unique : si la vôtre donne le même résultat par un autre chemin, elle est juste.

## Chapitre 0

**Exercice 1** — `-d` lance le conteneur en arrière-plan (« détaché ») et rend la main ; `-p 1522:1521` publie le port 1521 du conteneur sur le port 1522 du poste. Sans `-p`, SQL*Plus fonctionne encore par `docker exec` (il tourne **dans** le conteneur), mais un outil installé sur le poste, comme SQL Developer, ne peut plus joindre la base.

**Exercice 2** — `docker exec -it -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 biblio-oracle sqlplus system/biblio_system@//localhost/XEPDB1`

**Exercice 3** — Pour que les résultats soient **reproductibles** : avec `SYSDATE`, un emprunt « en cours » aujourd'hui serait « en retard » dans trois semaines, et aucun résultat du livre ne correspondrait plus à ce que vous obtenez. C'est l'horloge réglable des tests du tome UML, version base de données.

**Mini-projet 0** — Les données survivent à `docker stop` / `docker start`. Pour qu'elles survivent à la suppression du conteneur, la documentation de l'image indique de monter un volume sur le dossier des données, par exemple `-v biblio-donnees:/opt/oracle/oradata` (non testé pour ce livre).

## Chapitre 1

**Exercice 1** — (a) `livre_isbn_uk` ; (b) `exemplaire_livre_fk` ; (c) `reservation_etat_ck` ; (d) l'index unique `emprunt_un_en_cours_ux`, qui n'est pas une contrainte mais joue le même rôle.

**Exercice 2**

```sql
-- Corrigé, exercice 2 : un email doit contenir une arobase
ALTER TABLE personne ADD CONSTRAINT personne_email_ck CHECK (email LIKE '%_@_%');

INSERT INTO personne (nom, email) VALUES ('Sans Arobase', 'sans-arobase.fr');
```

<p class="res">Résultat</p>

```text
Table altered.

INSERT INTO personne (nom, email) VALUES ('Sans Arobase', 'sans-arobase.fr')
*
ERROR at line 1:
ORA-02290: check constraint (BIBLIO.PERSONNE_EMAIL_CK) violated
```

**Exercice 3** — L'état se **déduit** des dates : une colonne `etat` serait une deuxième vérité, qu'il faudrait mettre à jour chaque nuit (un emprunt passe « en retard » sans que personne ne touche à la ligne) et qui finirait par contredire les dates. On le calcule à la demande, et une vue (chapitre 7) le rend aussi simple à lire qu'une colonne.

**Mini-projet 1**

```sql
-- Corrigé, mini-projet 1 : une table auteur et une table d'association livre_auteur
CREATE TABLE auteur (
    id         NUMBER GENERATED BY DEFAULT AS IDENTITY CONSTRAINT auteur_pk PRIMARY KEY,
    nom        VARCHAR2(100) NOT NULL,
    naissance  NUMBER(4)
);

CREATE TABLE livre_auteur (
    livre_id   NUMBER NOT NULL CONSTRAINT livre_auteur_livre_fk REFERENCES livre (id) ON DELETE CASCADE,
    auteur_id  NUMBER NOT NULL CONSTRAINT livre_auteur_auteur_fk REFERENCES auteur (id),
    CONSTRAINT livre_auteur_pk PRIMARY KEY (livre_id, auteur_id)
);

DESCRIBE livre_auteur
```

La colonne `livre.auteur` devient alors inutile ; on la garderait le temps de remplir les nouvelles tables, puis on la supprimerait.

## Chapitre 2

**Exercice 1**

```sql
-- Corrigé, exercice 1 : un quatrième exemplaire de Germinal
INSERT INTO exemplaire (code_barre, livre_id) VALUES ('GER-004', 2);

SELECT code_barre FROM exemplaire WHERE livre_id = 2 ORDER BY code_barre;
```

**Exercice 2** — Awa Koné est référencée par la table `membre` **et** par la table `bibliothecaire` ; Oracle refuse avec ORA-02292 et cite la première contrainte qu'il vérifie :

```sql
-- Corrigé, exercice 2 : supprimer Awa Koné, qui est membre et bibliothécaire
DELETE FROM personne WHERE id = 1;
```

<p class="res">Résultat</p>

```text
DELETE FROM personne WHERE id = 1
*
ERROR at line 1:
ORA-02292: integrity constraint (BIBLIO.BIBLIO_PERSONNE_FK) violated - child record found
```

**Exercice 3**

```sql
-- Corrigé, exercice 3 : prolonger de 7 jours l'emprunt 10, en cours
UPDATE emprunt
SET fin_prevue = fin_prevue + 7
WHERE id = 10 AND retour IS NULL;

SELECT id, debut, fin_prevue FROM emprunt WHERE id = 10;
ROLLBACK;
```

La condition `retour IS NULL` dans le `WHERE` protège contre la prolongation d'un emprunt déjà rendu : dans ce cas, « 0 rows updated ».

**Mini-projet 2**

```sql
-- Corrigé, mini-projet 2 : inscrire Paul N'Guessan comme membre, dans une transaction
INSERT INTO membre (numero_carte, personne_id, adhesion)
VALUES ('C-007', 8, DATE '2026-12-10');

SELECT m.numero_carte, p.nom
FROM membre m JOIN personne p ON p.id = m.personne_id
WHERE m.numero_carte = 'C-007';

COMMIT;
```

## Chapitre 3

**Exercice 1**

```sql
-- Corrigé, exercice 1 : les livres d'Albert Camus, du plus récent au plus ancien
SELECT titre, annee FROM livre WHERE auteur = 'Albert Camus' ORDER BY annee DESC;
```

<p class="res">Résultat</p>

```text
TITRE                            ANNEE
-------------------------------- -----
La Peste                          1947
L'Étranger                        1942

2 rows selected.
```

**Exercice 2**

```sql
-- Corrigé, exercice 2 : les titres de plus de 20 caractères, en majuscules
SELECT UPPER(titre) AS titre, LENGTH(titre) AS longueur
FROM livre
WHERE LENGTH(titre) > 20
ORDER BY longueur DESC;
```

<p class="res">Résultat</p>

```text
TITRE                              LONGUEUR
-------------------------------- ----------
CAHIER D'UN RETOUR AU PAYS NATAL         32
LES SOLEILS DES INDÉPENDANCES            29
LES CONTES D'AMADOU KOUMBA               26

3 rows selected.
```

**Exercice 3** — `NULL` signifie « inconnu » : la comparaison `retour = NULL` n'est ni vraie ni fausse, elle est inconnue, et `WHERE` ne garde que les lignes où la condition est **vraie**. Il faut écrire `retour IS NULL`.

**Mini-projet 3**

```sql
-- Corrigé, mini-projet 3 : jours de retard de chaque emprunt (0 si à l'heure)
SELECT e.id,
       GREATEST(0, NVL(e.retour, h.aujourdhui) - e.fin_prevue) AS jours_retard
FROM emprunt e CROSS JOIN horloge h
ORDER BY jours_retard DESC, e.id
FETCH FIRST 5 ROWS ONLY;
```

<p class="res">Résultat</p>

```text
  ID JOURS_RETARD
---- ------------
   7           17
   5           12
   8            9
   2            5
   9            4

5 rows selected.
```

Les emprunts 2 et 5 sont déjà rendus, mais en retard : ils comptent aussi.

## Chapitre 4

**Exercice 1** — *Les Fleurs du mal*, qui n'a aucun exemplaire, disparaîtrait : il ne resterait que la ligne du *Cahier d'un retour au pays natal*.

**Exercice 2**

```sql
-- Corrigé, exercice 2 : les personnes à la fois membre et bibliothécaire
SELECT p.nom, m.numero_carte, b.matricule
FROM personne p
JOIN membre m         ON m.personne_id = p.id
JOIN bibliothecaire b ON b.personne_id = p.id;
```

<p class="res">Résultat</p>

```text
NOM              NUMERO_CAR MATRICULE
---------------- ---------- ----------
Awa Koné         C-001      B-02

1 row selected.
```

**Exercice 3**

```sql
-- Corrigé, exercice 3 : l'historique de l'exemplaire GER-001
SELECT e.debut, e.retour, p.nom
FROM emprunt e
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN membre m     ON m.id = e.membre_id
JOIN personne p   ON p.id = m.personne_id
WHERE x.code_barre = 'GER-001'
ORDER BY e.debut;
```

<p class="res">Résultat</p>

```text
DEBUT      RETOUR     NOM
---------- ---------- ----------------
2026-09-01 2026-09-20 Awa Koné
2026-10-15 2026-11-03 Koffi Yao
2026-12-01 (null)     Aminata Diallo

3 rows selected.
```

**Mini-projet 4**

```sql
-- Corrigé, mini-projet 4 : les réservations, avec le nom du membre et le titre
SELECT p.nom, l.titre, r.date_reservation, r.etat
FROM reservation r
JOIN membre m   ON m.id = r.membre_id
JOIN personne p ON p.id = m.personne_id
JOIN livre l    ON l.id = r.livre_id
ORDER BY r.date_reservation;
```

<p class="res">Résultat</p>

```text
NOM              TITRE                            DATE_RESER ETAT
---------------- -------------------------------- ---------- ----------
Aminata Diallo   Les Misérables                   2026-11-01 HONOREE
Fatou Traoré     La Peste                         2026-11-20 ANNULEE
Jean Kouassi     Germinal                         2026-12-03 EN_ATTENTE
Koffi Yao        Germinal                         2026-12-06 EN_ATTENTE
Awa Koné         Le Petit Prince                  2026-12-07 DISPONIBLE

5 rows selected.
```

## Chapitre 5

**Exercice 1**

```sql
-- Corrigé, exercice 1 : les auteurs présents avec plus d'un livre
SELECT auteur, COUNT(*) AS livres
FROM livre
GROUP BY auteur
HAVING COUNT(*) > 1;
```

<p class="res">Résultat</p>

```text
AUTEUR                       LIVRES
------------------------ ----------
Albert Camus                      2

1 row selected.
```

**Exercice 2**

```sql
-- Corrigé, exercice 2 : les membres qui n'ont jamais emprunté
SELECT m.numero_carte
FROM membre m
WHERE NOT EXISTS (SELECT 1 FROM emprunt e WHERE e.membre_id = m.id);
```

<p class="res">Résultat</p>

```text
NUMERO_CAR
----------
C-006

1 row selected.
```

**Exercice 3** — `annee NOT IN (1942, 1947, NULL)` équivaut à `annee <> 1942 AND annee <> 1947 AND annee <> NULL` ; la dernière comparaison est toujours inconnue, donc la condition entière n'est jamais vraie. La forme sûre est `NOT EXISTS (SELECT 1 FROM … WHERE … = l.id)`, qui ne compare jamais à `NULL` ; ou bien, avec `NOT IN`, exclure les `NULL` de la sous-requête (`WHERE colonne IS NOT NULL`).

**Mini-projet 5**

```sql
-- Corrigé, mini-projet 5 : durée moyenne de prêt des emprunts rendus, par genre
SELECT l.genre, ROUND(AVG(e.retour - e.debut), 1) AS jours_en_moyenne, COUNT(*) AS rendus
FROM emprunt e
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
WHERE e.retour IS NOT NULL
GROUP BY l.genre
ORDER BY l.genre;
```

<p class="res">Résultat</p>

```text
GENRE    JOURS_EN_MOYENNE     RENDUS
-------- ---------------- ----------
conte                  26          1
poésie                  1          1
roman                22.2          5

3 rows selected.
```

## Chapitre 6

**Exercice 1** — Candide est à égalité avec cinq autres livres (un emprunt chacun), derrière Germinal (1) et deux livres ex æquo à la 2<sup>e</sup> place. `RANK` donne 4 (les places 2 et 3 sont occupées par les ex æquo) ; `DENSE_RANK` donne 3 (pas de trou).

**Exercice 2**

```sql
-- Corrigé, exercice 2 : part de chaque genre dans le catalogue, en pourcentage
SELECT genre, COUNT(*) AS livres,
       ROUND(100 * COUNT(*) / SUM(COUNT(*)) OVER (), 1) AS pourcentage
FROM livre
GROUP BY genre
ORDER BY livres DESC;
```

<p class="res">Résultat</p>

```text
GENRE        LIVRES POURCENTAGE
-------- ---------- -----------
roman             7        58.3
conte             3          25
poésie            2        16.7

3 rows selected.
```

**Mini-projet 6**

```sql
-- Corrigé, mini-projet 6 : durée de chaque prêt rendu, comparée à la moyenne du membre
SELECT membre_id, id AS emprunt, retour - debut AS duree,
       ROUND(AVG(retour - debut) OVER (PARTITION BY membre_id), 1) AS moyenne_membre
FROM emprunt
WHERE retour IS NOT NULL
ORDER BY membre_id, debut;
```

<p class="res">Résultat</p>

```text
 MEMBRE_ID    EMPRUNT      DUREE MOYENNE_MEMBRE
---------- ---------- ---------- --------------
         1          1         19             19
         1          4         19             19
         2          2         26           22.5
         2          6         19           22.5
         3          3         21             21
         4          5         33             17
         4         15          1             17

7 rows selected.
```

## Chapitre 7

**Exercice 1** — Non : seule la requête est enregistrée (dans le dictionnaire). Oracle l'exécute à chaque interrogation de la vue, sur les données et la date `horloge` du moment : le résultat est donc toujours à jour.

**Exercice 2** — `isbn` est protégé par une contrainte `UNIQUE` : au plus une ligne peut correspondre, Oracle le sait et fait un `UNIQUE SCAN`. Un membre peut avoir plusieurs emprunts : l'index `emprunt_membre_ix` n'est pas unique, et Oracle parcourt une **plage** de valeurs (`RANGE SCAN`).

**Exercice 3**

```sql
-- Corrigé, exercice 3 : les vues de l'utilisateur
SELECT view_name FROM user_views ORDER BY view_name;
```

<p class="res">Résultat</p>

```text
VIEW_NAME
----------------
EMPRUNT_ETAT

1 row selected.
```

**Mini-projet 7**

```sql
CREATE OR REPLACE VIEW emprunt_etat AS
SELECT e.id, e.exemplaire_id, e.membre_id, e.debut, e.fin_prevue, e.retour,
       CASE
           WHEN e.retour IS NOT NULL        THEN 'RENDU'
           WHEN e.fin_prevue < h.aujourdhui THEN 'EN_RETARD'
           ELSE 'EN_COURS'
       END AS etat,
       GREATEST(0, NVL(e.retour, h.aujourdhui) - e.fin_prevue) AS jours_retard
FROM emprunt e CROSS JOIN horloge h;

-- Corrigé, mini-projet 7 : la vue catalogue (exemplaires et exemplaires disponibles par livre)
CREATE OR REPLACE VIEW catalogue AS
SELECT l.id, l.titre,
       COUNT(x.id) AS exemplaires,
       COUNT(x.id) - COUNT(v.id) AS disponibles
FROM livre l
LEFT JOIN exemplaire x   ON x.livre_id = l.id
LEFT JOIN emprunt_etat v ON v.exemplaire_id = x.id AND v.etat <> 'RENDU'
GROUP BY l.id, l.titre;

SELECT titre, exemplaires, disponibles FROM catalogue WHERE disponibles = 0 ORDER BY titre;
```

<p class="res">Résultat</p>

```text
View created.

View created.

TITRE                            EXEMPLAIRES DISPONIBLES
-------------------------------- ----------- -----------
Candide                                    1           0
Germinal                                   3           0
Les Fleurs du mal                          0           0
Les Soleils des indépendances              1           0
Une si longue lettre                       1           0

5 rows selected.
```

*Les Fleurs du mal* apparaît aussi : il n'a aucun exemplaire, donc aucun de disponible. Le script recrée d'abord `emprunt_etat`, pour pouvoir être lancé seul.

## Chapitre 8

**Exercice 1** — Une contrainte `CHECK` ne voit que la ligne qu'elle vérifie ; elle ne peut pas compter les **autres** emprunts du membre. Une règle qui porte sur plusieurs lignes demande du code (une procédure, ou la couche Java).

**Exercice 2**

```sql
-- Corrigé, exercice 2 : pénalités dues par chaque membre, avec la fonction penalite
CREATE OR REPLACE FUNCTION penalite (p_jours_retard IN NUMBER) RETURN NUMBER IS
BEGIN
    RETURN GREATEST(p_jours_retard, 0) * 0.50;
END;
/

SELECT e.membre_id,
       SUM(penalite(NVL(e.retour, h.aujourdhui) - e.fin_prevue)) AS total
FROM emprunt e CROSS JOIN horloge h
GROUP BY e.membre_id
HAVING SUM(penalite(NVL(e.retour, h.aujourdhui) - e.fin_prevue)) > 0
ORDER BY total DESC;
```

<p class="res">Résultat</p>

```text
Function created.

 MEMBRE_ID      TOTAL
---------- ----------
         3        8.5
         4          6
         1        4.5
         2        2.5
         5          2

5 rows selected.
```

**Exercice 3** — Après le trigger du chapitre, la réservation 1 est déjà `DISPONIBLE` ; rendre GER-001 rend disponible la suivante, la réservation 2 de Koffi Yao, jusqu'au 17 décembre (avec la procédure `rendre` du mini-projet) :

```sql
-- Corrigé, exercice 3 : rendre GER-001 (emprunt 12) déclenche le trigger
EXECUTE rendre(12)

SELECT id, membre_id, etat, limite_retrait FROM reservation WHERE livre_id = 2 ORDER BY id;
```

<p class="res">Résultat</p>

```text
PL/SQL procedure successfully completed.

  ID  MEMBRE_ID ETAT       LIMITE_RET
---- ---------- ---------- ----------
   1          4 DISPONIBLE 2026-12-17
   2          2 DISPONIBLE 2026-12-17

2 rows selected.
```

**Mini-projet 8**

```sql
-- Corrigé, mini-projet 8 : une procédure rendre, qui refuse un emprunt déjà rendu
CREATE OR REPLACE PROCEDURE rendre (p_emprunt_id IN NUMBER) IS
    v_retour      emprunt.retour%TYPE;
    v_aujourdhui  DATE;
BEGIN
    SELECT retour INTO v_retour FROM emprunt WHERE id = p_emprunt_id;
    IF v_retour IS NOT NULL THEN
        RAISE_APPLICATION_ERROR(-20003, 'l''emprunt n° ' || p_emprunt_id || ' est déjà rendu');
    END IF;
    SELECT aujourdhui INTO v_aujourdhui FROM horloge;
    UPDATE emprunt SET retour = v_aujourdhui WHERE id = p_emprunt_id;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-20004, 'aucun emprunt n° ' || p_emprunt_id);
END;
/

EXECUTE rendre(9)
SELECT id, retour FROM emprunt WHERE id = 9;
```

<p class="res">Résultat</p>

```text
Procedure created.

PL/SQL procedure successfully completed.

  ID RETOUR
---- ----------
   9 2026-12-10

1 row selected.
```

Un deuxième appel sur le même emprunt :

```sql
EXECUTE rendre(9)
```

<p class="res">Résultat</p>

```text
BEGIN rendre(9); END;

*
ERROR at line 1:
ORA-20003: l'emprunt n° 9 est déjà rendu
ORA-06512: at "BIBLIO.RENDRE", line 7
ORA-06512: at line 1
```

## Chapitre 9

**Défi 1** — Idée : `WITH jours AS (SELECT h.aujourdhui + LEVEL - 1 AS jour FROM horloge h CONNECT BY LEVEL <= 7)`, puis `jours LEFT JOIN emprunt e ON e.fin_prevue = j.jour AND e.retour IS NULL`, `GROUP BY jour`, `COUNT(e.id)`. Le `LEFT JOIN` garde les jours sans retour prévu, avec 0.

**Défi 2** — Une boucle `FOR r IN (SELECT id, livre_id FROM reservation WHERE etat = 'DISPONIBLE' AND limite_retrait < v_aujourdhui) LOOP`, qui passe chaque réservation en `EXPIREE` puis applique à `r.livre_id` le même `UPDATE` que le trigger du chapitre 8. On l'appellerait chaque jour (par une tâche planifiée Oracle, `DBMS_SCHEDULER`, ou par l'application).

**Défi 3** — Réponse libre : trois `SELECT … INTO` sur la vue `emprunt_etat` (en cours, en retard, somme des pénalités avec `penalite(jours_retard)`), puis une concaténation avec `||` et `TO_CHAR(total, 'FM990.00')`. Ces trois défis ne sont pas exécutés dans le projet.

# Aide-mémoire : SQL, SQL*Plus et versions d'Oracle {.annexe .b}

## Définir les données

| Instruction | Exemple |
|---|---|
| créer une table | `CREATE TABLE t (id NUMBER CONSTRAINT t_pk PRIMARY KEY, nom VARCHAR2(50) NOT NULL)` |
| clé étrangère | `livre_id NUMBER CONSTRAINT x_fk REFERENCES livre (id) [ON DELETE CASCADE]` |
| unicité, vérification | `CONSTRAINT t_uk UNIQUE (col)`, `CONSTRAINT t_ck CHECK (col > 0)` |
| ajouter une colonne | `ALTER TABLE t ADD col VARCHAR2(20)` |
| supprimer une table | `DROP TABLE t` |
| vue, index, séquence | `CREATE OR REPLACE VIEW v AS SELECT …`, `CREATE INDEX i ON t (col)`, `CREATE SEQUENCE s` |

## Modifier les données

| Instruction | Exemple |
|---|---|
| insérer | `INSERT INTO t (a, b) VALUES (1, 'x')` |
| modifier | `UPDATE t SET b = 'y' WHERE a = 1` |
| supprimer | `DELETE FROM t WHERE a = 1` |
| valider, annuler | `COMMIT`, `ROLLBACK` |

## Interroger

```text
WITH etape AS (SELECT …)                          -- étapes nommées (facultatif)
SELECT colonnes, agrégats, fonction() OVER (…)    -- 5. quoi afficher
FROM a JOIN b ON … LEFT JOIN c ON …               -- 1. d'où
WHERE condition sur les lignes                    -- 2. quelles lignes
GROUP BY colonnes                                 -- 3. quels groupes
HAVING condition sur les groupes                  -- 4. quels groupes garder
ORDER BY colonnes [DESC]                          -- 6. dans quel ordre
FETCH FIRST n ROWS ONLY;                          -- 7. combien
```

Les numéros donnent l'ordre **logique** d'évaluation : c'est pourquoi `WHERE` ne voit pas les agrégats, et pourquoi un alias défini dans le `SELECT` est utilisable dans l'`ORDER BY` mais pas dans le `WHERE`.

| Besoin | Écriture |
|---|---|
| valeur absente | `IS NULL`, `IS NOT NULL`, `NVL(x, valeur)` |
| motif, intervalle, liste | `LIKE 'A%'`, `BETWEEN a AND b`, `IN (…)` |
| condition dans une colonne | `CASE WHEN … THEN … ELSE … END` |
| dates | `DATE '2026-12-10'`, `d1 - d2` (jours), `d + 7`, `ADD_MONTHS`, `TO_CHAR(d, 'DD/MM/YYYY')` |
| texte | `UPPER`, `LENGTH`, `SUBSTR`, `LPAD`, concaténation <code>&#124;&#124;</code> |
| sous-requêtes | `IN (SELECT …)`, `EXISTS (SELECT 1 …)`, `(SELECT COUNT(*) …)` en colonne |
| analytique | `ROW_NUMBER`, `RANK`, `DENSE_RANK`, `LAG`, `LEAD`, `SUM(…) OVER (…)` |

## SQL*Plus

| Commande | Effet |
|---|---|
| `sqlplus utilisateur/mdp@//machine/service` | se connecter |
| `@fichier.sql` | exécuter un script |
| `/` (seul sur une ligne) | exécuter le bloc PL/SQL ou la dernière requête |
| `DESCRIBE t` | les colonnes d'une table |
| `SET SERVEROUTPUT ON` | afficher `DBMS_OUTPUT` |
| `COLUMN col FORMAT A20` | largeur d'affichage d'une colonne |
| `SET NULL "(null)"`, `SET LINESIZE 100` | affichage des `NULL`, largeur des lignes |
| `EXECUTE proc(…)` | appeler une procédure |
| `EXIT` | quitter (et valider la transaction en cours) |

## Selon la version d'Oracle

| Fonctionnalité utilisée dans ce livre | Disponible depuis |
|---|---|
| fonctions analytiques (`ROW_NUMBER`, `RANK`, `LAG`…) | 8i |
| `JOIN … ON`, `LEFT JOIN`, `WITH` | 9i |
| colonnes `IDENTITY`, `FETCH FIRST n ROWS ONLY` | 12c (12.1) |
| noms (tables, colonnes, contraintes) de plus de 30 caractères | 12c (12.2) — ce livre s'en tient à 30 |

D'après ce tableau, le SQL et le PL/SQL de ce livre devraient fonctionner à partir d'Oracle 12.1, donc sur 19c ; mais ils n'ont été exécutés que sur 21c XE.

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris, et toutes les requêtes ont été écrites et exécutées pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 1 à 6 | Frank Solomon, Prashanth Jayaram, Awni Al Saqqa, *The SQL Workshop*, Packt Publishing, 2019 — progression du cours : création des tables, manipulation des données, requêtes, jointures, regroupements, sous-requêtes. |
| 1 à 8 | A. Tanveer, *Oracle 19c SQL for Developers, Testers & Analysts* — référence du SQL d'Oracle : types, contraintes, fonctions, instructions DDL et DML, vues, séquences, index. |
| 3 à 8 | GoalKicker.com, *Oracle Database Notes for Professionals* (compilation de contributions Stack Overflow) — particularités d'Oracle : `dual`, `ROWNUM` et `FETCH FIRST`, fonctions analytiques, PL/SQL, triggers. |
| 0 | Ajith Narayanan, *Oracle SQL Developer*, Packt Publishing, 2016 — les outils clients d'Oracle et la connexion à une base. |
| 0 à 8 | Documentation d'Oracle Database (SQL Language Reference, PL/SQL Language Reference, SQL*Plus User's Guide) — https://docs.oracle.com/en/database/ |
| 0 | Image Docker `gvenzl/oracle-xe` — https://hub.docker.com/r/gvenzl/oracle-xe |
