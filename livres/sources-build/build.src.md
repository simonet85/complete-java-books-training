% Maven et Gradle avancés : construire, versionner et publier la bibliothèque
<style>
/* propre au tome Build : étiquette « Résultat » et sorties longues */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { page-break-inside: auto; break-inside: auto; }
.hl pre { font-size: 7.9pt; line-height: 1.26; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 6.9pt; line-height: 1.2; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
table { break-inside: avoid; }
figure.schema { margin: 2mm 0 4mm; }
.toc .tp-part { margin-top: 2mm; }
.toc p { margin: 0 0 .6mm; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Maven<br>et Gradle avancés</div>
  <div class="s">Construire, versionner et publier<br>la bibliothèque</div>
  <div class="rule"></div>
  <div class="m">Maven 3.9.16 · Gradle 9.5.0 · Java 17 · JUnit 5.11.4 · JaCoCo 0.8.12<br>Multi-modules, BOM, profils, jars exécutables, publication et consommateurs</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le trentième de la série. Il reprend le fil rouge de la bibliothèque — des livres, un catalogue, des emprunts — et s'attaque à ce qui se passe **avant** la première ligne exécutée : le build. Un projet Java ne se réduit pas à des sources et à un IDE. Il se compile avec une version de Java, se teste avec des bibliothèques, s'archive avec un manifeste, se publie avec des métadonnées et se consomme depuis un autre projet. Tout cela se décrit, se versionne et se vérifie.

Le parti pris reste le même : chaque affirmation est produite par une commande. Un ordre de reactor, un arbre de dépendances, une version filtrée, un hash de jar, un POM publié, une sortie de test : tout est exécuté, écrit dans `sorties/`, puis inséré dans le texte par l'assembleur. Le livre ne raconte pas un build idéal ; il rejoue celui qui a produit ses chiffres.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box clair" markdown="1">
Des résultats exécutés, pas des captures d'écran

Toutes les sorties marquées **Résultat** viennent de `code/bibliotheque-build` et ont été produites par `executer.py` sur la machine de l'auteur : nettoyage des dépôts locaux, builds Maven et Gradle, publication, puis deux consommateurs indépendants. Les durées, les chemins absolus et les avertissements de démon Gradle changent d'une campagne à l'autre ; les versions, les compteurs, les hashes et les verdicts sont reproductibles.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven 3.9, Python 3 et Git Bash sous Windows. Gradle n'a pas besoin d'être installé : le projet fournit son wrapper, qui télécharge la distribution 9.5.0 au premier lancement. Comptez 10 à 20 minutes pour la première campagne, le temps de télécharger les plugins Maven et la distribution Gradle. Le chapitre 1 vérifie les versions ; le chapitre 10 rejoue la porte complète.
</div>

<h2 style="page-break-before: always">Sommaire</h2>

<div class="toc">
<p class="tp-part">Construire</p>
<p><span class="n">1</span>Le build comme code : du javac au reactor</p>
<p><span class="n">2</span>Multi-modules : parent, héritage, sélection</p>
<p><span class="n">3</span>BOM et convergence des versions</p>
<p class="tp-part">Adapter</p>
<p><span class="n">4</span>Profils, filtrage et build reproductible</p>
<p><span class="n">5</span>Surefire, Failsafe et couverture JaCoCo</p>
<p><span class="n">6</span>Le jar exécutable et l'ombrage</p>
<p><span class="n">7</span>Gradle : wrapper, projets nommés, catalogue</p>
<p class="tp-part">Publier</p>
<p><span class="n">8</span>Plateforme Gradle et POM publié</p>
<p><span class="n">9</span>Les consommateurs, vrai test de la publication</p>
<p class="tp-part">Vérifier</p>
<p><span class="n">10</span>La porte finale et le bilan</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire</p>
<p><span class="n">C</span>Sources et reproductibilité</p>
</div>

# Le build comme code : du javac au reactor {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre pourquoi un build doit être versionné, et non retapé dans un terminal ;
- reproduire l'échec d'une compilation `javac` isolée, sans classpath ;
- lire l'ordre du reactor Maven et le rôle de chaque module ;
- distinguer ce que calcule le build de ce que décide le développeur.
</div>

## Un projet n'est pas un dossier de sources

Tant qu'un projet tient dans un seul dossier, `javac` suffit. Dès qu'il se découpe en modules — le domaine, les règles, les services, la ligne de commande — la compilation dépend d'un **ordre** et d'un **classpath**. Le compilateur ne devine ni où sont les classes amont, ni dans quelle version elles ont été compilées, ni quelles bibliothèques tierces sont nécessaires. Un build est précisément le programme qui répond à ces questions.

Le mot « build » recouvre trois choses que l'on confond souvent :

| Ce que le build fait | Exemple dans la bibliothèque |
|---|---|
| il **compile** | Java 17, encodage UTF-8, release 17 |
| il **vérifie** | tests unitaires, tests d'intégration, convergence |
| il **produit** | jars, jar exécutable, POM, métadonnées de publication |

Un build écrit dans un fichier versionné — `pom.xml`, `build.gradle`, `settings.gradle` — est reproductible par une autre personne, sur une autre machine, six mois plus tard. Un build tapé dans un terminal ne laisse que l'historique de votre shell.

@@fig banc|À gauche, une compilation isolée qui ne connaît pas ses amonts ; à droite, un reactor qui déduit l'ordre des dépendances et construit six modules cohérents.@@

<div class="box clair" markdown="1">
En clair

Un build n'est pas un script de confort : c'est la **description exécutable** des dépendances du projet. Il dit avec quel Java on compile, quelles bibliothèques on utilise, comment on teste, ce qu'on archive et ce qu'on publie. Changer le build, c'est changer le produit.
</div>

## La compilation manuelle échoue pour une bonne raison

Le premier script vérifie l'outillage puis tente de compiler le module `application` seul, avec `javac`, sans classpath.

@@cmd ch01/01-outils@@

Les versions sont celles de la machine de l'auteur. Le dépôt contient deux descriptions parallèles du même projet : six `pom.xml` et six `build.gradle`, plus les fichiers de settings et les deux consommateurs. Cette dualité est volontaire : elle servira à comparer Maven et Gradle sur le même code.

@@cmd ch01/02-manuel@@

L'échec n'est pas un défaut de `javac`. `Emprunt` importe `fr.exemple.bibliotheque.domaine.Livre`, qui vit dans le module `domaine` ; `ServiceEmprunt` importe `Catalogue` et `Isbn`. Sans le jar de `domaine` sur le classpath, le compilateur ne peut pas résoudre ces symboles. La sortie le dit deux fois : « package does not exist » puis « cannot find symbol ».

<div class="box piege" markdown="1">
Piège — croire que l'IDE remplace le build

Votre IDE compile peut-être parce qu'il a mémorisé un classpath vieux de trois semaines, ou parce qu'il a deviné un module voisin. Ce n'est pas une preuve. Le build versionné est la seule description qui vaut pour la machine d'intégration, le collègue et la livraison. Si `mvn` ou `./gradlew` échoue, le projet échoue, même si l'IDE affiche du vert.
</div>

## Le reactor Maven

Maven ne compile pas les modules dans l'ordre du disque ni dans l'ordre alphabétique : il construit un graphe à partir des dépendances déclarées, puis trie les projets pour qu'un amont soit toujours construit avant son aval. Ce tri s'appelle le **reactor**.

Le parent déclare les six modules dans cet ordre :

@@frag xml pom.xml|<modules>|</modules>@@

Le script lance `validate`, la première phase du cycle de vie. Elle ne compile rien, mais elle force Maven à construire le reactor et à afficher son ordre.

@@cmd ch01/03-reactor@@

L'ordre observé est `parent`, `bom`, `domaine`, `regles`, `application`, `cli`, `integration`. Il ne correspond pas à l'ordre de déclaration : `regles` dépend de `domaine`, donc il passe après ; `application` dépend des deux, puis `cli` de `application`. Le parent arrive en premier parce que tous les modules l'ont pour parent. Le BOM arrive tôt parce qu'il est importé par les modules.

<div class="box clair" markdown="1">
En clair

Le reactor est un tri topologique. Vous ne choisissez pas l'ordre à la main : vous déclarez les dépendances, Maven en déduit un ordre valide. Un cycle de dépendances entre modules n'a pas de tri possible ; Maven s'arrête et le dit.
</div>

## Ce que le parent porte

Le parent n'est pas un module de code : son packaging est `pom`. Il centralise les versions de plugins, les propriétés communes et les règles du build. Les modules héritent de tout cela sans le répéter.

@@frag xml pom.xml|<properties>|</properties>@@

Trois propriétés méritent l'attention. `maven.compiler.release` fixe Java 17 pour tous les modules. `project.build.sourceEncoding` impose UTF-8, indépendamment de la plateforme. `project.build.outputTimestamp` fige l'horodatage des archives : nous y reviendrons au chapitre 4, car c'est la clé de la reproductibilité.

## TP guidé — jouer le premier chapitre

Depuis `livres/code/bibliotheque-build`, lancez :

```bash
python executer.py ch01
```

Ouvrez les trois fichiers de `sorties/ch01/`. Vérifiez que Java 17 et Maven 3.9 sont présents, que `javac` échoue bien avec un code 1, et que le reactor affiche sept projets dans l'ordre attendu. Ne passez pas au chapitre suivant avant d'avoir constaté l'échec manuel : tout le reste du livre consiste à le rendre impossible.

## Exercices

1. **Expliquer l'échec.** Pourquoi `javac application/**/*.java` échoue-t-il alors que tous les fichiers du module `application` sont présents ?
2. **Lire un ordre.** Le module `regles` est déclaré avant `application` dans le parent, mais `application` est construit après. Quelle information du POM explique cet ordre ?
3. **Justifier le versionnement.** Donnez deux conséquences concrètes d'un build non versionné pour une équipe de trois développeurs.

## À retenir

- Un build décrit les dépendances, les versions, les tests et les artefacts ; il se versionne avec le code.
- `javac` isolé échoue dès qu'un module dépend d'un autre : le classpath ne se devine pas.
- Le reactor Maven trie les modules selon leurs dépendances déclarées, pas selon l'ordre du disque.
- Le parent `pom` porte les propriétés et les versions de plugins ; les modules héritent.

# Multi-modules : parent, héritage, sélection {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer un **parent** d'un **agrégateur** et savoir pourquoi un projet cumule souvent les deux ;
- lire un POM de module court, sans versions de dépendances ;
- construire tout le projet, puis seulement une partie avec `-pl` et `-am` ;
- comprendre le piège du BOM importé, qui n'est pas un amont au sens de `-am`.
</div>

## Six modules, un parent, un BOM

La bibliothèque est découpée en six modules. Chacun a une responsabilité nommée, et les dépendances vont dans un seul sens : le domaine ne connaît personne, les règles connaissent le domaine, l'application connaît les deux, la CLI connaît l'application, l'intégration teste le tout.

@@fig modules|Le parent porte les règles communes ; le BOM fixe les versions ; les modules de code se chaînent du domaine vers la CLI ; l'intégration ne contient que des tests.@@

| Module | Rôle | Dépend de |
|---|---|---|
| `bibliotheque-bom` | versions et contraintes | JUnit BOM |
| `bibliotheque-domaine` | `Isbn`, `Livre`, `Catalogue` | — |
| `bibliotheque-regles` | `ReglesPret` | domaine |
| `bibliotheque-application` | `ServiceEmprunt`, `Bilan` | domaine, règles |
| `bibliotheque-cli` | `Main`, `BuildInfo` | application, commons-lang3 |
| `bibliotheque-integration` | `ParcoursIT` | application (test) |

Ce découpage n'est pas décoratif. Il rend les dépendances explicites : une classe du domaine ne peut pas appeler la CLI, parce que le module `domaine` ne la connaît pas. Le build devient un document d'architecture exécutable.

<div class="box clair" markdown="1">
En clair

Un **agrégateur** déclare des `<modules>` : il dit à Maven quoi construire ensemble. Un **parent** fournit une configuration héritée : propriétés, versions de plugins, gestion des dépendances. Le même POM peut être les deux, et c'est le cas ici. Un parent n'est pas obligatoirement un agrégateur ; un agrégateur n'est pas obligatoirement un parent.
</div>

## L'héritage en pratique

Le POM du module `domaine` tient en quelques dizaines de lignes. Il ne répète ni la version du projet, ni Java 17, ni l'encodage, ni les versions de plugins.

@@frag xml domaine/pom.xml|<dependencyManagement>|</dependencies>@@

Le bloc `<parent>` pointe vers `bibliotheque-build-parent`. Le module ne déclare que son `artifactId`, son nom, l'import du BOM et sa dépendance de test. C'est le signe d'un héritage sain : tout ce qui est commun est en haut, tout ce qui est spécifique est en bas.

Le script interroge Maven avec `help:evaluate` pour prouver que les valeurs sont bien héritées, et non recopiées.

@@cmd ch02/01-heritage@@

La version `1.0.0`, le parent, `release 17` et `UTF-8` sont lus **dans le module** `domaine`, alors qu'ils ne sont écrits que dans le parent. C'est l'héritage qui les fournit. Si vous changez la version du parent, tous les modules changent ; si vous changez `release`, tous les modules compilent pour la nouvelle cible.

## Construire tout, puis une partie

La construction complète sans tests produit six jars — un par module de code ou de test, le BOM n'ayant pas de jar.

@@cmd ch02/02-reactor@@

Les tailles racontent déjà l'histoire. Le jar du domaine pèse 7 145 octets ; celui de la CLI pèse 693 640 octets, parce que le plugin d'ombrage y a copié commons-lang3. Nous reviendrons sur ce jar au chapitre 6. Le jar `original-bibliotheque-cli-1.0.0.jar`, lui, pèse 6 012 octets : c'est le jar mince conservé par le plugin.

Pour ne construire qu'une partie, Maven propose deux options complémentaires : `-pl` sélectionne des projets, `-am` ajoute leurs amonts (« also make »). Le script construit la CLI et le BOM, avec leurs amonts.

@@cmd ch02/03-selection@@

Six projets sur sept sont construits : le parent, le BOM, le domaine, les règles, l'application et la CLI. Le module d'intégration est exclu, puisqu'il n'est pas un amont de la CLI. La sortie signale un détail important : le BOM a dû être nommé explicitement. Un BOM **importé** dans `dependencyManagement` n'est pas un amont au sens du graphe de dépendances ; `-am` ne le devine pas.

<div class="box piege" markdown="1">
Piège — `-pl cli -am` sans le BOM

Si le BOM n'est pas encore installé dans `~/.m2`, un build partiel qui l'importe échoue à la résolution, même si tous les modules de code sont présents. La solution n'est pas de retirer l'import : c'est de nommer le BOM dans la sélection, ou de l'installer une fois. Un build partiel reste un build : il a besoin de toutes ses entrées.
</div>

## TP guidé — vérifier l'héritage et la sélection

Depuis `livres/code/bibliotheque-build` :

```bash
python executer.py ch02
```

Dans `sorties/ch02/01-heritage.txt`, vérifiez que les quatre valeurs sont celles du parent. Dans `02-reactor.txt`, comptez les jars. Dans `03-selection.txt`, vérifiez que l'intégration est absente et que le BOM est présent. Essayez ensuite, à la main, `mvn -B -pl cli -am -DskipTests package` sans nommer le BOM : selon l'état de votre dépôt local, vous verrez l'échec annoncé par le piège.

## Exercices

1. **Parent ou agrégateur.** Le POM racine déclare à la fois `<modules>` et `<parent>` dans les modules. Quelles deux responsabilités assume-t-il ?
2. **POM court.** Pourquoi le POM du domaine ne contient-il aucune version pour `junit-jupiter` ? Où est-elle fixée ?
3. **Sélection.** Que construit exactement `mvn -pl application -am package` ? Listez les projets dans l'ordre.

## À retenir

- Un agrégateur déclare les modules ; un parent fournit la configuration héritée ; le même POM peut faire les deux.
- Les modules courts ne répètent ni version de projet, ni Java, ni versions de plugins.
- `-pl` sélectionne, `-am` ajoute les amonts ; un BOM importé doit être nommé.
- Les dépendances entre modules rendent l'architecture vérifiable par le build.

# BOM et convergence des versions {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'un BOM contient, et ce qu'il ne contient pas ;
- importer un BOM dans un module et vérifier que la version disparaît des dépendances ;
- provoquer un conflit de versions avec un exemple historique, puis le corriger par la règle `dependencyConvergence` ;
- lire un arbre de dépendances pour prouver la version retenue.
</div>

## Une version, un seul endroit

Sans BOM, chaque module écrit la version de chaque bibliothèque. Au début, tout le monde recopie la même. Puis l'un met à jour JUnit dans un module, l'autre oublie, et deux versions coexistent dans le même build. Le BOM répond à ce problème : il rassemble les versions dans un projet dédié, que les autres importent.

@@fig bom|Le BOM importe le BOM JUnit et fixe les versions de commons-lang3 et des modules de la bibliothèque ; les consommateurs écrivent le groupe et l'artefact, jamais la version.@@

<div class="box clair" markdown="1">
En clair

Un BOM (Bill of Materials) est un POM dont le packaging est `pom` et dont l'essentiel du contenu est un `<dependencyManagement>`. Il ne contient **aucune classe** et n'ajoute **aucune dépendance** : il apporte des **contraintes de version**. Importer un BOM, c'est dire « si j'utilise cette bibliothèque, prends cette version ».
</div>

## Le BOM de la bibliothèque

Le BOM du projet est court et lisible. Il importe le BOM JUnit, puis fixe quatre versions : commons-lang3 et les trois modules publiés.

@@file xml bom/pom.xml@@

Deux mécanismes cohabitent. Le BOM JUnit est **importé** avec `<type>pom</type>` et `<scope>import</scope>` : ses contraintes sont fusionnées dans le BOM de la bibliothèque. Les autres entrées sont de simples `<dependency>` dans `dependencyManagement` : elles fixent une version sans ajouter la dépendance.

Le module `application` importe ce BOM et déclare ses dépendances sans version.

@@cmd ch03/01-arbre@@

L'arbre montre `domaine` et `regles` en version `1.0.0`, sans qu'aucune version n'ait été écrite dans le POM du module. C'est le BOM qui a fourni les deux. L'arbre runtime de la CLI montre en plus `commons-lang3:3.17.0`, également fourni par le BOM.

<div class="box piege" markdown="1">
Piège — confondre import et dépendance

Importer un BOM n'ajoute pas JUnit, commons-lang3 ou les modules au classpath. Si vous importez le BOM sans déclarer la dépendance, vous n'aurez rien de plus. Le BOM ne fait que répondre à la question « quelle version ? » lorsque la dépendance est demandée.
</div>

## Un conflit réel, mesuré

Pour comprendre l'intérêt de la convergence, le dépôt contient un projet historique minimal, `exemples/legacy`. Il déclare commons-lang3 en 3.17.0 et commons-text en 1.12.0, et active la règle `dependencyConvergence`.

@@frag xml exemples/legacy/pom.xml|<dependencies>|</dependencies>@@

commons-text 1.12.0 dépend lui-même de commons-lang3 3.14.0. Le projet demande donc deux versions du même artefact : 3.17.0 en direct, 3.14.0 par transitivité. Sans règle, Maven choisirait silencieusement une version — la plus proche dans l'arbre — et le build passerait. Avec `dependencyConvergence`, il refuse.

@@cmd ch03/02-convergence-avant@@

L'échec est explicite : « Dependency convergence error for org.apache.commons:commons-lang3:jar:3.17.0 », avec les deux chemins. Le code Maven vaut 1, et le script vérifie que l'échec a bien eu lieu ; un succès inattendu ferait échouer la campagne.

La correction ne consiste pas à supprimer la règle, mais à **choisir** la version. Le BOM de la bibliothèque fixe commons-lang3 à 3.17.0 ; tous les modules qui l'importent convergent. Le parent active la règle pour tous les modules, et le projet passe.

@@cmd ch03/03-convergence-propre@@

La règle est exécutée à la phase `validate`, avant toute compilation. Un conflit est donc détecté en moins d'une seconde, et non après trois minutes de tests. C'est le bon moment pour échouer : tôt, avec un message qui nomme les deux chemins.

## TP guidé — provoquer puis corriger la divergence

Depuis `livres/code/bibliotheque-build` :

```bash
python executer.py ch03
```

Lisez `02-convergence-avant.txt` et repérez les deux branches qui mènent à commons-lang3. Ouvrez ensuite le POM du BOM et cherchez la ligne qui fixe 3.17.0. Enfin, dans `03-convergence-propre.txt`, vérifiez que les sept modules passent `validate` et que l'arbre de l'application ne contient que des versions `1.0.0`.

## Exercices

1. **Contenu.** Un BOM peut-il contenir une classe Java ? Pourquoi ?
2. **Conflit.** Dans l'exemple historique, quelles deux versions de commons-lang3 sont en présence, et par quels chemins ?
3. **Correction.** Où faut-il corriger le conflit : dans chaque module, dans le parent, ou dans le BOM ? Justifiez.

## À retenir

- Un BOM ne contient que des contraintes : il fixe des versions, il n'ajoute pas de dépendances.
- Importer un BOM fusionne son `dependencyManagement`, y compris les BOM qu'il importe lui-même.
- `dependencyConvergence` transforme un choix silencieux en erreur explicite, dès `validate`.
- La version se corrige à un seul endroit : le BOM, importé par les modules.

# Profils, filtrage et build reproductible {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- activer un profil Maven et vérifier son effet dans le produit, pas seulement dans le POM ;
- filtrer une ressource pour injecter version et profil sans modifier le code ;
- comprendre pourquoi deux builds propres doivent produire le même octet ;
- vérifier la reproductibilité par deux hashes SHA-256 identiques.
</div>

## La même source, deux valeurs

Un build ne sert pas seulement à compiler : il adapte le produit à un contexte. Le nom du profil, la version, l'URL d'un service ou un drapeau de fonctionnalité peuvent changer sans qu'une ligne de Java change. Maven appelle cela un **profil** ; le filtrage de ressources transporte les valeurs jusqu'au jar.

@@fig profils|La même ressource `build.properties` contient des marqueurs ; le profil choisi les remplace au moment du build, et l'horodatage fixe rend le jar reproductible.@@

Le projet déclare un profil `prod` qui change une seule propriété, `build.profil`. La valeur par défaut est `dev`.

@@frag xml pom.xml|<profiles>|</profiles>@@

La ressource source contient des marqueurs, et non des valeurs.

@@file properties cli/src/main/resources/build.properties@@

Le module `cli` active le filtrage sur `src/main/resources`. Maven remplace `${project.version}` et `${build.profil}` au moment de copier la ressource dans `target/classes`. Le code Java, lui, lit simplement le fichier avec `Properties` ; il ne sait pas comment la valeur a été produite.

## Vérifier le profil dans le produit

Le script construit deux fois la CLI, une fois avec le profil par défaut, une fois avec `-Pprod`, puis exécute le jar et extrait la ligne de bannière.

@@cmd ch04/01-profils@@

La différence est visible dans le produit : « profil dev » puis « profil prod ». Le profil ne change pas la version de la bibliothèque ; il change le **contenu** de la ressource filtrée. C'est exactement ce qu'on attend d'un build paramétrable : une valeur injectée, un code inchangé.

<div class="box clair" markdown="1">
En clair

Un profil est un jeu de configuration activable. Il peut changer des propriétés, des dépendances, des plugins ou des exécutions. Utilisez-le pour des **contextes de build** — dev, prod, intégration — et non pour des variantes métier du produit. Une variante métier se modélise dans le code, pas dans le POM.
</div>

## Le filtrage, étape par étape

Le second script montre la ressource avant et après filtrage.

@@cmd ch04/02-filtrage@@

À gauche, les marqueurs. À droite, les valeurs. Le fichier filtré vit dans `target/classes`, pas dans `src` : la source reste propre, et un `mvn clean` efface le résultat. C'est une règle importante : ne jamais écrire les valeurs filtrées dans les sources, sinon le prochain build les filtrerait à nouveau.

<div class="box piege" markdown="1">
Piège — filtrer des secrets

Le filtrage remplace aussi les valeurs venues de `settings.xml` ou de l'environnement. Un mot de passe dans une ressource filtrée finit dans le jar, donc dans toutes les copies. Pour un secret, utilisez une variable d'environnement lue à l'exécution, ou un coffre ; ne le filtrez pas dans un artefact publié.
</div>

## Deux builds, un seul hash

Un build est **reproductible** si deux constructions propres des mêmes sources, avec le même outillage, produisent des artefacts identiques octet pour octet. Sans précaution, ce n'est pas le cas : les archives contiennent l'horodatage de chaque fichier et l'ordre des entrées dépend du système de fichiers.

Le parent fixe `project.build.outputTimestamp` à `2026-01-01T00:00:00Z`. Le script construit deux fois le module `domaine`, copie chaque jar et compare les hashes.

@@cmd ch04/03-reproductible@@

Les deux hashes sont identiques, et les fichiers font 7 145 octets chacun. La date fixe supprime la variation temporelle ; l'ordre stable des entrées supprime la variation du système de fichiers. La preuve est un hash, pas une impression.

<div class="box clair" markdown="1">
En clair

La reproductibilité ne signifie pas que tous les outils produisent le même jar. Elle signifie qu'**un même outil**, avec les mêmes entrées, produit le même résultat. Un jar Maven et un jar Gradle peuvent différer légitimement : leurs manifestes et leurs métadonnées ne sont pas écrits par le même programme.
</div>

## TP guidé — changer de profil sans changer de code

Depuis `livres/code/bibliotheque-build` :

```bash
python executer.py ch04
```

Vérifiez les deux bannières dans `01-profils.txt`, puis la ressource filtrée dans `02-filtrage.txt`. Dans `03-reproductible.txt`, comparez les deux hashes caractère par caractère. Enfin, à la main, lancez `mvn -B -pl cli -am clean package -DskipTests -Pprod` et exécutez le jar : la bannière doit afficher `prod`.

## Exercices

1. **Profil par défaut.** Pourquoi le profil `prod` n'est-il pas actif par défaut ? Quel risque évite-t-on ?
2. **Filtrage.** Quel est l'intérêt de filtrer `build.properties` plutôt que d'écrire la version en dur dans `BuildInfo` ?
3. **Reproductibilité.** Si deux builds du même module donnent des hashes différents, citez deux causes possibles et la propriété qui les neutralise.

## À retenir

- Un profil change la configuration du build ; son effet doit être visible dans le produit.
- Le filtrage copie les sources vers `target/classes` en remplaçant les marqueurs ; les sources restent intactes.
- Ne filtrez jamais un secret dans un artefact publié.
- `outputTimestamp` et l'ordre stable des entrées rendent un jar reproductible ; la preuve est un hash identique.

# Surefire, Failsafe et couverture JaCoCo {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer tests unitaires et tests d'intégration par leur nom et leur plugin ;
- lire les phases `test` et `verify` et savoir ce que chacune ajoute ;
- compter les tests par module à partir des rapports XML, pas de la console ;
- lire une couverture JaCoCo et repérer le module le moins couvert.
</div>

## Deux familles de tests, deux plugins

Maven ne décide pas seul qu'un test est unitaire ou d'intégration : il applique des conventions de nommage. **Surefire** exécute les classes qui finissent par `Test`, `Tests` ou `TestCase` à la phase `test`. **Failsafe** exécute celles qui finissent par `IT` ou `ITCase` aux phases `integration-test` puis `verify`.

@@fig cycle|Le cycle de vie du projet : validate vérifie les règles, compile produit les classes, test lance Surefire, package archive, verify ajoute Failsafe et JaCoCo, install publie dans le dépôt local.@@

Cette séparation n'est pas administrative. Un test unitaire doit être rapide et isolé ; un test d'intégration peut démarrer un parcours complet, lire un fichier, appeler une base. On veut pouvoir lancer les premiers à chaque sauvegarde et les seconds à chaque livraison.

<div class="box clair" markdown="1">
En clair

`mvn test` s'arrête après les tests unitaires. `mvn verify` va plus loin : il exécute les tests d'intégration, produit les rapports, puis vérifie que tout est cohérent. La phase `verify` est la porte naturelle d'une livraison.
</div>

## Les tests unitaires

Le script lance `mvn clean test` et ne garde que les lignes utiles, puis synthétise les rapports XML.

@@cmd ch05/01-surefire@@

Trente-deux tests unitaires passent : 15 dans le domaine, 5 dans les règles, 9 dans l'application, 3 dans la CLI. Le module d'intégration n'apparaît pas : il ne contient aucune classe de production et ses tests finissent par `IT`, donc Surefire les ignore.

La synthèse ne lit pas la console : elle parcourt `*/target/surefire-reports/*.xml`. C'est une garantie de véracité. La console de Maven peut être tronquée par un `grep` ou un `-q` ; les rapports XML, eux, sont complets.

## Les tests d'intégration

Le module `integration` ne contient que des tests. Son POM active Failsafe avec les goals `integration-test` et `verify`.

@@frag xml integration/pom.xml|<build>|</build>@@

Le test `ParcoursIT` construit un catalogue, emprunte deux livres et vérifie le bilan complet, y compris le plafond de pénalité.

@@file java integration/src/test/java/fr/exemple/bibliotheque/integration/ParcoursIT.java@@

Le script lance `mvn verify` et synthétise les deux familles de rapports.

@@cmd ch05/02-failsafe@@

Trente-quatre tests au total : 32 unitaires et 2 d'intégration, aucun échec. Failsafe a exécuté `ParcoursIT`, puis la phase `verify` a validé le résultat. La différence avec `test` n'est pas seulement quantitative : `verify` a aussi produit les rapports JaCoCo, car le parent attache `jacoco:report` à cette phase.

<div class="box piege" markdown="1">
Piège — un test d'intégration qui ne s'exécute jamais

Si vous nommez une classe `ParcoursIntegration` au lieu de `ParcoursIT`, Failsafe ne la verra pas, et le build sera vert sans avoir testé le parcours. Vérifiez toujours le nombre de tests exécutés dans les rapports, pas seulement le mot « BUILD SUCCESS ».
</div>

## La couverture, module par module

JaCoCo mesure les lignes exécutées par les tests. Le script agrège les rapports `jacoco.xml` produits à `verify`.

@@cmd ch05/03-jacoco@@

La couverture totale est de 96,1 % (122 lignes sur 127). Le domaine, les règles et l'application sont à 100 % ; la CLI est à 88,4 % (38 sur 43), parce que ses méthodes d'affichage ne sont pas toutes exercées. Ce n'est pas un échec : le projet produit un rapport, il n'impose pas encore de seuil. Un seuil se décide, s'écrit et se justifie ; nous en reparlerons à la porte finale.

<div class="box clair" markdown="1">
En clair

La couverture mesure ce que les tests **traversent**, pas ce qu'ils **prouvent**. Une ligne exécutée sans assertion est couverte et pourtant non vérifiée. Lisez la couverture comme un radar de zones oubliées, pas comme un certificat de qualité.
</div>

## TP guidé — compter les tests dans les rapports

Depuis `livres/code/bibliotheque-build` :

```bash
python executer.py ch05
```

Dans `01-surefire.txt`, vérifiez les 32 tests unitaires. Dans `02-failsafe.txt`, vérifiez les 2 tests d'intégration et le total de 34. Dans `03-jacoco.txt`, repérez le module à 88,4 %. Ouvrez ensuite `cli/target/site/jacoco/index.html` et cherchez la classe la moins couverte.

## Exercices

1. **Nommage.** Pourquoi `ParcoursIT` est-il exécuté par Failsafe et non par Surefire ?
2. **Module d'intégration.** Pourquoi le module `integration` ne produit-il aucune classe de production, et pourquoi dépend-il de l'application en scope `test` ?
3. **Couverture.** La CLI est à 88,4 %. Faut-il ajouter un test pour chaque ligne manquante ? Que mesurerait un tel test ?

## À retenir

- Surefire exécute `*Test` à la phase `test` ; Failsafe exécute `*IT` à `integration-test` et `verify`.
- `mvn test` ne voit pas les tests d'intégration ; `mvn verify` les ajoute et produit les rapports.
- Les rapports XML sont la source de vérité ; la console n'est qu'un résumé.
- La couverture repère les zones non exercées ; elle ne prouve pas les assertions.

# Le jar exécutable et l'ombrage {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre pourquoi un jar mince ne démarre pas avec `java -jar` ;
- configurer `maven-shade-plugin` pour produire un jar autonome ;
- lire un manifeste et compter les entrées d'une archive ;
- mesurer l'écart entre le jar d'origine et le jar ombragé, et en connaître les coûts.
</div>

## Un jar n'est pas un programme

Un jar ordinaire contient les classes du module, pas celles de ses dépendances. `java -jar` cherche une classe `Main-Class` dans le manifeste, puis charge les classes nécessaires depuis le jar. Si `Main` appelle `StringUtils`, la classe vient de commons-lang3, qui n'est pas dans l'archive : l'exécution échoue.

@@fig shade|À gauche, le jar mince : 6 012 octets, 14 entrées, aucun manifeste exécutable. À droite, le jar ombragé : 693 640 octets, 459 entrées, dont 413 issues de commons-lang3.@@

Le module `cli` utilise commons-lang3 pour construire la ligne de séparation de la bannière (`StringUtils.repeat("=", 60)`). C'est une dépendance réelle, pas un exemple artificiel. Sans elle, le jar mince démarrerait peut-être ; avec elle, il ne peut pas.

<div class="box clair" markdown="1">
En clair

Un jar **mince** contient le code du module et déclare ses dépendances dans le POM. Un jar **ombragé** (fat jar, uber jar) copie les classes des dépendances dans l'archive. Le premier est petit et compose avec un classpath ; le second est autonome mais plus gros et plus difficile à auditer.
</div>

## Configurer l'ombrage

Le module `cli` active le filtrage de ressources et le plugin d'ombrage à la phase `package`.

@@frag xml cli/pom.xml|<build>|</build>@@

Trois réglages comptent. `createDependencyReducedPom=false` conserve le POM d'origine : le jar publié déclarera toujours ses dépendances, même si elles sont déjà copiées. Le `ManifestResourceTransformer` écrit `Main-Class`, ce qui rend `java -jar` possible. Le `ServicesResourceTransformer` fusionne les fichiers `META-INF/services`, utilisés par les mécanismes de fournisseur de services.

## Avant et après, mesurés

Le script construit la CLI, liste les jars, puis inspecte les deux archives.

@@cmd ch06/01-shade@@

Le jar principal est le jar ombragé : 693 640 octets, 459 entrées, dont 413 viennent de commons-lang3. Le jar d'origine est conservé à côté, avec le préfixe `original-` : 6 012 octets, 14 entrées, aucune classe commons-lang3, pas de `Main-Class`.

L'exécution confirme la différence.

@@cmd ch06/02-execution@@

Le jar ombragé démarre seul et affiche le catalogue, les emprunts et le bilan. Aucun classpath n'est fourni : tout est dans l'archive. C'est le comportement attendu d'un outil en ligne de commande distribué à un utilisateur qui n'a que Java.

Le script suivant montre l'échec du jar mince, puis le succès du jar ombragé.

@@cmd ch06/03-avant-propre@@

Le message « no main manifest attribute » est précis : le jar mince n'a pas de `Main-Class`. Même si on ajoutait le manifeste, l'exécution échouerait à l'appel de `StringUtils`. L'ombrage règle les deux problèmes à la fois.

<div class="box piege" markdown="1">
Piège — ombrager sans regarder les licences

Copier les classes d'une dépendance, c'est redistribuer son code. Il faut conserver les fichiers de licence, respecter les obligations de la licence (mention, notice) et suivre les mises à jour de sécurité de la dépendance. Un fat jar fige la version : il ne bénéficie plus des corrections publiées tant qu'on ne reconstruit pas.
</div>

## TP guidé — inspecter les deux jars

Depuis `livres/code/bibliotheque-build` :

```bash
python executer.py ch06
```

Dans `01-shade.txt`, comparez les tailles et le nombre d'entrées. Dans `02-execution.txt`, vérifiez que le programme complet s'affiche. Dans `03-avant-propre.txt`, vérifiez le code 1 du jar mince. À la main, ouvrez le jar avec un outil d'archive et cherchez `META-INF/MANIFEST.MF` : la ligne `Main-Class` doit pointer vers `fr.exemple.bibliotheque.cli.Main`.

## Exercices

1. **Pourquoi garder l'original ?** Le plugin conserve `original-bibliotheque-cli-1.0.0.jar`. À quoi sert-il encore après l'ombrage ?
2. **Services.** Que se passerait-il si deux dépendances déclaraient un fichier `META-INF/services` et qu'on se contentait de copier les fichiers sans les fusionner ?
3. **Coût.** Citez deux inconvénients d'un fat jar par rapport à un jar mince accompagné de ses dépendances.

## À retenir

- Un jar mince ne contient pas ses dépendances ; `java -jar` exige un `Main-Class`.
- `maven-shade-plugin` copie les dépendances, écrit le manifeste et fusionne les services.
- Le jar d'origine est conservé pour l'inspection et la publication du modèle réduit.
- L'ombrage a un coût : taille, licences, mises à jour et audit des classes copiées.

# Gradle : wrapper, projets nommés, catalogue {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- utiliser le wrapper pour figer la version de Gradle ;
- nommer les projets Gradle comme les artefacts Maven, indépendamment des dossiers ;
- centraliser les versions dans un catalogue `libs.versions.toml` ;
- lire `dependencyInsight` et distinguer une dépendance directe d'une contrainte.
</div>

## Le même projet, un autre outil

Gradle n'est pas une variante cosmétique de Maven. Il décrit le build dans un langage — ici Groovy — et calcule un graphe de tâches. Le résultat doit être comparable : mêmes modules, mêmes coordonnées, mêmes versions, mêmes tests. C'est ce que ce chapitre vérifie.

@@fig publication-detail|Le wrapper fige Gradle 9.5.0 ; `settings.gradle` déclare six projets nommés ; le catalogue centralise les versions ; le BOM est une plateforme Java publiée comme POM.@@

## Le wrapper

Le wrapper est un petit script versionné avec le projet. Il télécharge la distribution Gradle indiquée et l'exécute. Personne n'a besoin d'installer Gradle globalement, et tout le monde utilise la même version.

@@cmd ch07/01-wrapper@@

La version affichée est 9.5.0, avec Kotlin 2.3.20 et Groovy 4.0.29. Ces versions viennent du wrapper, pas de la machine. Le premier lancement télécharge la distribution ; les suivants la réutilisent depuis le cache.

<div class="box clair" markdown="1">
En clair

Le wrapper est à Gradle ce que le `pom.xml` est à Maven : une déclaration versionnée. `./gradlew` est le seul exécutable dont vous avez besoin. Sur la machine d'intégration, aucun `gradle` global n'est requis.
</div>

## Des projets nommés comme les artefacts

Par défaut, Gradle nomme un projet d'après son dossier. Ici, les dossiers s'appellent `bom`, `domaine`, `cli`, etc., mais les coordonnées publiées doivent être `bibliotheque-bom`, `bibliotheque-domaine`, `bibliotheque-cli`. Le fichier `settings.gradle` fait la correspondance explicitement.

@@file groovy settings.gradle@@

Chaque `include` déclare le nom du projet ; chaque `projectDir` pointe vers le dossier. Sans cette correspondance, Gradle publierait des artefacts nommés `bom` ou `application`, et le consommateur Maven ne les trouverait pas. C'est un piège que la campagne a rencontré : les coordonnées doivent être identiques des deux côtés.

Le script liste la hiérarchie.

@@cmd ch07/02-projets@@

Les six projets portent bien les noms `bibliotheque-*`, et les emplacements montrent les dossiers courts. La racine s'appelle `bibliotheque-build`. Cette séparation entre **nom logique** et **emplacement** est ce qui permet à Gradle et Maven de publier les mêmes coordonnées.

## Le catalogue de versions

Gradle moderne centralise les versions dans `gradle/libs.versions.toml`. Le fichier est lisible par les humains et par l'outil.

@@file toml gradle/libs.versions.toml@@

Le catalogue déclare trois versions et quatre bibliothèques. Dans les scripts, on écrit `libs.junit.jupiter` ou `libs.commons.lang3` : Gradle génère des accesseurs typés, et une faute de nom devient une erreur de configuration, pas une dépendance silencieusement absente.

Le build racine applique les réglages communs : groupe, version, Java 17, UTF-8, JUnit Platform, archives reproductibles et dépôt de publication.

@@file groovy build.gradle@@

Le bloc `subprojects` évite de répéter la configuration dans six fichiers. Le bloc `plugins.withId('java')` n'applique la toolchain et le lanceur JUnit qu'aux projets Java. Le bloc `plugins.withId('maven-publish')` configure le dépôt local de publication pour les projets qui publient.

Le module `cli` illustre le reste : application, dépendances sans version, filtrage de la ressource et publication.

@@file groovy cli/build.gradle@@

`implementation platform(project(':bibliotheque-bom'))` importe les contraintes du BOM local ; `implementation project(':bibliotheque-application')` déclare la dépendance amont ; `libs.commons.lang3` vient du catalogue. Le bloc `processResources` remplace les marqueurs de `build.properties` avec la propriété Gradle `buildProfil`, par défaut `dev`.

## Lire une version retenue

Le script demande à Gradle pourquoi commons-lang3 est en 3.17.0 dans le runtime de la CLI.

@@cmd ch07/03-catalogue@@

La première ligne est la plus importante : `commons-lang3:3.17.0 (by constraint)`. La version ne vient pas d'une dépendance directe du module, mais d'une **contrainte** apportée par le BOM. L'arbre qui suit montre les chemins : le BOM, puis les projets qui l'importent. La sortie est volontairement limitée aux premières lignes par le script ; l'arbre complet continue vers le domaine.

<div class="box piege" markdown="1">
Piège — un projet Gradle nommé comme son dossier

Si vous oubliez `projectDir` ou si vous renommez un dossier, les coordonnées publiées changent sans que le code change. Le build reste vert, mais le consommateur ne trouve plus l'artefact. Vérifiez toujours les coordonnées dans `build/repo-gradle` après une publication.
</div>

## TP guidé — comparer les deux arborescences

Depuis `livres/code/bibliotheque-build` :

```bash
python executer.py ch07
```

Vérifiez la version du wrapper, les six noms de projets et la mention `by constraint` dans `03-catalogue.txt`. Ouvrez ensuite `settings.gradle` et `libs.versions.toml` côte à côte : chaque projet doit avoir un nom, chaque version doit avoir une source unique.

## Exercices

1. **Wrapper.** Quel problème résout le wrapper qu'un Gradle installé globalement ne résout pas ?
2. **Noms.** Pourquoi le nom du projet Gradle ne peut-il pas être laissé au nom du dossier dans ce projet ?
3. **Catalogue.** Quels avantages un catalogue de versions apporte-t-il par rapport à des versions écrites dans chaque `build.gradle` ?

## À retenir

- Le wrapper fige la version de Gradle et la rend identique sur toutes les machines.
- `settings.gradle` sépare le nom logique du projet de son dossier ; les coordonnées publiées en dépendent.
- Le catalogue `libs.versions.toml` centralise versions et bibliothèques avec des accesseurs typés.
- `dependencyInsight` distingue une dépendance directe d'une contrainte de plateforme.

# Plateforme Gradle et POM publié {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- transformer le BOM Maven en plateforme Gradle `java-platform` ;
- publier cinq coordonnées avec `maven-publish` dans un dépôt local ;
- lire un POM publié : `dependencyManagement`, imports, dépendances ;
- distinguer le POM Maven du fichier `.module` Gradle et comprendre les checksums.
</div>

## Deux dépôts locaux, deux preuves

Publier ne signifie pas « copier un jar dans un dossier ». Publier signifie écrire un ensemble de fichiers — artefact, POM, métadonnées, checksums — dans une arborescence que d'autres outils savent lire. Maven publie dans `~/.m2/repository` avec `install` ; Gradle publie dans `build/repo-gradle` avec `publish`.

@@fig publication|Maven installe dans le dépôt local ; Gradle publie dans un dépôt de build ; les deux consommateurs importent le BOM et n'écrivent aucune version.@@

Le dépôt Gradle est un simple dossier. Il pourrait être un dépôt distant, un partage réseau ou un registre d'entreprise : seule l'URL change. Pour le livre, un dossier local rend la campagne autonome et inspectable.

<div class="box clair" markdown="1">
En clair

Un artefact publié n'est pas seulement un jar. C'est un trio : le binaire, les métadonnées qui disent comment l'utiliser, et les checksums qui permettent de vérifier l'intégrité. Sans métadonnées, le jar est un fichier ; avec elles, c'est une dépendance.
</div>

## La plateforme Gradle

Le BOM Maven ne peut pas être réutilisé tel quel par Gradle. Gradle fournit un plugin dédié, `java-platform`, qui joue le même rôle : un ensemble de contraintes, sans code.

@@file groovy bom/build.gradle@@

`allowDependencies()` autorise la plateforme à importer un autre BOM, ici `libs.junit.bom`. Les `constraints` fixent commons-lang3 et les trois modules. La publication `from components.javaPlatform` produit un POM dont le `dependencyManagement` contient ces contraintes.

## Publier et inspecter

Le script nettoie le dépôt Gradle, publie, puis liste les POM produits.

@@cmd ch08/01-publication@@

Cinq POM sont publiés : application, bom, cli, domaine et règles. L'intégration ne publie pas, car elle ne contient que des tests. La sortie Gradle est verbeuse — avertissement de démon, tâches — mais la fin est nette : `BUILD SUCCESSFUL`, 24 tâches dont 15 exécutées.

Le consommateur Gradle du dépôt vérifie que la plateforme publiée fixe bien les versions.

@@cmd ch08/02-plateforme@@

`bibliotheque-application:1.0.0 (by constraint)` : la version vient de la plateforme. `junit-jupiter:5.11.4 (by constraint)` : elle vient du BOM JUnit importé par la plateforme. Les attributs de variante (`java-runtime`, `jvm.version 17`) montrent que Gradle ne résout pas seulement un nom et une version, mais une **variante** compatible avec le consommateur.

## Lire les POM publiés

Le script résume deux POM avec un outil Python : celui du BOM et celui de l'application.

@@cmd ch08/03-pom-publie@@

Le POM du BOM contient cinq entrées de `dependencyManagement` : commons-lang3, les trois modules et l'import de `junit-bom` avec `type=pom` et `scope=import`. Le POM de l'application importe le BOM et déclare le domaine et les règles en version `1.0.0`. C'est exactement ce qu'un consommateur Maven a besoin de lire.

<div class="box clair" markdown="1">
En clair

Un POM publié est un **contrat**. Il dit quelles dépendances sont nécessaires, dans quelles versions, et quels BOM importer. Si le contrat est faux, le build du producteur peut rester vert et le build du consommateur échouer. C'est pourquoi les chapitres 9 et 10 testent la consommation, pas seulement la publication.
</div>

<div class="box piege" markdown="1">
Piège — publier avant de nettoyer le dépôt

Si vous changez les coordonnées ou supprimez un module, un ancien POM peut rester dans `build/repo-gradle` et tromper le consommateur. Le script supprime le dépôt avant de publier. En intégration continue, publiez dans un dépôt versionné ou nettoyez explicitement.
</div>

## TP guidé — inspecter le dépôt publié

Depuis `livres/code/bibliotheque-build` :

```bash
python executer.py ch08
```

Dans `01-publication.txt`, comptez les cinq POM. Dans `02-plateforme.txt`, repérez les deux mentions `by constraint`. Dans `03-pom-publie.txt`, vérifiez l'import de `junit-bom` et les deux dépendances de l'application. Ouvrez ensuite le fichier `.module` du domaine dans `build/repo-gradle` : il contient les variantes que Gradle utilise.

## Exercices

1. **Plateforme.** Pourquoi `java-platform` a-t-il besoin de `allowDependencies()` pour importer le BOM JUnit ?
2. **POM et module.** Qu'apporte le fichier `.module` qu'un POM ne contient pas ?
3. **Dépôt.** Pourquoi un dossier local suffit-il pour le livre, et que faudrait-il changer pour publier dans un registre d'entreprise ?

## À retenir

- `java-platform` reproduit un BOM côté Gradle ; `allowDependencies()` permet d'importer un autre BOM.
- `maven-publish` écrit POM, `.module` et checksums dans le dépôt configuré.
- Le POM publié est le contrat lu par les consommateurs Maven ; le `.module` porte les variantes Gradle.
- Nettoyez le dépôt avant de publier pour éviter les métadonnées périmées.

# Les consommateurs, vrai test de la publication {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- construire un consommateur Maven et un consommateur Gradle indépendants ;
- vérifier qu'aucune version n'est écrite chez le consommateur ;
- prouver que les métadonnées publiées suffisent à compiler et tester ;
- croiser les artefacts : Maven consomme Maven, Gradle consomme Gradle, puis les deux se rencontrent.
</div>

## Le producteur ne se juge pas lui-même

Un build qui publie et un build qui consomme ne voient pas les mêmes choses. Le producteur a ses modules dans son reactor, ses chemins relatifs, ses dépendances de projet. Le consommateur n'a que le dépôt et les métadonnées. S'il compile, la publication est utilisable ; s'il échoue, elle est incomplète.

@@fig consommateurs|Deux projets indépendants importent le même BOM : Maven dans `dependencyManagement`, Gradle avec `platform(...)`, et aucun ne déclare de version.@@

Les deux consommateurs vivent dans des dossiers séparés, avec leur propre build. Ils ne font pas partie du reactor Maven ni du build Gradle multi-projets. C'est essentiel : un consommateur qui hériterait du parent ou des projets ne prouverait rien.

<div class="box clair" markdown="1">
En clair

Un consommateur est le **test d'intégration de la publication**. Il répond à une question simple : si je n'ai que ce que vous avez publié, puis-je construire mon projet ? Tant que la réponse n'est pas oui, la publication n'est pas terminée.
</div>

## Le consommateur Maven

Son POM est volontairement minimal : un groupe, un artefact, Java 17, l'import du BOM, une dépendance applicative et JUnit. Aucune version.

@@file xml consommateur/pom.xml@@

Le test consomme le service de la bibliothèque et vérifie un bilan calculé de bout en bout.

@@file java consommateur/src/test/java/fr/exemple/consommateur/ConsommationMavenTest.java@@

Le script lance `mvn test` puis affiche l'arbre résolu.

@@cmd ch09/01-maven@@

Le test passe, et l'arbre montre `bibliotheque-application:1.0.0` avec ses deux amonts, puis JUnit 5.11.4 et ses dépendances. Aucune version n'a été écrite dans le POM du consommateur : le BOM a fourni `1.0.0` et `5.11.4`. C'est la preuve que le `dependencyManagement` publié est correct.

<div class="box piege" markdown="1">
Piège — un consommateur dans le même reactor

Si le consommateur était un module du projet, Maven résoudrait les dépendances par le reactor et non par le dépôt. Le test passerait même si le POM publié était faux. Gardez les consommateurs **hors** du build de production.
</div>

## Le consommateur Gradle

Son build est aussi minimal : un dépôt local, une plateforme, deux dépendances sans version.

@@file groovy consommateur-gradle/build.gradle@@

`implementation platform('fr.exemple.bibliotheque:bibliotheque-bom:1.0.0')` importe les contraintes. `implementation 'fr.exemple.bibliotheque:bibliotheque-application'` déclare la dépendance sans version. Le test vérifie un autre parcours métier.

@@file java consommateur-gradle/src/test/java/fr/exemple/consommateur/ConsommationGradleTest.java@@

Le script force l'exécution des tests avec `cleanTest` : sans cela, Gradle pourrait considérer la tâche `test` comme à jour et ne rien exécuter.

@@cmd ch09/02-gradle@@

La sortie est courte : `cleanTest`, `test`, `BUILD SUCCESSFUL`. C'est suffisant, mais peu bavard. Le chapitre 10 ajoutera les hashes et les rapports pour rendre la preuve plus riche.

## Croiser les deux mondes

Le dernier script regarde les deux dépôts et les deux arbres de dépendances.

@@cmd ch09/03-croise@@

Côté Maven, le dossier de `~/.m2` contient le jar, le POM et `_remote.repositories`. L'arbre confirme les versions. Côté Gradle, le dépôt contient le jar, le POM, le `.module` et quatre checksums (md5, sha1, sha256, sha512). `dependencyInsight` confirme la contrainte.

Le croisement ne signifie pas que Maven consomme le dépôt Gradle ou l'inverse. Il signifie que **les deux consommateurs** utilisent des artefacts publiés par le même projet, avec des métadonnées cohérentes. C'est déjà une preuve forte ; la porte finale y ajoutera la reproductibilité.

<div class="box clair" markdown="1">
En clair

Les checksums ne sont pas décoratifs. Ils permettent au consommateur de vérifier que le jar téléchargé est bien celui qui a été publié. Un dépôt sans checksums est un dépôt qui fait confiance au réseau ; un dépôt avec checksums est un dépôt qui vérifie.
</div>

## TP guidé — construire les deux consommateurs

Depuis `livres/code/bibliotheque-build`, lancez d'abord la publication, puis les deux consommateurs :

```bash
mvn -B -q install -DskipTests
./gradlew -q publish
(cd consommateur && mvn -B test)
(cd consommateur-gradle && ../gradlew cleanTest test --no-daemon)
```

Vérifiez que les deux tests passent et qu'aucune version n'apparaît dans les deux fichiers de build. Ensuite, modifiez temporairement la version d'une dépendance dans le POM publié : le consommateur doit échouer ou résoudre une autre version, ce qui prouve que c'est bien le POM qui décide.

## Exercices

1. **Indépendance.** Pourquoi les consommateurs ne doivent-ils pas être des modules du projet producteur ?
2. **Sans version.** Le consommateur Maven ne déclare aucune version. Que se passe-t-il s'il oublie d'importer le BOM ?
3. **Plateforme.** Pourquoi le consommateur Gradle doit-il écrire `platform(...)` et pas seulement la dépendance applicative ?

## À retenir

- Un consommateur indépendant est le vrai test d'une publication.
- Le BOM importé fournit les versions ; le consommateur n'écrit que groupe et artefact.
- Gradle a besoin de `platform(...)` pour transformer les contraintes en versions résolues.
- Les checksums et les métadonnées font partie de l'artefact publié.

# La porte finale et le bilan {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- rejouer la porte Maven et la porte Gradle sur le même code ;
- vérifier la reproductibilité des deux outils par quatre hashes ;
- vérifier la consommation par deux projets indépendants ;
- faire le bilan de ce que le build garantit, et de ce qu'il ne garantit pas.
</div>

## Une porte, quatre preuves

Une porte de build n'est pas un slogan. C'est un ensemble de conditions qui échouent si une seule preuve manque. Ici, quatre preuves indépendantes : Maven construit et teste, Gradle construit et teste, les artefacts sont reproductibles, les consommateurs fonctionnent.

@@fig porte|Quatre preuves indépendantes convergent vers une seule porte : si l'une manque, le build de livraison échoue.@@

<div class="box clair" markdown="1">
En clair

Une porte utile est **binaire** et **reproductible** : elle passe ou elle échoue, et elle donne le même verdict si on la rejoue. Quatre conditions explicites valent mieux que trente recommandations que personne ne lit.
</div>

## La porte Maven

Le script lance `mvn clean verify`, puis synthétise les tests et la couverture.

@@cmd ch10/01-gate-maven@@

Les sept modules passent, 34 tests sont exécutés, la couverture totale est de 96,1 %. Le rapport JaCoCo est produit à `verify`, et le jar ombragé est construit à `package`. La porte Maven ne se contente pas de compiler : elle exécute les tests unitaires et d'intégration, et vérifie la convergence dès `validate`.

## La porte Gradle

Le script lance `./gradlew clean build` et synthétise les tests.

@@cmd ch10/02-gate-gradle@@

Gradle exécute 34 tests également. Les tâches `test` de chaque module, puis `check` et `build`, sont visibles. La CLI produit aussi `distTar` et `distZip`, car le plugin `application` prépare une distribution avec scripts de lancement et dépendances. Ce n'est pas un fat jar : c'est une autre façon de rendre l'outil exécutable.

<div class="box piege" markdown="1">
Piège — comparer les durées

Maven cumule environ 14 secondes, Gradle affiche 20 secondes, mais ces chiffres ne veulent rien dire : caches, démons, ordre des tâches et machine diffèrent. Comparez les **résultats** — tests, artefacts, hashes — pas les chronomètres.
</div>

## La reproductibilité et les consommateurs

Le dernier script construit deux fois le module `domaine` avec chaque outil, compare les hashes, publie, puis lance les deux consommateurs.

@@cmd ch10/03-porte@@

Les hashes Maven sont identiques entre eux : `8a4974…bd382`. Les hashes Gradle sont identiques entre eux : `d1b5e0…3db`. Les deux outils ne produisent pas le même octet, et c'est normal : leurs archives n'ont ni le même manifeste ni les mêmes métadonnées. La reproductibilité est **par outil**, pas entre outils.

Les consommateurs Maven et Gradle passent tous les deux. La porte finale est donc verte sur les quatre axes : Maven, Gradle, reproductibilité, consommation.

## Ce que la porte ne prouve pas

Une porte verte ne dit pas que le code est bon. Elle dit que le code compile, que les tests passent, que les artefacts sont reproductibles et que les métadonnées publiées suffisent. Elle ne dit rien sur :

- la pertinence des tests : un test peut vérifier une mauvaise règle métier ;
- la sécurité des dépendances : une version figée peut contenir une vulnérabilité ;
- la qualité du code : le build ne remplace pas une revue ;
- la performance : aucun test de charge n'est exécuté ici.

Ces limites ne sont pas des défauts de la porte ; ce sont les limites de son contrat. Une porte doit être lue pour ce qu'elle garantit, pas pour ce qu'on espère.

## TP guidé — rejouer la porte complète

Depuis `livres/code/bibliotheque-build` :

```bash
python executer.py ch10
```

Vérifiez dans `01-gate-maven.txt` les 34 tests et la couverture de 96,1 %. Dans `02-gate-gradle.txt`, vérifiez les 34 tests et les tâches `build`. Dans `03-porte.txt`, comparez les deux paires de hashes et lisez les deux dernières lignes : les consommateurs sont verts. Si une seule preuve manque, la porte doit être considérée comme rouge.

## Exercices

1. **Deux outils.** Pourquoi construire le même code avec Maven et Gradle, alors qu'un seul outil suffirait à livrer ?
2. **Hashes différents.** Expliquez pourquoi le hash Maven et le hash Gradle du même module diffèrent sans que la reproductibilité soit en cause.
3. **Rouge.** Citez trois causes qui doivent faire échouer la porte, et la preuve qui les détecte.

## À retenir

- La porte finale combine quatre preuves : Maven, Gradle, reproductibilité et consommation.
- Les deux outils exécutent 34 tests et produisent des artefacts cohérents avec leurs métadonnées.
- La reproductibilité se vérifie par outil : deux builds identiques, pas deux outils identiques.
- Une porte verte garantit un périmètre précis ; elle ne remplace ni la revue, ni l'audit des dépendances.

# Corrigés des exercices {.annexe .a}
## Chapitre 1

1. **Expliquer l'échec.** Parce que `application` importe des classes de `domaine`, et que `javac` ne reçoit pas le jar de `domaine` sur son classpath. Les fichiers du module sont présents, mais leurs dépendances ne le sont pas.
2. **Lire un ordre.** La dépendance déclarée dans le POM de `application` vers `regles` (et vers `domaine`). Le reactor trie selon le graphe, pas selon l'ordre des `<module>`.
3. **Versionnement.** Sans build versionné, chaque développeur compile avec sa propre commande et sa propre version de Java ; les artefacts diffèrent, et l'intégration ne reproduit pas la machine du développeur. Les anomalies de classpath deviennent impossibles à diagnostiquer.

## Chapitre 2

1. **Parent ou agrégateur.** Il est agrégateur par `<modules>` (il dit quoi construire) et parent par la configuration héritée (propriétés, plugins, gestion des dépendances). Les deux rôles sont indépendants, mais souvent réunis.
2. **POM court.** La version de `junit-jupiter` est fixée par le BOM importé dans `dependencyManagement`. Le module n'a pas à la répéter ; s'il le faisait, il pourrait diverger.
3. **Sélection.** `mvn -pl application -am package` construit le parent, le BOM, le domaine, les règles et l'application, dans cet ordre. La CLI et l'intégration ne sont pas des amonts de l'application.

## Chapitre 3

1. **Contenu.** Non. Un BOM a le packaging `pom` et ne contient que des métadonnées de gestion des dépendances. Y mettre une classe n'aurait pas de sens : il n'est pas fait pour être exécuté.
2. **Conflit.** commons-lang3 3.17.0 en direct, et commons-lang3 3.14.0 apporté transitivement par commons-text 1.12.0.
3. **Correction.** Dans le BOM, qui fixe la version retenue pour tous les modules. Corriger module par module dupliquerait la décision et laisserait passer les prochains conflits.

## Chapitre 4

1. **Profil par défaut.** Pour éviter qu'une construction ordinaire produise un artefact de production par accident. Le profil `prod` doit être demandé explicitement (`-Pprod`).
2. **Filtrage.** La version et le profil sont injectés au build, sans recompiler de code ni modifier les sources. `BuildInfo` lit un fichier de propriétés ; il ne connaît pas Maven.
3. **Reproductibilité.** L'horodatage des entrées et l'ordre dépendant du système de fichiers. `project.build.outputTimestamp` fige le premier ; l'ordre stable des entrées neutralise le second.

## Chapitre 5

1. **Nommage.** Failsafe exécute les classes dont le nom finit par `IT` ou `ITCase` ; Surefire exécute `*Test`, `*Tests`, `*TestCase`. Le nom est le contrat.
2. **Module d'intégration.** Il ne contient que des tests de bout en bout ; il n'a pas de classes de production à publier. Il dépend de l'application en scope `test` parce que le code testé ne doit pas être embarqué dans un artefact de production.
3. **Couverture.** Non. Un test qui appelle une ligne sans vérifier son résultat augmente la couverture sans prouver le comportement. Il faut cibler les branches métier importantes, pas remplir un pourcentage.

## Chapitre 6

1. **Garder l'original.** Pour inspecter le contenu mince, comparer les tailles et publier éventuellement un artefact non ombragé. Le plugin le conserve automatiquement.
2. **Services.** Le second fichier écraserait le premier, et l'un des fournisseurs ne serait plus découvert. `ServicesResourceTransformer` fusionne les fichiers au lieu de les remplacer.
3. **Coût.** Le fat jar est plus gros et fige les dépendances ; il complique l'audit des licences et des vulnérabilités, et peut provoquer des conflits de classes si deux dépendances embarquent le même paquet.

## Chapitre 7

1. **Wrapper.** Il garantit la même version de Gradle pour tous, sans installation globale ni divergence entre machines. Un Gradle global peut être mis à jour et casser le build.
2. **Noms.** Parce que les coordonnées publiées doivent être `bibliotheque-*` pour que les consommateurs Maven les trouvent. Le nom du dossier (`bom`, `cli`) ne suffit pas.
3. **Catalogue.** Une version unique, des accesseurs typés, une recherche facile et une séparation claire entre versions et déclarations de dépendances.

## Chapitre 8

1. **Plateforme.** Parce qu'une `java-platform` est par défaut fermée aux dépendances externes ; `allowDependencies()` autorise l'import du BOM JUnit dans ses contraintes.
2. **Module.** Le fichier `.module` décrit les variantes (api, runtime, attributs de compatibilité) que Gradle utilise pour la résolution. Le POM reste le format commun lu par Maven.
3. **Dépôt.** Parce que le dossier local est accessible aux deux consommateurs. Pour un registre d'entreprise, il faudrait changer l'URL et les identifiants.

## Chapitre 9

1. **Indépendance.** Pour que la résolution passe par le dépôt et les métadonnées publiées, non par le reactor.
2. **Sans version.** La dépendance n'aurait pas de version et Maven échouerait à la résolution, ou utiliserait une version héritée d'ailleurs. Le BOM est la source de la version.
3. **Plateforme.** Parce que les contraintes ne sont pas des dépendances. `platform(...)` importe les contraintes ; la dépendance applicative apporte le code.

## Chapitre 10

1. **Deux outils.** Pour prouver que le build n'est pas lié à un outil et que les métadonnées sont cohérentes dans les deux écosystèmes.
2. **Hashes différents.** Les archives n'ont ni le même manifeste ni les mêmes métadonnées ; la reproductibilité exige deux builds du **même** outil.
3. **Rouge.** Un test en échec (rapports Surefire/Failsafe), une divergence de versions (`dependencyConvergence`), un POM publié incorrect (consommateur en échec), ou deux hashes différents pour un même outil.

# Aide-mémoire {.annexe .b}

## Commandes de la campagne

```bash
# depuis livres/code/bibliotheque-build
python executer.py                 # tous les chapitres, dans l'ordre
python executer.py ch04 ch05       # certains chapitres
python executer.py ch01            # vérifier l'outillage

# Maven, construction et vérification
mvn -B clean test                  # tests unitaires seulement
mvn -B verify                      # tests unitaires + intégration + JaCoCo
mvn -B clean package -DskipTests   # jars sans tests
mvn -B -pl cli,bom -am package     # sélection avec amonts
mvn -B -Pprod package              # profil de production
mvn -B install                     # publier dans ~/.m2

# Maven, diagnostic
mvn -B -pl application dependency:tree -Dscope=compile
mvn -B help:evaluate -Dexpression=project.version -DforceStdout
mvn -B -f exemples/legacy/pom.xml validate

# Gradle, construction et publication
./gradlew --version
./gradlew projects
./gradlew clean build
./gradlew -q publish
./gradlew :bibliotheque-cli:dependencyInsight \
    --dependency commons-lang3 --configuration runtimeClasspath

# consommateurs
(cd consommateur && mvn -B test)
(cd consommateur-gradle && ../gradlew cleanTest test --no-daemon)

# outils de synthèse
python outils/resume_tests.py maven
python outils/resume_tests.py gradle
python outils/resume_jacoco.py
python outils/resume_pom.py build/repo-gradle/.../bibliotheque-bom-1.0.0.pom
python outils/entree_jar.py cli/target/bibliotheque-cli-1.0.0.jar
```

## Où lire quoi

| Besoin | Fichier | Ce qu'on y trouve |
|---|---|---|
| modules et héritage | `pom.xml` | modules, propriétés, plugins, profils |
| versions | `bom/pom.xml` | contraintes, import du BOM JUnit |
| build Gradle | `build.gradle`, `settings.gradle` | projets, tâches, publication |
| versions Gradle | `gradle/libs.versions.toml` | catalogue |
| tests | `*/target/surefire-reports/*.xml` | résultats unitaires |
| intégration | `*/target/failsafe-reports/*.xml` | résultats IT |
| couverture | `*/target/site/jacoco/index.html` | lignes par classe |
| publication Maven | `~/.m2/repository/fr/exemple/bibliotheque` | jars, POM |
| publication Gradle | `build/repo-gradle` | jars, POM, `.module`, checksums |
| sorties du livre | `sorties/chNN/*.txt` | ce que le texte imprime |
| campagne | `executer.py`, `chapitres/` | ordre, scripts, arrêt sur échec |

## Versions et seuils du projet

- Java 17 (`maven.compiler.release=17`, toolchain Gradle 17).
- Maven 3.9 minimum, testé avec 3.9.16.
- Gradle 9.5.0, fourni par le wrapper.
- JUnit Jupiter 5.11.4, JUnit Platform 1.11.4.
- commons-lang3 3.17.0.
- JaCoCo 0.8.12 ; couverture mesurée 96,1 %, sans seuil bloquant dans ce tome.
- `dependencyConvergence` activé à `validate` pour tous les modules.
- Reproductibilité : `project.build.outputTimestamp` côté Maven, `preserveFileTimestamps=false` et `reproducibleFileOrder=true` côté Gradle.

## Vocabulaire

- **Reactor** : graphe trié des modules Maven, construit à partir des dépendances déclarées.
- **BOM** : POM de contraintes de versions, importé dans `dependencyManagement`.
- **Convergence** : absence de versions différentes pour un même artefact dans un build.
- **Profil** : jeu de configuration activable (dev, prod).
- **Filtrage** : remplacement de marqueurs dans les ressources copiées vers `target/classes`.
- **Reproductible** : même outil, mêmes entrées, mêmes octets.
- **Plateforme** : équivalent Gradle d'un BOM (`java-platform`).
- **Variante** : ensemble d'attributs qui décrit comment une dépendance doit être consommée (api, runtime, Java 17).

# Sources et reproductibilité {.annexe .c}

## Le projet

Tout le code de ce tome est dans `livres/code/bibliotheque-build` :

```
bibliotheque-build/
  pom.xml                     parent et agrégateur Maven
  bom/                        bibliotheque-bom (Maven et Gradle)
  domaine/                    Isbn, Livre, Catalogue
  regles/                     ReglesPret
  application/                ServiceEmprunt, Bilan
  cli/                        Main, BuildInfo, jar exécutable
  integration/                ParcoursIT (Failsafe)
  consommateur/               consommateur Maven indépendant
  consommateur-gradle/        consommateur Gradle indépendant
  exemples/legacy/            conflit de convergence volontaire
  gradle/                     wrapper et libs.versions.toml
  chapitres/chNN/*.sh         30 scripts, trois par chapitre
  sorties/chNN/*.txt          sorties réelles, écrites par executer.py
  outils/                     synthèses tests, JaCoCo, POM, jar
  executer.py, outils.sh      campagne et raccourcis
```

## Rejouer la campagne

Depuis `livres/` :

```bash
cd code/bibliotheque-build
python executer.py
cd ../..
python sources-build/figures.py
python sources-build/assemble.py sources-build/build.src.md build.md
python build.py build.md Maven_et_Gradle_avances.pdf
```

Prérequis : Java 17, Maven 3.9, Python 3, Git Bash. Le wrapper télécharge Gradle 9.5.0 au premier lancement. Les plugins Maven et les dépendances sont mis en cache dans `~/.m2` et dans le cache Gradle.

## Versions de la campagne

| Composant | Version |
|---|---|
| Java | 17.0.12 |
| Maven | 3.9.16 |
| Gradle | 9.5.0 (wrapper) |
| JUnit Jupiter | 5.11.4 |
| JUnit Platform | 1.11.4 |
| commons-lang3 | 3.17.0 |
| JaCoCo | 0.8.12 |
| maven-compiler-plugin | 3.13.0 |
| maven-surefire-plugin | 3.5.2 |
| maven-failsafe-plugin | 3.5.2 |
| maven-jar-plugin | 3.4.2 |
| maven-shade-plugin | 3.6.0 |
| maven-enforcer-plugin | 3.5.0 |
| maven-resources-plugin | 3.3.1 |
| maven-install-plugin | 3.1.3 |

## Provenance des résultats

Toutes les sorties marquées **Résultat** proviennent de `sorties/`, écrites par `executer.py` lors de la campagne du 10 décembre 2026 sur la machine de l'auteur (Windows 11, Git Bash). Les chemins absolus, les durées et les avertissements de démon Gradle varient d'une exécution à l'autre ; les versions, les compteurs, les hashes et les verdicts sont reproductibles.

Deux points ont été corrigés pendant la campagne :

- le consommateur Gradle lançait `test` sans `cleanTest` et Gradle répondait `UP-TO-DATE` sans exécuter le test ; les scripts forcent désormais `cleanTest` ;
- les projets Gradle étaient nommés d'après leurs dossiers (`bom`, `cli`) et publiaient des coordonnées fausses ; `settings.gradle` déclare maintenant les noms `bibliotheque-*` et les `projectDir`.

## Références

Ce tome ne recopie ni texte, ni exemple, ni jeu de données de `Assets/`. L'ouvrage *Maven: The Complete Reference* (Sonatype) a servi de référence pour les concepts de cycle de vie, de reactor et de gestion des dépendances ; les exemples et les chiffres du livre viennent uniquement du projet `bibliotheque-build`.

Les autres références sont les documentations officielles, consultées pour les versions et les options :

- Apache Maven, guide du cycle de vie, des profils et de `dependencyManagement` ;
- Apache Maven Shade Plugin, documentation des transformateurs et du manifeste ;
- Maven Enforcer Plugin, règles `requireJavaVersion`, `requireMavenVersion` et `dependencyConvergence` ;
- JaCoCo, documentation de l'agent et du plugin Maven ;
- Gradle 9.5, guide des builds multi-projets, des catalogues de versions, des plateformes Java et de `maven-publish` ;
- JUnit 5, guide utilisateur et configuration de la plateforme.
