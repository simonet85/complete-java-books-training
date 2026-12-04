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

@@file sql reglages.sql@@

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

@@req ch00/01-version@@

Une première vraie question : les romans de la bibliothèque, du plus ancien au plus récent.

@@req ch00/02-premiere-requete@@

Remarquez la forme de la requête : **quelles colonnes** (`SELECT`), **dans quelle table** (`FROM`), **quelles lignes** (`WHERE`), **dans quel ordre** (`ORDER BY`). Tout le chapitre 3 développe ces quatre lignes.

Enfin, la date « d'aujourd'hui » lue dans la table `horloge`, avec un texte calculé :

@@req ch00/03-dual@@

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

@@frag sql schema.sql|CREATE TABLE livre|CREATE TABLE personne@@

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

@@frag sql schema.sql|-- Rôles|-- Pas de colonne@@

Le tome UML séparait la **personne** de ses **rôles** : Awa Koné est à la fois membre et bibliothécaire. Chaque rôle est une table qui pointe vers la personne ; la contrainte `UNIQUE` sur `personne_id` garantit le `0..1` : une personne n'a qu'une carte de membre.

## Emprunts et réservations

@@frag sql schema.sql|-- Pas de colonne|EOF@@

Deux choix méritent une explication.

**Pas de colonne d'état dans `emprunt`.** Le tome UML l'a montré : « en cours », « en retard » et « rendu » se **déduisent** des dates. Une colonne `etat` serait une deuxième vérité, qui finirait par contredire la première (un emprunt « en cours » avec une date de retour). On calculera l'état au chapitre 3, puis dans une vue au chapitre 7. La réservation, elle, a une colonne `etat` : son état résulte de **décisions** (annuler, honorer), pas seulement du calendrier.

**Un seul emprunt en cours par exemplaire.** Une contrainte `UNIQUE (exemplaire_id)` interdirait tout historique : GER-001 n'aurait pu être emprunté qu'une fois dans sa vie. L'astuce est un **index unique sur une expression** : `CASE WHEN retour IS NULL THEN exemplaire_id END` vaut l'exemplaire pour un emprunt en cours, et `NULL` pour un emprunt rendu. Or Oracle ne range pas dans un index les lignes dont toute la clé est `NULL` : les emprunts rendus ne comptent donc pas, et deux emprunts en cours du même exemplaire sont refusés.

## Inspecter le schéma

`DESCRIBE` (commande SQL*Plus) montre les colonnes d'une table :

@@req ch01/01-desc-livre@@

Oracle décrit tout ce qu'il contient dans le **dictionnaire de données**, un ensemble de vues que l'on interroge en SQL comme n'importe quelle table. `user_tables` liste nos tables :

@@req ch01/02-tables@@

`user_constraints` liste les contraintes. On écarte celles dont le nom commence par `SYS` : ce sont les `NOT NULL`, qu'Oracle nomme lui-même.

@@req ch01/03-contraintes@@

<div class="box piege" markdown="1">
Piège : les contraintes sans nom

Sans `CONSTRAINT nom`, Oracle invente un nom comme `SYS_C008123`, différent sur chaque base. Le jour où une insertion échoue, le message cite ce nom, et personne ne sait de quelle règle il s'agit. Nommez vos contraintes : `table_colonne_pk`, `_fk`, `_uk`, `_ck`.
</div>

## Modifier et supprimer une table

`ALTER TABLE` change une table existante, par exemple pour ajouter une colonne facultative :

@@req ch01/04-alter-table@@

`DROP TABLE` supprime une table et son contenu. Oracle refuse de supprimer `livre` tant que des exemplaires y font référence :

@@req ch01/05-erreur-drop@@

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

@@req ch02/01-insert@@

## Quand la base dit non

Chaque contrainte du chapitre 1 a son message. Un ISBN déjà utilisé (celui de Germinal) :

@@req ch02/02-erreur-doublon@@

Un exemplaire d'un livre qui n'existe pas (« clé parente introuvable ») :

@@req ch02/03-erreur-cle-etrangere@@

Un état de réservation qui ne fait pas partie de la liste :

@@req ch02/04-erreur-check@@

Et la règle la plus intéressante : GER-001 est déjà prêté, on ne peut pas le prêter une deuxième fois. C'est l'index unique sur expression du chapitre 1 qui répond :

@@req ch02/05-erreur-un-en-cours@@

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

@@req ch02/06-update@@

## Valider ou annuler

Une transaction commence à la première modification et se termine par `COMMIT` (tout est gardé) ou `ROLLBACK` (tout est annulé). Démonstration, sans risque :

@@req ch02/07-rollback@@

Après le `DELETE`, la table semble vide, mais seulement pour **notre** session ; après le `ROLLBACK`, les cinq réservations sont revenues.

<div class="box piege" markdown="1">
Piège : le `WHERE` oublié, et le `COMMIT` implicite

`UPDATE emprunt SET retour = …` **sans** `WHERE` modifie toutes les lignes de la table. Écrivez toujours le `WHERE` en premier, et vérifiez le nombre de lignes annoncé (« 1 row updated ») avant de valider. Attention aussi : quitter SQL*Plus normalement (`EXIT`) **valide** la transaction en cours, et toute instruction `CREATE`, `ALTER` ou `DROP` valide implicitement ce qui précède.
</div>

## Supprimer des lignes

La composition joue son rôle : supprimer un livre supprime ses exemplaires. Démonstration sur un livre créé pour l'occasion :

@@req ch02/08-cascade@@

Mais un exemplaire qui a déjà été emprunté a un **historique**, que la base protège : `emprunt_exemplaire_fk` n'a pas d'`ON DELETE CASCADE`. Supprimer le *Cahier d'un retour au pays natal*, dont l'exemplaire a été emprunté une fois, est refusé :

@@req ch02/09-erreur-delete-emprunte@@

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

@@req ch03/01-select-tout@@

## Filtrer les lignes

`WHERE` garde les lignes pour lesquelles la condition est vraie ; `AND`, `OR` et `NOT` combinent les conditions.

@@req ch03/02-where@@

`LIKE` compare à un **motif** : `%` remplace n'importe quelle suite de caractères, `_` un seul caractère.

@@req ch03/03-like@@

`BETWEEN a AND b` (bornes incluses) et `IN (…)` (une liste de valeurs) raccourcissent les conditions ; `ORDER BY … DESC` trie dans l'ordre décroissant.

@@req ch03/04-between-in@@

## Les valeurs absentes

Un emprunt en cours n'a pas de date de retour : la colonne `retour` contient `NULL`, c'est-à-dire « pas de valeur ». On le teste avec `IS NULL` :

@@req ch03/05-null@@

<div class="box piege" markdown="1">
Piège : `= NULL` ne trouve jamais rien

`NULL` veut dire « inconnu ». « Inconnu = inconnu » n'est pas vrai, c'est… inconnu. La condition `retour = NULL` n'est donc vraie pour **aucune** ligne, et Oracle ne signale aucune erreur :

@@req ch03/06-piege-null@@

Pour tester une valeur absente : `IS NULL` et `IS NOT NULL`, toujours.
</div>

## Calculer

Les fonctions de texte transforment une valeur ; `AS` donne un nom à la colonne calculée.

@@req ch03/07-fonctions-texte@@

Avec les dates, on compte en **jours** : `fin_prevue - debut` donne le nombre de jours entre deux dates, `date + 7` la date une semaine plus tard. `TO_CHAR` met une date en forme, `ADD_MONTHS` ajoute des mois.

@@req ch03/08-dates@@

## Calculer l'état d'un emprunt

Voici la requête la plus importante du chapitre : elle **calcule** l'état de chaque emprunt, exactement comme la méthode `etat(LocalDate)` de la classe `Emprunt` dans le tome UML. `CASE` choisit une valeur selon des conditions, testées dans l'ordre ; `NVL(x, y)` remplace un `NULL` par `y`. La table `horloge` fournit « aujourd'hui » ; `CROSS JOIN` l'accole à chaque emprunt (elle n'a qu'une ligne, le chapitre 4 explique les jointures).

@@req ch03/09-etat-calcule@@

Trois emprunts en retard (7, 8 et 9), cinq en cours, sept rendus : aucune colonne `etat` n'était nécessaire.

## Limiter et dédoublonner

`FETCH FIRST n ROWS ONLY`, placé après `ORDER BY`, garde les `n` premières lignes : ici, les trois livres les plus anciens.

@@req ch03/10-fetch-first@@

<div class="box clair" markdown="1">
Selon la version

`FETCH FIRST` existe depuis Oracle 12c. Dans les bases plus anciennes, on écrit une sous-requête triée filtrée par la pseudo-colonne `ROWNUM` ; vous la croiserez souvent dans du code existant.
</div>

`DISTINCT` supprime les lignes en double du résultat : la requête suivante donne les trois genres présents, `conte`, `poésie` et `roman`, chacun une seule fois.

@@sql ch03/11-distinct@@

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

@@req ch04/01-inner@@

Une jointure suit les associations du modèle UML, une par une. Pour afficher les emprunts en cours avec le nom du membre et le titre du livre, on traverse cinq tables :

@@req ch04/02-cinq-tables@@

Chaque `JOIN` correspond à une flèche du diagramme de classes : emprunt → exemplaire → livre, emprunt → membre → personne.

## La jointure externe

La jointure interne ne garde que les lignes qui ont un partenaire. *Les Fleurs du mal* n'a aucun exemplaire : une jointure interne le ferait disparaître. `LEFT JOIN` garde **toutes** les lignes de la table de gauche, et met `NULL` là où il n'y a pas de partenaire :

@@req ch04/03-left@@

En filtrant ensuite les lignes **sans** partenaire, on trouve ce qui manque : les personnes qui ne sont pas membres. C'est une **anti-jointure**.

@@req ch04/04-sans-role@@

Marie Konan n'est pas membre (elle est bibliothécaire), Paul N'Guessan n'a encore aucun rôle.

<div class="box piege" markdown="1">
Piège : filtrer la table de droite dans le `WHERE`

Dans un `LEFT JOIN`, une condition sur la table de **droite** écrite dans le `WHERE` (par exemple `WHERE x.code_barre LIKE 'C%'`) élimine les lignes complétées par `NULL`, et la jointure externe redevient interne sans prévenir. Une condition qui doit seulement choisir le partenaire se met dans le `ON`.
</div>

## L'ancienne notation Oracle

Oracle n'accepte la syntaxe `JOIN … ON` que depuis sa version 9i (2001). Auparavant, on écrivait les jointures dans le `WHERE`, et l'on marquait le côté facultatif d'une jointure externe par `(+)`. Même résultat que plus haut :

@@req ch04/05-syntaxe-oracle@@

Vous la rencontrerez dans beaucoup de bases existantes. Pour du code nouveau, préférez `JOIN … ON` : la condition de jointure y est séparée des filtres, et l'on ne risque pas d'oublier un `(+)`.

## Une table jointe à elle-même

Rien n'interdit de joindre une table à elle-même, avec deux alias. Les paires de livres d'un même auteur (`b.id > a.id` évite d'avoir chaque paire deux fois, et un livre avec lui-même) :

@@req ch04/06-auto-jointure@@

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

@@req ch05/01-agregats@@

Quinze emprunts, sept rendus : `COUNT(retour)` a ignoré les huit `NULL`.

## Regrouper

`GROUP BY genre` fabrique un groupe par genre, et les agrégats se calculent **dans chaque groupe** :

@@req ch05/02-group-by@@

`HAVING` filtre les **groupes**, comme `WHERE` filtre les lignes. Les membres qui ont emprunté au moins trois fois :

@@req ch05/03-having@@

<div class="box piege" markdown="1">
Piège : une colonne ni groupée ni agrégée

Dans une requête avec `GROUP BY`, chaque colonne du `SELECT` doit être soit dans le `GROUP BY`, soit dans un agrégat. `SELECT genre, titre, COUNT(*) FROM livre GROUP BY genre` est refusé (ORA-00979) : quel titre afficher pour un groupe de sept romans ? De même, `WHERE COUNT(*) > 2` est impossible : `WHERE` agit avant le regroupement, c'est le travail de `HAVING`.
</div>

## Les sous-requêtes

Une sous-requête dans un `IN` fournit une liste de valeurs. Les livres jamais empruntés : ceux dont l'`id` n'est pas dans la liste des livres empruntés.

@@req ch05/04-not-in@@

`EXISTS (sous-requête)` est vrai si la sous-requête renvoie au moins une ligne. La sous-requête peut citer la ligne en cours de la requête principale (ici `l.id`) : on dit qu'elle est **corrélée**. Les livres dont **tous** les exemplaires sont prêtés se lisent « il existe un exemplaire, et il n'existe aucun exemplaire sans emprunt en cours » :

@@req ch05/05-not-exists@@

Une sous-requête qui renvoie une seule valeur, dite **scalaire**, peut même servir de colonne :

@@req ch05/06-scalaire@@

## Nommer une étape avec `WITH`

Quand une requête se complique, `WITH` nomme une étape intermédiaire, que la suite utilise comme une table. Le nombre d'emprunts en cours de chaque membre :

@@req ch05/07-with@@

La requête se lit de haut en bas : d'abord « les emprunts en cours par membre », ensuite « avec le nom ».

## Le piège de `NOT IN`

@@req ch05/08-piege-not-in-null@@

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

@@req ch06/01-row-number@@

## Classer, avec ou sans ex æquo

`RANK` et `DENSE_RANK` donnent le même rang aux ex æquo ; ils diffèrent **après** : `RANK` saute les places occupées (1, 2, 2, 4), `DENSE_RANK` non (1, 2, 2, 3). Le classement des livres les plus empruntés :

@@req ch06/02-rank@@

Une fonction analytique peut s'appliquer à un agrégat : ici, `RANK() OVER (ORDER BY COUNT(*) DESC)` classe les groupes produits par `GROUP BY`.

## Comparer à la ligne précédente

`LAG(colonne)` lit la valeur de la ligne **précédente** dans la fenêtre (`LEAD`, la suivante). Combien de jours chaque exemplaire est-il resté sur l'étagère entre deux prêts ?

@@req ch06/03-lag@@

La première ligne de chaque exemplaire n'a pas de précédente : `LAG` y renvoie `NULL`, et le calcul aussi.

## Cumuler

`SUM(…) OVER (ORDER BY …)` additionne de la première ligne jusqu'à la ligne en cours : un **cumul**. Le nombre d'emprunts par mois, et le total depuis septembre :

@@req ch06/04-cumul@@

## Le dernier de chaque groupe

Problème classique : le **dernier** emprunt de chaque membre. On numérote les emprunts de chaque membre du plus récent au plus ancien, puis on garde le numéro 1 :

@@req ch06/05-dernier-par-membre@@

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

@@req ch07/01-vue@@

Une vue ne stocke **rien** : à chaque interrogation, Oracle exécute la requête qu'elle contient, sur les données du moment. Elle est donc toujours à jour, et c'est la bonne façon d'offrir un état « comme s'il était stocké » sans le stocker. Les retards, avec les noms, deviennent une requête simple :

@@req ch07/02-vue-retards@@

## Lire un plan d'exécution

`EXPLAIN PLAN FOR requête` demande à Oracle **comment** il exécuterait la requête, sans l'exécuter ; `DBMS_XPLAN.DISPLAY` affiche le plan. Chercher un livre par son ISBN :

@@req ch07/03-plan-index@@

Le plan se lit de la ligne la plus décalée vers la moins décalée : Oracle parcourt l'index `LIVRE_ISBN_UK` (créé automatiquement par la contrainte `UNIQUE`) pour trouver l'adresse de la ligne (son *rowid*), puis lit cette seule ligne dans la table.

Chercher les emprunts d'un membre, en revanche :

@@req ch07/04-plan-sans-index@@

`TABLE ACCESS FULL` : Oracle lit **toute** la table. Avec quinze emprunts, c'est instantané ; avec quinze millions, c'est une autre histoire.

<div class="box piege" markdown="1">
Piège : les clés étrangères ne sont pas indexées

Oracle crée un index pour chaque clé primaire et chaque contrainte `UNIQUE`, mais **pas** pour les clés étrangères. Or on cherche très souvent « les emprunts de tel membre » ou « les exemplaires de tel livre ». Pensez à indexer les clés étrangères des grosses tables.
</div>

## Créer un index

@@req ch07/05-creer-index@@

Oracle passe maintenant par l'index : `INDEX RANGE SCAN` (plusieurs lignes peuvent correspondre, ce n'est pas un index unique), puis lit les lignes trouvées (`BATCHED` : il regroupe les lectures dans la table). Sur une table aussi petite, l'optimiseur aurait aussi bien pu préférer tout lire : c'est **lui** qui choisit, d'après ce qu'il sait des données. Un index n'est pas gratuit : il accélère les lectures mais ralentit un peu chaque `INSERT`, `UPDATE` et `DELETE`, qui doit le tenir à jour.

Le dictionnaire montre les index de la table :

@@req ch07/06-dictionnaire@@

<div class="box clair" markdown="1">
Plus de détails

Le format `'BASIC'` n'affiche que les opérations ; le format par défaut (`'TYPICAL'`) ajoute le nombre de lignes estimé et le **coût** calculé par l'optimiseur. Ce livre s'en tient à `'BASIC'`, dont l'affichage ne dépend pas des statistiques de la base.
</div>

## Les séquences

Une **séquence** fournit des numéros uniques, sans doublon même si mille sessions en demandent en même temps. `NEXTVAL` donne le numéro suivant. Pour fabriquer les numéros de carte des nouveaux membres :

@@req ch07/07-sequence@@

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

@@req ch08/01-bloc@@

## Une fonction : la pénalité

La pénalité de retard du tome UML (`PolitiqueStandard` : 0,50 par jour) devient une fonction stockée, utilisable dans n'importe quelle requête :

@@req ch08/02-fonction-penalite@@

## Une procédure : emprunter

Certaines règles ne s'écrivent pas comme une contrainte : « pas plus de trois emprunts en cours par membre » porte sur **plusieurs lignes**, alors qu'un `CHECK` ne voit que la ligne qu'il vérifie. On l'écrit dans une **procédure**, qui reprend pas à pas `ServiceEmprunt.emprunter` du tome UML, avec les mêmes messages :

@@sql ch08/03-procedure-emprunter@@

Quelques nouveautés :

- `exemplaire.id%TYPE` : « le même type que la colonne `exemplaire.id` » ; si la colonne change, la variable suit ;
- `RAISE_APPLICATION_ERROR(-20001, 'message')` interrompt la procédure avec une erreur **à nous** ; les numéros de -20000 à -20999 sont réservés à cet usage ;
- `SELECT … INTO` qui ne trouve aucune ligne lève l'exception `NO_DATA_FOUND` : le bloc intérieur l'attrape et la transforme en erreur métier.

Moussa Bamba (membre 6) emprunte L'Étranger :

@@out ch08/03-procedure-emprunter@@

L'emprunt reçoit le numéro 100, fourni par la colonne `IDENTITY`. Puis il demande Germinal, dont les trois exemplaires sont sortis :

@@req ch08/04-erreur-aucun-exemplaire@@

Les lignes `ORA-06512` donnent la **pile d'appels** : la ligne de la procédure qui a levé l'erreur, puis l'appel. Enfin Awa Koné, qui a deux emprunts en cours, emprunte La Peste (le troisième passe), puis Candide (le quatrième est refusé) :

@@req ch08/05-erreur-limite@@

<div class="box piege" markdown="1">
Piège : deux guichets en même temps

Si deux sessions appellent `emprunter` pour le même membre au même instant, chacune peut compter deux emprunts et accepter le sien : le membre en aura quatre. L'index unique, lui, empêche toujours de prêter deux fois le même exemplaire. Pour la limite, il faudrait verrouiller la ligne du membre au début de la procédure (`SELECT … FROM membre WHERE id = p_membre_id FOR UPDATE`), afin que la deuxième session attende la fin de la première.
</div>

## Un trigger : prévenir la réservation suivante

Un **trigger** est un bloc PL/SQL qu'Oracle exécute **automatiquement** lors d'une modification. Le tome UML (chapitre 8) prévoyait qu'au retour d'un exemplaire, la plus ancienne réservation en attente de ce livre devienne `DISPONIBLE`, avec 7 jours pour venir la retirer :

@@req ch08/06-trigger@@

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

@@req ch09/01-tableau-de-bord@@

## Les relances

Les emprunts en retard, avec l'email du membre et la pénalité à ce jour : tout ce qu'il faut pour écrire les messages.

@@req ch09/02-relances@@

## Quels genres circulent ?

Le **taux de rotation** : nombre d'emprunts divisé par nombre d'exemplaires. `COUNT(DISTINCT x.id)` évite de compter un exemplaire autant de fois qu'il a été emprunté ; `NULLIF(n, 0)` transforme un 0 en `NULL`, pour éviter une division par zéro.

@@req ch09/03-rotation-par-genre@@

SQL*Plus affiche `.75` sans le zéro de tête : c'est seulement un choix d'affichage, la valeur est bien 0,75. Les contes tournent un peu moins que le reste : *Les Contes d'Amadou Koumba* n'a jamais été emprunté.

## Les livres qui manquent

Les livres sans exemplaire disponible, ou réservés par quelqu'un : la liste des achats à envisager.

@@req ch09/04-disponibilite@@

Germinal cumule les deux problèmes : aucun exemplaire libre et deux réservations en attente. Un quatrième exemplaire (exercice 2.1) ne serait pas de trop.

## Les lecteurs les plus fidèles

Tous les membres, même ceux qui n'ont jamais emprunté (`LEFT JOIN`), classés avec `RANK` :

@@req ch09/05-membres-actifs@@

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

@@req ch01/x02-erreur-check-email@@

**Exercice 3** — L'état se **déduit** des dates : une colonne `etat` serait une deuxième vérité, qu'il faudrait mettre à jour chaque nuit (un emprunt passe « en retard » sans que personne ne touche à la ligne) et qui finirait par contredire les dates. On le calcule à la demande, et une vue (chapitre 7) le rend aussi simple à lire qu'une colonne.

**Mini-projet 1**

@@sql ch01/x01-auteur@@

La colonne `livre.auteur` devient alors inutile ; on la garderait le temps de remplir les nouvelles tables, puis on la supprimerait.

## Chapitre 2

**Exercice 1**

@@sql ch02/x03-nouvel-exemplaire@@

**Exercice 2** — Awa Koné est référencée par la table `membre` **et** par la table `bibliothecaire` ; Oracle refuse avec ORA-02292 et cite la première contrainte qu'il vérifie :

@@req ch02/x04-erreur-supprimer-personne@@

**Exercice 3**

@@sql ch02/x02-prolonger@@

La condition `retour IS NULL` dans le `WHERE` protège contre la prolongation d'un emprunt déjà rendu : dans ce cas, « 0 rows updated ».

**Mini-projet 2**

@@sql ch02/x01-inscription@@

## Chapitre 3

**Exercice 1**

@@req ch03/x01-camus@@

**Exercice 2**

@@req ch03/x02-titres-longs@@

**Exercice 3** — `NULL` signifie « inconnu » : la comparaison `retour = NULL` n'est ni vraie ni fausse, elle est inconnue, et `WHERE` ne garde que les lignes où la condition est **vraie**. Il faut écrire `retour IS NULL`.

**Mini-projet 3**

@@req ch03/x03-jours-retard@@

Les emprunts 2 et 5 sont déjà rendus, mais en retard : ils comptent aussi.

## Chapitre 4

**Exercice 1** — *Les Fleurs du mal*, qui n'a aucun exemplaire, disparaîtrait : il ne resterait que la ligne du *Cahier d'un retour au pays natal*.

**Exercice 2**

@@req ch04/x01-deux-roles@@

**Exercice 3**

@@req ch04/x02-historique-ger001@@

**Mini-projet 4**

@@req ch04/x03-reservations@@

## Chapitre 5

**Exercice 1**

@@req ch05/x01-par-auteur@@

**Exercice 2**

@@req ch05/x02-jamais-emprunte-membre@@

**Exercice 3** — `annee NOT IN (1942, 1947, NULL)` équivaut à `annee <> 1942 AND annee <> 1947 AND annee <> NULL` ; la dernière comparaison est toujours inconnue, donc la condition entière n'est jamais vraie. La forme sûre est `NOT EXISTS (SELECT 1 FROM … WHERE … = l.id)`, qui ne compare jamais à `NULL` ; ou bien, avec `NOT IN`, exclure les `NULL` de la sous-requête (`WHERE colonne IS NOT NULL`).

**Mini-projet 5**

@@req ch05/x03-duree-moyenne@@

## Chapitre 6

**Exercice 1** — Candide est à égalité avec cinq autres livres (un emprunt chacun), derrière Germinal (1) et deux livres ex æquo à la 2<sup>e</sup> place. `RANK` donne 4 (les places 2 et 3 sont occupées par les ex æquo) ; `DENSE_RANK` donne 3 (pas de trou).

**Exercice 2**

@@req ch06/x01-part-du-genre@@

**Mini-projet 6**

@@req ch06/x02-ecart-moyenne@@

## Chapitre 7

**Exercice 1** — Non : seule la requête est enregistrée (dans le dictionnaire). Oracle l'exécute à chaque interrogation de la vue, sur les données et la date `horloge` du moment : le résultat est donc toujours à jour.

**Exercice 2** — `isbn` est protégé par une contrainte `UNIQUE` : au plus une ligne peut correspondre, Oracle le sait et fait un `UNIQUE SCAN`. Un membre peut avoir plusieurs emprunts : l'index `emprunt_membre_ix` n'est pas unique, et Oracle parcourt une **plage** de valeurs (`RANGE SCAN`).

**Exercice 3**

@@req ch07/x01-user-views@@

**Mini-projet 7**

@@req ch07/x02-vue-catalogue@@

*Les Fleurs du mal* apparaît aussi : il n'a aucun exemplaire, donc aucun de disponible. Le script recrée d'abord `emprunt_etat`, pour pouvoir être lancé seul.

## Chapitre 8

**Exercice 1** — Une contrainte `CHECK` ne voit que la ligne qu'elle vérifie ; elle ne peut pas compter les **autres** emprunts du membre. Une règle qui porte sur plusieurs lignes demande du code (une procédure, ou la couche Java).

**Exercice 2**

@@req ch08/x01-penalites-membre@@

**Exercice 3** — Après le trigger du chapitre, la réservation 1 est déjà `DISPONIBLE` ; rendre GER-001 rend disponible la suivante, la réservation 2 de Koffi Yao, jusqu'au 17 décembre (avec la procédure `rendre` du mini-projet) :

@@req ch08/x04-rendre-ger001@@

**Mini-projet 8**

@@req ch08/x02-rendre@@

Un deuxième appel sur le même emprunt :

@@req ch08/x03-erreur-rendre-deux-fois@@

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
