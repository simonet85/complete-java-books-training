% Performance JVM
<style>
/* propre au tome Performance JVM : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.1pt; line-height: 1.28; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.3pt; line-height: 1.23; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
td:first-child code { white-space: nowrap; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Performance<br>JVM</div>
  <div class="s">JMH, allocation et GC, JFR, async-profiler,<br>Gatling, index de recherche et budget de performance</div>
  <div class="rule"></div>
  <div class="m">Java 17 · JMH 1.37 · JFR · async-profiler 4.6 · Gatling 3.13<br>Projet fil rouge : la bibliothèque, mesurée avant d'être optimisée</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingt-quatrième de la série. Les tomes précédents ont construit la bibliothèque, l'ont testée, conteneurisée, sécurisée, observée et instrumentée. Ce tome-ci pose une question différente : **va-t-elle assez vite, et comment le prouver ?** Mesurer une JVM n'est pas lancer un chronomètre autour d'une méthode. C'est isoler une hypothèse, choisir un outil adapté, répéter la mesure, lire le bruit et verrouiller le résultat par un budget.

Le fil rouge reste la bibliothèque, réduite ici à son cœur : un catalogue déterministe de 20 000 livres et un serveur HTTP minimal. Aucun framework ne s'interpose entre la mesure et le code mesuré. **JMH** compare deux recherches, **JFR** et **async-profiler** expliquent où partent le CPU et la mémoire, **Gatling** mesure la charge vue du client, quatre collecteurs de GC sont comparés, puis un script de budget refuse les régressions. Chaque chiffre du livre vient d'une commande exécutée et d'un fichier de `sorties/`.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Des mesures réelles, pas des mesures idéales

Toutes les commandes du livre ont été exécutées sur la même machine, et chaque bloc **Résultat** est leur sortie réelle : 7 tests passent, les 17 scripts de la campagne terminent avec le code 0, le budget valide 8 lignes sur 8, et sa version volontairement cassée échoue avec le code 1. Les durées JMH, les échantillons JFR et les centiles Gatling sont propres à cette machine. Le livre explique donc la **lecture** des chiffres, pas seulement leur valeur : une autre machine donnera d'autres nombres, mais les rapports et la méthode restent valables.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven 3.9, Python 3, Docker et Git Bash. Docker sert uniquement à exécuter async-profiler dans un conteneur Linux : le binaire de profilage est natif et ne fonctionne pas directement sous Windows. Une connexion Internet est nécessaire au premier lancement, pour télécharger les dépendances Maven, l'image Temurin et l'archive async-profiler. Le serveur écoute sur `127.0.0.1:8098`.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Mesurer juste</p>
<p><span class="n">1</span>L'atelier : mesurer avant d'optimiser</p>
<p><span class="n">2</span>JMH : une mesure qui résiste au bruit</p>
<p><span class="n">3</span>Allocation et collecte : où passe la mémoire</p>
<p class="tp-part">Observer la JVM</p>
<p><span class="n">4</span>JFR : le profileur embarqué</p>
<p><span class="n">5</span>async-profiler : la flamme et l'allocation</p>
<p><span class="n">6</span>Gatling : la charge vue du client</p>
<p class="tp-part">Améliorer et verrouiller</p>
<p><span class="n">7</span>Indexer la recherche : le même résultat, moins de travail</p>
<p><span class="n">8</span>Choisir un collecteur : quatre configurations</p>
<p><span class="n">9</span>Un budget de performance qui échoue vraiment</p>
<p><span class="n">10</span>Campagne complète et bilan</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire : JMH, JFR, profils, Gatling, GC</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le projet est dans `code/bibliotheque-performance`. Il tient en dix classes de production et trois classes de test, volontairement peu nombreuses :

| Paquet | Contenu |
|---|---|
| `fr.exemple.bibliotheque` | `Livre`, `Recherche`, `Catalogue` |
| `bench` | benchmarks JMH du catalogue, des chaînes et des allocations |
| `charge` | serveur HTTP, charges CPU et mémoire, simulation Gatling |
| `outils` | analyseurs Python des sorties JMH, JFR, profils, Gatling et GC |
| `chapitres` | 17 scripts shell, un par mesure du livre |

Le catalogue est **déterministe** : mêmes titres, mêmes ISBN, même ordre à chaque exécution. Il contient 20 000 livres répartis sur 20 thèmes, avec des titres de la forme `Mémoire appliqué 00042`. Chaque titre est unique, ce qui donne 20 000 clés d'index ; la recherche du préfixe `memoire` renvoie 1 000 livres, dont les 20 premiers sont affichés.

Trois commandes suffisent pour explorer : `mvn test` pour les 7 tests, `mvn -DskipTests package` pour construire `target/benchmarks.jar`, et `python executer.py` pour rejouer toute la campagne et réécrire `sorties/`. Le serveur se lance avec `java -cp target/classes fr.exemple.bibliotheque.charge.ServeurBibliotheque 8098 20000`.

Le cœur du projet est la comparaison de deux stratégies de recherche. Le parcours linéaire normalise chaque titre à chaque requête ; l'index normalise une fois à la construction. Cette différence apparemment banale est le fil conducteur du tome :

```java
public Recherche rechercherLent(String requete) {
    String prefixe = normaliser(requete);
    List<Livre> trouves = new ArrayList<>(RESULTATS_MAX);
    int total = 0;
    for (Livre livre : livres) {
        if (normaliser(livre.titre()).startsWith(prefixe)) {
            total++;
            if (trouves.size() < RESULTATS_MAX) {
                trouves.add(livre);
            }
        }
    }
    return new Recherche(total, trouves);
}
```

La variante indexée remplace le parcours par un intervalle trié :

```java
    public Recherche rechercherIndexe(String requete) {
        String prefixe = normaliser(requete);
        List<Livre> trouves = new ArrayList<>(RESULTATS_MAX);
        int total = 0;
        for (List<Livre> groupe : parTitreNormalise.subMap(prefixe, true, prefixe + '\uffff', false).values()) {
            total += groupe.size();
            for (Livre livre : groupe) {
                if (trouves.size() < RESULTATS_MAX) {
                    trouves.add(livre);
                }
            }
        }
        return new Recherche(total, trouves);
    }
}
```

L'index est un `TreeMap` dont la clé est le titre normalisé. `subMap(prefixe, true, prefixe + '\uffff', false)` isole tous les titres qui commencent par le préfixe. Le résultat est **le même** que le parcours linéaire ; seul le travail pour l'obtenir change. C'est la définition d'une optimisation honnête : même contrat, coût moindre, preuve à l'appui.

</section>

# L'atelier : mesurer avant d'optimiser {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer latence, débit et centiles ;
- vérifier la chaîne Java, Maven, Docker et Python ;
- lire l'état de référence du catalogue ;
- formuler une hypothèse mesurable avant de toucher au code.
</div>

<div class="box clair" markdown="1">
En clair

Une performance n'est pas une opinion. « C'est lent » ne se corrige pas ; « la recherche de titre prend 8,9 ms en moyenne sur 20 000 livres » se corrige. La première étape n'est donc pas d'optimiser, mais de **rendre le problème observable** : un jeu de données stable, une opération reproductible, une unité explicite et une sortie conservée. Ce chapitre installe cet atelier et son état de référence.
</div>

## Le problème, pas la solution

La bibliothèque expose une recherche par titre. Le catalogue contient 20 000 livres ; une requête normale renvoie un total et au plus 20 résultats. Sur un poste de développement, la recherche paraît instantanée. En charge, elle ne l'est plus : chaque requête parcourt les 20 000 titres et normalise chacun d'eux — suppression des accents, passage en minuscules — avant de comparer le préfixe.

Cette opération est un bon candidat pédagogique parce qu'elle est **pure** : mêmes entrées, mêmes sorties, aucun état partagé, aucune base de données. On peut donc mesurer le calcul seul, sans confondre le coût du catalogue avec celui du réseau, du framework ou du disque. C'est une règle d'atelier : isoler d'abord la fonction suspecte, mesurer l'ensemble ensuite.

La boucle de travail tient en cinq gestes. Elle commence par une question et finit par une trace versionnée. Si une étape manque, le chiffre n'est pas une preuve.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="400" viewBox="0 0 780 400" role="img">
<defs>
<marker id="bl-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="bl-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="bl-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="bl-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="bl-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="bl-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="bl-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Mesurer n'est pas deviner : la boucle de performance</text><rect x="52.0" y="92.0" width="176.0" height="78.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="140.0" y="119.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2f7ed8" font-weight="700" text-anchor="middle">1. Question</text><text x="140.0" y="140.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">quel symptôme ?</text><text x="140.0" y="154.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">ou quelle hypothèse ?</text><rect x="302.0" y="92.0" width="176.0" height="78.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.8"/><text x="390.0" y="119.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#0f3a5f" font-weight="700" text-anchor="middle">2. Mesure</text><text x="390.0" y="140.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">une commande,</text><text x="390.0" y="154.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">un chiffre, une sortie</text><rect x="552.0" y="92.0" width="176.0" height="78.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.8"/><text x="640.0" y="119.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#7b4bb3" font-weight="700" text-anchor="middle">3. Lecture</text><text x="640.0" y="140.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">bruit, biais,</text><text x="640.0" y="154.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">intervalle de confiance</text><rect x="552.0" y="252.0" width="176.0" height="78.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="640.0" y="279.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2e9b4f" font-weight="700" text-anchor="middle">4. Décision</text><text x="640.0" y="300.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">garder, corriger,</text><text x="640.0" y="314.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">ou documenter</text><rect x="302.0" y="252.0" width="176.0" height="78.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.8"/><text x="390.0" y="279.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#c26a00" font-weight="700" text-anchor="middle">5. Vérification</text><text x="390.0" y="300.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">le budget et les tests</text><text x="390.0" y="314.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">tiennent toujours</text><rect x="52.0" y="252.0" width="176.0" height="78.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.8"/><text x="140.0" y="279.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#d9472b" font-weight="700" text-anchor="middle">6. Trace</text><text x="140.0" y="300.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">sortie réelle,</text><text x="140.0" y="314.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">versionnée</text><line x1="228.0" y1="131.0" x2="302.0" y2="131.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#bl-a)"/><line x1="478.0" y1="131.0" x2="552.0" y2="131.0" stroke="#7b4bb3" stroke-width="2" marker-end="url(#bl-p)"/><line x1="640.0" y1="170.0" x2="640.0" y2="252.0" stroke="#2e9b4f" stroke-width="2" marker-end="url(#bl-g)"/><line x1="552.0" y1="291.0" x2="478.0" y2="291.0" stroke="#c26a00" stroke-width="2" marker-end="url(#bl-o)"/><line x1="302.0" y1="291.0" x2="228.0" y2="291.0" stroke="#d9472b" stroke-width="2" marker-end="url(#bl-r)"/><line x1="140.0" y1="252.0" x2="140.0" y2="170.0" stroke="#d9472b" stroke-width="2" marker-end="url(#bl-r)"/><rect x="248.0" y="190.0" width="284.0" height="40.0" rx="20" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.2" stroke-dasharray="3 4"/><text x="390.0" y="215.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">une seule variable à la fois</text>
</svg><figcaption>La boucle de performance : une question, une mesure, une lecture, une décision et une trace. Une seule variable change entre deux mesures.</figcaption></figure>

## Vérifier la chaîne

La campagne commence par les versions. Elles fixent le terrain de jeu : une mesure Java n'a de sens qu'avec la JVM, le compilateur et les outils identifiés.

```bash
java -version 2>&1 | head -1
mvn -version | head -1
docker --version
python --version
jfr --version
```

<p class="res">Résultat</p>

```text
java version "17.0.12" 2024-07-16 LTS
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Docker version 29.8.2, build 7fc2dff
Python 3.12.10
1.0
```

Java 17 est la version de référence de la série. JMH 1.37 est compilé dans le jar des benchmarks ; Gatling 3.13 est invoqué par le plugin Maven. `jfr` est l'outil en ligne de commande livré avec le JDK : il lit les enregistrements produits par la JVM, sans agent externe.

La suite de tests vérifie d'abord que les deux recherches sont équivalentes. Sans cette garantie, comparer leurs durées n'aurait aucun sens : on pourrait rendre le code plus rapide en changeant sa réponse.

```bash
tests
```

<p class="res">Résultat</p>

```text
7 tests, 0 échec(s), 0 erreur(s)
```

Sept tests : cinq sur le catalogue, deux sur le serveur. Ils vérifient le total, l'ordre des résultats, l'insensibilité aux accents et à la casse, les ISBN présents et absents, le déterminisme du jeu de données, les deux modes HTTP et le refus d'un mode inconnu. La campagne peut maintenant mesurer sans craindre de mesurer autre chose que le contrat.

Le serveur démarre avec 20 000 livres et construit son index au passage. La route `/stats` expose la taille et le temps de construction ; `/sante` prouve que le processus répond :

```bash
api /stats
api /sante
```

<p class="res">Résultat</p>

```text
{"livres":20000,"clesIndex":20000,"constructionMs":281}
{"statut":"UP"}
```

L'index contient autant de clés que de livres, car chaque titre porte un numéro unique. La construction prend quelques centaines de millisecondes : c'est le prix payé **une fois**, au démarrage. Le parcours linéaire, lui, paie la normalisation à chaque requête. Cette asymétrie est toute l'histoire du chapitre 7.

## Latence, débit, centiles

Trois familles de chiffres coexistent et ne répondent pas à la même question.

| Mesure | Question | Unité typique | Piège |
|---|---|---|---|
| Latence moyenne | combien de temps pour une opération ? | µs, ms | masque les queues |
| Débit | combien d'opérations par seconde ? | ops/s | dépend de la concurrence |
| Centile | combien de temps pour 95 % ou 99 % des requêtes ? | ms | un p95 bas peut cacher un max élevé |

Une moyenne de 17 ms peut sembler correcte alors qu'une requête sur cent attend 49 ms. Pour un utilisateur, la requête lente est réelle ; pour le serveur, elle est noyée dans la moyenne. C'est pourquoi Gatling rapporte moyenne, p95, p99 et maximum, et pourquoi JMH rapporte une erreur standard : un chiffre seul n'est pas une mesure, c'est une anecdote.

<div class="box piege" markdown="1">
Piège : optimiser sans référence

Modifier le code avant d'avoir mesuré revient à déplacer une échelle sans noter la hauteur de départ. On ne peut plus dire si le changement a aidé, ni de combien, ni à quel prix. La campagne mesure donc **avant** de corriger : le parcours linéaire devient la référence, l'index la variante. Chaque gain du livre est un rapport entre deux mesures de la même campagne, pas entre un souvenir et une intuition.
</div>

## TP guidé : reproduire l'état de référence

1. Placez-vous dans `code/bibliotheque-performance`.
2. Lancez `mvn test` : les 7 tests doivent passer.
3. Lancez `mvn -DskipTests package` : `target/benchmarks.jar` apparaît.
4. Démarrez le serveur avec la commande du mode d'emploi.
5. Appelez `/stats` puis `/sante` : retrouvez les valeurs ci-dessus.
6. Arrêtez le serveur avec `Ctrl+C`.

La campagne automatisée fait la même chose, mais dans un ordre strict : elle supprime `sorties/` et les mesures précédentes, prépare async-profiler, construit le jar, démarre le serveur, exécute les 17 scripts, puis arrête le serveur dans un `finally`. Une campagne qui échoue laisse un log, pas un dossier à moitié faux.

## Exercices

★ **1.1** Pourquoi la campagne supprime-t-elle `target/jfr`, `target/profils`, `target/gc` et `target/gatling` avant de commencer ?

★★ **1.2** Le serveur utilise un pool fixe de 16 threads. Que mesurerait-on si l'on passait à 200 threads sans changer le catalogue ?

★★★ **1.3** Proposez une expérience qui sépare le coût de la normalisation de celui du parcours, sans modifier le résultat de la recherche. Quelles mesures JMH ajouteriez-vous ?

## Mini-projet

Écrivez `etat.py` qui appelle `/stats` et `/sante`, vérifie que `livres` vaut `clesIndex`, que `constructionMs` est positif et que la santé vaut `UP`. Le script doit sortir avec un code non nul et un message précis en cas d'échec. Il servira de sonde avant chaque campagne.

## À retenir

- Une optimisation commence par une question mesurable, pas par une modification.
- Latence moyenne, débit et centiles répondent à des questions différentes.
- Le catalogue de 20 000 livres est déterministe : les mesures sont comparables.
- Une sortie réelle conservée vaut mieux qu'un souvenir de terminal.

# JMH : une mesure qui résiste au bruit {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un benchmark JMH avec état, échauffement et consommation ;
- comprendre les forks, les itérations et l'unité de sortie ;
- lire un tableau JMH et calculer un rapport entre deux scores ;
- reconnaître les pièges du code mort et du constant folding.
</div>

<div class="box clair" markdown="1">
En clair

Un micro-benchmark naïf mesure souvent le compilateur, pas le programme. La JVM réchauffe le code, remplace les appels par des constantes, supprime les calculs inutiles et réorganise la mémoire. **JMH** (Java Microbenchmark Harness) encadre la mesure : il exécute le code dans des processus séparés, répète l'échauffement, consomme les résultats pour éviter le code mort et rapporte une moyenne avec une erreur. Il ne rend pas une mesure parfaite ; il rend le biais visible et contrôlable.
</div>

## Pourquoi un harnais dédié

Mesurer `System.nanoTime()` autour d'une boucle de 10 000 appels produit trois erreurs classiques. La première est l'**échauffement** : les premières exécutions sont interprétées ou compilées par le JIT, donc plus lentes. La deuxième est le **code mort** : si le résultat n'est pas utilisé, le JIT peut supprimer l'appel. La troisième est l'**optimisation à la compilation** : une valeur constante peut être calculée une fois, puis remplacée par son résultat.

JMH traite ces trois erreurs par construction. Le benchmark ci-dessous compare le parcours linéaire et la table indexée sur le même catalogue. L'état est créé une fois par fork (`Level.Trial`) et partagé par toutes les itérations :

```java
package fr.exemple.bibliotheque.bench;

import fr.exemple.bibliotheque.Catalogue;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class CatalogueBenchmark {

    private Catalogue catalogue;
    private String isbnExistant;
    private String isbnAbsent;

    @Setup(Level.Trial)
    public void preparer() {
        catalogue = Catalogue.creer(20_000);
        isbnExistant = Catalogue.isbn(19_999);
        isbnAbsent = Catalogue.isbn(99_999);
    }

    @Benchmark
    public Object isbnLineaire() {
        return catalogue.trouverLent(isbnExistant);
    }

    @Benchmark
    public Object isbnIndexe() {
        return catalogue.trouverRapide(isbnExistant);
    }

    @Benchmark
    public int titreLineaire() {
        return catalogue.rechercherLent("memoire").total();
    }

    @Benchmark
    public int titreIndexe() {
        return catalogue.rechercherIndexe("memoire").total();
    }

    @Benchmark
    public Object isbnAbsentLineaire() {
        return catalogue.trouverLent(isbnAbsent);
    }

    @Benchmark
    public Object isbnAbsentIndexe() {
        return catalogue.trouverRapide(isbnAbsent);
    }
}
```

Trois détails portent la validité de la mesure. `@State(Scope.Benchmark)` déclare un état partagé ; `@Setup(Level.Trial)` le prépare hors de la boucle mesurée ; `@BenchmarkMode(Mode.AverageTime)` exprime le résultat en temps par opération, l'unité la plus lisible pour une recherche. Pour une chaîne de caractères, on préférera `Throughput` en opérations par seconde.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="390" viewBox="0 0 780 390" role="img">
<defs>
<marker id="jm-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="jm-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="jm-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="jm-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="jm-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="jm-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="jm-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="390.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Une mesure JMH : plusieurs forks, du chauffe, puis la moyenne</text><text x="44.0" y="62.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#8a96a3" font-weight="700" text-anchor="start">fork 1</text><rect x="44.0" y="72.0" width="692.0" height="44.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2"/><rect x="44.0" y="72.0" width="170.0" height="44.0" rx="8" fill="#fdf3e6" stroke="#c26a00" stroke-width="1.4"/><text x="129.0" y="99.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#c26a00" font-weight="700" text-anchor="middle">warmup 3 × 1 s</text><rect x="214.0" y="72.0" width="522.0" height="44.0" rx="8" fill="#e6eef6" stroke="#2f7ed8" stroke-width="1.4"/><text x="475.0" y="99.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2f7ed8" font-weight="700" text-anchor="middle">measurement 5 × 1 s</text><text x="44.0" y="144.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#8a96a3" font-weight="700" text-anchor="start">fork 2</text><rect x="44.0" y="154.0" width="692.0" height="44.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2"/><rect x="44.0" y="154.0" width="170.0" height="44.0" rx="8" fill="#fdf3e6" stroke="#c26a00" stroke-width="1.4"/><text x="129.0" y="181.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#c26a00" font-weight="700" text-anchor="middle">warmup</text><rect x="214.0" y="154.0" width="522.0" height="44.0" rx="8" fill="#e6eef6" stroke="#2f7ed8" stroke-width="1.4"/><text x="475.0" y="181.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2f7ed8" font-weight="700" text-anchor="middle">measurement</text><text x="44.0" y="226.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#8a96a3" font-weight="700" text-anchor="start">fork 3</text><rect x="44.0" y="236.0" width="692.0" height="44.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2"/><rect x="44.0" y="236.0" width="170.0" height="44.0" rx="8" fill="#fdf3e6" stroke="#c26a00" stroke-width="1.4"/><text x="129.0" y="263.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#c26a00" font-weight="700" text-anchor="middle">warmup</text><rect x="214.0" y="236.0" width="522.0" height="44.0" rx="8" fill="#e6eef6" stroke="#2f7ed8" stroke-width="1.4"/><text x="475.0" y="263.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2f7ed8" font-weight="700" text-anchor="middle">measurement</text><text x="390.0" y="306.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">moyenne des forks, erreur standard, unité explicite</text><rect x="44.0" y="324.0" width="210.0" height="46.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.4"/><text x="149.0" y="343.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#7b4bb3" font-weight="700" text-anchor="middle">Blackhole.consume()</text><text x="149.0" y="359.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">empêche le JIT d'effacer</text><rect x="284.0" y="324.0" width="210.0" height="46.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.4"/><text x="389.0" y="343.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">@Setup(Level.Trial)</text><text x="389.0" y="359.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">état identique par fork</text><rect x="524.0" y="324.0" width="212.0" height="46.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.4"/><text x="630.0" y="343.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#d9472b" font-weight="700" text-anchor="middle">-prof gc</text><text x="630.0" y="359.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">octets par opération</text>
</svg><figcaption>Un fork JMH enchaîne échauffement et mesure dans un processus neuf. Le résultat final agrège plusieurs forks ; les annotations et le Blackhole empêchent les optimisations qui fausseraient la mesure.</figcaption></figure>

## Lancer la campagne

Le jar est construit par Maven avec le processeur d'annotations JMH et le plugin Shade, qui assemble les dépendances et fixe la classe principale `org.openjdk.jmh.Main`. La commande du chapitre limite volontairement la durée : trois échauffements, cinq mesures, un fork, une seconde par phase.

```bash
java -jar target/benchmarks.jar -wi 3 -i 5 -f 1 -w 1s -r 1s \
    -rf json -rff target/jmh-resultat.json > target/jmh-brut.txt 2>&1
PYTHONIOENCODING=utf-8 python outils/analyser_jmh.py target/jmh-resultat.json
```

<p class="res">Résultat</p>

```text
Mesure                                      Score     Erreur  Unité
----------------------------------------------------------------------------
Chaînes, StringBuilder                    504 825     82 276  ops/s
Chaînes, opérateur +                       22 699      1 466  ops/s
Somme, Long[]                               4.658     0.6015  us/op
Somme, long[]                               2.778     0.4700  us/op
ISBN absent, indexé                        0.0021     0.0006  us/op
ISBN absent, linéaire                     120.272      6.919  us/op
ISBN, table indexée                        0.0075     0.0026  us/op
ISBN, parcours linéaire                   122.310     13.711  us/op
Titre, arbre indexé                        17.081      3.650  us/op
Titre, parcours linéaire                    8 692    851.310  us/op

Gain ISBN : 16 359 fois moins de temps par opération
Gain titre : 509 fois moins de temps par opération
Chaînes : 22 fois plus d'opérations par seconde avec StringBuilder
```

La première partie du fichier brut est le journal de JMH ; l'analyseur ne garde que le tableau final. Chaque ligne est une méthode `@Benchmark`, avec son score, son erreur standard et son unité. Les scores sont des moyennes sur les cinq itérations du fork.

## Lire le tableau

Le résultat se lit en trois temps. D'abord les **colonnes** : le score est le temps moyen par opération, l'erreur donne la dispersion, l'unité µs/op rappelle qu'un petit chiffre est meilleur. Ensuite les **paires** : chaque ligne linéaire a sa ligne indexée. Enfin les **rapports** : JMH ne calcule pas le gain à votre place, l'analyseur le fait.

Le gain ISBN est spectaculaire parce que la table `HashMap` répond en temps constant, tandis que le parcours linéaire examine jusqu'à 20 000 entrées. Le gain sur le titre est plus modeste : l'index évite la normalisation répétée et ne visite que les 1 000 titres du préfixe, mais il paie une recherche dans l'arbre et la construction des résultats. Les deux gains ne racontent donc pas la même histoire.

| Situation | Ce qui domine | Ce que le chiffre signifie |
|---|---|---|
| ISBN présent | accès direct vs parcours | l'index supprime presque tout le travail |
| ISBN absent | parcours complet vs `null` | le pire cas du linéaire est le cas courant de l'index |
| titre | normalisation + filtrage | l'index paie la construction, puis économise la normalisation |

Un score isolé ne suffit pas : il faut savoir ce que l'on mesure. Le benchmark `isbnAbsent` existe précisément pour cela. Une recherche d'ISBN absent est le pire cas du parcours linéaire et le meilleur cas de la table : elle rend l'écart plus visible qu'une recherche trouvée au milieu de la liste.

## Débit : le cas des chaînes

Le second benchmark compare deux façons de concaténer 200 titres. La première utilise l'opérateur `+` dans une boucle ; la seconde un `StringBuilder` dimensionné. Le résultat est exprimé en opérations par seconde : plus le score est haut, mieux c'est.

```java
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
public class ChainesBenchmark {

    private String[] titres;

    @Setup(Level.Trial)
    public void preparer() {
        titres = new String[200];
        for (int i = 0; i < titres.length; i++) {
            titres[i] = "Titre " + i + " de la bibliothèque";
        }
    }

    @Benchmark
    public void concatenationPlus(Blackhole trou) {
        String resultat = "";
        for (String titre : titres) {
            resultat += titre + ";";
        }
        trou.consume(resultat);
    }

    @Benchmark
    public void concatenationBuilder(Blackhole trou) {
        StringBuilder resultat = new StringBuilder(titres.length * 40);
        for (String titre : titres) {
            resultat.append(titre).append(';');
        }
        trou.consume(resultat.toString());
    }
}
```

L'opérateur `+` crée une nouvelle chaîne à chaque tour : 200 chaînes intermédiaires, puis 200 copies. `StringBuilder` ajoute dans un tampon et ne produit la chaîne finale qu'une fois. Le gain dépend de la taille des chaînes et du nombre de tours ; il est ici de l'ordre de plusieurs dizaines, ce qui justifie la règle « pas de `+` dans une boucle ». Hors boucle, le compilateur transforme déjà `+` en `StringBuilder` : la règle n'est pas « `+` est mauvais partout », elle est « `+` dans une boucle copie la chaîne à chaque tour ».

<div class="box piege" markdown="1">
Piège : mesurer une constante

`Math.sqrt(4)` dans une boucle peut être calculé une fois par le JIT et remplacé par `2.0`. Un benchmark qui ne consomme pas son résultat peut être entièrement supprimé. JMH fournit `Blackhole.consume` pour créer une dépendance : le résultat est utilisé, donc le calcul doit avoir lieu. De la même façon, un état créé dans la méthode mesurée fausse la comparaison : préparez-le dans `@Setup`, pas dans `@Benchmark`.
</div>

## TP guidé : ajouter un benchmark

1. Ajoutez une méthode `titreAbsentLineaire` qui cherche `zzzz` et une méthode `titreAbsentIndexe`.
2. Ajoutez-les à `CatalogueBenchmark` avec les mêmes annotations.
3. Lancez `java -jar target/benchmarks.jar titreAbsent -wi 2 -i 3 -f 1`.
4. Vérifiez que les deux recherches renvoient 0 résultat.
5. Comparez le rapport obtenu à celui du préfixe `memoire`. Pourquoi l'écart est-il plus grand ?

## Exercices

★ **2.1** Pourquoi `@Setup(Level.Trial)` est-il préférable à `Level.Invocation` pour un catalogue de 20 000 livres ?

★★ **2.2** Un benchmark affiche `0,003 µs/op` avec une erreur de `0,004`. Que peut-on conclure du chiffre ?

★★★ **2.3** Proposez un benchmark qui mesure le coût de la normalisation seule, puis un benchmark qui mesure le coût du `subMap`. Comment éviter que le JIT ne supprime la normalisation ?

## Mini-projet

Écrivez un analyseur qui lit le JSON JMH et produit un fichier Markdown avec une ligne par benchmark, le score, l'erreur et le rapport linéaire/indexé. Il doit refuser un JSON vide et signaler les benchmarks sans paire. Le tableau produit alimentera le budget du chapitre 9.

## À retenir

- JMH isole l'échauffement, les forks et la consommation des résultats.
- Un score JMH est une moyenne avec une erreur, pas une vérité ponctuelle.
- Le gain se calcule entre deux mesures de la même campagne.
- Un benchmark doit mesurer un contrat stable, pas une version modifiée du contrat.

# Allocation et collecte : où passe la mémoire {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- mesurer les octets alloués par opération avec `-prof gc` ;
- comprendre le tas jeune, la promotion et les pauses ;
- lire une trace `-Xlog:gc` sans confondre débit et latence ;
- distinguer allocation temporaire et fuite mémoire.
</div>

<div class="box clair" markdown="1">
En clair

La vitesse ne se joue pas seulement dans le CPU. Chaque `new` consomme de la mémoire, et chaque mémoire consommée devra être ramassée. Une allocation massive dans une boucle peut rendre un code « rapide » en calcul mais lent en pauses. JMH mesure les **octets par opération** ; la JVM mesure les **pauses** de collecte. Les deux chiffres se lisent ensemble : un débit d'allocation élevé n'est pas une faute, une pause imprévisible en est une.
</div>

## Mesurer l'allocation

L'option `-prof gc` ajoute des métriques secondaires à chaque benchmark. La plus utile est `gc.alloc.rate.norm`, exprimée en octets par opération. Le chapitre mesure uniquement les deux recherches de titre, car ce sont elles qui normalisent et construisent des listes.

```bash
java -jar target/benchmarks.jar 'CatalogueBenchmark.(titreLineaire|titreIndexe)' \
    -wi 2 -i 3 -f 1 -w 500ms -r 500ms -prof gc \
    -rf json -rff target/jmh-gc.json > target/jmh-gc-brut.txt 2>&1
PYTHONIOENCODING=utf-8 python outils/analyser_jmh_gc.py target/jmh-gc.json
```

<p class="res">Résultat</p>

```text
Recherche de titre                Octets/op   Débit alloué
------------------------------------------------------------
titreIndexe                        32 560 B     1 502.0 Mo/s
titreLineaire                  19 888 389 B     1 588.8 Mo/s

Rapport d'allocation : 611 fois moins
```

Le parcours linéaire alloue une chaîne normalisée pour chacun des 20 000 titres, à chaque requête. L'index normalise une fois à la construction, puis alloue seulement les résultats. Le rapport entre les deux colonnes est le coût mémoire de l'optimisation ; il complète le coût CPU du chapitre 2.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="400" viewBox="0 0 780 400" role="img">
<defs>
<marker id="me-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="me-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="me-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="me-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="me-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="me-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="me-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Le tas jeune absorbe les blocs ; les pauses se mesurent</text><rect x="32.0" y="64.0" width="716.0" height="190.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.5"/><text x="52.0" y="88.0" font-family="Consolas, 'Courier New', monospace" font-size="10.5" fill="#0f3a5f" font-weight="700" text-anchor="start">tas fixe : -Xms128m -Xmx128m</text><rect x="52.0" y="104.0" width="250.0" height="126.0" rx="8" fill="#fdf3e6" stroke="#c26a00" stroke-width="1.5"/><text x="177.0" y="130.0" font-family="Segoe UI, Arial, sans-serif" font-size="14" fill="#c26a00" font-weight="700" text-anchor="middle">Eden</text><text x="177.0" y="152.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">les nouveaux blocs</text><text x="177.0" y="170.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">256 Kio chacun</text><rect x="316.0" y="104.0" width="110.0" height="126.0" rx="8" fill="#eaf6ee" stroke="#2e9b4f" stroke-width="1.5"/><text x="371.0" y="130.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2e9b4f" font-weight="700" text-anchor="middle">S0</text><text x="371.0" y="152.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">survivants</text><rect x="436.0" y="104.0" width="110.0" height="126.0" rx="8" fill="#eaf6ee" stroke="#2e9b4f" stroke-width="1.5"/><text x="491.0" y="130.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2e9b4f" font-weight="700" text-anchor="middle">S1</text><text x="491.0" y="152.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">survivants</text><rect x="560.0" y="104.0" width="168.0" height="126.0" rx="8" fill="#e6eef6" stroke="#2f7ed8" stroke-width="1.5"/><text x="644.0" y="130.0" font-family="Segoe UI, Arial, sans-serif" font-size="14" fill="#2f7ed8" font-weight="700" text-anchor="middle">Old</text><text x="644.0" y="152.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">objets âgés</text><text x="644.0" y="170.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">promotion</text><line x1="302.0" y1="167.0" x2="316.0" y2="167.0" stroke="#c26a00" stroke-width="1.8" marker-end="url(#me-o)"/><line x1="426.0" y1="167.0" x2="436.0" y2="167.0" stroke="#2e9b4f" stroke-width="1.8" marker-end="url(#me-g)"/><line x1="546.0" y1="167.0" x2="560.0" y2="167.0" stroke="#2f7ed8" stroke-width="1.8" marker-end="url(#me-b)"/><text x="390.0" y="286.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">8 Gio alloués par passe, 32 000 blocs : le débit compte autant que la pause</text><rect x="32.0" y="308.0" width="222.0" height="60.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.5"/><text x="143.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#d9472b" font-weight="700" text-anchor="middle">humongous</text><text x="143.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">un bloc ≥ 50 % d'une région G1</text><rect x="278.0" y="308.0" width="222.0" height="60.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.5"/><text x="389.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">pause jeune</text><text x="389.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Eden vidé, survie recopiée</text><rect x="524.0" y="308.0" width="224.0" height="60.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.5"/><text x="636.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#2f7ed8" font-weight="700" text-anchor="middle">débit d'allocation</text><text x="636.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">octets alloués / durée</text>
</svg><figcaption>Le tas jeune absorbe les blocs éphémères. Les objets qui survivent sont promus vers Old ; les blocs plus grands que la moitié d'une région G1 sont traités comme « humongous ».</figcaption></figure>

## Une trace de collecte

La démonstration alloue 4 000 blocs de 256 Kio, soit 1 Gio, avec un tas fixe de 128 Mio. Le programme imprime son résultat métier, puis la trace GC montre les pauses jeunes. La taille de 256 Kio est choisie sous le seuil « humongous » de G1 : un bloc de 256 Kio occupe moins de la moitié d'une région de 1 Mio, il est donc alloué normalement.

```bash
mkdir -p target/gc
java -XX:+UseG1GC -Xms128m -Xmx128m -Xlog:gc:file=target/gc/demo.log \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeMemoire demo 4000 256 \
    > target/gc/demo.txt
cat target/gc/demo.txt
echo "--- premières pauses ---"
grep 'Pause' target/gc/demo.log | head -6
echo "--- dernières pauses ---"
grep 'Pause' target/gc/demo.log | tail -3
```

<p class="res">Résultat</p>

```text
collecteur=demo blocs=4000 octets_alloues=1048576000 somme=512 duree_ms=109
--- premières pauses ---
[0.066s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) 22M->0M(128M) 1.100ms
[0.071s][info][gc] GC(1) Pause Young (Normal) (G1 Evacuation Pause) 38M->0M(128M) 0.781ms
[0.081s][info][gc] GC(2) Pause Young (Normal) (G1 Evacuation Pause) 75M->0M(128M) 0.860ms
[0.085s][info][gc] GC(3) Pause Young (Normal) (G1 Evacuation Pause) 75M->0M(128M) 0.664ms
[0.091s][info][gc] GC(4) Pause Young (Normal) (G1 Evacuation Pause) 75M->0M(128M) 0.983ms
[0.097s][info][gc] GC(5) Pause Young (Normal) (G1 Evacuation Pause) 75M->0M(128M) 0.745ms
--- dernières pauses ---
[0.158s][info][gc] GC(16) Pause Young (Normal) (G1 Evacuation Pause) 76M->0M(128M) 0.248ms
[0.164s][info][gc] GC(17) Pause Young (Normal) (G1 Evacuation Pause) 76M->0M(128M) 0.463ms
[0.170s][info][gc] GC(18) Pause Young (Normal) (G1 Evacuation Pause) 76M->0M(128M) 0.443ms
```

Le programme imprime `collecteur=demo`, le nombre de blocs, les octets alloués, une somme de contrôle et la durée. La somme empêche le JIT de supprimer les allocations : chaque bloc est lu à ses deux extrémités. Le log montre des pauses de quelques millisecondes, séparées par des allocations. Le tas ne grandit pas : les blocs sont éphémères, ils meurent après usage.

La trace se lit de gauche à droite : une pause jeune vide Eden et recopie les survivants. Le temps de pause est le temps où l'application est arrêtée. Le temps total, lui, inclut le travail utile. Un collecteur peut avoir des pauses courtes et un débit global plus faible ; c'est un arbitrage, pas une hiérarchie.

## Boxing et tableaux

Le benchmark d'allocation compare une somme sur `long[]` et une somme sur `Long[]`. Les deux tableaux sont préparés hors mesure. La boucle sur `Long[]` déréférence et déballe chaque valeur ; la boucle sur `long[]` lit directement la mémoire contiguë.

```java
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class AllocationBenchmark {

    private long[] primitifs;
    private Long[] boites;

    @Setup(Level.Trial)
    public void preparer() {
        primitifs = new long[10_000];
        boites = new Long[10_000];
        for (int i = 0; i < primitifs.length; i++) {
            primitifs[i] = i;
            boites[i] = (long) i;
        }
    }

    @Benchmark
    public long sommePrimitive() {
        long somme = 0;
        for (long valeur : primitifs) {
            somme += valeur;
        }
        return somme;
    }

    @Benchmark
    public long sommeBoxee() {
        long somme = 0;
        for (Long valeur : boites) {
            somme += valeur;
        }
        return somme;
    }
}
```

Le tableau de résultats du chapitre 2 montre l'écart. Il ne condamne pas `Long[]` : il rappelle que le boxing a un coût en temps et en mémoire, et que ce coût devient visible quand le tableau est grand et parcouru souvent. Dans une API publique, un `List<Long>` peut être le bon choix ; dans une boucle chaude de calcul, `long[]` est souvent le bon.

<div class="box piege" markdown="1">
Piège : confondre allocation et fuite

Une application qui alloue 8 Gio par seconde n'a pas forcément une fuite : si les objets meurent jeunes, le GC les récupère sans effort. Une fuite est une rétention : des objets survivent alors qu'ils ne servent plus, et le tas ancien grandit jusqu'à l'`OutOfMemoryError`. `-prof gc` mesure le débit d'allocation ; un histogramme de tas (`jmap -histo:live`) ou une analyse de références mesure la rétention. Ce sont deux diagnostics différents.
</div>

## TP guidé : lire une trace

1. Lancez le programme mémoire avec `-Xlog:gc` et un tas de 128 Mio.
2. Repérez une ligne `Pause Young` : notez la durée et le collecteur.
3. Relancez avec `-Xmx64m` : les pauses changent-elles ? Le débit ?
4. Relancez avec un bloc de 2 Mio : le bloc devient « humongous ». Que voit la trace ?
5. Comparez les trois durées et expliquez laquelle est la plus prévisible.

## Exercices

★ **3.1** Pourquoi le programme mémoire lit-il `bloc[0]` et `bloc[bloc.length - 1]` au lieu de simplement allouer le tableau ?

★★ **3.2** Un benchmark affiche `gc.alloc.rate.norm = 0` pour une méthode qui construit une liste. Que s'est-il probablement passé ?

★★★ **3.3** Proposez un protocole qui distingue une allocation temporaire d'une fuite sur une application qui tourne 24 heures. Quelles mesures prendre, à quels moments ?

## Mini-projet

Écrivez `allocation.py` qui lit le JSON JMH et calcule, pour chaque paire de benchmarks, le rapport d'octets par opération. Il doit afficher un avertissement si l'un des scores est nul et produire un tableau trié par rapport décroissant.

## À retenir

- `gc.alloc.rate.norm` mesure les octets alloués par opération.
- Le tas jeune absorbe les objets éphémères ; les survivants sont promus.
- Une pause courte et un bon débit global sont deux objectifs distincts.
- Allocation temporaire et fuite mémoire sont deux diagnostics différents.

# JFR : le profileur embarqué {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- démarrer un enregistrement JFR avec `settings=profile` ;
- lire un résumé d'événements et exporter les échantillons en JSON ;
- identifier une méthode CPU chaude et un site d'allocation ;
- connaître le coût et les limites d'un enregistrement continu.
</div>

<div class="box clair" markdown="1">
En clair

**JFR** (Java Flight Recorder) est intégré à la JVM. Il enregistre en continu des événements — échantillons d'exécution, allocations, pauses GC, verrous, entrées-sorties — dans un tampon circulaire. On peut démarrer l'enregistrement au lancement, l'arrêter par commande, ou le vider à la fin. Aucun agent externe n'est nécessaire : la JVM sait déjà observer son propre fonctionnement. Le fichier `.jfr` est un document binaire, lisible avec `jfr summary` et `jfr print`.
</div>

## Enregistrer sans agent

Deux programmes servent de charges témoins. `ChargeCpu` exécute 60 itérations de 2 millions de calculs trigonométriques et affiche une somme ; `ChargeMemoire` alloue 4 000 blocs de 256 Kio. Les deux écrivent un enregistrement avec le profil prédéfini `profile`, plus un vidage automatique à la sortie.

```bash
mkdir -p target/jfr
java -XX:StartFlightRecording=filename=target/jfr/cpu.jfr,settings=profile,dumponexit=true \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeCpu 60 2000000 \
    > target/jfr/cpu-sortie.txt 2> target/jfr/cpu-jfr.txt
java -XX:StartFlightRecording=filename=target/jfr/alloc.jfr,settings=profile,dumponexit=true \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeMemoire G1 4000 256 \
    > target/jfr/alloc-sortie.txt 2> target/jfr/alloc-jfr.txt
cat target/jfr/cpu-sortie.txt target/jfr/alloc-sortie.txt
echo "--- CPU ---"
jfr summary target/jfr/cpu.jfr | grep -E 'jdk\.(ExecutionSample|ObjectAllocationSample|GarbageCollection|JavaMonitorEnter|ThreadPark)'
echo "--- allocations ---"
jfr summary target/jfr/alloc.jfr | grep -E 'jdk\.(ExecutionSample|ObjectAllocationSample|GarbageCollection|JavaMonitorEnter|ThreadPark)'
```

<p class="res">Résultat</p>

```text
[0.567s][info][jfr,startup] Started recording 1. No limit specified, using maxsize=250MB as default.
[0.567s][info][jfr,startup] 
[0.567s][info][jfr,startup] Use jcmd 17140 JFR.dump name=1 to copy recording data to file.
calculs=120000000 somme_arrondie=137659633,088 duree_ms=4061
[0.578s][info][jfr,startup] Started recording 1. No limit specified, using maxsize=250MB as default.
[0.578s][info][jfr,startup] 
[0.578s][info][jfr,startup] Use jcmd 47296 JFR.dump name=1 to copy recording data to file.
collecteur=G1 blocs=4000 octets_alloues=1048576000 somme=512 duree_ms=200
--- CPU ---
 jdk.ExecutionSample                             97           873
 jdk.ObjectAllocationSample                       1            14
 jdk.ThreadPark                                   0             0
 jdk.JavaMonitorEnter                             0             0
 jdk.GarbageCollection                            0             0
--- allocations ---
 jdk.ObjectAllocationSample                     120          1622
 jdk.GarbageCollection                            4            72
 jdk.ExecutionSample                              1             9
 jdk.ThreadPark                                   0             0
 jdk.JavaMonitorEnter                             0             0
```

Chaque programme imprime son résultat métier : 120 millions de calculs pour l'un, 1 Gio alloué pour l'autre. Le résumé JFR, filtré sur cinq types d'événements, indique combien d'échantillons ont été collectés. Un enregistrement de quelques secondes produit peu d'échantillons : c'est normal, JFR échantillonne au lieu de tracer chaque appel.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="380" viewBox="0 0 780 380" role="img">
<defs>
<marker id="jf-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="jf-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="jf-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="jf-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="jf-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="jf-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="jf-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="380.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">JFR enregistre en continu dans un tampon circulaire</text><rect x="28.0" y="62.0" width="222.0" height="200.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.6"/><text x="139.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#0f3a5f" font-weight="700" text-anchor="middle">JVM instrumentée</text><rect x="46.0" y="104.0" width="186.0" height="26.0" rx="5" fill="#ffffff" stroke="#c26a00" stroke-width="1.2"/><text x="139.0" y="121.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#c26a00" font-weight="600" text-anchor="middle">ExecutionSample</text><rect x="46.0" y="138.0" width="186.0" height="26.0" rx="5" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.2"/><text x="139.0" y="155.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2e9b4f" font-weight="600" text-anchor="middle">ObjectAllocationSample</text><rect x="46.0" y="172.0" width="186.0" height="26.0" rx="5" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.2"/><text x="139.0" y="189.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2f7ed8" font-weight="600" text-anchor="middle">GarbageCollection</text><rect x="46.0" y="206.0" width="186.0" height="26.0" rx="5" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.2"/><text x="139.0" y="223.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#7b4bb3" font-weight="600" text-anchor="middle">ThreadPark</text><line x1="250.0" y1="160.0" x2="300.0" y2="160.0" stroke="#8a96a3" stroke-width="2" marker-end="url(#jf-y)"/><rect x="300.0" y="62.0" width="190.0" height="200.0" rx="8" fill="#e6eef6" stroke="#2f7ed8" stroke-width="1.6"/><text x="395.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2f7ed8" font-weight="700" text-anchor="middle">tampon circulaire</text><line x1="316.0" y1="106.0" x2="474.0" y2="106.0" stroke="#b9cfe4" stroke-width="1"/><line x1="316.0" y1="126.0" x2="474.0" y2="126.0" stroke="#b9cfe4" stroke-width="1"/><line x1="316.0" y1="146.0" x2="474.0" y2="146.0" stroke="#b9cfe4" stroke-width="1"/><line x1="316.0" y1="166.0" x2="474.0" y2="166.0" stroke="#b9cfe4" stroke-width="1"/><line x1="316.0" y1="186.0" x2="474.0" y2="186.0" stroke="#b9cfe4" stroke-width="1"/><line x1="316.0" y1="206.0" x2="474.0" y2="206.0" stroke="#b9cfe4" stroke-width="1"/><line x1="316.0" y1="226.0" x2="474.0" y2="226.0" stroke="#b9cfe4" stroke-width="1"/><text x="395.0" y="246.0" font-family="Consolas, 'Courier New', monospace" font-size="8.5" fill="#8a96a3" font-weight="600" text-anchor="middle">settings=profile</text><line x1="490.0" y1="160.0" x2="540.0" y2="160.0" stroke="#2f7ed8" stroke-width="2" marker-end="url(#jf-b)"/><rect x="540.0" y="62.0" width="212.0" height="200.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="646.0" y="88.0" font-family="Consolas, 'Courier New', monospace" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">dumponexit=true</text><text x="646.0" y="112.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#1f2328" font-weight="600" text-anchor="middle">fichier .jfr</text><text x="646.0" y="138.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#8a96a3" font-weight="600" text-anchor="middle">jfr summary</text><text x="646.0" y="160.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#8a96a3" font-weight="600" text-anchor="middle">jfr print --json</text><text x="646.0" y="182.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">échantillons, poids,</text><text x="646.0" y="198.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">piles d'appels</text><text x="646.0" y="224.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#2e9b4f" font-weight="600" text-anchor="middle">aucun agent externe</text><rect x="28.0" y="286.0" width="724.0" height="72.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.4"/><text x="390.0" y="310.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#c26a00" font-weight="700" text-anchor="middle">Ce que l'on lit</text><text x="390.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">méthodes chaudes (CPU)  ·  classes et sites d'allocation  ·  pauses GC  ·  verrous</text><text x="390.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">Le profil décrit la JVM réelle, pas une reproduction synthétique.</text>
</svg><figcaption>La JVM écrit les événements dans un tampon circulaire. À la fin, le contenu est vidé dans un fichier `.jfr`, puis lu par les outils du JDK ou exporté en JSON.</figcaption></figure>

## De l'événement au diagnostic

Le résumé ne dit pas quelle méthode chauffe. Pour cela, on exporte les événements `jdk.ExecutionSample` et `jdk.ObjectAllocationSample` en JSON, puis l'analyseur compte la première frame de chaque pile. La première frame est la **feuille** : l'endroit exact où le CPU travaillait au moment de l'échantillon.

```bash
jfr print --json --events jdk.ExecutionSample target/jfr/cpu.jfr > target/jfr/cpu.json
jfr print --json --events jdk.ObjectAllocationSample target/jfr/alloc.jfr > target/jfr/alloc.json
PYTHONIOENCODING=utf-8 python outils/analyser_jfr.py target/jfr/cpu.json target/jfr/alloc.json
```

<p class="res">Résultat</p>

```text
Échantillons CPU : 97
  1. fr.exemple.bibliotheque.charge.ChargeCpu.calcul              96   99.0 %
  2. fr.exemple.bibliotheque.charge.ChargeCpu.main                 1    1.0 %

Allocations échantillonnées : 120 événements, 1012.9 Mio
  classe [B                                              994.8 Mio  98.2 %
  classe [Ljava/util/concurrent/ConcurrentHashMap$Node;     18.2 Mio   1.8 %
  site   fr.exemple.bibliotheque.charge.ChargeMemoire.main  119 échantillons
  site   java.util.concurrent.ConcurrentHashMap.initTable    1 échantillons
```

L'analyse CPU montre une méthode dominante : `ChargeCpu.calcul` concentre 96 des 97 échantillons, soit 99 %. JFR s'arrête ici à la frame Java ; il ne descend pas dans `Math.sin` ni dans la bibliothèque native. Le profil async-profiler du chapitre suivant apportera cette résolution plus fine. L'analyse allocation donne le poids total échantillonné, les classes d'objets et les sites qui les créent : `[B` (le tableau de bytes) représente 98,2 % du poids, et `ChargeMemoire.main` est le site de 119 échantillons sur 120. C'est exactement ce que le programme fabrique.

Trois lectures sont utiles :

| Question | Événement | Champ |
|---|---|---|
| où le CPU travaille-t-il ? | `ExecutionSample` | première frame de `stackTrace` |
| qui alloue, et quoi ? | `ObjectAllocationSample` | `objectClass`, `weight`, pile |
| la collecte est-elle fréquente ? | `GarbageCollection` | durée, cause |
| un thread attend-il un verrou ? | `JavaMonitorEnter`, `ThreadPark` | durée, propriétaire |

JFR ne remplace pas un profileur d'allocation fin : il échantillonne. Il a l'avantage d'être toujours disponible, de fonctionner en production avec un surcoût faible et de conserver le contexte (thread, pile, horodatage) de chaque événement.

## Lire un échantillon, pas une certitude

Un échantillon CPU est une photo prise à intervalle régulier. Si une méthode représente 99 % des photos, elle occupe environ 99 % du temps CPU observé — pas 45 % du temps total de l'application, qui inclut les attentes, les entrées-sorties et les pauses. De même, un poids d'allocation est une estimation extrapolée à partir des échantillons, pas le compteur exact du tas.

Cette incertitude n'est pas un défaut : elle rend l'outil utilisable en continu. Pour un diagnostic, on combine plusieurs sources : JFR pour la vue d'ensemble, async-profiler pour une résolution plus fine, et les mesures JMH pour le coût d'une opération isolée.

<div class="box piege" markdown="1">
Piège : enregistrer trop longtemps, ou pas assez

Un enregistrement de 10 secondes ne contient pas assez d'échantillons pour distinguer deux méthodes proches. Un enregistrement de plusieurs heures remplit le tampon circulaire et peut perdre le début. La bonne pratique est de choisir une fenêtre qui contient le phénomène, de vérifier le nombre d'échantillons dans le résumé, puis d'exporter seulement les événements utiles. `dumponexit=true` garantit que le fichier est écrit même si le programme se termine normalement ; pour un processus serveur, on préfère `jcmd <pid> JFR.dump`.
</div>

## TP guidé : comparer deux charges

1. Enregistrez `ChargeCpu` et `ChargeMemoire` séparément.
2. Exportez les échantillons CPU des deux fichiers.
3. Vérifiez que le fichier mémoire contient peu d'échantillons CPU et beaucoup d'allocations.
4. Faites varier la durée de la charge CPU et observez le nombre d'échantillons.
5. Expliquez pourquoi le nombre d'échantillons varie alors que le travail par seconde est stable.

## Exercices

★ **4.1** Pourquoi `jfr summary` affiche-t-il plusieurs lignes pour un même type d'événement, avec des nombres différents ?

★★ **4.2** Un profil CPU ne montre presque que `ThreadPark.park`. Que peut-on en déduire sur la charge mesurée ?

★★★ **4.3** Proposez une stratégie d'enregistrement continu en production : durée du tampon, seuil de vidage, rotation des fichiers, impact disque. Quels événements faut-il exclure pour réduire le coût ?

## Mini-projet

Écrivez `jfr_cpu.py` qui lit un export JSON JFR et produit les dix méthodes les plus fréquentes, avec le nombre d'échantillons et le pourcentage. Il doit refuser un fichier sans événement `ExecutionSample` et afficher un message clair.

## À retenir

- JFR est intégré à la JVM et fonctionne sans agent.
- Un échantillon est une estimation, pas une mesure exacte.
- La première frame d'une pile indique la feuille CPU ou le site d'allocation.
- `jfr summary` donne la vue d'ensemble, `jfr print --json` le détail exploitable.

# async-profiler : la flamme et l'allocation {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lancer async-profiler en mode `itimer` et en mode `alloc` ;
- lire un profil « collapsed » et repérer les feuilles ;
- comparer la résolution d'async-profiler à celle de JFR ;
- exécuter un binaire natif Linux depuis Windows avec Docker.
</div>

<div class="box clair" markdown="1">
En clair

**async-profiler** échantillonne les piles d'appels à haute fréquence et écrit un format texte compact : une pile complète par ligne, suivie du nombre d'échantillons. Ce format « collapsed » est la matière première des **flame graphs**. Contrairement à JFR, async-profiler peut échantillonner les allocations à un intervalle choisi et fournir une vue très fine des feuilles. Il est natif : sous Windows, on l'exécute dans un conteneur Linux, avec le projet monté en volume.
</div>

## Pourquoi un conteneur

Le binaire d'async-profiler est une bibliothèque native `.so`. Git Bash sous Windows ne peut pas la charger dans une JVM Windows. Le chapitre utilise donc une image `eclipse-temurin:17-jdk` et monte le dossier du projet dans `/travail`. Le chemin Windows est converti par `pwd -W`, et `MSYS_NO_PATHCONV=1` empêche Git Bash de réécrire les arguments du volume.

```sh
mkdir -p target/profils
RACINE=$(pwd -W)
MSYS_NO_PATHCONV=1 docker run --rm -v "$RACINE:/travail" -w /travail eclipse-temurin:17-jdk \
    java -agentpath:/travail/target/outils/async-profiler-4.6-linux-x64/lib/libasyncProfiler.so=start,event=itimer,interval=1ms,file=/travail/target/profils/cpu.collapsed \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeCpu 60 2000000 \
    > target/profils/cpu-brut.txt 2>&1
MSYS_NO_PATHCONV=1 docker run --rm -v "$RACINE:/travail" -w /travail eclipse-temurin:17-jdk \
    java -agentpath:/travail/target/outils/async-profiler-4.6-linux-x64/lib/libasyncProfiler.so=start,event=alloc,alloc=1m,file=/travail/target/profils/alloc.collapsed \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeMemoire G1 4000 256 \
    > target/profils/alloc-brut.txt 2>&1
PYTHONIOENCODING=utf-8 python outils/analyser_profil.py target/profils/cpu.collapsed target/profils/alloc.collapsed
```

Le script lance deux JVM dans deux conteneurs. La première profile le CPU avec `event=itimer,interval=1ms` : un échantillon par milliseconde. La seconde profile les allocations avec `event=alloc,alloc=1m` : un échantillon par mégaoctet alloué. Les fichiers `.collapsed` restent dans `target/profils`, sur l'hôte.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="390" viewBox="0 0 780 390" role="img">
<defs>
<marker id="pf-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="pf-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="pf-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="pf-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="pf-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="pf-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="pf-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="390.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Des piles empilées : lire une feuille, remonter la cause</text><text x="180.0" y="56.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#c26a00" font-weight="700" text-anchor="middle">profil CPU (itimer, 1 ms)</text><rect x="28.0" y="68.0" width="304.0" height="226.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.3"/><rect x="44.0" y="84.0" width="272.0" height="22.0" rx="4" fill="#ffffff" stroke="#8a96a3" stroke-width="1.3"/><text x="52.0" y="99.0" font-family="Consolas, 'Courier New', monospace" font-size="9.2" fill="#8a96a3" font-weight="600" text-anchor="start">main</text><rect x="44.0" y="116.0" width="272.0" height="22.0" rx="4" fill="#ffffff" stroke="#8a96a3" stroke-width="1.3"/><text x="52.0" y="131.0" font-family="Consolas, 'Courier New', monospace" font-size="9.2" fill="#8a96a3" font-weight="600" text-anchor="start">ChargeCpu.main</text><rect x="44.0" y="148.0" width="272.0" height="22.0" rx="4" fill="#ffffff" stroke="#c26a00" stroke-width="1.3"/><text x="52.0" y="163.0" font-family="Consolas, 'Courier New', monospace" font-size="9.2" fill="#c26a00" font-weight="600" text-anchor="start">ChargeCpu.calcul</text><rect x="44.0" y="180.0" width="124.0" height="22.0" rx="4" fill="#ffffff" stroke="#d9472b" stroke-width="1.3"/><text x="52.0" y="195.0" font-family="Consolas, 'Courier New', monospace" font-size="9.2" fill="#d9472b" font-weight="600" text-anchor="start">StrictMath.sin</text><rect x="44.0" y="212.0" width="94.0" height="22.0" rx="4" fill="#ffffff" stroke="#d9472b" stroke-width="1.3"/><text x="52.0" y="227.0" font-family="Consolas, 'Courier New', monospace" font-size="9.2" fill="#d9472b" font-weight="600" text-anchor="start">libmSin</text><rect x="44.0" y="244.0" width="62.0" height="22.0" rx="4" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.3"/><text x="52.0" y="259.0" font-family="Consolas, 'Courier New', monospace" font-size="9.2" fill="#7b4bb3" font-weight="600" text-anchor="start">échantillons</text><text x="180.0" y="316.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">La feuille majoritaire nomme l'instruction chaude ;</text><text x="180.0" y="332.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">la pile donne son contexte.</text><text x="538.0" y="56.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">profil allocations (1 Mio)</text><rect x="386.0" y="68.0" width="304.0" height="226.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.3"/><rect x="402.0" y="84.0" width="272.0" height="42.0" rx="5" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.3"/><text x="538.0" y="101.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#2e9b4f" font-weight="600" text-anchor="middle">ChargeMemoire.main</text><text x="538.0" y="117.0" font-family="Consolas, 'Courier New', monospace" font-size="8.7" fill="#8a96a3" font-weight="400" text-anchor="middle">new byte[262144]</text><text x="538.0" y="152.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">856 échantillons</text><text x="538.0" y="174.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#1f2328" font-weight="600" text-anchor="middle">100 % byte[]</text><text x="538.0" y="198.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">aucune fuite : débit</text><text x="538.0" y="216.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">d'allocation assumé</text><rect x="386.0" y="248.0" width="304.0" height="40.0" rx="5" fill="#e6eef6" stroke="#2e9b4f" stroke-width="1.2"/><text x="538.0" y="272.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2e9b4f" font-weight="600" text-anchor="middle">alloc=1m : un échantillon par Mio</text>
</svg><figcaption>À gauche, une pile CPU : la feuille majoritaire nomme l'instruction chaude, la pile donne son contexte. À droite, le profil d'allocation montre la classe et le site qui produisent les objets.</figcaption></figure>

## Lire les feuilles

L'analyseur retire les annotations `_ [i]` ajoutées par la JVM aux méthodes inlinées, puis compte la dernière frame de chaque pile. Le résultat donne le nombre d'échantillons par feuille et le pourcentage.

```bash
mkdir -p target/profils
RACINE=$(pwd -W)
MSYS_NO_PATHCONV=1 docker run --rm -v "$RACINE:/travail" -w /travail eclipse-temurin:17-jdk \
    java -agentpath:/travail/target/outils/async-profiler-4.6-linux-x64/lib/libasyncProfiler.so=start,event=itimer,interval=1ms,file=/travail/target/profils/cpu.collapsed \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeCpu 60 2000000 \
    > target/profils/cpu-brut.txt 2>&1
MSYS_NO_PATHCONV=1 docker run --rm -v "$RACINE:/travail" -w /travail eclipse-temurin:17-jdk \
    java -agentpath:/travail/target/outils/async-profiler-4.6-linux-x64/lib/libasyncProfiler.so=start,event=alloc,alloc=1m,file=/travail/target/profils/alloc.collapsed \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeMemoire G1 4000 256 \
    > target/profils/alloc-brut.txt 2>&1
PYTHONIOENCODING=utf-8 python outils/analyser_profil.py target/profils/cpu.collapsed target/profils/alloc.collapsed
```

<p class="res">Résultat</p>

```text
Profil CPU (itimer, 1 ms) : 904 échantillons, 22 piles distinctes
  1. libmSin                                                           456   50.4 %
  2. fr/exemple/bibliotheque/charge/ChargeCpu.calcul                   271   30.0 %
  3. libmCos                                                           167   18.5 %
  4. /usr/lib/x86_64-linux-gnu/libc.so.6                                 3    0.3 %
  5. PhaseCFG::adjust_register_pressure                                  1    0.1 %
  6. ImageLocation::set_data                                             1    0.1 %

Profil allocations (intervalle 1 Mio) : 856 échantillons, 1 piles distinctes
  1. byte[]                                                            856  100.0 %
```

Le profil CPU confirme la charge trigonométrique : les fonctions natives `libmSin` et `libmCos` dominent, suivies de `ChargeCpu.calcul`. Le profil allocation est encore plus net : 100 % des échantillons sont des `byte[]`, tous créés par la même boucle. Ce n'est pas une fuite ; c'est le débit d'allocation assumé par le programme de charge.

Le format collapsed se prête à l'agrégation. Chaque ligne contient une pile séparée par des points-virgules :

```text
java/lang/Thread.run;...;ChargeCpu.calcul;StrictMath.sin;libmSin 296
```

Le nombre final est le poids de la pile. Pour construire une flamme, on empile les préfixes et on dessine des rectangles proportionnels. Pour un diagnostic rapide, la feuille et le pourcentage suffisent souvent.

## JFR ou async-profiler ?

Les deux outils échantillonnent, mais leurs compromis diffèrent.

| Critère | JFR | async-profiler |
|---|---|---|
| Disponibilité | intégré au JDK | binaire natif à installer |
| Coût | très faible, cadre production | dépend de l'intervalle |
| Résolution | échantillons JVM | jusqu'à 1 ms, voire moins |
| Allocations | échantillonnées par la JVM | intervalle choisi, poids estimé |
| Format | binaire `.jfr`, JSON | collapsed, HTML, JFR |
| Usage typique | production, vue d'ensemble | atelier, diagnostic fin |

La règle d'atelier : commencer par JFR pour savoir **où** chercher, puis async-profiler pour savoir **pourquoi**. Les deux profils du chapitre racontent la même histoire avec des nombres différents, ce qui est rassurant : deux instruments indépendants convergent.

<div class="box piege" markdown="1">
Piège : le profil qui ne profile rien

Un profil vide ou presque vide a trois causes fréquentes : la JVM a terminé avant le premier échantillon, l'intervalle est trop grand, ou le binaire n'a pas pu s'attacher. Vérifiez le fichier brut avant d'interpréter le `.collapsed`. Sous Docker Desktop, vérifiez aussi que le volume contient bien `target/classes` et que le chemin `/travail` n'a pas été converti par Git Bash. Un profil de plusieurs centaines d'échantillons est exploitable ; un profil de 3 ne l'est pas.
</div>

## TP guidé : changer d'intervalle

1. Lancez le profil CPU avec `interval=10ms` au lieu de `1ms`.
2. Comparez le nombre total d'échantillons et les pourcentages.
3. Lancez le profil allocation avec `alloc=4m`.
4. Comparez le nombre d'échantillons et la classe dominante.
5. Expliquez pourquoi les pourcentages restent proches alors que les comptes changent.

## Exercices

★ **5.1** Pourquoi le profil allocation ne montre-t-il que des `byte[]` alors que le programme utilise aussi des tableaux de taille variable ?

★★ **5.2** Un profil CPU contient 90 % de `Thread.sleep` ou `ThreadPark.park`. Est-ce un problème de CPU ? Que mesurer ensuite ?

★★★ **5.3** Proposez un script qui agrège plusieurs profils `collapsed` et produit un classement des feuilles par temps CPU cumulé, avec un intervalle de confiance approximatif.

## Mini-projet

Écrivez `flamme.py` qui transforme un fichier collapsed en une structure arborescente et affiche les cinq chemins qui concentrent le plus d'échantillons. Il doit gérer les piles vides et les annotations `_ [i]`.

## À retenir

- async-profiler échantillonne les piles et produit un format collapsed.
- `itimer` mesure le CPU, `alloc` mesure les allocations.
- Le conteneur Linux est nécessaire pour le binaire natif sous Windows.
- Deux profileurs indépendants qui convergent valent mieux qu'un seul chiffre.

# Gatling : la charge vue du client {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire une simulation Gatling en Java DSL ;
- distinguer modèle ouvert et modèle fermé ;
- lire moyenne, p95, p99 et maximum ;
- interpréter un test de charge sans confondre débit et latence.
</div>

<div class="box clair" markdown="1">
En clair

Un benchmark JMH mesure une méthode ; un test de charge mesure un **système**. Gatling simule des utilisateurs qui envoient des requêtes HTTP, attendent les réponses et recommencent. Le résultat n'est pas un temps par opération, mais une distribution de temps de réponse vue du client. C'est cette distribution qui décide de la satisfaction réelle : une moyenne correcte avec un p99 catastrophique reste une mauvaise expérience.
</div>

## Le scénario

La simulation utilise le DSL Java de Gatling. Elle lit la propriété `mode` (`lent` ou `indexe`), construit une requête vers `/recherche` et vérifie le code 200. L'injection est **ouverte** : 40 utilisateurs par seconde pendant 10 secondes, soit environ 400 requêtes.

```java
package fr.exemple.bibliotheque.charge;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class SimulationRecherche extends Simulation {

    private final String mode = System.getProperty("mode", "lent");

    private final HttpProtocolBuilder protocole = http
            .baseUrl("http://127.0.0.1:8098")
            .acceptHeader("application/json");

    private final ScenarioBuilder scenario = scenario("Recherche " + mode)
            .exec(http("recherche " + mode)
                    .get("/recherche?mode=" + mode + "&q=memoire")
                    .check(status().is(200)))
            .pause(Duration.ofMillis(50));

    {
        setUp(scenario.injectOpen(constantUsersPerSec(40).during(Duration.ofSeconds(10))))
                .protocols(protocole)
                .assertions(global().successfulRequests().percent().gt(99.0));
    }
}
```

Le modèle ouvert est essentiel. En modèle fermé, un nombre fixe d'utilisateurs attend la réponse avant d'envoyer la suivante : si le serveur ralentit, la pression baisse, et le test devient complaisant. En modèle ouvert, le débit d'arrivée est imposé : si le serveur ralentit, les requêtes s'accumulent. C'est plus proche d'un trafic réel et c'est plus honnête sur les queues.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="390" viewBox="0 0 780 390" role="img">
<defs>
<marker id="ch-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ch-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ch-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ch-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ch-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ch-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ch-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="390.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Modèle ouvert : le débit d'arrivée ne dépend pas du serveur</text><rect x="30.0" y="68.0" width="180.0" height="156.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.6"/><text x="120.0" y="92.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#7b4bb3" font-weight="700" text-anchor="middle">Gatling</text><text x="120.0" y="114.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#1f2328" font-weight="600" text-anchor="middle">40 utilisateurs/s</text><text x="120.0" y="132.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">pendant 10 s</text><text x="120.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#7b4bb3" font-weight="700" text-anchor="middle">≈ 400 requêtes</text><text x="120.0" y="180.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">pause 50 ms</text><text x="120.0" y="198.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">injection ouverte</text><line x1="210.0" y1="132.0" x2="300.0" y2="132.0" stroke="#7b4bb3" stroke-width="1.4" stroke-dasharray="5 4" marker-end="url(#ch-p)"/><line x1="210.0" y1="140.0" x2="300.0" y2="140.0" stroke="#7b4bb3" stroke-width="1.4" stroke-dasharray="5 4" marker-end="url(#ch-p)"/><line x1="210.0" y1="148.0" x2="300.0" y2="148.0" stroke="#7b4bb3" stroke-width="1.4" stroke-dasharray="5 4" marker-end="url(#ch-p)"/><line x1="210.0" y1="156.0" x2="300.0" y2="156.0" stroke="#7b4bb3" stroke-width="1.4" stroke-dasharray="5 4" marker-end="url(#ch-p)"/><line x1="210.0" y1="164.0" x2="300.0" y2="164.0" stroke="#7b4bb3" stroke-width="1.4" stroke-dasharray="5 4" marker-end="url(#ch-p)"/><rect x="300.0" y="68.0" width="174.0" height="156.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.6"/><text x="387.0" y="92.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#0f3a5f" font-weight="700" text-anchor="middle">bibliothèque</text><text x="387.0" y="114.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">127.0.0.1:8098</text><text x="387.0" y="138.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">16 threads</text><text x="387.0" y="160.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#c26a00" font-weight="600" text-anchor="middle">mode=lent</text><text x="387.0" y="178.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#2e9b4f" font-weight="600" text-anchor="middle">ou mode=indexe</text><text x="387.0" y="202.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">HTTP + JSON</text><line x1="474.0" y1="146.0" x2="548.0" y2="146.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#ch-a)"/><rect x="548.0" y="68.0" width="204.0" height="156.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="650.0" y="92.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2e9b4f" font-weight="700" text-anchor="middle">indicateurs</text><text x="570.0" y="118.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="start">moyenne</text><text x="750.0" y="118.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="600" text-anchor="end">17 / 3 ms</text><text x="570.0" y="140.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="start">p95</text><text x="750.0" y="140.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="600" text-anchor="end">25 / 5 ms</text><text x="570.0" y="162.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="start">p99</text><text x="750.0" y="162.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="600" text-anchor="end">49 / 6 ms</text><text x="570.0" y="184.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="start">max</text><text x="750.0" y="184.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="600" text-anchor="end">73 / 7 ms</text><rect x="30.0" y="258.0" width="722.0" height="92.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.4"/><text x="391.0" y="282.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#c26a00" font-weight="700" text-anchor="middle">deux campagnes identiques, un seul changement : le mode de recherche</text><text x="391.0" y="304.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">Gatling calcule les centiles sur les requêtes réellement terminées ;</text><text x="391.0" y="322.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">un débit plus élevé ne compense jamais une moyenne qui ment.</text>
</svg><figcaption>Gatling impose un débit d'arrivée indépendant du serveur. Les indicateurs (moyenne, p95, p99, maximum) décrivent la distribution des temps de réponse observés par le client.</figcaption></figure>

## La campagne lente

La première campagne interroge le mode linéaire. Le plugin Gatling écrit un rapport HTML et un fichier `js/stats.js` ; l'analyseur extrait les champs racine et les imprime en une ligne.

```bash
mvn -q gatling:test -Dmode=lent \
    -Dgatling.simulationClass=fr.exemple.bibliotheque.charge.SimulationRecherche \
    > target/gatling-lent-brut.txt 2>&1
cp "target/gatling/$(cat target/gatling/lastRun.txt)/js/stats.js" target/gatling-lent.js
PYTHONIOENCODING=utf-8 python outils/resumer_gatling.py lent target/gatling-lent.js
```

<p class="res">Résultat</p>

```text
mode=lent requetes=400 ok=400 ko=0 moyenne_ms=17 p95_ms=25 p99_ms=49 max_ms=73
```

Quatre cents requêtes, aucune erreur, une moyenne de 17 ms et un p95 de 25 ms, mais un p99 à 49 ms et un maximum à 73 ms. La queue de distribution est le vrai signal : quelques requêtes ont attendu plusieurs dizaines de millisecondes, probablement à cause de la concurrence sur les threads HTTP et de la normalisation des 20 000 titres. La moyenne seule aurait caché ce comportement.

## Lire les centiles

Un p95 de 25 ms signifie que 95 % des requêtes ont répondu en moins de 25 ms, et 5 % ont attendu davantage. Un p99 de 49 ms signifie qu'une requête sur cent a dépassé 49 ms. Le maximum, 73 ms, est une observation isolée : il ne faut pas en faire une généralité, mais il ne faut pas l'ignorer non plus.

| Indicateur | Ce qu'il décrit | Ce qu'il masque |
|---|---|---|
| moyenne | tendance centrale | la queue |
| p95 | expérience de la majorité | les extrêmes |
| p99 | expérience des utilisateurs malchanceux | la fréquence exacte |
| maximum | pire cas observé | la reproductibilité |

La règle de lecture : comparer les distributions, pas seulement les moyennes. Une optimisation qui divise la moyenne par deux mais laisse le p99 inchangé n'a pas résolu le problème des utilisateurs lents.

<div class="box piege" markdown="1">
Piège : confondre charge et performance

Un test de charge qui envoie 40 requêtes par seconde ne prouve pas que le serveur tient 40 requêtes par seconde : il prouve qu'il a tenu **ce profil-là**, pendant 10 secondes, sur cette machine. La capacité dépend de la durée, de la concurrence, de la taille des réponses et du matériel. Un chiffre de débit sans ces précisions n'est pas une capacité, c'est une observation.
</div>

## TP guidé : varier la charge

1. Lancez la campagne lente avec `constantUsersPerSec(20)` puis `80`.
2. Comparez les moyennes, p95 et p99.
3. Vérifiez le nombre de requêtes dans chaque rapport.
4. Lancez la campagne indexée avec le même profil.
5. Expliquez pourquoi le nombre de requêtes change alors que la durée est fixe.

## Exercices

★ **6.1** Pourquoi Gatling calcule-t-il les centiles sur les requêtes terminées, et non sur les requêtes envoyées ?

★★ **6.2** Un rapport affiche 0 % d'erreur mais un p99 de 2 secondes. Le test est-il réussi ? Que faut-il ajouter au scénario ?

★★★ **6.3** Proposez un scénario qui mélange recherches, lectures de fiche et recherches d'ISBN absents, avec des proportions réalistes. Quels indicateurs par type de requête faut-il suivre ?

## Mini-projet

Écrivez un script qui lit deux fichiers `stats.js` et produit un tableau Markdown avec moyenne, p95, p99, maximum et le rapport entre les deux campagnes. Il doit échouer si l'un des fichiers contient des erreurs.

## À retenir

- Gatling mesure la distribution des temps de réponse vue du client.
- Le modèle ouvert impose le débit et révèle les files d'attente.
- p95 et p99 décrivent mieux l'expérience que la moyenne.
- Un test de charge est une observation datée, pas une capacité garantie.

# Indexer la recherche : le même résultat, moins de travail {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- construire un index de préfixes avec `TreeMap` ;
- vérifier que l'index ne change pas le résultat ;
- comparer les campagnes Gatling lente et indexée ;
- expliquer le compromis mémoire et construction.
</div>

<div class="box clair" markdown="1">
En clair

L'index ne rend pas la recherche « magique » : il déplace le travail. Au lieu de normaliser 20 000 titres à chaque requête, il normalise chaque titre **une fois** à la construction et range le résultat dans un arbre trié. Une requête devient une recherche d'intervalle : tous les titres compris entre `memoire` et `memoire\uffff`. Le résultat est identique ; le nombre d'opérations change.
</div>

## Construire l'index

Le catalogue normalise les titres avec `Normalizer` en forme NFD, retire les marques combinantes, puis passe en minuscules. La clé de l'index est ce titre normalisé ; la valeur est la liste des livres qui partagent exactement ce titre. Comme les titres portent un numéro unique, chaque liste contient un seul livre.

```java
public static Catalogue creer(int taille) {
    long debut = System.nanoTime();
    List<Livre> livres = new ArrayList<>(taille);
    Map<String, Livre> parIsbn = new HashMap<>(taille * 2);
    NavigableMap<String, List<Livre>> parTitre = new TreeMap<>();
    for (int i = 0; i < taille; i++) {
        String theme = THEMES[i % THEMES.length];
        String titre = theme + " appliqué " + String.format("%05d", i);
        Livre livre = new Livre(isbn(i), titre, "Auteur " + (i % 500), 2000 + i % 25);
        livres.add(livre);
        parIsbn.put(livre.isbn(), livre);
        parTitre.computeIfAbsent(normaliser(titre), cle -> new ArrayList<>()).add(livre);
    }
    long construction = System.nanoTime() - debut;
    return new Catalogue(livres, parIsbn, parTitre, construction);
}
```

Le `TreeMap` maintient les clés triées. `subMap(prefixe, true, prefixe + '\uffff', false)` sélectionne toutes les clés strictement inférieures à `prefixe` suivi du caractère le plus haut. C'est un intervalle de préfixe, sans parcours complet. Le `\uffff` est un artifice : il rend la borne supérieure plus grande que toute chaîne commençant par le préfixe.

Le serveur construit l'index au démarrage. `/stats` expose le nombre de livres, le nombre de clés et la durée de construction :

```bash
api /stats
```

<p class="res">Résultat</p>

```text
{"livres":20000,"clesIndex":20000,"constructionMs":281}
```

L'index contient 20 000 clés pour 20 000 livres. La construction prend quelques centaines de millisecondes, payées une fois. Le parcours linéaire, lui, paie la normalisation à chaque requête : c'est ce coût répété que l'index supprime.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="400" viewBox="0 0 780 400" role="img">
<defs>
<marker id="ix-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ix-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ix-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ix-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ix-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ix-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ix-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Deux façons de trouver « memoire » dans 20 000 titres</text><rect x="28.0" y="62.0" width="348.0" height="236.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.6"/><text x="202.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#c26a00" font-weight="700" text-anchor="middle">parcours linéaire</text><text x="202.0" y="108.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">chaque titre est normalisé à chaque requête</text><rect x="48.0" y="126.0" width="308.0" height="14.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="56.0" y="137.0" font-family="Consolas, 'Courier New', monospace" font-size="7.5" fill="#8a96a3" font-weight="400" text-anchor="start">titre 00000</text><text x="348.0" y="137.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.5" fill="#8a96a3" font-weight="700" text-anchor="end">non</text><rect x="48.0" y="146.0" width="308.0" height="14.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="56.0" y="157.0" font-family="Consolas, 'Courier New', monospace" font-size="7.5" fill="#8a96a3" font-weight="400" text-anchor="start">titre 02500</text><text x="348.0" y="157.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.5" fill="#8a96a3" font-weight="700" text-anchor="end">non</text><rect x="48.0" y="166.0" width="308.0" height="14.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="56.0" y="177.0" font-family="Consolas, 'Courier New', monospace" font-size="7.5" fill="#8a96a3" font-weight="400" text-anchor="start">titre 05000</text><text x="348.0" y="177.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.5" fill="#8a96a3" font-weight="700" text-anchor="end">non</text><rect x="48.0" y="186.0" width="308.0" height="14.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="56.0" y="197.0" font-family="Consolas, 'Courier New', monospace" font-size="7.5" fill="#8a96a3" font-weight="400" text-anchor="start">titre 07500</text><text x="348.0" y="197.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.5" fill="#8a96a3" font-weight="700" text-anchor="end">non</text><rect x="48.0" y="206.0" width="308.0" height="14.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="56.0" y="217.0" font-family="Consolas, 'Courier New', monospace" font-size="7.5" fill="#8a96a3" font-weight="400" text-anchor="start">titre 10000</text><text x="348.0" y="217.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.5" fill="#8a96a3" font-weight="700" text-anchor="end">non</text><rect x="48.0" y="226.0" width="308.0" height="14.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="56.0" y="237.0" font-family="Consolas, 'Courier New', monospace" font-size="7.5" fill="#8a96a3" font-weight="400" text-anchor="start">titre 12500</text><text x="348.0" y="237.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.5" fill="#8a96a3" font-weight="700" text-anchor="end">non</text><rect x="48.0" y="246.0" width="308.0" height="14.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1"/><text x="56.0" y="257.0" font-family="Consolas, 'Courier New', monospace" font-size="7.5" fill="#8a96a3" font-weight="400" text-anchor="start">titre 15000</text><text x="348.0" y="257.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.5" fill="#2e9b4f" font-weight="700" text-anchor="end">oui</text><rect x="48.0" y="266.0" width="308.0" height="14.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="56.0" y="277.0" font-family="Consolas, 'Courier New', monospace" font-size="7.5" fill="#8a96a3" font-weight="400" text-anchor="start">titre 17500</text><text x="348.0" y="277.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.5" fill="#8a96a3" font-weight="700" text-anchor="end">non</text><text x="202.0" y="290.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#c26a00" font-weight="700" text-anchor="middle">≈ 20 000 comparaisons par recherche</text><rect x="404.0" y="62.0" width="348.0" height="236.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="578.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2e9b4f" font-weight="700" text-anchor="middle">index TreeMap</text><text x="578.0" y="108.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">clé = titre normalisé, valeur = groupe</text><rect x="424.0" y="126.0" width="308.0" height="40.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.4"/><text x="578.0" y="151.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#0f3a5f" font-weight="600" text-anchor="middle">subMap("memoire", "memoire\uffff")</text><text x="578.0" y="190.0" font-family="Consolas, 'Courier New', monospace" font-size="8.5" fill="#1f2328" font-weight="400" text-anchor="middle">memoire applique 00000 → 1 livre</text><text x="578.0" y="212.0" font-family="Consolas, 'Courier New', monospace" font-size="8.5" fill="#1f2328" font-weight="400" text-anchor="middle">memoire applique 00020 → 1 livre</text><text x="578.0" y="234.0" font-family="Consolas, 'Courier New', monospace" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">…</text><text x="578.0" y="256.0" font-family="Consolas, 'Courier New', monospace" font-size="8.5" fill="#1f2328" font-weight="400" text-anchor="middle">memoire applique 09980 → 1 livre</text><text x="578.0" y="290.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">≈ 1 000 entrées visitées, accès logarithmique</text><rect x="28.0" y="318.0" width="724.0" height="62.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.4"/><text x="390.0" y="342.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2f7ed8" font-weight="700" text-anchor="middle">la même réponse, deux coûts</text><text x="390.0" y="362.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">l'index ne change pas le résultat ; il change le nombre d'opérations pour l'obtenir.</text>
</svg><figcaption>À gauche, le parcours linéaire normalise et compare chaque titre. À droite, l'index saute directement à l'intervalle du préfixe et ne visite que les titres concernés.</figcaption></figure>

## La campagne indexée

La seconde campagne Gatling utilise exactement le même scénario, le même débit et la même requête, à un paramètre près : `mode=indexe`. L'analyseur compare les deux fichiers de statistiques.

```bash
mvn -q gatling:test -Dmode=indexe \
    -Dgatling.simulationClass=fr.exemple.bibliotheque.charge.SimulationRecherche \
    > target/gatling-indexe-brut.txt 2>&1
cp "target/gatling/$(cat target/gatling/lastRun.txt)/js/stats.js" target/gatling-indexe.js
PYTHONIOENCODING=utf-8 python outils/comparer_gatling.py target/gatling-lent.js target/gatling-indexe.js
```

<p class="res">Résultat</p>

```text
Mode          Requêtes     OK   KO   Moyenne     p95     p99     Max
----------------------------------------------------------------------
lent               400    400    0      17 ms    25 ms    49 ms    73 ms
indexé             400    400    0       3 ms     5 ms     6 ms     7 ms

Gain sur la moyenne : 5.7 fois
Gain sur le p95    : 5.0 fois
```

Le nombre de requêtes est identique, les erreurs aussi. Les temps de réponse baissent nettement en moyenne et en p95. Le p99 et le maximum baissent également, mais dans une proportion différente : la queue dépend aussi de la concurrence et du système, pas seulement du calcul. C'est pourquoi le rapport doit être lu indicateur par indicateur.

Le gain Gatling est plus faible que le gain JMH sur l'ISBN. C'est normal : la requête HTTP inclut l'analyse de l'URL, la sérialisation JSON, le pool de threads et le réseau local. L'index réduit la part de calcul, pas le coût fixe du serveur. Le gain de bout en bout est de 5,7 fois sur la moyenne et de 5,0 fois sur le p95. C'est déjà considérable ; il ne faut pas s'attendre à retrouver les 16 359 fois du micro-benchmark.

## Ce que l'index coûte

Un index n'est pas gratuit. Il consomme de la mémoire pour les clés et les listes, et il doit être reconstruit quand le catalogue change. Ici, les titres sont immuables et le catalogue est chargé une fois : le compromis est excellent. Dans une application qui ajoute des livres en continu, il faudrait maintenir l'index à chaque écriture, ou accepter un retard de rafraîchissement.

| Coût | Linéaire | Indexé |
|---|---|---|
| Construction | aucune | normalisation de 20 000 titres |
| Mémoire | catalogue seul | clés normalisées + listes |
| Requête | 20 000 normalisations | recherche d'intervalle |
| Mise à jour | immédiate | à maintenir |

La bonne question n'est donc pas « l'index est-il plus rapide ? » mais « le gain par requête justifie-t-il le coût de construction et de maintenance ? ». Pour un catalogue lu massivement et écrit rarement, la réponse est oui.

<div class="box piege" markdown="1">
Piège : indexer une requête qui ne s'y prête pas

Un index de préfixes ne répond pas à une recherche par sous-chaîne, par faute de frappe ou par pertinence. `subMap` trouve les titres qui **commencent** par le préfixe, pas ceux qui le contiennent. Pour une recherche plein texte, il faut un index inversé, des n-grammes ou un moteur dédié. L'index du chapitre est adapté au contrat exact de la bibliothèque ; il ne faut pas le généraliser sans mesurer.
</div>

## TP guidé : vérifier l'équivalence

1. Appelez `/recherche?mode=lent&q=memoire` et `/recherche?mode=indexe&q=memoire`.
2. Comparez les totaux et les 20 premiers ISBN.
3. Recommencez avec `MÉMOIRE` et `memoire`.
4. Ajoutez un test JUnit qui compare les deux résultats sur dix préfixes.
5. Expliquez pourquoi l'ordre des résultats est le même.

## Exercices

★ **7.1** Pourquoi la borne supérieure de `subMap` est-elle `prefixe + '\uffff'` et non `prefixe + 'z'` ?

★★ **7.2** Le nombre de clés vaut 20 000, comme le nombre de livres. Que se passerait-il si deux livres avaient le même titre ? Le code fonctionnerait-il encore ?

★★★ **7.3** Proposez un index qui gère les fautes de frappe sans perdre l'équivalence des résultats. Quelles structures et quels tests ajouteriez-vous ?

## Mini-projet

Écrivez `verifier_index.py` qui interroge les deux modes sur une liste de préfixes et échoue si les totaux ou les ISBN diffèrent. Il doit afficher un tableau récapitulatif et un code de sortie non nul à la première divergence.

## À retenir

- L'index déplace le travail de la requête vers la construction.
- `TreeMap.subMap` implémente une recherche de préfixe efficace.
- Le gain de bout en bout est plus faible que le gain micro-benchmark.
- Un index se justifie par son coût de construction et de maintenance.

# Choisir un collecteur : quatre configurations {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comparer Serial, Parallel, G1 et G1 avec un objectif de pause ;
- mesurer durée, nombre de pauses, cumul et débit d'allocation ;
- distinguer débit global et latence de pause ;
- choisir un collecteur en fonction d'un contrat de service.
</div>

<div class="box clair" markdown="1">
En clair

Un collecteur de déchets n'est pas « meilleur » dans l'absolu. Il arbitre entre **débit** (temps utile / temps total), **latence** (durée des pauses) et **empreinte** (mémoire et CPU supplémentaires). Serial convient aux petits tas et aux traitements par lots ; Parallel maximise le débit ; G1 découpe le tas en régions et vise des pauses courtes. Le chapitre exécute la même charge quatre fois, avec un tas fixe de 128 Mio, et lit les compromis dans les traces.
</div>

## Le protocole

La charge alloue 32 000 blocs de 256 Kio, soit 8 Gio par passe. Chaque configuration est exécutée trois fois, dans un ordre fixe. Le tas est fixé à 128 Mio pour éviter que la JVM ne compense les pauses en agrandissant le tas. Quatre configurations sont comparées :

| Nom | Options | Intention |
|---|---|---|
| Serial | `-XX:+UseSerialGC` | une pause, un thread, overhead minimal |
| Parallel | `-XX:+UseParallelGC` | plusieurs threads jeunes, débit |
| G1 | `-XX:+UseG1GC` | régions, pauses courtes |
| G1 20 ms | `-XX:+UseG1GC -XX:MaxGCPauseMillis=20` | objectif de pause explicite |

Le script écrit un fichier de sortie par exécution et un journal `-Xlog:gc` par exécution. L'analyseur associe les deux, calcule les moyennes sur trois passes et dérive le débit d'allocation en gigaoctets par seconde.

```bash
rm -rf target/gc && mkdir -p target/gc
for passe in 1 2 3; do
    for nom in Serial Parallel G1 G1_20; do
        case "$nom" in
            Serial) options='-XX:+UseSerialGC' ;;
            Parallel) options='-XX:+UseParallelGC' ;;
            G1) options='-XX:+UseG1GC' ;;
            G1_20) options='-XX:+UseG1GC -XX:MaxGCPauseMillis=20' ;;
        esac
        java $options -Xms128m -Xmx128m -Xlog:gc:file=target/gc/$nom-$passe.log \
            -cp target/classes fr.exemple.bibliotheque.charge.ChargeMemoire $nom 32000 256 \
            > target/gc/$nom-$passe.txt
    done
done
PYTHONIOENCODING=utf-8 python outils/analyser_gc.py target/gc
```

<p class="res">Résultat</p>

```text
Collecteur            Durée moy.   Pauses  Cumul pause  Pause max.  Débit alloc.
----------------------------------------------------------------------------------
Serial                    0.59 s    237.0       24.5 ms      1.06 ms      14.33 Go/s
Parallel                  0.65 s    195.0       26.9 ms      0.95 ms      13.00 Go/s
G1                        0.67 s    142.0       49.4 ms      1.41 ms      12.49 Go/s
G1 (objectif 20 ms)       0.68 s    144.0       49.3 ms      1.07 ms      12.41 Go/s

Moyenne de 3 passes, tas fixe 128 Mio, 32000 blocs de 256 Kio par passe.
```

Les durées se tiennent dans un intervalle étroit — de 0,59 s à 0,68 s — car le travail utile est le même. Les nombres de pauses et les cumuls, en revanche, diffèrent nettement : Serial fait 237 pauses pour 24,5 ms cumulées, Parallel 195 pauses pour 26,9 ms, G1 142 pauses pour 49,4 ms. Un collecteur qui fait moins de pauses ne les fait pas forcément plus courtes, et un collecteur rapide en débit peut avoir une queue de latence plus longue.

Sur cette charge précise, c'est Serial qui gagne sur les deux tableaux : durée la plus basse et pause maximale la plus basse. G1 réduit le nombre de pauses, mais allonge le cumul et la pause maximale. Le résultat ne condamne pas G1 : il montre qu'avec un tas de 128 Mio et des objets qui meurent jeunes, le découpage en régions coûte plus qu'il ne rapporte. C'est exactement le genre de conclusion qu'une campagne doit produire, et qu'un raisonnement général ne peut pas fournir.

## Lire les quatre colonnes

La **durée moyenne** mesure le temps total du programme, collectes comprises. C'est la métrique du débit : plus elle est basse, plus le programme avance vite. Le **nombre de pauses** indique la fréquence des arrêts. Le **cumul** additionne les durées de toutes les pauses d'une passe. La **pause maximale** isole le pire arrêt observé : c'est la métrique qui décide si une requête dépasse son délai.

Un exemple de lecture : si deux collecteurs ont le même cumul de pauses mais des nombres différents, celui qui fait moins de pauses les fait plus longues. Pour une API interactive, une pause longue est plus gênante qu'une série de pauses courtes. Pour un traitement par lots, le cumul et le débit priment.

Le débit d'allocation est calculé à partir des octets demandés et de la durée : il ne mesure pas la vitesse du GC, mais la vitesse à laquelle le programme a produit des déchets. Il sert surtout à vérifier que les quatre configurations ont bien exécuté la même charge.

## G1 et l'objectif de pause

`-XX:MaxGCPauseMillis=20` n'est pas une garantie, c'est un **objectif**. La JVM adapte la taille des régions jeunes et le rythme des collectes pour s'en approcher, mais elle ne peut pas arrêter le programme plus vite que le travail de copie ne l'exige. Sur cette charge, les pauses maximales restent faibles parce que les blocs meurent jeunes et que les collectes sont surtout jeunes. L'objectif ne change donc pas radicalement le tableau : il influence les réglages internes, pas la nature du travail.

C'est une leçon importante : avant de régler un collecteur, il faut savoir **quelle collecte** domine. Un objectif de pause sur un programme qui ne fait que des collectes jeunes ne produira pas l'effet attendu sur les collectes anciennes. Inversement, un programme qui promeut massivement vers Old aura des pauses très différentes, même avec les mêmes options.

<div class="box piege" markdown="1">
Piège : comparer des débits sans comparer les charges

Un collecteur peut sembler meilleur simplement parce qu'il a alloué moins, ou parce que la JVM a changé la taille des régions. Ici, le programme imprime les octets alloués, et les quatre configurations allouent exactement 8 Gio. Sans cette vérification, la comparaison serait invalide. La règle : vérifier que la charge est identique avant de comparer les temps.
</div>

## Ce que le petit tas ne dit pas

Un tas de 128 Mio et des blocs de 256 Kio ne représentent pas une application de production. Les conclusions sont donc **locales** : elles décrivent ce programme, sur cette machine, avec ces options. Pour choisir un collecteur en production, il faut rejouer la campagne avec le tas réel, les objets réels et le profil de trafic réel. Le protocole, lui, se transpose : mêmes options, plusieurs passes, charge vérifiée, lecture des pauses et du débit.

| Besoin dominant | Collecteur à essayer | Pourquoi |
|---|---|---|
| petit lot, démarrage rapide | Serial | overhead minimal |
| débit maximal, lots | Parallel | threads jeunes efficaces |
| latence interactive | G1 | découpage en régions |
| très gros tas, pauses courtes | G1 ou ZGC | selon version et SLA |

## TP guidé : ajouter ZGC

1. Vérifiez que votre JDK 17 propose ZGC (`java -XX:+UseZGC -version`).
2. Ajoutez une configuration `ZGC` au script, avec `-XX:+UseZGC`.
3. Exécutez trois passes et ajoutez la ligne au tableau de l'analyseur.
4. Comparez la durée et la pause maximale à G1.
5. Expliquez pourquoi ZGC peut être plus lent en débit sur un petit tas.

## Exercices

★ **8.1** Pourquoi le script fixe-t-il `-Xms128m` et `-Xmx128m` à la même valeur ?

★★ **8.2** Un collecteur affiche une pause maximale de 1,6 ms mais un cumul de 53 ms. Un autre affiche une pause maximale de 1,7 ms et un cumul de 27 ms. Lequel préférez-vous pour une API à 100 requêtes/s ? Pour un batch nocturne ?

★★★ **8.3** Proposez un protocole qui mesure l'impact du collecteur sur le p99 d'une API HTTP, sans confondre l'effet du GC avec celui de la charge. Quelles traces et quels indicateurs synchroniser ?

## Mini-projet

Écrivez `choisir_gc.py` qui lit le tableau produit par l'analyseur et recommande un collecteur selon trois profils : `latence`, `debit`, `memoire`. La recommandation doit citer les chiffres qui la justifient et refuser de conclure si les charges ne sont pas identiques.

## À retenir

- Un collecteur arbitre entre débit, latence et empreinte.
- Un objectif de pause est une cible, pas une garantie.
- Vérifier la charge avant de comparer les collecteurs.
- Les conclusions d'un petit tas ne se transposent pas telles quelles en production.

# Un budget de performance qui échoue vraiment {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- transformer des mesures en seuils vérifiables ;
- écrire un script qui lit JMH, Gatling, GC et JUnit ;
- provoquer un échec contrôlé et lire son code de sortie ;
- intégrer le budget dans une chaîne d'intégration.
</div>

<div class="box clair" markdown="1">
En clair

Une campagne de mesures produit un rapport ; un **budget** produit une décision. Le budget fixe des seuils — l'index doit être au moins 50 fois plus rapide, le p95 doit rester sous 50 ms, la pause G1 sous 50 ms, les tests doivent passer — et refuse la livraison si un seul seuil est franchi. C'est la différence entre « on a mesuré » et « on ne peut plus régresser sans le savoir ».
</div>

## Des seuils, pas des espoirs

Le script `verifier_budget.py` lit les fichiers produits par les chapitres précédents : le JSON JMH, les deux fichiers Gatling, les journaux GC et les rapports Surefire. Il ne relance aucune mesure : il vérifie des **artefacts**. C'est volontaire, car un budget doit pouvoir tourner vite en intégration continue, sur les résultats d'une campagne complète.

```python
"""Vérifie un budget de performance à partir des mesures de la campagne.

Usage : python outils/verifier_budget.py [--p95-max MS]
Sort avec le code 1 si une seule ligne du budget est franchie.
"""
import argparse
import glob
import json
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

from resumer_gatling import lire


def jmh(chemin):
    donnees = json.load(open(chemin, encoding="utf-8"))
    return {e["benchmark"].rsplit(".", 1)[-1]: e["primaryMetric"]["score"] for e in donnees}


def pauses_max_g1():
    maximum = 0.0
    for chemin in glob.glob("target/gc/G1-*.log"):
        for ligne in open(chemin, encoding="utf-8", errors="replace"):
            if " Pause " in ligne:
                trouve = re.search(r"([0-9]+(?:[.,][0-9]+)?)ms\s*$", ligne)
                if trouve:
                    maximum = max(maximum, float(trouve.group(1).replace(",", ".")))
    return maximum


def tests():
    total = echecs = 0
    for chemin in glob.glob("target/surefire-reports/TEST-*.xml"):
        racine = ET.parse(chemin).getroot()
        total += int(racine.get("tests", 0))
        echecs += int(racine.get("failures", 0)) + int(racine.get("errors", 0))
    return total, echecs


def main():
    parseur = argparse.ArgumentParser()
    parseur.add_argument("--p95-max", type=float, default=50.0,
                         help="plafond du 95e centile de la recherche indexée, en millisecondes")
    options = parseur.parse_args()

    resultats = []
    scores = jmh("target/jmh-resultat.json")
    for lent, rapide, libelle in (("isbnLineaire", "isbnIndexe", "ISBN"),
                                  ("titreLineaire", "titreIndexe", "titre")):
        if lent in scores and rapide in scores:
            seuil = scores[lent] / 50
            resultats.append((f"{libelle} indexé au moins 50 fois plus rapide",
                              scores[rapide] <= seuil,
                              f"{scores[lent] / scores[rapide]:.0f} fois"))
    if "concatenationPlus" in scores and "concatenationBuilder" in scores:
        gain = scores["concatenationBuilder"] / scores["concatenationPlus"]
        resultats.append(("StringBuilder au moins 20 fois plus rapide", gain >= 20, f"{gain:.0f} fois"))

    if pathlib.Path("target/gatling-lent.js").exists() and pathlib.Path("target/gatling-indexe.js").exists():
        lent = lire("target/gatling-lent.js")
        indexe = lire("target/gatling-indexe.js")
        resultats.append(("charge indexée sans échec", indexe["ko"] == 0, f"{indexe['ok']} OK"))
        resultats.append(("moyenne indexée sous 60 % de la lente",
                          indexe["moyenne"] <= lent["moyenne"] * 0.60,
                          f"{100 * indexe['moyenne'] / lent['moyenne']:.0f} %"))
        resultats.append((f"p95 indexé sous {options.p95_max:g} ms",
                          indexe["p95"] <= options.p95_max, f"{indexe['p95']:.0f} ms"))
    if glob.glob("target/gc/G1-*.log"):
        maximum = pauses_max_g1()
        resultats.append(("pause G1 sous 50 ms", maximum < 50, f"{maximum:.1f} ms"))
    nb_tests, echecs = tests()
    resultats.append(("suite de tests verte", nb_tests > 0 and echecs == 0,
                      f"{nb_tests} tests, {echecs} échec(s)"))

    print("Budget de performance")
    print("-" * 66)
    for libelle, ok, detail in resultats:
        print(f"[{'OK' if ok else 'KO'}] {libelle:44} {detail}")
    total_ok = sum(1 for _, ok, _ in resultats if ok)
    print(f"\n{total_ok}/{len(resultats)} lignes respectées")
    if total_ok != len(resultats):
        sys.exit(1)


if __name__ == "__main__":
    main()
```

Huit lignes sont vérifiées : deux gains JMH, un gain de concaténation, l'absence d'échec Gatling, la moyenne indexée, le p95 indexé, la pause G1 et la suite de tests. Chaque ligne affiche `OK` ou `KO`, la valeur mesurée et le seuil. Le script sort avec le code 1 dès qu'une ligne échoue.

```bash
PYTHONIOENCODING=utf-8 python outils/verifier_budget.py
```

<p class="res">Résultat</p>

```text
Budget de performance
------------------------------------------------------------------
[OK] ISBN indexé au moins 50 fois plus rapide     16359 fois
[OK] titre indexé au moins 50 fois plus rapide    509 fois
[OK] StringBuilder au moins 20 fois plus rapide   22 fois
[OK] charge indexée sans échec                    400 OK
[OK] moyenne indexée sous 60 % de la lente        18 %
[OK] p95 indexé sous 50 ms                        5 ms
[OK] pause G1 sous 50 ms                          1.4 ms
[OK] suite de tests verte                         7 tests, 0 échec(s)

8/8 lignes respectées
```

Les huit lignes passent. Le budget n'est pas une décoration : il nomme les contrats que la campagne considère comme acquis. Si une optimisation future dégrade l'index, le gain tombe sous 50 et la ligne devient rouge. Si un changement de collecteur allonge les pauses, la ligne GC devient rouge. Si un test casse, la ligne JUnit devient rouge.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="390" viewBox="0 0 780 390" role="img">
<defs>
<marker id="bu-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="bu-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="bu-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="bu-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="bu-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="bu-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="bu-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="390.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Un budget transforme une campagne en garde-fou</text><rect x="28.0" y="68.0" width="124.0" height="106.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="90.0" y="96.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2f7ed8" font-weight="700" text-anchor="middle">JMH</text><text x="90.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">index ≥ 50×</text><text x="90.0" y="138.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">StringBuilder ≥ 20×</text><line x1="90.0" y1="174.0" x2="90.0" y2="214.0" stroke="#2f7ed8" stroke-width="2"/><rect x="228.0" y="68.0" width="124.0" height="106.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.6"/><text x="290.0" y="96.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#7b4bb3" font-weight="700" text-anchor="middle">Gatling</text><text x="290.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">0 échec</text><text x="290.0" y="138.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">moyenne, p95</text><line x1="290.0" y1="174.0" x2="290.0" y2="214.0" stroke="#7b4bb3" stroke-width="2"/><rect x="428.0" y="68.0" width="124.0" height="106.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.6"/><text x="490.0" y="96.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#c26a00" font-weight="700" text-anchor="middle">GC</text><text x="490.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">pause G1</text><text x="490.0" y="138.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">&lt; 50 ms</text><line x1="490.0" y1="174.0" x2="490.0" y2="214.0" stroke="#c26a00" stroke-width="2"/><rect x="628.0" y="68.0" width="124.0" height="106.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="690.0" y="96.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2e9b4f" font-weight="700" text-anchor="middle">JUnit</text><text x="690.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">suite verte</text><text x="690.0" y="138.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">et non vide</text><line x1="690.0" y1="174.0" x2="690.0" y2="214.0" stroke="#2e9b4f" stroke-width="2"/><line x1="90.0" y1="214.0" x2="690.0" y2="214.0" stroke="#0f3a5f" stroke-width="2"/><line x1="390.0" y1="214.0" x2="390.0" y2="248.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#bu-a)"/><rect x="260.0" y="248.0" width="260.0" height="58.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.6"/><text x="390.0" y="272.0" font-family="Consolas, 'Courier New', monospace" font-size="10.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">verifier_budget.py</text><text x="390.0" y="291.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">lit les mesures, pas les intentions</text><line x1="390.0" y1="306.0" x2="390.0" y2="330.0" stroke="#2e9b4f" stroke-width="2" marker-end="url(#bu-g)"/><rect x="270.0" y="330.0" width="240.0" height="44.0" rx="8" fill="#eaf6ee" stroke="#2e9b4f" stroke-width="1.6"/><text x="390.0" y="357.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">code 0 : tout tient</text><line x1="520.0" y1="277.0" x2="612.0" y2="277.0" stroke="#d9472b" stroke-width="2" marker-end="url(#bu-r)"/><rect x="612.0" y="252.0" width="140.0" height="50.0" rx="8" fill="#fbeae6" stroke="#d9472b" stroke-width="1.6"/><text x="682.0" y="272.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#d9472b" font-weight="700" text-anchor="middle">code 1</text><text x="682.0" y="290.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">ligne KO nommée</text>
</svg><figcaption>Chaque source de mesure alimente une porte. Le script agrège les portes et renvoie un code de sortie unique : 0 si tout tient, 1 si une ligne échoue.</figcaption></figure>

## Provoquer l'échec

Un budget qui ne peut pas échouer n'est pas un budget. Le second script abaisse volontairement le plafond du p95 à 1 ms, en dessous de la valeur mesurée. Le script doit alors échouer, et la campagne doit prouver qu'elle sait lire ce code de sortie.

```bash
if PYTHONIOENCODING=utf-8 python outils/verifier_budget.py --p95-max 1; then
    code=0
else
    code=$?
fi
echo "code de sortie=$code"
```

<p class="res">Résultat</p>

```text
Budget de performance
------------------------------------------------------------------
[OK] ISBN indexé au moins 50 fois plus rapide     16359 fois
[OK] titre indexé au moins 50 fois plus rapide    509 fois
[OK] StringBuilder au moins 20 fois plus rapide   22 fois
[OK] charge indexée sans échec                    400 OK
[OK] moyenne indexée sous 60 % de la lente        18 %
[KO] p95 indexé sous 1 ms                         5 ms
[OK] pause G1 sous 50 ms                          1.4 ms
[OK] suite de tests verte                         7 tests, 0 échec(s)

7/8 lignes respectées
code de sortie=1
```

Le script affiche sept lignes `OK` et une ligne `KO`, puis un code de sortie 1. Le wrapper du chapitre capture ce code sans interrompre la campagne, l'affiche, et le script de chapitre se termine normalement. C'est le comportement attendu : un échec de budget est un **résultat**, pas un plantage de l'outil.

La ligne KO nomme le seuil et la valeur : `p95 indexé sous 1 ms` avec la valeur réelle. Un développeur peut corriger soit la performance, soit le seuil, mais il ne peut pas ignorer la décision. C'est tout l'intérêt d'un budget explicite : il rend le compromis visible.

## Choisir les seuils

Un seuil trop laxiste ne détecte rien ; un seuil trop serré échoue au moindre bruit. Les seuils du chapitre sont volontairement larges : 50 fois pour JMH, 20 fois pour les chaînes, 60 % de la moyenne lente, 50 ms de p95. Ils laissent de la marge à la variabilité de la machine tout en détectant une régression structurelle.

| Seuil | Valeur | Justification |
|---|---|---|
| ISBN indexé | ≥ 50× | l'écart attendu est de plusieurs ordres de grandeur |
| titre indexé | ≥ 50× | l'index doit rester nettement gagnant |
| StringBuilder | ≥ 20× | le coût quadratique du `+` doit rester visible |
| Gatling sans échec | 0 KO | un échec HTTP est un défaut, pas du bruit |
| moyenne indexée | ≤ 60 % de la lente | le gain doit être perceptible |
| p95 indexé | ≤ 50 ms | contrat de latence de l'atelier |
| pause G1 | < 50 ms | seuil de confort interactif |
| tests | 0 échec | un test rouge invalide la campagne |

Les seuils doivent être versionnés avec le code. Un budget qui vit dans un tableur ou dans la tête d'un développeur n'est pas un budget, c'est une intention.

<div class="box piege" markdown="1">
Piège : un budget qui dépend de la machine

Les scores JMH et Gatling varient d'une machine à l'autre. Un seuil absolu — « 3 ms de moyenne » — peut être vert sur le poste du développeur et rouge en intégration continue. Préférez des **rapports** entre deux mesures de la même campagne, ou des seuils avec une marge explicite. Pour les centiles, fixez le seuil sur la machine cible, pas sur un ordinateur portable.
</div>

## Intégrer le budget

Dans une chaîne d'intégration, le budget s'exécute après la campagne, pas à sa place. La séquence est : construire, tester, mesurer, vérifier. Si le budget échoue, la chaîne s'arrête avant le déploiement. Le rapport de campagne reste archivé, ce qui permet de comparer la régression à la dernière version verte.

Une variante consiste à faire du budget un **rapport** non bloquant pendant l'expérimentation, puis bloquant dès que les seuils sont stabilisés. C'est une décision d'équipe, pas une décision technique : le budget doit être assez fiable pour être cru, assez strict pour être utile.

## TP guidé : ajouter une porte

1. Ajoutez une ligne qui vérifie que le maximum Gatling reste sous 250 ms.
2. Lancez le budget : la ligne doit être verte.
3. Abaissez le seuil à 1 ms et vérifiez que le script échoue.
4. Restaurez le seuil.
5. Expliquez pourquoi cette porte est plus fragile qu'un rapport entre deux mesures.

## Exercices

★ **9.1** Pourquoi le budget lit-il les artefacts de la campagne au lieu de relancer JMH et Gatling lui-même ?

★★ **9.2** Un budget passe sur votre machine mais échoue en intégration continue. Citez trois causes possibles et proposez une correction pour chacune.

★★★ **9.3** Concevez un budget pour une API qui doit tenir 100 requêtes par seconde avec un p99 sous 200 ms. Quelles mesures, quels seuils et quelle tolérance au bruit ?

## Mini-projet

Ajoutez au budget une porte qui compare le p95 de la campagne indexée à celui de la campagne précédente, archivée dans `target/budget-precedent.json`. Le script doit refuser une régression de plus de 20 % et expliquer la comparaison.

## À retenir

- Un budget transforme des mesures en décision.
- Il lit des artefacts et renvoie un code de sortie.
- Un échec de budget est un résultat, pas un plantage.
- Les seuils doivent être versionnés, justifiés et adaptés à la machine cible.

# Campagne complète et bilan {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- dérouler la campagne de bout en bout ;
- vérifier l'état final et le nombre de sorties ;
- distinguer ce qui est prouvé de ce qui ne l'est pas ;
- préparer la suite de la série.
</div>

<div class="box clair" markdown="1">
En clair

Une campagne n'est pas une collection de commandes : c'est un **protocole**. Elle part d'un état propre, construit, démarre le serveur, exécute les chapitres dans l'ordre, arrête le serveur et conserve chaque sortie. Ce chapitre rejoue le protocole complet, vérifie l'état final et dresse le bilan honnête de ce que les mesures permettent d'affirmer.
</div>

## Le conducteur

`executer.py` est le chef d'orchestre. Il supprime `sorties/` et les mesures précédentes, prépare async-profiler, construit le jar, démarre le serveur, attend `/sante`, puis exécute chaque script de chapitre. Si un script échoue, la campagne s'arrête avec son code et les 3 000 derniers caractères de sa sortie.

```python
def main():
    shutil.rmtree(ICI / "sorties", ignore_errors=True)
    for nom in ("jfr", "profils", "gc", "gatling"):
        shutil.rmtree(ICI / "target" / nom, ignore_errors=True)
    print("outils de profilage", flush=True)
    subprocess.run([BASH, "outils/preparer-async-profiler.sh"], cwd=ICI, check=True,
                   env=dict(os.environ, MSYS_NO_PATHCONV="1"))
    print("construction", flush=True)
    subprocess.run([BASH, "-c", "mvn -q -DskipTests package"], cwd=ICI, check=True)
    if not (ICI / "target" / "benchmarks.jar").exists():
        raise SystemExit("target/benchmarks.jar introuvable")

    journal = (ICI / "target" / "serveur.log").open("w", encoding="utf-8")
    proc = subprocess.Popen(
        ["java", "-cp", "target/classes", "fr.exemple.bibliotheque.charge.ServeurBibliotheque",
         "8098", "20000"],
        cwd=ICI, stdout=journal, stderr=subprocess.STDOUT,
        env=dict(os.environ, NO_COLOR="1", PYTHONIOENCODING="utf-8"))
    try:
        attendre_serveur(proc)
        print("serveur prêt sur", BASE, flush=True)
        for dossier in sorted((ICI / "chapitres").iterdir()):
            if not dossier.is_dir():
                continue
            print(dossier.name, flush=True)
            cible = ICI / "sorties" / dossier.name
            cible.mkdir(parents=True, exist_ok=True)
            for script in sorted(dossier.glob("[0-9]*.sh")):
                debut = time.time()
                code, sortie = bash(script)
                (cible / (script.stem + ".txt")).write_text(sortie + "\n", encoding="utf-8")
                print(f"  {script.name:<32} code {code}  {time.time() - debut:5.0f} s", flush=True)
                if code != 0:
                    sys.exit(f"{script} : code {code}\n{sortie[-3000:]}")
    finally:
        arreter(proc)
        journal.close()
```

Le `finally` arrête le serveur même si un chapitre échoue. C'est une précaution indispensable : un port occupé par un serveur orphelin ferait échouer la campagne suivante. Le serveur écrit son journal dans `target/serveur.log`, ce qui permet de distinguer un problème de campagne d'un problème d'application.

## L'état final

À la fin de la campagne, le serveur tourne toujours. Les routes `/stats` et `/sante` donnent l'état du catalogue, et la comparaison Gatling rappelle le gain obtenu.

```bash
api /stats
api /sante
PYTHONIOENCODING=utf-8 python outils/comparer_gatling.py target/gatling-lent.js target/gatling-indexe.js
```

<p class="res">Résultat</p>

```text
{"livres":20000,"clesIndex":20000,"constructionMs":281}
{"statut":"UP"}
Mode          Requêtes     OK   KO   Moyenne     p95     p99     Max
----------------------------------------------------------------------
lent               400    400    0      17 ms    25 ms    49 ms    73 ms
indexé             400    400    0       3 ms     5 ms     6 ms     7 ms

Gain sur la moyenne : 5.7 fois
Gain sur le p95    : 5.0 fois
```

Le nombre de livres et de clés n'a pas changé : aucune mesure n'a modifié le catalogue. La santé est `UP`. La comparaison Gatling reprend les deux campagnes et affiche les rapports. C'est la preuve de bout en bout : le même serveur, la même requête, deux stratégies.

## Compter les preuves

Le dernier script compte les fichiers de `sorties/`. Il en trouve 16, car son propre fichier n'est pas encore écrit au moment du comptage. Après son exécution, le dossier en contient 17.

```bash
find sorties -name '*.txt' | wc -l
```

<p class="res">Résultat</p>

```text
16
```

Ce décalage est volontaire et documenté : le script se compte lui-même en s'excluant. Il évite un total faux et rappelle qu'une campagne est un ensemble de fichiers, pas un discours. Les 17 sorties couvrent les versions, les tests, l'état, JMH, l'allocation, la trace GC, JFR, async-profiler, deux campagnes Gatling, l'état de l'index, la comparaison, le tableau GC, le budget, le budget rouge et le bilan.

| Chapitre | Scripts | Preuve principale |
|---|---|---|
| 1 | 3 | versions, 7 tests, état initial |
| 2 | 1 | tableau JMH complet |
| 3 | 2 | octets par opération, trace GC |
| 4 | 2 | résumé JFR, méthodes et allocations |
| 5 | 1 | profils CPU et allocation |
| 6 | 1 | campagne lente |
| 7 | 2 | état indexé, comparaison |
| 8 | 1 | quatre collecteurs, trois passes |
| 9 | 2 | budget vert, budget rouge |
| 10 | 2 | état final, comptage |

## Ce qui est prouvé

La campagne prouve que, sur ce catalogue de 20 000 livres, la recherche indexée renvoie le même résultat que la recherche linéaire, qu'elle est nettement plus rapide en micro-benchmark et en charge HTTP, qu'elle alloue beaucoup moins, et que le budget détecte une régression. Elle prouve aussi que les outils de profilage convergent : JFR et async-profiler désignent la même charge CPU et la même classe allouée.

Elle ne prouve pas que l'application est rapide en production. Le catalogue est en mémoire, le réseau est local, la base de données est absente, les utilisateurs sont simulés et la machine est un poste de travail. Ces limites ne sont pas des excuses : elles délimitent le domaine de validité des chiffres.

## Ce qui n'est pas vérifié

| Non vérifié | Pourquoi | Comment le vérifier |
|---|---|---|
| comportement sous 10 000 utilisateurs | capacité de la machine | test distribué, environnement dédié |
| latence réseau réelle | boucle locale | injection depuis un autre hôte |
| coût de la persistance | catalogue en mémoire | ajouter une base et mesurer |
| stabilité sur 24 h | campagne de quelques minutes | soak test, métriques continues |
| effet du JIT à long terme | forks courts | profils de production, JFR continu |

Un livre de performance honnête écrit ces limites. Un chiffre sans domaine de validité est un slogan.

## Bilan de la série

Ce tome ferme la boucle ouverte par les premiers : la bibliothèque a été construite, testée, conteneurisée, sécurisée, observée, puis mesurée. Les mécanismes des tomes précédents — Spring, JPA, HTTP, conteneurs — ne disparaissent pas ; ils deviennent le contexte dans lequel une mesure prend sens. Savoir écrire un contrôleur ne dit rien de sa latence ; savoir la mesurer, si.

Le prochain tome pourra prolonger cette démarche vers la production : déploiement, supervision continue, tests de montée en charge distribués, ou optimisation de la persistance. Les outils et le budget de ce tome fournissent la base : une campagne reproductible, des sorties réelles et des seuils qui échouent.

<div class="box piege" markdown="1">
Piège : conclure au-delà des mesures

« L'index est 16 000 fois plus rapide » est vrai pour la recherche d'ISBN en micro-benchmark. « L'application est 16 000 fois plus rapide » est faux : le gain de bout en bout est de l'ordre de quelques unités, car le reste du serveur ne change pas. Une mesure a un périmètre ; une conclusion qui l'élargit sans mesure devient une croyance.
</div>

## TP guidé : rejouer et comparer

1. Lancez `python executer.py` sur une copie du projet.
2. Notez les scores JMH et Gatling.
3. Relancez la campagne une seconde fois.
4. Comparez les rapports, pas les valeurs absolues.
5. Identifiez les indicateurs stables et ceux qui varient le plus.

## Exercices

★ **10.1** Pourquoi le serveur est-il arrêté dans un `finally` plutôt qu'à la fin normale du script ?

★★ **10.2** Le comptage des sorties affiche 16 avant l'écriture du 17e fichier. Comment vérifier que la campagne a bien produit tous les fichiers attendus, sans dépendre de ce décalage ?

★★★ **10.3** Proposez une version distribuée de la campagne : Gatling sur une machine, serveur sur une autre, JFR collecté à distance. Quels problèmes de synchronisation et de mesure faut-il anticiper ?

## Mini-projet

Écrivez `verifier_campagne.py` qui lit `sorties/` et vérifie : 17 fichiers, 7 tests sans échec, budget vert, budget rouge avec code 1, et présence des deux fichiers Gatling. Il doit produire un rapport lisible et un code de sortie non nul si un invariant manque.

## À retenir

- Une campagne est un protocole reproductible, pas une suite de commandes.
- Le serveur est arrêté dans un `finally`, même en cas d'échec.
- 17 sorties réelles couvrent les mesures du tome.
- Les limites doivent être écrites : elles délimitent la validité des chiffres.

# Annexe A — Corrigés des exercices {.annexe .a}

**Chapitre 1.** ★ Pour garantir que chaque fichier vient de la campagne courante et qu'aucune mesure ancienne ne se glisse dans le dossier. Un dossier partiel est plus dangereux qu'un dossier vide, car il donne l'illusion d'une preuve. ★★ Le pool de 16 threads borne la concurrence ; avec 200 threads, on mesurerait surtout la commutation de contexte et la pression mémoire, pas la capacité du catalogue. La latence pourrait augmenter alors que le débit stagne. ★★★ Un benchmark qui normalise chaque titre et consomme la longueur totale, puis un benchmark qui cherche dans un catalogue dont les titres sont déjà normalisés. Les deux doivent renvoyer le même total ; seul le travail de normalisation change.

**Chapitre 2.** ★ `Level.Invocation` reconstruirait le catalogue de 20 000 livres à chaque appel mesuré : le coût de préparation dominerait le coût de recherche. `Level.Trial` prépare une fois par fork, ce qui isole la mesure et garantit un état identique. ★★ Le score est plus petit que son erreur : on ne peut pas affirmer qu'il diffère de zéro. Il faut augmenter les itérations, réduire le bruit de la machine, ou choisir une unité plus adaptée. ★★★ Normaliser tous les titres dans `@Setup` et consommer la somme des longueurs dans `@Benchmark` ; pour `subMap`, construire l'index dans `@Setup` et consommer le total retourné. Le `Blackhole` crée la dépendance qui empêche le JIT de supprimer le travail.

**Chapitre 3.** ★ Sans lecture, le JIT peut supprimer l'allocation ou ne jamais toucher les pages. Les deux accès forcent l'écriture et la lecture effectives, et la somme de contrôle rend le résultat observable. ★★ La liste a probablement été optimisée par échappement : elle ne sort pas de la méthode, le JIT peut la remplacer par ses éléments ou la supprimer. Il faut consommer le résultat ou le publier. ★★★ Prendre un histogramme de classes au démarrage, puis toutes les heures, et comparer le jeu d'objets vivants après un GC complet. Une fuite se voit comme une croissance du nombre d'instances vivantes ; une allocation temporaire se voit comme un débit élevé avec un jeu vivant stable.

**Chapitre 4.** ★ `jfr summary` regroupe les événements par type ; les lignes filtrées correspondent à des types différents (`ExecutionSample`, `ObjectAllocationSample`, `GarbageCollection`, `JavaMonitorEnter`, `ThreadPark`), pas à plusieurs mesures du même type. ★★ La charge passe son temps à attendre : verrou, sommeil, entrée-sortie. Le CPU n'est pas le goulot. Il faut mesurer le temps mural, les verrous et les dépendances. ★★★ Tampon de quelques minutes, vidage sur seuil ou rotation, fichiers sur un disque dédié, exclusion des événements à haute fréquence non utiles. Le coût dépend surtout du nombre d'événements et de la taille des piles conservées.

**Chapitre 5.** ★ Le programme de charge n'alloue que des `byte[]` de 256 Kio ; les autres allocations sont négligeables ou trop petites pour être échantillonnées à l'intervalle de 1 Mio. Le profil ne ment pas, il montre ce qui dépasse le seuil. ★★ Non, ce n'est pas un problème CPU : c'est une attente. Il faut mesurer la latence, les verrous, les pools et les appels sortants. Un profil CPU ne voit que le temps où le thread consomme du CPU. ★★★ Additionner les comptes par feuille sur plusieurs fichiers, puis calculer une moyenne et un intervalle par bootstrap. La difficulté est d'aligner des campagnes de durées différentes ; il faut normaliser par le nombre total d'échantillons.

**Chapitre 6.** ★ Une requête envoyée mais non terminée n'a pas de temps de réponse. La compter comme rapide fausserait les centiles ; la compter comme lente nécessiterait une règle arbitraire. Gatling calcule donc sur les requêtes terminées et signale séparément les requêtes en cours ou en échec. ★★ Non : 0 % d'erreur signifie que le serveur a répondu, pas que la réponse était acceptable. Il faut ajouter une assertion sur le p99 ou sur le maximum, par exemple `global().responseTime().percentile3().lt(200)`. ★★★ Un scénario avec trois requêtes pondérées, des assertions par requête et des seuils distincts. Suivre le nombre d'exécutions, le p95 et le p99 par type, pas seulement les agrégats globaux.

**Chapitre 7.** ★ `'z'` n'est pas le plus grand caractère : les accents, les majuscules et les caractères non latins peuvent le dépasser. `'\uffff'` est la plus grande valeur BMP, donc la borne couvre tous les préfixes possibles. ★★ Le code fonctionne : `computeIfAbsent` crée une liste et y ajoute les deux livres. `clesIndex` devient inférieur au nombre de livres, mais la recherche retourne les deux résultats. Le test d'équivalence doit couvrir ce cas. ★★★ Un trie ou un index BK-tree pour les distances d'édition, avec un seuil de tolérance et des tests qui vérifient à la fois le rappel et l'ordre. La tolérance aux fautes change le contrat : il faut la mesurer, pas la supposer.

**Chapitre 8.** ★ Pour empêcher la JVM d'agrandir le tas et de masquer les pauses par plus de mémoire. Un tas fixe rend les configurations comparables. ★★ Pour une API à 100 requêtes/s, le cumul de 53 ms étale les arrêts ; le cumul de 27 ms laisse plus de temps utile, à condition que la pause maximale reste sous le seuil. Pour un batch, le critère principal est la durée totale : choisir le collecteur le plus rapide, puis vérifier les pauses. ★★★ Enregistrer JFR pendant les deux campagnes, synchroniser les horodatages, comparer le p99 des requêtes qui chevauchent une pause GC à celui des autres. Il faut aussi éviter l'omission coordonnée : le générateur doit continuer à envoyer pendant les pauses.

**Chapitre 9.** ★ Parce qu'un budget doit être rapide, déterministe et reproductible. Relancer JMH et Gatling à chaque vérification prendrait des minutes et introduirait une nouvelle source de bruit. Le budget juge les artefacts d'une campagne déjà exécutée. ★★ Machine plus lente, charge de fond, throttling thermique, version de JDK différente. Corrections : exécuter sur un runner dédié, fixer les options, documenter la machine, utiliser des rapports plutôt que des valeurs absolues. ★★★ Mesurer le débit réel, le p99, le taux d'erreur et le temps de montée en charge. Seuils : p99 < 200 ms, erreurs < 1 %, débit ≥ 100 req/s. Tolérance de 20 % sur les rapports, pas sur les valeurs absolues.

**Chapitre 10.** ★ Parce qu'un `finally` s'exécute aussi en cas d'exception ou d'interruption. Sans lui, un serveur orphelin garderait le port et la campagne suivante échouerait. ★★ En établissant la liste des 17 noms attendus et en vérifiant leur présence, plutôt qu'en comptant les fichiers avant la fin. Le script de comptage doit s'exclure explicitement et le manifeste doit être la référence. ★★★ Synchroniser les horloges (NTP), mesurer la latence réseau de base, collecter JFR à distance, isoler le générateur de charge et prévoir un échauffement. La difficulté principale est d'attribuer une latence à la bonne machine et au bon moment.

# Annexe B — Aide-mémoire {.annexe .b}

## JMH

| Élément | Rôle | Piège |
|---|---|---|
| `@Benchmark` | méthode mesurée | code mort si résultat non consommé |
| `@State(Scope.Benchmark)` | état partagé | état modifié pendant la mesure |
| `@Setup(Level.Trial)` | préparation par fork | préparation trop fréquente |
| `@BenchmarkMode` | moyenne ou débit | unité incohérente |
| `@OutputTimeUnit` | unité du score | µs/op vs ops/s |
| `Blackhole.consume` | dépendance du résultat | oubli fréquent |
| `-prof gc` | octets par opération | score nul suspect |
| `-f`, `-wi`, `-i` | forks, warmup, mesure | campagne trop courte |

```bash
java -jar target/benchmarks.jar -wi 3 -i 5 -f 1 -w 1s -r 1s
java -jar target/benchmarks.jar 'CatalogueBenchmark.*' -prof gc
java -jar target/benchmarks.jar -rf json -rff target/jmh-resultat.json
```

## JFR

```bash
java -XX:StartFlightRecording=filename=cpu.jfr,settings=profile,dumponexit=true ...
jfr summary cpu.jfr
jfr print --events jdk.ExecutionSample cpu.jfr
jfr print --json --events jdk.ObjectAllocationSample alloc.jfr > alloc.json
jcmd <pid> JFR.start name=profil settings=profile
jcmd <pid> JFR.dump name=profil filename=profil.jfr
jcmd <pid> JFR.stop name=profil
```

`settings=profile` échantillonne plus que `default`, avec un coût plus élevé. `dumponexit=true` écrit le fichier à la fin normale du processus.

## async-profiler

```bash
java -agentpath:/chemin/libasyncProfiler.so=start,event=itimer,interval=1ms,file=cpu.collapsed ...
java -agentpath:/chemin/libasyncProfiler.so=start,event=alloc,alloc=1m,file=alloc.collapsed ...
```

| Événement | Mesure |
|---|---|
| `cpu` | CPU via perf_events (Linux) |
| `itimer` | CPU par intervalle, portable |
| `alloc` | allocations échantillonnées |
| `lock` | contention de verrous |
| `wall` | temps mural, attentes comprises |

## Gatling

| Indicateur | Sens |
|---|---|
| `mean` | moyenne des temps de réponse |
| `p95` | 95e centile |
| `p99` | 99e centile |
| `max` | maximum observé |
| `ko` | requêtes en échec |
| `allUsers` / `constantUsersPerSec` | modèle ouvert |

```bash
mvn -q gatling:test -Dmode=lent -Dgatling.simulationClass=...SimulationRecherche
```

## Collecteurs

| Option | Collecteur |
|---|---|
| `-XX:+UseSerialGC` | Serial |
| `-XX:+UseParallelGC` | Parallel |
| `-XX:+UseG1GC` | G1 |
| `-XX:MaxGCPauseMillis=20` | objectif de pause G1 |
| `-Xms128m -Xmx128m` | tas fixe |
| `-Xlog:gc:file=gc.log` | journal GC |

## Formules utiles

- Gain en temps : `temps_lent / temps_rapide`.
- Gain en débit : `débit_rapide / débit_lent`.
- Débit d'allocation : `octets_alloués / durée`.
- Loi de Little : `concurrence ≈ débit × latence`.
- Centile : valeur sous laquelle se trouve le pourcentage donné des observations.

## Fichiers de la campagne

| Chemin | Contenu |
|---|---|
| `sorties/chNN/*.txt` | sorties réelles, une par script |
| `target/jmh-resultat.json` | résultats JMH complets |
| `target/jfr/*.jfr` | enregistrements JFR |
| `target/profils/*.collapsed` | profils async-profiler |
| `target/gatling-*.js` | statistiques Gatling |
| `target/gc/*.log` | traces GC |
| `target/serveur.log` | journal du serveur |

# Annexe C — Sources {.annexe .c}

- Java Microbenchmark Harness (JMH), documentation et exemples : <https://openjdk.org/projects/code-tools/jmh/> — modes, états, Blackhole, profilers.
- Java Flight Recorder, documentation Oracle : <https://docs.oracle.com/en/java/javase/17/jfapi/> — enregistrement, événements, outil `jfr`.
- `jfr` command-line tool : <https://docs.oracle.com/en/java/javase/17/docs/specs/man/jfr.html> — `summary`, `print`, `metadata`.
- async-profiler : <https://github.com/async-profiler/async-profiler> — événements, format collapsed, flame graphs.
- Gatling : <https://gatling.io/docs/> — DSL Java, injection ouverte, assertions, rapports.
- Gatling Maven plugin : <https://gatling.io/docs/gatling/reference/current/extensions/maven_plugin/> — exécution et propriétés.
- Java HotSpot Virtual Machine Garbage Collection Tuning Guide : <https://docs.oracle.com/en/java/javase/17/gctuning/> — Serial, Parallel, G1, objectifs de pause.
- `java` launcher : <https://docs.oracle.com/en/java/javase/17/docs/specs/man/java.html> — `-Xlog`, `-XX`, `-agentpath`.
- *The Java Workshop* (David Cuartielles, Andreas Göransson et al.), ouvrage présent dans `Assets/` — a servi de repère général pour la progression pédagogique et les exercices ; aucun texte ni exemple n'en a été recopié.
- *Maven: The Complete Reference* (Tim O'Brien, Jason van Zyl, Brian Fox et al.), ouvrage présent dans `Assets/` — a servi de repère pour la configuration Maven et le plugin Shade ; aucun contenu n'en a été recopié.

Les extraits de code de ce tome sont originaux et appartiennent à la série. Le catalogue, les titres et les ISBN sont fictifs. Les livres de `Assets/` ont servi de plan et de référence ; ils ne sont pas cités comme source de code. Aucun texte, exemple ou jeu de données de `Assets/` n'a été copié.
