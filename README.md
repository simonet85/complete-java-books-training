# Série de livres Java pour débutants

Livres PDF en français, avec TP, exercices ★, mini-projets et corrigés, autour d'un même projet fil rouge : **la bibliothèque**. Tout le code des livres est exécuté (tests JUnit, scripts SQL lancés sur Oracle) et les résultats imprimés sont les sorties réelles.

| Tome | PDF | État |
|---|---|---|
| 0. Git et IntelliJ IDEA (à lire avant le tome 1) | `livres/Git_et_IntelliJ.pdf` | **écrit, à valider** |
| 1. Core Java (Java 17) | `livres/Core_Java_Fondations_et_Nouveautes.pdf` | validé |
| 2. Apprendre Quarkus (3.27 LTS, PostgreSQL) | `livres/Apprendre_Quarkus.pdf` | validé |
| 3. UML et modélisation | `livres/UML_et_modelisation.pdf` | validé |
| 4. SQL et Oracle (21c XE, SQL écrit pour 19c) | `livres/SQL_et_Oracle.pdf` | validé |
| 5. JPA approfondi (Hibernate 7.1, Oracle 21c XE) | `livres/JPA_approfondi.pdf` | **écrit, à valider** |
| 6. Docker et Kubernetes (Docker Desktop, Kubernetes 1.36) | `livres/Docker_et_Kubernetes.pdf` | **écrit, à valider** |

Hors série : `Java_EE_introduction_complete.pdf`, livre compagnon de l'article « A Complete Introduction to Java EE » (jessym.com).

## Organisation

```
livres/
  build.py, book.css          markdown -> HTML -> PDF (Edge headless), charte commune
  core-java.md, quarkus.md, uml.md, sql.md, jpa.md, conteneurs.md, git.md     sources assemblées (produites, à ne pas éditer)
  sources-<tome>/             gabarit <tome>.src.md + assemble.py (insère le code testé)
  code/
    bibliotheque/             tome 1 (Maven)
    bibliotheque-quarkus/     tome 2
    bibliotheque-uml/         tome 3 (25 tests)
    bibliotheque-sql/         tome 4 : schema.sql, donnees.sql, chapitres/chNN/*.sql, sorties/, executer.py
    bibliotheque-jpa/         tome 5 : entités, services, un test par chapitre + corrigés, sorties/ (SQL réel d'Hibernate)
    bibliotheque-git/         tome 0 : fichiers/ (versions des classes), chapitres/chNN/*.sh, executer.py (atelier isolé, dates fixes), verifier_raccourcis.py, sorties/
    bibliotheque-conteneurs/  tome 6 : api/ (l'API du tome 2 sur Oracle, Dockerfile), compose.yaml, k8s/, chapitres/chNN/*.sh, executer.py, sorties/
```

Le gabarit contient des marqueurs (`@@file`, `@@frag`, `@@uml`, `@@req`…) que `assemble.py` remplace par le code et les sorties réelles : on ne recopie jamais du code à la main dans le texte.

## Installer sur une nouvelle machine

Prérequis :

- JDK 17 et Maven 3.9 ;
- Python 3.12 avec `pip install markdown pygments pypdf pypdfium2 pillow numpy` ;
- Microsoft Edge (le chemin est dans `livres/build.py`, constante `EDGE`, à adapter hors Windows) ;
- Docker ;
- pour le tome UML seulement : PlantUML, via l'extension VS Code `jebbs.plantuml` (chemin du jar dans `livres/sources-uml/assemble.py`).

Base Oracle des tomes 4 et 5 (port **1522**, pour ne pas gêner une autre base sur 1521) :

```
docker run -d --name biblio-oracle -p 1522:1521 -e ORACLE_PASSWORD=biblio_system gvenzl/oracle-xe:21-slim-faststart
docker logs -f biblio-oracle        # attendre « DATABASE IS READY TO USE! »
```

`executer.py` crée lui-même l'utilisateur `biblio/biblio` dans `XEPDB1` (script `utilisateur.sql`, en SYSTEM).

## Reconstruire

Depuis `livres/` :

```
# tome 4 : exécuter les scripts sur Oracle puis assembler
python code/bibliotheque-sql/executer.py
python sources-sql/assemble.py sources-sql/sql.src.md sql.md
python build.py sql.md SQL_et_Oracle.pdf

# tome 3
(cd code/bibliotheque-uml && mvn test)
python sources-uml/assemble.py sources-uml/uml.src.md uml.md
python build.py uml.md UML_et_modelisation.pdf

# tome 5 : les tests ont besoin du conteneur biblio-oracle ; ils écrivent sorties/
rm code/bibliotheque-jpa/sorties/*.txt
(cd code/bibliotheque-jpa && mvn test)
python sources-jpa/assemble.py sources-jpa/jpa.src.md jpa.md
python build.py jpa.md JPA_approfondi.pdf

# tome 0 : quelques secondes ; les raccourcis sont lus dans IntelliJ IDEA (chemin en argument)
(cd code/bibliotheque-git && python executer.py && python verifier_raccourcis.py)
python sources-git/assemble.py sources-git/git.src.md git.md
python build.py git.md Git_et_IntelliJ.pdf

# tome 6 : Docker Desktop avec Kubernetes activé (mode kubeadm) ; environ 40 minutes
(cd code/bibliotheque-conteneurs && python executer.py)
python sources-conteneurs/assemble.py sources-conteneurs/conteneurs.src.md conteneurs.md
python build.py conteneurs.md Docker_et_Kubernetes.pdf
```

## Reprendre le tome JPA

**Fait :**

- projet Maven `livres/code/bibliotheque-jpa` : Java 17, Hibernate ORM 7.1.36 (Jakarta Persistence 3.2, celui de Quarkus 3.27), ojdbc11 ;
- entités du modèle de référence, mappées sur le schéma du tome SQL en mode `validate` : `Livre` (avec `Isbn` + `IsbnConverter`, `@Version`), `Exemplaire`, `Personne`, `Membre`, `Bibliothecaire`, `Emprunt` (état calculé), `Reservation` (`@Enumerated(STRING)`), `EmpruntEtat` (vue, `@Immutable`) ;
- `ServiceEmprunt` (verrou pessimiste sur le membre) et `ServiceReservation` (la règle du trigger du tome SQL, en Java) ;
- tests : `BaseDeTest` remet la base à zéro avant chaque test (`schema.sql` et `donnees.sql` lus directement dans `bibliotheque-sql`, puis `ajouts-jpa.sql`) ; `JournalSql` note le SQL envoyé par Hibernate et l'écrit dans `sorties/` ;
- un test par chapitre (`AtelierTest`, `EntitesTest`, `CycleDeVieTest`, `RelationsTest`, `ChargementTest`, `RequetesTest`, `ConcurrenceTest`, `BaseExistanteTest`, `SyntheseTest`) et les corrigés (`CorrigesTest`, `CorrigesPlsqlTest`) : 56 tests, tous verts sur Oracle 21c XE ;
- texte : `livres/sources-jpa/jpa.src.md` + `assemble.py` (marqueurs `@@file`, `@@frag`, `@@sql nom` = SQL réel de `sorties/nom.txt`, mis en lignes) ; PDF de 55 pages.

**Reste à faire :** relecture et validation du tome 5.

## Tome 6 : Docker et Kubernetes

- Projet `livres/code/bibliotheque-conteneurs` : l'API du tome 2 passée sur Oracle (`quarkus-jdbc-oracle`, `smallrye-health`, `GET /version`), configurée par variables d'environnement ; image `bibliotheque-api:1.0` (et 1.1 au chapitre 8).
- Chaque commande du livre est un script `chapitres/chNN/NN-nom.sh` ; `executer.py` les lance dans Git Bash et écrit les sorties réelles dans `sorties/` ; `remise-a-zero.sh` supprime tout ce que le livre crée (jamais `biblio-oracle`) avant chaque chapitre. Les lignes `# @cache` (attentes) sont exécutées mais pas imprimées.
- Points appris à l'exécution, gardés dans le livre : `./mvnw` ne marche pas avec `MSYS_NO_PATHCONV=1` (d'où `env -u`) ; un PVC Kubernetes arrive vide, contrairement à un volume Docker, d'où l'`initContainer` qui copie la base de l'image `faststart` ; sans `preStop`, une requête peut tomber sur un Pod qui s'arrête pendant une mise à jour.
- Kubernetes de Docker Desktop en mode **kubeadm** (`KubernetesMode` dans `settings-store.json`) : il partage les images de Docker ; en mode kind, il faudrait les recopier.

**Reste à faire :** relecture et validation du tome 6.

## Tome 0 : Git et IntelliJ IDEA

- Projet `livres/code/bibliotheque-git` : les commandes Git du livre (`chapitres/chNN/*.sh`), jouées par `executer.py` dans `atelier/` (ignoré), qui sert de `HOME` : la vraie configuration Git n'est jamais touchée. Dates de commit fixes : les identifiants (`9403feb`…) sont les mêmes à chaque exécution. Les chapitres s'enchaînent sur le même dépôt.
- IntelliJ (chapitres 6 et 7) ne s'exécute pas : `verifier_raccourcis.py` lit les raccourcis et les noms d'actions dans les fichiers d'IntelliJ IDEA 2025.3.2 et écrit les tableaux (`sorties/raccourcis*.md`) ; les descriptions de fenêtres ne sont pas vérifiées écran par écran (dit dans le livre).
- Sources : les livres Git et IntelliJ ajoutés à `Assets/` le 5 décembre 2026.

**Reste à faire :** relecture et validation du tome 0.

**Règles retenues :**

- tout ce que Hibernate mappe (colonne `version`, vue `emprunt_etat`) est dans la remise à zéro commune ;
- le trigger et les procédures du tome SQL (`plsql-tome-sql.sql`) ne sont créés que par les tests du chapitre 7, sinon la règle de réservation s'exécuterait deux fois ;
- démonstrations de concurrence sans threads : deux EntityManager à la suite, verrou pessimiste avec un délai d'attente de 0 ;
- chaque résultat cité dans le livre est vérifié par une assertion ;
- vider `sorties/` avant le `mvn test` final ;
- dans le texte : `@@frag` plutôt que `@@file`, environ 5 pages par chapitre, 40 à 60 pages au total.

**Plan des chapitres :**

- **0. L'atelier :** décalage objet-relationnel, `persistence.xml`, `find`.
- **1. Entités et attributs :** `@Column(name)`, IDENTITY, LocalDate, `@Enumerated`, AttributeConverter `Isbn`. Piège : en mode `validate`, `length`, `unique` et `nullable` ne protègent rien.
- **2. EntityManager et cycle de vie :** contexte de persistance, détection automatique des modifications, detach/merge, flush, remove. Piège : `equals`/`hashCode`.
- **3. Relations :** ManyToOne, OneToMany bidirectionnelle avec cascade et orphanRemoval (composition), OneToOne pour les rôles, côté propriétaire.
- **4. Chargement :** LAZY, N+1 compté avec `JournalSql`, JOIN FETCH, graphe d'entités, LazyInitializationException.
- **5. JPQL :** paramètres, projections en record (`LigneRetard`), agrégats, pagination, Criteria, requête native.
- **6. Concurrence :** `@Version` et verrouillage optimiste, `PESSIMISTIC_WRITE`. Cela corrige le piège « deux guichets » du tome SQL.
- **7. Réutiliser la base :** entité en lecture seule sur la vue, `StoredProcedureQuery` sur `emprunter`, fonction `penalite`, effet du trigger et `refresh`.
- **8. Synthèse :** ServiceEmprunt et ServiceReservation testés.
- **Annexes :**
  - A : corrigés ;
  - B : aide-mémoire ;
  - C : sources, dont Kurur et Parameswaran, *Mastering Java Persistence API (JPA)*, BPB Publications, 2022, la spécification Jakarta Persistence 3.2 et le guide Hibernate 7.1.

## Règles de la série

- Les ouvrages du dossier `Assets/` (non publié dans ce dépôt) servent de plan et de référence : ne jamais recopier leurs textes, exemples ni jeux de données ; les citer en annexe C (titre, auteurs, éditeur).
- Exemples toujours sur la bibliothèque ; Java 17 ; français.
- Un tome à la fois, avec un compte rendu « vérifié / non vérifié », puis validation avant le tome suivant.
