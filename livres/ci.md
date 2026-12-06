% Intégration et livraison continues
<style>
/* propre au tome CI/CD : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Intégration et livraison continues<br>GitLab CI et Jenkins</div>
  <div class="s">Pipelines, étapes et tâches, tests et rapports, artefacts et cache,<br>image Docker, Jenkins décrit en code, et ce qui se passe quand ça casse</div>
  <div class="rule"></div>
  <div class="m">GitLab CI (gitlab-ci-local 4.77) · Jenkins LTS · Maven · Docker Desktop<br>Projet fil rouge : la bibliothèque construite, testée et emballée à chaque commit, suite des tomes <em>Git et IntelliJ IDEA</em> et <em>Docker et Kubernetes</em></div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le neuvième de la série. Jusqu'ici, c'est vous qui lanciez `mvn test`, `docker build` et le reste, quand vous y pensiez. Un **pipeline d'intégration continue** le fait à chaque modification, toujours de la même façon, sur une machine propre : il compile, lance les tests, emballe l'application et construit son image. Si quelque chose casse, il le dit tout de suite, et il dit quoi. On écrit le même pipeline deux fois, pour les deux outils les plus répandus : **GitLab CI** et **Jenkins**.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les commandes de ce livre ont été exécutées dans Git Bash, sous Windows 11, avec Docker Desktop. Chaque bloc **Résultat** est la sortie réelle, copiée par programme ; quand une commande se termine par `| grep`, ce filtre fait partie de la commande montrée : les journaux complets de Maven comptent des centaines de lignes. Les chapitres s'enchaînent sur le même dépôt.
</div>

<div class="box clair" markdown="1">
GitLab sans serveur GitLab

Un serveur GitLab complet demande environ 4 Go de mémoire à lui seul : trop pour un poste d'apprentissage. Ce livre joue donc les pipelines GitLab avec **gitlab-ci-local**, un outil libre qui lit le même fichier `.gitlab-ci.yml` et exécute ses tâches dans Docker, comme le ferait un *runner* GitLab. Le fichier est exactement celui que vous pousseriez sur GitLab ; seules les fonctions du site (pages web, déclenchement à chaque `push`) manquent, et sont décrites. Jenkins, lui, tourne pour de vrai, dans un conteneur.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">GitLab CI</p>
<p><span class="n">0</span>L'atelier : intégration et livraison continues</p>
<p><span class="n">1</span>Le premier pipeline GitLab</p>
<p><span class="n">2</span>Les tests, et un pipeline qui échoue</p>
<p><span class="n">3</span>Artefacts, cache et image Docker</p>
<p class="tp-part">Jenkins</p>
<p><span class="n">4</span>Jenkins, installé et configuré en code</p>
<p><span class="n">5</span>Le Jenkinsfile</p>
<p><span class="n">6</span>Quand le pipeline casse</p>
<p class="tp-part">Synthèse</p>
<p><span class="n">7</span>Projet de synthèse : de l'intégration à la livraison</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : .gitlab-ci.yml et Jenkinsfile</p>
<p><span class="n">C</span>Sources</p>
</div>

</section>

# L'atelier : intégration et livraison continues {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer intégration continue, livraison continue et déploiement continu ;
- préparer le dépôt de la bibliothèque ;
- préparer le poste qui jouera les pipelines GitLab.
</div>

<div class="box clair" markdown="1">
En clair

Un **pipeline** est une chaîne d'étapes automatiques, déclenchée par un événement (un `push`, une fusion) : compiler, tester, emballer, livrer. Il tourne sur une machine propre, à partir du seul contenu du dépôt : ce qui ne marche « que sur mon poste » y échoue, et c'est le but.
</div>

## Trois mots

| Terme | Ce que fait le pipeline |
|---|---|
| **Intégration continue** (CI) | à chaque modification : compiler et lancer les tests, pour détecter tout de suite ce qui casse |
| **Livraison continue** (CD) | en plus : produire un livrable prêt à installer (une archive, une image Docker), à chaque modification réussie |
| **Déploiement continu** | en plus : installer automatiquement ce livrable en production |

Ce livre fait l'intégration et la livraison continues. Le déploiement réutiliserait les tomes 6 (Kubernetes) et 8 (Ansible) ; le chapitre 7 en trace le chemin.

## Le dépôt de la bibliothèque

Le dépôt réunit deux projets Maven de la série : `core/`, le cœur Java du tome *Core Java* avec ses 12 tests, et `api/`, l'API REST du tome *Docker et Kubernetes* avec son `Dockerfile`. On le crée comme au tome 0 :

```bash
cd atelier/bibliotheque
git init -q -b main
git config user.name "Awa Koné"
git config user.email "awa@exemple.fr"
git add .
git commit -q -m "La bibliothèque : le cœur Java et son API"
git log --oneline
ls
```

<p class="res">Résultat</p>

```text
3305ed2 La bibliothèque : le cœur Java et son API
Jenkinsfile
README.md
api
core
```

`.gitlab-ci.yml` décrit le pipeline pour GitLab (chapitres 1 à 3), `Jenkinsfile` le décrit pour Jenkins (chapitres 4 à 6). Ils vivent **dans le dépôt**, avec le code : le pipeline est versionné, relu et modifié comme le reste.

## Le poste GitLab

gitlab-ci-local a besoin de Node.js, de Git, de `rsync` (absent de Git Bash) et d'un client Docker. Plutôt que de les installer sous Windows, on les réunit dans un conteneur Linux, comme le poste de contrôle d'Ansible au tome 8 :

```dockerfile
# Le poste qui joue les pipelines GitLab sur le poste de travail, sans serveur GitLab :
# gitlab-ci-local, et ce dont il a besoin (git, rsync, un client Docker).
FROM node:24-bookworm-slim
RUN apt-get update \
 && apt-get install -y --no-install-recommends git rsync ca-certificates \
 && rm -rf /var/lib/apt/lists/* \
 && git config --system --add safe.directory '*'
# le client Docker seul, recopié depuis l'image officielle : les tâches tournent dans le Docker du poste
COPY --from=docker:27-cli /usr/local/bin/docker /usr/local/bin/docker
RUN npm install -g gitlab-ci-local@4.77.1
WORKDIR /depot
ENTRYPOINT ["gitlab-ci-local"]
```

`COPY --from=docker:27-cli` recopie le seul programme `docker` depuis l'image officielle : le poste parle au Docker du poste de travail, il n'en fait pas tourner un second.

```bash
docker build -q -t poste-gitlab poste-gitlab
docker run --rm poste-gitlab --version
```

<p class="res">Résultat</p>

```text
sha256:17fd8a074e011721493140039a8016033e68d8e5bd2e001c5c58a82e30e9471f
4.77.1
```

Le projet définit deux raccourcis, utilisés dans tout le livre :

```bash
# gitlab_local : joue le pipeline GitLab du dépôt atelier/bibliotheque, sans serveur GitLab.
# Les tâches tournent dans le Docker du poste ; --mount-cache garde le cache Maven dans un
# volume Docker ; le dernier --volume donne Docker à la tâche qui construit l'image ;
# 2>&1 réunit messages et erreurs, dans l'ordre où ils arrivent.
gitlab_local() {
    docker run --rm -v "$(pwd -W)/atelier/bibliotheque:/depot" \
        -v /var/run/docker.sock:/var/run/docker.sock \
        poste-gitlab --mount-cache --volume /var/run/docker.sock:/var/run/docker.sock "$@" 2>&1
}

# jenkins_cli : la ligne de commande officielle de Jenkins, avec l'adresse et le compte.
jenkins_cli() {
    java -jar jenkins-cli.jar -s http://localhost:8090/ -auth admin:bibliotheque "$@"
}
```

<div class="box tp" markdown="1">
TP guidé 0 — Préparer l'atelier

1. Dans `code/bibliotheque-ci`, recopiez `depot` dans `atelier/bibliotheque`, puis créez le dépôt Git et le premier commit.
2. Construisez le poste GitLab et vérifiez la version de gitlab-ci-local.
3. Chargez les raccourcis : `source outils.sh`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre livraison continue et déploiement continu ?
2. ★ Pourquoi le fichier du pipeline est-il rangé dans le dépôt, avec le code ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Votre pipeline à la main

Écrivez, dans l'ordre, les commandes que vous tapez pour vérifier qu'une modification de la bibliothèque ne casse rien et produit une image. C'est votre premier pipeline ; comparez-le à celui du chapitre 1.
</div>

<div class="box retenir" markdown="1">
À retenir

- CI : compiler et tester à chaque modification ; livraison continue : produire un livrable ; déploiement continu : l'installer.
- Le pipeline est un fichier du dépôt : `.gitlab-ci.yml`, `Jenkinsfile`.
- gitlab-ci-local joue un `.gitlab-ci.yml` sans serveur GitLab, dans Docker.
</div>

# Le premier pipeline GitLab {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire un fichier `.gitlab-ci.yml` : étapes, tâches, image, script ;
- lister les tâches d'un pipeline ;
- exécuter une seule tâche.
</div>

<div class="box clair" markdown="1">
En clair

Un pipeline GitLab se compose d'**étapes** (*stages*), jouées l'une après l'autre ; chaque étape contient des **tâches** (*jobs*), qui s'exécutent chacune dans un conteneur neuf, à partir d'une image Docker. Une tâche est une liste de commandes, son `script`.
</div>

## Le fichier

```yaml
# Le pipeline de la bibliothèque pour GitLab CI : quatre étapes, dans l'ordre.
stages: [construire, tester, emballer, image]

# Pour toutes les tâches, sauf indication contraire : Maven et Java 17.
default:
  image: maven:3.9-eclipse-temurin-17
  cache:                                   # le dépôt Maven, gardé d'une tâche à l'autre
    key: maven
    paths: [.m2/repository]

variables:
  MAVEN_OPTS: "-Dmaven.repo.local=$CI_PROJECT_DIR/.m2/repository"

compiler:
  stage: construire
  script:
    - mvn -B -q -f core/pom.xml compile

tester:
  stage: tester
  script:
    - mvn -B -f core/pom.xml test
  artifacts:
    when: always                           # le rapport, même si un test échoue
    reports:
      junit: core/target/surefire-reports/TEST-*.xml

emballer:
  stage: emballer
  script:
    - mvn -B -q -f api/pom.xml package
  artifacts:
    paths: [api/target/quarkus-app/]       # transmis à l'étape suivante

construire-image:                          # pas « image » : c'est un mot réservé de GitLab CI
  stage: image
  image: docker:27-cli                     # un client Docker, sans Maven
  cache: []                                # pas besoin du dépôt Maven ici
  script:
    - docker build -q -t bibliotheque-api:$CI_COMMIT_SHORT_SHA api
```

| Mot-clé | Rôle |
|---|---|
| `stages` | les étapes, dans l'ordre |
| `default` | les réglages communs à toutes les tâches |
| `image` | l'image Docker où tourne la tâche : ici Maven avec Java 17 |
| `variables` | des variables d'environnement ; `$CI_PROJECT_DIR` est fournie par GitLab |
| une clé de premier niveau (`compiler`, `tester`…) | une tâche, avec son `stage` et son `script` |
| `cache`, `artifacts` | chapitre 3 |

`-B` met Maven en mode non interactif (*batch*), adapté à une machine sans écran ; `-q` le rend discret ; `-f core/pom.xml` désigne le projet à construire.

```bash
gitlab_local --list
```

<p class="res">Résultat</p>

```text
Unable to retrieve default remote branch, falling back to `main`. The default remote branch can be set via `git remote set-head origin <default_branch>`
  Command failed with exit code 128: git symbolic-ref --short refs/remotes/origin/HEAD

fatal: ref refs/remotes/origin/HEAD is not a symbolic ref
Using fallback git remote data
  Command failed with exit code 2: git remote get-url origin

error: No such remote 'origin'
parsing and downloads finished in 248 ms.
json schema validated in 702 ms
name              description  stage       when        allow_failure  environment  needs
compiler                       construire  on_success  false                     
tester                         tester      on_success  false                     
emballer                       emballer    on_success  false                     
construire-image               image       on_success  false
```

gitlab-ci-local a validé le fichier (contre le schéma officiel de GitLab) et liste les tâches, avec leur étape et leur condition (`when: on_success` : seulement si les étapes précédentes ont réussi). Les premières lignes (`Unable to retrieve default remote branch`, `No such remote 'origin'`) viennent de ce que le dépôt de l'atelier n'a pas de dépôt distant : gitlab-ci-local en tire d'ordinaire le nom du projet et de la branche par défaut, et se rabat ici sur `main`, ce qui convient. Elles reviendront à chaque lancement ; on les filtrera ensuite.

## Une seule tâche

```bash
gitlab_local compiler | grep -vE "still running|Download"
```

<p class="res">Résultat</p>

```text
Unable to retrieve default remote branch, falling back to `main`. The default remote branch can be set via `git remote set-head origin <default_branch>`
  Command failed with exit code 128: git symbolic-ref --short refs/remotes/origin/HEAD

fatal: ref refs/remotes/origin/HEAD is not a symbolic ref
Using fallback git remote data
  Command failed with exit code 2: git remote get-url origin

error: No such remote 'origin'
parsing and downloads finished in 123 ms.
json schema validated in 608 ms
compiler starting maven:3.9-eclipse-temurin-17 (construire)
compiler copied to docker volumes in 4.1 s
compiler mounting cache for path .m2/repository
compiler $ mvn -B -q -f core/pom.xml compile
compiler finished in 13 s

 PASS  compiler
```

La tâche démarre dans un conteneur de l'image `maven:3.9-eclipse-temurin-17`, reçoit une copie du dépôt, et exécute son script : chaque commande est affichée précédée de `$`. Le cache Maven est monté (`mounting cache`) : les bibliothèques téléchargées lors d'un lancement précédent sont déjà là.

<div class="box piege" markdown="1">
Piège : une tâche nommée `image`

Au premier essai de ce livre, la tâche qui construit l'image s'appelait `image`, et gitlab-ci-local plantait (`Cannot read properties of undefined`). `image`, comme `stages`, `variables`, `default`, `include` ou `workflow`, est un **mot réservé** au premier niveau du fichier : GitLab y lit un réglage, pas une tâche. Le vrai GitLab aurait lui aussi refusé ce fichier. D'où le nom `construire-image`.
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Lire et lancer

1. Lisez `.gitlab-ci.yml`, puis listez ses tâches avec `gitlab_local --list`.
2. Lancez la seule tâche `compiler`.
3. Ajoutez une faute de frappe dans une classe de `core`, validez (`git commit -am`), relancez `compiler` : que voyez-vous ? Annulez avec `git revert`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre une étape et une tâche ?
2. ★★ Pourquoi chaque tâche part-elle d'un conteneur neuf ? Qu'est-ce que cela garantit ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Une tâche de vérification

Ajoutez à l'étape `construire` une tâche `verifier-format` qui échoue si un fichier `.java` du dépôt contient une tabulation (indice : `grep -rP '\t' --include=*.java core api` renvoie 0 s'il en trouve). Elle peut tourner dans une petite image comme `alpine`.
</div>

<div class="box retenir" markdown="1">
À retenir

- `stages` (ordre) ; une tâche = `stage` + `image` + `script`.
- Chaque tâche tourne dans un conteneur neuf, à partir du dépôt.
- `default` pour les réglages communs ; pas de tâche nommée d'après un mot réservé.
</div>

# Les tests, et un pipeline qui échoue {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lancer les tests dans le pipeline et publier leur rapport ;
- voir le pipeline échouer sur un test cassé ;
- réparer, et voir le pipeline repasser.
</div>

<div class="box clair" markdown="1">
En clair

La valeur d'un pipeline, c'est le moment où il **échoue** : une modification a cassé une règle, et le pipeline le dit avant que quiconque ne livre le code. Pour cela, il lui faut des tests, et un rapport lisible de ceux qui ont échoué.
</div>

## Les tests

```bash
gitlab_local tester | grep -E "Tests run:|BUILD|PASS|FAIL|finished in"
```

<p class="res">Résultat</p>

```text
parsing and downloads finished in 115 ms.
tester > [INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.224 s -- in bibliotheque.service.ServiceEmpruntTest
tester > [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.072 s -- in bibliotheque.outils.CalendrierTest
tester > [INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
tester > [INFO] BUILD SUCCESS
tester finished in 15 s
 PASS  tester
```

Les 12 tests du tome *Core Java* passent. `artifacts: reports: junit` (chapitre 1) dit à GitLab où trouver les rapports de Maven (`TEST-*.xml`) : sur le site, ils s'affichent dans la page du pipeline, test par test ; `when: always` les publie même quand des tests échouent, justement quand on en a besoin.

## Casser une règle

Quelqu'un décide qu'un membre peut emprunter quatre livres au lieu de trois, et change la constante, sans toucher aux tests :

```bash
cd atelier/bibliotheque
sed -i 's/MAX_EMPRUNTS = 3/MAX_EMPRUNTS = 4/' core/src/main/java/bibliotheque/service/ServiceEmprunt.java
git commit -q -am "Emprunts : quatre au lieu de trois"
cd ../..
gitlab_local tester | grep -E "Tests run:|FAILURE|unMembre|BUILD|PASS|FAIL"
```

<p class="res">Résultat</p>

```text
tester > [ERROR] Tests run: 8, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 0.171 s <<< FAILURE! -- in bibliotheque.service.ServiceEmpruntTest
tester > [ERROR] bibliotheque.service.ServiceEmpruntTest.unMembreNePeutAvoirPlusDeTroisEmprunts -- Time elapsed: 0.013 s <<< FAILURE!
tester > 	at bibliotheque.service.ServiceEmpruntTest.unMembreNePeutAvoirPlusDeTroisEmprunts(ServiceEmpruntTest.java:58)
tester > [INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in bibliotheque.outils.CalendrierTest
tester > [ERROR]   ServiceEmpruntTest.unMembreNePeutAvoirPlusDeTroisEmprunts:58 Expected bibliotheque.service.EmpruntImpossibleException to be thrown, but nothing was thrown.
tester > [ERROR] Tests run: 12, Failures: 1, Errors: 0, Skipped: 0
tester > [INFO] BUILD FAILURE
tester finished in 13 s  FAIL 1 
 FAIL  tester
```

Le test `unMembreNePeutAvoirPlusDeTroisEmprunts` échoue : le quatrième emprunt, qui devait être refusé, a été accepté. Maven s'arrête (`BUILD FAILURE`), la tâche échoue (`FAIL tester`), et gitlab-ci-local rend un code de sortie non nul, comme un *runner* GitLab. Sur GitLab, le pipeline serait rouge, et l'auteur du commit prévenu.

## Réparer

```bash
cd atelier/bibliotheque
git revert --no-edit HEAD
git log --oneline
cd ../..
gitlab_local tester | grep -E "Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$|BUILD|PASS|FAIL"
```

<p class="res">Résultat</p>

```text
[main 9e009b2] Revert "Emprunts : quatre au lieu de trois"
 Date: Sun Dec 6 13:35:22 2026 +0000
 1 file changed, 1 insertion(+), 1 deletion(-)
9e009b2 Revert "Emprunts : quatre au lieu de trois"
3c9a195 Emprunts : quatre au lieu de trois
3305ed2 La bibliothèque : le cœur Java et son API
tester > [INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
tester > [INFO] BUILD SUCCESS
 PASS  tester
```

`git revert` (tome 0, chapitre 2) annule le commit fautif par un nouveau commit ; le pipeline repasse.

<div class="box piege" markdown="1">
Piège : gitlab-ci-local ne voit que les fichiers suivis par Git

gitlab-ci-local copie dans la tâche les fichiers **suivis par Git**, comme GitLab le ferait d'un dépôt poussé. Une modification que vous n'avez pas validée (ou un nouveau fichier que vous n'avez pas ajouté avec `git add`) n'est pas dans le pipeline. C'est pourquoi chaque modification du livre passe par `git commit`.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Casser et réparer

1. Lancez la tâche `tester`.
2. Passez `MAX_EMPRUNTS` à 4, validez, relancez : lisez le nom du test en échec et son message.
3. Annulez avec `git revert --no-edit HEAD`, relancez.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ À quoi sert `when: always` sur les artefacts de la tâche `tester` ?
2. ★★ La règle a changé pour de bon : la bibliothèque autorise désormais quatre emprunts. Que faut-il modifier, en plus de la constante, pour que le pipeline repasse ?
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Un test de plus

Ajoutez à `ServiceEmpruntTest` un test qui vérifie le message de l'exception (« limite de 3 emprunts atteinte »), validez, et lancez la tâche `tester` : combien de tests passent maintenant ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Un pipeline vaut par ses tests : il doit échouer quand une règle est cassée.
- `artifacts: reports: junit` + `when: always` : le rapport des tests, même en cas d'échec.
- Réparer = un nouveau commit (`git revert` ou une correction), et le pipeline repasse.
</div>

# Artefacts, cache et image Docker {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- transmettre un fichier d'une tâche à l'autre avec les **artefacts** ;
- accélérer le pipeline avec le **cache** ;
- construire l'image Docker de l'API dans le pipeline.
</div>

<div class="box clair" markdown="1">
En clair

Chaque tâche part d'un conteneur neuf : ce qu'une tâche produit disparaît avec elle, sauf si on le déclare. Les **artefacts** sont des fichiers produits par une tâche et transmis aux suivantes (et téléchargeables) ; le **cache** garde d'un pipeline à l'autre ce qui coûte cher à refaire, comme les bibliothèques téléchargées par Maven.
</div>

## Tout le pipeline

```bash
gitlab_local | grep -E "starting|\$ |sha256|finished in|PASS|FAIL|pipeline finished"
```

<p class="res">Résultat</p>

```text
parsing and downloads finished in 117 ms.
compiler         starting maven:3.9-eclipse-temurin-17 (construire)
compiler         finished in 10 s
tester           starting maven:3.9-eclipse-temurin-17 (tester)
tester           finished in 13 s
emballer         starting maven:3.9-eclipse-temurin-17 (emballer)
emballer         finished in 30 s
construire-image starting docker:27-cli (image)
construire-image > sha256:1351d498832ff90af937477d1a2a1f7af3fe917c6510f306b8e7d94e987c38e4
construire-image finished in 24 s
pipeline finished in 1.69 min
 PASS  compiler        
 PASS  tester          
 PASS  emballer        
 PASS  construire-image
```

Les quatre tâches s'enchaînent, étape par étape. La tâche `emballer` produit `api/target/quarkus-app/`, déclaré comme artefact : la tâche `construire-image`, qui tourne dans une autre image (`docker:27-cli`, sans Maven ni Java), le reçoit, et le `Dockerfile` du tome 6 n'a plus qu'à le copier. `$CI_COMMIT_SHORT_SHA`, l'identifiant court du commit (8 caractères, là où `git log --oneline` en affiche 7), sert d'étiquette à l'image : chaque image dit de quel commit elle vient. Les étiquettes `1.0` et `1.1` sont celles du tome 6.

```bash
docker image ls bibliotheque-api --format 'table {{.Repository}}\t{{.Tag}}\t{{.Size}}'
```

<p class="res">Résultat</p>

```text
REPOSITORY         TAG        SIZE
bibliotheque-api   9e009b2b   624MB
bibliotheque-api   1.0        624MB
bibliotheque-api   1.1        624MB
```

## Le cache Maven

Sans cache, chaque tâche Maven retéléchargerait des centaines de bibliothèques. `cache: key: maven` les garde, dans `.m2/repository` (d'où la variable `MAVEN_OPTS`). La tâche `construire-image` n'utilise pas Maven : `cache: []` lui évite de recevoir ce cache pour rien.

<div class="box piege" markdown="1">
Piège : un cache qui coûte plus cher qu'il ne rapporte

Au premier essai de ce chapitre, le pipeline complet a duré **21 minutes** : gitlab-ci-local recopiait le cache (4 720 fichiers) entre Windows et chaque tâche, à travers le dossier partagé, y compris dans la tâche Docker qui n'en avait pas besoin. Avec l'option `--mount-cache`, qui garde le cache dans un volume Docker au lieu de le recopier, et `cache: []` sur la tâche Docker, il est descendu sous les **5 minutes**. Un cache se mesure : s'il prend plus de temps à transférer qu'à reconstruire, il est mal réglé.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Le pipeline complet

1. Lancez tout le pipeline : `gitlab_local`.
2. Retrouvez l'image produite avec `docker image ls bibliotheque-api`, et comparez son étiquette à `git log --oneline -1`.
3. Relancez le pipeline sans rien changer : la seconde exécution est-elle plus rapide ? Pourquoi ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre un artefact et un cache ?
2. ★★ Pourquoi étiqueter l'image avec l'identifiant du commit plutôt qu'avec `latest` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★★ — Ne construire l'image que sur `main`

Une image par branche de fonctionnalité encombrerait le registre. Avec `rules`, faites en sorte que `construire-image` ne tourne que sur la branche `main` (`if: $CI_COMMIT_BRANCH == "main"`). Vérifiez sur une autre branche avec `gitlab_local --list`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Artefacts : des fichiers transmis aux tâches suivantes ; cache : des fichiers gardés d'un pipeline à l'autre.
- Une tâche Docker reçoit le livrable par les artefacts, et étiquette l'image par le commit.
- Un cache se mesure ; `cache: []` pour une tâche qui n'en a pas besoin.
</div>

# Jenkins, installé et configuré en code {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'est Jenkins, et comment il se compare à GitLab CI ;
- construire une image Jenkins avec ses extensions ;
- le configurer entièrement par fichier, sans assistant d'installation ;
- le piloter en ligne de commande.
</div>

<div class="box clair" markdown="1">
En clair

**Jenkins** est le serveur d'intégration continue historique, libre, installé chez soi. Contrairement à GitLab, il n'héberge pas le code : il va le chercher dans un dépôt Git. Tout s'y ajoute par **extensions** (*plugins*). D'ordinaire, on l'installe en cliquant dans un assistant ; ici, comme pour l'infrastructure du tome 8, on le décrit en code, pour pouvoir le recréer à l'identique.
</div>

## L'image

```dockerfile
# Le Jenkins de la bibliothèque : l'image officielle (Java 17), plus Maven et un client Docker,
# ses extensions, et sa configuration décrite en code (aucun clic d'installation).
FROM jenkins/jenkins:lts-jdk17
USER root
RUN apt-get update \
 && apt-get install -y --no-install-recommends maven \
 && rm -rf /var/lib/apt/lists/*
# le dépôt monté appartient à un autre utilisateur : Git le refuserait (« dubious ownership »)
RUN git config --system --add safe.directory /depot/.git
COPY --from=docker:27-cli /usr/local/bin/docker /usr/local/bin/docker
COPY --from=docker:27-cli /usr/local/libexec/docker/cli-plugins/docker-buildx /usr/local/libexec/docker/cli-plugins/docker-buildx
COPY casc.yaml /etc/jenkins/casc.yaml
USER jenkins
COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt
# pas d'assistant d'installation ; la configuration vient de casc.yaml ;
# le dépôt est un dossier local (file:///depot), ce que l'extension Git refuse par défaut
ENV CASC_JENKINS_CONFIG=/etc/jenkins/casc.yaml \
    JAVA_OPTS="-Djenkins.install.runSetupWizard=false -Dhudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true"
```

On part de l'image officielle (`lts-jdk17` : la version à support long, avec Java 17), on ajoute Maven et le client Docker, puis les extensions :

```text
workflow-aggregator
git
junit
configuration-as-code
job-dsl
```

`workflow-aggregator` apporte les pipelines, `git` la lecture des dépôts, `junit` les rapports de tests, `configuration-as-code` et `job-dsl` la configuration par fichier.

## La configuration en code

```yaml
# La configuration de Jenkins, en code (extension « Configuration as Code »).
jenkins:
  systemMessage: "Jenkins de la bibliothèque"
  numExecutors: 2
  securityRealm:
    local:
      allowsSignup: false
      users:
        - id: admin
          password: "${MOT_DE_PASSE_ADMIN}"     # variable d'environnement du conteneur
  authorizationStrategy:
    loggedInUsersCanDoAnything:
      allowAnonymousRead: false

# La tâche de pipeline, créée au démarrage (extension « Job DSL ») :
# elle lit le Jenkinsfile du dépôt.
jobs:
  - script: >
      pipelineJob('bibliotheque') {
        definition {
          cpsScm {
            scm {
              git {
                remote { url('file:///depot') }
                branch('*/main')
              }
            }
            scriptPath('Jenkinsfile')
          }
        }
      }

# L'adresse de Jenkins : exigée, entre autres, par sa ligne de commande (jenkins-cli.jar).
unclassified:
  location:
    url: "http://localhost:8090/"
```

L'extension *Configuration as Code* lit ce fichier au démarrage : un compte `admin`, dont le mot de passe vient d'une variable d'environnement, aucun accès anonyme, et l'adresse de Jenkins. La section `jobs` crée, avec *Job DSL*, la tâche `bibliotheque` : un pipeline qui lit le `Jenkinsfile` de la branche `main` du dépôt.

## Lancer Jenkins

```bash
docker build -q -t bibliotheque-jenkins jenkins
```

<p class="res">Résultat</p>

```text
sha256:3eb59d1da42059a5e16a756683af4cde83d1457a2d9759c6da7b2a3ef6f2b1b2
```

```bash
docker run -d --name bibliotheque-jenkins -p 8090:8080 \
  -e MOT_DE_PASSE_ADMIN=bibliotheque \
  -v bibliotheque-jenkins:/var/jenkins_home \
  -v "$(pwd -W)/atelier/bibliotheque:/depot:ro" \
  -v /var/run/docker.sock:/var/run/docker.sock --group-add 0 \
  bibliotheque-jenkins
```

<p class="res">Résultat</p>

```text
efa01ee4976da13b14f056fc842841ffdf0c83293583371c9040c8fbc3d77d46
```

| Option | Rôle |
|---|---|
| `-v bibliotheque-jenkins:/var/jenkins_home` | tout l'état de Jenkins (tâches, historique, cache Maven) dans un volume |
| `-v …/atelier/bibliotheque:/depot:ro` | le dépôt de l'atelier, en lecture seule : Jenkins le lit à l'adresse `file:///depot` |
| `-v /var/run/docker.sock:…` et `--group-add 0` | le Docker du poste, pour l'étape qui construit l'image |

## La ligne de commande de Jenkins

Jenkins fournit sa propre ligne de commande, `jenkins-cli.jar`, téléchargeable sur le serveur lui-même :

```bash
curl -s -o jenkins-cli.jar http://localhost:8090/jnlpJars/jenkins-cli.jar
jenkins_cli who-am-i
jenkins_cli list-jobs
```

<p class="res">Résultat</p>

```text
Authenticated as: admin
Authorities:
  authenticated
bibliotheque
```

`who-am-i` confirme que le compte de `casc.yaml` fonctionne ; `list-jobs` montre la tâche créée par *Job DSL*. Tout ce qui se fait dans l'interface web (`http://localhost:8090`) se fait aussi ainsi.

<div class="box piege" markdown="1">
Piège : quatre refus avant le premier pipeline réussi

En préparant ce chapitre, Jenkins a refusé de travailler quatre fois, et chaque refus est une protection utile :

- `Jenkins URL is not configured` : la ligne de commande exige l'adresse de Jenkins, d'où `unclassified: location: url` dans `casc.yaml` ;
- `detected dubious ownership in repository at '/depot/.git'` : Git refuse un dépôt qui appartient à un autre utilisateur, d'où `safe.directory` dans le `Dockerfile` ;
- `permission denied … docker.sock` : l'utilisateur `jenkins` n'avait pas le droit d'utiliser Docker, d'où `--group-add 0` ;
- `Could not create local repository at /var/jenkins_home/.m2` : un volume monté sur le seul dossier `.m2` appartenait à `root` ; monté sur tout `/var/jenkins_home`, il reprend les droits de l'image.

Donner Docker à Jenkins revient à lui donner les pleins pouvoirs sur la machine : acceptable pour l'atelier, à remplacer en entreprise par des agents dédiés ou des outils de construction d'images sans démon (Kaniko, Buildah).
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Votre Jenkins

1. Construisez l'image et lancez Jenkins, puis ouvrez `http://localhost:8090` et connectez-vous en `admin`.
2. Téléchargez `jenkins-cli.jar` et lancez `who-am-i` et `list-jobs`.
3. Arrêtez et supprimez le conteneur, puis relancez-le avec la même commande : la tâche et son historique sont-ils toujours là ? Pourquoi ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence d'organisation entre Jenkins et GitLab CI ?
2. ★★ Pourquoi décrire Jenkins dans `casc.yaml` plutôt que le configurer dans son interface web ?
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Un second utilisateur

Ajoutez à `casc.yaml` un compte `koffi`, reconstruisez l'image, relancez Jenkins, et vérifiez avec `java -jar jenkins-cli.jar … -auth koffi:… who-am-i`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Jenkins : un serveur qui va chercher le code, des extensions pour tout.
- Image + `plugins.txt` + `casc.yaml` : un Jenkins reproductible, sans clic.
- `jenkins-cli.jar` pour piloter Jenkins en ligne de commande.
</div>

# Le Jenkinsfile {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un pipeline Jenkins déclaratif ;
- publier les rapports de tests et archiver le livrable ;
- lancer le pipeline et lire son journal.
</div>

<div class="box clair" markdown="1">
En clair

Le **Jenkinsfile** est le `.gitlab-ci.yml` de Jenkins : le pipeline, rangé dans le dépôt. On l'écrit dans la syntaxe **déclarative** de Jenkins, un langage proche de Groovy : un bloc `pipeline`, des `stages`, et dans chaque `stage`, des `steps`.
</div>

## Le fichier

```groovy
// Le pipeline de la bibliothèque pour Jenkins : les mêmes étapes que .gitlab-ci.yml.
pipeline {
    agent any

    stages {
        stage('Construire') {
            steps {
                sh 'mvn -B -q -f core/pom.xml compile'
            }
        }
        stage('Tester') {
            steps {
                sh 'mvn -B -f core/pom.xml test'
            }
            post {
                always {
                    junit 'core/target/surefire-reports/TEST-*.xml'   // le rapport, même en cas d'échec
                }
            }
        }
        stage('Emballer') {
            steps {
                sh 'mvn -B -q -f api/pom.xml package'
                archiveArtifacts artifacts: 'api/target/quarkus-app/quarkus-run.jar'
            }
        }
        stage('Image') {
            steps {
                sh "docker build -q -t bibliotheque-api:jenkins-${env.BUILD_NUMBER} api"
            }
        }
    }

    post {
        success { echo 'La bibliothèque est construite, testée et emballée.' }
        failure { echo 'Échec : lire le journal de l\'étape en rouge.' }
    }
}
```

| Élément | Rôle |
|---|---|
| `agent any` | n'importe quelle machine de Jenkins exécute le pipeline (ici, Jenkins lui-même) |
| `stage('…')` + `steps` | une étape et ses commandes ; `sh` lance une commande |
| `post { always { … } }` | à faire après l'étape, quel que soit son résultat |
| `junit` | enregistre les rapports de tests |
| `archiveArtifacts` | garde un fichier produit, téléchargeable depuis la page du build |
| `post` au niveau du pipeline | à faire à la fin : `success`, `failure`… |

Les étapes sont les mêmes que dans `.gitlab-ci.yml`. Une différence de fond : dans Jenkins, toutes les étapes tournent dans le **même espace de travail**, sans artefacts à déclarer entre elles. Le livrable de l'étape « Emballer » est déjà là pour l'étape « Image ».

## Lancer le pipeline

```bash
jenkins_cli build bibliotheque -s -v \
  | grep -E "^\[Pipeline\] \{ \(|^\+ |Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$|Recording|Archiving|sha256|construite|Finished|Completed"
```

<p class="res">Résultat</p>

```text
[Pipeline] { (Declarative: Checkout SCM)
[Pipeline] { (Construire)
+ mvn -B -q -f core/pom.xml compile
[Pipeline] { (Tester)
+ mvn -B -f core/pom.xml test
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] Finished at: 2026-12-06T13:39:11Z
Recording test results
[Pipeline] { (Emballer)
+ mvn -B -q -f api/pom.xml package
Archiving artifacts
[Pipeline] { (Image)
+ docker build -q -t bibliotheque-api:jenkins-1 api
sha256:4a6ca7e908fc3b5804477c012e97bc824d74f8dd2c756f5937dd7197512e7080
[Pipeline] { (Declarative: Post Actions)
La bibliothèque est construite, testée et emballée.
Finished: SUCCESS
Completed bibliotheque #1 : SUCCESS
```

`build bibliotheque -s -v` : lancer la tâche, attendre sa fin (`-s`) et afficher son journal (`-v`). La première étape, *Declarative: Checkout SCM*, est ajoutée par Jenkins : il récupère le dépôt avant tout. On n'en garde ici que les lignes utiles : l'entrée dans chaque étape (`{ (Construire)`), les commandes (`+ mvn…`), le résumé des tests, l'enregistrement du rapport, l'archivage, l'image, et le verdict. Dans l'interface web, la page du build montre les mêmes étapes, colorées, et l'onglet des tests liste les 12 tests un par un.

<div class="box piege" markdown="1">
Piège : `sh` avec des guillemets doubles

`sh 'mvn …'` avec des guillemets simples transmet le texte tel quel au shell. Avec des guillemets doubles (`sh "docker build … ${env.BUILD_NUMBER}"`), Jenkins remplace d'abord `${…}` par sa propre valeur : c'est voulu pour `env.BUILD_NUMBER`, mais une variable de shell comme `$HOME` serait alors remplacée par Jenkins, ou refusée. Simples pour le shell, doubles pour les variables de Jenkins.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Le premier build

1. Lancez `jenkins_cli build bibliotheque -s -v` (sans filtre) et lisez tout le journal.
2. Ouvrez la page du build dans l'interface web : retrouvez les étapes, le rapport des 12 tests et le fichier archivé.
3. Ajoutez une étape `stage('Bonjour') { steps { echo 'Bonjour de la bibliothèque' } }`, validez dans l'atelier, relancez.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que fait le bloc `post { always { junit … } }` de l'étape « Tester » ?
2. ★★ Pourquoi le Jenkinsfile n'a-t-il pas besoin d'`artifacts` entre « Emballer » et « Image », alors que `.gitlab-ci.yml` en a besoin ?
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★ — Des étapes en parallèle

Les tests du `core` et l'emballage de l'`api` sont indépendants. Avec un bloc `parallel { stage('Tester') { … } stage('Emballer') { … } }`, faites-les tourner en même temps, et comparez la durée totale.
</div>

<div class="box retenir" markdown="1">
À retenir

- `pipeline { agent … stages { stage { steps { … } } } post { … } }`.
- `sh`, `junit`, `archiveArtifacts`, `echo` ; `post { always | success | failure }`.
- Un seul espace de travail pour toutes les étapes d'un build Jenkins.
</div>

# Quand le pipeline casse {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- voir un build Jenkins échouer sur un test ;
- comprendre ce qui est sauté, et ce qui s'exécute quand même ;
- réparer.
</div>

<div class="box clair" markdown="1">
En clair

Un pipeline rouge n'est pas un incident : c'est un renseignement. Il dit quelle étape a échoué, quel test, avec quel message, et il empêche le reste (l'image, la livraison) de partir avec un défaut.
</div>

## Le même défaut qu'au chapitre 2

```bash
cd atelier/bibliotheque
sed -i 's/MAX_EMPRUNTS = 3/MAX_EMPRUNTS = 4/' core/src/main/java/bibliotheque/service/ServiceEmprunt.java
git commit -q -am "Emprunts : quatre au lieu de trois"
cd ../..
jenkins_cli build bibliotheque -s -v \
  | grep -E "^\[Pipeline\] \{ \(|Tests run:.*Fail|skipped|Échec|Finished|Completed"
```

<p class="res">Résultat</p>

```text
[Pipeline] { (Declarative: Checkout SCM)
[Pipeline] { (Construire)
[Pipeline] { (Tester)
[ERROR] Tests run: 8, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 0.317 s <<< FAILURE! -- in bibliotheque.service.ServiceEmpruntTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in bibliotheque.outils.CalendrierTest
[ERROR] Tests run: 12, Failures: 1, Errors: 0, Skipped: 0
[INFO] Finished at: 2026-12-06T13:43:37Z
[Pipeline] { (Emballer)
Stage "Emballer" skipped due to earlier failure(s)
[Pipeline] { (Image)
Stage "Image" skipped due to earlier failure(s)
[Pipeline] { (Declarative: Post Actions)
Échec : lire le journal de l'étape en rouge.
Finished: FAILURE
Completed bibliotheque #2 : FAILURE
```

L'étape « Tester » échoue : 1 test en échec sur 12. Le bloc `post { always }` a tout de même enregistré le rapport ; Jenkins marque alors le build en échec. Les étapes « Emballer » et « Image » sont **sautées** (*skipped due to earlier failure(s)*) : aucune image n'est construite à partir d'un code qui ne passe pas ses tests. Le bloc `post { failure }` du pipeline affiche son message.

## Réparer

```bash
cd atelier/bibliotheque
git revert --no-edit HEAD > /dev/null
cd ../..
jenkins_cli build bibliotheque -s -v | grep -E "Finished|Completed"
```

<p class="res">Résultat</p>

```text
[INFO] Finished at: 2026-12-06T13:44:01Z
Finished: SUCCESS
Completed bibliotheque #3 : SUCCESS
```

Le commit d'annulation (tome 0) suffit : le build suivant est vert.

<div class="box piege" markdown="1">
Piège : désactiver le test qui gêne

Face à un pipeline rouge, la tentation est de sauter le test qui échoue (`-DskipTests`, `@Disabled`). Le pipeline repasse au vert, et ne protège plus rien : la règle des trois emprunts peut être cassée sans que personne ne le sache. Si la règle a vraiment changé, on change le test **et** le code, dans le même commit ; sinon, on corrige le code.
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Rouge, puis vert

1. Cassez la règle des trois emprunts, validez, lancez le build, et ouvrez sa page web : retrouvez le test en échec et son message.
2. Réparez avec `git revert`, relancez.
3. Dans l'interface web, regardez l'historique de la tâche : la succession vert, rouge, vert.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi les étapes « Emballer » et « Image » ne s'exécutent-elles pas après l'échec des tests ?
2. ★★ Le rapport de tests est-il enregistré quand un test échoue ? Grâce à quoi ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Prévenir l'équipe

Dans le `post { failure { … } }` du pipeline, ajoutez un message qui donne le numéro du build et son adresse (`env.BUILD_NUMBER`, `env.BUILD_URL`). Quelle extension faudrait-il pour l'envoyer par courriel ou dans une messagerie d'équipe ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Une étape en échec arrête le pipeline ; les suivantes sont sautées.
- `post { always }` s'exécute quand même : le rapport des tests est toujours là.
- Ne jamais réparer un pipeline en désactivant des tests.
</div>

# Projet de synthèse : de l'intégration à la livraison {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comparer GitLab CI et Jenkins sur le même pipeline ;
- voir ce que les deux ont produit ;
- tracer le chemin jusqu'au déploiement continu.
</div>

<div class="box clair" markdown="1">
En clair

Deux outils, un même pipeline, et le même résultat : une image de l'API, construite à partir d'un code testé. Ce qui change, c'est l'organisation autour.
</div>

## Ce que les deux pipelines ont produit

```bash
docker image ls bibliotheque-api --format 'table {{.Repository}}\t{{.Tag}}\t{{.Size}}'
```

<p class="res">Résultat</p>

```text
REPOSITORY         TAG         SIZE
bibliotheque-api   jenkins-3   624MB
bibliotheque-api   jenkins-1   624MB
bibliotheque-api   9e009b2b    624MB
bibliotheque-api   1.0         624MB
bibliotheque-api   1.1         624MB
```

Une image par pipeline réussi : celle de GitLab porte l'identifiant du commit, celles de Jenkins le numéro du build (le build n° 2, en échec, n'en a pas produit) ; `1.0` et `1.1` viennent du tome 6. Les deux étiquettes permettent de remonter au code exact.

## GitLab CI ou Jenkins ?

| | GitLab CI | Jenkins |
|---|---|---|
| Où vit le pipeline | `.gitlab-ci.yml`, dans le dépôt | `Jenkinsfile`, dans le dépôt |
| Où vit l'outil | dans GitLab, avec le code | un serveur à part, à installer et maintenir |
| Isolement des tâches | un conteneur neuf par tâche | un espace de travail commun au build |
| Passage de fichiers | `artifacts` à déclarer | rien à faire dans un même build |
| Extensions | intégrées à GitLab | des milliers d'extensions, à choisir et à tenir à jour |
| Déclenchement | à chaque `push`, d'office | à configurer (webhook, scrutation du dépôt) |

Avec du code déjà sur GitLab, GitLab CI s'impose : rien à installer. Jenkins reste très répandu en entreprise, quand le code est ailleurs, ou quand il faut des intégrations qu'offrent ses extensions.

## Vers le déploiement continu

Il manque trois maillons pour aller jusqu'à la production, et chacun a été vu dans un tome de la série :

1. **Pousser l'image** dans un registre (`docker push`, après `docker login` avec un secret du pipeline) ;
2. **la déployer** : `kubectl set image` sur le Deployment du tome 6, ou le playbook du tome 8 avec la nouvelle version ;
3. **la déclencher** sur `main` seulement, après les tests, avec une approbation manuelle pour la production (`when: manual` dans GitLab, `input` dans Jenkins).

## Nettoyer

```bash
docker rm -f bibliotheque-jenkins
docker volume rm bibliotheque-jenkins
```

<p class="res">Résultat</p>

```text
bibliotheque-jenkins
bibliotheque-jenkins
```

<div class="box piege" markdown="1">
Piège : des secrets dans le pipeline

Un pipeline qui pousse une image ou déploie a besoin de mots de passe et de jetons. Ils ne s'écrivent jamais dans `.gitlab-ci.yml` ni dans le `Jenkinsfile`, qui sont dans le dépôt : on les range dans les **variables protégées et masquées** de GitLab, ou dans les **identifiants** (*credentials*) de Jenkins, et le pipeline les reçoit au moment de l'exécution.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Une modification de bout en bout

1. Relancez Jenkins (chapitre 4).
2. Dans l'atelier, ajoutez un test à `ServiceEmpruntTest`, validez.
3. Lancez les deux pipelines, GitLab puis Jenkins : combien de tests chacun annonce-t-il ? Quelles images voyez-vous ?
4. Nettoyez.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Citez deux différences d'organisation entre GitLab CI et Jenkins.
2. ★★ Quelles étapes ajouter pour passer de la livraison continue au déploiement continu ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — Un registre et un déploiement

Lancez un registre local (`docker run -d -p 5000:5000 registry:2`), ajoutez au pipeline GitLab une tâche qui étiquette l'image `localhost:5000/bibliotheque-api:$CI_COMMIT_SHORT_SHA` et la pousse, puis une tâche manuelle (`when: manual`) qui la déploie dans le Kubernetes du tome 6 avec `kubectl set image`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Le même pipeline s'écrit pour GitLab CI ou pour Jenkins ; les idées sont les mêmes.
- Livraison continue : une image par commit réussi, étiquetée pour retrouver son code.
- Déploiement continu : registre, déploiement, approbation ; secrets hors du dépôt.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés sont des réponses rédigées ; celles marquées « non exécuté » décrivent un comportement qui n'a pas été vérifié pour ce livre. Les résultats vérifiés sont ceux des chapitres.

## Chapitre 0

**Exercice 1** — La livraison continue produit à chaque modification réussie un livrable prêt à installer ; une personne décide de l'installer. Le déploiement continu l'installe automatiquement en production.

**Exercice 2** — Pour qu'il évolue avec le code : une branche qui ajoute un module ajoute aussi son étape ; le pipeline est relu, versionné, et un ancien commit se reconstruit avec le pipeline de son époque.

**Mini-projet 0** — Typiquement : `mvn -f core/pom.xml test`, `mvn -f api/pom.xml package`, `docker build -t bibliotheque-api api`. Ce sont les étapes du chapitre 1, dans le même ordre.

## Chapitre 1

**Exercice 1** — Une étape (*stage*) regroupe des tâches et fixe l'ordre : les étapes se suivent. Une tâche (*job*) est un travail concret, dans son propre conteneur ; les tâches d'une même étape peuvent tourner en parallèle.

**Exercice 2** — Pour que le résultat ne dépende que du dépôt et de l'image : rien ne reste d'une exécution précédente, rien ne vient du poste d'un développeur. Une tâche qui passe ici passera partout.

**Mini-projet 1** — `verifier-format: { stage: construire, image: alpine, cache: [], script: ["! grep -rP '\\t' --include=*.java core api"] }` : le `!` inverse le code de sortie de `grep`, la tâche échoue s'il trouve une tabulation (non exécuté).

## Chapitre 2

**Exercice 1** — À publier le rapport des tests même quand la tâche échoue, c'est-à-dire justement quand on a besoin de savoir quel test a échoué.

**Exercice 2** — Le test `unMembreNePeutAvoirPlusDeTroisEmprunts`, qui décrit l'ancienne règle : il faut le modifier (quatre emprunts acceptés, le cinquième refusé) et le renommer, dans le même commit que la constante.

**Mini-projet 2** — Un test avec `assertThrows`, puis `assertEquals("limite de 3 emprunts atteinte", e.getMessage())` ; le pipeline annonce alors 13 tests (non exécuté).

## Chapitre 3

**Exercice 1** — Un artefact est produit par une tâche et transmis aux tâches suivantes du même pipeline (et gardé pour téléchargement) ; un cache est gardé d'un pipeline à l'autre pour gagner du temps, sans garantie : on doit pouvoir s'en passer.

**Exercice 2** — `latest` change de contenu à chaque build : impossible de savoir quel code contient l'image, ni de revenir à la précédente (le piège du tome 6, chapitre 8). L'identifiant du commit désigne un code précis.

**Mini-projet 3** — Dans `construire-image` : `rules: [ { if: '$CI_COMMIT_BRANCH == "main"' } ]`. Sur une autre branche, `--list` ne montre plus la tâche (non exécuté).

## Chapitre 4

**Exercice 1** — GitLab CI fait partie de GitLab, qui héberge aussi le code : rien à installer, et chaque `push` déclenche le pipeline. Jenkins est un serveur séparé, qui va chercher le code dans un dépôt et s'étend par extensions.

**Exercice 2** — Un Jenkins configuré à la main ne se recrée pas à l'identique : personne ne se souvient de tous les clics. Le fichier se versionne, se relit, et reconstruit le même Jenkins en une commande.

**Mini-projet 4** — Un second élément dans `securityRealm: local: users:` (`id: koffi`, `password: …`) ; après reconstruction de l'image, `who-am-i` répond `Authenticated as: koffi` (non exécuté).

## Chapitre 5

**Exercice 1** — Après l'étape « Tester », qu'elle réussisse ou non, il enregistre les rapports de Maven : Jenkins affiche les résultats test par test et marque le build en échec si un test a échoué.

**Exercice 2** — Toutes les étapes d'un build Jenkins partagent le même espace de travail : ce qu'« Emballer » produit est encore là pour « Image ». Dans GitLab CI, chaque tâche a son propre conteneur, d'où les artefacts.

**Mini-projet 5** — `stage('Vérifier') { parallel { stage('Tester') { … } stage('Emballer') { … } } }` ; la durée totale devient celle de l'étape la plus longue (non exécuté).

## Chapitre 6

**Exercice 1** — Par défaut, un pipeline déclaratif s'arrête à la première étape en échec ; les suivantes sont sautées, pour ne rien livrer qui n'ait passé les tests.

**Exercice 2** — Oui, grâce au bloc `post { always { junit … } }` de l'étape « Tester », exécuté quel que soit le résultat de l'étape.

**Mini-projet 6** — `failure { echo "Build ${env.BUILD_NUMBER} en échec : ${env.BUILD_URL}" }` ; pour l'envoyer, l'extension *Email Extension* (`emailext`) ou celle de la messagerie de l'équipe (non exécuté).

## Chapitre 7

**Exercice 1** — Voir le tableau du chapitre : GitLab CI fait partie de l'outil qui héberge le code, Jenkins est un serveur à part ; GitLab isole chaque tâche dans un conteneur, Jenkins partage un espace de travail par build.

**Exercice 2** — Pousser l'image dans un registre, la déployer (Kubernetes ou Ansible), et le déclencher sur `main` après les tests, avec si besoin une approbation manuelle pour la production.

**Mini-projet 7** — Une tâche `publier` (`docker tag` puis `docker push localhost:5000/…`) et une tâche `deployer` avec `when: manual`, dans une image qui contient `kubectl` et l'accès au cluster ; dans le Deployment, l'image `localhost:5000/bibliotheque-api:…` (non exécuté).

# Aide-mémoire : .gitlab-ci.yml et Jenkinsfile {.annexe .b}

## .gitlab-ci.yml

| Écriture | Sens |
|---|---|
| `stages: [a, b]` | les étapes, dans l'ordre |
| `default: { image: …, cache: … }` | réglages communs |
| `nom: { stage: a, image: …, script: [ … ] }` | une tâche |
| `variables: { NOM: valeur }` | variables d'environnement |
| `artifacts: { paths: [ … ], reports: { junit: … }, when: always }` | fichiers transmis, rapports |
| `cache: { key: …, paths: [ … ] }`, `cache: []` | cache entre pipelines, pas de cache |
| `rules: [ { if: '$CI_COMMIT_BRANCH == "main"' } ]`, `when: manual` | conditions, déclenchement manuel |
| `$CI_PROJECT_DIR`, `$CI_COMMIT_SHORT_SHA`, `$CI_COMMIT_BRANCH` | variables fournies par GitLab |

## gitlab-ci-local

| Commande | Effet |
|---|---|
| `gitlab-ci-local --list` | lister les tâches |
| `gitlab-ci-local tache` | jouer une tâche |
| `gitlab-ci-local` | jouer tout le pipeline |
| `--mount-cache`, `--volume a:b` | cache dans un volume Docker, volume en plus pour les tâches |

## Jenkinsfile (déclaratif)

| Écriture | Sens |
|---|---|
| `pipeline { agent any; stages { … } }` | le pipeline |
| `stage('Nom') { steps { sh '…' } }` | une étape |
| `junit '…/TEST-*.xml'`, `archiveArtifacts artifacts: '…'` | rapports, livrable |
| `post { always { } success { } failure { } }` | après une étape ou le pipeline |
| `when { branch 'main' }`, `input '…'` | condition, approbation manuelle |
| `parallel { stage … stage … }` | étapes en parallèle |
| `env.BUILD_NUMBER`, `env.BUILD_URL` | variables fournies par Jenkins |

## jenkins-cli.jar

| Commande | Effet |
|---|---|
| `who-am-i`, `list-jobs` | identité, tâches |
| `build tache -s -v` | lancer, attendre, afficher le journal |
| `console tache numero` | journal d'un build passé |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris, et toutes les commandes ont été écrites et exécutées pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 3, 7 | Jeroen van Baarsen, *GitLab Cookbook*, Packt Publishing — organisation de GitLab et de son intégration continue (édition ancienne : ce livre suit la syntaxe actuelle de `.gitlab-ci.yml`). |
| 4 à 7 | Alan Berg, *Jenkins Continuous Integration Cookbook*, Packt Publishing — installation, configuration et pipelines de Jenkins (édition ancienne : ce livre suit Jenkins LTS et les pipelines déclaratifs). |
| 1 à 3 | Documentation de GitLab CI/CD (référence de `.gitlab-ci.yml`) — https://docs.gitlab.com/ci/ |
| 1 à 3 | gitlab-ci-local — https://github.com/firecow/gitlab-ci-local |
| 4 à 6 | Documentation de Jenkins (Pipeline, Configuration as Code) — https://www.jenkins.io/doc/ |
| 0 à 7 | Les tomes précédents de la série : *Git et IntelliJ IDEA* (le dépôt, `git revert`), *Core Java* (les tests), *Docker et Kubernetes* (l'API, son image, le déploiement), *Terraform et Ansible* (le déploiement sur serveurs). |
