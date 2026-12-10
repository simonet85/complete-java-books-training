% Qualité et dette technique : mesurer, refactoriser et verrouiller la bibliothèque
<style>
/* propre au tome Qualité : étiquette « Résultat » et sorties longues */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { page-break-inside: auto; break-inside: auto; }
.hl pre { font-size: 8.0pt; line-height: 1.28; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.0pt; line-height: 1.22; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
table { break-inside: avoid; }
figure.schema { margin: 2mm 0 4mm; }
.toc .tp-part { margin-top: 2mm; }
.toc p { margin: 0 0 .6mm; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Qualité<br>et dette technique</div>
  <div class="s">Mesurer, refactoriser et verrouiller<br>le code de la bibliothèque</div>
  <div class="rule"></div>
  <div class="m">Checkstyle 10.17 · SpotBugs 4.8.6 · PMD 7.7 · JaCoCo 0.8.12 · SonarQube 9.9<br>Java 17, refactoring guidé par la mesure, revue et porte de qualité</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingt-neuvième de la série. Il reprend le fil rouge de la bibliothèque — des livres, un catalogue, des emprunts — mais cette fois le sujet n'est pas une technologie à ajouter : c'est l'état du code lui-même. On part d'une version historique volontairement abîmée, on la mesure avec quatre outils, on la refactorise en petites étapes protégées par les tests, puis on vérifie qu'aucune régression ne peut plus passer inaperçue.

Le parti pris est le même que dans les tomes précédents : chaque affirmation est produite par une commande. Un rapport Checkstyle, un défaut SpotBugs, un bloc dupliqué, un taux de couverture, un verdict de porte de qualité : tout est exécuté, écrit dans `sorties/`, puis inséré dans le texte par l'assembleur. Le livre ne raconte pas une campagne idéale ; il rejoue celle qui a produit ses chiffres.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box clair" markdown="1">
Des résultats exécutés, pas des captures d'écran

Toutes les sorties marquées **Résultat** viennent de `code/bibliotheque-qualite` et ont été produites par `executer.py` sur la machine de l'auteur : volume SonarQube supprimé puis recréé, analyse Maven, scripts joués chapitre par chapitre dans l'ordre. Les durées, les identifiants de tâche SonarQube et les horodatages changent d'une campagne à l'autre ; les compteurs, les seuils et les décisions sont reproductibles.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven 3.9, Python 3, Git Bash sous Windows et Docker Desktop en marche. Aucun serveur à installer à la main : SonarQube 9.9 démarre par `docker compose` et les quatre autres outils sont des plugins Maven. Comptez 20 à 30 minutes pour la première campagne : l'image `sonarqube:lts-community` (environ 1,5 Go) et les plugins sont téléchargés une fois, puis réutilisés. Le chapitre 1 vérifie les versions ; le chapitre 10 supprime le volume SonarQube à la fin.
</div>

<h2 style="page-break-before: always">Sommaire</h2>

<div class="toc">
<p class="tp-part">Mesurer</p>
<p><span class="n">1</span>La dette technique et le banc de mesure</p>
<p><span class="n">2</span>Checkstyle : le style vérifié avant la revue</p>
<p><span class="n">3</span>SpotBugs : lire le bytecode</p>
<p><span class="n">4</span>PMD et CPD : la règle et la copie</p>
<p><span class="n">5</span>SonarQube : agréger, dater, décider</p>
<p class="tp-part">Comprendre</p>
<p><span class="n">6</span>JaCoCo : la couverture et ses angles morts</p>
<p class="tp-part">Refactoriser</p>
<p><span class="n">7</span>Refactoring guidé : extraire sans casser</p>
<p><span class="n">8</span>Duplication et stratégie : une seule règle</p>
<p class="tp-part">Verrouiller</p>
<p><span class="n">9</span>La revue : ce que les outils ne voient pas</p>
<p><span class="n">10</span>La porte de qualité et le bilan</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire</p>
<p><span class="n">C</span>Sources et reproductibilité</p>
</div>

# La dette technique et le banc de mesure {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- définir la dette technique sans métaphore financière floue : un coût différé et mesurable ;
- présenter le banc : un projet Maven, une version historique `avant`, une version refactorisée `propre` ;
- vérifier les versions des cinq outils et lancer la campagne de référence ;
- comprendre ce que chaque outil regarde : source, octets, tests, historique.
</div>

## Un raccourci qui se paie plus tard

La dette technique n'est pas « du mauvais code ». C'est un **choix différé** : on livre aujourd'hui une solution plus rapide à écrire, en sachant qu'elle coûtera plus cher à lire, modifier ou corriger demain. Copier-coller une méthode, exposer une liste publique, avaler une exception, écrire `21` au lieu de `DUREE_ROMAN` : chacun de ces gestes fait gagner quelques minutes et en fait perdre davantage à la première évolution.

@@fig dette|La dette technique se comporte comme un emprunt : le raccourci procure un gain immédiat, les intérêts se paient à chaque modification, le remboursement se planifie.@@

La métaphore a des limites. Contrairement à un emprunt bancaire, personne ne vous envoie d'échéancier : les intérêts se manifestent par des bugs, des revues plus longues, des tests difficiles à écrire et la peur de toucher au code. C'est précisément pourquoi il faut **mesurer**. Un chiffre, même imparfait, transforme une impression en décision : cette classe est-elle plus coûteuse que les autres ? Cette livraison a-t-elle amélioré ou dégradé la situation ?

<div class="box clair" markdown="1">
En clair

La dette technique est la différence entre le coût de modification d'un code tel qu'il est et le coût qu'il aurait s'il avait été écrit proprement. Elle n'est pas toute à rembourser : un prototype, un script jetable ou un correctif d'urgence peuvent emprunter sans honte. Ce qui compte, c'est de savoir **où** est la dette, **combien** elle coûte et **quand** on la rembourse.
</div>

## Trois familles de dette

Toutes les dettes ne se voient pas au même endroit, et aucun outil ne les couvre toutes.

**La dette de style** rend le code incohérent : accolades absentes, lignes de 130 caractères, imports sauvages, indentation variable. Elle ne provoque pas de bogue, mais elle ralentit la lecture et noie les vrais changements dans le bruit. C'est le domaine de **Checkstyle**.

**La dette de conception** concerne la structure : une méthode qui valide, compte, affiche et journalise ; une classe qui expose son état interne ; une catégorie métier codée par une chaîne de caractères ; un `switch` sans cas par défaut. Elle se repère dans le source avec **PMD** et ses mesures de complexité, et dans les copies avec **CPD**.

**La dette de correction** est celle qui produit des bugs : un flux jamais fermé, un pointeur nul déréférencé, un encodage dépendant de la plateforme, un `equals` sans `hashCode`. Elle se voit dans les octets compilés avec **SpotBugs**, et dans l'historique agrégé avec **SonarQube**.

À ces trois familles s'ajoute une quatrième, que les outils ne voient pas : **la dette de connaissance**. Un mot de passe en clair, une règle métier non écrite, une décision dont personne ne se souvient. Elle relève de la revue humaine, traitée au chapitre 9.

@@fig pipeline|Quatre points de vue complémentaires : Checkstyle lit le source, PMD et CPD le source et ses copies, SpotBugs les octets compilés, JaCoCo les lignes exercées par les tests ; SonarQube agrège et date.@@

## Le banc : deux versions, un seul métier

Pour que la comparaison ait un sens, il faut le même métier des deux côtés. Le projet `bibliotheque-qualite` contient donc deux implémentations.

La version **historique** vit dans `avant/`. Elle fonctionne sur le chemin nominal : on peut ajouter un livre, calculer une durée de prêt, une amende, produire un emprunt. Mais elle accumule les défauts : une méthode `ajouter` de cinquante lignes et de complexité cyclomatique 41, un `switch` sans `default`, des nombres magiques, un `catch (Exception)` vide, un flux non fermé, une liste publique statique et un `equals` sans `hashCode`.

La version **refactorisée** vit dans `propre/`. Elle est découpée en neuf classes aux responsabilités nommées : `Isbn` et `Livre` sont des records validés, `Categorie` porte la durée de prêt, `ReglesPret` les tarifs, `Catalogue` encapsule la liste, `Emprunt` matérialise une échéance, `RapportTexte` produit du texte sans console, `GestionBibliotheque` sert de façade et `Configuration` lit le secret dans l'environnement.

@@fig banc|Un seul projet Maven, deux implémentations du même métier, une campagne ordonnée : chaque script écrit sa sortie réelle, le texte n'invente rien.@@

Le projet contient aussi huit classes de test et 36 tests au départ de la campagne. Ce chiffre vaudra comme filet de sécurité : tant qu'ils restent verts, le refactoring ne change pas le comportement observé. Les tests de la version historique (`GestionBibliothequeAvantTest`) et un test d'équivalence (`EquivalenceTest`) comparent les deux mondes.

## Les outils et leurs versions

Cinq outils suffisent pour couvrir les trois familles. La campagne a utilisé :

| Outil | Version | Point de vue | Rôle dans le livre |
|---|---|---|---|
| Java | 17.0.12 | exécution | compiler et tester le projet |
| Maven | 3.9.16 | orchestration | enchaîner les plugins, produire les rapports |
| Checkstyle | 10.17.0 | source | style, conventions, petites règles de risque |
| SpotBugs | 4.8.6.6 | bytecode | bogues potentiels et mauvaises pratiques |
| PMD | 7.7.0 | source | complexité, méthodes trop longues, catch vide |
| CPD | 7.7.0 (dans PMD) | source | blocs copiés-collés |
| JaCoCo | 0.8.12 | exécution des tests | couverture de lignes et de branches |
| SonarQube | 9.9.8.100196 | agrégation | historique, dette, porte de qualité |
| Docker | 29.8.2 | hébergement | exécuter SonarQube localement |

Les versions ne sont pas des fins en soi, mais elles expliquent des détails : PMD 7 a renommé `ExcessiveMethodLength` en `NcssCount` ; SonarQube 9.9 est la dernière version communautaire en LTS ; JaCoCo 0.8.12 connaît les classes Java 17. Un livre qui cite un outil sans version vieillit mal.

## Vérifier le banc

Le premier script vérifie les versions, liste les sources et compte les fichiers. Il ne modifie rien.

@@cmd ch01/01-outils@@

Les versions sont celles de la machine de l'auteur. Chez vous, les chiffres peuvent différer ; ce qui doit rester identique, c'est la capacité à lancer les outils. Le script compte onze fichiers de production (deux dans `avant`, neuf dans `propre`) et huit fichiers de test.

## Démarrer SonarQube

SonarQube est le seul service à héberger. `compose.yaml` déclare l'image `sonarqube:lts-community`, trois volumes nommés (données, extensions, journaux) et le port 9000. `SONAR_ES_BOOTSTRAP_CHECKS_DISABLE` évite les contrôles de démarrage Elasticsearch qui échouent parfois dans un conteneur de bureau.

@@cmd ch01/02-sonar@@

Le premier démarrage prend une à deux minutes : le serveur initialise sa base et ses index. Le script attend que l'API réponde `UP` avant de rendre la main, puis affiche l'état du conteneur. C'est cette attente, et non un `sleep` arbitraire, qui rend la campagne rejouable sur une machine lente.

<div class="box piege" markdown="1">
Piège — croire que le conteneur « Up » signifie « prêt »

`docker compose ps` peut afficher `Up 20 seconds` alors que SonarQube répond encore `STARTING` ou rien du tout. L'API `/api/system/status` est la seule source fiable. Tous les scripts passent par `attendre_sonar` ou par `sonar.py attendre` avant de parler au serveur.
</div>

## La campagne de référence

Le troisième script compile, teste et produit les deux rapports de couverture : la version historique et la version propre. Il donne le point de départ chiffré.

@@cmd ch01/03-reference@@

Trente-six tests passent, sans échec. La couverture de la version propre atteint 96,3 % des lignes (105/109) et 91,3 % des branches (42/46) ; la version historique tombe à 66,1 % des lignes (76/115) et 52,1 % des branches (49/94). Le contraste n'est pas une opinion : il est dans le rapport JaCoCo.

La sortie montre aussi le comportement nominal de la version historique : ajout d'un livre, message « ouvrage ancien », « rayon litterature », « fin de l'ajout ». Ces lignes sont du bruit de console, précisément ce que la version propre déplace vers `RapportTexte`. Elles serviront de référence : à la fin du refactoring, les mêmes décisions métier doivent être rendues, mais sans effets de bord.

## Le déroulé de la campagne

`executer.py` parcourt les dossiers de chapitres dans l'ordre, joue les trois scripts de chacun et écrit la sortie dans `sorties/chNN/NN-nom.txt`. Un code de sortie non nul arrête tout : la porte du chapitre 10 doit passer pour que le tome soit considéré comme joué. Les scripts sont volontairement courts et lisibles ; ils n'utilisent que `mvn`, `python` et `curl`.

| Chapitre | Scripts | Ce qu'ils produisent |
|---|---|---|
| 1 | 3 | versions, démarrage SonarQube, couverture de référence |
| 2 | 3 | Checkstyle avant, familles, propre |
| 3 | 3 | SpotBugs avant, familles, propre |
| 4 | 3 | PMD, CPD, propre |
| 5 | 3 | analyse SonarQube de la version historique, porte, défauts |
| 6 | 3 | couverture, écarts par fichier, seuil de `verify` |
| 7 | 3 | nombres magiques, extractions, tests |
| 8 | 3 | duplication, stratégie, équivalence |
| 9 | 3 | revue mécanique avant et propre, verdict |
| 10 | 3 | analyse propre, porte OK, bilan, nettoyage |

<div class="box piege" markdown="1">
Piège — `mvn -q` cache ce qu'on veut lire

Le projet définit `mvnq` comme `mvn -B -q`. C'est agréable pour les scripts, mais Maven n'affiche alors ni le résumé des tests ni les violations. Les scripts ne comptent donc pas sur la console : ils parsent les rapports XML (`surefire-reports`, `jacoco.xml`, `checkstyle-result.xml`, `spotbugsXml.xml`, `pmd.xml`, `cpd.xml`) avec `qualite/resume.py`. Un rapport est une donnée ; la console n'est qu'un confort.
</div>

## TP guidé — jouer le premier chapitre

Depuis `livres/code/bibliotheque-qualite`, lancez :

```bash
python executer.py ch01
```

Ouvrez ensuite les trois fichiers de `sorties/ch01/`. Vérifiez que SonarQube répond `UP`, que les 36 tests passent et que la couverture propre dépasse 90 %. Ne passez pas au chapitre suivant avant d'avoir vu ces trois sorties : tout le reste du livre s'appuie sur cette référence.

## Exercices

1. **Classer la dette.** Pour chacun de ces défauts de `GestionBibliothequeAvant`, dites s'il relève du style, de la conception ou de la correction : `import java.io.*;`, `catch (Exception e) {}`, `public static List catalogue`, `new String(tampon)`, `switch` sans `default`.
2. **Justifier le banc.** Pourquoi garder la version historique dans le projet plutôt que de la supprimer après mesure ? Donnez deux raisons, dont une qui concerne les tests.
3. **Lire un rapport.** Ouvrez `target/site/jacoco/index.html` après le script. Quel fichier de la version propre a la plus faible couverture, et pourquoi est-ce acceptable au seuil de 80 % ?

## À retenir

- La dette technique est un coût différé ; elle se mesure, se localise et se rembourse par étapes.
- Trois familles d'outils : le style (Checkstyle), la conception (PMD, CPD), la correction (SpotBugs), plus une agrégation (SonarQube).
- Un banc de mesure compare deux versions du même métier ; les tests sont le contrat qui autorise le refactoring.
- Toute sortie du livre vient de `sorties/`, écrite par `executer.py`, jamais recopiée à la main.

# Checkstyle : le style vérifié avant la revue {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce que Checkstyle vérifie, et ce qu'il ne vérifie pas ;
- lire un rapport XML et compter les violations par règle ;
- configurer un jeu de règles adapté au projet, puis le brancher sur `verify` ;
- distinguer `checkstyle:checkstyle` (rapport) de `checkstyle:check` (échec du build).
</div>

## Le style est une convention, pas un goût

Checkstyle ne dit pas si le code est juste. Il dit si le code respecte un ensemble de règles **choisies** : longueur des lignes, indentation, accolades, imports, nommage, nombres magiques, `equals`/`hashCode`, `switch` avec `default`. Ces règles ne sont pas universelles ; elles sont un contrat d'équipe. Un projet qui les applique obtient des diffs plus petits, des revues qui portent sur le fond et des erreurs de copie qui disparaissent.

@@fig checkstyle|Checkstyle analyse l'arbre syntaxique du source, applique les règles du fichier de configuration et produit un rapport XML ; `check` transforme une violation en échec de build.@@

Le projet utilise `qualite/checkstyle.xml`, un jeu de règles volontairement court mais exigeant. Il tient en six familles :

| Famille | Règles retenues | Ce qu'elles empêchent |
|---|---|---|
| Format | `LineLength` 100, `Indentation` 4, `WhitespaceAround` | lignes illisibles, alignements fantaisistes |
| Imports | `AvoidStarImport`, `UnusedImports`, `RedundantImport` | dépendances invisibles, bruit |
| Structures | `NeedBraces`, `LeftCurly`, `RightCurly`, `EmptyBlock`, `OneTopLevelClass` | `if` sans accolades, blocs vides, fichiers fourre-tout |
| Conventions | `MagicNumber` (hors champs), `ParameterNumber` 5, `MethodLength` 40 | nombres sans nom, méthodes à rallonge |
| Risques | `EqualsHashCode`, `MissingSwitchDefault`, `FallThrough`, `IllegalCatch` | bogues classiques de contrat et de contrôle |
| Nommage | `TypeName`, `MethodName`, `ConstantName`, `LocalVariableName` | conventions Java stables |

`MagicNumber` ignore les déclarations de champ : c'est là qu'on définit les constantes. `VisibilityModifier` autorise les champs `public final` (les constantes), mais pas une liste publique mutable. `LineLength` à 100 n'est pas une vérité ; c'est un seuil qui force à nommer une variable intermédiaire ou à extraire une méthode.

## Mesurer la version historique

Le premier script produit le rapport sur tout le projet, sans échouer, puis affiche les violations.

@@cmd ch02/01-avant@@

Cinquante-cinq violations, dominées par `LeftCurly` (19), `MagicNumber` (17) et `LineLength` (7). Viennent ensuite `VisibilityModifier` (5), `AvoidStarImport` (2), puis six règles à une occurrence : `EqualsHashCode`, `IllegalCatch`, `MissingSwitchDefault`, `MultipleVariableDeclarations`, `NeedBraces`.

Les premières lignes montrent le style de la maison : deux imports étoilés, une liste publique, deux variables sur la même ligne, des `if` sans accolades et des lignes de 111 caractères. Aucune de ces violations ne provoque un bogue à elle seule. Ensemble, elles rendent la méthode `ajouter` difficile à lire et masquent les vrais problèmes.

Le second script regroupe les violations par règle pour voir la **forme** de la dette.

@@cmd ch02/02-familles@@

Un rapport trié par règle vaut mieux qu'une liste alphabétique de 55 lignes : il montre qu'un tiers des violations vient d'une seule habitude (les accolades à la même ligne), et qu'un autre tiers vient de nombres non nommés. Corriger ces deux habitudes ferait tomber le compteur de 55 à 19.

## Faire échouer le build sur le code propre

Checkstyle propose deux goals. `checkstyle:checkstyle` écrit un rapport et ne échoue jamais ; `checkstyle:check` échoue si une violation dépasse la sévérité configurée. Le projet branche le second sur la phase `verify`, avec une exécution nommée `verification` qui ne cible que `**/propre/**/*.java`.

@@cmd ch02/03-propre@@

La version propre ne produit aucune violation, et `checkstyle:check` passe. Pourquoi filtrer sur `propre` ? Parce que `avant` est conservé comme témoin : le mesurer est utile, l'exiger propre serait contradictoire. Le profil `avant` n'est pas nécessaire ici : c'est l'exécution `verification` qui porte le filtre.

<div class="box piege" markdown="1">
Piège — les filtres de plugin ne se comportent pas comme on croit

Trois mécanismes se ressemblent et ne s'appliquent pas au même moment : les `<includes>` au niveau du plugin, ceux au niveau d'une exécution, et les propriétés `-Dcheckstyle.includes` passées en ligne de commande. Dans ce projet, une propriété passée à `mvn checkstyle:checkstyle -Dcheckstyle.includes=...` n'a **pas** remplacé la configuration du POM. La solution retenue est explicite : le plugin n'a pas d'`includes` global, les démonstrations analysent tout, et le build utilise une exécution dédiée `verification` avec son propre filtre.
</div>

## Ce que Checkstyle ne voit pas

Checkstyle ne détecte ni une boucle inefficace, ni un flux non fermé, ni un mot de passe en clair. Il ne sait pas si une méthode fait trop de choses : il compte ses lignes, pas ses responsabilités. Il ne remplace donc ni SpotBugs, ni PMD, ni la revue. Son intérêt est ailleurs : il supprime les discussions de forme et rend les autres signaux plus visibles.

La version historique contient un `MOT_DE_PASSE` en clair et un `catch (Exception e) {}`. Checkstyle signale le `catch` (`IllegalCatch`) mais pas le mot de passe. Ce silence n'est pas un bug de l'outil : aucune règle de style ne peut deviner qu'une chaîne est un secret. C'est la revue humaine, au chapitre 9, qui le trouvera.

## TP guidé — écrire une règle et la voir échouer

1. Dans `qualite/checkstyle.xml`, repérez la règle `LineLength`. Passez sa valeur de 100 à 80.
2. Lancez `mvnq checkstyle:checkstyle@verification` puis `python qualite/resume.py checkstyle target/checkstyle-result.xml --max 5`. Combien de violations apparaissent dans `propre` ?
3. Rétablissez 100 et vérifiez le retour à zéro. Vous venez de voir qu'une règle est un curseur, pas une loi.

## Exercices

1. **Compter autrement.** Dans la sortie du chapitre, quelle règle produit le plus de violations ? Combien en produirait-on encore si l'on corrigeait toutes les accolades ?
2. **Choisir un seuil.** Pourquoi `MethodLength` à 40 et `ParameterNumber` à 5 sont-ils des choix d'équipe plutôt que des vérités scientifiques ?
3. **Expliquer l'exécution.** Que se passerait-il si l'on remplaçait `checkstyle:check@verification` par `checkstyle:check` dans le script du chapitre ? Répondez en observant le POM, pas en devinant.

## À retenir

- Checkstyle vérifie une convention choisie, pas la justesse du programme.
- Un rapport se lit par règle : la forme de la dette compte plus que le total.
- `checkstyle:check` échoue le build ; `checkstyle:checkstyle` se contente d'écrire un rapport.
- Les filtres de plugin, d'exécution et de ligne de commande ne sont pas interchangeables.

# SpotBugs : lire le bytecode {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre pourquoi SpotBugs analyse les classes compilées plutôt que le source ;
- régler l'effort et le seuil, puis interpréter les catégories et priorités ;
- reconnaître quatre défauts fréquents : flux non fermé, null, encodage, contrat `equals`/`hashCode` ;
- isoler la version historique par un profil Maven pour la mesurer sans polluer le build.
</div>

## Pourquoi les octets

Un compilateur javac transforme le source en bytecode : des instructions pour une machine virtuelle, avec des sauts, des appels, des tables d'exceptions. SpotBugs lit ces instructions et reconstruit des chemins d'exécution. Il peut alors dire : « sur ce chemin, le flux ouvert ligne 144 n'est jamais fermé », ou « cette variable peut être nulle ligne 110 ». Ces constats seraient difficiles à obtenir en lisant le texte : le source cache les branches que le compilateur a matérialisées.

@@fig spotbugs|SpotBugs analyse les classes compilées : il suit les flux de données, les exceptions et les ressources, sans exécuter le programme.@@

Le projet configure SpotBugs avec `effort` **Max** et `threshold` **Low** : c'est le réglage le plus bavard. Pour un premier audit, c'est voulu ; pour un build quotidien, on resserre souvent à `Medium` et on exclut les catégories bruyantes. SpotBugs trie ses détections en catégories (`CORRECTNESS`, `BAD_PRACTICE`, `STYLE`, `I18N`, `PERFORMANCE`, `MALICIOUS_CODE`, `EXPERIMENTAL`) et en priorités (haute, moyenne, basse).

## Mesurer la version historique

La version propre doit rester analysée par le build. Pour cibler la version historique sans toucher au POM principal, un profil `avant` remplace `onlyAnalyze` par le paquet `...avant.-` et les `includes` PMD par `**/avant/**`. Le script active ce profil.

@@cmd ch03/01-avant@@

Seize défauts, répartis en sept catégories. Neuf sont de priorité moyenne, trois de priorité haute, quatre de priorité basse. Les cinq premiers montrent l'éventail :

- `DM_DEFAULT_ENCODING` (haute) : `new String(tampon)` utilise l'encodage par défaut de la plateforme. Le même fichier lu sous Windows et sous Linux peut produire deux textes différents.
- `HE_EQUALS_USE_HASHCODE` (haute) : `LivreAvant` définit `equals` mais pas `hashCode`. Deux livres égaux peuvent avoir deux hachages différents et se perdre dans un `HashSet`.
- `MS_SHOULD_BE_FINAL` (haute) : la liste `catalogue` est statique et modifiable ; SpotBugs signale qu'elle devrait être `final` au minimum.
- `DLS_DEAD_LOCAL_STORE` et `NP_NULL_ON_SOME_PATH` : une variable affectée sans usage, un titre potentiellement nul déréférencé.
- `OS_OPEN_STREAM` et `OBL_UNSATISFIED_OBLIGATION` : le `FileInputStream` de `lire` n'est jamais fermé, même en cas d'exception.

Le second script regroupe les défauts par catégorie et par priorité.

@@cmd ch03/02-familles@@

Le regroupement révèle une dette concentrée : quatre mauvaises pratiques, quatre problèmes de style, trois problèmes d'internationalisation. La priorité ne dit pas la gravité métier ; elle dit la confiance de l'outil et la probabilité du problème. Un `OS_OPEN_STREAM` de priorité moyenne peut faire tomber un serveur en production ; un `STYLE` de priorité basse ne casse rien.

## Le cas du flux non fermé

La méthode `lire` ouvre un flux, lit 1 024 octets, construit une chaîne et rend la main. Le flux reste ouvert jusqu'au ramasse-miettes. Sous Windows, le fichier reste verrouillé : un test qui crée un fichier temporaire et tente de le supprimer échoue. C'est exactement ce qui est arrivé pendant l'écriture du tome : un test `@TempDir` a dû être retiré parce que le fichier était encore verrouillé après l'appel.

SpotBugs ne dit pas « le test échouera » ; il dit « la méthode peut ne pas fermer un flux ». La différence est importante : l'outil signale une **obligation non satisfaite**, pas un scénario complet. C'est au développeur de relier le signal au symptôme.

La correction propre ne consiste pas à ajouter un `close()` à la fin : un `close()` seul ne s'exécute pas si la lecture lève une exception. Elle consiste à utiliser `try`-with-resources, ou à ne pas ouvrir de flux du tout quand la responsabilité appartient à l'appelant. La version propre ne contient plus cette méthode : la lecture de fichier n'est pas son métier.

## Mesurer la version propre

Le script sans profil analyse le paquet `propre` et exécute `spotbugs:check`, qui échoue s'il reste un défaut.

@@cmd ch03/03-propre@@

Aucun défaut, et `spotbugs:check` passe. Le contraste est net : 16 → 0. Mais il faut lire ce zéro correctement. SpotBugs ne voit que les classes de `propre` ; la version historique reste dans le dépôt et reste mesurable par le profil `avant`. Un zéro sur un périmètre choisi n'est pas un zéro absolu.

<div class="box piege" markdown="1">
Piège — un plugin silencieux peut mesurer le mauvais paquet

Sans profil, `spotbugs:spotbugs` analyse `propre` et rend zéro. Si l'on croit mesurer `avant`, on conclut à tort que la version historique est saine. Le profil `avant` n'est pas un confort : il change la cible de l'analyse. Vérifiez toujours la cible dans le rapport ou dans le POM avant d'interpréter un compteur.
</div>

## Ce que SpotBugs ne voit pas

SpotBugs ne connaît pas vos règles métier. Il ne sait pas qu'une amende plafonne à 15 euros, qu'une durée de prêt dépend de la catégorie, ni qu'un ISBN doit commencer par 97. Il ne signale pas non plus un secret en clair s'il n'a pas de règle dédiée. Il complète les tests et la revue ; il ne les remplace pas.

## TP guidé — provoquer un défaut

1. Dans `Livre.java`, retirez temporairement `Objects.requireNonNull(isbn, "isbn")` du constructeur compact.
2. Lancez `mvnq compile spotbugs:spotbugs` puis `python qualite/resume.py spotbugs target/spotbugsXml.xml --seulement propre --max 10`.
3. SpotBugs signale-t-il un risque de nullité ? Expliquez pourquoi le constructeur compact ne suffit pas à garantir l'absence de null ailleurs.
4. Rétablissez la ligne et vérifiez le retour à zéro.

## Exercices

1. **Lire une priorité.** Classez ces trois défauts du plus urgent au moins urgent pour une application de bureau : `OS_OPEN_STREAM`, `SF_SWITCH_NO_DEFAULT`, `URF_UNREAD_FIELD`. Justifiez.
2. **Corriger sans masquer.** Pour `DM_DEFAULT_ENCODING`, pourquoi un `@SuppressFBWarnings` serait-il une mauvaise réponse ici ?
3. **Périmètre.** Pourquoi le zéro de `propre` ne dispense-t-il pas de mesurer `avant` ?

## À retenir

- SpotBugs analyse le bytecode : il voit des chemins que le source ne montre pas.
- Effort et seuil règlent le bruit ; catégories et priorités aident à trier.
- Un flux non fermé est une obligation non satisfaite, pas seulement un `close()` oublié.
- Un zéro n'a de sens qu'avec son périmètre ; le profil `avant` rend la comparaison honnête.

# PMD et CPD : la règle et la copie {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un jeu de règles PMD 7 et comprendre la mesure de complexité ;
- distinguer une méthode longue d'une méthode complexe ;
- repérer une duplication avec CPD, en jetons plutôt qu'en lignes ;
- corriger les deux dettes sans changer le comportement, et le prouver.
</div>

## PMD regarde la forme du code

PMD analyse le source et applique des règles : catch vide, variable locale inutilisée, méthode privée jamais appelée, complexité cyclomatique, taille en instructions (NCSS), paramètres trop nombreux, littéraux répétés. Là où Checkstyle vérifie une convention de présentation, PMD vérifie une propriété structurelle.

Le projet utilise `qualite/pmd.xml` avec huit règles : `EmptyCatchBlock`, `AvoidDuplicateLiterals` (seuil 3), `UnusedLocalVariable`, `UnusedPrivateMethod`, `ShortVariable`, `CyclomaticComplexity` (seuil 8), `NcssCount` (seuil 25) et `ExcessiveParameterList` (seuil 5). PMD 7 a supprimé `ExcessiveMethodLength` ; `NcssCount` le remplace et compte les instructions plutôt que les lignes.

@@fig duplication|CPD compare des fenêtres de jetons, pas des lignes de texte : deux méthodes identiques produisent un bloc dupliqué localisé par fichier et par ligne.@@

## Mesurer la version historique

Comme pour SpotBugs, le profil `avant` restreint l'analyse au paquet historique. Le script produit le rapport et l'affiche.

@@cmd ch04/01-pmd@@

Neuf violations. La plus parlante est `NcssCount` : la méthode `ajouter` contient 50 instructions, pour un seuil de 25. Sa complexité cyclomatique est de 41, pour un seuil de 8. Ce n'est pas seulement une méthode longue : c'est une méthode qui prend seize décisions indépendantes (validation, doublon, numérisation, comptage, affichage) et qu'aucun test raisonnable ne peut couvrir exhaustivement.

Les autres violations confirment le diagnostic : `AvoidDuplicateLiterals` sur `"roman"`, `"essai"` et `" / "`, deux variables à un caractère (`n`, `c`), une variable locale `lus` jamais utilisée, un `catch` vide. Le `catch (Exception e) {}` de `avaler` est signalé à la fois par Checkstyle (`IllegalCatch`) et par PMD (`EmptyCatchBlock`) : deux points de vue, un même défaut.

## Mesurer la duplication

CPD (Copy-Paste Detector) est livré avec PMD. Il tokenise le source, découpe des fenêtres de 50 jetons et signale les fenêtres identiques. Le script lance `pmd:cpd` avec le profil `avant`.

@@cmd ch04/02-cpd@@

Une duplication de 16 lignes et 84 jetons entre `etiquettes()` ligne 113 et `etiquettesCompletes()` ligne 128. Les deux méthodes sont identiques, jusqu'au nom près. L'une est probablement une évolution de l'autre laissée en place ; aucune ne délègue à l'autre. C'est le cas d'école : le copier-coller a produit deux maintenance possibles pour une seule règle.

CPD ne dit pas laquelle garder, ni comment refactoriser. Il dit seulement : ces deux blocs sont le même. La décision appartient au développeur, et elle dépend du comportement attendu.

## Mesurer la version propre

Le script sans profil exécute `pmd:check` et `pmd:cpd` sur `propre`.

@@cmd ch04/03-propre@@

Aucune violation PMD, aucune duplication. `pmd:check` passe. Le contraste 9 → 0 et 1 → 0 est réel, mais il faut de nouveau lire le périmètre : le rapport CPD ne contient que `propre`. La duplication historique reste mesurable par le profil `avant`.

<div class="box piege" markdown="1">
Piège — les filtres PMD au niveau de l'exécution sont ignorés

Dans `maven-pmd-plugin` 3.26, un `<includes>` placé dans une exécution n'a pas filtré les sources comme attendu ; le plugin analysait tout le projet, y compris `avant`, et le build propre échouait sur la version historique. La solution retenue place les filtres au niveau du plugin et laisse le profil `avant` les remplacer. Même famille de piège que Checkstyle : le niveau où l'on écrit le filtre change son effet.
</div>

<div class="box piege" markdown="1">
Piège — un rapport PMD avec un espace de noms XML

Le rapport PMD 7 déclare un espace de noms par défaut. Un parseur qui cherche `violation` sans tenir compte du namespace trouve zéro élément et conclut « aucune violation ». `resume.py` compare les noms locaux (`endswith`) plutôt que les noms qualifiés. Un outil qui rend zéro doit toujours être suspecté avant d'être cru.
</div>

## Ce que PMD ne voit pas

PMD ne sait pas si une méthode de 24 instructions est cohérente ou non ; il compte. Il ne comprend pas qu'un `switch` sur des chaînes peut être remplacé par un `enum`, ni qu'une duplication de 40 jetons (sous le seuil) est tout aussi coûteuse. Ses seuils sont des projecteurs, pas des juges. La refactorisation des chapitres 7 et 8 part de ses signaux, mais les décisions sont argumentées.

## TP guidé — faire parler CPD

1. Ajoutez temporairement dans `RapportTexte` une seconde méthode copiée à l'identique de `produire`, avec un autre nom.
2. Lancez `mvnq pmd:cpd` puis `python qualite/resume.py cpd target/cpd.xml`. Combien de blocs et de jetons ?
3. Renommez la seconde méthode pour qu'elle appelle la première (`return produire(catalogue);`) et relancez. CPD disparaît : la duplication de texte a été remplacée par une délégation.
4. Supprimez la méthode temporaire.

## Exercices

1. **Longueur ou complexité ?** Une méthode de 60 lignes sans aucun `if` est-elle une violation de `NcssCount` ? De `CyclomaticComplexity` ? Expliquez la différence entre les deux mesures.
2. **Seuil de duplication.** Pourquoi CPD compte-t-il des jetons et non des lignes ? Donnez un exemple où deux textes différents cachent le même algorithme.
3. **Deux outils, un défaut.** Quel défaut de `avant` est signalé à la fois par Checkstyle et PMD, et par quelles règles ?

## À retenir

- PMD mesure des propriétés structurelles : taille, complexité, littéraux, code mort.
- `NcssCount` a remplacé `ExcessiveMethodLength` dans PMD 7.
- CPD compare des fenêtres de jetons ; une duplication est un fait, pas encore une décision.
- Les filtres de plugin se placent au bon niveau, sinon ils sont ignorés en silence.

# SonarQube : agréger, dater, décider {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- héberger SonarQube en local et créer un jeton d'analyse hors du dépôt ;
- analyser la version historique, lire les 42 défauts et les mesures de dette ;
- créer une porte de qualité à cinq conditions et l'associer au projet ;
- distinguer le statut d'une analyse du verdict d'une porte, et comprendre le piège du cache.
</div>

## Un serveur, pas un plugin

Checkstyle, PMD et SpotBugs produisent des rapports à un instant donné. SonarQube ajoute trois choses : une **base historique** (chaque analyse est datée et comparée à la précédente), une **vue agrégée** (les défauts de tous les outils dans un même référentiel) et une **décision** (la porte de qualité). C'est un serveur : il tourne dans Docker, expose une interface web et une API, et conserve ses données dans des volumes.

@@fig sonar|Le scanner Maven envoie le code et les rapports au serveur ; le serveur calcule les mesures, les conserve et évalue la porte de qualité, que la campagne interroge par l'API.@@

`compose.yaml` suffit : image `sonarqube:lts-community`, port 9000, trois volumes nommés. Aucune base externe n'est nécessaire ; la version communautaire embarque Elasticsearch et utilise un stockage interne. Pour un atelier, c'est le bon compromis. Pour une équipe, on brancherait PostgreSQL et un reverse proxy TLS.

<div class="box clair" markdown="1">
En clair

Une **analyse** est un événement daté : elle produit des mesures. Une **porte de qualité** est un jeu de conditions comparées à ces mesures. Une analyse peut réussir (le scanner a tout envoyé) alors que la porte échoue (les seuils ne sont pas tenus). Les deux mots ne sont pas synonymes, et le livre les distingue systématiquement.
</div>

## Le jeton, hors du dépôt

L'API SonarQube refuse les appels anonymes pour créer un jeton. Le premier script utilise le compte d'administration par défaut (`admin`/`admin`), demande un jeton nommé `atelier-tome29` et l'écrit dans `.sonar/token`, ignoré par Git. Le jeton n'apparaît jamais dans une sortie ni dans le texte.

@@cmd ch05/01-analyse@@

Le script enchaîne ensuite l'analyse Maven de la version historique sous la clé `bibliotheque-qualite-avant`. Le scanner envoie le code, les classes compilées, le rapport JaCoCo et les rapports des autres outils ; le serveur planifie une tâche d'analyse (Compute Engine). `sonar.py attendre` interroge `/api/ce/activity` jusqu'à voir la tâche terminée.

Pourquoi deux projets (`-avant` et le projet propre) ? Pour comparer deux états sans écraser l'historique. La version historique garde ses mesures ; la version propre aura les siennes. Un projet SonarQube n'est pas un dossier : c'est une clé stable qui reçoit des analyses successives.

## Créer une porte sur mesure

La porte par défaut de SonarQube (« Sonar way ») est raisonnable, mais le livre veut une porte explicite, courte et discutable. `sonar.py porte-assurer` crée la porte « Bibliotheque atelier », supprime les conditions héritées de la copie par défaut, ajoute exactement cinq conditions et l'associe au projet.

| Métrique | Opérateur | Seuil | Ce que la porte refuse |
|---|---|---|---|
| `bugs` | `GT` | 0 | le moindre défaut de fiabilité |
| `vulnerabilities` | `GT` | 0 | la moindre faille de sécurité |
| `coverage` | `LT` | 70 | une couverture inférieure à 70 % |
| `duplicated_lines_density` | `GT` | 3 | plus de 3 % de lignes dupliquées |
| `code_smells` | `GT` | 10 | plus de dix odeurs de code |

Créer une porte par API réserve une surprise : `create` recopie les conditions de la porte par défaut. Si l'on se contente d'ajouter les cinq conditions voulues, on en obtient dix ou douze. `porte-assurer` liste donc les conditions existantes, supprime celles qui ne sont pas dans la liste blanche, puis ajoute les manquantes. Une porte doit être **exactement** ce qu'on a décidé, pas un héritage.

Le second script associe la porte, relance l'analyse — une porte nouvellement associée n'est évaluée qu'à l'analyse suivante — puis lit le verdict.

@@cmd ch05/02-porte@@

Trois conditions sur cinq échouent : 5 bogues, une duplication de 3,4 % et 37 odeurs. La couverture (74,7 %) et l'absence de vulnérabilité passent. Le statut est `ERROR`. C'est exactement ce qu'on attend d'une version historique mesurée : la porte ne juge pas le chemin nominal, elle juge l'état du code.

<div class="box piege" markdown="1">
Piège — trois pièges de l'API SonarQube

D'abord l'authentification : un jeton envoyé en `Authorization: Bearer ...` reçoit un 401 ; il faut l'envoyer en Basic, avec le jeton comme nom d'utilisateur et un mot de passe vide (`curl -u "$JETON:"`, `-Dsonar.login` pour Maven). Ensuite la branche : `project_status` peut rendre des conditions vides si la branche demandée n'existe pas encore ; la campagne passe `branch=main`, qui est la branche par défaut créée par l'analyse. Enfin le cache : après `qualitygates/select`, le statut reste celui de l'analyse précédente jusqu'à la suivante. Le script relance l'analyse avant de lire la porte.
</div>

## Lire les défauts

Le troisième script liste les défauts ouverts et les mesures agrégées.

@@cmd ch05/03-defauts@@

Quarante-deux défauts : 5 bogues, 37 odeurs, aucune vulnérabilité. Les règles les plus fréquentes sont `java:S106` (écriture console, 12 occurrences), `java:S1104` (champ public, 5), `java:S1125` (accolades inutiles, 4). Les deux bogues bloquants sont instructifs : `java:S2095` sur le flux non fermé (le même que SpotBugs) et `java:S2275` sur `String.format("%d", "abc")` (un entier attendu, une chaîne fournie).

Les mesures racontent la même histoire avec d'autres unités : 582 lignes de code, 74,7 % de couverture, 3,4 % de duplication, **360 minutes** de dette estimée. La note de fiabilité est E (5.0, la plus mauvaise), la sécurité et la maintenabilité sont A. Autrement dit : le code ne fuit pas de secret détectable et reste lisible par endroits, mais il est fragile.

<div class="box piege" markdown="1">
Piège — la dette est une estimation, pas une facture

Les 360 minutes viennent d'une durée forfaitaire par règle, pas d'une mesure du temps réel de correction. Elles servent à comparer deux états et à prioriser, pas à promettre un chiffre au client. La même prudence vaut pour la couverture : un pourcentage élevé ne dit rien de la pertinence des assertions.
</div>

## Ce que SonarQube ajoute aux quatre outils

SonarQube ne remplace ni Checkstyle, ni PMD, ni SpotBugs, ni JaCoCo : il les **agrège** et il **date**. Il apporte aussi ses propres règles : complexité cognitive, littéraux dupliqués, écriture console, champs publics. Certaines recoupent les autres outils (le flux non fermé est vu par SpotBugs et par Sonar), d'autres sont spécifiques.

Le serveur garde l'historique : après le refactoring, la version propre aura un autre projet, et l'on pourra comparer les deux tableaux plutôt que de se fier à un souvenir. C'est la valeur principale : une mesure datée, reproductible, consultable par toute l'équipe.

## TP guidé — interroger l'API à la main

1. Avec le jeton de `.sonar/token`, appelez `GET /api/measures/component?component=bibliotheque-qualite-avant&metricKeys=bugs,coverage,code_smells`. Retrouvez les trois chiffres du chapitre.
2. Appelez `GET /api/issues/search?componentKeys=bibliotheque-qualite-avant&resolved=false&ps=1`. Combien de défauts ouverts au total ?
3. Appelez `GET /api/qualitygates/project_status?projectKey=bibliotheque-qualite-avant&branch=main`. Quelles conditions échouent, et avec quelles valeurs ?

## Exercices

1. **Analyse ou porte ?** Le scanner rend `SUCCESS` et la porte rend `ERROR`. Est-ce contradictoire ? Expliquez en une phrase.
2. **Cinq conditions.** Pourquoi une porte à cinq conditions est-elle plus facile à défendre qu'une porte à trente ?
3. **Jeton.** Pourquoi `.sonar/token` doit-il être ignoré par Git, alors que le nom du projet et l'URL du serveur peuvent figurer dans le POM ?

## À retenir

- SonarQube est un serveur : il agrège, date et décide ; il ne remplace pas les outils qui produisent les rapports.
- Une analyse réussie et une porte tenue sont deux événements distincts.
- Une porte se crée par API avec exactement les conditions voulues ; les conditions héritées se suppriment.
- Les mesures de dette sont des estimations comparables, pas des factures.

# JaCoCo : la couverture et ses angles morts {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- instrumenter les tests avec l'agent JaCoCo et lire un rapport par fichier ;
- distinguer couverture de lignes et couverture de branches ;
- comparer la version historique et la version propre, et expliquer les écarts ;
- brancher un seuil de 80 % sur `verify`, sans mesurer la version historique.
</div>

## Ce que mesure la couverture

JaCoCo instrumente les classes chargées pendant les tests. Pour chaque ligne, il note si elle a été exécutée ; pour chaque branche (`if`, `switch`, opérateur booléen), il note si les deux issues ont été prises. La couverture de lignes répond à « ce code a-t-il été traversé ? » ; la couverture de branches répond à « les deux côtés de chaque décision ont-ils été traversés ? ».

@@fig couverture|Deux versions, deux profils : la version historique couvre 66,1 % des lignes et 52,1 % des branches ; la version propre 96,3 % et 91,3 %. Le seuil de 80 % ne s'applique qu'à la version propre.@@

La couverture n'est pas une preuve de justesse. Un test qui appelle une méthode sans vérifier son résultat couvre la ligne et ne prouve rien. Mais une couverture faible est une preuve négative : des lignes n'ont jamais été exécutées, donc leur comportement n'a jamais été observé. C'est ce signal-là que le projet utilise.

## Le rapport par fichier

Le premier script exécute les tests et produit le rapport.

@@cmd ch06/01-couverture@@

Le total mélange les deux versions : 80,8 % des lignes et 65,0 % des branches. Ce chiffre global n'est pas la bonne lecture. Par fichier, la version propre est presque partout à 100 %, sauf `Configuration` à 60 % (6/10 lignes, 4/8 branches). La version historique est à 67,6 % et 53,8 %. Le détail explique le total ; le total seul le masque.

`Configuration` est le cas intéressant. La classe lit une variable d'environnement et lève une exception si elle est absente ; les tests couvrent le secret fourni, le secret absent et la vérification, mais pas toutes les combinaisons de blancs et de nullité. À 60 %, elle reste au-dessus du seuil global, et le choix est assumé : on ne remplit pas la couverture pour la couverture.

## Les écarts qui comptent

Le second script liste les fichiers sous 85 % de lignes, séparément pour chaque version.

@@cmd ch06/02-ecarts@@

Deux fichiers historiques sous 85 %, un seul fichier propre. La méthode `ajouter` de la version historique concentre les chemins non couverts : les branches d'affichage (`titre long`, `auteur long`, `catalogue volumineux`, `impossible`, `code vide`) ne sont pas toutes exercées, et certaines sont inatteignables après les validations précédentes. Une méthode de 50 lignes et de complexité 41 produit mécaniquement des chemins que les tests ne visitent pas.

Le fichier propre sous 85 % est `Configuration`, déjà commenté. La différence n'est pas seulement quantitative : dans la version propre, les règles sont dans des classes courtes, donc chaque test couvre une décision isolée. La couverture devient un indicateur utile ; dans la version historique, elle mesurait surtout la difficulté à atteindre les branches.

## Le seuil sur `verify`

Le POM branche JaCoCo en trois exécutions : `prepare-agent` (instrumente les tests), `rapport` (écrit le XML et le HTML en phase `test`) et `seuil` (vérifie en phase `verify`). Le seuil est `BUNDLE`/`LINE`/`COVEREDRATIO` ≥ 0,80, avec une exclusion des classes `avant/*`.

@@cmd ch06/03-seuil@@

Trente-six tests passent et le seuil est tenu : la version propre couvre 96,3 % des lignes. L'exclusion de `avant` n'est pas cosmétique : sans elle, le total mélangerait le code de production et un témoin volontairement abîmé. Le total global atteint 80,8 % (181/224), tout juste au-dessus du seuil : la moindre ligne non couverte côté propre ferait échouer le build à cause d'un code qu'on ne veut pas corriger. Exclure n'est pas tricher si l'exclusion est **nommée, justifiée et visible** dans le POM.

<div class="box piege" markdown="1">
Piège — la couverture SonarQube n'est pas la couverture JaCoCo

SonarQube affiche 74,7 % pour la version historique, alors que JaCoCo calcule 66,1 % de lignes. Les deux ne mesurent pas le même périmètre ni la même formule : Sonar intègre des lignes de test et applique sa propre définition de la couverture. Comparez toujours des chiffres produits par le même outil, sur le même périmètre. Un écart entre deux tableaux de bord n'est pas une erreur ; c'est un rappel de lire la définition.
</div>

## Couvrir quoi, au juste ?

Le seuil de 80 % porte sur les lignes, pas sur les branches. C'est un choix : la couverture de branches est plus coûteuse à obtenir et plus sensible au style de code. Le projet affiche les deux, exige l'une et documente l'autre. Une équipe peut préférer un seuil de branches ; l'important est de choisir, d'écrire le choix et de ne pas changer de métrique en cours de route.

La couverture ne dit pas non plus quels cas sont testés. `ReglesPretTest` vérifie sept situations (durées, amendes, plafond, retard nul, retard négatif, etc.) ; c'est la qualité des assertions qui donne du sens au 100 %. Un fichier à 100 % avec un seul test qui appelle tout sans rien vérifier serait un mauvais 100 %.

## TP guidé — regarder le HTML

1. Après `mvnq clean test jacoco:report`, ouvrez `target/site/jacoco/index.html` dans un navigateur.
2. Cliquez sur `Configuration.java`. Quelles lignes sont rouges ? Quelles branches sont jaunes ?
3. Ajoutez un test qui passe une chaîne blanche à `new Configuration(" ")` et vérifiez que la couverture de la classe augmente. Le test doit-il rester dans le projet ? Justifiez.

## Exercices

1. **Ligne ou branche ?** Une méthode `if (a && b)` exécutée avec `a=true, b=true` couvre-t-elle toutes les branches ? Expliquez.
2. **Seuil global.** Pourquoi le seuil de `verify` exclut-il `avant`, alors que le rapport du chapitre 6 l'inclut ?
3. **Faux 100 %.** Donnez un exemple de test qui couvre une ligne sans prouver son comportement.

## À retenir

- JaCoCo mesure l'exécution des lignes et des branches ; la couverture est un signal, pas une preuve.
- Le détail par fichier explique le total ; un total global mélangeant deux versions trompe.
- Un seuil sur `verify` empêche la régression, à condition d'exclure explicitement ce qu'on ne corrige pas.
- SonarQube et JaCoCo peuvent afficher des chiffres différents : même outil, même périmètre, sinon rien.

# Refactoring guidé : extraire sans casser {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- remplacer les nombres magiques par des constantes nommées, sans changer les valeurs ;
- extraire la validation d'ISBN et les règles de prêt dans des classes dédiées ;
- conserver la version historique comme témoin et prouver l'équivalence par des tests ;
- refactoriser par petites étapes : une règle déplacée, les tests relancés, l'ancienne copie supprimée.
</div>

## Ce que la mesure désigne

Les chapitres précédents ont produit un diagnostic convergent : la méthode `ajouter` concentre la dette. Elle valide l'ISBN, vérifie le doublon, compte les livres, affiche onze messages et manipule deux variables sur la même ligne. Checkstyle y voit des nombres magiques et des accolades ; PMD y voit 50 instructions et une complexité de 41 ; SpotBugs y voit un champ statique modifié ; Sonar y voit une complexité cognitive de 32.

@@fig refactor|La méthode historique cumule validation, état, comptage et affichage ; la version propre distribue ces responsabilités dans des classes nommées, sans changer les règles métier.@@

Le refactoring ne consiste pas à réécrire tout le projet d'un coup. Il consiste à déplacer **une** responsabilité, à relancer les tests, puis à supprimer l'ancienne version. Si un test tombe, on revient en arrière : le pas était trop grand.

## Première étape : nommer les nombres

Le premier script compare les nombres en clair de la version historique et les constantes de la version propre.

@@cmd ch07/01-magie@@

La version historique contient `13`, `21`, `14`, `7`, `0.15`, `15`, `1900`, `1000`, `1024` sans nom. Certains sont des règles métier (durées, tarif, plafond), d'autres des détails d'affichage (longueur de titre, seuil de catalogue), d'autres des tailles de tampon. La version propre les nomme là où ils ont un sens : `Isbn.LONGUEUR`, `Isbn.PREFIXE`, `Livre.ANNEE_MIN`, `Livre.ANNEE_MAX`, `ReglesPret.DUREE_ROMAN_JOURS`, `TARIF_RETARD_PAR_JOUR`, `PLAFOND_AMENDE`.

Nommer ne change pas la valeur. C'est précisément l'intérêt : le comportement reste identique, mais le lecteur n'a plus à deviner pourquoi `21` apparaît. Le nom porte la règle, et la règle peut être testée séparément.

## Deuxième étape : extraire la validation

Le second script montre la méthode historique et les deux extractions qui la remplacent.

@@cmd ch07/02-extraction@@

La validation d'ISBN devient un record `Isbn` avec un constructeur compact. Trois vérifications : longueur 13, préfixe `97`, caractères numériques. La normalisation (retrait des tirets et des espaces) est une fabrique `depuis`, séparée de la validation : on peut créer un `Isbn` déjà normalisé sans repasser par la saisie.

Les durées et l'amende deviennent `ReglesPret` : cinq constantes, une méthode `preparer` qui rend un `Emprunt` (avec échéance calculée), une méthode `amende` qui applique le tarif et le plafond. La catégorie n'est plus une chaîne validée par une cascade de `equals` : c'est un `enum` (chapitre 8).

La méthode `ajouter` de la version propre ne valide plus rien elle-même : elle reçoit un `Livre` déjà construit, et `Catalogue.ajouter` vérifie seulement le doublon. La façade `GestionBibliotheque` compose les objets sans exposer la liste. Chaque classe a une raison de changer, et une seule.

## Troisième étape : relancer les tests

Le troisième script exécute toute la suite après extraction.

@@cmd ch07/03-tests@@

Trente-six tests passent. Le chiffre a augmenté d'un test : `EquivalenceTest` compare désormais aussi les étiquettes (chapitre 8), en plus des durées et des amendes. Les autres tests n'ont pas bougé : `IsbnTest` (6), `LivreTest` (5), `CatalogueTest` (4), `ReglesPretTest` (7), `GestionBibliothequeTest` (3), `ConfigurationTest` (3), `GestionBibliothequeAvantTest` (5).

Le point crucial est que les tests de la version historique restent verts. On ne remplace pas l'ancien comportement par le nouveau : on vérifie que les deux coexistent et donnent les mêmes décisions sur les cas couverts.

<div class="box piege" markdown="1">
Piège — un refactoring sans test n'est qu'une réécriture

Si l'on supprime la méthode historique avant d'avoir écrit l'équivalence, on ne sait plus ce qu'elle faisait. Le livre garde `avant` dans le projet pour cette raison : il sert de spécification exécutable. Un refactoring se fait sous filet, jamais en aveugle.
</div>

## Quatrième étape : supprimer l'ancienne copie

Une fois l'équivalence vérifiée, l'ancienne implémentation peut disparaître du chemin de production. Elle reste dans `avant` comme témoin de mesure, mais la façade ne l'appelle plus. Les neuf classes de `propre` forment désormais le code de référence ; `avant` n'est plus qu'un banc d'essai.

Cette séparation a un coût : deux versions à compiler et à mesurer. Elle a un bénéfice : on peut comparer, chiffrer et revenir en arrière. À la fin du tome, la version historique est exclue de la porte de qualité et de la couverture exigée ; elle reste mesurée par les profils `avant` pour la pédagogie.

## Ce que le refactoring n'a pas changé

Les règles métier sont identiques : 21, 14 et 7 jours de prêt ; 0,15 euro par jour de retard, plafonné à 15 euros ; ISBN à 13 chiffres commençant par 97 ; année entre 1450 et 2100 ; refus des doublons. `EquivalenceTest` le vérifie pour les durées, les amendes et les étiquettes. Le reste — la validation des titres, des auteurs, des catégories — est couvert par les tests unitaires de la version propre.

Le refactoring a changé la **forme** : des classes courtes, des noms, des responsabilités. Il a aussi changé les **effets de bord** : plus d'écriture console dans le métier, plus de liste publique, plus de secret dans le code. Ces changements sont des améliorations, pas des équivalences ; le livre les distingue.

## TP guidé — refactoriser une petite règle

1. Dans `ReglesPret`, la méthode `amende` utilise `Math.min`. Réécrivez-la avec un `if` explicite, sans changer le résultat.
2. Lancez `mvnq clean test`. Les 36 tests doivent rester verts, y compris `EquivalenceTest`.
3. Lancez `mvnq clean verify`. Checkstyle, SpotBugs et PMD doivent rester à zéro. Si un outil proteste, lisez son message avant de changer le code.

## Exercices

1. **Nommer.** Pourquoi `1900` dans `etiquettes` est-il une règle métier alors que `1024` dans `lire` est un détail technique ? Comment les nommer pour que la différence soit visible ?
2. **Extraire.** Quelle responsabilité de `ajouter` ne doit **pas** aller dans `Isbn`, et pourquoi ?
3. **Prouver.** Si l'on supprimait `GestionBibliothequeAvantTest`, que perdrait-on dans la démonstration d'équivalence ?

## À retenir

- Un refactoring se fait par petits pas : déplacer, tester, supprimer.
- Nommer un nombre ne change pas sa valeur ; cela change ce qu'on peut vérifier.
- La version historique reste un témoin exécutable, pas une dette à cacher.
- Les effets de bord supprimés (console, état public, secret) sont des améliorations à dire, pas des équivalences à prouver.

# Duplication et stratégie : une seule règle {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- remplacer un `switch` sur chaînes par un `enum` qui porte la donnée ;
- traiter une duplication de 16 lignes sans perdre de comportement ;
- écrire un test d'équivalence qui compare les deux implémentations ;
- comprendre quand une duplication doit être supprimée et quand elle doit être laissée.
</div>

## Deux formes de duplication

La version historique duplique de deux façons. La première est visible : `etiquettes` et `etiquettesCompletes` sont identiques, 16 lignes et 84 jetons. La seconde est plus discrète : la durée de prêt est écrite trois fois — dans le `switch`, dans les constantes `DUREE`, et dans les messages. Une seule règle métier, trois endroits à corriger.

CPD ne voit que la première. La seconde relève de la conception : un `switch` sur des chaînes oblige à répéter la correspondance catégorie → durée partout où l'on en a besoin. Le remède est de faire porter la donnée par la catégorie elle-même.

@@fig duplication|CPD compare des fenêtres de jetons ; la duplication de 16 lignes est un fait. La duplication de règle, elle, se corrige en déplaçant la donnée dans l'énumération.@@

## Remplacer le switch par un enum

Le premier script montre le `switch` historique et l'énumération propre.

@@cmd ch08/01-duplication@@

Le `switch` retourne 21, 14 ou 7, et **zéro** pour une catégorie inconnue. Ce zéro silencieux est un défaut : une catégorie mal orthographiée produit une durée nulle au lieu d'une erreur. L'énumération `Categorie` rend l'erreur explicite (`IllegalArgumentException`) et associe la durée à chaque constante. Le `switch` disparaît ; la règle est définie une fois, dans `ReglesPret`, et référencée par l'énumération.

Le remplacement ne se fait pas sans précaution. `Categorie.depuis("inconnue")` lève une exception là où l'ancien code rendait 0. C'est un changement de comportement **volontaire** : le livre le documente et le teste. `ReglesPretTest` vérifie les trois catégories connues et le refus d'une catégorie inconnue.

## Supprimer la copie

Le deuxième script compare les blocs dupliqués et la version propre.

@@cmd ch08/02-strategie@@

La duplication disparaît parce que la version propre n'a qu'une seule méthode d'étiquettes, dans `RapportTexte`. Elle filtre les livres postérieurs à 1900, met le titre en majuscules avec `Locale.ROOT` (pour que le résultat ne dépende pas de la langue du poste), et concatène auteur et année. Les deux anciennes méthodes produisaient exactement la même sortie ; une seule suffit.

Fallait-il conserver les deux noms pour compatibilité ? Non : aucune façade ne les appelait, aucun test ne les utilisait. Supprimer une méthode publique inutilisée est un changement d'API ; dans un projet vivant, on vérifierait les appelants avant de le faire. Ici, le dépôt est le seul appelant, et la version historique reste dans `avant` pour la comparaison.

## Prouver l'équivalence

Le troisième script exécute `EquivalenceTest`, qui compare les deux implémentations.

@@cmd ch08/03-equivalence@@

Trois tests : mêmes durées par catégorie, mêmes amendes pour tous les retards (y compris négatif, nul, au-delà du plafond), mêmes étiquettes pour les livres récents. Le test des étiquettes construit le même catalogue des deux côtés : un livre de 1851 (exclu) et un livre de 1938 (inclus). La sortie de `avant.etiquettes()` doit être identique à celle de `RapportTexte.etiquettes(catalogue)`.

Ce test est le cœur du chapitre : il transforme une intuition (« les deux méthodes font la même chose ») en assertion reproductible. Sans lui, la suppression de la copie serait une foi, pas une preuve.

<div class="box piege" markdown="1">
Piège — une duplication peut cacher deux comportements

Avant de fusionner deux blocs identiques, vérifiez qu'ils le resteront. Si l'un doit évoluer pour une raison métier et l'autre non, la duplication est peut-être intentionnelle. Ici, les deux méthodes portaient le même nom de rôle (étiquettes) et la même règle ; la fusion est sûre. Ailleurs, deux blocs identiques peuvent représenter deux concepts distincts qui divergent demain : la duplication est alors moins coûteuse qu'une abstraction prématurée.
</div>

## Ce que la duplication coûte

La duplication de 16 lignes coûtait peu à court terme : une méthode de plus, un nom de plus. Elle coûtait cher à moyen terme : chaque correction de format devait être faite deux fois, et rien ne garantissait que les deux copies restent synchronisées. CPD a rendu le coût visible ; le test d'équivalence a rendu la fusion sûre.

La duplication de règle, elle, coûtait plus cher encore : la durée de prêt était répétée dans le `switch`, dans les messages et dans les constantes. Un changement de politique (par exemple 30 jours pour les romans) aurait demandé trois modifications cohérentes. L'énumération ramène ce coût à un seul endroit.

## TP guidé — casser la copie pour voir

1. Dans `RapportTexte.etiquettes`, remplacez `livre.annee() > ANNEE_MIN_ETIQUETTE` par `>=`.
2. Lancez `mvnq clean test -Dtest=EquivalenceTest`. Le test doit échouer : le livre de 1938 reste inclus, mais un livre exactement de 1900 changerait de camp. Ajoutez un livre de 1900 au test pour rendre l'écart visible, puis rétablissez `>`.
3. Lancez `mvnq pmd:cpd` et vérifiez que la version propre reste à zéro duplication.

## Exercices

1. **Enum ou map ?** Pourquoi une énumération est-elle préférable à une `Map<String, Integer>` pour les durées de prêt ?
2. **Zéro silencieux.** Quel comportement de l'ancien code l'énumération corrige-t-elle, et comment le test le prouve-t-il ?
3. **Duplication utile.** Donnez un exemple où deux blocs identiques ne devraient pas être fusionnés.

## À retenir

- Une duplication de code se mesure ; une duplication de règle se conçoit.
- Un `enum` qui porte la donnée supprime un `switch` et un zéro silencieux.
- Un test d'équivalence compare les deux implémentations avant de supprimer l'ancienne.
- Toute duplication n'est pas à supprimer : deux concepts distincts peuvent se ressembler aujourd'hui et diverger demain.

# La revue : ce que les outils ne voient pas {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- automatiser la partie mécanique de la revue avec `revue.py` ;
- lire un diff plutôt qu'un fichier, et poser les bonnes questions ;
- reconnaître les limites des outils : secret en clair, intention, contexte ;
- produire un verdict de revue reproductible avant la lecture humaine.
</div>

## La revue commence par les motifs

Une revue humaine coûte du temps. On peut en automatiser la partie répétitive : recherche de `System.out`, de `catch (Exception)`, de `TODO`, de `printStackTrace`, de `new String(...)` sans encodage, de `.delete()` dont le résultat est ignoré. `qualite/revue.py` parcourt les fichiers Java et signale ces motifs avec fichier, ligne et extrait.

@@fig revue|La revue mécanique filtre les motifs interdits ; la checklist humaine traite le sens, le contrat, l'état et les tests ; le verdict ne prononce qu'après les deux.@@

Ce n'est ni Checkstyle ni SonarQube : c'est un script de projet, écrit en trente lignes, qui encode les habitudes de l'équipe. Son intérêt est la transparence : chacun peut lire les motifs et les discuter. Un outil commercial ferait la même chose avec plus de règles et moins de contrôle.

## La revue de la version historique

Le premier script passe `revue.py` sur `avant`.

@@cmd ch09/01-revue-avant@@

Quinze alertes : douze écritures console, une exception trop large, un encodage par défaut, un résultat de suppression ignoré. Le script ne signale pas le `TODO` ni le `printStackTrace` parce qu'il n'y en a pas ; il ne signale pas non plus le mot de passe en clair, car aucun de ses motifs ne le cherche.

Cette liste est un bon ordre de lecture. On commence par les alertes mécaniques, on les corrige ou on les justifie, puis on lit le code pour le sens. Une revue qui commence par le sens sans avoir filtré le bruit mécanique passe du temps sur des détails et rate les vrais problèmes.

## La revue de la version propre

Le second script passe `revue.py` sur `propre`.

@@cmd ch09/02-revue-propre@@

Zéro alerte sur neuf fichiers. La version propre n'écrit pas sur la console, ne lève pas d'exception trop large, ne construit pas de chaîne avec l'encodage par défaut et ne supprime pas de fichier. La lecture humaine peut commencer.

## Ce que les outils ont manqué

La version historique contient `public static final String MOT_DE_PASSE = "biblio-secret";`. Aucun des cinq outils ne le signale comme vulnérabilité :

- Checkstyle ne sait pas ce qu'est un secret ;
- PMD vérifie des structures, pas des valeurs ;
- SpotBugs ne voit pas cette constante comme une fuite ;
- JaCoCo mesure l'exécution, pas la sensibilité ;
- SonarQube 9.9 compte zéro vulnérabilité sur le projet historique.

C'est le point le plus important du chapitre. Les outils sont excellents pour ce qu'ils mesurent et aveugles au reste. Un secret en clair, une règle métier fausse, une intention contraire au besoin : seule une personne qui lit le code avec une checklist peut les trouver. La version propre déplace le secret dans une variable d'environnement (`BIBLIO_MOT_DE_PASSE`), lue par `Configuration`, et refuse un secret absent.

<div class="box piege" markdown="1">
Piège — confondre « zéro défaut » et « code sûr »

Une porte de qualité à zéro bogue ne dit rien sur les secrets, les choix métier ou la vie privée. Elle dit que les règles configurées sont satisfaites. La revue humaine reste nécessaire, et la checklist doit inclure explicitement ce que les outils ne voient pas : données personnelles, secrets, droits d'accès, messages d'erreur, dépendances.
</div>

## La checklist de revue

Une revue efficace tient en six questions, posées dans cet ordre :

| Question | Ce qu'on cherche | Signal d'alarme |
|---|---|---|
| Le nom dit-il le sens ? | intention, vocabulaire métier | `donnees`, `traiter`, `manager` |
| Le contrat est-il clair ? | entrées, sorties, exceptions | méthode qui rend `null` sans le dire |
| Les erreurs sont-elles explicites ? | exception, `Optional`, code d'erreur | `catch` vide, `return null` |
| Qui peut modifier l'état ? | encapsulation, immuabilité | liste publique, setter inutile |
| Les cas limites sont-ils testés ? | bornes, absent, doublon | test seulement sur le chemin nominal |
| Le diff est-il minimal ? | une intention par changement | refactoring mélangé à une correction |

La checklist ne remplace pas le jugement ; elle l'organise. Elle évite aussi les revues infinies : quand les six questions ont une réponse, on peut approuver ou demander une modification précise.

## Le verdict

Le troisième script exécute `mvn clean verify` et résume les contrôles automatiques.

@@cmd ch09/03-verdict@@

Trente-six tests verts, Checkstyle 0, SpotBugs 0, PMD 0, seuil JaCoCo tenu. La revue peut alors se concentrer sur ce que les outils ne voient pas. Le verdict n'est pas « le code est parfait » ; il est « rien de mécanique ne bloque, la lecture humaine peut commencer ».

<div class="box clair" markdown="1">
En clair

Une revue se fait sur un **diff**, pas sur un fichier entier. Le diff montre l'intention ; le fichier montre l'état. Lire un fichier de 400 lignes pour comprendre un changement de trois lignes est une perte de temps. Les outils aident à réduire le diff : un format stable produit des diffs lisibles.
</div>

## TP guidé — revoir un petit changement

1. Créez une branche locale et modifiez `ReglesPret.PLAFOND_AMENDE` de 15.0 à 20.0.
2. Lancez `mvnq clean test`. Quels tests échouent ? Que disent-ils du contrat ?
3. Lancez `python qualite/revue.py src/main/java/.../propre`. Le changement est-il détecté ? Pourquoi ?
4. Revenez au commit précédent. Vous venez de faire une revue guidée par les tests et les motifs.

## Exercices

1. **Motifs.** Pourquoi `revue.py` ne cherche-t-il pas les secrets ? Comment l'ajouter sans produire trop de faux positifs ?
2. **Checklist.** Pour une méthode qui rend `null` quand le livre est absent, quelles questions de la checklist sont concernées ?
3. **Portée.** Pourquoi une revue qui ne regarde que le diff peut-elle manquer un problème d'architecture ?

## À retenir

- La revue mécanique filtre le bruit ; la revue humaine juge le sens.
- Aucun des cinq outils ne détecte le mot de passe en clair de la version historique : c'est la limite à connaître.
- Une checklist courte et stable rend les revues comparables et défendables.
- Le verdict automatique autorise la lecture humaine ; il ne la remplace pas.

# La porte de qualité et le bilan {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- analyser la version propre avec SonarQube en excluant explicitement la version historique ;
- faire passer la même porte « Bibliotheque atelier » de `ERROR` à `OK` ;
- lire les mesures finales et les comparer au point de départ ;
- arrêter et effacer le banc sans laisser de volume ni de jeton.
</div>

## Une porte, deux projets

La porte « Bibliotheque atelier » a été créée au chapitre 5 et associée à la version historique. Au chapitre 10, elle est associée à la version propre, un projet SonarQube distinct. C'est volontaire : chaque état garde son historique, et la comparaison ne dépend pas d'un écrasement.

L'analyse propre exclut `**/avant/**` : SonarQube ne mesure ni ne juge la version historique dans ce projet. L'exclusion est visible dans la commande, répétée dans le texte et vérifiée par les mesures (411 lignes de code au lieu de 582). Elle n'est pas cachée dans un fichier de configuration.

## L'analyse propre

Le premier script analyse, attend la tâche, associe la porte, relance l'analyse et lit le verdict.

@@cmd ch10/01-porte@@

L'analyse réussit, puis la porte rend `OK`. Les cinq conditions passent : zéro bogue, zéro vulnérabilité, couverture au-dessus de 70 %, duplication sous 3 %, odeurs sous 10. Le même jeu de conditions qui rendait `ERROR` au chapitre 5 rend `OK` ici : la porte n'a pas bougé, le code a changé.

@@fig porte|La même porte appliquée aux deux états : la version historique échoue sur trois conditions, la version propre les tient toutes.@@

<div class="box piege" markdown="1">
Piège — la porte n'est pas une note

`OK` ne signifie pas « ce code est bon ». Cela signifie que cinq métriques choisies sont dans leurs seuils. Un code sans bogue détecté peut être incompréhensible, un code couvert peut être faux, un code sans duplication peut être mal découpé. La porte est un garde-fou contre les régressions mesurables, pas un certificat de qualité.
</div>

## Le bilan chiffré

Le deuxième script reconstruit le projet, compte les tests et la couverture, puis interroge SonarQube.

@@cmd ch10/02-bilan@@

Trente-six tests verts, 96,3 % des lignes du code propre couvertes. SonarQube mesure 411 lignes de code, zéro bogue, zéro vulnérabilité, zéro odeur, 94,8 % de couverture, zéro duplication, zéro minute de dette. Les trois notes sont A.

Le contraste avec le chapitre 5 est complet :

| Indicateur | Version historique | Version propre |
|---|---|---|
| Tests | 36 (dont 5 sur `avant`) | 36 |
| Checkstyle | 55 violations | 0 |
| SpotBugs | 16 défauts | 0 |
| PMD | 9 violations | 0 |
| CPD | 1 duplication (16 lignes) | 0 |
| Couverture JaCoCo (propre) | 66,1 % | 96,3 % |
| Défauts SonarQube | 42 | 0 |
| Dette SonarQube | 360 min | 0 min |
| Porte « Bibliotheque atelier » | ERROR | OK |

<div class="box clair" markdown="1">
Six preuves, pas une impression

Le bilan ne s'appuie pas sur une appréciation : Checkstyle rend 0, SpotBugs 0, PMD 0, CPD 0, JaCoCo tient le seuil et SonarQube rend `OK`. Chaque preuve est une sortie de `sorties/`, rejouable par `executer.py`. Si l'une des six tombe, le tome n'est pas terminé.
</div>

## Ce que la campagne a appris

**Les outils se recoupent sans se remplacer.** Le flux non fermé est vu par SpotBugs (`OS_OPEN_STREAM`) et par SonarQube (`java:S2095`) ; le `catch` vide par Checkstyle (`IllegalCatch`) et PMD (`EmptyCatchBlock`) ; la duplication par CPD et Sonar. Mais le secret en clair n'est vu par aucun. La complémentarité n'est pas la redondance.

**Le périmètre est une décision.** Analyser tout le projet, exclure `avant`, filtrer une exécution : chaque choix change les chiffres. Un rapport sans périmètre n'est pas interprétable. Le livre écrit le périmètre à chaque fois.

**La porte est un contrat d'équipe.** Cinq conditions, des seuils discutés, un statut binaire. Une porte à trente conditions ne se défend pas ; une porte à cinq se discute et se fait respecter.

**Le refactoring se prouve.** Trente-six tests, dont trois d'équivalence, ont permis de déplacer les règles sans changer les décisions métier. Sans eux, la version propre serait une réécriture, pas un refactoring.

## Nettoyer le banc

Le troisième script arrête SonarQube, supprime ses volumes et efface le jeton local.

@@cmd ch10/03-nettoyage@@

Le conteneur et les trois volumes disparaissent, le réseau est supprimé, le jeton est effacé. `docker compose ps` ne montre plus rien. Le dépôt ne contient ni secret, ni donnée d'analyse, ni volume. La prochaine campagne repartira d'un serveur vierge, comme celle qui a produit ce livre.

<div class="box piege" markdown="1">
Piège — `down` sans `-v` laisse les données

`docker compose down` arrête et supprime le conteneur, mais conserve les volumes nommés. Les analyses, le jeton et les utilisateurs restent. Pour un atelier reproductible, il faut `down -v`. Attention : `-v` supprime **toutes** les données du projet Compose ; ne le lancez pas sur un volume que vous voulez garder.
</div>

## Utiliser cette porte en équipe

En local, la campagne suffit. En équipe, la même chaîne se branche sur l'intégration continue : `mvn verify` exécute Checkstyle, SpotBugs, PMD et JaCoCo ; `sonar:sonar` envoie l'analyse ; la porte bloque la fusion si elle échoue. Le tome 9 (intégration et livraison continues) montre comment brancher ces commandes dans GitLab CI ou Jenkins.

Deux règles rendent la porte utile plutôt que décorative : elle doit être **la même** pour tous les projets de l'équipe, et elle doit être **visible** dans la revue de code. Une porte qu'on découvre après la fusion ne sert à rien.

## TP guidé — faire échouer la porte volontairement

1. Dans `pom.xml`, baissez le seuil JaCoCo de 0,80 à 0,99.
2. Lancez `mvnq clean verify`. Le build doit échouer sur le seuil de couverture, avant même SonarQube.
3. Rétablissez 0,80, relancez et vérifiez le retour au vert. Vous venez de voir qu'une porte locale peut bloquer avant le serveur.

## Exercices

1. **Même porte, deux projets.** Pourquoi associer la porte à deux projets plutôt qu'à un seul projet réanalysé ?
2. **Exclusion.** Quelles mesures changeraient si l'on retirait `-Dsonar.exclusions='**/avant/**'` ? Serait-ce plus honnête ?
3. **Nettoyage.** Que resterait-il après `docker compose down` sans `-v`, et pourquoi est-ce un problème pour la reproductibilité ?

## À retenir

- La porte est un contrat : mêmes conditions, seuils explicites, verdict binaire.
- La version propre passe les cinq conditions ; la version historique en échoue trois.
- Le bilan s'appuie sur six preuves reproductibles, pas sur une appréciation.
- `docker compose down -v` supprime les volumes ; sans `-v`, les données restent.

# Annexe A — Corrigés des exercices {.annexe}

## Chapitre 1

1. **Classer.** `import java.io.*;` et les accolades sont du style ; `catch (Exception e) {}` est à la fois style (Checkstyle) et conception (PMD) ; `public static List catalogue` est de la conception (état partagé exposé) ; `new String(tampon)` est de la correction (encodage) ; le `switch` sans `default` est de la conception et de la correction (cas silencieux).
2. **Garder le témoin.** Pour mesurer l'écart avec la version historique (avant/après) et pour que les tests d'équivalence aient un objet à comparer. Supprimer `avant` supprimerait la preuve que le refactoring préserve le métier.
3. **Plus faible couverture.** `Configuration` (60 %), parce que les chemins d'environnement absent ou blanc ne sont pas tous exercés. C'est acceptable au seuil global de 80 % ; si l'on veut plus, on ajoute des tests ciblés, pas des appels vides.

## Chapitre 2

1. **Compter.** `LeftCurly` (19) produit le plus de violations. En corrigeant toutes les accolades, il resterait 36 violations (55 − 19).
2. **Seuils.** 40 lignes et 5 paramètres sont des choix d'équipe, pas des lois : ils dépendent du langage, du domaine et du style. L'important est de les écrire et de les appliquer uniformément.
3. **Sans `@verification`.** `checkstyle:check` sans exécution applique la configuration du plugin, sans le filtre `**/propre/**`. Comme le plugin n'a pas d'`includes` global, il analyserait tout le projet et échouerait sur `avant`. C'est l'exécution nommée qui porte le filtre.

## Chapitre 3

1. **Priorités.** `OS_OPEN_STREAM` d'abord (ressource système, verrou de fichier), puis `SF_SWITCH_NO_DEFAULT` (cas silencieux), puis `URF_UNREAD_FIELD` (code mort, sans effet à l'exécution).
2. **Supprimer l'avertissement.** `@SuppressFBWarnings` masque le symptôme sans corriger l'encodage : le comportement dépendrait toujours de la plateforme. Il faut passer un `Charset` explicite (UTF-8) ou lire avec un `Reader` configuré.
3. **Périmètre.** Le zéro de `propre` ne dit rien de `avant`. La version historique reste dans le dépôt et doit être mesurée par le profil `avant` pour que la comparaison et la pédagogie tiennent.

## Chapitre 4

1. **Longueur ou complexité.** Une méthode de 60 lignes sans `if` viole `NcssCount` (60 > 25) mais pas `CyclomaticComplexity` (1). La première mesure la taille, la seconde le nombre de chemins.
2. **Jetons.** Deux textes différents peuvent cacher le même algorithme (noms de variables changés, commentaires différents). CPD compare la structure des jetons, pas l'apparence.
3. **Deux outils.** Le `catch (Exception e) {}` : Checkstyle `IllegalCatch` et PMD `EmptyCatchBlock`.

## Chapitre 5

1. **Analyse et porte.** Non : le scanner a réussi à envoyer l'analyse ; la porte juge les mesures et peut échouer. Ce sont deux étapes distinctes.
2. **Cinq conditions.** Parce qu'elles se discutent, se justifient et se maintiennent. Trente conditions produisent des exceptions et une porte qu'on finit par ignorer.
3. **Jeton.** Le jeton autorise des écritures sur le serveur ; le nom du projet et l'URL sont des informations publiques. Un secret dans Git est un secret compromis.

## Chapitre 6

1. **Branches.** Non : avec `a=true, b=true`, la branche `b=false` n'est pas prise, et la branche `a=false` non plus. La couverture de branches serait partielle.
2. **Exclure.** Parce que le seuil doit empêcher une régression du code qu'on maintient. `avant` est un témoin pédagogique, pas du code de production ; l'inclure ferait échouer le build pour une dette volontairement conservée.
3. **Faux 100 %.** Un test qui appelle `amende(10)` sans vérifier le montant couvre les lignes de calcul mais ne prouve pas le résultat.

## Chapitre 7

1. **Nommer.** `1900` est une règle d'affichage métier (seuil des livres récents) ; `1024` est une taille de tampon technique. Les nommer `ANNEE_MIN_ETIQUETTE` et `TAILLE_TAMPON` rend la différence visible.
2. **Responsabilité.** La vérification du doublon ne doit pas aller dans `Isbn` : elle dépend du catalogue, pas de l'identifiant. `Isbn` valide la forme ; `Catalogue` valide l'unicité.
3. **Sans `GestionBibliothequeAvantTest`.** On perdrait la preuve que la version historique fonctionne sur le chemin nominal, donc la référence de comparaison. `EquivalenceTest` ne suffirait pas : il suppose que `avant` se comporte correctement.

## Chapitre 8

1. **Enum ou map.** L'énumération est typée, exhaustive à la compilation, et associe la donnée à la constante. Une `Map` accepte n'importe quelle clé et rend `null` si la clé manque.
2. **Zéro silencieux.** L'ancien `switch` rendait 0 pour une catégorie inconnue ; `Categorie.depuis` lève `IllegalArgumentException`. `ReglesPretTest` vérifie les trois catégories et le refus d'une inconnue.
3. **Duplication utile.** Deux validateurs identiques pour deux formulaires distincts peuvent diverger (l'un acceptera un champ optionnel, l'autre non) ; les fusionner créerait un couplage prématuré.

## Chapitre 9

1. **Secrets.** Parce qu'un motif textuel produirait trop de faux positifs et ne couvrirait pas les secrets construits. On peut chercher des noms (`password`, `secret`, `token`) et des formats connus, puis trier manuellement ; la revue humaine reste nécessaire.
2. **Checklist.** Le contrat (rend `null` sans le dire), les erreurs (exception ou `Optional`), et les cas limites (absent, doublon).
3. **Architecture.** Un diff peut être localement correct et violer une règle de dépendance (par exemple un adaptateur qui appelle directement un autre adaptateur). Seuls un test d'architecture ou une vue d'ensemble le voient.

## Chapitre 10

1. **Deux projets.** Pour conserver les deux historiques et comparer les mesures sans écraser l'un par l'autre. Un seul projet réanalysé perdrait l'état initial.
2. **Exclusion.** La dette, les défauts et la couverture incluraient `avant` ; la porte échouerait. Ce serait « honnête » sur l'état du dépôt, mais ce n'est pas le contrat choisi : on mesure le code de production, on garde `avant` comme témoin.
3. **Nettoyage.** Les volumes resteraient (données, extensions, journaux), donc les analyses et le jeton. La campagne suivante ne repartirait pas d'un état vierge et les compteurs pourraient différer.

# Annexe B — Aide-mémoire {.annexe}

## Commandes de la campagne

```bash
# depuis livres/code/bibliotheque-qualite
python executer.py                 # tous les chapitres, dans l'ordre
python executer.py ch02 ch03       # certains chapitres
python executer.py ch01            # vérifier versions, démarrer SonarQube

# outils, séparément
mvn -B -q clean checkstyle:checkstyle
mvn -B -q -Pavant compile spotbugs:spotbugs
mvn -B -q -Pavant compile pmd:pmd
mvn -B -q -Pavant pmd:cpd
mvn -B -q clean test jacoco:report
mvn -B -q verify

# rapports
python qualite/resume.py checkstyle target/checkstyle-result.xml --max 10
python qualite/resume.py spotbugs target/spotbugsXml.xml --seulement avant
python qualite/resume.py pmd target/pmd.xml
python qualite/resume.py cpd target/cpd.xml
python qualite/resume.py jacoco target/site/jacoco/jacoco.xml --seulement propre
python qualite/resume.py tests

# SonarQube
python qualite/sonar.py attendre bibliotheque-qualite --depuis "$(date +%s)"
python qualite/sonar.py porte bibliotheque-qualite --exiger OK
python qualite/sonar.py mesures bibliotheque-qualite
python qualite/sonar.py defauts bibliotheque-qualite --max 5
python qualite/sonar.py porte-assurer --nom "Bibliotheque atelier" --projet bibliotheque-qualite

# revue
python qualite/revue.py src/main/java/fr/exemple/bibliotheque/qualite/propre

# service
docker compose up -d
docker compose down -v
```

## Où lire quoi

| Besoin | Fichier | Ce qu'on y trouve |
|---|---|---|
| style | `qualite/checkstyle.xml` | règles, seuils, exceptions |
| conception | `qualite/pmd.xml` | complexité, NCSS, littéraux, catch |
| rapports | `target/*.xml` | sorties brutes des outils |
| couverture | `target/site/jacoco/index.html` | lignes et branches par fichier |
| SonarQube | `http://127.0.0.1:9000` | analyses, mesures, porte |
| sorties du livre | `sorties/chNN/*.txt` | ce que le texte imprime |
| campagne | `executer.py`, `chapitres/` | ordre, scripts, arrêt sur échec |

## Seuils du projet

- Checkstyle : lignes 100, méthode 40, paramètres 5, indentation 4.
- PMD : complexité 8, NCSS 25, littéraux 3, paramètres 5.
- CPD : 50 jetons minimum.
- JaCoCo : 80 % de lignes sur `propre`, `avant` exclu.
- SonarQube : bogues 0, vulnérabilités 0, couverture ≥ 70, duplication ≤ 3, odeurs ≤ 10.

## Vocabulaire

- **Analyse** : envoi daté du code et des rapports au serveur SonarQube.
- **Porte de qualité** : jeu de conditions et verdict `OK`/`ERROR`.
- **Dette** : estimation du temps de correction, en minutes.
- **Couverture de lignes** : lignes exécutées par les tests.
- **Couverture de branches** : issues des décisions exécutées.
- **Duplication** : fenêtre de jetons identique dans deux blocs.
- **Équivalence** : même décision métier dans deux implémentations, prouvée par test.

# Annexe C — Sources et reproductibilité {.annexe}

## Le projet

Tout le code de ce tome est dans `livres/code/bibliotheque-qualite` :

```
bibliotheque-qualite/
  pom.xml                     Java 17, plugins Checkstyle, SpotBugs, PMD, JaCoCo, Sonar
  compose.yaml                SonarQube 9.9 (image lts-community), volumes, port 9000
  qualite/                    checkstyle.xml, pmd.xml, resume.py, sonar.py, revue.py
  src/main/java/.../avant/    version historique (2 classes)
  src/main/java/.../propre/   version refactorisée (9 classes)
  src/test/java/.../          tests, dont EquivalenceTest
  chapitres/chNN/*.sh         30 scripts, trois par chapitre
  sorties/chNN/*.txt          sorties réelles, écrites par executer.py
  executer.py, outils.sh      campagne et raccourcis
```

## Rejouer la campagne

Depuis `livres/` :

```bash
cd code/bibliotheque-qualite
python executer.py
cd ../..
python sources-qualite/figures.py
python sources-qualite/assemble.py sources-qualite/qualite.src.md qualite.md
python build.py qualite.md Qualite_et_dette_technique.pdf
```

Prérequis : Java 17, Maven 3.9, Python 3, Git Bash, Docker Desktop. Premier lancement : téléchargement de l'image SonarQube et des plugins Maven (20 à 30 minutes). Les campagnes suivantes sont plus rapides ; `ch10/03-nettoyage.sh` supprime le volume SonarQube.

## Versions de la campagne

| Composant | Version |
|---|---|
| Java | 17.0.12 |
| Maven | 3.9.16 |
| Docker | 29.8.2 |
| SonarQube | 9.9.8.100196 (`sonarqube:lts-community`) |
| Scanner Maven Sonar | 5.1.0.4751 |
| Checkstyle | 10.17.0 (plugin 3.6.0) |
| SpotBugs | 4.8.6.6 |
| PMD / CPD | 7.7.0 (plugin 3.26.0) |
| JaCoCo | 0.8.12 |
| JUnit Jupiter | 5.11.4 |

## Provenance des résultats

Toutes les sorties marquées **Résultat** proviennent de `sorties/`, écrites par `executer.py` lors de la campagne du 9 décembre 2026 sur la machine de l'auteur (Windows 11, Git Bash). Les identifiants de tâche SonarQube, les durées et les horodatages varient d'une exécution à l'autre ; les compteurs, les seuils et les verdicts sont reproductibles.

Deux sorties ont été stabilisées après une première campagne :

- `sonar.py attendre` ignore désormais les tâches soumises avant le début de l'analyse (`--depuis`), sinon il pouvait lire le statut de l'analyse précédente et afficher une porte sans conditions ;
- `EquivalenceTest` compare aussi les étiquettes, pour que la suppression de la duplication soit prouvée et pas seulement constatée.

## Références

Ce tome n'utilise aucun ouvrage de `Assets/` : il n'en recopie ni texte, ni exemple, ni jeu de données. Les références sont les documentations officielles des outils, consultées pour les versions et les options :

- Checkstyle, documentation des règles et du plugin Maven ;
- SpotBugs, manuel des détecteurs et du plugin `spotbugs-maven-plugin` ;
- PMD, guide des règles et de CPD pour la version 7 ;
- JaCoCo, documentation de l'agent et du plugin `jacoco-maven-plugin` ;
- SonarQube, documentation de l'API Web et des portes de qualité (version 9.9 LTS) ;
- Maven, guide des profils et du cycle de vie.

Les extraits de code affichés dans le livre sont produits par `assemble.py` à partir des fichiers du dépôt ; les commandes et les sorties sont insérées par les marqueurs `@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag` et `@@fig`.
