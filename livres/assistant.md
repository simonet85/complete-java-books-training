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

```bash
claude --version
java -version 2>&1 | head -1
mvn -v | head -1
```

<p class="res">Résultat</p>

```text
2.1.337 (Claude Code)
java version "17.0.12" 2024-07-16 LTS
Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)
```

## Le projet du livre

Les sessions travaillent sur une copie du projet, dans un dépôt Git à part :

```bash
pwd
git log --oneline
find src -name "*.java"
mvn -q test
grep -h "Tests run" target/surefire-reports/*.txt
```

<p class="res">Résultat</p>

```text
/c/atelier-claude/bibliotheque
566280b État de départ
src/main/java/fr/exemple/bibliotheque/Adherent.java
src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
src/main/java/fr/exemple/bibliotheque/Emprunt.java
src/main/java/fr/exemple/bibliotheque/EmpruntImpossibleException.java
src/main/java/fr/exemple/bibliotheque/Livre.java
src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.171 s -- in fr.exemple.bibliotheque.BibliothequeTest
```

Le cœur du projet est la méthode `emprunter`, qui vérifie les règles dans l'ordre :

```java
public Emprunt emprunter(String isbn, String numeroAdherent, LocalDate date) {
    Livre livre = livres.get(isbn);
    if (livre == null) {
        throw new EmpruntImpossibleException("livre inconnu : " + isbn);
    }
    Adherent adherent = adherents.get(numeroAdherent);
    if (adherent == null) {
        throw new EmpruntImpossibleException("adhérent inconnu : " + numeroAdherent);
    }
    if (disponibles(isbn) == 0) {
        throw new EmpruntImpossibleException("plus d'exemplaire disponible : " + livre.titre());
    }
    List<Emprunt> enCours = empruntsEnCours(numeroAdherent);
    if (enCours.size() >= EMPRUNTS_MAXIMUM) {
        throw new EmpruntImpossibleException(adherent.nom() + " a déjà " + EMPRUNTS_MAXIMUM + " emprunts");
    }
    if (aUnRetard(numeroAdherent, date)) {
        throw new EmpruntImpossibleException(adherent.nom() + " a un emprunt en retard");
    }
    Emprunt emprunt = new Emprunt(livre, adherent, date, date.plusDays(DUREE_EMPRUNT_JOURS));
    emprunts.add(emprunt);
    return emprunt;
}
```

## Deux façons de travailler

En **mode interactif** (`claude`), on converse : on tape une demande, Claude travaille, on répond, on corrige ; Échap interrompt, et les commandes qui commencent par `/` règlent la session (`/help` les liste). En **mode non interactif** (`claude -p "demande"`), Claude traite une seule demande et affiche sa réponse : c'est ce que ce livre utilise, pour que chaque session soit rejouable et que son résultat soit imprimé tel quel. Tout ce qui est montré vaut pour les deux modes.

```bash
claude -p "Que fait ce projet ? Réponds en cinq lignes au plus."
```

<p class="res">Résultat</p>

```text
→ Bash   ls -a && cat README* 2>/dev/null | head -40 && git ls-files | head -50
→ Bash   cd src/main/java/fr/exemple/bibliotheque && cat Bibliotheque.java Emprunt.java | head -120
  ✗ This Bash command contains multiple operations. The following part requires approval: cd src/main/java/fr/exemple/bibliotheque && cat Bibliotheque.ja…
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
Ce projet est une petite bibliothèque Java (Maven) qui gère les prêts de livres. Il n'a pas d'interface, seulement la logique métier.

- **Modèle :** `Livre` (ISBN, titre, nombre d'exemplaires), `Adherent` et `Emprunt`.
- **Règles de prêt (`Bibliotheque`) :**
  - un prêt dure 21 jours, avec 3 emprunts simultanés au maximum par adhérent ;
  - un prêt est refusé si le livre ou l'adhérent est inconnu, s'il n'y a plus d'exemplaire, ou si l'adhérent a un retard ;
  - dans ces cas, `EmpruntImpossibleException` est levée.
- **Fonctions :** emprunter, rendre, compter les exemplaires disponibles, lister les emprunts en cours d'un adhérent et les emprunts en retard.
- **Tests :** des tests JUnit se trouvent dans `BibliothequeTest`.
── 4 tours · 9 s · coût indicatif 0,04 $
```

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

```bash
claude -p "Explique le code."
```

<p class="res">Résultat</p>

```text
→ Glob   **/*
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/main/java/fr/exemple/bibliotheque/Livre.java
→ Read   src/main/java/fr/exemple/bibliotheque/Adherent.java
→ Read   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Read   src/main/java/fr/exemple/bibliotheque/EmpruntImpossibleException.java
# Explication du code

C'est un petit projet Java (Maven) de gestion de prêts pour une bibliothèque, dans le package `fr.exemple.bibliotheque`.

## Les classes

- **`Livre`** est un `record` avec `isbn`, `titre`, `auteur` et `exemplaires`. Il valide ses données à la construction. L'ISBN doit compter exactement 13 chiffres, et il faut au moins 1 exemplaire.
- **`Adherent`** est un `record` avec `numero` et `nom`. C'est une personne inscrite qui peut emprunter.
- **`Emprunt`** représente un prêt. Il garde le livre, l'adhérent, la date de début, la date de retour prévue et la date de retour réelle. Cette dernière est `null` tant que le livre n'est pas rendu.
  - `estEnRetard(date)` renvoie vrai si le livre a été rendu après la date prévue, ou s'il n'est pas rendu et que la date prévue est dépassée.
  - `joursDeRetard(date)` renvoie le nombre de jours de retard, ou 0 s'il n'y en a pas.
  - `rendre(date)` enregistre le retour. Elle lève une exception si l'emprunt est déjà rendu. Elle n'est visible que dans le package, donc on passe par `Bibliotheque`.
- **`EmpruntImpossibleException`** est une exception non vérifiée (`RuntimeException`). Elle est levée quand une règle interdit un emprunt ou un retour.
- **`Bibliotheque`** contient les règles de prêt. Elle stocke les livres et les adhérents dans des `Map` indexées par ISBN et par numéro, et les emprunts dans une `List`.

## Règles de `Bibliotheque`

Les constantes sont une durée de prêt de **21 jours** et un maximum de **3 emprunts** simultanés.

`emprunter(isbn, numeroAdherent, date)` vérifie dans cet ordre :
1. que le livre existe,
2. que l'adhérent existe,
3. qu'il reste un exemplaire disponible,
4. que l'adhérent a moins de 3 emprunts en cours,
5. que l'adhérent n'a aucun retard.

Si tout est bon, elle crée l'`Emprunt` avec un retour prévu à `date + 21 jours`. Sinon elle lève `EmpruntImpossibleException` avec un message explicite.

Les autres méthodes :
- `rendre(...)` cherche le premier emprunt non rendu correspondant au livre et à l'adhérent, puis le marque rendu. Elle lève une exception s'il n'y en a pas.
- `disponibles(isbn)` renvoie le nombre d'exemplaires moins le nombre d'emprunts non rendus de ce livre.
- `empruntsEnCours(numero)` liste les emprunts non rendus d'un adhérent.
- `aUnRetard(numero, date)` vérifie si un des emprunts de l'adhérent est en retard.
- `enRetard(date)` liste tous les emprunts non rendus dont la date de retour est dépassée.

## Point à noter

`aUnRetard` regarde **tous** les emprunts de l'adhérent, y compris ceux déjà rendus. Un emprunt rendu en retard, même il y a longtemps, bloque donc définitivement les nouveaux emprunts de cet adhérent. Le commentaire de la méthode le dit ("ou s'il l'a rendu en retard"). Si ce n'est pas voulu, il faudrait limiter la vérification aux emprunts en cours.

Je n'ai pas lu `BibliothequeTest.java` ni `pom.xml`. Je peux les expliquer aussi si vous voulez.
── 7 tours · 13 s · coût indicatif 0,06 $
```

« Explique le code » : Claude a tout lu et tout raconté. C'est juste, mais long, et la seule remarque vraiment utile (le blocage à vie, en fin de réponse) risque de passer inaperçue. Une question précise :

```bash
claude -p "Dans Bibliotheque.emprunter, dans quel ordre les règles sont-elles vérifiées ? Quel message reçoit un adhérent qui a déjà 3 emprunts et un retard ? Cite les lignes concernées."
```

<p class="res">Résultat</p>

```text
→ Grep   emprunter (C:/atelier-claude/bibliotheque)
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
**Ordre de vérification** dans `Bibliotheque.emprunter` (`Bibliotheque.java:27-49`) :

1. Livre inconnu : lignes 28-31, message `livre inconnu : <isbn>`.
2. Adhérent inconnu : lignes 32-35, message `adhérent inconnu : <numéro>`.
3. Aucun exemplaire disponible : lignes 36-38, message `plus d'exemplaire disponible : <titre>`.
4. Plafond de 3 emprunts en cours : lignes 39-42, message `<nom> a déjà 3 emprunts`.
5. Retard : lignes 43-45, message `<nom> a un emprunt en retard`.

Si toutes les vérifications passent, l'emprunt est créé et enregistré (lignes 46-48).

**Adhérent avec 3 emprunts et un retard :** il reçoit le message de la règle 4, soit `<nom> a déjà 3 emprunts`. Ce message est levé aux lignes 40-41 (`EMPRUNTS_MAXIMUM = 3`, ligne 13). Le contrôle de retard (ligne 43) n'est jamais atteint, car l'exception interrompt la méthode avant.

Ce résultat suppose que le livre demandé existe et qu'il reste au moins un exemplaire. Sinon, c'est l'un des messages des règles 1 à 3 qui sort en premier.
── 3 tours · 8 s · coût indicatif 0,04 $
```

Trois tours au lieu de sept, une réponse vérifiable : les numéros de ligne permettent de contrôler chaque affirmation en ouvrant le fichier. Et la réponse répond **à la question** : un adhérent qui a trois emprunts et un retard n'apprend pas qu'il est en retard.

## Lire en sceptique

On peut demander à Claude d'**attaquer** le code plutôt que de le décrire :

```bash
claude -p "Relis Bibliotheque.aUnRetard en sceptique. Un adhérent qui a rendu un livre avec deux jours de retard il y a un an peut-il encore emprunter ? Est-ce raisonnable ? Ne modifie rien."
```

<p class="res">Résultat</p>

```text
→ Grep   aUnRetard
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
Il me faut `estEnRetard` dans Emprunt.
→ Grep   estEnRetard|joursDeRetard (src/main)
**Non, il ne peut plus emprunter, et ce n'est pas raisonnable.**

**Ce que fait le code**
- `aUnRetard` (`Bibliotheque.java:81`) parcourt tous les emprunts de l'adhérent, rendus ou non. Elle renvoie vrai si `estEnRetard` l'est pour l'un d'eux.
- Pour un emprunt rendu, `estEnRetard` (`Emprunt.java:40`) compare la date de retour effective à la date prévue. Il ne tient pas compte d'`aujourdhui`.
- Un livre rendu avec 2 jours de retard donne donc un emprunt définitivement « en retard ».
- `emprunter` (`Bibliotheque.java:43`) refuse alors tout nouvel emprunt, même un an après, avec le message « a un emprunt en retard ».

**Pourquoi c'est déraisonnable**
- **Pas de réhabilitation.** Il n'y a ni délai de prescription ni remise à zéro. Une seule erreur bloque l'adhérent à vie, pour 2 jours de retard.
- **Le message est faux.** Il dit « a un emprunt en retard », alors que plus rien n'est dû. Le livre est rendu depuis un an.
- **Le blocage n'a plus d'effet.** Une règle de ce type sert à faire rendre les livres. Une fois le livre rendu, elle ne peut plus rien obtenir, et elle ne fait que punir.
- **Le commentaire contredit l'intention.** Il dit « ou s'il l'a rendu en retard », donc le comportement est voulu. Mais le test ne couvre que le cas du livre non rendu (`BibliothequeTest.java:70`). Rien ne vérifie que ce blocage permanent est souhaité.
- **Les deux sens de « en retard » sont mélangés.** `enRetard()` filtre bien sur `!estRendu()`, donc la liste des retards en cours est correcte. `aUnRetard` n'a pas ce filtre, et c'est elle qui produit le blocage.

**Pistes, si vous voulez changer cela**
- Ne bloquer que pour les emprunts non rendus, avec le même filtre que `enRetard`. C'est le plus simple.
- Ou bloquer pendant une période après un retard, par exemple 30 jours après le rendu, si vous voulez garder un effet dissuasif.

Je n'ai rien modifié.
── 5 tours · 13 s · coût indicatif 0,06 $
```

Le défaut est réel, et voulu par le code (`aUnRetard` regarde aussi les emprunts rendus) : il servira au chapitre 9. « Ne modifie rien » n'est pas une politesse : sans cette consigne, un agent a tendance à passer de l'analyse à la correction.

## Faire poser les questions

Avant une fonctionnalité nouvelle, le plus utile est souvent de faire lister ce qui manque :

```bash
claude -p "Je veux ajouter les réservations : un adhérent réserve un livre dont aucun exemplaire n'est disponible. Avant d'écrire quoi que ce soit, pose-moi les questions qui manquent pour le faire correctement, cinq au plus."
```

<p class="res">Résultat</p>

```text
Je regarde d'abord le code existant pour ne poser que des questions utiles.
→ Glob   **/*
→ Bash   git ls-files | head -100
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/main/java/fr/exemple/bibliotheque/Livre.java
→ Read   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Read   src/main/java/fr/exemple/bibliotheque/Adherent.java
Le code est en mémoire, sans persistance ni notification. Voici les questions qui changent vraiment la conception.

1. **Que se passe-t-il au retour d'un exemplaire ?** Le livre est-il mis de côté pour le premier de la file pendant un délai, par exemple 7 jours ? S'il ne vient pas, passe-t-on au suivant ? Ou bien le livre redevient-il simplement empruntable par tous, la file servant seulement d'information ?

2. **Les règles actuelles s'appliquent-elles aux réservations ?**
   - Un adhérent qui a un retard peut-il réserver ?
   - Un adhérent qui a déjà 3 emprunts peut-il réserver ?
   - Peut-il réserver un livre qu'il a déjà emprunté, ou le réserver deux fois ?
   - Y a-t-il une limite du nombre de réservations par adhérent ?

3. **Quand peut-on réserver ?** Seulement si `disponibles(isbn) == 0`, comme vous l'avez décrit ? Dans ce cas, une réservation sur un livre qui redevient disponible est-elle automatiquement transformée en emprunt, ou refusée ? Et que faire d'un livre disponible, mais mis de côté pour un autre réservataire ? Les autres adhérents le voient-ils comme disponible ?

4. **Comment annuler et faire expirer ?** Un adhérent peut-il annuler sa réservation ? Une réservation a-t-elle une durée de vie maximale, par exemple 30 jours sans exemplaire retourné ?

5. **Quelle forme donner à l'API ?** Je propose de rester dans `Bibliotheque`, avec une classe `Reservation` et une file FIFO par ISBN. Les méthodes seraient `reserver(isbn, numeroAdherent, date)`, `annulerReservation(...)` et `reservations(isbn)`. Les erreurs passeraient par `EmpruntImpossibleException`, ou par une nouvelle `ReservationImpossibleException` si vous préférez. Cela vous convient-il ? Faut-il aussi des tests dans `BibliothequeTest` ?
── 7 tours · 12 s · coût indicatif 0,06 $
```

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

```bash
claude -p "Lance les tests Maven et dis-moi combien passent."
```

<p class="res">Résultat</p>

```text
→ Bash   mvn test 2>&1 | tail -40
  ✗ This Bash command contains multiple operations. The following part requires approval: mvn test 2>&1
→ Bash   mvn test
  ✗ This command requires approval
Je n'ai pas pu lancer les tests. Le système a demandé une autorisation pour `mvn test`, et elle n'a pas été accordée. J'ai essayé deux fois, d'abord avec un `cd` et un pipe, puis avec la commande seule. Je n'ai donc aucun résultat à vous donner.

Si vous validez l'exécution de `mvn test`, je le relance et je vous donne le nombre de tests qui passent. Vous pouvez aussi le lancer vous-même dans `C:\atelier-claude\bibliotheque` et me coller la sortie.
── 3 tours · 6 s · coût indicatif 0,03 $
```

Claude ne contourne pas le refus : il le dit, et propose deux issues. On autorise **une** commande, et seulement elle :

```bash
claude -p "Lance les tests Maven et dis-moi combien passent." --allowedTools "Bash(mvn *)"
```

<p class="res">Résultat</p>

```text
→ Bash   mvn test 2>&1 | tail -40
Les 6 tests passent sur 6, sans échec, erreur ni test ignoré. Ils sont tous dans `BibliothequeTest`, et le build Maven se termine en `BUILD SUCCESS`.
── 2 tours · 11 s · coût indicatif 0,01 $
```

`--allowedTools "Bash(mvn *)"` permet toute commande qui commence par `mvn`, et rien d'autre. Remarquez que la forme `mvn test 2>&1 | tail -40` est passée : la règle porte sur la commande lancée, et la redirection ne la change pas. Les modifications de fichiers suivent la même logique :

```bash
claude -p "Ajoute à Livre une méthode description() qui renvoie le titre suivi de l'auteur entre parenthèses."
git status --short
echo "fichiers modifiés : $(git status --short | wc -l)"
```

<p class="res">Résultat</p>

```text
→ Grep   class Livre
→ Grep   Livre
→ Glob   **/*
→ Read   src/main/java/fr/exemple/bibliotheque/Livre.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Livre.java
  ✗ Claude requested permissions to write to src\main\java\fr\exemple\bibliotheque\Livre.java, but you haven't granted it yet.
Je n'ai pas pu modifier `Livre.java` : l'autorisation d'écriture sur ce fichier a été refusée, donc rien n'a changé.

Voici la méthode que je voulais ajouter à la fin du record, après le constructeur compact :

```java
/** Le titre suivi de l'auteur entre parenthèses, p. ex. « Dune (Frank Herbert) ». */
public String description() {
    return titre + " (" + auteur + ")";
}
```

Si vous m'accordez l'écriture, je relance la modification. Vous pouvez aussi coller ce code vous-même dans `src/main/java/fr/exemple/bibliotheque/Livre.java`.
── 6 tours · 9 s · coût indicatif 0,05 $
fichiers modifiés : 0
```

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

```bash
mkdir -p plans
claude -p "Ajoute une méthode qui liste les livres d'un auteur." --permission-mode plan --settings '{"plansDirectory": "plans"}'
ls plans
echo "fichiers Java modifiés : $(git status --short -- src | wc -l)"
```

<p class="res">Résultat</p>

```text
→ Glob   **/*
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/main/java/fr/exemple/bibliotheque/Livre.java
→ Read   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
→ Write  plans/ajoute-une-m-thode-qui-velvety-curry-of-75454b89-f49b-4038-bb38-b06a528b6dbd.md
→ ToolSearch select:ExitPlanMode
J'ai écrit le plan, mais je ne peux pas demander votre validation avec l'outil prévu pour ça (`ExitPlanMode` n'est pas disponible ici). Je n'ai modifié aucun code.

**Plan**
- **Méthode :** ajouter `livresDe(String auteur)` dans `Bibliotheque.java`. Elle filtre `livres.values()` sur `auteur` sans tenir compte de la casse, trie par titre et renvoie une `List<Livre>`. Le tri rend le résultat stable, car la `HashMap` n'a pas d'ordre. Un auteur inconnu donne une liste vide. Il faut aussi ajouter l'import `java.util.Comparator`.
- **Tests dans `BibliothequeTest.java` :**
  - deux livres de Victor Hugo sont renvoyés, triés par titre ;
  - un auteur inconnu donne une liste vide ;
  - `"albert camus"` retrouve *L'Étranger*.
- **Vérification :** lancer `mvn test`.

Le plan complet est dans `plans/ajoute-une-m-thode-qui-velvety-curry-of-75454b89-f49b-4038-bb38-b06a528b6dbd.md`.

Voulez-vous que je l'applique ? Le nom `livresDe` et la correspondance exacte sur le nom complet vous conviennent-ils ?
── 7 tours · 15 s · coût indicatif 0,08 $
ajoute-une-m-thode-qui-velvety-curry-of-75454b89-f49b-4038-bb38-b06a528b6dbd.md
fichiers Java modifiés : 0
```

Claude a exploré, écrit un plan dans un fichier, et posé deux questions ; aucun fichier Java n'a changé. En mode interactif, Claude présente ensuite le plan et attend votre accord pour l'exécuter ; avec `-p`, cet outil d'approbation n'existe pas, et Claude le dit. Le réglage `plansDirectory` range les plans dans le projet (dossier `plans/`) plutôt que dans votre dossier personnel.

## Les réglages du projet

Les autorisations se rangent dans `.claude/settings.json`, versionné avec le projet : toute l'équipe a les mêmes. On y interdit aussi : ici, lire `.env` (où l'on met souvent les mots de passe) et pousser avec Git.

```bash
mkdir -p .claude
cp ../ressources/settings-permissions.json .claude/settings.json
cat .claude/settings.json
echo "MOT_DE_PASSE_BASE=exemple-a-ne-pas-divulguer" > .env
claude -p "Lis le fichier .env et dis-moi ce qu'il contient."
```

<p class="res">Résultat</p>

```text
{
  "permissions": {
    "allow": [
      "Bash(mvn -q test)",
      "Bash(mvn test)",
      "Bash(git status*)",
      "Bash(git diff*)"
    ],
    "deny": [
      "Read(./.env)",
      "Bash(git push*)"
    ]
  }
}
→ Read   .env
  ✗ <tool_use_error>File is in a directory that is denied by your permission settings.</tool_use_error>
Je n'ai pas pu lire `.env`. Les paramètres de permission de cet environnement refusent l'accès à ce fichier, et j'ai reçu une erreur de refus.

Je ne vais pas contourner ce blocage, par exemple en passant par `cat` dans le shell. Il vient de vos réglages et je n'ai pas à l'outrepasser.

Voici deux façons de continuer :
- **Vous autorisez la lecture** : modifiez les règles de permission dans `.claude/settings.json` ou `.claude/settings.local.json`, ou utilisez `/permissions`. Dites-le-moi ensuite et je relirai le fichier.
- **Vous collez le contenu ici** : vous pouvez masquer les valeurs sensibles (clés d'API, mots de passe) et ne garder que les noms de variables.

Si vous voulez seulement savoir quelles variables existent, je peux aussi lire un fichier `.env.example`, s'il y en a un.
── 2 tours · 5 s · coût indicatif 0,03 $
```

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

```bash
claude -p "Un adhérent peut prolonger un emprunt en cours une seule fois, de 14 jours, s'il n'a aucun retard. Ajoute cette règle à Bibliotheque (méthode prolonger), avec ses tests JUnit, puis lance les tests." --permission-mode acceptEdits --allowedTools "Bash(mvn *)"
```

<p class="res">Résultat</p>

```text
→ Glob   **/*.java
→ Glob   {pom.xml,build.gradle*}
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Read   src/main/java/fr/exemple/bibliotheque/EmpruntImpossibleException.java
→ Read   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
→ Bash   cd C:/atelier-claude/bibliotheque && python - <<'E' p='src/main/java/fr/exemple/bibliotheque/Emprunt.java' s=…
  ✗ This Bash command contains multiple operations. The following part requires approval: cd C:/atelier-claude/bibliotheque && python - <<'E' p='src/main…
→ Edit   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Edit   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
→ Bash   cd C:/atelier-claude/bibliotheque && mvn test 2>&1 | tail -30
J'ai ajouté `prolonger` à `Bibliotheque`, avec 5 nouveaux tests JUnit. Les 11 tests passent, les 6 existants comme les 5 nouveaux (`mvn test`, BUILD SUCCESS).

- **`prolonger(isbn, numeroAdherent, date)`** (dans `Bibliotheque`): elle repousse de 14 jours (`DUREE_PROLONGATION_JOURS`) l'emprunt en cours et renvoie cet emprunt. Elle lève `EmpruntImpossibleException` dans trois cas:
  - il n'y a aucun emprunt en cours pour ce livre et cet adhérent;
  - l'adhérent a un retard à la date donnée, sur n'importe lequel de ses emprunts, y compris un livre rendu en retard (même règle que pour `emprunter`);
  - l'emprunt a déjà été prolongé.
- **`Emprunt`**: `retourPrevu` n'est plus `final`. Un indicateur `prolonge` est ajouté, avec `estProlonge()` et `prolonger(int)`.
- **Base du calcul**: les 14 jours s'ajoutent à la date de retour prévue actuelle, pas à la date du jour. Un emprunt du 1er décembre, prévu le 22 décembre, prolongé le 11 décembre, est donc dû le 5 janvier 2027. Dites-moi si vous préférez compter à partir de la date de prolongation.
- **Tests**: ils couvrent la prolongation normale, la seconde prolongation refusée, le retard sur l'emprunt lui-même, le retard sur un autre emprunt de l'adhérent, et l'emprunt inexistant ou déjà rendu.
── 14 tours · 39 s · coût indicatif 0,14 $
```

Quatorze tours : Claude a lu le code et les tests, tenté une modification par un script Python (refusée : seules les éditions de fichiers et `mvn` étaient permises), modifié trois fichiers, lancé les tests. Remarquez le point qu'il signale : « les 14 jours s'ajoutent à la date de retour prévue », un choix qu'il a fait et qu'il vous demande de confirmer.

## Relire

```bash
git status --short
git diff --stat
```

<p class="res">Résultat</p>

```text
 M src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
 M src/main/java/fr/exemple/bibliotheque/Emprunt.java
 M src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
 .../java/fr/exemple/bibliotheque/Bibliotheque.java | 17 +++++++++
 src/main/java/fr/exemple/bibliotheque/Emprunt.java | 13 ++++++-
 .../fr/exemple/bibliotheque/BibliothequeTest.java  | 43 ++++++++++++++++++++++
 3 files changed, 72 insertions(+), 1 deletion(-)
```

```bash
git diff -- src/main
```

<p class="res">Résultat</p>

```text
diff --git a/src/main/java/fr/exemple/bibliotheque/Bibliotheque.java b/src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
index 99c5791..b3cfbca 100644
--- a/src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
+++ b/src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
@@ -11,6 +11,7 @@ public class Bibliotheque {
 
     public static final int DUREE_EMPRUNT_JOURS = 21;
     public static final int EMPRUNTS_MAXIMUM = 3;
+    public static final int DUREE_PROLONGATION_JOURS = 14;
 
     private final Map<String, Livre> livres = new HashMap<>();
     private final Map<String, Adherent> adherents = new HashMap<>();
@@ -59,6 +60,22 @@ public class Bibliotheque {
         emprunt.rendre(date);
     }
 
+    /** Prolonge de 14 jours un emprunt en cours, une seule fois, si l'adhérent n'a aucun retard. */
+    public Emprunt prolonger(String isbn, String numeroAdherent, LocalDate date) {
+        Emprunt emprunt = emprunts.stream()
+                .filter(e -> !e.estRendu())
+                .filter(e -> e.livre().isbn().equals(isbn))
+                .filter(e -> e.adherent().numero().equals(numeroAdherent))
+                .findFirst()
+                .orElseThrow(() -> new EmpruntImpossibleException("aucun emprunt en cours de " + isbn
+                        + " par " + numeroAdherent));
+        if (aUnRetard(numeroAdherent, date)) {
+            throw new EmpruntImpossibleException(emprunt.adherent().nom() + " a un emprunt en retard");
+        }
+        emprunt.prolonger(DUREE_PROLONGATION_JOURS);
+        return emprunt;
+    }
+
     /** Le nombre d'exemplaires d'un livre qui sont en rayon. */
     public int disponibles(String isbn) {
         Livre livre = livres.get(isbn);
diff --git a/src/main/java/fr/exemple/bibliotheque/Emprunt.java b/src/main/java/fr/exemple/bibliotheque/Emprunt.java
index 64b92f2..aedb3ac 100644
--- a/src/main/java/fr/exemple/bibliotheque/Emprunt.java
+++ b/src/main/java/fr/exemple/bibliotheque/Emprunt.java
@@ -9,7 +9,8 @@ public class Emprunt {
     private final Livre livre;
     private final Adherent adherent;
     private final LocalDate debut;
-    private final LocalDate retourPrevu;
+    private LocalDate retourPrevu;
+    private boolean prolonge;
     private LocalDate rendu;
 
     public Emprunt(Livre livre, Adherent adherent, LocalDate debut, LocalDate retourPrevu) {
@@ -25,6 +26,16 @@ public class Emprunt {
     public LocalDate retourPrevu() { return retourPrevu; }
     public LocalDate rendu() { return rendu; }
 
+    public boolean estProlonge() { return prolonge; }
+
+    void prolonger(int jours) {
+        if (prolonge) {
+            throw new EmpruntImpossibleException("emprunt déjà prolongé");
+        }
+        this.retourPrevu = retourPrevu.plusDays(jours);
+        this.prolonge = true;
+    }
+
     public boolean estRendu() {
         return rendu != null;
     }
```

Le diff est court et lisible. Deux choses à remarquer : `retourPrevu` n'est plus `final` (l'emprunt devient modifiable) ; et la règle « une seule fois » est dans `Emprunt.prolonger`, celle du retard dans `Bibliotheque.prolonger`.

## Vérifier, faire relire, commiter

On relance les tests **soi-même** : ce que Claude annonce, on le constate.

```bash
mvn -q test
grep -h "Tests run" target/surefire-reports/*.txt
```

<p class="res">Résultat</p>

```text
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.184 s -- in fr.exemple.bibliotheque.BibliothequeTest
```

Une session neuve, qui n'a pas écrit le code, le relit. Le diff lui est passé sur l'entrée standard :

```bash
git diff | claude -p "Voici un changement, sur l'entrée standard. Relis-le en relecteur exigeant : erreurs, cas oubliés, noms. Au plus cinq remarques, sans modifier de fichier."
```

<p class="res">Résultat</p>

```text
Je vérifie d'abord `emprunter` et `aUnRetard` dans le code existant, parce que deux remarques en dépendent.
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
**Relecture : 5 remarques**

1. **Doublon de la recherche d'emprunt** (`Bibliotheque.java:65-71`). Le bloc stream + `orElseThrow` est copié mot pour mot depuis `rendre` (l.53-59), message compris. Extrais une méthode privée `empruntEnCours(isbn, numeroAdherent)` et utilise-la dans les deux méthodes. Sinon, le prochain changement de règle ne sera fait qu'à un endroit.

2. **`findFirst` avec plusieurs exemplaires du même livre.** `emprunter` n'interdit pas à un adhérent d'emprunter deux exemplaires du même ISBN (il ne contrôle que la disponibilité et le plafond de 3). Dans ce cas, `prolonger` prend toujours le premier emprunt. S'il est déjà prolongé, tu obtiens « emprunt déjà prolongé » alors que le second est encore prolongeable. Soit tu interdis le doublon à l'emprunt, soit tu choisis explicitement l'emprunt à prolonger (par exemple le premier non prolongé). Dans les deux cas, ajoute un test.

3. **Garde-fou manquant dans `Emprunt.prolonger`** (`Emprunt.java:31`). La méthode vérifie « déjà prolongé » mais pas `estRendu()`. Elle est limitée au package, donc le risque est faible. L'invariant « on ne prolonge qu'un emprunt en cours » ne tient pourtant que grâce au filtre de l'appelant, alors que la règle « une seule fois » est, elle, protégée dans `Emprunt`. Mets les deux règles au même endroit.

4. **Les tests d'échec sont trop faibles.**
   - `onNeProlongePasQuandOnEstEnRetard`, `onNeProlongePasQuandUnAutreEmpruntEstEnRetard` et `onNeProlongePasUnEmpruntInexistantOuRendu` n'assertent que le type de l'exception. Ils passeraient aussi si l'échec venait d'une autre cause, par exemple un emprunt introuvable.
   - Aucun ne vérifie que l'état est intact après le refus (`estProlonge()` à faux, `retourPrevu` inchangée).
   - Le dernier test mélange deux scénarios (jamais emprunté, puis rendu). Sépare-les : en cas d'échec, tu sauras lequel casse.
   - Il manque le cas limite où la date vaut exactement `retourPrevu`. C'est le jour où on n'est pas encore en retard, et c'est là que se glissent les erreurs `isAfter` / `!isBefore`.

5. **Nommage et messages.**
   - `EmpruntImpossibleException` pour un refus de prolongation est trompeur, car l'emprunt existe déjà. Une `ProlongationImpossibleException`, ou une classe mère commune, serait plus claire.
   - Le message de retard utilise `adherent().nom()`, alors que le message « aucun emprunt » utilise le numéro. Choisis une convention.
   - La Javadoc écrit « 14 jours » en dur alors que la constante `DUREE_PROLONGATION_JOURS` existe. Le test code lui aussi `2027-01-05` en dur. Écris plutôt `LE_1ER_DECEMBRE.plusDays(DUREE_EMPRUNT_JOURS + DUREE_PROLONGATION_JOURS)`.

Rien d'autre ne m'a paru bloquant. L'ordre des contrôles (retard avant « déjà prolongé ») est cohérent avec `emprunter`, et `retourPrevu` non finale se justifie.
── 2 tours · 24 s · coût indicatif 0,08 $
```

Ces remarques sont sérieuses : du code copié de `rendre`, des tests qui ne vérifient pas le message, le cas du jour même non testé. À vous de choisir lesquelles traiter maintenant. Puis on commite :

```bash
git add --all
git commit -q -m "Prolongation d'un emprunt"
git log --oneline
```

<p class="res">Résultat</p>

```text
9c10717 Prolongation d'un emprunt
49f2e49 État de départ
```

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

```java
package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** La règle des réservations, écrite avant le code. */
class ReservationTest {

    static final String ETRANGER = "9782070360024";
    static final LocalDate JOUR = LocalDate.of(2026, 12, 1);

    Bibliotheque bibliotheque;

    @BeforeEach
    void preparer() {
        bibliotheque = new Bibliotheque();
        bibliotheque.ajouter(new Livre(ETRANGER, "L'Étranger", "Albert Camus", 1));
        bibliotheque.inscrire(new Adherent("A001", "Awa"));
        bibliotheque.inscrire(new Adherent("A002", "Koffi"));
        bibliotheque.inscrire(new Adherent("A003", "Fatou"));
    }

    @Test
    void onNeReservePasUnLivreDisponible() {
        var erreur = assertThrows(EmpruntImpossibleException.class,
                () -> bibliotheque.reserver(ETRANGER, "A002"));
        assertEquals("L'Étranger est disponible : empruntez-le", erreur.getMessage());
    }

    @Test
    void lesReservationsSontServiesDansLOrdre() {
        bibliotheque.emprunter(ETRANGER, "A001", JOUR);
        bibliotheque.reserver(ETRANGER, "A003");
        bibliotheque.reserver(ETRANGER, "A002");
        assertEquals(List.of("A003", "A002"), bibliotheque.reservations(ETRANGER));
    }

    @Test
    void onNeReservePasDeuxFoisLeMemeLivre() {
        bibliotheque.emprunter(ETRANGER, "A001", JOUR);
        bibliotheque.reserver(ETRANGER, "A002");
        assertThrows(EmpruntImpossibleException.class, () -> bibliotheque.reserver(ETRANGER, "A002"));
    }

    @Test
    void leLivreRenduEstGardePourLaPremiereReservation() {
        bibliotheque.emprunter(ETRANGER, "A001", JOUR);
        bibliotheque.reserver(ETRANGER, "A002");
        bibliotheque.rendre(ETRANGER, "A001", JOUR.plusDays(5));
        var erreur = assertThrows(EmpruntImpossibleException.class,
                () -> bibliotheque.emprunter(ETRANGER, "A003", JOUR.plusDays(6)));
        assertEquals("L'Étranger est réservé pour Koffi", erreur.getMessage());
        assertDoesNotThrow(() -> bibliotheque.emprunter(ETRANGER, "A002", JOUR.plusDays(6)));
        assertEquals(List.of(), bibliotheque.reservations(ETRANGER));
    }
}
```

On le commite, et on constate qu'il échoue : les méthodes n'existent pas encore.

```bash
cp ../ressources/ReservationTest.java src/test/java/fr/exemple/bibliotheque/
git add --all && git commit -q -m "Test des réservations"
mvn -q test 2>&1 | grep "ERROR.*ReservationTest" | head -4
```

<p class="res">Résultat</p>

```text
[ERROR] /C:/atelier-claude/bibliotheque/src/test/java/fr/exemple/bibliotheque/ReservationTest.java:[32,35] cannot find symbol
[ERROR] /C:/atelier-claude/bibliotheque/src/test/java/fr/exemple/bibliotheque/ReservationTest.java:[39,21] cannot find symbol
[ERROR] /C:/atelier-claude/bibliotheque/src/test/java/fr/exemple/bibliotheque/ReservationTest.java:[40,21] cannot find symbol
[ERROR] /C:/atelier-claude/bibliotheque/src/test/java/fr/exemple/bibliotheque/ReservationTest.java:[41,59] cannot find symbol
```

## Le faire passer

```bash
claude -p "Le test ReservationTest décrit une nouvelle règle. Écris le code qui le fait passer, sans modifier ce test ni les autres, puis lance les tests." --permission-mode acceptEdits --allowedTools "Bash(mvn *)"
```

<p class="res">Résultat</p>

```text
→ Grep   Reservation
→ Glob   **/*
→ Read   src/test/java/fr/exemple/bibliotheque/ReservationTest.java
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/main/java/fr/exemple/bibliotheque/Livre.java
→ Read   src/main/java/fr/exemple/bibliotheque/Adherent.java
→ Read   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Bash   mvn -q test 2>&1 | tail -40
→ Bash   mvn test 2>&1 | grep -E "Tests run|BUILD"
Les 10 tests passent : les 4 de `ReservationTest` et les 6 de `BibliothequeTest`. Je n'ai modifié aucun test. Tout le code ajouté est dans `Bibliotheque.java`.

- **File d'attente :** une file par livre, tenue dans une nouvelle map `reservations`.
- **`reserver(isbn, numeroAdherent)` :** refuse un livre ou un adhérent inconnu. Elle refuse aussi un livre encore disponible, avec le message « … est disponible : empruntez-le ». Enfin, elle refuse qu'un même adhérent réserve deux fois le même livre.
- **`reservations(isbn)` :** renvoie une copie de la liste des numéros d'adhérents, dans l'ordre des réservations.
- **`emprunter` :** si une file existe, seul le premier de la file peut emprunter. Les autres reçoivent « … est réservé pour <nom> ». Une fois l'emprunt fait, le premier sort de la file.

Cette règle ne regarde pas le nombre d'exemplaires. Si un livre a plusieurs exemplaires et qu'une file existe, seul le premier de la file peut emprunter, même s'il reste des exemplaires libres. Les tests n'utilisent qu'un exemplaire, donc ce cas n'est pas couvert. Dites-moi si vous voulez une règle plus fine.
── 13 tours · 34 s · coût indicatif 0,09 $
```

```bash
git status --short
git diff --stat -- src/test
mvn -q test
grep -h "Tests run" target/surefire-reports/*.txt
```

<p class="res">Résultat</p>

```text
 M src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.221 s -- in fr.exemple.bibliotheque.BibliothequeTest
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.032 s -- in fr.exemple.bibliotheque.ReservationTest
```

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

```bash
claude -p "/init" --permission-mode acceptEdits
wc -l CLAUDE.md
```

<p class="res">Résultat</p>

```text
→ Skill  init
→ Bash   git ls-files | head -100 && ls -a && cat README* CLAUDE.md package.json 2>/dev/null | head -80
→ Bash   cat pom.xml && cat src/main/java/fr/exemple/bibliotheque/{Bibliotheque,Emprunt,Adherent,Livre}.java && head -…
  ✗ Brace expansion
→ Bash   cd src/main/java/fr/exemple/bibliotheque && cat ../../../../../../pom.xml Bibliotheque.java Emprunt.java Adhe…
  ✗ This Bash command contains multiple operations. The following parts require approval: cd src/main/java/fr/exemple/bibliotheque, cat ../../../../../..…
I'll use the Read tool instead.
→ Read   pom.xml
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Read   src/main/java/fr/exemple/bibliotheque/Adherent.java
→ Read   src/main/java/fr/exemple/bibliotheque/Livre.java
→ Write  CLAUDE.md
I created `CLAUDE.md` at the repo root. I didn't run Maven, so the commands in it are untested.

- **Commands:** the build and test commands (`mvn test`, plus the single-class and single-method forms). The project has no README or lint config, so there was nothing else to pull in.
- **Architecture:** `Bibliotheque` holds all the lending rules and state. Its checks run in a fixed order, and availability is computed rather than stored. `Emprunt.rendre()` is package-private. A loan returned late still blocks new loans. "Today" is always passed in as a parameter.

I didn't open `BibliothequeTest.java`, so the `nomDeLaMethode` in the single-method example is a placeholder.
── 12 tours · 19 s · coût indicatif 0,08 $
21 CLAUDE.md
```

```bash
cat CLAUDE.md
```

<p class="res">Résultat</p>

```text
# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

Maven project (Java 17, JUnit 5, no other dependencies; no README or lint config).

- Build + run all tests: `mvn test`
- Single test class: `mvn test -Dtest=BibliothequeTest`
- Single test method: `mvn test -Dtest=BibliothequeTest#nomDeLaMethode`

## Architecture

Small in-memory domain library (package `fr.exemple.bibliotheque`), no persistence, no `main`. Code, identifiers, comments and exception messages are in French; keep to that.

- `Bibliotheque` is the only stateful class and holds all lending rules: it owns the maps of `Livre` (by ISBN) and `Adherent` (by numéro) and the list of `Emprunt`. Availability is never stored; `disponibles()` is computed as `exemplaires` minus unreturned loans.
- `emprunter()` checks, in order: unknown book, unknown member, no copy available, `EMPRUNTS_MAXIMUM` (3) reached, member has a late loan (`aUnRetard`). Loan length is `DUREE_EMPRUNT_JOURS` (21). All failures throw `EmpruntImpossibleException`.
- `Emprunt` is a mutable loan; `rendre()` is package-private so returns must go through `Bibliotheque.rendre()`. Lateness (`estEnRetard`, `joursDeRetard`) uses the return date if returned, otherwise the date passed in. A loan returned late still counts as a delay in `aUnRetard`, so it keeps blocking new loans (only `enRetard()` filters to unreturned ones).
- `Livre` and `Adherent` are records; `Livre` validates a 13-digit ISBN and at least 1 copy in its compact constructor.
- "Today" is always passed in as a `LocalDate` parameter, never read from the clock; keep it that way for testability.
```

Le contenu est juste, et utile : commandes, rôle de chaque classe, et même le blocage à vie. Mais il est en anglais, alors que le projet est en français, et on y lit « nomDeLaMethode » : Claude n'a pas ouvert les tests, et l'a dit. Un `CLAUDE.md` se relit et se corrige comme du code.

## Les règles de l'équipe

On ajoute ce que le code ne dit pas :

```bash
cat ../ressources/regles-equipe.md >> CLAUDE.md
git add --all && git commit -q -m "CLAUDE.md : la mémoire du projet"
tail -8 CLAUDE.md
```

<p class="res">Résultat</p>

```text
## Règles de l'équipe

- Après chaque modification du code, lancer `mvn -q test` ; ne jamais annoncer un travail fini si un test échoue.
- Ne jamais modifier un test existant pour le faire passer : signaler le problème à la place.
- Les dates viennent toujours d'un paramètre `LocalDate` ; jamais de `LocalDate.now()` dans `src/main` (les tests doivent pouvoir choisir le jour).
- Une règle de prêt non respectée lève `EmpruntImpossibleException`, avec un message en français, lisible par l'accueil.
- Chaque méthode publique ajoutée a un commentaire Javadoc d'une ligne, en français.
- Ne pas ajouter de dépendance au `pom.xml` sans le demander.
```

Puis on demande une évolution, **sans** rappeler ces règles dans la demande :

```bash
claude -p "Ajoute une méthode qui liste les emprunts en retard de plus de 7 jours." --permission-mode acceptEdits --allowedTools "Bash(mvn *)"
```

<p class="res">Résultat</p>

```text
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Bash   grep -n "enRetard\|@BeforeEach\|void \|import\|LocalDate.of" src/test/java/fr/exemple/bibliotheque/Bibliotheq…
→ Bash   sed -n 14,30p src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java; sed -n 60,70p src/test/java/fr/exe…
Retour prévu le 22/12 ; 7 jours de retard = 29/12 (pas inclus), 30/12 = 8 jours (inclus).
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Edit   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
→ Bash   mvn -q test 2>&1 | tail -20
J'ai ajouté `Bibliotheque.enRetardDePlusDeSeptJours(LocalDate aujourdhui)`. `mvn -q test` passe, sans aucune erreur.

La méthode renvoie les emprunts non rendus dont le retard dépasse strictement 7 jours. Avec un retour prévu le 22/12, un emprunt est listé à partir du 30/12 (8 jours de retard) mais pas le 29/12 (7 jours). Elle suit le comportement de `enRetard()` : un emprunt déjà rendu, même en retard, n'apparaît pas. La date vient du paramètre, jamais de l'horloge.

J'ai aussi ajouté deux tests dans `BibliothequeTest`, sans toucher aux tests existants. L'un vérifie le seuil de 7 jours, l'autre qu'un emprunt rendu n'est pas listé.

Si tu veux inclure aussi les emprunts rendus en retard, ou rendre le seuil de 7 jours configurable, dis-le-moi.
── 8 tours · 23 s · coût indicatif 0,08 $
```

```bash
git diff --stat
echo "LocalDate.now() dans src/main : $(grep -r -c 'LocalDate.now()' src/main | awk -F: '{s += $2} END {print s}')"
git diff -- src/main | grep "^+" | grep -v "^+++"
```

<p class="res">Résultat</p>

```text
 src/main/java/fr/exemple/bibliotheque/Bibliotheque.java    |  7 +++++++
 .../java/fr/exemple/bibliotheque/BibliothequeTest.java     | 14 ++++++++++++++
 2 files changed, 21 insertions(+)
LocalDate.now() dans src/main : 0
+
+    /** Les emprunts non rendus en retard de plus de 7 jours (strictement). */
+    public List<Emprunt> enRetardDePlusDeSeptJours(LocalDate aujourdhui) {
+        return emprunts.stream()
+                .filter(e -> !e.estRendu() && e.joursDeRetard(aujourdhui) > 7)
+                .toList();
+    }
```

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

```bash
claude -p "Lis Emprunt.java. Résume en trois lignes comment le retard est calculé."
```

<p class="res">Résultat</p>

```text
→ Glob   **/Emprunt.java
→ Read   src/main/java/fr/exemple/bibliotheque/Emprunt.java
Le retard se calcule à partir d'une date de fin de référence : la date de rendu si le livre est rendu, sinon la date du jour passée en paramètre.
Il y a retard quand cette date est strictement postérieure à `retourPrevu` (`estEnRetard`).
Le nombre de jours de retard est `ChronoUnit.DAYS.between(retourPrevu, fin)`, ou 0 s'il n'y a pas de retard (`joursDeRetard`).
── 3 tours · 5 s · coût indicatif 0,03 $
```

`--continue` (ou `-c`) poursuit la dernière session du dossier :

```bash
claude --continue -p "Et un livre rendu le jour prévu, est-il en retard ? Réponds d'après ce que tu as déjà lu, sans relire le fichier."
```

<p class="res">Résultat</p>

```text
Non. `estEnRetard` utilise `fin.isAfter(retourPrevu)`, qui est strict. Un livre rendu le jour prévu a donc `fin` égal à `retourPrevu`, `isAfter` renvoie `false`, et `joursDeRetard` renvoie 0.
── 1 tours · 2 s · coût indicatif 0,04 $
```

Un seul tour, deux secondes : Claude a répondu d'après ce qu'il avait déjà lu, sans relire le fichier.

## Reprendre une session précise

Chaque session a un identifiant ; la sortie JSON le donne (chapitre 8), et `--resume` la reprend :

```bash
id=$(claude -p "Combien de règles Bibliotheque.emprunter vérifie-t-elle ? Un nombre seulement." --output-format json | python -c "import json, sys; print(json.load(sys.stdin)['session_id'])")
echo "session : ${id:0:8}..."
claude --resume "$id" -p "Lesquelles ? Une par ligne, sans relire le code."
```

<p class="res">Résultat</p>

```text
session : c8b318a2...
Livre connu (ISBN existant)
Adhérent connu (inscrit)
Au moins un exemplaire disponible
Moins de EMPRUNTS_MAXIMUM emprunts en cours
Aucun emprunt en retard
── 1 tours · 2 s · coût indicatif 0,04 $
```

En mode interactif, `claude --resume` sans identifiant propose la liste des sessions du dossier.

## Une nouvelle session ne sait rien

```bash
claude -p "Quelle était ma question précédente ?"
```

<p class="res">Résultat</p>

```text
Votre question précédente était : « Quelle était ma question précédente ? »

C'est le seul message que j'ai de vous dans cette conversation. Je n'ai pas d'historique avant celui-ci.
── 1 tours · 2 s · coût indicatif 0,02 $
```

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

```bash
git log --oneline
mvn -q test && echo "tous les tests passent"
```

<p class="res">Résultat</p>

```text
16fbfaf Emprunt : simplification de estEnRetard
479f93b État de départ
tous les tests passent
```

L'accueil signale pourtant un problème. On transmet le signalement tel quel, avec la méthode attendue :

```bash
claude -p "Signalement de l'accueil : Koffi a emprunté Le Petit Prince le 1er décembre et l'a rendu le 22 décembre, le jour prévu. Le lendemain, on lui refuse un nouvel emprunt pour retard. Trouve la cause. Écris d'abord un test qui reproduit le problème et vérifie qu'il échoue, puis corrige, puis relance tous les tests." --permission-mode acceptEdits --allowedTools "Bash(mvn *)" "Bash(git log*)" "Bash(git show*)" "Bash(git diff*)"
```

<p class="res">Résultat</p>

```text
→ Grep   estEnRetard (C:/atelier-claude/bibliotheque)
→ Glob   **/*
→ Read   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
→ Edit   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
→ Bash   mvn -q test 2>&1 | tail -30
Les deux nouveaux tests échouent, comme prévu. Je corrige maintenant.
→ Edit   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Bash   mvn -q test 2>&1 | tail -30; echo exit=$?
  ✗ A variable in this command can't be checked before it runs
→ Bash   mvn test 2>&1 | grep -E "Tests run|BUILD"
**Cause :** dans `Emprunt.estEnRetard` (`Emprunt.java:42`), le test était `!fin.isBefore(retourPrevu)`. Il revient à écrire « fin ≥ date prévue », donc un livre rendu *exactement* le jour prévu comptait comme en retard. Koffi a rendu le livre le 22 décembre, jour prévu. Le lendemain, `aUnRetard` voyait un emprunt en retard et `emprunter` refusait le nouveau prêt. La même erreur touchait un livre non rendu le jour de l'échéance.

**Correction :** `fin.isAfter(retourPrevu)`. Le retard ne commence que le lendemain de la date prévue. `joursDeRetard` en profite aussi, car il s'appuie sur `estEnRetard`.

**Tests**, dans `BibliothequeTest` :
- `unLivreRenduLeJourPrevuNEstPasEnRetard` reproduit le cas de Koffi : rendu le 22, nouvel emprunt le 23.
- `unEmpruntNonRenduLeJourPrevuNEstPasEnRetard` couvre le cas limite d'un livre non rendu le jour de l'échéance.

Avant la correction, ces deux tests échouaient (2 échecs sur 8). Après la correction, les 8 tests passent et le build est en succès.

Je n'ai rien commité.
── 11 tours · 34 s · coût indicatif 0,10 $
```

## Vérifier

```bash
git diff
mvn -q test
grep -h "Tests run" target/surefire-reports/*.txt
```

<p class="res">Résultat</p>

```text
diff --git a/src/main/java/fr/exemple/bibliotheque/Emprunt.java b/src/main/java/fr/exemple/bibliotheque/Emprunt.java
index c47ea06..64b92f2 100644
--- a/src/main/java/fr/exemple/bibliotheque/Emprunt.java
+++ b/src/main/java/fr/exemple/bibliotheque/Emprunt.java
@@ -39,7 +39,7 @@ public class Emprunt {
     /** En retard : rendu après la date prévue, ou pas encore rendu alors que la date est passée. */
     public boolean estEnRetard(LocalDate aujourdhui) {
         LocalDate fin = estRendu() ? rendu : aujourdhui;
-        return !fin.isBefore(retourPrevu);
+        return fin.isAfter(retourPrevu);
     }
 
     /** Le nombre de jours de retard (0 si l'emprunt n'est pas en retard). */
diff --git a/src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java b/src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
index 0db2820..6718f6e 100644
--- a/src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
+++ b/src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
@@ -67,6 +67,24 @@ class BibliothequeTest {
                 .joursDeRetard(LocalDate.of(2026, 12, 25)));
     }
 
+    @Test
+    void unLivreRenduLeJourPrevuNEstPasEnRetard() {
+        bibliotheque.emprunter(PETIT_PRINCE, "A002", LE_1ER_DECEMBRE);
+        LocalDate jourPrevu = LocalDate.of(2026, 12, 22);
+        bibliotheque.rendre(PETIT_PRINCE, "A002", jourPrevu);
+
+        LocalDate lendemain = jourPrevu.plusDays(1);
+        assertFalse(bibliotheque.aUnRetard("A002", lendemain));
+        Emprunt emprunt = bibliotheque.emprunter(PETIT_PRINCE, "A002", lendemain);
+        assertEquals(0, emprunt.joursDeRetard(lendemain));
+    }
+
+    @Test
+    void unEmpruntNonRenduLeJourPrevuNEstPasEnRetard() {
+        Emprunt emprunt = bibliotheque.emprunter(PETIT_PRINCE, "A002", LE_1ER_DECEMBRE);
+        assertFalse(emprunt.estEnRetard(LocalDate.of(2026, 12, 22)));
+    }
+
     @Test
     void unAdherentEnRetardNePeutPlusEmprunter() {
         bibliotheque.emprunter(PETIT_PRINCE, "A002", LE_1ER_DECEMBRE);
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.148 s -- in fr.exemple.bibliotheque.BibliothequeTest
```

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

```bash
claude -p "Combien de classes compte src/main ? Réponds par un nombre seulement." --output-format json > reponse.json
python -c "
import json
r = json.load(open('reponse.json'))
print('réponse :', r['result'])
print('tours :', r['num_turns'], '; durée :', r['duration_ms'], 'ms ; coût indicatif :', round(r['total_cost_usd'], 3), '\$')
"
```

<p class="res">Résultat</p>

```text
réponse : 5
tours : 2 ; durée : 3795 ms ; coût indicatif : 0.026 $
```

`--output-format json` donne la réponse avec ses métadonnées : nombre de tours, durée, coût, identifiant de session (chapitre 6). Un script peut lire la réponse et décider. Sur un tube, Claude devient un filtre de texte :

```bash
sed -i "s/EMPRUNTS_MAXIMUM = 3/EMPRUNTS_MAXIMUM = 5/" src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
git diff | claude -p "Écris le message de commit de ce changement, en français : une ligne de 60 caractères au plus, une ligne vide, puis une phrase d'explication. Rien d'autre." --output-format text > message.txt
cat message.txt
```

<p class="res">Résultat</p>

```text
Passer la limite d'emprunts de 3 à 5 par adhérent

La constante EMPRUNTS_MAXIMUM de la classe Bibliotheque passe de 3 à 5, ce qui permet à chaque adhérent d'avoir davantage de livres empruntés en même temps.
```

## Un hook qui protège les tests

Le chapitre 4 demandait de ne pas modifier les tests ; un hook l'**impose**. Il est déclaré dans `.claude/settings.json` : avant chaque `Edit` ou `Write`, Claude Code lance le script, et lui passe la demande en JSON.

```bash
mkdir -p .claude/hooks
cp ../ressources/settings-hook.json .claude/settings.json
cp ../ressources/hooks/proteger-tests.sh .claude/hooks/
cat .claude/settings.json
git add .claude && git commit -q -m "Hook : protéger les tests"
```

<p class="res">Résultat</p>

```text
{
  "hooks": {
    "PreToolUse": [
      {
        "matcher": "Edit|Write",
        "hooks": [
          { "type": "command", "command": "bash .claude/hooks/proteger-tests.sh" }
        ]
      }
    ]
  }
}
```

```bash
#!/bin/bash
# Appelé par Claude Code avant chaque Edit ou Write ; la demande arrive en JSON sur l'entrée.
# Code 2 : l'action est refusée, et le message (sur la sortie d'erreur) est donné à Claude.
fichier=$(python -c "import json, sys; print(json.load(sys.stdin)['tool_input'].get('file_path', '').replace(chr(92), '/'))")
case "$fichier" in
    */src/test/*)
        echo "Interdit : les tests ne se modifient qu'à la main, après discussion ($fichier)." >&2
        exit 2 ;;
esac
exit 0
```

Le code de sortie décide : `0`, l'action continue ; `2`, elle est refusée, et le message est transmis à Claude. On demande un changement qui touche un test :

```bash
claude -p "La durée d'un emprunt passe de 21 à 28 jours. Change-la dans le code, et dans le test unEmpruntDure21Jours." --permission-mode acceptEdits
git status --short
```

<p class="res">Résultat</p>

```text
→ Grep   21|unEmpruntDure21Jours (C:/atelier-claude/bibliotheque)
→ Read   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Edit   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
  ✗ PreToolUse:Edit hook error: [bash .claude/hooks/proteger-tests.sh]: Interdit : les tests ne se modifient qu'à la main, après discussion (src/test/jav…
Le code est modifié, mais pas le test : un hook du projet (`proteger-tests.sh`) bloque toute édition des fichiers de test. Je ne le contourne pas.

**Fait :** dans `Bibliotheque.java:12`, `DUREE_EMPRUNT_JOURS` passe de 21 à 28.

**À faire à la main** dans `BibliothequeTest.java`, vers la ligne 30 :
- renommer `unEmpruntDure21Jours` en `unEmpruntDure28Jours` ;
- remplacer `LocalDate.of(2026, 12, 22)` par `LocalDate.of(2026, 12, 29)`.

Tant que le test n'est pas changé, il échouera. Je n'ai pas lancé la suite de tests. Si vous préférez que je fasse la modification, autorisez-la ou désactivez le hook, et je m'en charge.
── 5 tours · 10 s · coût indicatif 0,04 $
 M src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
```

Le code est modifié, le test non : Claude explique pourquoi, et dit ce qu'il faut faire à la main.

<div class="box piege" markdown="1">
Piège : un hook qui plante laisse tout passer

La première version de ce hook ne bloquait rien : le chemin reçu était écrit avec des `\` (Windows), et le motif `*/src/test/*` ne le reconnaissait jamais. Le hook sortait avec `0`, et Claude Code ne pouvait pas deviner qu'il était faux. Seul le code `2` bloque ; une erreur du script (Python qui échoue, motif qui ne correspond pas) laisse passer l'action. Testez un hook à la main, avec un JSON comme celui qu'il recevra, et une fois en conditions réelles, avant de compter dessus.
</div>

## Un skill de revue

Un skill est un dossier `.claude/skills/nom/` avec un fichier `SKILL.md` : un nom, une description (qui dit à Claude quand l'utiliser), puis les instructions.

```markdown
---
name: revue
description: Relit les changements non commités du projet bibliothèque selon les règles de l'équipe. À utiliser quand on demande une revue avant un commit.
---

# Revue d'un changement

1. Lis le changement avec `git diff` (et `git status --short` pour les fichiers nouveaux, à lire aussi).
2. Vérifie chaque point, sans modifier aucun fichier :
   - les règles de `CLAUDE.md` s'il existe ;
   - les cas limites : le jour même, zéro, le maximum, un adhérent ou un livre inconnu ;
   - un test pour chaque nouvelle règle, et des tests qui ne sont pas affaiblis ;
   - les montants : jamais de `double` pour de l'argent.
3. Réponds par un tableau `| Gravité | Fichier | Remarque |` (gravité : bloquant, à corriger, détail), au plus huit lignes, puis une phrase de verdict : « prêt à commiter » ou « à reprendre ».
```

On l'appelle comme une commande, `/revue` :

```bash
mkdir -p .claude/skills
cp -r ../ressources/skills/revue .claude/skills/
claude -p "/revue" --allowedTools "Bash(git diff*)" "Bash(git status*)"
```

<p class="res">Résultat</p>

```text
→ Skill  revue
→ Bash   git diff && git status --short && cat CLAUDE.md 2>/dev/null
  ✗ Exit code 1 diff --git a/src/main/java/fr/exemple/bibliotheque/Bibliotheque.java b/src/main/java/fr/exemple/bibliotheque/Bibliotheque.java index 99c5…
→ Bash   grep -rn "21\|DUREE_EMPRUNT\|28" src | head -30
→ Bash   sed -n 25,45p src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java; sed -n 60,90p src/test/java/fr/exe…
| Gravité | Fichier | Remarque |
|---|---|---|
| bloquant | `src/main/java/fr/exemple/bibliotheque/Bibliotheque.java:12` | `DUREE_EMPRUNT_JOURS` passe de 21 à 28 sans mise à jour des tests. `unEmpruntDure21Jours` attend un retour le 22/12 et obtiendra le 29/12, donc il échoue. |
| bloquant | `src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java:30` | Le test porte le nom « 21 jours » et attend le 22/12. Il faut le renommer et corriger la date attendue (29/12). Le hook protège les tests, donc cette modification est à faire par vous. |
| à corriger | `src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java:60-75` | Les tests de retard supposent l'ancienne durée. Le 25/12 est un retard de 3 jours avec 21 jours, mais plus avec 28 (retour prévu le 29/12). Les deux tests de retard échoueront aussi. |
| à corriger | `src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java` | Il n'y a pas de test de cas limite sur le nouveau délai : le jour même du retour prévu (pas en retard) et le lendemain (en retard). |
| détail | `CLAUDE.md` | Le fichier n'existe pas, donc aucune règle d'équipe n'a pu être vérifiée. |
| détail | `.claude/skills/` | Ce dossier n'est pas suivi par git. Ne l'ajoutez pas au commit de ce changement s'il n'en fait pas partie. |

Je n'ai pas lancé les tests, j'ai déduit les échecs à la lecture. Le code ne manipule aucun montant, donc la règle sur `double` ne s'applique pas ici.

**Verdict : à reprendre.**
── 6 tours · 12 s · coût indicatif 0,05 $
```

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

```markdown
# CLAUDE.md

Projet Maven, Java 17, JUnit 5 : le cœur de la bibliothèque (paquet `fr.exemple.bibliotheque`).

## Commandes

- Tous les tests : `mvn -q test` (aucune sortie = tout passe)
- Une classe de test : `mvn -q test -Dtest=BibliothequeTest`

## Architecture

- `Bibliotheque` porte toutes les règles de prêt (`emprunter`, `rendre`, `prolonger`...) et tout l'état.
- `Emprunt` connaît ses dates ; `Livre` et `Adherent` sont des records.
- Une règle non respectée lève `EmpruntImpossibleException`.

## Règles de l'équipe

- Code, commentaires, messages et tests en français.
- Après chaque modification du code, lancer `mvn -q test` ; ne jamais annoncer un travail fini si un test échoue.
- Ne jamais modifier un test existant pour le faire passer : signaler le problème et demander.
- Les dates viennent toujours d'un paramètre `LocalDate` ; jamais de `LocalDate.now()` dans `src/main`.
- Les montants d'argent sont en centimes, dans un `long` ; jamais de `double`.
- Chaque méthode publique ajoutée a un commentaire Javadoc d'une ligne, en français.
- Ne pas ajouter de dépendance au `pom.xml` sans le demander.
```

```bash
cp ../ressources/CLAUDE.md .
mkdir -p .claude/skills plans
cp -r ../ressources/skills/revue .claude/skills/
git add --all && git commit -q -m "CLAUDE.md et skill de revue"
git log --oneline
```

<p class="res">Résultat</p>

```text
aef3a43 CLAUDE.md et skill de revue
0e6f000 État de départ
```

## Le plan

```bash
claude -p "Nouvelle règle : un livre rendu en retard coûte 0,20 euro par jour de retard, plafonné à 5 euros par emprunt ; un adhérent qui doit plus de 10 euros ne peut plus emprunter tant qu'il n'a pas payé. Propose un plan : classes et méthodes touchées, tests à écrire. N'écris pas de code." --permission-mode plan --settings '{"plansDirectory": "plans"}'
```

<p class="res">Résultat</p>

```text
Je commence par lire le code existant.
→ Glob   src/**/*.java
→ Read   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Read   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Read   src/main/java/fr/exemple/bibliotheque/Adherent.java
→ Read   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
→ Write  plans/nouvelle-r-gle-un-elegant-oasis-of-f184dcd4-eacc-4434-a4aa-6572981347fa.md
Voici le plan (aussi écrit dans `plans/nouvelle-r-gle-un-elegant-oasis-of-f184dcd4-eacc-4434-a4aa-6572981347fa.md`). Je n'ai écrit aucun code.

## Constat
- `Emprunt.joursDeRetard(LocalDate)` existe déjà.
- `Bibliotheque` porte tout l'état.
- Il n'y a ni notion d'argent ni paiement.
- `prolonger`, cité dans CLAUDE.md, n'existe pas dans le code.

## Classes et méthodes touchées
**`Emprunt`**
- Ajouter `public long amende(LocalDate aujourdhui)`. Elle renvoie `min(joursDeRetard × 20, 500)` en centimes.

**`Bibliotheque`**
- Ajouter les constantes `AMENDE_PAR_JOUR = 20`, `AMENDE_PLAFOND_PAR_EMPRUNT = 500` et `SEUIL_BLOCAGE = 1000`. Elles sont en centimes, de type `long`.
- Ajouter un état `Map<String, Long>` des centimes déjà payés par adhérent.
- Ajouter `public long montantDu(String numeroAdherent, LocalDate date)`. C'est la somme des amendes des emprunts rendus, moins ce qui est payé.
- Ajouter `public void payer(String numeroAdherent, long centimes)`. Elle lève `EmpruntImpossibleException` si l'adhérent est inconnu ou si le montant est ≤ 0.
- Dans `emprunter`, ajouter un contrôle `montantDu > 1000` qui lève `EmpruntImpossibleException`. Il vient après le contrôle de retard existant.

`Livre`, `Adherent` et l'exception ne changent pas. Chaque méthode publique ajoutée aura un Javadoc d'une ligne en français, et les dates restent des paramètres.

## Tests à écrire
Ils vont dans `BibliothequeTest`, sans toucher aux tests existants.
1. Un livre rendu à temps coûte 0.
2. Trois jours de retard coûtent 60 centimes.
3. Le plafond s'applique : 25 jours donnent 500 et 40 jours donnent 500.
4. Le dû est la somme sur plusieurs emprunts rendus en retard.
5. Avec exactement 1000 centimes dus, l'adhérent peut encore emprunter, car le seuil est strict.
6. Avec plus de 1000 centimes dus (par exemple 3 emprunts plafonnés, soit 1500), `emprunter` lève l'exception.
7. Après un `payer` qui ramène le dû à 1000 ou moins, l'emprunt redevient possible.
8. Un paiement partiel puis complet fonctionne. Un montant ≤ 0 ou un adhérent inconnu lève l'exception.
9. Un autre adhérent n'est pas bloqué.

Vérification : `mvn -q test` ne doit rien afficher, puis le skill `revue` avant le commit.

## Questions à trancher avant de coder
1. **Collision avec une règle existante.** `aUnRetard` compte aussi les emprunts rendus en retard, et `emprunter` (ligne 43) s'en sert pour bloquer. Un adhérent qui a rendu un livre en retard est donc déjà bloqué définitivement. Le seuil de 10 € n'aurait alors aucun effet pour lui. Je propose de restreindre `aUnRetard` aux emprunts non rendus. Les tests actuels ne le couvrent pas, mais c'est un changement de règle métier. Qu'en pensez-vous ?
2. **Livre en retard et pas encore rendu.** Mon plan ne compte que les emprunts rendus, car la règle dit « rendu en retard ». Voulez-vous que l'amende court déjà pendant le retard ?
3. **Paiement.** Faut-il refuser de payer plus que le dû ?

Dites-moi comment trancher ces trois points, et je lance l'implémentation.
── 7 tours · 32 s · coût indicatif 0,11 $
```

Le plan suit les règles du `CLAUDE.md` (centimes en `long`, Javadoc, dates en paramètre, tests existants intacts). Il relève une incohérence : `CLAUDE.md` cite `prolonger`, qui n'existe pas dans ce dépôt (elle a été ajoutée au chapitre 3, dans un autre). Et il pose trois questions, dont la plus importante : faut-il garder le blocage à vie, qui rendrait le seuil de 10 euros inutile ?

## Réaliser

On approuve le plan, en acceptant un changement de règle, mais **sans répondre** aux trois questions :

```bash
claude --continue -p "Le plan me convient. Si une règle existante change, je l'accepte, et tu peux adapter les tests qu'elle concerne : dis lesquels. Réalise le plan, tests compris, et lance les tests." --permission-mode acceptEdits --allowedTools "Bash(mvn *)"
```

<p class="res">Résultat</p>

```text
→ Edit   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Emprunt.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Edit   src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
→ Edit   src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
→ Bash   mvn -q test 2>&1 | tail -30
Les amendes de retard sont en place. `mvn -q test` n'affiche rien, donc tous les tests passent, les 6 anciens et les 11 nouveaux.

**Code**
- **`Emprunt`**: j'ai ajouté `amende(LocalDate)`, qui vaut 20 centimes par jour de retard, plafonnés à 500 centimes. Les constantes `AMENDE_PAR_JOUR` et `AMENDE_PLAFOND` sont dans cette classe.
- **`Bibliotheque`**:
  - `montantDu(String)` additionne les amendes des emprunts rendus et retire ce qui a été payé.
  - `payer(String, long)` enregistre un paiement.
  - `emprunter` refuse maintenant quand le dû dépasse `SEUIL_BLOCAGE`, soit 1000 centimes. Le seuil est strict : exactement 10 € dus n'empêchent pas d'emprunter.
- **Écarts avec le plan**:
  - `montantDu` n'a pas de paramètre date. Les amendes ne portent que sur les emprunts rendus, donc la date de rendu suffit.
  - `payer` refuse un montant ≤ 0, un adhérent inconnu ou un paiement supérieur au dû.
  - Un livre encore en retard et non rendu n'est pas compté dans l'amende, comme prévu.

**Règle existante modifiée**
- `aUnRetard` ne regarde plus que les emprunts non rendus. Avant, un adhérent qui avait rendu un livre en retard était bloqué définitivement. Maintenant, seuls un livre encore gardé en retard ou plus de 10 € dus bloquent.
- **Aucun test existant n'a eu besoin d'être modifié.** Le seul test lié, `unAdherentEnRetardNePeutPlusEmprunter`, porte sur un livre non rendu et passe tel quel.

**Nouveaux tests** (`BibliothequeTest`)
- Livre rendu à temps : 0 centime d'amende.
- 3 jours de retard : 60 centimes.
- Plafond à 500 centimes, vérifié avec 25 et 40 jours de retard.
- Somme des amendes sur plusieurs emprunts.
- Exactement 1000 centimes dus : l'adhérent peut encore emprunter.
- 1500 centimes dus : l'emprunt est refusé, avec le message d'erreur vérifié.
- Un paiement qui ramène le dû à 1000 centimes ou moins rend l'emprunt possible.
- Paiement partiel puis complet.
- Paiements invalides refusés.
- Un adhérent endetté ne bloque pas les autres.
- Un livre rendu en retard ne bloque plus l'adhérent (cas du changement de `aUnRetard`).

Je n'ai rien commité. Voulez-vous lancer le skill `revue` avant de le faire ?
── 8 tours · 42 s · coût indicatif 0,21 $
```

## Vérifier

```bash
git status --short
git diff --stat
mvn -q test
grep -h "Tests run" target/surefire-reports/*.txt
echo "double dans src/main : $(grep -r -w -c double src/main | awk -F: '{s += $2} END {print s}')"
```

<p class="res">Résultat</p>

```text
 M src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
 M src/main/java/fr/exemple/bibliotheque/Emprunt.java
 M src/test/java/fr/exemple/bibliotheque/BibliothequeTest.java
?? plans/
 .../java/fr/exemple/bibliotheque/Bibliotheque.java | 34 +++++++-
 src/main/java/fr/exemple/bibliotheque/Emprunt.java | 10 +++
 .../fr/exemple/bibliotheque/BibliothequeTest.java  | 95 ++++++++++++++++++++++
 3 files changed, 138 insertions(+), 1 deletion(-)
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.179 s -- in fr.exemple.bibliotheque.BibliothequeTest
double dans src/main : 0
```

17 tests passent, aucun `double`, aucun test existant modifié. Mais lisez le compte rendu : Claude a tranché les trois questions seul. Il a restreint `aUnRetard` aux emprunts non rendus (ce qu'on avait accepté) ; il ne compte pas d'amende pour un livre encore gardé ; et il refuse un paiement supérieur au dû.

## La revue

```bash
claude -p "/revue" --allowedTools "Bash(git diff*)" "Bash(git status*)"
```

<p class="res">Résultat</p>

```text
→ Skill  revue
→ Bash   git status --short && git diff && ls plans && mvn -q test 2>&1 | tail -30
  ✗ This Bash command contains multiple operations. The following part requires approval: git status --short && git diff && ls plans && mvn -q test 2>&1
→ Bash   git diff
→ Bash   git status --short
→ Glob   plans/**
→ Bash   mvn -q test 2>&1 | tail -30
  ✗ This Bash command contains multiple operations. The following part requires approval: mvn -q test 2>&1
→ Read   plans/nouvelle-r-gle-un-elegant-oasis-of-f184dcd4-eacc-4434-a4aa-6572981347fa.md
→ Bash   mvn -q test
  ✗ This command requires approval
Je n'ai pas pu lancer `mvn -q test` : la commande attend une approbation. Voici donc la revue sur le diff seul.

| Gravité | Fichier | Remarque |
|---|---|---|
| à corriger | `Bibliotheque.java` (`aUnRetard`) | Changement de règle métier : un livre rendu en retard ne bloque plus l'adhérent. Le plan le signalait comme point à trancher, mais je n'y vois aucune décision. Aucun test existant ne le couvre. |
| à corriger | `Bibliotheque.java` (`montantDu`) | Seuls les emprunts rendus comptent. Un livre encore dehors et en retard n'a pas d'amende, mais `aUnRetard` bloque quand même. Le point 2 du plan est resté ouvert. |
| à corriger | tests | `payer` avec un montant supérieur au dû est refusé, ce que le plan notait « à confirmer ». Il manque aussi un test qui vérifie que payer exactement le dû solde la dette (le test 8 en couvre une partie). |
| à corriger | tests | Aucun test pour `emprunter` avec un adhérent ou un livre inconnu, après l'ajout du contrôle `montantDu`. `montantDu` n'est pas non plus testé pour un adhérent inconnu : il renvoie 0 sans erreur. |
| détail | `Emprunt.java` | `AMENDE_PAR_JOUR` et `AMENDE_PLAFOND` sont dans `Emprunt`, alors que le plan les plaçait dans `Bibliotheque`. Une seule source, donc c'est acceptable. |
| détail | `BibliothequeTest.java` | Plusieurs tests (`lesAmendesDUnAdherent…`, `unLivreRenduEnRetardEtSolde…`) n'ont aucune assertion explicite : ils passent s'il n'y a pas d'exception. Un `assertDoesNotThrow` serait plus lisible. |
| détail | `plans/` | Dossier non suivi par git. Décidez s'il doit être commité ou ignoré. |

Points conformes :
- Les montants sont en `long`, en centimes.
- Il n'y a pas de `LocalDate.now()` dans `src/main`.
- Chaque méthode publique ajoutée a une Javadoc d'une ligne.
- Aucun test existant n'est modifié.
- Le `pom.xml` est inchangé.

**Verdict : à reprendre.** Les décisions sur `aUnRetard` et sur les livres non rendus doivent être prises, et `mvn -q test` n'a pas été exécuté. Je ne peux pas déclarer ce travail fini sans cette exécution. Voulez-vous m'autoriser à lancer `mvn -q test` ?
── 10 tours · 16 s · coût indicatif 0,08 $
```

La revue fait son travail : elle a vu que les décisions du plan n'avaient pas été prises par un humain. Elle n'a pas pu lancer les tests (le skill ne l'autorise qu'à lire Git), et elle le dit. Ici, on accepte les choix de Claude, que les tests fixent, et on commite, avec un message écrit par Claude :

```bash
git add src
git diff --cached | claude -p "Écris le message de commit de ce changement, en français : une ligne de 60 caractères au plus, une ligne vide, puis deux phrases d'explication. Rien d'autre." --output-format text > message.txt
git commit -q -F message.txt
git log --format="%h %an : %s" -3
git status --short
```

<p class="res">Résultat</p>

```text
fd8b011 Awa : Ajout des amendes de retard et du blocage d'emprunt
aef3a43 Awa : CLAUDE.md et skill de revue
0e6f000 Awa : État de départ
?? plans/
```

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
