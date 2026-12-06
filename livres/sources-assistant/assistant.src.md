% Programmer avec Claude Code
<style>
/* propre au hors-série Claude Code : étiquette « Résultat » et sessions */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
/* le code très long se coupe au lieu d'élargir la page, ce qui réduirait tout le livre */
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
</style>
<section class="cover">
  <div class="kicker">Hors-série · TP · exercices · projets</div>
  <div class="t" style="font-size:29pt">Programmer avec un assistant IA<br>Claude Code</div>
  <div class="s">Demander, autoriser, relire, tester, mémoriser,<br>déboguer, automatiser : travailler avec un agent sans perdre la main</div>
  <div class="rule"></div>
  <div class="m">Claude Code 2.1 · Claude Sonnet · Java 17 · Maven · JUnit 5 · Git<br>Projet fil rouge : faire évoluer le cœur de la bibliothèque avec un assistant</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce hors-série complète la série. Le tome *Spring AI* apprenait à mettre un modèle de langage **dans** une application ; celui-ci apprend à s'en servir **pour programmer**. Claude Code est un **agent** : on lui confie une tâche en français, il lit le projet, propose ou fait des modifications, lance des commandes, et rend compte. C'est puissant, et c'est exactement pour cela qu'il faut apprendre à le diriger : formuler une demande, choisir ce qu'on l'autorise à faire, relire ce qu'il a fait, le vérifier par les tests, et lui donner les règles de l'équipe.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Des sessions réelles, qui ne se répètent pas

Toutes les sessions de ce livre ont été réellement exécutées, sur le projet du livre, et chaque bloc **Résultat** est leur sortie. Mais un modèle de langage ne répond jamais deux fois exactement la même chose : chez vous, Claude lira peut-être d'autres fichiers, choisira d'autres noms, posera d'autres questions. C'est normal, et c'est une des leçons du livre : on ne juge pas un assistant sur une réponse, mais sur ce qu'on peut **vérifier** (le diff, les tests, la revue).
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven, Git et Git Bash (tomes *Core Java* et *Git et IntelliJ*), et Claude Code connecté à un compte : un abonnement Claude, ou un compte de la console Anthropic avec du crédit d'API. Les 30 sessions du livre auraient coûté, au prix de l'API, environ 1,75 dollar ; avec un abonnement, elles sont comprises dans ses limites d'usage.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Travailler avec l'assistant</p>
<p><span class="n">0</span>L'atelier : un agent dans le terminal</p>
<p><span class="n">1</span>Demander et comprendre</p>
<p><span class="n">2</span>Les permissions : ce que l'agent a le droit de faire</p>
<p><span class="n">3</span>Modifier du code, et relire le diff</p>
<p><span class="n">4</span>Les tests d'abord</p>
<p class="tp-part">Lui donner le contexte</p>
<p><span class="n">5</span>CLAUDE.md : la mémoire du projet</p>
<p><span class="n">6</span>Sessions et contexte</p>
<p><span class="n">7</span>Déboguer avec l'assistant</p>
<p><span class="n">8</span>Automatiser : scripts, hooks et skills</p>
<p><span class="n">9</span>Projet de synthèse : les amendes de retard</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : Claude Code</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le cœur de la bibliothèque, en Java 17 pur : des livres, des adhérents, des emprunts, et les règles de prêt (21 jours, 3 emprunts au plus, pas d'emprunt en cas de retard), avec 6 tests JUnit. Au fil du livre, on lui fait ajouter la prolongation, les réservations et les amendes de retard, corriger un bogue, et respecter les règles de l'équipe. Le code est dans `code/bibliotheque-claude-code` :

| Dossier | Contenu |
|---|---|
| `projet/` | le projet Maven de départ |
| `ressources/` | ce que le livre ajoute : un test écrit d'avance, des règles d'équipe, des réglages, un hook, un skill |
| `chapitres/`, `sorties/` | les commandes de chaque chapitre, et leurs résultats |
| `executer.py`, `outils.sh`, `transcrire.py` | le banc qui a exécuté les sessions et mis leurs sorties en forme |

</section>

# L'atelier : un agent dans le terminal {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'est un assistant de programmation « agent » ;
- installer et connecter Claude Code ;
- poser une première question sur un projet, et lire le compte rendu d'une session.
</div>

<div class="box clair" markdown="1">
En clair

Un assistant de complétion propose la fin de la ligne que vous tapez. Un **agent** reçoit une tâche entière, et travaille en **tours** : il choisit un **outil** (lire un fichier, chercher, modifier, lancer une commande), regarde le résultat, puis décide de l'étape suivante, jusqu'à pouvoir répondre. Claude Code est l'agent d'Anthropic ; il tourne dans votre terminal, sur vos fichiers, avec les droits que vous lui donnez.
</div>

## Installer et se connecter

Claude Code s'installe avec le programme d'installation officiel (commandes non exécutées pour ce livre, voir la documentation) : sous Windows, dans PowerShell, `irm https://claude.ai/install.ps1 | iex` ; sous macOS, Linux ou WSL, `curl -fsSL https://claude.ai/install.sh | bash`. On le lance ensuite dans le dossier d'un projet, avec `claude` ; la première fois, la commande `/login` ouvre le navigateur pour se connecter à un abonnement Claude ou à un compte de la console Anthropic. Sous Windows, Claude Code s'appuie sur Git Bash pour lancer les commandes.

@@cmd ch00/01-installation@@

## Le projet du livre

Les sessions travaillent sur une copie du projet, dans un dépôt Git à part :

@@cmd ch00/02-projet@@

Le cœur du projet est la méthode `emprunter`, qui vérifie les règles dans l'ordre :

@@frag java projet/src/main/java/fr/exemple/bibliotheque/Bibliotheque.java|    public Emprunt emprunter|    public void rendre@@

## Deux façons de travailler

En **mode interactif** (`claude`), on converse : on tape une demande, Claude travaille, on répond, on corrige ; Échap interrompt, et les commandes qui commencent par `/` règlent la session (`/help` les liste). En **mode non interactif** (`claude -p "demande"`), Claude traite une seule demande et affiche sa réponse : c'est ce que ce livre utilise, pour que chaque session soit rejouable et que son résultat soit imprimé tel quel. Tout ce qui est montré vaut pour les deux modes.

@@cmd ch00/03-premiere-question@@

Le compte rendu se lit ainsi : chaque ligne `→` est une action de Claude (l'outil, puis son argument) ; `✗` signale une action refusée ou en échec ; viennent ensuite la réponse, puis une ligne de bilan : nombre de **tours** (allers-retours avec le modèle), durée, et coût indicatif, calculé au prix de l'API. Ici, Claude a listé les fichiers, tenté une commande composée que les permissions ont bloquée (chapitre 2), s'est rabattu sur l'outil `Read`, puis a répondu.

<div class="box clair" markdown="1">
Ce que fait le banc d'exécution

Pour que les sessions du livre ne dépendent pas de la machine où elles ont tourné, la fonction `claude` d'`outils.sh` ajoute à chaque appel : `--model sonnet` (Claude Sonnet pour tout le livre), `--setting-sources project,local` (seuls les réglages du projet, pas ceux de l'utilisateur), `--strict-mcp-config` (aucun serveur MCP), `--disallowedTools PowerShell` (les commandes passent par Git Bash, comme dans toute la série), et met la session en forme avec `transcrire.py`. Chez vous, `claude -p "..."` suffit.
</div>

<div class="box piege" markdown="1">
Piège : prendre la réponse pour un fait

La réponse est claire, structurée, assurée. Elle est aussi faite d'après **un seul fichier lu**, ce que Claude signale lui-même dans une version de cette session (« Je n'ai lu que `Bibliotheque.java` »). Un assistant écrit toujours avec aplomb ; c'est à vous de savoir sur quoi il s'appuie. Regardez la liste des actions : ce qu'il n'a pas lu, il l'a deviné.
</div>

<div class="box tp" markdown="1">
TP guidé 0 — Votre première session

1. Copiez `projet/` dans un dossier de travail, faites-en un dépôt Git (`git init`, `git add .`, `git commit -m "départ"`).
2. Lancez `claude` dans ce dossier, connectez-vous avec `/login`, puis demandez : « Que fait ce projet ? Réponds en cinq lignes au plus. »
3. Tapez `/help`, puis `/exit`. Recommencez avec `claude -p` et la même question : la réponse est-elle identique ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre un outil de complétion et un agent ?
2. ★ Que signifie une ligne `→ Read` dans un compte rendu ? Et `✗` ?
3. ★★ Pourquoi deux exécutions de la même demande donnent-elles des réponses différentes ? Pourquoi est-ce gênant pour un livre, et comment ce livre s'en accommode-t-il ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Le tour du propriétaire

Faites expliquer par Claude un projet Java d'un tome précédent (par exemple celui du tome *Spring Boot*). Comparez sa description au livre : qu'a-t-il bien compris ? qu'a-t-il deviné sans le lire ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Un agent travaille par tours : il choisit un outil, regarde le résultat, recommence.
- `claude` pour converser ; `claude -p "demande"` pour une demande unique, scriptable.
- Lisez les actions avant la réponse : elles disent sur quoi la réponse s'appuie.
</div>

# Demander et comprendre {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comparer une demande vague et une demande précise ;
- faire expliquer du code en citant les lignes ;
- demander une lecture critique ;
- faire poser les questions avant de faire écrire du code.
</div>

<div class="box clair" markdown="1">
En clair

Claude ne connaît de votre projet que ce qu'il y lit, et de votre intention que ce que vous écrivez. Une demande est une **commande de travail** : le but, le périmètre (quel fichier, quelle méthode), la forme de la réponse, et ce qu'il ne faut **pas** faire. Plus elle est précise, moins il devine.
</div>

## Vague ou précis

@@cmd ch01/01-vague@@

« Explique le code » : Claude a tout lu et tout raconté. C'est juste, mais long, et la seule remarque vraiment utile (le blocage à vie, en fin de réponse) risque de passer inaperçue. Une question précise :

@@cmd ch01/02-precis@@

Trois tours au lieu de sept, une réponse vérifiable : les numéros de ligne permettent de contrôler chaque affirmation en ouvrant le fichier. Et la réponse répond **à la question** : un adhérent qui a trois emprunts et un retard n'apprend pas qu'il est en retard.

## Lire en sceptique

On peut demander à Claude d'**attaquer** le code plutôt que de le décrire :

@@cmd ch01/03-sceptique@@

Le défaut est réel, et voulu par le code (`aUnRetard` regarde aussi les emprunts rendus) : il servira au chapitre 9. « Ne modifie rien » n'est pas une politesse : sans cette consigne, un agent a tendance à passer de l'analyse à la correction.

## Faire poser les questions

Avant une fonctionnalité nouvelle, le plus utile est souvent de faire lister ce qui manque :

@@cmd ch01/04-clarifier@@

Chacune de ces questions est une décision qui vous revient (et à la bibliothèque) ; sans elles, Claude aurait choisi seul. On répondra à certaines dans le test du chapitre 4.

<div class="box piege" markdown="1">
Piège : la demande trop courte

« Ajoute les réservations » produit du code, vite, et ce code tranche toutes les questions ci-dessus à votre place, sans le dire toujours. Pour une tâche qui change une règle métier, demandez d'abord les questions, ou un plan (chapitre 2) ; écrivez ce que vous **ne** voulez **pas** (« sans modifier les tests », « ne modifie rien ») ; et demandez une forme de réponse courte.
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Trois façons de demander

1. Demandez « Que fait rendre ? », puis « Que fait Bibliotheque.rendre si l'adhérent a deux emprunts du même livre ? Cite les lignes. »
2. Comparez le nombre de tours et la longueur des réponses.
3. Vérifiez une affirmation de la seconde réponse en ouvrant le fichier à la ligne citée.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Citez quatre éléments d'une bonne demande.
2. ★ Pourquoi demander des numéros de ligne ?
3. ★★ Récrivez « Explique le code » en une demande précise sur `Emprunt.joursDeRetard`.
4. ★★★ Claude a écrit, au chapitre 1, que le blocage à vie est « probablement pas voulu ». Le code dit le contraire dans sa Javadoc. Qui décide ? Que faites-vous de cette remarque ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — La fiche de règles

Faites écrire par Claude, sans modifier le code, une fiche des règles de prêt destinée à l'accueil de la bibliothèque (en français courant, sans termes Java), puis vérifiez chaque règle dans le code.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une demande : le but, le périmètre, la forme de la réponse, ce qu'il ne faut pas faire.
- Faites citer les lignes : une réponse vérifiable vaut mieux qu'une réponse complète.
- Pour une règle nouvelle : d'abord les questions, ensuite le code.
</div>

# Les permissions : ce que l'agent a le droit de faire {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- savoir ce que Claude peut faire sans demander ;
- autoriser une commande précise ;
- utiliser le mode plan ;
- interdire durablement, dans les réglages du projet.
</div>

<div class="box clair" markdown="1">
En clair

Par défaut, Claude peut **lire** le projet sans demander, mais doit obtenir votre accord pour **modifier** un fichier ou **lancer** une commande qui n'est pas en lecture seule. En mode interactif, il vous pose la question ; avec `-p`, personne ne peut répondre, et l'action est refusée. Vous choisissez à l'avance ce qui est permis.
</div>

## Refusé, puis autorisé

@@cmd ch02/01-refus@@

Claude ne contourne pas le refus : il le dit, et propose deux issues. On autorise **une** commande, et seulement elle :

@@cmd ch02/02-autoriser@@

`--allowedTools "Bash(mvn *)"` permet toute commande qui commence par `mvn`, et rien d'autre. Remarquez que la forme `mvn test 2>&1 | tail -40` est passée : la règle porte sur la commande lancée, et la redirection ne la change pas. Les modifications de fichiers suivent la même logique :

@@cmd ch02/03-ecriture-refusee@@

Le fichier n'a pas changé ; Claude donne le code qu'il aurait écrit.

## Les modes de permission

| Mode (`--permission-mode`) | Effet |
|---|---|
| (par défaut) | lecture libre ; il demande avant d'écrire ou de lancer une commande |
| `acceptEdits` | il modifie les fichiers du projet sans demander ; les commandes restent soumises à accord |
| `plan` | il explore et propose un plan, sans rien modifier |
| `dontAsk` | il ne demande jamais : ce qui n'est pas autorisé est refusé |
| `bypassPermissions` | il fait tout sans rien demander : à réserver à une machine jetable |

En mode interactif, Maj+Tab fait passer d'un mode à l'autre ; `/permissions` affiche et règle les autorisations.

## Le mode plan

@@cmd ch02/04-plan@@

Claude a exploré, écrit un plan dans un fichier, et posé deux questions ; aucun fichier Java n'a changé. En mode interactif, Claude présente ensuite le plan et attend votre accord pour l'exécuter ; avec `-p`, cet outil d'approbation n'existe pas, et Claude le dit. Le réglage `plansDirectory` range les plans dans le projet (dossier `plans/`) plutôt que dans votre dossier personnel.

## Les réglages du projet

Les autorisations se rangent dans `.claude/settings.json`, versionné avec le projet : toute l'équipe a les mêmes. On y interdit aussi : ici, lire `.env` (où l'on met souvent les mots de passe) et pousser avec Git.

@@cmd ch02/05-reglages@@

Le refus vient des réglages, et Claude explique qu'il ne le contournera pas par `cat`. Les règles `deny` l'emportent toujours sur les règles `allow`.

<div class="box piege" markdown="1">
Piège : un dossier « non approuvé »

À la première exécution, Claude Code a ignoré les quatre règles `allow` de ce fichier, en le signalant : le dossier n'avait pas été **approuvé**. Quand on lance `claude` pour la première fois dans un dossier, il demande si l'on fait confiance à son contenu ; tant qu'on n'a pas répondu oui, les réglages qui **élargissent** ses droits (règles `allow`, hooks) ne s'appliquent pas, alors que les interdictions s'appliquent. C'est une protection : un dépôt cloné sur Internet ne doit pas pouvoir s'autoriser tout seul. Lancez donc `claude` une fois, en interactif, dans chaque nouveau projet, et lisez son `.claude/` avant d'accepter.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Le juste nécessaire

1. Dans `.claude/settings.json`, autorisez `mvn -q test` et `git diff`, et interdisez `rm -rf` (`Bash(rm -rf*)`).
2. Lancez `claude`, acceptez la confiance, et demandez de lancer les tests : la commande doit passer sans question.
3. Demandez de supprimer le dossier `target` avec `rm -rf` : que se passe-t-il ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que peut faire Claude sans rien demander ?
2. ★ Quelle différence entre `acceptEdits` et `bypassPermissions` ?
3. ★★ Écrivez la règle qui autorise `git status` et `git log`, et seulement elles.
4. ★★★ Pourquoi les règles `allow` d'un dossier non approuvé sont-elles ignorées, mais pas les règles `deny` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — La politique de l'équipe

Écrivez le `.claude/settings.json` de l'équipe : tests et lecture de Git autorisés ; écriture de `pom.xml`, `git push`, `git reset --hard` et lecture des fichiers `.env*` interdits. Vérifiez chaque règle par une session.
</div>

<div class="box retenir" markdown="1">
À retenir

- Lecture libre ; écriture et commandes soumises à accord ; avec `-p`, sans accord, c'est refusé.
- `--allowedTools "Bash(mvn *)"`, `--permission-mode acceptEdits` ou `plan`.
- `.claude/settings.json` : `allow` et `deny`, versionnés ; `deny` l'emporte ; dossier à approuver.
</div>

# Modifier du code, et relire le diff {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- faire ajouter une règle avec ses tests ;
- relire le changement avec Git ;
- vérifier soi-même, puis faire relire par une autre session ;
- commiter.
</div>

<div class="box clair" markdown="1">
En clair

Le travail de l'agent se juge comme celui d'un collègue : sur son **diff**. Git vous donne la liste exacte de ce qui a changé ; les tests disent si cela marche ; une relecture dit si c'est bien fait. Rien n'est commité tant que vous n'avez pas lu.
</div>

## La demande

@@cmd ch03/01-demande@@

Quatorze tours : Claude a lu le code et les tests, tenté une modification par un script Python (refusée : seules les éditions de fichiers et `mvn` étaient permises), modifié trois fichiers, lancé les tests. Remarquez le point qu'il signale : « les 14 jours s'ajoutent à la date de retour prévue », un choix qu'il a fait et qu'il vous demande de confirmer.

## Relire

@@cmd ch03/02-relire@@

@@cmd ch03/03-diff@@

Le diff est court et lisible. Deux choses à remarquer : `retourPrevu` n'est plus `final` (l'emprunt devient modifiable) ; et la règle « une seule fois » est dans `Emprunt.prolonger`, celle du retard dans `Bibliotheque.prolonger`.

## Vérifier, faire relire, commiter

On relance les tests **soi-même** : ce que Claude annonce, on le constate.

@@cmd ch03/04-verifier@@

Une session neuve, qui n'a pas écrit le code, le relit. Le diff lui est passé sur l'entrée standard :

@@cmd ch03/05-revue@@

Ces remarques sont sérieuses : du code copié de `rendre`, des tests qui ne vérifient pas le message, le cas du jour même non testé. À vous de choisir lesquelles traiter maintenant. Puis on commite :

@@cmd ch03/06-commit@@

<div class="box piege" markdown="1">
Piège : des tests écrits par le même auteur que le code

Claude a écrit le code **et** ses tests ; ils passent ensemble, ce qui prouve seulement qu'ils sont d'accord entre eux. La revue a montré leurs faiblesses (messages non vérifiés, cas du jour même absent). Lisez les tests aussi attentivement que le code, et pour une règle importante, écrivez vous-même au moins le test du cas principal : c'est le sujet du chapitre 4.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Traiter la revue

1. Demandez à Claude de traiter les remarques 1 et 4 de la revue, et seulement elles.
2. Relisez `git diff`, relancez `mvn -q test`.
3. Commitez avec un message qui dit ce qui a changé.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelles commandes Git montrent ce que Claude a modifié ?
2. ★ Pourquoi relancer les tests soi-même alors que Claude les a lancés ?
3. ★★ Pourquoi faire relire par une **nouvelle** session plutôt que par celle qui a écrit le code ?
4. ★★★ Claude a choisi d'ajouter les 14 jours à la date prévue. Écrivez le test qui fixe ce choix, ou l'autre.
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — La prolongation sur mesure

Reprenez la prolongation depuis le départ, en écrivant dans la demande les réponses aux questions que Claude a laissées ouvertes (base du calcul, emprunt déjà rendu, message d'erreur). Comparez le diff à celui du chapitre.
</div>

<div class="box retenir" markdown="1">
À retenir

- Le travail de l'agent se juge sur `git status`, `git diff` et les tests que **vous** relancez.
- Une seconde session relit mieux que la première : `git diff | claude -p "..."`.
- Rien n'est commité sans relecture.
</div>

# Les tests d'abord {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire soi-même le test d'une règle nouvelle ;
- faire écrire le code qui le fait passer, sans toucher au test ;
- vérifier que le test n'a pas changé.
</div>

<div class="box clair" markdown="1">
En clair

Le test est la **spécification** : il dit, en Java, ce que la règle doit faire. Si vous l'écrivez, c'est vous qui décidez de la règle ; l'assistant n'a plus qu'à écrire le code, et vous avez de quoi le vérifier.
</div>

## Le test des réservations

Il répond à certaines questions du chapitre 1 : on ne réserve pas un livre disponible ; la file est servie dans l'ordre ; on ne réserve pas deux fois ; le livre rendu est gardé pour le premier de la file.

@@file java ressources/ReservationTest.java@@

On le commite, et on constate qu'il échoue : les méthodes n'existent pas encore.

@@cmd ch04/01-test-erreur@@

## Le faire passer

@@cmd ch04/02-faire-passer@@

@@cmd ch04/03-verifier@@

Seul `Bibliotheque.java` a changé ; le test est intact (aucune ligne sous `src/test`), et les 10 tests passent. Claude signale aussi ce que le test ne disait pas : avec plusieurs exemplaires et une file d'attente, seul le premier de la file peut emprunter. C'est une décision de plus, à vous de la valider par un test.

<div class="box piege" markdown="1">
Piège : « fais passer les tests »

Sans la consigne « sans modifier ce test ni les autres », la façon la plus simple de faire passer un test est de le changer : affaiblir une assertion, changer la valeur attendue. Un assistant n'y voit pas de malice, et le signale souvent, mais pas toujours. Écrivez toujours la consigne, et vérifiez avec `git diff --stat -- src/test` que les tests sont intacts. Le chapitre 8 en fait une règle que l'outil fait respecter.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Le cas des deux exemplaires

1. Ajoutez à `ReservationTest` un test avec un livre à deux exemplaires : un emprunté, un en rayon, et une réservation en attente. Qu'attendez-vous ?
2. Lancez-le : passe-t-il avec le code de Claude ?
3. S'il échoue, demandez à Claude de le faire passer, sans toucher aux tests.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi écrire le test avant de demander le code ?
2. ★ Comment vérifier qu'un test n'a pas été modifié ?
3. ★★ Quel test de `ReservationTest` fixe le message « L'Étranger est réservé pour Koffi » ? Pourquoi tester le message ?
4. ★★★ Un test peut-il être trop précis ? Donnez un exemple dans `ReservationTest`.
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★★ — L'annulation

Écrivez d'abord les tests de l'annulation d'une réservation (on annule la sienne ; on ne peut pas annuler celle d'un autre ; la file avance), puis faites écrire le code, sans toucher aux tests.
</div>

<div class="box retenir" markdown="1">
À retenir

- Le test écrit d'abord, par vous, est la règle ; l'assistant écrit le code.
- « Sans modifier les tests » dans la demande ; `git diff --stat -- src/test` pour le vérifier.
- Ce que le test ne dit pas, l'assistant le décide : lisez ce qu'il signale.
</div>

# CLAUDE.md : la mémoire du projet {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- créer le `CLAUDE.md` d'un projet ;
- y écrire les règles de l'équipe ;
- constater qu'elles sont suivies.
</div>

<div class="box clair" markdown="1">
En clair

Chaque session commence sans souvenir. Le fichier `CLAUDE.md`, à la racine du projet, est lu au début de **chaque** session : on y met ce qu'un nouveau venu devrait savoir (commandes, architecture) et les règles de l'équipe. C'est la mémoire du projet, versionnée avec lui.
</div>

## /init

La commande `/init` fait écrire un premier `CLAUDE.md` d'après le code :

@@cmd ch05/01-init@@

@@cmd ch05/02-claude-md@@

Le contenu est juste, et utile : commandes, rôle de chaque classe, et même le blocage à vie. Mais il est en anglais, alors que le projet est en français, et on y lit « nomDeLaMethode » : Claude n'a pas ouvert les tests, et l'a dit. Un `CLAUDE.md` se relit et se corrige comme du code.

## Les règles de l'équipe

On ajoute ce que le code ne dit pas :

@@cmd ch05/03-regles@@

Puis on demande une évolution, **sans** rappeler ces règles dans la demande :

@@cmd ch05/04-avec-regles@@

@@cmd ch05/05-controle@@

Les règles sont suivies : `mvn -q test` lancé après la modification, deux tests ajoutés sans toucher aux anciens, la date en paramètre (aucun `LocalDate.now()`), et un commentaire Javadoc d'une ligne en français.

| Fichier | Portée |
|---|---|
| `CLAUDE.md` à la racine | le projet, pour toute l'équipe (versionné) |
| `CLAUDE.md` d'un sous-dossier | lu quand Claude travaille dans ce dossier |
| `CLAUDE.local.md` | vos notes personnelles sur ce projet (non versionné) |
| `~/.claude/CLAUDE.md` | vos préférences, pour tous vos projets |

<div class="box piege" markdown="1">
Piège : le CLAUDE.md qui enfle ou qui vieillit

Tout ce qui est dans `CLAUDE.md` est lu à chaque session : il occupe du contexte (chapitre 6), et une règle noyée dans trois pages est moins bien suivie. Gardez-le court, concret (« jamais `LocalDate.now()` dans `src/main` » plutôt que « écrire du code testable »), et à jour : au chapitre 9, Claude remarquera que notre `CLAUDE.md` cite une méthode qui n'existe pas dans ce dépôt.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Un CLAUDE.md en français

1. Demandez à Claude de traduire `CLAUDE.md` en français, sans rien changer d'autre, puis relisez le diff.
2. Corrigez à la main la ligne `nomDeLaMethode` avec un vrai nom de test.
3. Ajoutez la règle « les montants d'argent sont en centimes, dans un `long` », et commitez.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quand `CLAUDE.md` est-il lu ?
2. ★ Où mettre une préférence personnelle qui vaut pour tous vos projets ?
3. ★★ Pourquoi « jamais de `LocalDate.now()` dans `src/main` » est-elle une meilleure règle que « écrire du code testable » ?
4. ★★★ Une règle de `CLAUDE.md` n'est pas toujours suivie. Que faire si elle **doit** l'être ? (Le chapitre 8 répond.)
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★ — Le CLAUDE.md d'un autre tome

Écrivez le `CLAUDE.md` du projet du tome *Spring Boot* : commandes (avec Testcontainers), architecture en couches, règles (API en français, pas de logique dans les contrôleurs...). Testez-le par deux demandes.
</div>

<div class="box retenir" markdown="1">
À retenir

- `CLAUDE.md` : lu à chaque session ; commandes, architecture, règles de l'équipe.
- `/init` en fait un premier jet : relisez-le, corrigez-le.
- Court, concret, à jour ; `CLAUDE.local.md` et `~/.claude/CLAUDE.md` pour le personnel.
</div>

# Sessions et contexte {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- poursuivre une session, ou reprendre une session précise ;
- comprendre le contexte, sa taille et son coût ;
- savoir quand repartir de zéro.
</div>

<div class="box clair" markdown="1">
En clair

Le **contexte** est tout ce que le modèle voit pour répondre : la consigne de Claude Code, `CLAUDE.md`, la conversation, et chaque fichier lu ou résultat de commande. Il est grand, mais pas infini, et chaque tour le renvoie en entier. Une **session** est une conversation enregistrée : on peut la poursuivre, ou en ouvrir une nouvelle, vierge.
</div>

## Poursuivre

@@cmd ch06/01-premiere@@

`--continue` (ou `-c`) poursuit la dernière session du dossier :

@@cmd ch06/02-continuer@@

Un seul tour, deux secondes : Claude a répondu d'après ce qu'il avait déjà lu, sans relire le fichier.

## Reprendre une session précise

Chaque session a un identifiant ; la sortie JSON le donne (chapitre 8), et `--resume` la reprend :

@@cmd ch06/03-reprendre@@

En mode interactif, `claude --resume` sans identifiant propose la liste des sessions du dossier.

## Une nouvelle session ne sait rien

@@cmd ch06/04-nouvelle-session@@

Réponse exacte, et un peu comique : dans cette session, la seule question est celle-ci. Ce qui doit survivre d'une session à l'autre va dans `CLAUDE.md`, dans le code ou dans un fichier de notes, pas dans la mémoire de l'assistant.

## Gérer le contexte

| Commande (mode interactif) | Effet |
|---|---|
| `/context` | ce qui occupe le contexte, et combien |
| `/compact` | résume la conversation pour libérer de la place, en gardant l'essentiel |
| `/clear` | vide la conversation : on repart de zéro, `CLAUDE.md` compris |
| `/model`, `/effort` | changer de modèle, ou d'effort de réflexion, en cours de session |

Quand le contexte se remplit, Claude Code compacte de lui-même ; les détails anciens s'estompent alors. Une tâche par session, et `/clear` entre deux tâches sans rapport, donnent de meilleurs résultats qu'une session qui dure toute la journée.

<div class="box piege" markdown="1">
Piège : la session qui traîne

Dans une longue session, Claude « se souvient » de fichiers qu'il a lus il y a une heure, et que vous avez modifiés depuis ; il peut aussi s'accrocher à une piste abandonnée. Si les réponses deviennent étranges, ne discutez pas : `/clear`, et une demande neuve, précise, qui nomme les fichiers.
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Le contexte en chiffres

1. En mode interactif, tapez `/context` au début d'une session.
2. Faites lire les cinq fichiers du projet, puis tapez de nouveau `/context`.
3. Tapez `/compact`, puis `/context` : qu'est-ce qui a changé ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre `--continue` et `--resume` ?
2. ★ Que contient le contexte ?
3. ★★ Pourquoi la session du chapitre 6 répond-elle en un seul tour à la question sur le jour prévu ?
4. ★★★ Vous corrigez un bogue l'après-midi dans la session du matin, où Claude a lu une ancienne version du fichier. Quel risque ? Que faire ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Le carnet de bord

Demandez à Claude, en fin de session, d'écrire dans `NOTES.md` ce qui a été fait et ce qui reste à faire. Le lendemain, ouvrez une nouvelle session qui commence par lire `NOTES.md`. Comparez avec `--continue`.
</div>

<div class="box retenir" markdown="1">
À retenir

- `--continue` poursuit la dernière session ; `--resume id` en reprend une précise.
- Le contexte : consigne, `CLAUDE.md`, conversation, fichiers lus ; `/context`, `/compact`, `/clear`.
- Une tâche par session ; ce qui doit durer va dans les fichiers.
</div>

# Déboguer avec l'assistant {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- donner un signalement utilisable ;
- faire reproduire le bogue par un test avant de corriger ;
- vérifier la correction.
</div>

<div class="box clair" markdown="1">
En clair

Un bon signalement de bogue dit ce qui s'est passé, ce qui était attendu, et comment le reproduire. Avec un assistant, on ajoute la méthode : d'abord un test qui **échoue**, ensuite la correction, enfin tous les tests. Le test reste : le bogue ne reviendra pas sans qu'on le sache.
</div>

## Le bogue

Un collègue a « simplifié » `estEnRetard`. Les tests passent toujours :

@@cmd ch07/01-signalement@@

L'accueil signale pourtant un problème. On transmet le signalement tel quel, avec la méthode attendue :

@@cmd ch07/02-diagnostic@@

## Vérifier

@@cmd ch07/03-verifier@@

La cause tient en un caractère : `!fin.isBefore(...)` signifie « le jour même ou après », `fin.isAfter(...)` « strictement après ». Claude a écrit deux tests, les a vus échouer, puis a corrigé, et les 8 tests passent. Le commit fautif est dans `git log` : `git show` et `git blame` aident aussi l'assistant à comprendre d'où vient un bogue, si vous l'y autorisez.

<div class="box piege" markdown="1">
Piège : la correction sans test

Sans la consigne « écris d'abord un test qui reproduit le problème et vérifie qu'il échoue », l'assistant corrige souvent directement : la correction est peut-être juste, mais rien ne le prouve, et rien n'empêchera le bogue de revenir. Le test qui échoue **avant** est la preuve qu'on a trouvé la bonne cause. Et si la correction proposée change un test existant pour le faire passer, c'est le test, peut-être, qui avait raison.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Un message d'erreur

1. Collez à Claude la sortie complète d'un `mvn -q test` qui échoue (provoquez un échec en changeant `21` en `20` dans `DUREE_EMPRUNT_JOURS`).
2. Demandez la cause, sans correction.
3. Comparez sa réponse à ce que vous auriez trouvé seul en lisant la trace.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelles sont les trois parties d'un bon signalement ?
2. ★ Pourquoi les tests passaient-ils malgré le bogue ?
3. ★★ Que prouve un test qui échoue avant la correction et passe après ?
4. ★★★ Claude a ajouté un second test, pour un livre **non rendu** le jour prévu. Était-ce demandé ? Est-ce utile ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — La chasse

Introduisez vous-même un bogue discret dans `disponibles` (comptez les emprunts rendus), commitez-le sous un nom anodin, puis faites-le trouver par Claude à partir d'un signalement de l'accueil, sans lui dire où chercher.
</div>

<div class="box retenir" markdown="1">
À retenir

- Signalement : ce qui s'est passé, ce qui était attendu, comment reproduire.
- Méthode : test qui échoue, correction, tous les tests.
- Le test du bogue reste dans le projet.
</div>

# Automatiser : scripts, hooks et skills {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- utiliser Claude dans un script, avec une sortie exploitable ;
- faire respecter une règle par un hook ;
- écrire un skill réutilisable.
</div>

<div class="box clair" markdown="1">
En clair

`claude -p` est une commande comme les autres : elle lit son entrée standard, écrit sur sa sortie, et s'enchaîne avec des tubes. Les **hooks** sont des scripts que Claude Code lance à des moments précis (avant une action, après) : ils peuvent **interdire**. Les **skills** sont des instructions rangées dans le projet, qu'on appelle par leur nom.
</div>

## Une sortie pour les scripts

@@cmd ch08/01-json@@

`--output-format json` donne la réponse avec ses métadonnées : nombre de tours, durée, coût, identifiant de session (chapitre 6). Un script peut lire la réponse et décider. Sur un tube, Claude devient un filtre de texte :

@@cmd ch08/02-message-commit@@

## Un hook qui protège les tests

Le chapitre 4 demandait de ne pas modifier les tests ; un hook l'**impose**. Il est déclaré dans `.claude/settings.json` : avant chaque `Edit` ou `Write`, Claude Code lance le script, et lui passe la demande en JSON.

@@cmd ch08/03-hook@@

@@file bash ressources/hooks/proteger-tests.sh@@

Le code de sortie décide : `0`, l'action continue ; `2`, elle est refusée, et le message est transmis à Claude. On demande un changement qui touche un test :

@@cmd ch08/04-hook-en-action@@

Le code est modifié, le test non : Claude explique pourquoi, et dit ce qu'il faut faire à la main.

<div class="box piege" markdown="1">
Piège : un hook qui plante laisse tout passer

La première version de ce hook ne bloquait rien : le chemin reçu était écrit avec des `\` (Windows), et le motif `*/src/test/*` ne le reconnaissait jamais. Le hook sortait avec `0`, et Claude Code ne pouvait pas deviner qu'il était faux. Seul le code `2` bloque ; une erreur du script (Python qui échoue, motif qui ne correspond pas) laisse passer l'action. Testez un hook à la main, avec un JSON comme celui qu'il recevra, et une fois en conditions réelles, avant de compter dessus.
</div>

## Un skill de revue

Un skill est un dossier `.claude/skills/nom/` avec un fichier `SKILL.md` : un nom, une description (qui dit à Claude quand l'utiliser), puis les instructions.

@@file markdown ressources/skills/revue/SKILL.md@@

On l'appelle comme une commande, `/revue` :

@@cmd ch08/05-skill@@

La revue a vu que le test, bloqué par le hook, n'est plus d'accord avec le code : le verdict est « à reprendre ». Remarquez aussi le `✗` du début : la première commande de Claude enchaînait `git status`, `git diff` et `cat CLAUDE.md`, et `cat` sur un fichier absent a échoué ; Claude a continué avec d'autres commandes.

| Mécanisme | Ce qu'il apporte | Contrainte |
|---|---|---|
| `CLAUDE.md` | des règles lues à chaque session | Claude peut ne pas les suivre |
| skill | une procédure qu'on appelle par son nom | il faut l'appeler (ou que Claude y pense) |
| hook | un contrôle qui s'exécute toujours | du code à écrire, à tester, à maintenir |
| réglages `deny` | une interdiction | grossière : une règle par commande ou fichier |

<div class="box tp" markdown="1">
TP guidé 8 — Un hook après modification

1. Ajoutez un hook `PostToolUse` (après `Edit|Write`) qui lance `mvn -q compile` et sort avec `2` si la compilation échoue.
2. Demandez à Claude une modification qui casse la compilation (« renomme `Livre.titre` en `intitule` dans Livre.java seulement »).
3. Lisez ce que Claude fait du message du hook.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quel code de sortie d'un hook bloque l'action ?
2. ★ Où se range un skill, et comment l'appelle-t-on ?
3. ★★ Pourquoi un hook plutôt qu'une ligne de `CLAUDE.md` pour protéger les tests ?
4. ★★★ Écrivez la commande qui fait écrire par Claude le message de commit de ce qui est indexé, et commite avec.
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — La revue dans le pipeline

Écrivez un script `revue.sh` qui passe `git diff origin/main...HEAD` à `claude -p` avec le skill de revue, et échoue (code 1) si le verdict est « à reprendre ». Où le brancheriez-vous dans le pipeline du tome *Intégration et livraison continues* ?
</div>

<div class="box retenir" markdown="1">
À retenir

- `claude -p` dans un script : entrée standard, `--output-format json` ou `text`.
- Hook : un script, une décision par code de sortie (`2` = refusé) ; à tester.
- Skill : `.claude/skills/nom/SKILL.md`, appelé par `/nom`.
</div>

# Projet de synthèse : les amendes de retard {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- mener une évolution complète : plan, réalisation, vérification, revue, commit ;
- s'appuyer sur `CLAUDE.md` et sur le skill de revue ;
- repérer les décisions prises par l'assistant.
</div>

<div class="box clair" markdown="1">
En clair

La bibliothèque veut remplacer le blocage à vie (chapitre 1) par des amendes : 0,20 euro par jour de retard, au plus 5 euros par emprunt, et plus d'emprunt au-delà de 10 euros dus. On enchaîne tout ce que le livre a montré.
</div>

## Préparer

Le projet reçoit le `CLAUDE.md` de l'équipe et le skill de revue :

@@file markdown ressources/CLAUDE.md@@

@@cmd ch09/00-preparer@@

## Le plan

@@cmd ch09/01-plan@@

Le plan suit les règles du `CLAUDE.md` (centimes en `long`, Javadoc, dates en paramètre, tests existants intacts). Il relève une incohérence : `CLAUDE.md` cite `prolonger`, qui n'existe pas dans ce dépôt (elle a été ajoutée au chapitre 3, dans un autre). Et il pose trois questions, dont la plus importante : faut-il garder le blocage à vie, qui rendrait le seuil de 10 euros inutile ?

## Réaliser

On approuve le plan, en acceptant un changement de règle, mais **sans répondre** aux trois questions :

@@cmd ch09/02-realiser@@

## Vérifier

@@cmd ch09/03-verifier@@

17 tests passent, aucun `double`, aucun test existant modifié. Mais lisez le compte rendu : Claude a tranché les trois questions seul. Il a restreint `aUnRetard` aux emprunts non rendus (ce qu'on avait accepté) ; il ne compte pas d'amende pour un livre encore gardé ; et il refuse un paiement supérieur au dû.

## La revue

@@cmd ch09/04-revue@@

La revue fait son travail : elle a vu que les décisions du plan n'avaient pas été prises par un humain. Elle n'a pas pu lancer les tests (le skill ne l'autorise qu'à lire Git), et elle le dit. Ici, on accepte les choix de Claude, que les tests fixent, et on commite, avec un message écrit par Claude :

@@cmd ch09/05-commit@@

Le dossier `plans/` reste non suivi : on peut l'ajouter au `.gitignore`, ou le commiter pour garder la trace des plans.

<div class="box piege" markdown="1">
Piège : les questions sans réponse

Le plan posait trois questions ; la demande suivante disait seulement « le plan me convient ». L'assistant a donc choisi, de façon raisonnable et en le disant, mais ce sont des **règles de la bibliothèque** qu'il a fixées : un livre gardé trois mois ne coûte rien tant qu'il n'est pas rendu. C'est le piège principal du travail avec un agent : il avance toujours. Répondez aux questions qu'il pose, ou dites explicitement « choisis, et liste tes choix ».
</div>

<div class="box tp" markdown="1">
TP guidé 9 — Les livres non rendus

1. Décidez : l'amende court-elle pendant le retard, pour un livre non rendu ?
2. Écrivez le test qui fixe votre décision.
3. Faites-le passer par Claude, puis repassez `/revue`, et commitez.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelles étapes du livre retrouve-t-on dans ce chapitre ?
2. ★ Pourquoi les montants sont-ils en centimes ?
3. ★★ Quelles décisions Claude a-t-il prises seul ? Lesquelles auriez-vous prises autrement ?
4. ★★★ Comment la revue a-t-elle repéré ces décisions ? Aurait-elle pu les repérer sans le fichier de plan ?
</div>

<div class="box projet" markdown="1">
Mini-projet 9 ★★★ — L'évolution de bout en bout

Choisissez une évolution (par exemple : un adhérent « jeunesse » ne peut emprunter que deux livres). Menez-la entièrement avec Claude, en suivant la méthode du chapitre : questions, test écrit par vous, réalisation, vérification, revue, commit. Gardez la liste des décisions prises par vous et par l'assistant.
</div>

<div class="box retenir" markdown="1">
À retenir

- Questions, plan, test, réalisation, vérification, revue, commit.
- `CLAUDE.md` et les skills portent les règles ; les tests les prouvent.
- Un agent avance toujours : répondez à ses questions, ou faites-lui lister ses choix.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés sont des réponses rédigées. Ceux qui s'appuient sur une session d'un chapitre la citent ; les sessions et commandes proposées pour les autres n'ont pas été exécutées pour ce livre (« non exécuté »).

## Chapitre 0

**Exercice 1** — Un outil de complétion propose la suite du texte en cours ; un agent reçoit une tâche, choisit lui-même ses actions (lire, chercher, modifier, lancer) et travaille en plusieurs tours jusqu'au résultat.

**Exercice 2** — `→ Read` : Claude a lu un fichier, avec l'outil `Read`. `✗` : l'action a été refusée (permission) ou a échoué ; le message suit.

**Exercice 3** — Le modèle tire chaque mot parmi des possibles : deux exécutions divergent. Un livre ne peut donc pas promettre la même réponse ; celui-ci montre une exécution réelle, et apprend à juger ce qui se vérifie (fichiers lus, diff, tests).

**Mini-projet 0** (non exécuté) — `claude -p "Que fait ce projet ? Cite les fichiers que tu as lus."` dans le dossier du tome ; comparez aux chapitres du livre.

## Chapitre 1

**Exercice 1** — Le but, le périmètre (fichiers, méthodes), la forme de la réponse, ce qu'il ne faut pas faire.

**Exercice 2** — Pour vérifier chaque affirmation dans le code, et repérer ce qui est deviné.

**Exercice 3** — « Dans `Emprunt.joursDeRetard`, que renvoie la méthode pour un livre rendu le jour prévu, et pour un livre non rendu dix jours après la date prévue ? Cite les lignes. »

**Exercice 4** — La bibliothèque décide ; le développeur rapporte la remarque, avec le code et sa Javadoc, et attend la décision. C'est ce que fait le chapitre 9.

**Mini-projet 1** (non exécuté) — « Écris pour l'accueil, sans termes Java, la liste des règles de prêt du fichier Bibliotheque.java. Ne modifie rien. »

## Chapitre 2

**Exercice 1** — Lire et chercher dans le projet.

**Exercice 2** — `acceptEdits` laisse modifier les fichiers mais soumet toujours les commandes à accord ; `bypassPermissions` ne demande plus rien du tout.

**Exercice 3** — `"allow": ["Bash(git status)", "Bash(git log*)"]`.

**Exercice 4** — Une règle `allow` élargit les droits : un dépôt inconnu ne doit pas pouvoir s'en donner. Une règle `deny` les restreint : l'appliquer n'est jamais dangereux.

**Mini-projet 2** (non exécuté) — `allow` : `Bash(mvn -q test)`, `Bash(git status)`, `Bash(git diff*)`, `Bash(git log*)` ; `deny` : `Edit(pom.xml)`, `Bash(git push*)`, `Bash(git reset --hard*)`, `Read(./.env*)`.

## Chapitre 3

**Exercice 1** — `git status --short`, `git diff --stat`, `git diff`.

**Exercice 2** — On constate soi-même au lieu de croire un compte rendu ; et on contrôle que les tests passent dans **son** environnement.

**Exercice 3** — Elle n'a pas les raisons de l'auteur en tête : elle lit le changement comme un relecteur, sans biais pour ses propres choix.

**Exercice 4** (non exécuté) — `prolonger` le 11 décembre un emprunt du 1er : `assertEquals(LocalDate.of(2027, 1, 5), emprunt.retourPrevu())` fixe « 14 jours après la date prévue » ; `LocalDate.of(2026, 12, 25)` fixerait « 14 jours après la prolongation ».

**Mini-projet 3** (non exécuté) — Ajoutez à la demande : « les 14 jours s'ajoutent à la date prévue ; on ne prolonge pas un emprunt rendu ; message "emprunt déjà prolongé : <titre>" ».

## Chapitre 4

**Exercice 1** — Pour décider soi-même de la règle et avoir de quoi vérifier le code.

**Exercice 2** — `git diff --stat -- src/test` (vide si rien n'a changé), avec le test commité avant.

**Exercice 3** — `leLivreRenduEstGardePourLaPremiereReservation`. Le message est ce que lira l'accueil : il fait partie de la règle.

**Exercice 4** — Oui : comparer un message entier casse le test à la moindre retouche de ponctuation ; pour un message destiné à l'accueil, c'est voulu, pour un message technique, on vérifierait seulement le type d'exception.

**Mini-projet 4** (non exécuté) — Tests : `annulerSaReservation`, `onNAnnulePasLaReservationDUnAutre`, `laFileAvanceApresUneAnnulation` ; puis la demande du chapitre 4.

## Chapitre 5

**Exercice 1** — Au début de chaque session lancée dans le projet.

**Exercice 2** — Dans `~/.claude/CLAUDE.md`.

**Exercice 3** — Elle se vérifie (`grep`), et ne laisse pas de place à l'interprétation.

**Exercice 4** — En faire un contrôle automatique : un hook, un test, ou une règle `deny` (chapitre 8).

**Mini-projet 5** (non exécuté) — Commandes `mvn -q test` (Docker démarré pour Testcontainers), couches contrôleur, service, dépôt ; règles : DTO en français, validation dans le service, une migration par changement de schéma.

## Chapitre 6

**Exercice 1** — `--continue` reprend la dernière session du dossier ; `--resume` en reprend une précise, par son identifiant.

**Exercice 2** — La consigne de Claude Code, `CLAUDE.md`, la conversation, les fichiers lus et les résultats des commandes.

**Exercice 3** — Le contenu d'`Emprunt.java` était déjà dans le contexte de la session poursuivie.

**Exercice 4** — Claude raisonne sur l'ancienne version du fichier. `/clear`, ou une nouvelle session, et une demande qui nomme le fichier à relire.

**Mini-projet 6** (non exécuté) — « Écris dans NOTES.md, en dix lignes, ce que nous avons fait et ce qui reste. » puis, le lendemain, `claude -p "Lis NOTES.md et continue."`.

## Chapitre 7

**Exercice 1** — Ce qui s'est passé, ce qui était attendu, comment le reproduire.

**Exercice 2** — Aucun test ne couvrait un retour le jour prévu.

**Exercice 3** — Que le test reproduit bien le bogue, et que la correction le supprime.

**Exercice 4** — Non demandé, utile : le même défaut touchait un livre non rendu le jour de l'échéance ; le test fixe aussi ce cas.

**Mini-projet 7** (non exécuté) — Bogue : retirer `!e.estRendu()` dans `disponibles` ; signalement : « un livre rendu reste indisponible ».

## Chapitre 8

**Exercice 1** — Le code `2`.

**Exercice 2** — Dans `.claude/skills/nom/SKILL.md` ; on l'appelle par `/nom`.

**Exercice 3** — `CLAUDE.md` est une consigne, que le modèle peut ne pas suivre ; le hook est un programme qui s'exécute à chaque fois.

**Exercice 4** (non exécuté) — `git diff --cached | claude -p "Écris le message de commit de ce changement..." --output-format text > message.txt && git commit -F message.txt` (forme exécutée au chapitre 9).

**Mini-projet 8** (non exécuté) — `verdict=$(git diff origin/main...HEAD | claude -p "/revue")` ; `echo "$verdict" | grep -q "à reprendre" && exit 1` ; dans une étape `revue` du pipeline, après les tests.

## Chapitre 9

**Exercice 1** — Questions (dans le plan), plan, réalisation, vérification, revue par skill, commit, `CLAUDE.md`.

**Exercice 2** — Un `double` ne représente pas exactement 0,20 : les sommes d'argent dériveraient.

**Exercice 3** — Le blocage limité aux livres non rendus, pas d'amende pour un livre encore gardé, paiement limité au dû (chapitre 9, compte rendu de la réalisation).

**Exercice 4** — Elle a lu le fichier de plan, où les questions étaient écrites, et a comparé au diff ; sans le plan, elle n'aurait vu que le changement de `aUnRetard`.

**Mini-projet 9** (non exécuté) — Une méthode `estJeunesse` sur `Adherent`, une constante `EMPRUNTS_MAXIMUM_JEUNESSE = 2`, un test écrit d'abord.

# Aide-mémoire : Claude Code {.annexe .b}

## Lancer

| Commande | Effet |
|---|---|
| `claude` | session interactive dans le dossier courant |
| `claude -p "demande"` | une demande, une réponse, et rend la main |
| `claude -c`, `claude --continue` | poursuivre la dernière session du dossier |
| `claude --resume [id]` | reprendre une session (liste si pas d'identifiant) |
| `--model sonnet`, `--effort high` | choisir le modèle, l'effort de réflexion |
| `--output-format text / json / stream-json` | forme de la sortie (avec `-p`) |
| `--permission-mode acceptEdits / plan` | mode de permission |
| `--allowedTools "Bash(mvn *)"` | autoriser des outils ou des commandes |
| `--disallowedTools Outil` | retirer un outil |

## En mode interactif

| Commande | Effet |
|---|---|
| `/login`, `/help`, `/exit` | se connecter, aide, quitter |
| `/init` | écrire un premier `CLAUDE.md` |
| `/permissions` | voir et régler les autorisations |
| `/context`, `/compact`, `/clear` | gérer le contexte |
| `/model` | changer de modèle |
| Maj+Tab, Échap | changer de mode de permission, interrompre |

## Fichiers du projet

| Fichier | Rôle |
|---|---|
| `CLAUDE.md` | mémoire du projet, lue à chaque session |
| `.claude/settings.json` | permissions (`allow`, `deny`), hooks, réglages (`plansDirectory`) |
| `.claude/settings.local.json`, `CLAUDE.local.md` | vos réglages et notes, non versionnés |
| `.claude/skills/nom/SKILL.md` | un skill, appelé par `/nom` |

## La méthode

1. Demander les questions, ou un plan, avant le code.
2. Écrire le test de la règle.
3. Autoriser le juste nécessaire.
4. Relire le diff, relancer les tests soi-même.
5. Faire relire par une autre session (`/revue`).
6. Commiter.

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni projet n'en est repris. Le projet, les tests, les réglages, le hook, le skill et les demandes ont été écrits pour ce livre ; les réponses de Claude sont celles des sessions exécutées.

| Chapitres | Ouvrage |
|---|---|
| 0 à 6, 8 | Ken Kousen, *Claude Code: Up and Running — Harness the Power of Agentic Coding* (O'Reilly, édition en accès anticipé) — l'agent dans le terminal, les demandes comme commandes de travail, le mode non interactif, le mode plan, la mémoire du projet, le contexte comme budget, les tests avant la correction. |
| 1 | *Chat-GPT: AI Technology Application for Students* — l'usage critique d'un assistant conversationnel (source seulement). |
| 0, 2, 5, 6, 8 | Documentation de Claude Code (Anthropic) et aide de la commande (`claude --help`, version 2.1.337) : options, modes de permission, réglages, hooks, skills, sessions. |
| 3, 4, 7, 9 | Les tomes précédents de la série : *Git et IntelliJ* (diff, commit), *Core Java* (JUnit 5), *Spring AI* (les modèles de langage, leurs limites), *Intégration et livraison continues* (le pipeline). |
