% Conception d'API : REST, HATEOAS, GraphQL, gRPC et contrats
<style>
/* propre au tome Conception d'API : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.1pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
table { break-inside: avoid; }
figure.schema { margin: 2mm 0 4mm; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Conception d'API<br>REST, HATEOAS, GraphQL, gRPC</div>
  <div class="s">Un catalogue, quatre façons de le servir,<br>des contrats versionnés et une porte de compatibilité</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Maven · Spring Boot 4.2 · springdoc · GraphQL · gRPC<br>OpenAPI 3.1 et openapi-diff</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingt-cinquième de la série. Il reprend le fil rouge de la bibliothèque — un catalogue de soixante livres, des auteurs, des genres, une disponibilité — et l'expose de plusieurs manières. Le sujet n'est pas « écrire un contrôleur » : c'est **concevoir un contrat**, le documenter, le faire évoluer et vérifier qu'on ne casse pas les clients.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box clair" markdown="1">
Des résultats exécutés, pas des captures d'écran

Toutes les sorties marquées **Résultat** viennent de `code/bibliotheque-api` et ont été produites par `executer.py` sur la machine de l'auteur. Les tests, les spécifications OpenAPI, les requêtes GraphQL, les appels gRPC et les comparaisons de contrats ont réellement été lancés. Les ports (8092 pour HTTP, 9092 pour gRPC), le catalogue et les ISBN sont fixés pour que la campagne soit reproductible ; les versions de bibliothèques sont celles du `pom.xml`.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven, Git Bash sous Windows et Python 3. Le premier lancement télécharge les dépendances Maven (Spring Boot 4.2, springdoc 3.2.1, Spring GraphQL, gRPC 1.72, protobuf) et l'outil `openapi-diff` ; ensuite tout fonctionne hors ligne, sauf ce téléchargement initial. Aucune base de données : le catalogue vit en mémoire, ce qui rend les sorties stables.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Décrire</p>
<p><span class="n">1</span>Le banc d'essai et la promesse d'API</p>
<p><span class="n">2</span>OpenAPI : le contrat lisible par machine</p>
<p><span class="n">3</span>HATEOAS : une API qui se navigue</p>
<p class="tp-part">Faire évoluer</p>
<p><span class="n">4</span>Versionner sans casser</p>
<p><span class="n">5</span>Des erreurs qui parlent</p>
<p class="tp-part">Autres styles</p>
<p><span class="n">6</span>GraphQL : demander ce dont on a besoin</p>
<p><span class="n">7</span>gRPC : le contrat binaire</p>
<p class="tp-part">Prouver la compatibilité</p>
<p><span class="n">8</span>Ce qui s'ajoute, ce qui casse</p>
<p><span class="n">9</span>La porte de contrat</p>
<p><span class="n">10</span>Bilan et reproductibilité</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire</p>
<p><span class="n">C</span>Sources</p>
</div>

# Le banc d'essai et la promesse d'API {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer une API de son implémentation ;
- reconnaître quatre styles d'exposition et ce qu'ils déplacent vers le client ou le serveur ;
- lancer la campagne et lire l'état du catalogue ;
- comprendre pourquoi les tests sont isolés les uns des autres.
</div>

## Une API est une promesse

Une API — *application programming interface* — est ce qu'un client a le droit d'attendre : des adresses, des formes de données, des codes de réponse, des règles d'erreur. Le code qui répond derrière peut changer de base de données, de langue ou de découpage interne ; tant que la promesse tient, les clients continuent de fonctionner.

<div class="box clair" markdown="1">
En clair

Le contrat est la partie de l'API qu'un client peut citer dans un test. Si vous ne pouvez pas écrire « le serveur renvoie ceci pour cette requête », vous avez une implémentation, pas encore une API.
</div>

Un contrôleur Spring n'est pas une API. C'est une implémentation possible d'une API. La différence apparaît le jour où deux équipes évoluent séparément : l'une veut ajouter un champ, l'autre ne doit pas voir son application cesser de lire les réponses. Le contrat est l'objet partagé qui rend cette discussion possible.

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="420" viewBox="0 0 780 420" role="img">
<defs>
<marker id="co-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="co-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="co-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="co-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="co-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="co-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="co-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="420.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Un même catalogue, quatre façons de le servir</text><rect x="40.0" y="58.0" width="130.0" height="60.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.8"/><text x="105.0" y="82.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#0f3a5f" font-weight="700" text-anchor="middle">client</text><text x="105.0" y="100.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">navigateur, mobile,</text><rect x="40.0" y="132.0" width="130.0" height="44.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2"/><text x="105.0" y="159.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#8a96a3" font-weight="600" text-anchor="middle">autre service</text><line x1="170.0" y1="88.0" x2="240.0" y2="88.0" stroke="#2f7ed8" stroke-width="2" marker-end="url(#co-b)"/><line x1="170.0" y1="154.0" x2="240.0" y2="154.0" stroke="#c26a00" stroke-width="2" stroke-dasharray="5 3" marker-end="url(#co-o)"/><rect x="240.0" y="48.0" width="160.0" height="120.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.8"/><text x="320.0" y="74.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#0f3a5f" font-weight="700" text-anchor="middle">contrat</text><text x="320.0" y="98.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">OpenAPI, .graphqls,</text><text x="320.0" y="116.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">.proto</text><text x="320.0" y="142.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">décrit, ne transporte pas</text><rect x="440.0" y="48.0" width="150.0" height="120.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="515.0" y="74.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#2f7ed8" font-weight="700" text-anchor="middle">REST + OpenAPI</text><text x="515.0" y="114.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">JSON sur HTTP</text><text x="515.0" y="136.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">ressources, statuts,</text><text x="515.0" y="150.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">liens HATEOAS</text><rect x="610.0" y="48.0" width="150.0" height="120.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="685.0" y="74.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">GraphQL</text><text x="685.0" y="114.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">un seul point d'entrée</text><text x="685.0" y="136.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">le client choisit</text><text x="685.0" y="150.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">les champs</text><rect x="440.0" y="196.0" width="150.0" height="120.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.8"/><text x="515.0" y="222.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#c26a00" font-weight="700" text-anchor="middle">gRPC</text><text x="515.0" y="262.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">protobuf sur HTTP/2</text><text x="515.0" y="284.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">appels typés,</text><text x="515.0" y="298.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">flux serveur</text><rect x="610.0" y="196.0" width="150.0" height="120.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.8"/><text x="685.0" y="222.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#7b4bb3" font-weight="700" text-anchor="middle">contrat de</text><text x="685.0" y="239.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#7b4bb3" font-weight="700" text-anchor="middle">compatibilité</text><text x="685.0" y="262.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">specs versionnées</text><text x="685.0" y="284.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">openapi-diff,</text><text x="685.0" y="298.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">porte de tests</text><line x1="400.0" y1="84.0" x2="440.0" y2="84.0" stroke="#2f7ed8" stroke-width="1.6" marker-end="url(#co-b)"/><line x1="400.0" y1="108.0" x2="610.0" y2="108.0" stroke="#2e9b4f" stroke-width="1.6" marker-end="url(#co-g)"/><line x1="400.0" y1="132.0" x2="440.0" y2="232.0" stroke="#c26a00" stroke-width="1.6" stroke-dasharray="6 4" marker-end="url(#co-o)"/><line x1="400.0" y1="148.0" x2="610.0" y2="232.0" stroke="#7b4bb3" stroke-width="1.6" stroke-dasharray="4 4" marker-end="url(#co-p)"/><text x="390.0" y="352.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">REST expose des ressources ; GraphQL expose un graphe ;</text><text x="390.0" y="370.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">gRPC expose des méthodes ; le contrat est le point commun.</text><text x="390.0" y="398.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Choisir, c'est décider qui porte la complexité : le serveur ou le client.</text>
</svg>
<figcaption>Le même catalogue exposé en REST, GraphQL et gRPC ; le contrat est le point commun, pas le transport.</figcaption>
</figure>
</figure>

Dans ce livre, un seul catalogue alimente quatre surfaces :

| Surface | Adresse | Ce que le client reçoit | Ce qui est négocié |
|---|---|---|---|
| REST v1 | `/api/v1/livres` | liste JSON minimale | rien, version dans l'URL |
| REST v2 | `/api/v2/livres` | collection HAL paginée | page, taille, genre |
| REST négocié | `/api/livres` | v1 ou v2 selon l'en-tête | `X-API-Version` ou `Accept` |
| GraphQL | `/graphql` | la forme demandée par la requête | champs, arguments |
| gRPC | port 9092 | messages protobuf typés | méthode, flux |

Le catalogue est volontairement déterministe : soixante livres construits par boucles, des ISBN calculés, des genres répartis. Une campagne qui rejouerait deux fois les mêmes commandes doit produire les mêmes nombres. C'est une condition pour qu'un livre imprimé reste vrai.

<div class="box clair" markdown="1">
Le modèle minimal

Un livre tient en un enregistrement Java : `isbn`, `titre`, `auteur`, `annee`, `genre`, `disponible`. Le catalogue ajoute la recherche insensible aux accents, la pagination, l'ajout avec contrôle de doublon et les nouveautés. Aucune de ces règles n'appartient à REST, à GraphQL ou à gRPC : elles sont dans le domaine, et chaque surface les appelle.
</div>

```java
public PageLivre page(String recherche, String genre, int page, int taille) {
    List<Livre> filtres = rechercher(recherche, genre);
    int total = filtres.size();
    int pages = (total + taille - 1) / taille;
    int debut = Math.min(page * taille, total);
    int fin = Math.min(debut + taille, total);
    return new PageLivre(List.copyOf(filtres.subList(debut, fin)), page, taille, total, pages);
}

public List<Livre> rechercher(String recherche, String genre) {
    String texte = normaliser(recherche);
    String famille = normaliser(genre);
    return livres.stream()
            .filter(l -> texte.isEmpty()
                    || normaliser(l.titre()).contains(texte)
                    || normaliser(l.auteur()).contains(texte))
            .filter(l -> famille.isEmpty() || normaliser(l.genre()).equals(famille))
            .sorted((a, b) -> a.isbn().compareTo(b.isbn()))
            .toList();
}

public synchronized Livre ajouter(Livre livre) {
    if (parIsbn(livre.isbn()).isPresent()) {
        throw new LivreDejaPresentException(livre.isbn());
    }
    livres.add(livre);
    return livre;
}

public List<Livre> nouveautes(String genre, int limite) {
    return rechercher("", genre).stream()
            .sorted((a, b) -> Integer.compare(b.annee(), a.annee()))
            .limit(limite)
            .toList();
}
```

La méthode `page` illustre une décision de contrat : une page peut être vide, mais elle a toujours un numéro, une taille, un total et un nombre de pages. Les surfaces REST et GraphQL réutilisent ces quatre valeurs ; gRPC en transporte une partie. Une seule implémentation, plusieurs traductions.

## Rejouer la campagne

Le projet se lance par un script unique. Il construit le jar, démarre le serveur HTTP et gRPC, attend que `/api/v1/livres` réponde, puis exécute les scripts de chapitre dans l'ordre. Chaque sortie est écrite dans `sorties/chNN/nom.txt` ; le texte du livre la reprend telle quelle.

```bash
set -e -o pipefail
java -version 2>&1 | head -1
mvn -version | head -1
curl --version | head -1
python --version
```

<p class="res">Résultat</p>

```text
java version "17.0.12" 2024-07-16 LTS
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
curl 8.21.0 (x86_64-w64-mingw32) libcurl/8.21.0 Schannel zlib/1.3.2 brotli/1.2.0 zstd/1.5.7 libidn2/2.3.8 libpsl/0.21.5 libssh2/1.11.1 WinLDAP
Python 3.12.10
```

Les versions affichées ne sont pas décoratives : elles expliquent pourquoi une commande peut échouer chez un lecteur. Un JDK plus ancien que 17 ne compilera pas ; un Maven absent ne construira rien ; un `curl` minimal ne montrera pas les en-têtes.

Les tests couvrent le catalogue, les deux versions REST, la négociation, le contrat OpenAPI, GraphQL et gRPC. Ils sont lancés avant toute démonstration manuelle : si un test échoue, la campagne s'arrête, car les sorties suivantes n'auraient plus de sens.

```bash
set -e -o pipefail
if ! mvn -q test > target/tests.log 2>&1; then
  tail -40 target/tests.log
  exit 1
fi
grep -h "Tests run" target/surefire-reports/*.txt | sed 's/^/  /'
awk '/Tests run:/ {t += $3; f += $5; e += $7; s += $9}
     END {printf "total : %d tests, %d échec(s), %d erreur(s), %d ignoré(s)\n", t, f, e, s}' \
  target/surefire-reports/*.txt
```

<p class="res">Résultat</p>

```text
  Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.103 s -- in fr.exemple.bibliotheque.api.catalogue.CatalogueTest
  Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 7.462 s -- in fr.exemple.bibliotheque.api.graphql.LivreGraphqlTest
  Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.362 s -- in fr.exemple.bibliotheque.api.grpc.LivreGrpcServiceTest
  Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.524 s -- in fr.exemple.bibliotheque.api.rest.ContratOpenApiTest
  Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.335 s -- in fr.exemple.bibliotheque.api.rest.LivreApiV1Test
  Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.642 s -- in fr.exemple.bibliotheque.api.rest.LivreApiV2Test
  Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.048 s -- in fr.exemple.bibliotheque.api.rest.VersionNegotiationTest
total : 30 tests, 0 échec(s), 0 erreur(s), 0 ignoré(s)
```

Le total compte les exécutions, pas les méthodes : une méthode paramétrée peut produire plusieurs tests. Les rapports Surefire détaillent classe par classe. Un test qui modifie le catalogue partagé est annoté `@DirtiesContext` pour que le contexte Spring soit reconstruit après la classe ; sinon un ajout fait par un test de création rendrait le total de soixante instable pour les tests suivants.

```bash
set -e -o pipefail
api "/api/v2/livres?page=0&taille=2" | python -c '
import json, sys
d = json.load(sys.stdin)
page = d["page"]
premier = d["_embedded"]["livres"][0]
total = page["totalElements"]
pages = page["totalPages"]
taille = page["size"]
isbn = premier["isbn"]
titre = premier["titre"]
print(f"catalogue : {total} livres, {pages} pages de {taille}")
print(f"premier    : {isbn} {titre}")
print("liens      : " + ", ".join(sorted(d["_links"])))
'
api "/api/v1/livres/978-2-0000-0001-3" | python -c '
import json, sys
d = json.load(sys.stdin)
titre = d["titre"]
auteur = d["auteur"]
annee = d["annee"]
print(f"v1         : {titre} — {auteur} ({annee})")
'
```

<p class="res">Résultat</p>

```text
catalogue : 60 livres, 30 pages de 2
premier    : 978-2-0000-0001-3 Les Jardins de l'aube
liens      : first, last, next, self
v1         : Les Jardins de l'aube — Alice Moreau (2001)
```

La première requête interroge la version 2 paginée : soixante livres, trente pages de deux, un premier ISBN et les liens de la page. La seconde interroge la version 1 d'un livre précis et montre que v1 ne transporte que l'ISBN, le titre, l'auteur et l'année. La différence entre les deux représentations est le sujet du chapitre 4.

## Lire un état, pas un écran

Une API se vérifie par des requêtes reproductibles. `curl` affiche le corps ; `-D -` affiche les en-têtes ; `-o /dev/null` les isole ; `-w` mesure un statut ou une durée. Ces quatre réflexes suffisent pour diagnostiquer la majorité des malentendus : un client reçoit du HTML au lieu de JSON, un cache sert une ancienne version, une erreur est renvoyée avec un statut 200.

<div class="box piege" markdown="1">
Un test vert ne prouve pas une API

Les tests de ce chapitre vérifient des comportements internes et quelques réponses HTTP. Ils ne prouvent ni la compatibilité avec un client extérieur, ni la qualité de la documentation, ni la stabilité des contrats dans le temps. C'est précisément ce que les chapitres 2, 8 et 9 ajoutent.
</div>

## TP guidé

1. Lancez `python executer.py` depuis `code/bibliotheque-api`. Relevez le nombre de tests et le nombre de livres.
2. Ouvrez `sorties/ch01/01-versions.txt` et comparez avec votre machine.
3. Appelez `/api/v1/livres?taille=1` et `/api/v2/livres?taille=1` ; repérez un champ présent dans l'une et absent dans l'autre.
4. Modifiez temporairement le port dans `application.properties` et constatez l'échec de la campagne : le script attend 8092.

## Exercices

1. Pourquoi le catalogue est-il construit par boucles plutôt que lu dans un fichier ?
2. Un test ajoute un livre. Quelles classes risquent de voir soixante et un livres si `@DirtiesContext` est oublié ?
3. Citez deux informations qu'une API promet et que le code interne ne promet pas.

## À retenir

- Une API est un contrat observable, pas un contrôleur.
- Le même domaine peut être exposé par plusieurs surfaces ; les règles restent dans le domaine.
- Une campagne reproductible fixe les données, les ports et les versions.
- Les tests qui modifient un état partagé doivent isoler cet état.

# OpenAPI : le contrat lisible par machine {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- produire une spécification OpenAPI à partir du code Spring ;
- séparer les groupes v1 et v2 dans une même application ;
- lire une opération, ses paramètres et ses réponses ;
- distinguer une spécification générée d'un contrat validé.
</div>

## Décrire avant de discuter

OpenAPI est un format JSON (ou YAML) qui décrit des chemins, des opérations, des paramètres, des corps, des réponses et des schémas. Un outil peut le lire pour générer un client, une documentation interactive, des tests de contrat ou une comparaison de versions. Le format ne dit pas si l'API est bonne ; il dit ce qu'elle prétend être.

<div class="box clair" markdown="1">
En clair

Le document OpenAPI est un miroir du code, pas une décision. Tant qu'il n'est pas relu et versionné, il suit les renommages sans que personne ne les ait validés. Le passer en revue, c'est transformer un miroir en contrat.
</div>

Springdoc parcourt les contrôleurs Spring et produit ce document. Trois groupes sont déclarés : `v1`, `v2` et `negocie`. Un groupe n'est pas une version logique : c'est un filtre de chemins qui permet de publier des documents séparés.

```java
    GroupedOpenApi groupeV1() {
        return GroupedOpenApi.builder().group("v1").pathsToMatch("/api/v1/**").build();
    }

    @Bean
    GroupedOpenApi groupeV2() {
        return GroupedOpenApi.builder().group("v2").pathsToMatch("/api/v2/**").build();
    }

    @Bean
    GroupedOpenApi groupeNegocie() {
        return GroupedOpenApi.builder().group("negocie").pathsToMatch("/api/livres").build();
    }
}
```

Le groupe `v1` ne contient que `/api/v1/**`, le groupe `v2` que `/api/v2/**`, le groupe `negocie` que `/api/livres`. Cette séparation évite qu'un client de la version 1 voie apparaître des opérations de la version 2 dans son document. Elle rend aussi les comparaisons de contrats plus lisibles : on compare v1 à v1, v2 à v2.

```bash
set -e -o pipefail
for groupe in v1 v2 negocie; do
  curl -sS "$BASE/v3/api-docs/$groupe" -o "target/openapi-$groupe.brut.json"
  python outils/normaliser_spec.py "target/openapi-$groupe.brut.json" "target/openapi-$groupe.json" >/dev/null
  echo "groupe $groupe"
  python outils/resume_spec.py "target/openapi-$groupe.json"
  echo
done
```

<p class="res">Résultat</p>

```text
groupe v1
titre     : API de la bibliothèque
version   : 2.0.0
openapi   : 3.1.0
serveur   : /
chemins   : 2
  GET    /api/v1/livres                   Lister les livres
  POST   /api/v1/livres                   Ajouter un livre
  GET    /api/v1/livres/{isbn}            Lire un livre par ISBN
schémas   : LivreV1, NouveauLivre, ProblemDetail

groupe v2
titre     : API de la bibliothèque
version   : 2.0.0
openapi   : 3.1.0
serveur   : /
chemins   : 2
  GET    /api/v2/livres                   Lister les livres avec liens
  GET    /api/v2/livres/{isbn}            Lire un livre avec ses liens
schémas   : EntityModelLivreV2, Link, Links, PageMetadata, PagedModelEntityModelLivreV2

groupe negocie
titre     : API de la bibliothèque
version   : 2.0.0
openapi   : 3.1.0
serveur   : /
chemins   : 1
  GET    /api/livres                      Lister les livres, version négociée
schémas   :
```

Le résumé montre pour chaque groupe le titre, la version déclarée, le serveur et les chemins. La version `2.0.0` est celle de l'API entière ; les groupes n'inventent pas de numéro. Le serveur est normalisé à `/` pour que le document ne dépende ni de la machine ni du port.

## Lire une opération

Une spécification se lit de l'extérieur vers l'intérieur : un chemin, une méthode, un identifiant d'opération, des paramètres, des réponses. L'extrait ci-dessous interroge le document v1 et affiche la première opération de collection.

```bash
set -e -o pipefail
python -c '
import json
d = json.load(open("target/openapi-v1.json", encoding="utf-8"))
op = d["paths"]["/api/v1/livres"]["get"]
print("opération :", op.get("operationId"))
print("résumé    :", op.get("summary"))
print("tags      :", ", ".join(op.get("tags", [])))
for p in op.get("parameters", []):
    schema = p.get("schema", {})
    nom = p.get("name")
    emplacement = p.get("in")
    type_ = schema.get("type", "?")
    requis = p.get("required", False)
    print(f"  {nom:10} {emplacement:6} {type_} requis={requis}")
for code, reponse in op["responses"].items():
    for media, valeur in reponse.get("content", {}).items():
        schema = valeur.get("schema", {})
        ref = schema.get("$ref", schema.get("type", "?")).split("/")[-1]
        print(f"  {code} {media} -> {ref}")
'
```

<p class="res">Résultat</p>

```text
opération : lister
résumé    : Lister les livres
tags      : Livres v1
  recherche  query  string requis=False
  genre      query  string requis=False
  page       query  integer requis=False
  taille     query  integer requis=False
  200 */* -> array
```

Chaque paramètre a un nom, un emplacement (`query`, `path`, `header`), un type et un caractère obligatoire. Les réponses associent un code HTTP à un type de média et à un schéma. Cette lecture est celle qu'un générateur de client fera : si un paramètre est absent du document, le client généré ne pourra pas l'envoyer.

<div class="box piege" markdown="1">
Une spécification générée n'est pas un contrat

Springdoc décrit ce que le code expose **maintenant**. Si un champ est renommé, la spécification change au prochain démarrage, sans que personne ne l'ait décidé. Un contrat est une spécification que l'équipe versionne, relit et compare. Le chapitre 9 transforme la spécification en porte : elle est téléchargée, normalisée et comparée à une version commitée.
</div>

## Documentation interactive

Swagger UI lit le document et propose un formulaire pour chaque opération. C'est utile pour explorer, pas pour prouver. L'interface peut envoyer une requête que le client réel n'enverra jamais ; elle ne teste ni les erreurs, ni la négociation, ni la compatibilité.

```bash
set -e -o pipefail
curl -sS -o /dev/null -w "swagger-ui.html      : %{http_code} -> %{redirect_url}\n" "$BASE/swagger-ui.html"
curl -sS -o /dev/null -w "swagger-ui/index.html : %{http_code} (%{content_type})\n" "$BASE/swagger-ui/index.html"
curl -sS -o /dev/null -w "api-docs par defaut  : %{http_code} (%{content_type})\n" "$BASE/v3/api-docs"
```

<p class="res">Résultat</p>

```text
swagger-ui.html      : 302 -> http://127.0.0.1:8092/swagger-ui/index.html
swagger-ui/index.html : 200 (text/html)
api-docs par defaut  : 200 (application/json)
```

Le premier appel redirige vers l'interface, le second sert la page, le troisième montre qu'un document par défaut existe aussi. En production, on restreint souvent l'accès à ces adresses, ou on les désactive : une documentation publique expose la surface d'attaque.

## Annoter sans mentir

Les annotations `@Operation`, `@Parameter` et `@Schema` ajoutent des résumés, des exemples et des contraintes. Elles ne remplacent pas la validation : une annotation `@Min(0)` sur un paramètre est à la fois une contrainte d'exécution et une information du document. Si les deux divergent, le client croit une chose et le serveur en applique une autre.

```java
@GetMapping
@Operation(summary = "Lister les livres avec liens",
        description = "Collection HAL paginée : _links, page et _embedded.livres.")
public PagedModel<EntityModel<LivreDtoV2>> lister(
        @RequestParam(defaultValue = "") String recherche,
        @RequestParam(defaultValue = "") String genre,
        @Parameter(description = "Numéro de page, à partir de 0")
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "10") @Min(1) @Max(50) int taille) {
```

Le `@Parameter` décrit la page, les `@Min` et `@Max` bornent la taille. Le document reprend ces bornes, mais c'est le code qui les fait respecter. La règle est simple : toute contrainte affichée doit être appliquée, et toute contrainte appliquée devrait être affichée.

## TP guidé

1. Ouvrez `target/openapi-v2.json` et cherchez le schéma `EntityModelLivreV2`. Pourquoi ce nom plutôt que `LivreV2` ?
2. Ajoutez une description à un paramètre et régénérez le groupe ; vérifiez qu'elle apparaît.
3. Comparez le nombre d'opérations des groupes v1 et v2.
4. Désactivez Swagger UI dans `application.properties` et constatez le statut renvoyé.

## Exercices

1. Pourquoi séparer les groupes par chemin plutôt que publier un seul document ?
2. Citez deux informations qu'OpenAPI ne peut pas garantir.
3. Un champ `annee` est déclaré `integer` mais le code renvoie une chaîne. Que verra le client généré ?

## À retenir

- OpenAPI décrit la surface ; il ne prouve pas son comportement.
- Springdoc génère, les annotations précisent, la validation applique.
- Un groupe est un filtre de chemins, pas une version.
- Un document généré doit être normalisé avant d'être comparé.

# HATEOAS : une API qui se navigue {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'un lien ajoute à une réponse ;
- construire une collection paginée HAL avec `PagedModel` ;
- nommer les relations d'un élément et d'une collection ;
- suivre les liens plutôt que reconstruire les URL.
</div>

## Le client ne devrait pas deviner

Une réponse REST contient souvent des données et rien d'autre. Le client doit connaître les règles d'URL pour passer à la page suivante, filtrer par genre ou lire un livre. Si le serveur change `/livres` en `/ouvrages`, tous les clients cassent, même si les données sont identiques.

<div class="box clair" markdown="1">
En clair

HATEOAS transforme une réponse en mode d'emploi : « voici la page suivante, voici la fiche de ce livre ». Le client n'a plus besoin de recopier la carte des URL ; il suit les liens que le serveur lui donne.
</div>

HATEOAS — *Hypermedia as the Engine of Application State* — ajoute des liens à la réponse. Le client suit `next`, `prev`, `self` ou `meme-genre` au lieu de composer une adresse. Le serveur peut alors déplacer une ressource sans casser les clients qui suivent les liens.

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="390" viewBox="0 0 780 390" role="img">
<defs>
<marker id="ha-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ha-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ha-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ha-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ha-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ha-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ha-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="390.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">HATEOAS : la réponse indique où aller ensuite</text><rect x="40.0" y="62.0" width="210.0" height="112.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="145.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2f7ed8" font-weight="700" text-anchor="middle">page 0</text><text x="145.0" y="108.0" font-family="Consolas, 'Courier New', monospace" font-size="8.5" fill="#1f2328" font-weight="400" text-anchor="middle">/api/v2/livres?page=0</text><text x="145.0" y="136.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#8a96a3" font-weight="400" text-anchor="middle">_embedded.livres</text><text x="145.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">first, next, last</text><line x1="250.0" y1="118.0" x2="285.0" y2="118.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#ha-a)"/><rect x="285.0" y="62.0" width="210.0" height="112.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.8"/><text x="390.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#0f3a5f" font-weight="700" text-anchor="middle">page 1</text><text x="390.0" y="108.0" font-family="Consolas, 'Courier New', monospace" font-size="8.5" fill="#1f2328" font-weight="400" text-anchor="middle">/api/v2/livres?page=1</text><text x="390.0" y="136.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#8a96a3" font-weight="400" text-anchor="middle">_embedded.livres</text><text x="390.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">prev, self, next</text><line x1="495.0" y1="118.0" x2="530.0" y2="118.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#ha-a)"/><rect x="530.0" y="62.0" width="210.0" height="112.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="635.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2e9b4f" font-weight="700" text-anchor="middle">page 2</text><text x="635.0" y="108.0" font-family="Consolas, 'Courier New', monospace" font-size="8.5" fill="#1f2328" font-weight="400" text-anchor="middle">/api/v2/livres?page=2</text><text x="635.0" y="136.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#8a96a3" font-weight="400" text-anchor="middle">_embedded.livres</text><text x="635.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">prev, self, first</text><rect x="40.0" y="210.0" width="455.0" height="118.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.8"/><text x="267.0" y="236.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#7b4bb3" font-weight="700" text-anchor="middle">la fiche d'un livre</text><text x="267.0" y="258.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#1f2328" font-weight="400" text-anchor="middle">"_links": { "self": "/api/v2/livres/978-2-0000-0001-3",</text><text x="267.0" y="274.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#1f2328" font-weight="400" text-anchor="middle">            "meme-genre": "...?genre=roman" }</text><text x="267.0" y="302.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.2" fill="#8a96a3" font-weight="400" text-anchor="middle">le client suit un lien au lieu de reconstruire une URL</text><rect x="545.0" y="210.0" width="195.0" height="118.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.4"/><text x="642.0" y="236.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#0f3a5f" font-weight="700" text-anchor="middle">pourquoi</text><text x="642.0" y="260.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">le serveur peut changer</text><text x="642.0" y="276.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">ses chemins sans casser</text><text x="642.0" y="292.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">les clients qui suivent</text><text x="642.0" y="308.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">les liens.</text><text x="390.0" y="366.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Une collection paginée se parcourt : first, prev, next, last sont des promesses.</text>
</svg>
<figcaption>Une collection paginée expose first, prev, next et last ; chaque élément expose self, et sa fiche ajoute une relation métier.</figcaption>
</figure>
</figure>

## Construire une page HAL

Spring HATEOAS fournit `EntityModel` pour un élément et `PagedModel` pour une collection. La collection porte `_links`, `page` et `_embedded`. Par défaut, le nom de la collection dérivée du type peut être `livreDtoV2List` ; l'annotation `@Relation` fixe le nom attendu.

```java
@Relation(itemRelation = "livre", collectionRelation = "livres")
@Schema(name = "LivreV2", description = "Représentation d'un livre en version 2, avec genre et disponibilité")
public record LivreDtoV2(
        @Schema(example = "978-2-0000-0001-1") String isbn,
        String titre,
        String auteur,
        int annee,
        String genre,
        boolean disponible) {
```

Les liens sont construits relativement : `/api/v2/livres/...`. Un lien absolu contiendrait l'hôte et le port de la machine, ce qui rendrait la réponse non reproductible et parfois fausse derrière un proxy. Les liens relatifs laissent le client résoudre l'origine.

```java
public PagedModel<EntityModel<LivreDtoV2>> lister(
        @RequestParam(defaultValue = "") String recherche,
        @RequestParam(defaultValue = "") String genre,
        @Parameter(description = "Numéro de page, à partir de 0")
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "10") @Min(1) @Max(50) int taille) {
    Catalogue.PageLivre resultat = catalogue.page(recherche, genre, page, taille);
    List<EntityModel<LivreDtoV2>> livres = resultat.contenu().stream()
            .map(livre -> EntityModel.of(LivreDtoV2.depuis(livre),
                    Link.of("/api/v2/livres/" + livre.isbn()).withSelfRel()))
            .toList();

    List<Link> liens = new ArrayList<>();
    liens.add(Link.of(uri(recherche, genre, page, taille)).withSelfRel());
    liens.add(Link.of(uri(recherche, genre, 0, taille)).withRel("first"));
    liens.add(Link.of(uri(recherche, genre, Math.max(resultat.pages() - 1, 0), taille)).withRel("last"));
    if (page > 0) {
        liens.add(Link.of(uri(recherche, genre, page - 1, taille)).withRel("prev"));
    }
    if (page + 1 < resultat.pages()) {
        liens.add(Link.of(uri(recherche, genre, page + 1, taille)).withRel("next"));
    }
```

Les liens `first` et `last` sont toujours présents ; `prev` et `next` n'apparaissent que s'ils ont un sens. Une page unique n'a ni précédent ni suivant. Cette absence est une information : le client n'a pas à tester un numéro de page, il regarde si le lien existe.

```bash
set -e -o pipefail
api "/api/v2/livres?page=1&taille=2" | python -c '
import json, sys
d = json.load(sys.stdin)
page = d["page"]
liens = ", ".join(rel + " -> " + lien["href"] for rel, lien in d["_links"].items())
print("_links    : " + liens)
print("_embedded : " + ", ".join(d["_embedded"]))
premier = d["_embedded"]["livres"][0]
sous_liens = ", ".join(premier["_links"])
print("élément   : " + premier["isbn"] + " — liens " + sous_liens)
print("page      : " + str(page["number"]) + " / " + str(page["totalPages"] - 1)
      + ", " + str(page["totalElements"]) + " éléments")
'
```

<p class="res">Résultat</p>

```text
_links    : self -> /api/v2/livres?page=1&taille=2, first -> /api/v2/livres?page=0&taille=2, last -> /api/v2/livres?page=29&taille=2, prev -> /api/v2/livres?page=0&taille=2, next -> /api/v2/livres?page=2&taille=2
_embedded : livres
élément   : 978-2-0000-0003-7 — liens self
page      : 1 / 29, 60 éléments
```

Le résultat montre la page demandée, les liens de la collection, le nom du tableau embarqué et les liens d'un élément. `PagedModel` calcule `page.number`, `page.size`, `page.totalElements` et `page.totalPages`. Le client peut afficher la page courante et le nombre total de pages sans deviner la taille.

## Suivre les liens

Le script `suivre_liens.py` part de la première page et suit `next` trois fois. Il ne connaît ni le nombre de pages ni le format des paramètres : il lit le lien.

```bash
set -e -o pipefail
python outils/suivre_liens.py "$BASE" "/api/v2/livres?taille=4" 3
```

<p class="res">Résultat</p>

```text
page  0 sur 14 : Les Jardins de l'aube (978-2-0000-0001-3)
  self : /api/v2/livres?page=0&taille=4
  next : /api/v2/livres?page=1&taille=4
page  1 sur 14 : Les Jardins de l'aube (978-2-0000-0005-1)
  self : /api/v2/livres?page=1&taille=4
  next : /api/v2/livres?page=2&taille=4
page  2 sur 14 : Le Dernier Bibliothécaire (978-2-0000-0009-9)
  self : /api/v2/livres?page=2&taille=4
  next : /api/v2/livres?page=3&taille=4
```

Le nombre de pages visitées dépend du catalogue, pas du script. Si la taille change, le script continue de fonctionner. C'est le test pratique de HATEOAS : un client qui suit les liens survit à un changement de pagination.

<div class="box piege" markdown="1">
Des liens ne rendent pas une API auto-descriptive

Un lien dit *où* aller, pas *ce que l'opération fait* ni *quels droits* il faut. HAL ne décrit pas les formulaires, les transitions autorisées ni les erreurs possibles. HATEOAS réduit le couplage aux URL, il ne remplace ni la documentation ni l'autorisation.
</div>

## TP guidé

1. Demandez `taille=100` et vérifiez quels liens disparaissent.
2. Demandez une page hors domaine (`page=99`) et observez la collection vide et les liens.
3. Retirez temporairement `@Relation` et regardez le nom du tableau `_embedded`.
4. Suivez `meme-genre` depuis un livre et vérifiez que la collection est filtrée.

## Exercices

1. Pourquoi `prev` est-il absent de la page 0 ?
2. Quel est le risque d'un lien absolu `http://127.0.0.1:8092/...` dans une réponse ?
3. Un client peut-il encore fonctionner si le serveur renomme `/api/v2/livres` en `/api/v2/ouvrages` ? À quelles conditions ?

## À retenir

- HATEOAS ajoute des transitions, pas seulement des données.
- `PagedModel` normalise les métadonnées de pagination.
- `@Relation` fixe les noms `_embedded` et les relations.
- Des liens relatifs rendent les réponses indépendantes de l'hôte.

# Versionner sans casser {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comparer le versionnement par URI, par en-tête et par type de média ;
- implémenter une négociation manuelle et détecter les contradictions ;
- annoncer une dépréciation avec `Deprecation`, `Sunset` et `Link` ;
- choisir une stratégie en fonction des clients et du cache.
</div>

## Pourquoi versionner

Une API change : un champ devient obligatoire, un type change, une ressource disparaît. Si tous les clients évoluent en même temps que le serveur, aucun versionnement n'est nécessaire. En pratique, des clients mobiles, des partenaires ou des caches restent sur d'anciennes formes. Versionner, c'est décider combien de temps on porte plusieurs promesses.

<div class="box clair" markdown="1">
En clair

Une version n'est pas un numéro dans une URL : c'est un ensemble de promesses qui reste vrai après la livraison suivante. Choisir une voie de versionnement, c'est choisir où le client écrit cette promesse — dans le chemin, dans un en-tête ou dans un type de média.
</div>

Trois voies sont courantes :

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="400" viewBox="0 0 780 400" role="img">
<defs>
<marker id="ve-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ve-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ve-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ve-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ve-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ve-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ve-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Trois voies pour versionner, un même avertissement</text><rect x="30.0" y="70.0" width="120.0" height="54.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.8"/><text x="90.0" y="94.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#0f3a5f" font-weight="700" text-anchor="middle">client</text><text x="90.0" y="112.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">une requête</text><rect x="190.0" y="52.0" width="260.0" height="92.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="320.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#2f7ed8" font-weight="700" text-anchor="middle">URI</text><text x="320.0" y="98.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">/api/v1/livres</text><text x="320.0" y="126.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">visible, cacheable,</text><text x="320.0" y="138.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">une URL par version</text><rect x="190.0" y="158.0" width="260.0" height="92.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.8"/><text x="320.0" y="182.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#c26a00" font-weight="700" text-anchor="middle">en-tête</text><text x="320.0" y="204.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">X-API-Version: 2</text><text x="320.0" y="232.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">même URL, contenu</text><text x="320.0" y="244.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">négocié</text><rect x="190.0" y="264.0" width="260.0" height="92.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.8"/><text x="320.0" y="288.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#7b4bb3" font-weight="700" text-anchor="middle">type média</text><text x="320.0" y="310.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">Accept: application/</text><text x="320.0" y="324.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">vnd.bibliotheque.v2+json</text><text x="320.0" y="338.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">le plus « REST », le</text><text x="320.0" y="350.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">moins lisible en logs</text><line x1="150.0" y1="94.0" x2="190.0" y2="94.0" stroke="#2f7ed8" stroke-width="1.8" marker-end="url(#ve-b)"/><line x1="150.0" y1="99.0" x2="190.0" y2="190.0" stroke="#c26a00" stroke-width="1.8" stroke-dasharray="5 4" marker-end="url(#ve-o)"/><line x1="150.0" y1="104.0" x2="190.0" y2="292.0" stroke="#7b4bb3" stroke-width="1.8" stroke-dasharray="5 6" marker-end="url(#ve-p)"/><rect x="500.0" y="70.0" width="250.0" height="286.0" rx="10" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.4"/><text x="625.0" y="96.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#0f3a5f" font-weight="700" text-anchor="middle">quand une version part</text><rect x="518.0" y="126.0" width="214.0" height="40.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="530.0" y="143.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#0f3a5f" font-weight="700" text-anchor="start">Deprecation</text><text x="530.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="start">version 1 annoncée</text><rect x="518.0" y="178.0" width="214.0" height="40.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="530.0" y="195.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#0f3a5f" font-weight="700" text-anchor="start">Sunset</text><text x="530.0" y="210.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="start">31 déc. 2027</text><rect x="518.0" y="230.0" width="214.0" height="40.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="530.0" y="247.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#0f3a5f" font-weight="700" text-anchor="start">Link</text><text x="530.0" y="262.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="start">rel="successor-version"</text><rect x="518.0" y="282.0" width="214.0" height="40.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1"/><text x="530.0" y="299.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#0f3a5f" font-weight="700" text-anchor="start">X-API-Version</text><text x="530.0" y="314.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="start">réponse effective</text><text x="390.0" y="386.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Une version est un contrat daté : on l'annonce, on la laisse vivre, puis on l'éteint.</text>
</svg>
<figcaption>Trois façons de sélectionner une version, et les en-têtes qui annoncent la fin de vie.</figcaption>
</figure>
</figure>

| Voie | Exemple | Avantage | Coût |
|---|---|---|---|
| URI | `/api/v1/livres` | visible, cacheable, facile à router | l'URL change à chaque version |
| En-tête | `X-API-Version: 2` | même URL | invisible dans les journaux, cache à configurer |
| Type média | `Accept: application/vnd.bibliotheque.v2+json` | conforme à la négociation HTTP | verbeux, peu lisible |

Ce livre implémente les trois : des contrôleurs dédiés pour `/api/v1` et `/api/v2`, et un contrôleur `/api/livres` qui choisit selon l'en-tête ou le type de média.

## Négocier, puis refuser les contradictions

Le contrôleur sans numéro lit `X-API-Version` et `Accept`. Si les deux indiquent des versions différentes, la requête est ambiguë : elle est refusée avec un statut 400 plutôt que servie au hasard.

```java
static int choisirVersion(String entete, String accept) {
    Integer parEntete = lireEntete(entete);
    Integer parAccept = lireAccept(accept);
    if (parEntete != null && parAccept != null && !parEntete.equals(parAccept)) {
        throw new IllegalArgumentException(
                "X-API-Version=" + parEntete + " contredit Accept=" + accept);
    }
    if (parEntete != null) {
        return parEntete;
    }
    return parAccept != null ? parAccept : 1;
}
```

La version par défaut est 1, et cette réponse porte les en-têtes de dépréciation. Une version 2 demandée explicitement ne les porte pas. Le client sait ainsi qu'il utilise une surface en fin de vie, même s'il n'a rien demandé.

```java
if (version == 2) {
    List<LivreDtoV2> corps = resultat.contenu().stream().map(LivreDtoV2::depuis).toList();
    return ResponseEntity.ok().contentType(demande).header("X-API-Version", "2").body(corps);
}
```

Le corps v2 contient `genre` et `disponible` ; le corps v1 s'arrête à `annee`. Le type de média renvoyé suit la demande : `application/vnd.bibliotheque.v2+json` si le client l'a demandé, sinon `application/json`. Ce détail compte pour les clients qui négocient strictement.

```bash
set -e -o pipefail
python outils/trois_voies.py "$BASE"
```

<p class="res">Résultat</p>

```text
URI v1     200  application/json                               X-API-Version=None Deprecation=-
           champs : annee, auteur, isbn, titre
URI v2     200  application/hal+json                           X-API-Version=None Deprecation=-
           champs : annee, auteur, disponible, genre, isbn, titre
en-tête 2  200  application/json                               X-API-Version=2 Deprecation=-
           champs : annee, auteur, disponible, genre, isbn, titre
Accept v2  200  application/vnd.bibliotheque.v2+json           X-API-Version=2 Deprecation=-
           champs : annee, auteur, disponible, genre, isbn, titre
```

Le tableau produit compare les trois voies : statut, type de média, version annoncée, dépréciation et champs présents. On voit que l'URI v1 et l'en-tête 1 donnent le même corps, mais que seule la voie négociée annonce `Deprecation` et `Sunset`.

```bash
set -e -o pipefail
echo "version 1 (défaut)"
entetes "$BASE/api/livres?taille=1" | tr -d '\r' \
  | grep -Ei '^(HTTP/|X-API-Version|Deprecation|Sunset|Link|Content-Type)' | sed 's/^/  /'
echo "version 2 (en-tête)"
entetes -H "X-API-Version: 2" "$BASE/api/livres?taille=1" | tr -d '\r' \
  | grep -Ei '^(HTTP/|X-API-Version|Deprecation|Content-Type)' | sed 's/^/  /'
```

<p class="res">Résultat</p>

```text
version 1 (défaut)
  HTTP/1.1 200 
  X-API-Version: 1
  Deprecation: true
  Sunset: Wed, 31 Dec 2027 23:59:59 GMT
  Link: </api/v2/livres>; rel="successor-version"
  Content-Type: application/json
version 2 (en-tête)
  HTTP/1.1 200 
  X-API-Version: 2
  Content-Type: application/json
```

Les en-têtes sont la partie la plus utile pour l'exploitation : `Deprecation: true`, `Sunset` avec une date, `Link` vers le successeur. Un client ou un proxy peut les journaliser et alerter. Une dépréciation sans date est une intention ; une dépréciation avec date est un engagement.

<div class="box piege" markdown="1">
Deux versions dans la même URL ne sont pas gratuites

La négociation par en-tête garde une seule URL, mais les caches intermédiaires doivent inclure `X-API-Version` ou `Accept` dans leur clé. Sinon une réponse v2 peut être servie à un client v1. Le versionnement par URI déplace ce problème dans le routeur, ce qui est souvent plus simple à exploiter.
</div>

## Combien de versions garder

Une version se retire quand ses clients ont migré, pas quand l'équipe est fatiguée. La date `Sunset` doit être annoncée assez tôt, accompagnée d'un successeur et d'un guide de migration. En pratique, deux versions simultanées sont déjà un coût de tests, de documentation et de sécurité.

## TP guidé

1. Demandez `X-API-Version: 2` et `Accept: application/vnd.bibliotheque.v1+json` ensemble ; observez le statut et le problème.
2. Demandez `X-API-Version: 3` et observez le message.
3. Comparez les en-têtes de `/api/v1/livres` et `/api/livres`.
4. Proposez une date `Sunset` et vérifiez qu'elle est au format HTTP.

## Exercices

1. Pourquoi refuser une requête qui demande v2 par en-tête et v1 par `Accept` ?
2. Quel en-tête de cache faut-il ajouter si on versionne par `X-API-Version` ?
3. Une API peut-elle supprimer une version sans préavis si aucun client connu ne l'utilise ?

## À retenir

- Versionner, c'est porter plusieurs promesses en parallèle.
- URI, en-tête et type média déplacent le choix à des endroits différents.
- Une contradiction entre deux demandes se refuse, elle ne se devine pas.
- `Deprecation`, `Sunset` et `Link` transforment une intention en contrat daté.

# Des erreurs qui parlent {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- renvoyer des erreurs au format Problem Details (RFC 9457) ;
- distinguer 400, 404 et 409 ;
- exposer les erreurs de validation champ par champ ;
- comprendre pourquoi l'ordre des avis Spring compte.
</div>

## Une erreur est une réponse

Une erreur HTTP n'est pas une exception affichée : c'est une réponse avec un statut, un type de média et un corps. Un client doit pouvoir la traiter sans lire une pile d'appels. Le format Problem Details normalise cinq membres : `type`, `title`, `status`, `detail` et `instance`.

<div class="box clair" markdown="1">
En clair

Un bon message d'erreur répond à trois questions : quelle promesse a échoué, pour quelle requête, et que peut faire le client. Le statut donne la famille, le type donne la règle, le détail donne l'occurrence.
</div>

| Statut | Situation dans la bibliothèque | Type de problème |
|---|---|---|
| 400 | paramètre hors bornes, corps invalide, version contradictoire | `parametre-invalide`, `corps-invalide` |
| 404 | ISBN inconnu | `livre-introuvable` |
| 409 | ISBN déjà présent | `livre-deja-present` |
| 415 | type de média non supporté | géré par Spring |

Le type est une URI qui identifie la famille d'erreur ; le titre est stable ; le détail est propre à la requête. Un client peut tester `type` sans dépendre du texte.

## Un avis, un ordre

Spring Boot fournit son propre avis de gestion des erreurs. Si le vôtre n'est pas prioritaires, certaines exceptions sont interceptées avant lui et le corps n'a plus le format attendu. L'annotation `@Order(Ordered.HIGHEST_PRECEDENCE)` place l'avis de l'application en tête.

```java
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GestionErreurs {

    private static final String BASE = "https://bibliotheque.exemple/problemes/";

    @ExceptionHandler(LivreIntrouvableException.class)
    public ProblemDetail introuvable(LivreIntrouvableException ex, HttpServletRequest requete) {
        return probleme(HttpStatus.NOT_FOUND, "livre-introuvable", "Livre introuvable",
                ex.getMessage(), requete);
    }
```

Chaque méthode traduit une exception métier en problème HTTP. Les exceptions de validation ajoutent une propriété `erreurs`, une liste lisible par un formulaire. Le corps reste un Problem Details : les champs supplémentaires sont autorisés par la RFC.

```java
public ProblemDetail contrainte(ConstraintViolationException ex, HttpServletRequest requete) {
    ProblemDetail detail = probleme(HttpStatus.BAD_REQUEST, "parametre-invalide",
            "Paramètre invalide", "Un ou plusieurs paramètres sortent de leur domaine.", requete);
    List<String> erreurs = new ArrayList<>();
    ex.getConstraintViolations().forEach(v ->
            erreurs.add(v.getPropertyPath() + " : " + v.getMessage()));
    detail.setProperty("erreurs", erreurs);
```

Le piège de l'ordre se double d'un piège de compilation : déclarer `ProblemDetail detail =` au lieu de `detail.` dans une méthode qui a déjà une variable `detail` change le sens du code. Les tests d'erreur attrapent ce genre de faute.

```bash
set -e -o pipefail
python outils/exercer_erreurs.py "$BASE"
```

<p class="res">Résultat</p>

```text
GET ISBN inconnu             404  livre-introuvable    Livre introuvable
                             Aucun livre pour l'ISBN inconnu
POST corps invalide          400  corps-invalide       Corps invalide, 4 erreur(s) de champ
                             Le corps de la requête ne respecte pas le contrat.
POST ISBN déjà présent       409  livre-deja-present   Livre déjà présent
                             Un livre porte déjà l'ISBN 978-2-9999-0100-1
POST text/plain              415  ?                    Unsupported Media Type
                             Content-Type 'text/plain;charset=UTF-8' is not supported.
```

Le script provoque quatre erreurs : un ISBN inconnu, un corps invalide, un doublon et un type de média non supporté. Les trois premières portent le type de média `application/problem+json`, un `type` et un `detail` propres à l'application. La quatrième est produite par Spring avant nos contrôleurs : son corps et son type ne suivent pas la même politique, ce qui rappelle qu'un format d'erreur n'est jamais garanti sur toute la chaîne. Le doublon est créé avec un ISBN réservé à la campagne.

```bash
set -e -o pipefail
python outils/valider_parametres.py "$BASE"
```

<p class="res">Résultat</p>

```text
page négative        400  parametre-invalide Paramètre invalide
                     Un ou plusieurs paramètres sortent de leur domaine.
                       lister.page : doit être supérieur ou égal à 0
taille hors borne    400  parametre-invalide Paramètre invalide
                     Un ou plusieurs paramètres sortent de leur domaine.
                       lister.taille : doit être inférieur ou égal à 50
page non numérique   400  parametre-invalide Paramètre invalide
                     La valeur « abc » n'est pas valide pour page.
```

Les paramètres sont validés avant d'atteindre le contrôleur : page négative, taille trop grande, page non numérique. Les deux premiers produisent une violation de contrainte avec la liste `erreurs` ; le troisième produit une incompatibilité de type. Les messages sont différents parce que les causes le sont.

<div class="box piege" markdown="1">
Un 400 ne dit pas quoi corriger

Un client qui reçoit seulement « Bad Request » ne peut pas réparer sa requête. Le Problem Details doit nommer le champ fautif et la règle violée. À l'inverse, un message trop détaillé peut révéler la structure interne : en production, on choisit ce qu'on expose.
</div>

## TP guidé

1. Envoyez un corps JSON valide mais avec un ISBN déjà présent ; vérifiez le 409.
2. Envoyez un champ `annee` en texte ; observez le Problem Details.
3. Retirez `@Order` et relancez les tests d'erreur ; que change le corps ?
4. Ajoutez une contrainte `@Size(max=200)` sur le titre et vérifiez qu'elle apparaît dans le document OpenAPI et dans l'erreur.

## Exercices

1. Pourquoi le type d'une erreur est-il une URI plutôt qu'un simple mot ?
2. Quelle différence entre `title` et `detail` ?
3. Un 404 doit-il révéler l'ISBN demandé dans le détail ?

## À retenir

- Une erreur est une réponse contractuelle, pas une trace.
- RFC 9457 normalise type, titre, statut, détail et instance.
- 400, 404 et 409 racontent trois situations différentes.
- L'ordre des avis Spring décide du format final.

# GraphQL : demander ce dont on a besoin {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire un schéma GraphQL et le relier aux résolveurs Spring ;
- écrire une requête, une mutation et une introspection ;
- comprendre pourquoi une erreur GraphQL arrive souvent avec un statut 200 ;
- reconnaître les cas où GraphQL simplifie ou complique un client.
</div>

## Un seul point d'entrée, une forme choisie

REST expose plusieurs ressources ; GraphQL expose un graphe et un point d'entrée. Le client écrit la forme de la réponse : il demande `titre`, `auteur` et `disponible`, et ne reçoit que ces champs. Le serveur déclare ce qu'il sait faire dans un schéma typé.

<div class="box clair" markdown="1">
En clair

GraphQL déplace une partie du contrat du serveur vers le client : le client choisit les champs, mais il doit connaître le schéma. REST fige la forme de chaque réponse ; GraphQL fige le vocabulaire et laisse composer.
</div>

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="380" viewBox="0 0 780 380" role="img">
<defs>
<marker id="gq-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="gq-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="gq-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="gq-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="gq-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="gq-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="gq-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="380.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">GraphQL : une requête, la forme de la réponse</text><rect x="32.0" y="60.0" width="250.0" height="246.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="157.0" y="86.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">requête du client</text><text x="48.0" y="114.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="start">{</text><text x="48.0" y="134.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="start">  livre(isbn: "…0001-3") {</text><text x="48.0" y="154.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="start">    titre</text><text x="48.0" y="174.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="start">    auteur</text><text x="48.0" y="194.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="start">    disponible</text><text x="48.0" y="214.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="start">  }</text><text x="48.0" y="234.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="start">}</text><text x="157.0" y="282.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">le client nomme les champs</text><line x1="282.0" y1="150.0" x2="330.0" y2="150.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#gq-a)"/><rect x="330.0" y="60.0" width="170.0" height="246.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.6"/><text x="415.0" y="86.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#0f3a5f" font-weight="700" text-anchor="middle">serveur</text><text x="415.0" y="108.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">un seul endpoint</text><text x="415.0" y="124.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">POST /graphql</text><text x="415.0" y="154.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#0f3a5f" font-weight="600" text-anchor="middle">schéma typé</text><text x="415.0" y="174.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">Query</text><text x="415.0" y="190.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">Mutation</text><text x="415.0" y="220.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#0f3a5f" font-weight="600" text-anchor="middle">résolveurs</text><text x="415.0" y="240.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">catalogue</text><text x="415.0" y="256.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">erreurs typées</text><line x1="500.0" y1="150.0" x2="548.0" y2="150.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#gq-a)"/><rect x="548.0" y="60.0" width="200.0" height="246.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="648.0" y="86.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">réponse</text><text x="560.0" y="114.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="start">{ "data": {</text><text x="560.0" y="134.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="start">    "livre": {</text><text x="560.0" y="154.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="start">      "titre": "…",</text><text x="560.0" y="174.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="start">      "auteur": "…",</text><text x="560.0" y="194.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="start">      "disponible": true</text><text x="560.0" y="214.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="start">  } } }</text><text x="648.0" y="282.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">même forme, moins de tours</text><text x="390.0" y="340.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">REST multiplierait les appels pour composer cette vue ; GraphQL la décrit une fois.</text>
</svg>
<figcaption>Une requête nomme les champs ; le serveur renvoie exactement cette forme, avec les erreurs dans la même enveloppe.</figcaption>
</figure>
</figure>

Le schéma est le contrat : types, champs obligatoires ou nullables, arguments, mutations. Spring GraphQL lit `schema.graphqls` et associe les méthodes annotées `@QueryMapping`, `@MutationMapping` et `@Argument`.

```graphql
type Query {
  livres(recherche: String, genre: String, page: Int = 0, taille: Int = 10): PageLivres!
  livre(isbn: ID!): Livre
}

type Mutation {
  ajouterLivre(input: LivreInput!): Livre!
}

type PageLivres {
  contenu: [Livre!]!
  page: Int!
  taille: Int!
  total: Int!
  pages: Int!
}

type Livre {
  isbn: ID!
  titre: String!
  auteur: String!
  annee: Int!
  genre: String!
  disponible: Boolean!
}

input LivreInput {
  isbn: ID!
  titre: String!
  auteur: String!
  annee: Int!
  genre: String!
}
```

`PageLivres` transporte les mêmes métadonnées que `PagedModel` : contenu, page, taille, total, pages. `Livre` ajoute genre et disponibilité, comme la version 2 REST. `LivreInput` est l'équivalent d'un corps de création, sans le champ `disponible` : un livre ajouté est disponible par défaut.

## Requête et résolveur

Une requête GraphQL est un document envoyé en POST sur `/graphql`. Le script interroge un livre précis.

```bash
set -e -o pipefail
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"query($isbn: ID!) { livre(isbn: $isbn) { titre auteur annee genre disponible } }","variables":{"isbn":"978-2-0000-0001-3"}}')
echo "$reponse" | python -c '
import json, sys
d = json.load(sys.stdin)["data"]["livre"]
titre = d["titre"]
auteur = d["auteur"]
annee = d["annee"]
genre = d["genre"]
disponible = d["disponible"]
print(f"titre       : {titre}")
print(f"auteur      : {auteur}")
print(f"annee       : {annee}")
print(f"genre       : {genre}")
print(f"disponible  : {disponible}")
'
```

<p class="res">Résultat</p>

```text
titre       : Les Jardins de l'aube
auteur      : Alice Moreau
annee       : 2001
genre       : roman
disponible  : True
```

La réponse épouse la requête : `data.livre` contient exactement les cinq champs demandés. Un client qui n'a pas besoin de `annee` ne le reçoit pas. Ce n'est pas seulement une économie d'octets : c'est une réduction du couplage, le client ne dépend que des champs qu'il utilise.

```bash
set -e -o pipefail
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"mutation($input: LivreInput!) { ajouterLivre(input: $input) { isbn titre genre } }","variables":{"input":{"isbn":"978-2-9999-0200-8","titre":"GraphQL en pratique","auteur":"Test","annee":2026,"genre":"informatique"}}}')
echo "$reponse" | python -c '
import json, sys
d = json.load(sys.stdin)["data"]["ajouterLivre"]
print("ajouté      : " + d["titre"] + " (" + d["isbn"] + ", " + d["genre"] + ")")
'
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"{ livre(isbn: \"978-2-9999-0200-8\") { titre auteur annee } }"}')
echo "$reponse" | python -c '
import json, sys
d = json.load(sys.stdin)["data"]["livre"]
print("relu        : " + d["titre"] + " — " + d["auteur"] + " (" + str(d["annee"]) + ")")
'
```

<p class="res">Résultat</p>

```text
ajouté      : GraphQL en pratique (978-2-9999-0200-8, informatique)
relu        : GraphQL en pratique — Test (2026)
```

La mutation ajoute un livre et le relit. Elle modifie l'état du serveur pour les scripts suivants : la campagne en tient compte dans le bilan final. Le livre ajouté a un ISBN réservé, `978-2-9999-0200-8`, pour ne pas entrer en collision avec les livres du catalogue.

## Erreurs dans l'enveloppe

GraphQL distingue les erreurs de transport des erreurs de résolution. Une requête syntaxiquement valide qui demande un livre inconnu reçoit souvent un statut HTTP 200 avec un tableau `errors`. Le client doit lire ce tableau, pas seulement le statut.

```bash
set -e -o pipefail
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"{ livre(isbn: \"inconnu\") { titre } }"}')
echo "$reponse" | python -c '
import json, sys
d = json.load(sys.stdin)
erreur = d["errors"][0]
extensions = erreur.get("extensions", {})
print("message     : " + erreur["message"])
print("code        : " + extensions.get("code", "-"))
print("classification : " + extensions.get("classification", "-"))
print("data.livre  : " + json.dumps(d.get("data", {}).get("livre")))
'
```

<p class="res">Résultat</p>

```text
message     : Aucun livre pour l'ISBN inconnu
code        : LIVRE_INTROUVABLE
classification : NOT_FOUND
data.livre  : null
```

L'erreur porte un message, un code `LIVRE_INTROUVABLE` et une classification. Le champ `data.livre` est nul. Ce format est cohérent avec GraphQL : la requête a été comprise, c'est la résolution qui a échoué. Un client qui ne teste que le statut croira à un succès.

## Introspection

Le schéma peut se décrire lui-même. L'introspection liste les champs de `Query` et de `Mutation`. C'est utile pour les outils, et dangereux en production si l'on expose des champs internes.

Spring GraphQL refuse d'abord la requête naïve qui demande `fields` deux fois dans le même document : il répond `BadFaithIntrospection`. Ce garde-fou limite l'exploration massive d'un schéma. On interroge donc `Query` et `Mutation` séparément, ce qui montre au passage qu'une protection peut changer la forme d'une requête légitime.

```bash
set -e -o pipefail
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"{ __schema { queryType { name fields { name } } } }"}')
echo "$reponse" | python -c '
import json, sys
type_ = json.load(sys.stdin)["data"]["__schema"]["queryType"]
print("Query   : " + type_["name"] + " -> " + ", ".join(champ["name"] for champ in type_["fields"]))
'
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"{ __schema { mutationType { name fields { name } } } }"}')
echo "$reponse" | python -c '
import json, sys
type_ = json.load(sys.stdin)["data"]["__schema"]["mutationType"]
print("Mutation: " + type_["name"] + " -> " + ", ".join(champ["name"] for champ in type_["fields"]))
'
```

<p class="res">Résultat</p>

```text
Query   : Query -> livres, livre
Mutation: Mutation -> ajouterLivre
```

Le résultat confirme les deux requêtes (`livres`, `livre`) et la mutation (`ajouterLivre`). Un client généré peut partir de là. Une équipe peut aussi comparer deux introspections pour détecter une évolution de schéma, comme on compare deux spécifications OpenAPI.

<div class="box piege" markdown="1">
GraphQL ne supprime pas les appels multiples

Une requête peut demander un livre, ses prêts et ses réservations en un seul document, mais le serveur peut exécuter plusieurs requêtes internes. Sans précaution, les résolveurs imbriqués produisent le problème N+1. GraphQL déplace la complexité vers le serveur ; il ne la fait pas disparaître.
</div>

## TP guidé

1. Demandez `livres(taille: 2) { contenu { isbn } total }` et vérifiez la pagination.
2. Demandez un champ inexistant et observez l'erreur de validation du schéma.
3. Ajoutez le même ISBN deux fois et observez le code d'erreur.
4. Désactivez l'introspection et vérifiez la réponse.

## Exercices

1. Pourquoi une erreur de résolution peut-elle arriver avec un statut 200 ?
2. Quel est l'équivalent GraphQL d'un `PagedModel` ?
3. Un client mobile gagne-t-il toujours à passer à GraphQL ?

## À retenir

- GraphQL expose un graphe typé, pas des ressources.
- Le client choisit les champs ; le serveur choisit les résolveurs.
- Les erreurs de résolution vivent dans `errors`, souvent avec un statut 200.
- L'introspection est un outil puissant et une surface à protéger.

# gRPC : le contrat binaire {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un contrat `.proto` et générer les classes Java ;
- distinguer un appel unaire d'un flux serveur ;
- démarrer un serveur gRPC à côté du serveur HTTP ;
- appeler le service avec un délai et traiter `NOT_FOUND`.
</div>

## Un contrat compilé

gRPC part d'un fichier `.proto`. Le compilateur `protoc` génère des messages et des stubs typés pour le client et le serveur. Les deux côtés partagent le même contrat ; il n'y a pas de JSON à interpréter ni de champ à deviner.

<div class="box clair" markdown="1">
En clair

Un contrat gRPC se compile : une erreur de type est une erreur de compilation, pas une surprise à l'exécution. Le prix est un couplage plus fort entre les deux côtés et un outillage moins bavard qu'un navigateur.
</div>

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="390" viewBox="0 0 780 390" role="img">
<defs>
<marker id="gr-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="gr-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="gr-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="gr-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="gr-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="gr-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="gr-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="390.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">gRPC : le contrat .proto engendre les deux côtés</text><rect x="28.0" y="62.0" width="150.0" height="100.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.8"/><text x="103.0" y="86.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#c26a00" font-weight="700" text-anchor="middle">livre.proto</text><text x="103.0" y="108.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">service LivreService</text><text x="103.0" y="124.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">rpc Lire</text><text x="103.0" y="140.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">rpc Lister</text><rect x="28.0" y="182.0" width="150.0" height="88.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.4"/><text x="103.0" y="206.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#8a96a3" font-weight="700" text-anchor="middle">protoc</text><text x="103.0" y="228.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#1f2328" font-weight="400" text-anchor="middle">classes + stubs</text><text x="103.0" y="246.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">typés, générés</text><line x1="103.0" y1="162.0" x2="103.0" y2="182.0" stroke="#8a96a3" stroke-width="1.6" marker-end="url(#gr-y)"/><rect x="250.0" y="74.0" width="210.0" height="72.0" rx="8" fill="#e6eef6" stroke="#2f7ed8" stroke-width="1.6"/><text x="355.0" y="100.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2f7ed8" font-weight="700" text-anchor="middle">client Java</text><text x="355.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">stub bloquant, délai 2 s</text><rect x="250.0" y="198.0" width="210.0" height="72.0" rx="8" fill="#e6eef6" stroke="#2e9b4f" stroke-width="1.6"/><text x="355.0" y="224.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">serveur Java</text><text x="355.0" y="246.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">Netty, port 9092</text><line x1="178.0" y1="100.0" x2="250.0" y2="100.0" stroke="#c26a00" stroke-width="1.8" marker-end="url(#gr-o)"/><line x1="178.0" y1="226.0" x2="250.0" y2="226.0" stroke="#c26a00" stroke-width="1.8" marker-end="url(#gr-o)"/><line x1="460.0" y1="110.0" x2="560.0" y2="110.0" stroke="#2f7ed8" stroke-width="1.6" marker-end="url(#gr-b)"/><line x1="560.0" y1="234.0" x2="460.0" y2="234.0" stroke="#2e9b4f" stroke-width="1.6" marker-end="url(#gr-g)"/><rect x="560.0" y="74.0" width="190.0" height="190.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.8"/><text x="655.0" y="100.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#0f3a5f" font-weight="700" text-anchor="middle">HTTP/2</text><text x="655.0" y="124.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">Lire  → une réponse</text><text x="655.0" y="146.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">Lister → une page</text><text x="655.0" y="174.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#c26a00" font-weight="700" text-anchor="middle">SuivreNouveautes</text><rect x="585.0" y="188.0" width="26.0" height="18.0" rx="8" fill="#e6eef6" stroke="#c26a00" stroke-width="1"/><rect x="623.0" y="188.0" width="26.0" height="18.0" rx="8" fill="#e6eef6" stroke="#c26a00" stroke-width="1"/><rect x="661.0" y="188.0" width="26.0" height="18.0" rx="8" fill="#e6eef6" stroke="#c26a00" stroke-width="1"/><rect x="699.0" y="188.0" width="26.0" height="18.0" rx="8" fill="#e6eef6" stroke="#c26a00" stroke-width="1"/><text x="655.0" y="230.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">flux serveur</text><text x="655.0" y="248.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">message après message</text><text x="390.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Lire et Lister sont unaires ; SuivreNouveautes ouvre un flux et le ferme à la fin.</text><text x="390.0" y="356.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Le .proto est la source : ni le client ni le serveur ne recopient les types.</text>
</svg>
<figcaption>Le fichier .proto engendre les deux côtés ; les appels unaires et le flux serveur passent sur HTTP/2.</figcaption>
</figure>
</figure>

Le contrat du chapitre déclare trois méthodes : `Lire` et `Lister` renvoient une réponse unique, `SuivreNouveautes` renvoie un flux de livres. Le préfixe `stream` dans la signature suffit à changer le mode.

```proto
syntax = "proto3";

package bibliotheque.v1;

option java_package = "fr.exemple.bibliotheque.api.grpc.proto";
option java_multiple_files = true;
option java_outer_classname = "LivreProto";

message FicheLivre {
  string isbn = 1;
  string titre = 2;
  string auteur = 3;
  int32 annee = 4;
  string genre = 5;
  bool disponible = 6;
}

message DemandeLivre {
  string isbn = 1;
}

message DemandeListe {
  string recherche = 1;
  int32 taille = 2;
}

message ReponseListe {
  repeated FicheLivre livres = 1;
  int32 total = 2;
}

message DemandeSuivi {
  string genre = 1;
  int32 limite = 2;
}

service LivreService {
  rpc Lire(DemandeLivre) returns (FicheLivre);
  rpc Lister(DemandeListe) returns (ReponseListe);
  rpc SuivreNouveautes(DemandeSuivi) returns (stream FicheLivre);
}
```

Chaque champ a un numéro stable. Ce numéro est le vrai identifiant sur le fil : renommer un champ ne casse rien, changer son numéro casse tout. Les numéros ne se réutilisent jamais, même après suppression d'un champ.

## Générer et servir

Le plugin Maven `protobuf-maven-plugin` appelle `protoc` à la compilation. Les classes générées vont dans `target/generated-sources/protobuf`. Le serveur `ServeurGrpc` démarre un `NettyServerBuilder` sur le port 9092 et s'arrête avec le contexte Spring.

```java
public class ServeurGrpc implements SmartLifecycle {

    private final Catalogue catalogue;
    private final int port;
    private Server serveur;

    public ServeurGrpc(Catalogue catalogue, @Value("${bibliotheque.grpc.port:9092}") int port) {
        this.catalogue = catalogue;
        this.port = port;
    }

    @Override
    public void start() {
        if (port <= 0) {
            return;
        }
        try {
            serveur = NettyServerBuilder.forPort(port)
                    .addService(new LivreGrpcService(catalogue))
                    .build()
                    .start();
        } catch (IOException ex) {
            throw new IllegalStateException("Démarrage gRPC impossible sur le port " + port, ex);
        }
    }
```

Le serveur HTTP et le serveur gRPC sont deux processus réseau dans la même JVM. La campagne attend le premier sur 8092, mais le second écoute dès le démarrage. Un port occupé fait échouer la campagne : c'est voulu, un serveur fantôme rendrait les sorties fausses.

## Appeler

Le client utilise un stub bloquant avec un délai de deux secondes. Sans délai, un serveur lent ferait attendre le client indéfiniment. Le code imprime les livres, le flux et le cas `NOT_FOUND`.

```bash
set -e -o pipefail
CLASSPATH="target/classes;$(cat target/cp.txt)"
java -Dfile.encoding=UTF-8 -cp "$CLASSPATH" fr.exemple.bibliotheque.api.grpc.ClientGrpc "$GRPC"
```

<p class="res">Résultat</p>

```text
Lire 978-2-0000-0001-3 :
  Les Jardins de l'aube — Alice Moreau (2001, roman, disponible)
Lister « jardins », 3 sur 5 :
  978-2-0000-0001-3  Les Jardins de l'aube
  978-2-0000-0002-0  Les Jardins de l'aube
  978-2-0000-0003-7  Les Jardins de l'aube
Suivre les nouveautés roman, 3 :
  2023  Horizons partagés
  2022  Nuits de papier
  2019  Les Clés du domaine
Livre inconnu : NOT_FOUND — Aucun livre pour l'ISBN 978-0-0000-0000-0
```

Le résultat montre les trois appels : un livre précis, une liste filtrée, puis les nouveautés reçues une par une. Le flux se termine proprement ; le client n'a pas à compter les messages à l'avance.

```bash
set -e -o pipefail
grep -E '^(service|  rpc|message)' src/main/proto/livre.proto | sed 's/ {$//'
echo
echo "messages générés : $(grep -c '^message' src/main/proto/livre.proto)"
echo "classes Java     : $(find target/generated-sources/protobuf -name '*.java' | wc -l)"
```

<p class="res">Résultat</p>

```text
message FicheLivre
message DemandeLivre
message DemandeListe
message ReponseListe
message DemandeSuivi
service LivreService
  rpc Lire(DemandeLivre) returns (FicheLivre);
  rpc Lister(DemandeListe) returns (ReponseListe);
  rpc SuivreNouveautes(DemandeSuivi) returns (stream FicheLivre);

messages générés : 5
classes Java     : 12
```

La commande affiche les services, les RPC et les messages du contrat, puis le nombre de messages et de classes générées. Les classes générées ne sont pas écrites à la main : elles sont un produit du contrat.

<div class="box piege" markdown="1">
Un flux n'est pas une liste

`SuivreNouveautes` envoie plusieurs messages puis ferme le flux. Un client qui attend une réponse unique bloquera ; un client qui ne ferme pas le flux gardera une connexion ouverte. Le mode de streaming fait partie du contrat, pas d'un détail d'implémentation.
</div>

## gRPC ou REST ?

gRPC excelle entre services : contrat strict, performances, génération de code, flux. Il est moins adapté à un navigateur sans passerelle, à un partenaire qui veut lire du JSON avec `curl`, ou à une API publique qui doit être explorée facilement. Le choix n'oppose pas les styles ; il les situe.

## TP guidé

1. Appelez `Lire` avec un ISBN inconnu et relevez le statut gRPC.
2. Modifiez `limite` dans `SuivreNouveautes` et comptez les messages.
3. Ajoutez un champ au message `FicheLivre` sans changer les numéros existants ; régénérez.
4. Réduisez le délai du client à 1 ms et observez l'échec.

## Exercices

1. Pourquoi le numéro d'un champ protobuf est-il plus important que son nom ?
2. Quelle différence entre `rpc Lister` et `rpc SuivreNouveautes` côté client ?
3. Un navigateur peut-il appeler gRPC directement ? Que faut-il ?

## À retenir

- Le `.proto` est la source ; les classes sont générées.
- Les numéros de champ sont le contrat sur le fil.
- Un flux serveur envoie plusieurs messages puis ferme.
- gRPC complète REST, il ne le remplace pas partout.

# Ce qui s'ajoute, ce qui casse {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comparer deux spécifications OpenAPI avec `openapi-diff` ;
- classer une évolution en compatible ou incompatible ;
- provoquer une rupture volontaire et lire le rapport ;
- reconnaître les angles morts d'un outil de comparaison.
</div>

## Comparer, pas deviner

Une revue de code voit un contrôleur changer ; elle ne voit pas toujours qu'un client va casser. Un outil de comparaison lit deux spécifications et classe les différences : ajout d'un endpoint, ajout d'un champ facultatif, suppression d'un endpoint, changement de type. Ce classement n'est pas une vérité absolue, mais il rend la discussion factuelle.

<div class="box clair" markdown="1">
En clair

Ajouter est généralement sûr ; retirer ou changer est généralement une rupture. La frontière n'est pas dans l'outil, elle est dans ce que vos clients utilisent réellement. Un contrat versionné rend cette frontière visible.
</div>

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="400" viewBox="0 0 780 400" role="img">
<defs>
<marker id="cp-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="cp-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="cp-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="cp-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="cp-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="cp-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="cp-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Comparer deux contrats : ce qui s'ajoute et ce qui casse</text><rect x="32.0" y="66.0" width="140.0" height="80.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.6"/><text x="102.0" y="92.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#0f3a5f" font-weight="700" text-anchor="middle">contrat v2</text><text x="102.0" y="114.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">référence</text><text x="102.0" y="132.0" font-family="Consolas, 'Courier New', monospace" font-size="8.5" fill="#1f2328" font-weight="400" text-anchor="middle">contrats/v2.json</text><line x1="172.0" y1="92.0" x2="230.0" y2="92.0" stroke="#2f7ed8" stroke-width="1.8" marker-end="url(#cp-b)"/><line x1="172.0" y1="126.0" x2="230.0" y2="288.0" stroke="#c26a00" stroke-width="1.8" stroke-dasharray="6 6" marker-end="url(#cp-o)"/><rect x="230.0" y="52.0" width="235.0" height="110.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="347.0" y="78.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">évolution compatible</text><text x="347.0" y="100.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">+ champ facultatif resume</text><text x="347.0" y="116.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">+ paramètre facultatif langue</text><text x="347.0" y="132.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">+ nouvelle ressource</text><text x="347.0" y="150.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">les anciens clients ignorent</text><rect x="230.0" y="238.0" width="235.0" height="118.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.8"/><text x="347.0" y="264.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#d9472b" font-weight="700" text-anchor="middle">rupture</text><text x="347.0" y="286.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">− endpoint supprimé</text><text x="347.0" y="302.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">~ type d'un paramètre changé</text><text x="347.0" y="318.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="400" text-anchor="middle">− propriété retirée (non vue !)</text><text x="347.0" y="340.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">les anciens clients cassent</text><line x1="465.0" y1="107.0" x2="530.0" y2="107.0" stroke="#2e9b4f" stroke-width="1.8" marker-end="url(#cp-g)"/><line x1="465.0" y1="297.0" x2="530.0" y2="297.0" stroke="#d9472b" stroke-width="1.8" marker-end="url(#cp-r)"/><rect x="530.0" y="66.0" width="218.0" height="300.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.4"/><text x="639.0" y="92.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#0f3a5f" font-weight="700" text-anchor="middle">openapi-diff</text><rect x="548.0" y="112.0" width="182.0" height="66.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.2"/><text x="639.0" y="136.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">--state</text><text x="639.0" y="154.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">compatible</text><rect x="548.0" y="194.0" width="182.0" height="66.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.2"/><text x="639.0" y="218.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">--fail-on-incompatible</text><text x="639.0" y="236.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#d9472b" font-weight="700" text-anchor="middle">code 1</text><text x="639.0" y="290.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">puis la porte de contrat</text><text x="639.0" y="308.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">décide du merge</text><text x="639.0" y="336.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#d9472b" font-weight="400" text-anchor="middle">un outil ne voit pas tout :</text><text x="639.0" y="350.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#d9472b" font-weight="400" text-anchor="middle">lire le rapport reste humain.</text><text x="390.0" y="388.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Une évolution s'ajoute sans casser ; une rupture se déclare, se versionne et se date.</text>
</svg>
<figcaption>Une évolution compatible s'ajoute ; une rupture retire ou change ce que les clients utilisaient.</figcaption>
</figure>
</figure>

Le premier exercice compare v1 et v2. Le résultat `incompatible` ne signifie pas que la version 2 est mauvaise : elle supprime les chemins v1 et ajoute les chemins v2. C'est la définition même d'une nouvelle version majeure dans une API versionnée par URI.

```bash
set -e -o pipefail
python outils/normaliser_spec.py target/openapi-v1.json target/contrat-v1.json >/dev/null
python outils/normaliser_spec.py target/openapi-v2.json target/contrat-v2.json >/dev/null
echo "état v1 -> v2"
java -Dfile.encoding=UTF-8 -jar target/outils/openapi-diff.jar \
  target/contrat-v1.json target/contrat-v2.json --state
echo
java -Dfile.encoding=UTF-8 -jar target/outils/openapi-diff.jar \
  target/contrat-v1.json target/contrat-v2.json 2>&1 \
  | grep -E 'What.s (New|Deleted)|^- (GET|POST)|broke|compatible' | sed 's/^/  /'
```

<p class="res">Résultat</p>

```text
état v1 -> v2
incompatible

  --                              What's New                              --
  - GET    /api/v2/livres
  - GET    /api/v2/livres/{isbn}
  --                            What's Deleted                            --
  - GET    /api/v1/livres
  - POST   /api/v1/livres
  - GET    /api/v1/livres/{isbn}
                   API changes broke backward compatibility
```

Le rapport liste « What's New » et « What's Deleted ». Tous les endpoints v1 sont supprimés du point de vue de v2 ; les endpoints v2 sont nouveaux. Un client v1 ne peut pas appeler v2 sans changer d'URL. La rupture est explicite et volontaire.

## Une évolution compatible

Le script `faire_evoluer.py` part de v2 et ajoute trois choses : un champ facultatif `resume`, un paramètre facultatif `langue`, et une nouvelle ressource `/api/v2/livres/{isbn}/resume`. Aucune n'oblige un client existant à changer.

```bash
set -e -o pipefail
python outils/faire_evoluer.py target/contrat-v2.json target/evolue.json
echo
java -Dfile.encoding=UTF-8 -jar target/outils/openapi-diff.jar \
  target/contrat-v2.json target/evolue.json --fail-on-incompatible
echo "code de sortie : 0"
```

<p class="res">Résultat</p>

```text
évolution compatible écrite : champ resume, paramètre langue, opération /resume

==========================================================================
==                            API CHANGE LOG                            ==
==========================================================================
                          API de la bibliothèque                          
--------------------------------------------------------------------------
--                              What's New                              --
--------------------------------------------------------------------------
- GET    /api/v2/livres/{isbn}/resume

--------------------------------------------------------------------------
--                            What's Changed                            --
--------------------------------------------------------------------------
- GET    /api/v2/livres
  Parameter:
    - Add langue in query
- GET    /api/v2/livres/{isbn}
  Return Type:
    - Changed 200 OK
      Media types:
        - Changed */*
          Schema: Backward compatible
--------------------------------------------------------------------------
--                                Result                                --
--------------------------------------------------------------------------
                   API changes are backward compatible                    
--------------------------------------------------------------------------

code de sortie : 0
```

`openapi-diff` répond `compatible` et `--fail-on-incompatible` renvoie 0. L'ajout d'un champ facultatif ne casse pas un client qui ne le lit pas ; l'ajout d'un paramètre facultatif ne casse pas un client qui ne l'envoie pas ; une nouvelle ressource n'entre pas en collision avec les anciennes.

## Une rupture volontaire

Le script `casser_spec.py` supprime un endpoint et change le type d'un paramètre. Les deux sont des ruptures : un client qui appelle l'endpoint reçoit 404, un client qui envoie un entier pour `taille` devient invalide.

```bash
set -e -o pipefail
python outils/casser_spec.py target/contrat-v2.json target/cassant.json
echo
code=0
java -Dfile.encoding=UTF-8 -jar target/outils/openapi-diff.jar \
  target/contrat-v2.json target/cassant.json --fail-on-incompatible || code=$?
echo "code de sortie : $code"
test "$code" -eq 1
```

<p class="res">Résultat</p>

```text
cassure écrite : champ annee supprimé, opération /{isbn} supprimée, taille devenue texte

==========================================================================
==                            API CHANGE LOG                            ==
==========================================================================
                          API de la bibliothèque                          
--------------------------------------------------------------------------
--                            What's Deleted                            --
--------------------------------------------------------------------------
- GET    /api/v2/livres/{isbn}

--------------------------------------------------------------------------
--                            What's Changed                            --
--------------------------------------------------------------------------
- GET    /api/v2/livres
  Parameter:
    - Changed taille in query
--------------------------------------------------------------------------
--                                Result                                --
--------------------------------------------------------------------------
                 API changes broke backward compatibility                 
--------------------------------------------------------------------------

code de sortie : 1
```

L'outil renvoie un code 1, le script vérifie ce code. La campagne ne s'arrête pas : l'échec est attendu, il est la preuve que la comparaison fonctionne.

<div class="box piege" markdown="1">
L'outil ne voit pas tout

`casser_spec.py` retire aussi la propriété `annee` d'un schéma. `openapi-diff` ne signale pas cette suppression comme incompatible : un client qui lit `annee` recevra `null` ou une absence. Un outil de comparaison est un filtre, pas une preuve. La lecture humaine du rapport et les tests de contrat restent nécessaires.
</div>

## Version majeure ou rupture silencieuse

Une suppression de propriété est une rupture silencieuse : le statut reste 200, le JSON est valide, mais un champ manque. C'est le genre de changement qu'un contrat versionné et une revue attentive attrapent mieux qu'un outil seul. La règle pratique : tout retrait est une rupture, même si l'outil se tait.

## TP guidé

1. Ajoutez un champ obligatoire à `LivreV2` et comparez : compatible ou non ?
2. Renommez un paramètre de requête et observez le rapport.
3. Retirez la propriété `annee` seule et vérifiez que l'outil ne la signale pas.
4. Proposez une évolution qui ajoute un champ sans casser un client strict.

## Exercices

1. Pourquoi v1 → v2 est-il classé incompatible alors que c'est une évolution voulue ?
2. Un champ facultatif ajouté est-il toujours sans risque pour tous les clients ?
3. Que faire d'une suppression de propriété que l'outil ne signale pas ?

## À retenir

- Un outil classe les différences, il ne décide pas de la politique.
- Ajouter un endpoint, un champ ou un paramètre facultatif est compatible.
- Supprimer ou changer un type est une rupture.
- Les angles morts se couvrent par la revue et les tests de contrat.

# La porte de contrat {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- versionner les spécifications normalisées dans le dépôt ;
- détecter une dérive entre le code et le contrat ;
- exécuter les tests de contrat, GraphQL et gRPC ;
- assembler cinq vérifications en une porte qui rend un code de sortie.
</div>

## Du document au contrat

Une spécification générée à chaque démarrage n'est pas un contrat : elle bouge avec le code. Un contrat est un fichier commité, relu, daté. La campagne télécharge les documents, les normalise (serveur `/`, mise en forme stable) et les compare aux fichiers `contrats/v1.json` et `contrats/v2.json`.

<div class="box clair" markdown="1">
En clair

Une porte ne dit pas « l'API est bonne ». Elle dit « ce que je viens de construire correspond au contrat que nous avons accepté, et les ruptures connues sont détectées ». C'est une condition nécessaire, pas une preuve suffisante.
</div>

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="420" viewBox="0 0 780 420" role="img">
<defs>
<marker id="po-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="po-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="po-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="po-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="po-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="po-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="po-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="420.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">La porte de contrat : cinq vérifications avant de livrer</text><rect x="28.0" y="60.0" width="110.0" height="52.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.6"/><text x="83.0" y="82.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#0f3a5f" font-weight="700" text-anchor="middle">code</text><text x="83.0" y="98.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">mvn package</text><line x1="138.0" y1="86.0" x2="168.0" y2="86.0" stroke="#0f3a5f" stroke-width="1.6" marker-end="url(#po-a)"/><rect x="168.0" y="60.0" width="110.0" height="52.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="223.0" y="82.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2f7ed8" font-weight="700" text-anchor="middle">specs</text><text x="223.0" y="98.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">v1, v2 générées</text><line x1="278.0" y1="86.0" x2="308.0" y2="86.0" stroke="#2f7ed8" stroke-width="1.6" marker-end="url(#po-b)"/><rect x="308.0" y="60.0" width="150.0" height="52.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.6"/><text x="383.0" y="82.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#7b4bb3" font-weight="700" text-anchor="middle">normalisation</text><text x="383.0" y="98.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">serveur « / »</text><line x1="458.0" y1="86.0" x2="488.0" y2="86.0" stroke="#7b4bb3" stroke-width="1.6" marker-end="url(#po-p)"/><rect x="488.0" y="60.0" width="264.0" height="52.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.6"/><text x="620.0" y="82.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#0f3a5f" font-weight="700" text-anchor="middle">comparaison aux contrats</text><text x="620.0" y="98.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">cmp + openapi-diff</text><rect x="60.0" y="140.0" width="660.0" height="32.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.2"/><text x="82.0" y="161.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">1</text><text x="104.0" y="161.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#1f2328" font-weight="400" text-anchor="start">contrat v1 inchangé</text><text x="700.0" y="161.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">OK</text><rect x="60.0" y="182.0" width="660.0" height="32.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.2"/><text x="82.0" y="203.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">2</text><text x="104.0" y="203.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#1f2328" font-weight="400" text-anchor="start">v2 documente genre et disponibilité</text><text x="700.0" y="203.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">OK</text><rect x="60.0" y="224.0" width="660.0" height="32.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.2"/><text x="82.0" y="245.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">3</text><text x="104.0" y="245.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#1f2328" font-weight="400" text-anchor="start">évolution compatible acceptée</text><text x="700.0" y="245.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">OK</text><rect x="60.0" y="266.0" width="660.0" height="32.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.2"/><text x="82.0" y="287.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">4</text><text x="104.0" y="287.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#1f2328" font-weight="400" text-anchor="start">tests de contrat verts</text><text x="700.0" y="287.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">OK</text><rect x="60.0" y="308.0" width="660.0" height="32.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.2"/><text x="82.0" y="329.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">5</text><text x="104.0" y="329.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#1f2328" font-weight="400" text-anchor="start">rupture détectée</text><text x="700.0" y="329.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">OK</text><rect x="220.0" y="362.0" width="340.0" height="34.0" rx="8" fill="#e6eef6" stroke="#2e9b4f" stroke-width="1.6"/><text x="390.0" y="384.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">5/5 : la porte s'ouvre ; sinon, code de sortie 1</text><text x="390.0" y="414.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">La porte ne remplace pas la relecture : elle empêche seulement de livrer une rupture non vue.</text>
</svg>
<figcaption>Cinq vérifications : dérive v1, schéma v2, évolution compatible, tests verts, rupture détectée.</figcaption>
</figure>
</figure>

La normalisation est indispensable : springdoc peut écrire l'URL de la machine, et deux exécutions sur deux ports produiraient deux fichiers différents. Le serveur est forcé à `/`, le JSON est trié par la mise en forme de Python.

```bash
set -e -o pipefail
if ! mvn -q -Dtest=ContratOpenApiTest,LivreGraphqlTest,LivreGrpcServiceTest test \
    > target/contrat-tests.log 2>&1; then
  tail -40 target/contrat-tests.log
  exit 1
fi
for classe in ContratOpenApiTest LivreGraphqlTest LivreGrpcServiceTest; do
  grep -h "Tests run" target/surefire-reports/*"$classe".txt \
    | sed "s/^/$classe : /"
done
```

<p class="res">Résultat</p>

```text
ContratOpenApiTest : Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.054 s -- in fr.exemple.bibliotheque.api.rest.ContratOpenApiTest
LivreGraphqlTest : Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 7.020 s -- in fr.exemple.bibliotheque.api.graphql.LivreGraphqlTest
LivreGrpcServiceTest : Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.292 s -- in fr.exemple.bibliotheque.api.grpc.LivreGrpcServiceTest
```

Les trois classes de test couvrent le contrat OpenAPI (schémas et chemins), GraphQL (requête, mutation, erreur) et gRPC (appels unaires et flux). Elles sont relancées ici isolément, même si la campagne les a déjà exécutées : une porte doit pouvoir être franchie sans rejouer tout le livre.

## Détecter la dérive

Le script télécharge à nouveau les spécifications, les normalise et les compare octet par octet aux contrats. Une différence déclenche un `diff` et un code de sortie non nul.

```bash
set -e -o pipefail
curl -sS "$BASE/v3/api-docs/v1" -o target/openapi-v1.brut.json
curl -sS "$BASE/v3/api-docs/v2" -o target/openapi-v2.brut.json
python outils/normaliser_spec.py target/openapi-v1.brut.json target/actuel-v1.json >/dev/null
python outils/normaliser_spec.py target/openapi-v2.brut.json target/actuel-v2.json >/dev/null
for version in v1 v2; do
  if cmp -s "contrats/$version.json" "target/actuel-$version.json"; then
    echo "$version : identique au contrat versionné"
  else
    echo "$version : dérive détectée"
    diff -u "contrats/$version.json" "target/actuel-$version.json" | head -20
    exit 1
  fi
done
```

<p class="res">Résultat</p>

```text
v1 : identique au contrat versionné
v2 : identique au contrat versionné
```

Si le code ajoute un champ sans mettre à jour le contrat, la comparaison échoue. C'est le comportement voulu : le contrat ne suit pas le code automatiquement. Une évolution se décide, puis le contrat est mis à jour dans la même modification.

## Cinq vérifications

Le script `verifier_contrat.py` assemble les contrôles :

1. le contrat v1 est identique à la spécification actuelle ;
2. le schéma v2 documente `genre` et `disponible` ;
3. l'évolution `target/evolue.json` est compatible avec v2 ;
4. les tests de contrat sont verts (3 tests, 0 échec) ;
5. la rupture `target/cassant.json` est bien détectée.

```bash
set -e -o pipefail
python outils/verifier_contrat.py
```

<p class="res">Résultat</p>

```text
OK  contrat v1 inchangé
OK  contrat v2 documente genre et disponibilité
OK  évolution compatible acceptée  (API changes are backward compatible)
OK  tests de contrat verts  (3 tests, 0 échec(s))
OK  rupture détectée  (API changes broke backward compatibility)
5/5 vérifications passent
```

Le résultat `5/5` et le code 0 ouvrent la porte. Un seul `KO` suffit à la fermer. La porte ne remplace ni la revue de code ni les tests d'intégration ; elle empêche seulement de livrer une rupture que personne n'a vue.

<div class="box piege" markdown="1">
Une porte qui ne teste qu'elle-même

Si la porte compare le contrat à lui-même, elle passe toujours. Ici, la spécification vient du serveur en cours d'exécution, pas du fichier commité. La comparaison a donc un sens. Vérifiez toujours l'origine des deux côtés d'une porte.
</div>

## Où placer la porte

Dans une chaîne d'intégration, la porte se place après la compilation et les tests, avant la publication de l'artefact. Elle peut être un script local, une étape de CI ou un job séparé. L'important est qu'elle bloque, pas qu'elle informe.

## TP guidé

1. Modifiez un titre d'opération OpenAPI et relancez la porte ; observez la dérive.
2. Restaurez le contrat et vérifiez le retour à 5/5.
3. Supprimez un endpoint de `target/cassant.json` et vérifiez que la porte échoue.
4. Ajoutez une sixième vérification : le schéma v2 contient `annee`.

## Exercices

1. Pourquoi normaliser les spécifications avant de les comparer ?
2. Que prouve exactement le test « rupture détectée » ?
3. La porte doit-elle tourner sur chaque commit ou seulement avant une release ?

## À retenir

- Un contrat est versionné, pas régénéré à la volée.
- La normalisation retire ce qui dépend de la machine.
- Une porte assemble des vérifications et rend un code de sortie.
- Une porte ne remplace pas la lecture humaine.

# Bilan et reproductibilité {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- relire les nombres de la campagne ;
- vérifier que les sorties correspondent aux scripts ;
- distinguer ce qui est reproductible de ce qui dépend de la machine ;
- savoir ce qu'il reste à prouver après ce livre.
</div>

## Ce que la campagne a produit

La dernière étape interroge le catalogue, compte les tests et les fichiers de sortie. Elle ne modifie rien : c'est un bilan.

<div class="box clair" markdown="1">
En clair

Un livre de programmation reproductible se juge sur ses sorties : une commande, un résultat, un code de sortie. Si une affirmation n'a pas de sortie associée, elle est une opinion — utile peut-être, mais à distinguer d'une preuve.
</div>

```bash
set -e -o pipefail
python -c '
import json, pathlib, urllib.request
base = "http://127.0.0.1:8092"
with urllib.request.urlopen(base + "/api/v2/livres?taille=1") as reponse:
    total = json.load(reponse)["page"]["totalElements"]
rapports = pathlib.Path("target/surefire-reports").glob("*.txt")
tests = echecs = 0
for rapport in rapports:
    for ligne in rapport.read_text(encoding="utf-8").splitlines():
        if ligne.startswith("Tests run:"):
            morceaux = ligne.replace(",", " ").split()
            tests += int(morceaux[2])
            echecs += int(morceaux[4]) + int(morceaux[6])
sorties = len(list(pathlib.Path("sorties").glob("*/*.txt")))
print(f"catalogue : {total} livres")
print(f"tests     : {tests} exécutés, {echecs} échec(s)")
print(f"contrats  : v1 et v2 versionnés, porte de contrat au chapitre 9")
print(f"sorties   : {sorties} fichiers avant ce bilan")
'
```

<p class="res">Résultat</p>

```text
catalogue : 62 livres
tests     : 30 exécutés, 0 échec(s)
contrats  : v1 et v2 versionnés, porte de contrat au chapitre 9
sorties   : 25 fichiers avant ce bilan
```

Le catalogue contient soixante-deux livres : soixante au départ, un ajouté par le chapitre 5 (le doublon de test), un par le chapitre 6 (la mutation GraphQL). Les tests sont tous verts. Les contrats v1 et v2 sont versionnés. Le nombre de sorties compte les fichiers déjà créés, y compris celui du bilan en cours d'écriture.

```bash
set -e -o pipefail
for fichier in $(find sorties -name '*.txt' | sort); do
  printf "%-28s %3d lignes\n" "$fichier" "$(wc -l < "$fichier")"
done
echo "total : $(find sorties -name '*.txt' | wc -l) sorties"
```

<p class="res">Résultat</p>

```text
sorties/ch01/01-versions.txt   4 lignes
sorties/ch01/02-tests.txt      8 lignes
sorties/ch01/03-etat.txt       4 lignes
sorties/ch02/01-groupes.txt   30 lignes
sorties/ch02/02-operation.txt   8 lignes
sorties/ch02/03-swagger.txt    3 lignes
sorties/ch03/01-collection.txt   4 lignes
sorties/ch03/02-suivre.txt     9 lignes
sorties/ch04/01-trois-voies.txt   8 lignes
sorties/ch04/02-deprecation.txt  11 lignes
sorties/ch05/01-problemes.txt   8 lignes
sorties/ch05/02-validation.txt   8 lignes
sorties/ch06/01-requete.txt    5 lignes
sorties/ch06/02-mutation.txt   2 lignes
sorties/ch06/03-erreur.txt     4 lignes
sorties/ch06/04-introspection.txt   2 lignes
sorties/ch07/01-client.txt    11 lignes
sorties/ch07/02-contrat.txt   12 lignes
sorties/ch08/01-diff-versions.txt  11 lignes
sorties/ch08/02-evolution.txt  30 lignes
sorties/ch08/03-cassure.txt   24 lignes
sorties/ch09/01-tests-contrat.txt   3 lignes
sorties/ch09/02-derive.txt     2 lignes
sorties/ch09/03-porte.txt      6 lignes
sorties/ch10/01-bilan.txt      4 lignes
sorties/ch10/02-sorties.txt   25 lignes
total : 26 sorties
```

Chaque fichier correspond à un script. Le total et les lignes donnent une idée du volume, pas de la qualité. Une sortie peut être courte et décisive, comme un code de sortie ; une sortie longue peut être du bruit.

## Ce qui est reproductible

| Élément | Fixé par | Remarque |
|---|---|---|
| catalogue | construction déterministe | soixante livres, ISBN calculés |
| ports | `application.properties` | 8092 et 9092 |
| versions | `pom.xml` | Spring Boot 4.2, springdoc 3.2.1, gRPC 1.72 |
| ordre des scripts | `executer.py` | un échec arrête la campagne |
| contrats | fichiers commités | comparaison octet par octet |

## Ce qui dépend de la machine

Les versions de JDK et de Maven apparaissent dans la première sortie. Les temps d'exécution ne sont pas affichés dans les résultats, car ils varient. Les messages d'erreur de bas niveau peuvent changer avec la version de Spring ou de GraphQL. Le livre dit ces limites plutôt que de les masquer.

<div class="box clair" markdown="1">
Ce que vous savez faire

Décrire une API avec OpenAPI et Springdoc, la naviguer avec HATEOAS, la versionner par URI, en-tête et type de média, renvoyer des erreurs normalisées, exposer le même domaine en GraphQL et en gRPC, comparer deux contrats et bloquer une rupture. Ce sont des gestes de conception, pas des recettes de framework.
</div>

## Ce qui reste à prouver

Une API réelle a des utilisateurs, des droits, des quotas, des traces et des pannes. Ce livre ne couvre ni l'authentification (tome 15), ni l'observabilité (tome 18), ni la résilience (tome 21), ni le déploiement (tomes 6 et 9). Il fournit la couche contrat sur laquelle ces sujets s'appuient.

## TP guidé

1. Rejouez la campagne deux fois et comparez les sorties, hors versions et durées.
2. Ajoutez un script de chapitre qui vérifie un en-tête `Cache-Control` et intégrez-le.
3. Proposez une sixième vérification de porte et implémentez-la.

## Exercices

1. Pourquoi le bilan compte-t-il soixante-deux livres et non soixante ?
2. Quels éléments de la campagne ne seraient pas reproductibles sur une autre machine ?
3. Une API sans contrat versionné peut-elle être testée ? À quel prix ?

## À retenir

- Une campagne reproductible fixe données, ports, versions et ordre.
- Les nombres du bilan racontent l'histoire des scripts précédents.
- La reproductibilité se dit, elle ne se suppose pas.
- Le contrat est la couche que les autres sujets supposent.

# Annexe A — Corrigés des exercices {.annexe .a}

## Chapitre 1

1. Un fichier externe introduirait un état et un format à maintenir ; des boucles rendent le catalogue identique à chaque exécution et indépendant du système de fichiers.
2. Les classes qui partagent le même contexte Spring et s'exécutent après celle qui ajoute, notamment les tests de collection v1 et v2 et les tests GraphQL/gRPC qui comptent les pages.
3. Par exemple : le format d'une réponse, les codes d'erreur, la stabilité d'une URL, la signification d'un champ. Le code interne, lui, peut changer sans promesse.

## Chapitre 2

1. Pour qu'un client v1 ne voie pas les opérations v2 et pour comparer chaque version à elle-même ; un document unique mélangerait deux promesses.
2. Le comportement réel (une contrainte non appliquée), la compatibilité dans le temps, la sécurité, la qualité du texte.
3. Un client généré à partir du document attendra un entier ; selon le générateur, il échouera à la désérialisation ou convertira, mais le contrat sera faux.

## Chapitre 3

1. La page 0 n'a pas de page précédente ; un lien `prev` mènerait à une page inexistante.
2. L'hôte et le port de la machine de développement fuient dans la réponse ; derrière un proxy, l'adresse peut être inaccessible ou incorrecte.
3. Oui, si le client suit les liens et si les anciens liens restent valides ou redirigent ; sinon non.

## Chapitre 4

1. Parce que la requête est ambiguë : deux clients différents ne doivent pas recevoir la même réponse selon l'ordre de lecture des en-têtes.
2. `Vary: X-API-Version` (et `Vary: Accept` si le type de média sert à versionner).
3. Techniquement oui, contractuellement non : un client inconnu peut exister (cache, partenaire, script). Une suppression sans préavis est une rupture non annoncée.

## Chapitre 5

1. Une URI identifie la famille d'erreur de façon stable et documentable ; un mot peut entrer en collision avec un autre usage.
2. `title` est stable pour la famille ; `detail` décrit l'occurrence précise.
3. Cela dépend de la politique de sécurité : l'ISBN n'est pas secret en soi, mais le message peut confirmer l'existence d'une ressource. Un message générique est souvent préféré.

## Chapitre 6

1. La requête est valide et comprise ; seule une partie de la résolution échoue. GraphQL renvoie les données partielles et les erreurs dans la même enveloppe.
2. `PageLivres`, avec contenu, page, taille, total et pages.
3. Non : GraphQL ajoute un langage, un cache et une complexité serveur. Il gagne quand le client a besoin de formes variées ou de plusieurs ressources en une requête.

## Chapitre 7

1. Le numéro identifie le champ sur le fil ; le nom n'est qu'une étiquette de code. Réutiliser un numéro pour un autre type de données casse la compatibilité.
2. `Lister` attend une réponse unique ; `SuivreNouveautes` reçoit plusieurs messages puis la fin du flux.
3. Pas sans passerelle : les navigateurs ne parlent pas gRPC nativement ; il faut gRPC-Web ou un proxy.

## Chapitre 8

1. Parce que du point de vue d'un client v1, tous ses endpoints disparaissent ; la rupture est volontaire et le numéro de version l'annonce.
2. Non : un client qui valide strictement le schéma peut refuser un champ inconnu, ou un consommateur qui sérialise puis compare peut être perturbé.
3. La traiter comme une rupture : revue, version majeure ou période de transition, et test de contrat qui vérifie la présence du champ.

## Chapitre 9

1. Parce que le serveur généré contient l'hôte et le port, et que l'ordre des clés peut varier ; sans normalisation, deux spécifications identiques produiraient des différences.
2. Il prouve que la comparaison détecte au moins une rupture connue ; il ne prouve pas qu'elle détecte toutes les ruptures.
3. Sur chaque commit pour les contrats, ou au minimum avant une release et après toute modification de contrôleur. Le coût est faible.

## Chapitre 10

1. Deux scripts ont ajouté un livre : le test de doublon du chapitre 5 et la mutation du chapitre 6.
2. Les versions de JDK/Maven, les messages exacts de bibliothèques, les temps, les ports si occupés.
3. Oui, par des tests de comportement ; mais sans contrat, on ne sait pas ce qui est promis, ni ce qui casse entre deux versions.

# Annexe B — Aide-mémoire {.annexe .b}

## Annotations et classes

| Élément | Rôle |
|---|---|
| `@RestController`, `@RequestMapping` | déclarer une surface HTTP |
| `@Operation`, `@Parameter`, `@Schema` | enrichir le document OpenAPI |
| `@Validated`, `@Min`, `@Max` | valider les paramètres |
| `ProblemDetail` | corps d'erreur RFC 9457 |
| `EntityModel`, `PagedModel` | élément et collection HATEOAS |
| `@Relation` | nommer `_embedded` et les relations |
| `@QueryMapping`, `@MutationMapping` | résolveurs GraphQL |
| `@GraphQlExceptionHandler` | erreur GraphQL typée |
| `@RestControllerAdvice`, `@Order` | avis d'erreurs prioritaire |

## En-têtes utiles

| En-tête | Exemple |
|---|---|
| `Accept` | `application/vnd.bibliotheque.v2+json` |
| `X-API-Version` | `2` |
| `Deprecation` | `true` |
| `Sunset` | `Wed, 31 Dec 2027 23:59:59 GMT` |
| `Link` | `</api/v2/livres>; rel="successor-version"` |
| `Content-Type` | `application/problem+json` pour une erreur |

## Commandes

```bash
# état du catalogue
curl -sS "http://127.0.0.1:8092/api/v2/livres?taille=2"

# en-têtes seuls
curl -sS -D - -o /dev/null "http://127.0.0.1:8092/api/livres?taille=1"

# document OpenAPI d'un groupe
curl -sS "http://127.0.0.1:8092/v3/api-docs/v1"

# requête GraphQL
curl -sS -X POST "http://127.0.0.1:8092/graphql" \
  -H "Content-Type: application/json" \
  --data-binary '{"query":"{ livre(isbn: \"978-2-0000-0001-3\") { titre } }"}'

# comparaison de contrats
java -jar target/outils/openapi-diff.jar contrats/v2.json target/evolue.json --state
```

## Fichiers du projet

| Fichier | Contenu |
|---|---|
| `pom.xml` | Spring Boot, springdoc, GraphQL, gRPC, plugins |
| `src/main/resources/application.properties` | ports, Problem Details, Swagger UI |
| `src/main/proto/livre.proto` | contrat gRPC |
| `src/main/resources/graphql/schema.graphqls` | schéma GraphQL |
| `contrats/v1.json`, `contrats/v2.json` | contrats versionnés |
| `outils/` | normalisation, évolution, rupture, porte |
| `chapitres/` | scripts exécutés par la campagne |

# Annexe C — Sources {.annexe .c}

## Spécifications et documentations officielles

- OpenAPI Specification 3.1, <https://spec.openapis.org/oas/v3.1.0>.
- springdoc-openapi, documentation et guides, <https://springdoc.org/>.
- Spring HATEOAS, référence, <https://docs.spring.io/spring-hateoas/reference/>.
- Spring GraphQL, référence, <https://docs.spring.io/spring-graphql/reference/>.
- GraphQL Specification, <https://spec.graphql.org/>.
- gRPC, documentation et concepts, <https://grpc.io/docs/>.
- Protocol Buffers, guide du langage, <https://protobuf.dev/programming-guides/proto3/>.
- RFC 9457, *Problem Details for HTTP APIs*, <https://www.rfc-editor.org/rfc/rfc9457>.
- RFC 9110, *HTTP Semantics*, <https://www.rfc-editor.org/rfc/rfc9110>.
- openapi-diff, dépôt et documentation, <https://github.com/OpenAPITools/openapi-diff>.

## Ouvrages consultés dans `Assets/`

- Devlin Basilan Duldulao, *Spring Boot and Angular*, chapitres consacrés à REST, HTTP et à la conception des services. Consulté pour les conventions REST et la présentation des échanges ; aucun texte, exemple ni jeu de données n'est reproduit.

Les autres ouvrages de `Assets/` (UML, JPA, SQL, Docker, Flutter) ne sont pas des sources directes de ce tome.

## Travaux de la série

- Tomes 10 (Spring Boot) et 15 (Sécurité) pour les API Spring et leur protection.
- Tome 18 (Observabilité) pour les traces et métriques d'une API.
- Tome 20 (Tests avancés) pour les contrats Pact et la stratégie de test.
- Tome 21 (Résilience) pour les appels entre services et les délais.
- Tome 24 (Performance JVM) pour la mesure et la reproductibilité des campagnes.

## Le projet

Le code complet, les scripts de chapitre, les outils et les sorties se trouvent dans `livres/code/bibliotheque-api`. La campagne se rejoue par `python executer.py` ; le livre s'assemble par `python sources-api/assemble.py sources-api/api.src.md api.md` puis `python build.py api.md Conception_API.pdf`.
