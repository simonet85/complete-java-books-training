% Sécurité
<style>
/* propre au tome Sécurité : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Sécurité<br>protéger une API Spring Boot</div>
  <div class="s">Jeton JWT, resource server, rôles et droits, Keycloak, OpenID connect,<br>appartenance des données, OWASP, secrets, tests de sécurité</div>
  <div class="rule"></div>
  <div class="m">Spring Boot 4.2 · Spring Security 7 · Keycloak 26 · Java 17 · Docker<br>Projet fil rouge : le catalogue et les prêts de la bibliothèque, ouverts aux seuls ayants droit</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le quinzième de la série. L'API de la bibliothèque, écrite au tome *Spring Boot* (tome 10) et enrichie d'événements au tome *Messagerie et événements* (tome 11), répond à tout le monde : n'importe qui peut supprimer un livre ou lire les pénalités d'un autre. Ce tome lui ajoute une porte : un serveur d'identité **Keycloak**, des jetons **JWT**, des **rôles**, et des règles d'appartenance. À la fin, chaque appel est authentifié, autorisé, et testé.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les commandes du livre ont été exécutées sur l'atelier décrit au chapitre 0, et chaque bloc **Résultat** est leur sortie réelle. Les jetons, les dates d'expiration et les identifiants de conteneurs seront différents chez vous : un jeton JWT change à chaque émission.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Docker Desktop, Git Bash, curl et Python 3.12 sous Windows ; Maven est fourni par le projet (`mvnw`). Savoir lire une API Spring Boot (tome 10) et connaître JPA (tome 6) aide beaucoup. Keycloak et Oracle sont téléchargés au premier démarrage : prévoyez une connexion et quelques minutes.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Authentifier</p>
<p><span class="n">0</span>L'atelier : Keycloak, l'API et le premier jeton</p>
<p><span class="n">1</span>Authentification et autorisation : la chaîne de filtres</p>
<p><span class="n">2</span>Une ressource protégée par JWT</p>
<p><span class="n">3</span>Rôles et sécurité des méthodes</p>
<p class="tp-part">Autoriser finement</p>
<p><span class="n">4</span>Keycloak et OpenID connect</p>
<p><span class="n">5</span>Les droits sur les données : l'appartenance</p>
<p><span class="n">6</span>OWASP : injection, configuration, en-têtes</p>
<p class="tp-part">Durcir et vérifier</p>
<p><span class="n">7</span>Secrets et configuration</p>
<p><span class="n">8</span>Tester la sécurité</p>
<p><span class="n">9</span>Synthèse : l'API complète protégée</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : jetons, annotations, propriétés</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le projet est une copie du tome 10, à laquelle s'ajoutent la sécurité et un serveur d'identité. Il est dans `code/bibliotheque-securite` :

| Dossier | Contenu |
|---|---|
| `compose.yaml` | Oracle et Keycloak, démarrés par Spring Boot en développement |
| `keycloak/realm-bibliotheque.json` | le realm importé : clients, utilisateurs, rôles |
| `src/main/java/.../securite/` | la chaîne de filtres, les autorités, l'utilisateur courant |
| `src/test/java/...` | tests à jeton simulé et test complet avec Keycloak |
| `chapitres/`, `sorties/` | les commandes de chaque chapitre, et leurs résultats |
| `executer.py`, `outils.sh` | le banc d'exécution qui remplit `sorties/` |

</section>

# L'atelier : Keycloak, l'API et le premier jeton {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- démarrer l'API, Oracle et Keycloak d'un seul geste ;
- connaître le realm, les clients, les rôles et les comptes de l'atelier ;
- obtenir un premier jeton et constater que l'API est déjà fermée.
</div>

<div class="box clair" markdown="1">
En clair

Un **fournisseur d'identité** (ici Keycloak) héberge les comptes et délivre des **jetons** signés. L'API ne connaît aucun mot de passe : elle reçoit un jeton, vérifie sa signature, lit les rôles qu'il contient, et décide. C'est le modèle **OAuth2** « resource server » : le fournisseur est l'**émetteur**, l'API est la **ressource**.
</div>

## Ce qui change par rapport au tome 10

Le code de la bibliothèque est repris tel quel. Trois différences seulement : une colonne `identifiant` sur `Membre` (le compte Keycloak auquel le membre est rattaché), deux starters de sécurité dans le `pom.xml`, et les classes du paquet `securite`. Le reste — entités, services, contrôleurs, erreurs, tests métier — ne bouge pas.

## Démarrer l'environnement

Le fichier compose ajoute Keycloak à Oracle :

```yaml
# L'environnement de développement : la base Oracle et le serveur d'identité Keycloak.
# Inutile de les lancer : « ./mvnw spring-boot:run » démarre compose.yaml (module
# spring-boot-docker-compose), attend qu'Oracle réponde et y connecte l'application.
services:
  oracle:
    image: gvenzl/oracle-xe:21-slim-faststart      # Oracle 21c XE, l'image de toute la série
    environment:
      ORACLE_PASSWORD: bibliotheque                # SYSTEM
      APP_USER: bibliotheque                       # le compte de l'application, créé au 1er démarrage
      APP_USER_PASSWORD: bibliotheque
    ports:
      - "1523:1521"                                # 1522 est pris par biblio-oracle (tomes 4, 5, 7)
    healthcheck:                                   # « prête » seulement quand la base répond
      test: ["CMD", "healthcheck.sh"]
      interval: 10s
      timeout: 5s
      retries: 30
  keycloak:
    image: quay.io/keycloak/keycloak:26.4.0        # le fournisseur OAuth2/OIDC
    command: ["start-dev", "--import-realm"]       # mode développement, realm importé au démarrage
    environment:
      # les valeurs viennent de .env (ignoré par Git) ; les défauts ne servent qu'en atelier
      KC_BOOTSTRAP_ADMIN_USERNAME: ${KEYCLOAK_ADMIN:-admin}
      KC_BOOTSTRAP_ADMIN_PASSWORD: ${KEYCLOAK_MOT_DE_PASSE:-admin}
    volumes:
      - ./keycloak:/opt/keycloak/data/import:ro    # realm-bibliotheque.json importé au 1er démarrage
    ports:
      - "8180:8080"                                # 8080 est déjà pris par l'application
    healthcheck:
      test: ["CMD", "bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/8080"]
      interval: 5s
      timeout: 3s
      retries: 60
```

`--import-realm` fait lire à Keycloak tous les fichiers de `keycloak/` au premier démarrage. Le mode `start-dev` ne convient qu'à l'atelier : pas de TLS, données en mémoire.

```bash
demarrer --bibliotheque.aujourdhui=2026-12-01
attendre_keycloak
curl -s localhost:8090/actuator/health | python -c "import sys,json; print('application :', json.load(sys.stdin)['status'])"
curl -s -o /dev/null -w "keycloak    : HTTP %{http_code}\n" "$KEYCLOAK/.well-known/openid-configuration"
```

<p class="res">Résultat</p>

```text
application : UP
keycloak    : HTTP 200
```

L'application attend Oracle (sonde `healthcheck`) ; Keycloak démarre à côté. Le module `spring-boot-docker-compose` s'en occupe et connecte l'application à la base sans configuration.

L'API écoute sur le port **8090** : le 8080 est souvent occupé par un autre projet sur un poste de développement, et `server.port` évite d'avoir à arrêter quoi que ce soit. Tous les scripts du livre visent `localhost:8090`.

## Le realm importé

Un **realm** est un espace clos : ses utilisateurs, ses rôles, ses clients. Voici le nôtre, réduit à l'essentiel :

```json
"roles": {
  "realm": [
    { "name": "BIBLIOTHECAIRE", "description": "Gère le catalogue et les prêts" },
    { "name": "ADHERENT", "description": "Emprunte des livres pour lui-même" }
  ]
},
"users": [
  {
    "username": "bibliothecaire",
    "enabled": true,
    "emailVerified": true,
    "email": "biblio@exemple.fr",
    "firstName": "Biblio",
    "lastName": "Thécaire",
    "credentials": [{ "type": "password", "value": "bibliothecaire", "temporary": false }],
    "realmRoles": ["BIBLIOTHECAIRE"]
  },
  {
    "username": "awa",
    "enabled": true,
    "emailVerified": true,
    "email": "awa@exemple.fr",
    "firstName": "Awa",
    "lastName": "Koné",
    "credentials": [{ "type": "password", "value": "awa", "temporary": false }],
    "realmRoles": ["ADHERENT"]
  },
  {
    "username": "koffi",
    "enabled": true,
    "emailVerified": true,
    "email": "koffi@exemple.fr",
    "firstName": "Koffi",
    "lastName": "Yao",
    "credentials": [{ "type": "password", "value": "koffi", "temporary": false }],
    "realmRoles": ["ADHERENT"]
  }
],
```

Trois comptes d'atelier, deux rôles de realm, un client public `bibliotheque-api`. Les mots de passe sont ceux des démonstrations ; le chapitre 7 explique pourquoi ils ne doivent pas sortir de l'atelier.

Keycloak publie sa configuration sur une adresse bien connue : le suffixe `/.well-known/openid-configuration` du realm.

```bash
curl -s "$KEYCLOAK/.well-known/openid-configuration" | python -c "
import sys, json
d = json.load(sys.stdin)
print('emetteur :', d['issuer'])
print('jetons   :', d['token_endpoint'])
print('cles     :', d['jwks_uri'])
"
```

<p class="res">Résultat</p>

```text
emetteur : http://localhost:8180/realms/bibliotheque
jetons   : http://localhost:8180/realms/bibliotheque/protocol/openid-connect/token
cles     : http://localhost:8180/realms/bibliotheque/protocol/openid-connect/certs
```

## Un premier jeton

Le flux « mot de passe » (direct access grant) échange un compte contre un jeton. Il est activé sur ce client public et réservé à l'atelier : un vrai client passerait par la page de connexion OIDC.

```bash
# jeton UTILISATEUR [MOT_DE_PASSE] : un jeton d'accès OAuth2 pour ce compte Keycloak.
# Flux « mot de passe » (direct access grant), réservé à l'atelier : un vrai client
# passerait par la page de connexion OIDC.
jeton() {
    curl -s -X POST "$KEYCLOAK/protocol/openid-connect/token" \
        -d grant_type=password -d client_id="$CLIENT" \
        -d username="$1" -d password="${2:-$1}" -d scope=openid \
    | python -c "import sys,json; print(json.load(sys.stdin)['access_token'])"
}
```

```bash
J=$(jeton awa)
J="$J" python -c "
import os, base64, json
p = os.environ['J'].split('.')
def partie(segment):
    return json.loads(base64.urlsafe_b64decode(segment + '=' * (-len(segment) % 4)))
entete = partie(p[0])
corps = partie(p[1])
print('algorithme :', entete['alg'])
print('compte     :', corps['preferred_username'])
print('roles      :', corps['realm_access']['roles'])
print('emetteur   :', corps['iss'])
print('expire le  :', corps['exp'])
"
```

<p class="res">Résultat</p>

```text
algorithme : RS256
compte     : awa
roles      : ['ADHERENT']
emetteur   : http://localhost:8180/realms/bibliotheque
expire le  : 1796638554
```

Le jeton se lit en trois parties séparées par des points : l'en-tête (algorithme, identifiant de clé), le corps (les *claims*), la signature. Ici, aucun mot de passe n'apparaît : seulement un compte, des rôles et une date d'expiration.

## Déjà protégé

Avant même d'écrire une ligne de code, l'API refuse les appels anonymes :

```bash
curl -s -i localhost:8090/livres | head -n 20
```

<p class="res">Résultat</p>

```text
HTTP/1.1 401 
WWW-Authenticate: Bearer
X-Content-Type-Options: nosniff
X-XSS-Protection: 0
Cache-Control: no-cache, no-store, max-age=0, must-revalidate
Pragma: no-cache
Expires: 0
X-Frame-Options: DENY
Content-Type: application/problem+json
Content-Length: 146
Date: Mon, 07 Dec 2026 10:10:54 GMT

{
  "detail" : "un jeton d'acces valide est necessaire",
  "instance" : "/livres",
  "status" : 401,
  "title" : "authentification requise"
}
```

Le code **401** et l'en-tête `WWW-Authenticate: Bearer` disent au client comment s'authentifier. Le corps est au format standard des erreurs (RFC 9457), le même que celui de nos règles métier.

<div class="box piege" markdown="1">
Piège : croire que « ça démarre » suffit

Le premier lancement télécharge les images Oracle et Keycloak, puis importe le realm : plusieurs minutes. `demarrer` attend la sonde de santé de l'application ; `attendre_keycloak` attend celle du realm. Si un script échoue juste après un `docker compose down`, relancez-le : Keycloak importe son realm au démarrage, pas à chaque requête.
</div>

<div class="box tp" markdown="1">
TP guidé 0 — l'environnement

1. Dans `code/bibliotheque-securite`, lancez `python executer.py ch00` (ou, à la main, `./mvnw spring-boot:run` après avoir lu `outils.sh`).
2. Ouvrez `http://localhost:8180` : la console d'administration Keycloak (compte `admin`, mot de passe `admin`).
3. Dans le realm `bibliotheque`, retrouvez les trois utilisateurs et les deux rôles.
4. Demandez un jeton pour `awa`, puis collez-le dans un décodeur JWT : repérez `iss`, `preferred_username`, `realm_access.roles`, `exp`.
5. Appelez `GET /livres` sans jeton, puis avec : comparez 401 et 200.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Combien de rôles contient le jeton de `awa` ? Et celui de `bibliothecaire` ?
2. ★★ Que se passe-t-il si l'on demande un jeton avec le mot de passe `faux` ? Quel code HTTP ?
3. ★★★ Le realm contient un client `bibliotheque-api` *public*. Qu'est-ce que cela change pour le secret client ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — la fiche d'identité

Écrivez un script `qui.sh` qui prend un nom de compte, demande un jeton, et affiche son compte, ses rôles et le temps restant avant expiration (`exp` moins l'heure actuelle). Il servira à vérifier vos comptes tout au long du livre.
</div>

<div class="box retenir" markdown="1">
À retenir

- Keycloak est l'émetteur ; l'API est la ressource ; le jeton est le laissez-passer.
- Le realm regroupe comptes, rôles et clients ; il est importé au démarrage.
- Un jeton JWT se lit (en-tête, claims, signature) mais ne se modifie pas sans la clé privée.
- 401 = « je ne sais pas qui vous êtes » ; 403 = « je sais, mais vous n'avez pas le droit ».
</div>

# Authentification et autorisation : la chaîne de filtres {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer authentification et autorisation ;
- lire une chaîne de filtres Spring Security ;
- choisir entre règle d'URL et règle de méthode.
</div>

<div class="box clair" markdown="1">
En clair

**S'authentifier**, c'est prouver son identité : un jeton valide. **Être autorisé**, c'est avoir le droit de faire cette action précise : supprimer un livre, lire les pénalités d'un autre. Spring Security répond aux deux questions, dans cet ordre, pour chaque requête.
</div>

## Les deux starters

Le `pom.xml` ajoute la sécurité et le support OAuth2 pour les resource servers :

```xml
<!-- Authentification par jeton JWT et contrôle des droits -->
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

Le premier apporte la chaîne de filtres ; le second sait décoder et valider un JWT. Ils ne changent rien au métier : seulement qui a le droit d'entrer.

## La chaîne de filtres

Chaque requête HTTP traverse une chaîne de filtres avant d'atteindre le contrôleur. Notre configuration en tient lieu de plan :

```java
package fr.exemple.bibliotheque.securite;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * La chaîne de filtres de l'API :
 *  - chaque requête doit porter un jeton JWT valide, sauf la sonde de santé ;
 *  - les rôles Keycloak deviennent des autorités Spring (ROLE_BIBLIOTHECAIRE...) ;
 *  - les écritures du catalogue et les membres sont réservés aux bibliothécaires ;
 *  - @EnableMethodSecurity active @PreAuthorize pour les règles plus fines (appartenance).
 */
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class SecuriteConfiguration {

    @Bean
    SecurityFilterChain chaine(HttpSecurity http, RefusSecurite refus) throws Exception {
        http
            // API sans navigateur ni session : un jeton par requête, pas de cookie
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(requetes -> requetes
                // la sonde de sante reste ouverte (Docker, orchestrateurs)
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                // les autres points Actuator demandent le role bibliothecaire (dont l'arret)
                .requestMatchers("/actuator/**").hasRole("BIBLIOTHECAIRE")
                // la gestion du catalogue et des membres est un geste de bibliothecaire
                .requestMatchers(HttpMethod.POST, "/livres").hasRole("BIBLIOTHECAIRE")
                .requestMatchers(HttpMethod.PUT, "/livres/*").hasRole("BIBLIOTHECAIRE")
                .requestMatchers(HttpMethod.DELETE, "/livres/*").hasRole("BIBLIOTHECAIRE")
                .requestMatchers("/membres", "/membres/**").hasRole("BIBLIOTHECAIRE")
                // tout le reste (consultation, emprunts) demande au moins un jeton valide
                .anyRequest().authenticated())
            // l'API est un resource server : elle valide les JWT emis par Keycloak
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt.jwtAuthenticationConverter(convertisseur()))
                .authenticationEntryPoint(refus)
                .accessDeniedHandler(refus));
        return http.build();
    }

    private JwtAuthenticationConverter convertisseur() {
        JwtAuthenticationConverter convertisseur = new JwtAuthenticationConverter();
        convertisseur.setJwtGrantedAuthoritiesConverter(new ConvertisseurAutorites());
        return convertisseur;
    }
}
```

Trois idées à retenir. **Sans session** : l'API ne pose pas de cookie, chaque requête porte son jeton (`STATELESS`). **Sans CSRF** : le CSRF protège les formulaires à cookie ; une API à jeton n'en a pas besoin. **Des règles ordonnées** : la première qui correspond gagne — les exceptions (santé) d'abord, le fourre-tout `anyRequest().authenticated()` en dernier.

## Les quatre réponses

Un même appel, quatre situations :

```bash
echo "sans jeton                 : $(curl -s -o /dev/null -w '%{http_code}' localhost:8090/livres)"
echo "jeton adhérent, GET        : $(curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres)"
echo "jeton adhérent, POST       : $(curl -s -o /dev/null -w '%{http_code}' -X POST -H "Authorization: Bearer $(jeton awa)" -H 'Content-Type: application/json' -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "annee": 1947}' localhost:8090/livres)"
echo "jeton bibliothécaire, POST : $(curl -s -o /dev/null -w '%{http_code}' -X POST -H "Authorization: Bearer $(jeton bibliothecaire)" -H 'Content-Type: application/json' -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "annee": 1947}' localhost:8090/livres)"
```

<p class="res">Résultat</p>

```text
sans jeton                 : 401
jeton adhérent, GET        : 200
jeton adhérent, POST       : 403
jeton bibliothécaire, POST : 201
```

- sans jeton : **401**, l'API ne sait pas qui vous êtes ;
- adhérent sur une lecture : **200**, un jeton valide suffit ;
- adhérent sur une écriture : **403**, le rôle manque ;
- bibliothécaire sur la même écriture : **201**, le livre est créé.

## Le corps des refus

Les refus de Spring Security sortent au même format que nos erreurs métier :

```bash
curl -s -X POST -H "Authorization: Bearer $(jeton awa)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782253009689", "titre": "Doublon", "auteur": "Moi", "annee": 2026}' \
     localhost:8090/livres | python -m json.tool
```

<p class="res">Résultat</p>

```text
{
    "detail": "vos droits ne permettent pas cette operation",
    "instance": "/livres",
    "status": 403,
    "title": "acces refuse"
}
```

Le client n'a donc qu'un seul format d'erreur à comprendre : `type`, `title`, `status`, `detail`, `instance`.

## Une lecture autorisée

```bash
curl -s -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres | python -c "
import sys, json
for livre in json.load(sys.stdin):
    print('-', livre['titre'], '-', livre['auteur'])
"
```

<p class="res">Résultat</p>

```text
- Candide - Voltaire
- Germinal - Émile Zola
- La Peste - Albert Camus
- Les Misérables - Victor Hugo
- L'Étranger - Albert Camus
- Notre-Dame de Paris - Victor Hugo
```

L'ordre alphabétique vient du `Sort.by("titre")` du contrôleur ; la sécurité n'y touche pas.

<div class="box piege" markdown="1">
Piège : 401, 403 et 404

- **401** : aucun jeton, ou jeton invalide — à corriger en s'authentifiant.
- **403** : jeton valide, droit insuffisant — inutile de réessayer avec le même compte.
- **404** : la ressource n'existe pas, ou on la cache à qui n'a pas le droit de la voir.

Un refus mal placé (404 au lieu de 403) n'est pas une faille en soi, mais il brouille le diagnostic. Choisissez une convention et tenez-la.
</div>

<div class="box tp" markdown="1">
TP guidé 1 — lire la chaîne

1. Ouvrez `SecuriteConfiguration` et repérez les quatre familles de règles.
2. Provoquez chaque réponse de la section « Les quatre réponses » avec curl.
3. Ajoutez `/actuator/info` aux points ouverts, reconstruisez, vérifiez que l'appel anonyme passe.
4. Remettez la règle comme avant.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi `csrf` est-il désactivé ici, et pas dans une application à formulaires ?
2. ★★ Que se passe-t-il si `anyRequest().authenticated()` est placé avant les règles sur `/livres` ?
3. ★★★ Écrivez la règle qui ouvre `GET /livres` au public mais garde le reste fermé, et expliquez le compromis.
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — un tableau des droits

Dessinez un tableau lignes = points d'accès, colonnes = anonyme, adhérent, bibliothécaire, et cochez les codes attendus. Vérifiez-le ensuite avec `curl`. C'est le document qui manque le plus souvent dans un projet réel.
</div>

<div class="box retenir" markdown="1">
À retenir

- Authentification d'abord, autorisation ensuite, à chaque requête.
- Une API à jeton est sans session et sans CSRF.
- Les règles d'URL sont grossières et suffisent souvent ; les règles de méthode affinent.
- Un seul format d'erreur, y compris pour les refus.
</div>

# Une ressource protégée par JWT {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- décrire un JWT et ses claims ;
- vérifier une signature avec le JWKS du fournisseur ;
- configurer l'émetteur et refuser un jeton falsifié.
</div>

<div class="box clair" markdown="1">
En clair

Un **JWT** est un texte signé : `en-tête.corps.signature`. L'émetteur signe avec sa clé privée ; l'API vérifie avec la clé publique, publiée dans un **JWKS** (JSON Web Key Set). Si un octet du corps change, la signature ne correspond plus : le jeton est rejeté avant même d'être lu.
</div>

## Les clés du fournisseur

```bash
curl -s "$KEYCLOAK/protocol/openid-connect/certs" | python -c "
import sys, json
for cle in json.load(sys.stdin)['keys']:
    print('cle', cle['kid'], '-', cle['kty'], cle.get('alg', ''))
"
```

<p class="res">Résultat</p>

```text
cle wtc7xkeGVdlPLolOmEMGB-rllyTboRwOP2Q_0aekMCA - RSA RSA-OAEP
cle UkdoZdg092qj7t7t69cUCVFHkMZTUJ46FToH2tPswNk - RSA RS256
```

Ces clés sont publiques : n'importe qui peut vérifier une signature, personne ne peut en fabriquer une sans la clé privée de Keycloak.

## Déclarer l'émetteur

Une seule propriété suffit ; Spring lit la configuration OpenID connect de l'émetteur et en déduit le JWKS :

```properties
# --- Securite --------------------------------------------------------------------
# L'API est un « resource server » : elle valide des jetons JWT emis par Keycloak.
# L'adresse du realm suffit : Spring lit sa configuration OpenID connect (RFC 8414).
# En production, BIBLIOTHEQUE_ISSUER impose l'adresse du fournisseur (application-prod).
spring.security.oauth2.resourceserver.jwt.issuer-uri=${BIBLIOTHEQUE_ISSUER:http://localhost:8180/realms/bibliotheque}
```

La valeur par défaut vise l'atelier ; `application-prod.properties` exige une variable d'environnement. Nous y reviendrons au chapitre 7.

```bash
J=$(jeton awa)
J="$J" python -c "
import os, base64, json
p = os.environ['J'].split('.')
corps = json.loads(base64.urlsafe_b64decode(p[1] + '=' * (-len(p[1]) % 4)))
print('emetteur du jeton :', corps['iss'])
"
grep -n "issuer-uri" src/main/resources/application.properties
```

<p class="res">Résultat</p>

```text
emetteur du jeton : http://localhost:8180/realms/bibliotheque
27:spring.security.oauth2.resourceserver.jwt.issuer-uri=${BIBLIOTHEQUE_ISSUER:http://localhost:8180/realms/bibliotheque}
```

Le claim `iss` du jeton et l'`issuer-uri` configuré doivent correspondre. Un jeton d'un autre realm, même valide, est refusé : c'est la première barrière contre les jetons « d'ailleurs ».

## Un jeton falsifié

Modifions un caractère du jeton :

```bash
J=$(jeton awa)
curl -s -i -H "Authorization: Bearer ${J}x" localhost:8090/livres | head -n 12
```

<p class="res">Résultat</p>

```text
HTTP/1.1 401 
WWW-Authenticate: Bearer
X-Content-Type-Options: nosniff
X-XSS-Protection: 0
Cache-Control: no-cache, no-store, max-age=0, must-revalidate
Pragma: no-cache
Expires: 0
X-Frame-Options: DENY
Content-Type: application/problem+json
Content-Length: 146
Date: Mon, 07 Dec 2026 10:01:58 GMT
```

La signature ne correspond plus. L'en-tête `WWW-Authenticate: Bearer` rappelle le schéma attendu ; le corps reste au format habituel.

<div class="box piege" markdown="1">
Piège : le jeton qui traîne

Un JWT est un porteur : qui l'a peut l'utiliser jusqu'à expiration. Dans l'atelier, cinq minutes suffisent. Dans la vie réelle : jamais de jeton dans une URL, un journal ou un ticket ; des durées courtes ; un *refresh token* pour renouveler ; une révocation côté fournisseur en cas de fuite.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — à la main

1. Demandez un jeton pour `awa` et copiez-le dans un éditeur.
2. Découpez-le en trois segments ; décodez le premier et le deuxième (base64url) avec Python : `base64.urlsafe_b64decode(segment + "=" * (-len(segment) % 4))`.
3. Changez une lettre du corps, recomposez, appelez l'API : 401.
4. Attendez l'expiration (claim `exp`) et réessayez : 401 aussi.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quels claims changent d'un jeton à l'autre pour le même compte ?
2. ★★ Pourquoi l'API n'a-t-elle pas besoin du secret client de Keycloak pour valider un jeton ?
3. ★★★ Ajoutez un contrôle d'`aud` (audience) : un jeton destiné à un autre client doit être refusé. Où placer ce contrôle ?
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — le décodeur du bibliothécaire

Étendez `qui.sh` du chapitre 0 : il affiche maintenant `iss`, `aud`, `exp` en date lisible, et les claims personnalisés. Il doit refuser un jeton tronqué avec un message clair.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un JWT est signé, pas chiffré : lisible par tous, modifiable par personne.
- L'API vérifie signature, émetteur et dates ; l'audience est un contrôle supplémentaire.
- Les clés publiques viennent du JWKS ; la clé privée ne quitte jamais Keycloak.
- Un jeton est un mot de passe temporaire : il ne se partage pas.
</div>

# Rôles et sécurité des méthodes {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- transformer les rôles Keycloak en autorités Spring ;
- poser des règles `@PreAuthorize` sur les contrôleurs ;
- choisir entre règle d'URL, règle de méthode et règle de service.
</div>

<div class="box clair" markdown="1">
En clair

Keycloak déclare des rôles de realm (`BIBLIOTHECAIRE`, `ADHERENT`) et les range dans le claim `realm_access.roles`. Spring raisonne en **autorités** : `ROLE_BIBLIOTHECAIRE`, `ROLE_ADHERENT`. Un convertisseur fait le pont ; ensuite, `hasRole('BIBLIOTHECAIRE')` suffit dans une annotation.
</div>

## Du claim à l'autorité

```java
public Collection<GrantedAuthority> convert(Jwt jwt) {
    Set<GrantedAuthority> autorites = new LinkedHashSet<>(portees.convert(jwt));
    if (jwt.getClaim("realm_access") instanceof Map<?, ?> realm
            && realm.get("roles") instanceof Collection<?> roles) {
        for (Object role : roles) {
            autorites.add(new SimpleGrantedAuthority("ROLE_" + role));
        }
    }
```

Le convertisseur standard lit les portées (`scope`) ; on y ajoute les rôles du realm avec le préfixe `ROLE_`. `hasRole("X")` cherche `ROLE_X` ; `hasAuthority("ROLE_X")` cherche le texte exact.

## Des règles sur les méthodes

```java
@PostMapping
@PreAuthorize("hasRole('BIBLIOTHECAIRE')")
@Transactional
public ResponseEntity<LivreDto> creer(@Valid @RequestBody LivreDto dto) {
    if (livres.existsByIsbn(dto.isbn())) {
        throw new RegleMetierException("un livre avec l'ISBN " + dto.isbn() + " existe déjà");
    }
    Livre livre = livres.save(dto.versEntite());
    return ResponseEntity.created(URI.create("/livres/" + livre.getIsbn())).body(LivreDto.depuis(livre));
}
```

Les écritures du catalogue sont annotées ; les lectures restent ouvertes aux porteurs d'un jeton valide par la règle d'URL. Les deux couches se complètent : l'URL filtre tôt, l'annotation documente l'intention au plus près du code.

## En pratique

```bash
curl -s -i -X POST -H "Authorization: Bearer $(jeton bibliothecaire)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070333895", "titre": "Les Fleurs du mal", "auteur": "Charles Baudelaire", "genre": "poesie", "annee": 1857}' \
     localhost:8090/livres | grep -E "^(HTTP|Location)"
```

<p class="res">Résultat</p>

```text
HTTP/1.1 201 
Location: /livres/9782070333895
```

```bash
curl -s -X POST -H "Authorization: Bearer $(jeton awa)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "annee": 1947}' \
     localhost:8090/livres | python -m json.tool
```

<p class="res">Résultat</p>

```text
{
    "detail": "vos droits ne permettent pas cette operation",
    "instance": "/livres",
    "status": 403,
    "title": "acces refuse"
}
```

```bash
curl -s -o /dev/null -w "DELETE La Peste (bibliothecaire) : %{http_code}\n" -X DELETE \
     -H "Authorization: Bearer $(jeton bibliothecaire)" localhost:8090/livres/9782070368228
curl -s -o /dev/null -w "GET La Peste (adherent)           : %{http_code}\n" \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres/9782070368228
```

<p class="res">Résultat</p>

```text
DELETE La Peste (bibliothecaire) : 204
GET La Peste (adherent)           : 404
```

Le bibliothécaire supprime : 204. L'adhérent relit : 404, le livre n'existe plus.

```bash
curl -s -o /dev/null -w "DELETE Les Fleurs du mal (adherent) : %{http_code}\n" -X DELETE \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres/9782070333895
curl -s -o /dev/null -w "GET Les Fleurs du mal (adherent)    : %{http_code}\n" \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres/9782070333895
```

<p class="res">Résultat</p>

```text
DELETE Les Fleurs du mal (adherent) : 403
GET Les Fleurs du mal (adherent)    : 200
```

L'adhérent ne peut pas supprimer : 403, et le livre est toujours là (200).

## Trois étages, pas un

Une règle d'URL ignore *qui* est concerné : elle ne sait pas si le prêt est le vôtre. Une règle de méthode peut le lire (`#idMembre`), une règle de service le vérifie sur les données chargées. Le chapitre 5 descend jusqu'au service, parce que c'est là que vivent les règles métier.

<div class="box piege" markdown="1">
Piège : `hasRole` et le préfixe

- `hasRole("BIBLIOTHECAIRE")` teste `ROLE_BIBLIOTHECAIRE`.
- `hasAuthority("BIBLIOTHECAIRE")` teste `BIBLIOTHECAIRE` sans préfixe : échec silencieux.

De même, les noms de rôles sont sensibles à la casse : `BIBLIOTHECAIRE` n'est pas `bibliothecaire`. Une faute de frappe donne un 403 parfaitement correct mais inexplicable.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — la hiérarchie

1. Ajoutez au realm un rôle `BIBLIOTHECAIRE_CHEF` et un compte.
2. Faites-en un rôle composite qui inclut `BIBLIOTHECAIRE`.
3. Vérifiez dans le jeton que `realm_access.roles` contient les deux rôles.
4. Appelez une écriture du catalogue : elle passe sans changer une annotation.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi l'annotation est-elle posée sur les méthodes d'écriture et non sur la classe `LivreController` ?
2. ★★ Écrivez une règle `@PreAuthorize` qui exige à la fois le rôle bibliothécaire et un claim `email_verified` vrai.
3. ★★★ Un adhérent doit pouvoir modifier *son* profil, pas celui d'un autre. Quelle règle de méthode écririez-vous, et quelle vérification de service l'accompagne ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — le rôle manquant

Ajoutez un rôle `ANIMATEUR` autorisé à créer des emprunts pour n'importe quel membre, mais à ne rien écrire au catalogue. Mettez à jour le realm, la configuration et les tests, et prouvez-le avec curl.
</div>

<div class="box retenir" markdown="1">
À retenir

- Rôles Keycloak → autorités Spring via un convertisseur ; préfixe `ROLE_`.
- `@EnableMethodSecurity` active `@PreAuthorize`.
- URL, méthode, service : chaque étage a son rôle, aucun ne remplace les autres.
- Les refus doivent rester explicables : mêmes noms, même casse, même format.
</div>

# Keycloak et OpenID connect {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire la découverte OpenID connect ;
- comprendre les flux du fournisseur ;
- gérer comptes, rôles et jetons dans Keycloak.
</div>

<div class="box clair" markdown="1">
En clair

**OpenID connect** est la couche d'identité posée sur OAuth2 : un document de découverte, des points d'accès standard, des jetons signés. Keycloak l'implémente. L'API n'a besoin que de l'émetteur ; le client, lui, a besoin des points `authorization`, `token` et `end_session`.
</div>

## La découverte

```bash
curl -s "$KEYCLOAK/.well-known/openid-configuration" | python -c "
import sys, json
d = json.load(sys.stdin)
for nom in ['issuer', 'authorization_endpoint', 'token_endpoint', 'end_session_endpoint', 'jwks_uri']:
    print(nom, ':', d.get(nom, '(absent)'))
"
```

<p class="res">Résultat</p>

```text
issuer : http://localhost:8180/realms/bibliotheque
authorization_endpoint : http://localhost:8180/realms/bibliotheque/protocol/openid-connect/auth
token_endpoint : http://localhost:8180/realms/bibliotheque/protocol/openid-connect/token
end_session_endpoint : http://localhost:8180/realms/bibliotheque/protocol/openid-connect/logout
jwks_uri : http://localhost:8180/realms/bibliotheque/protocol/openid-connect/certs
```

Un client générique lit ces adresses et fonctionne avec n'importe quel fournisseur conforme, sans code spécifique.

## Le client de l'atelier

```json
  "clients": [
    {
      "clientId": "bibliotheque-api",
      "name": "API de la bibliothèque",
      "enabled": true,
      "protocol": "openid-connect",
      "publicClient": true,
      "standardFlowEnabled": false,
      "implicitFlowEnabled": false,
      "directAccessGrantsEnabled": true,
      "serviceAccountsEnabled": false,
      "defaultClientScopes": ["profile", "email", "roles"]
    }
  ]
}
```

`publicClient: true` : pas de secret, donc pas de secret à protéger côté application de démonstration. `directAccessGrantsEnabled: true` ouvre le flux mot de passe, pratique pour les scripts. `standardFlowEnabled: false` ferme le flux navigateur : un vrai client le rouvrirait.

## Les flux

| Flux | Qui l'utilise | Quand |
|---|---|---|
| Code d'autorisation (+ PKCE) | applications web et mobiles | en production, avec redirection |
| Mot de passe (direct grant) | scripts, atelier | jamais avec de vrais utilisateurs |
| Client credentials | services sans utilisateur | appels machine à machine |
| Refresh token | tous les clients | renouveler sans redemander |

## Rôles et comptes

```bash
for compte in awa bibliothecaire; do
  J=$(jeton "$compte")
  J="$J" COMPTE="$compte" python -c "
import os, base64, json
p = os.environ['J'].split('.')
c = json.loads(base64.urlsafe_b64decode(p[1] + '=' * (-len(p[1]) % 4)))
print(os.environ['COMPTE'].ljust(15), ':', c['realm_access']['roles'])
"
done
```

<p class="res">Résultat</p>

```text
awa             : ['ADHERENT']
bibliothecaire  : ['BIBLIOTHECAIRE']
```

```bash
curl -s -X POST "$KEYCLOAK/protocol/openid-connect/token" \
     -d grant_type=password -d client_id=bibliotheque-api \
     -d username=awa -d password=faux -d scope=openid
echo
```

<p class="res">Résultat</p>

```text
{"error":"invalid_grant","error_description":"Invalid user credentials"}
```

Le fournisseur refuse avant l'API : `invalid_grant`, 401. Aucun jeton n'est émis, l'API n'est même pas appelée.

## Renouveler

```bash
R=$(curl -s -X POST "$KEYCLOAK/protocol/openid-connect/token" \
     -d grant_type=password -d client_id=bibliotheque-api \
     -d username=awa -d password=awa -d scope=openid)
echo "$R" | python -c "
import sys, json
d = json.load(sys.stdin)
print('jeton obtenu    :', d['token_type'], '- valable', d['expires_in'], 's')
print('refresh token   :', 'oui' if 'refresh_token' in d else 'non')
"
RT=$(echo "$R" | python -c "import sys,json; print(json.load(sys.stdin)['refresh_token'])")
curl -s -X POST "$KEYCLOAK/protocol/openid-connect/token" \
     -d grant_type=refresh_token -d client_id=bibliotheque-api -d refresh_token="$RT" \
| python -c "
import sys, json
d = json.load(sys.stdin)
print('jeton renouvele :', d['token_type'], '- valable', d['expires_in'], 's')
"
```

<p class="res">Résultat</p>

```text
jeton obtenu    : Bearer - valable 300 s
refresh token   : oui
jeton renouvele : Bearer - valable 300 s
```

Le jeton d'accès vit cinq minutes ; le *refresh token* permet d'en obtenir un nouveau sans redonner le mot de passe. Il vit plus longtemps et doit être protégé comme un secret.

<div class="box piege" markdown="1">
Piège : confondre authentification du client et de l'utilisateur

Un client *confidentiel* (avec secret) s'authentifie lui-même ; un client *public* (sans secret) ne peut pas. Le flux mot de passe mélange les deux : il prouve l'utilisateur, pas le client. En production : code d'autorisation + PKCE pour les utilisateurs, client credentials pour les services.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — la console

1. Connectez-vous à `http://localhost:8180` (admin/admin).
2. Realm `bibliotheque` : onglet *Users*, créez `moussa`, mot de passe `moussa`, rôle `ADHERENT`.
3. Onglet *Clients* → `bibliotheque-api` : repérez les flux activés.
4. Demandez un jeton pour `moussa` et décodez ses rôles.
5. Ajoutez `BIBLIOTHECAIRE` à `moussa`, redemandez un jeton : le rôle est là.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que renvoie le point `token` si l'on omet `client_id` ?
2. ★★ Pourquoi un client public ne peut-il pas utiliser `client_credentials` ?
3. ★★★ Décrivez le trajet complet d'un navigateur qui se connecte avec le flux code + PKCE, du clic au jeton.
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★★ — un client pour un futur front

Ajoutez au realm un client public `bibliotheque-web` avec le flux code + PKCE, une URI de redirection `http://localhost:4200/callback` et les portées `openid profile email`. Vérifiez la découverte et les URI autorisées dans la console.
</div>

<div class="box retenir" markdown="1">
À retenir

- OpenID connect = découverte + jetons signés + flux standard.
- Le flux mot de passe est un outil d'atelier, pas de production.
- Le refresh token prolonge la session ; il se protège comme un mot de passe.
- Keycloak se pilote par la console, l'API d'administration ou l'import de realm.
</div>

# Les droits sur les données : l'appartenance {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- relier un compte Keycloak à un membre de la bibliothèque ;
- écrire une règle `@PreAuthorize` sur un identifiant ;
- faire vivre l'appartenance dans le service, pas seulement dans le contrôleur.
</div>

<div class="box clair" markdown="1">
En clair

Un rôle dit *ce que* l'on peut faire ; l'appartenance dit *sur quoi*. Un adhérent peut rendre un livre — mais seulement le sien. Le claim `preferred_username` du jeton identifie le compte ; une colonne `identifiant` sur `Membre` fait le lien. Sans elle, l'API ne saurait pas qu'Awa est le membre n° 1.
</div>

## Le lien compte-membre

```java
// Le compte Keycloak (claim « preferred_username ») auquel ce membre est rattaché.
@Column(nullable = false, unique = true)
private String identifiant;
```

```sql
INSERT INTO membre (nom, email, identifiant) VALUES ('Awa Koné', 'awa@exemple.fr', 'awa');
INSERT INTO membre (nom, email, identifiant) VALUES ('Koffi Yao', 'koffi@exemple.fr', 'koffi');
```

## L'utilisateur courant

Une petite classe lit le jeton du contexte de sécurité et rend le membre :

```java
package fr.exemple.bibliotheque.securite;

import fr.exemple.bibliotheque.membre.Membre;
import fr.exemple.bibliotheque.membre.MembreRepository;
import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Le pont entre le jeton et nos données : le claim « preferred_username » du JWT
 * est l'identifiant du membre. Les règles SpEL et le service s'appuient sur cette classe.
 */
@Component
public class UtilisateurCourant {

    private final MembreRepository membres;

    UtilisateurCourant(MembreRepository membres) {
        this.membres = membres;
    }

    public boolean estBibliothecaire() {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        return authentification != null && authentification.getAuthorities().stream()
                .anyMatch(a -> "ROLE_BIBLIOTHECAIRE".equals(a.getAuthority()));
    }

    public Optional<Membre> membre() {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        if (authentification instanceof JwtAuthenticationToken jeton) {
            String identifiant = jeton.getToken().getClaimAsString("preferred_username");
            if (identifiant != null) {
                return membres.findByIdentifiant(identifiant);
            }
        }
        return Optional.empty();
    }

    public Long idMembre() {
        return membre().map(Membre::getId)
                .orElseThrow(() -> new AccessDeniedException("aucun membre associé à ce compte"));
    }
}
```

Elle sert aux expressions SpEL (`@utilisateurCourant.idMembre()`) et au service. Un bibliothécaire n'a pas forcément de ligne `Membre` : les expressions le court-circuitent grâce à `hasRole(...) or ...`.

## La règle de méthode

```java
@PostMapping
@PreAuthorize("hasRole('BIBLIOTHECAIRE') or #demande.idMembre == @utilisateurCourant.idMembre()")
@ResponseStatus(HttpStatus.CREATED)
public EmpruntDto emprunter(@Valid @RequestBody DemandeEmprunt demande) {
    return EmpruntDto.depuis(service.emprunter(demande.isbn(), demande.idMembre()));
}
```

`#demande.idMembre` est lu dans le corps de la requête : l'adhérent ne peut demander que pour lui-même. Mais un adhérent pourrait appeler le service autrement (un futur contrôleur, un batch) : la règle doit aussi vivre dans le service.

## La règle de service

```java
/** La règle d'appartenance vit ici, dans le service : un contrôleur ne suffit pas. */
private void verifierProprietaire(Long idMembre) {
    if (!utilisateur.estBibliothecaire() && !utilisateur.idMembre().equals(idMembre)) {
        throw new AccessDeniedException("seul le membre concerné ou un bibliothécaire peut agir");
    }
}
```

`verifierProprietaire` est appelée par `emprunter` et par `rendre`, sur les données réellement chargées. C'est l'étage qui ne se contourne pas : toute voie d'entrée passe par là.

## En pratique

```bash
curl -s -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/penalites/1 | python -m json.tool
```

<p class="res">Résultat</p>

```text
{
    "idMembre": 1,
    "montant": 0
}
```

```bash
curl -s -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/penalites/2 | python -m json.tool
```

<p class="res">Résultat</p>

```text
{
    "detail": "vos droits ne permettent pas cette operation",
    "instance": "/emprunts/penalites/2",
    "status": 403,
    "title": "acces refuse"
}
```

```bash
curl -s -X POST -H "Authorization: Bearer $(jeton awa)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070408504", "idMembre": 2}' localhost:8090/emprunts | python -m json.tool
```

<p class="res">Résultat</p>

```text
{
    "detail": "vos droits ne permettent pas cette operation",
    "instance": "/emprunts",
    "status": 403,
    "title": "acces refuse"
}
```

```bash
curl -s -o /dev/null -w "Awa rend le pret de Koffi : %{http_code}\n" -X POST \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/1/retour
curl -s -X POST -H "Authorization: Bearer $(jeton koffi)" localhost:8090/emprunts/1/retour | python -m json.tool
```

<p class="res">Résultat</p>

```text
Awa rend le pret de Koffi : 403
{
    "id": 1,
    "isbn": "9782253004226",
    "titre": "Germinal",
    "idMembre": 2,
    "debut": "2026-11-02",
    "finPrevue": "2026-11-23",
    "retour": "2026-12-01"
}
```

```bash
curl -s -o /dev/null -w "en-retard, jeton adherent        : %{http_code}\n" \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/en-retard
echo "en-retard, jeton bibliothécaire :"
curl -s -H "Authorization: Bearer $(jeton bibliothecaire)" localhost:8090/emprunts/en-retard
echo
```

<p class="res">Résultat</p>

```text
en-retard, jeton adherent        : 403
en-retard, jeton bibliothécaire :
[ ]
```

Awa voit ses pénalités (un montant de 0) mais pas celles de Koffi (403). Elle ne peut pas emprunter pour lui (403), ni rendre son prêt (403) ; Koffi, lui, le rend (200). La liste des retards est réservée aux bibliothécaires (403, puis 200).

<div class="box piege" markdown="1">
Piège : l'identifiant qui vient du client

Ne faites jamais confiance à un `idMembre` envoyé dans le corps pour décider *qui* agit. L'identité vient du jeton, jamais de la requête. Le corps peut dire « pour qui » (un bibliothécaire inscrit un prêt), jamais « qui ». C'est la faille classique dite IDOR (*insecure direct object reference*), en tête du classement OWASP.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — la fuite par le 404

1. Demandez les pénalités d'un membre inexistant (n° 999) avec un jeton adhérent : que renvoie l'API ?
2. Faites de même avec un bibliothécaire.
3. Décidez : masquer l'existence (404) ou refuser (403) ? Écrivez la règle et justifiez-la.
4. Appliquez-la à `GET /emprunts/{id}` si vous ajoutez ce point.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi `UtilisateurCourant.idMembre()` lève-t-il un refus plutôt que de rendre `null` ?
2. ★★ Ajoutez `GET /emprunts/mes-emprunts`, qui rend les emprunts du porteur du jeton, sans paramètre.
3. ★★★ Un bibliothécaire peut rendre n'importe quel prêt. Faut-il tracer ces gestes ? Proposez un journal et son contenu.
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★★ — le prêt pour autrui

Un bibliothécaire inscrit un prêt pour un adhérent (déjà possible), mais l'adhérent doit pouvoir *annuler* sa demande dans l'heure. Ajoutez l'annulation, l'autorisation (propriétaire ou bibliothécaire) et le test.
</div>

<div class="box retenir" markdown="1">
À retenir

- Le jeton dit qui agit ; la base dit à qui appartient la donnée.
- `preferred_username` + colonne `identifiant` font le pont.
- L'appartenance se vérifie sur les données chargées, dans le service.
- L'identité ne vient jamais du corps de la requête.
</div>

# OWASP : injection, configuration, en-têtes {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- appliquer le Top 10 OWASP à notre API ;
- comprendre pourquoi JPA paramètre les requêtes ;
- vérifier les en-têtes et la surface Actuator.
</div>

<div class="box clair" markdown="1">
En clair

Le **Top 10 OWASP** classe les erreurs de sécurité les plus fréquentes. Notre API en tangue trois directement : le contrôle d'accès (A01, chapitres 3 et 5), les erreurs de configuration (A05), et l'injection (A03). Le reste (composants, identification, intégrité) se traite par la mise à jour et les tests.
</div>

## A03 : l'injection

Le contrôleur cherche par titre avec une méthode dérivée : `findByTitreContainingIgnoreCase`. Spring Data la traduit en JPQL **paramétrée** ; le morceau cherché ne devient jamais du code SQL.

```bash
echo "titre contenant « mis » :"
curl -s -H "Authorization: Bearer $(jeton awa)" "localhost:8090/livres?titre=mis" | python -c "
import sys, json
for livre in json.load(sys.stdin):
    print(' -', livre['titre'])
"
echo "titre « ' OR '1'='1 » :"
curl -s -H "Authorization: Bearer $(jeton awa)" "localhost:8090/livres?titre=%27%20OR%20%271%27%3D%271"
echo
```

<p class="res">Résultat</p>

```text
titre contenant « mis » :
 - Les Misérables
titre « ' OR '1'='1 » :
[ ]
```

La recherche légitime trouve *Les Misérables* ; la charge `' OR '1'='1` ne rend rien : elle est comparée comme du texte, pas exécutée. Le piège serait d'écrire soi-même `"where titre like '%" + morceau + "%'"`.

## A05 : la configuration

L'Actuator expose santé, informations, métriques et arrêt. La santé reste ouverte (sondes) ; le reste exige le rôle bibliothécaire. En production, `application-prod.properties` réduit encore la surface et ferme l'arrêt.

Les en-têtes par défaut de Spring Security complètent la défense :

```bash
curl -s -i -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres | head -n 9
```

<p class="res">Résultat</p>

```text
HTTP/1.1 200 
X-Content-Type-Options: nosniff
X-XSS-Protection: 0
Cache-Control: no-cache, no-store, max-age=0, must-revalidate
Pragma: no-cache
Expires: 0
X-Frame-Options: DENY
Content-Type: application/json
Content-Length: 811
```

`X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Cache-Control: no-store` : le navigateur ne devine pas le type, n'affiche pas l'API dans une iframe, ne garde pas la réponse en cache.

## A09 : journaliser

Une tentative refusée est une information. Spring Security journalise au niveau `DEBUG` ; en production, activez `logging.level.org.springframework.security=INFO` pour les connexions et les refus, sans jamais écrire le jeton en clair.

<div class="box piege" markdown="1">
Piège : « JPA, donc pas d'injection »

JPA protège les requêtes *paramétrées*. Il ne protège pas :
- le JPQL construit par concaténation ;
- le SQL natif (`@Query(nativeQuery = true)`) concaténé ;
- les tris et colonnes passés en paramètre (`Sort.by(nomDeColonne)` avec une valeur du client).

Validez les noms de colonnes contre une liste blanche, jamais contre la requête.
</div>

<div class="box tp" markdown="1">
TP guidé 6 — la chasse aux en-têtes

1. Appelez l'API avec et sans jeton ; comparez les en-têtes.
2. Ouvrez `http://localhost:8090/actuator` avec et sans jeton bibliothécaire.
3. Essayez `?titre=...%25` et `?titre=_` : que renvoie la recherche ?
4. Ajoutez une contrainte de longueur sur `titre` et vérifiez le 400.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi `Cache-Control: no-store` est-il important pour une API qui rend des pénalités ?
2. ★★ Écrivez une requête JPQL paramétrée qui cherche par auteur et année, et montrez l'équivalent dangereux.
3. ★★★ Où placer le contrôle d'audience pour éviter qu'un jeton émis pour un autre client soit accepté ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — l'audit des dépendances

Ajoutez `mvn dependency:tree` à votre routine et repérez les bibliothèques obsolètes. Notez dans un fichier `SECURITE.md` les versions, la date de vérification et la personne responsable.
</div>

<div class="box retenir" markdown="1">
À retenir

- Le contrôle d'accès reste la première faille : rôles et appartenance, à tous les étages.
- JPA paramètre, mais seulement ce qu'on lui donne à paramétrer.
- La configuration par défaut est bonne ; la réduire encore en production.
- Journaliser les refus, jamais les secrets.
</div>

# Secrets et configuration {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- sortir les secrets du dépôt ;
- vérifier ce que Git voit ;
- séparer les réglages d'atelier et de production.
</div>

<div class="box clair" markdown="1">
En clair

Un **secret** est une valeur qui donne un pouvoir : mot de passe, clé, jeton d'administration. Il ne vit ni dans le code, ni dans `application.properties` versionné, ni dans l'historique Git — une fois poussé, il est compromis, même supprimé ensuite. On le passe par l'environnement, un fichier ignoré, ou un coffre.
</div>

## Le fichier ignoré

Le fichier `.env.example` montre les variables attendues ; `.env` contient les vraies valeurs et n'est jamais versionné.

```bash
cp -n .env.example .env
docker compose config | grep -E "KC_BOOTSTRAP_ADMIN_(USERNAME|PASSWORD)" | sed 's/^ *//'
```

<p class="res">Résultat</p>

```text
KC_BOOTSTRAP_ADMIN_PASSWORD: admin
KC_BOOTSTRAP_ADMIN_USERNAME: admin
```

Compose lit `.env` et substitue `${KEYCLOAK_ADMIN:-admin}` : en atelier, les valeurs par défaut ; ailleurs, celles du fichier.

## Ce que Git voit

```bash
git check-ignore -v .env
echo "fichiers .env vus par Git : $(git status --porcelain -- .env | wc -l)"
```

<p class="res">Résultat</p>

```text
livres/code/bibliotheque-securite/.gitignore:39:.env	.env
fichiers .env vus par Git : 0
```

## La configuration de production

```bash
grep -n "issuer-uri" src/main/resources/application*.properties
```

<p class="res">Résultat</p>

```text
src/main/resources/application-prod.properties:7:spring.security.oauth2.resourceserver.jwt.issuer-uri=${BIBLIOTHEQUE_ISSUER}
src/main/resources/application.properties:27:spring.security.oauth2.resourceserver.jwt.issuer-uri=${BIBLIOTHEQUE_ISSUER:http://localhost:8180/realms/bibliotheque}
```

`application.properties` vise l'atelier ; `application-prod.properties` exige `BIBLIOTHEQUE_ISSUER` et ne fournit aucune valeur par défaut. L'application refuse de démarrer sans elle : un défaut silencieux serait pire qu'une panne.

## Nettoyer

```bash
rm -f .env
echo ".env supprimé ; lignes vues par git status : $(git status --porcelain -- .env | wc -l)"
```

<p class="res">Résultat</p>

```text
.env supprimé ; lignes vues par git status : 0
```

<div class="box piege" markdown="1">
Piège : les mots de passe du realm

`realm-bibliotheque.json` contient `awa`, `koffi`, `bibliothecaire` : ce sont des comptes de démonstration, publics et documentés. Ne recopiez jamais ce fichier pour un vrai realm : créez les comptes par l'API d'administration, avec des mots de passe fournis par l'utilisateur, et révoquez ce qui a fuité. Un secret poussé se change, il ne se supprime pas.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — l'empreinte

1. Cherchez dans l'historique Git un mot de passe de démonstration : `git log -S "bibliotheque" -- compose.yaml`.
2. Vérifiez que `.env` est ignoré, puis supprimez-le.
3. Démarrez l'application avec `BIBLIOTHEQUE_ISSUER=http://localhost:8180/realms/bibliotheque` en variable d'environnement : elle démarre sans rien changer au fichier.
4. Lancez avec `SPRING_PROFILES_ACTIVE=prod` : que manque-t-il ? Lisez le message d'erreur.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi un secret dans un fichier supprimé reste-t-il compromis ?
2. ★★ Proposez trois façons de fournir `BIBLIOTHEQUE_ISSUER` en production, et leurs compromis.
3. ★★★ Écrivez un contrôle de démarrage qui refuse l'application si `BIBLIOTHEQUE_ISSUER` contient `localhost`.
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★ — le coffre du poste

Ajoutez un script `dev.sh` qui charge `.env` s'il existe, sinon échoue avec un message clair. Vérifiez qu'aucun secret n'apparaît dans `git status` ni dans les journaux.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un secret ne se versionne pas ; poussé, il se change.
- `.env` ignoré pour l'atelier ; variables d'environnement pour la production.
- Pas de valeur par défaut pour un réglage critique en production.
- Les données de démonstration sont publiques par construction ; ne les confondez pas avec des secrets.
</div>

# Tester la sécurité {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- simuler un JWT avec `spring-security-test` ;
- tester 401, 403 et l'appartenance ;
- monter un vrai Keycloak avec Testcontainers.
</div>

<div class="box clair" markdown="1">
En clair

Deux niveaux de test. **Rapide** : un jeton simulé, injecté dans la requête MockMvc ; la chaîne de filtres et les `@PreAuthorize` sont exercés, le fournisseur est court-circuité. **Complet** : un Keycloak dans un conteneur délivre un vrai jeton signé, et l'API le valide contre son JWKS. Le premier tourne en secondes, le second en minutes — les deux sont nécessaires.
</div>

## Le jeton simulé

```java
static RequestPostProcessor adherent(String identifiant) {
    return jwt().authorities(new SimpleGrantedAuthority("ROLE_ADHERENT"))
            .jwt(jeton -> jeton.subject(identifiant).claim("preferred_username", identifiant));
}

static RequestPostProcessor bibliothecaire() {
    return jwt().authorities(new SimpleGrantedAuthority("ROLE_BIBLIOTHECAIRE"))
            .jwt(jeton -> jeton.subject("bibliothecaire").claim("preferred_username", "bibliothecaire"));
}
```

Chaque test porte le compte qu'il veut ; le décodage JWT n'est pas exercé. Pour que Spring ne cherche pas le vrai Keycloak, `SecuriteTestConfiguration` fournit un décodeur inutilisé.

## Les scénarios

```bash
./mvnw -B test -Dtest=SecuriteApiTest 2>&1 | grep -E "Tests run:|BUILD"
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 27.50 s -- in fr.exemple.bibliotheque.SecuriteApiTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

```bash
./mvnw -B test -Dtest=LivreControllerTest 2>&1 | grep -E "Tests run:|BUILD"
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 5.939 s -- in fr.exemple.bibliotheque.livre.LivreControllerTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Le vrai Keycloak

```java
static final GenericContainer<?> KEYCLOAK =
        new GenericContainer<>(DockerImageName.parse("quay.io/keycloak/keycloak:26.4.0"))
                .withExposedPorts(8080)
                .withCommand("start-dev", "--import-realm")
                .withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", "admin")
                .withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", "admin")
                .withCopyFileToContainer(
                        MountableFile.forClasspathResource("keycloak/realm-bibliotheque.json"),
                        "/opt/keycloak/data/import/realm-bibliotheque.json")
                .waitingFor(Wait.forHttp("/realms/bibliotheque/.well-known/openid-configuration")
                        .forPort(8080)
                        .withStartupTimeout(Duration.ofMinutes(3)));

static {
    KEYCLOAK.start();
}

@AfterAll
static void arreter() {
    KEYCLOAK.stop();
}
```

Le test démarre Keycloak, importe le realm, échange un mot de passe contre un jeton, et appelle l'API avec ce jeton. L'`issuer-uri` pointe vers le port aléatoire du conteneur.

```bash
./mvnw -B test -Dtest=KeycloakTest 2>&1 | grep -E "Tests run:|BUILD"
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 48.10 s -- in fr.exemple.bibliotheque.KeycloakTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Toute la suite

```bash
./mvnw -B test 2>&1 | grep -E "Tests run: [0-9]+, Failures|BUILD" | tail -n 2
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

<div class="box piege" markdown="1">
Piège : le test qui ne teste rien

Un test à jeton simulé ne vérifie ni la signature, ni l'émetteur, ni le JWKS : il pourrait passer alors que la configuration Keycloak est fausse. Gardez toujours un test de bout en bout, même lent, et désactivez Docker Compose dans les tests (`spring.docker.compose.enabled=false`) pour qu'ils utilisent uniquement Testcontainers.
</div>

<div class="box tp" markdown="1">
TP guidé 8 — casser un test

1. Retirez `@PreAuthorize` de `LivreController.supprimer` ; lancez `SecuriteApiTest` : quel test échoue ?
2. Remplacez `ROLE_BIBLIOTHECAIRE` par `ROLE_BIBLIOTHECAIRE_CHEF` dans le convertisseur : que se passe-t-il ?
3. Changez l'`issuer-uri` du test Keycloak : le test échoue-t-il au démarrage ou à l'appel ?
4. Rétablissez, puis ajoutez un test pour `PUT /livres/{isbn}`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi `@Transactional` est-il utile dans ces tests d'API ?
2. ★★ Écrivez un test qui prouve que le jeton d'un adhérent ne peut pas lister les retards.
3. ★★★ Le test Keycloak prend une minute. Comment le garder sans ralentir chaque build ? (Indice : catégories ou profils Maven.)
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — le test de non-régression des droits

Générez un test paramétré à partir du tableau des droits du mini-projet 1 : points d'accès × comptes, codes attendus. Toute nouvelle règle doit ajouter sa ligne, sinon le test le signale.
</div>

<div class="box retenir" markdown="1">
À retenir

- `jwt()` simule un jeton pour tester la chaîne et les annotations, vite.
- Testcontainers Keycloak valide la configuration réelle, lentement.
- Un test de sécurité qui n'échoue jamais n'a probablement jamais été vu échouer.
- Désactivez Compose dans les tests pour ne dépendre que des conteneurs de test.
</div>

# Synthèse : l'API complète protégée {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- rejouer un scénario complet, du bibliothécaire à l'adhérent ;
- vérifier chaque refus ;
- constater que le code métier n'a presque pas changé.
</div>

<div class="box clair" markdown="1">
En clair

La sécurité ajoute trois choses au tome 10 : une porte (le jeton), des rôles (qui entre), et des règles d'appartenance (sur quoi). Le catalogue, les emprunts, les pénalités et les erreurs n'ont pas bougé. C'est le signe d'une couche bien posée : elle se retire sans casser le métier — et elle se teste séparément.
</div>

## Le scénario

```bash
echo "1. le bibliothécaire crée La Peste :"
curl -s -o /dev/null -w "   HTTP %{http_code}\n" -X POST \
     -H "Authorization: Bearer $(jeton bibliothecaire)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "genre": "roman", "annee": 1947}' \
     localhost:8090/livres
echo "2. Awa l'emprunte pour elle-même :"
curl -s -X POST -H "Authorization: Bearer $(jeton awa)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "idMembre": 1}' localhost:8090/emprunts | python -m json.tool
echo "3. Awa rend le livre :"
curl -s -o /dev/null -w "   HTTP %{http_code}\n" -X POST \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/2/retour
```

<p class="res">Résultat</p>

```text
1. le bibliothécaire crée La Peste :
   HTTP 201
2. Awa l'emprunte pour elle-même :
{
    "id": 2,
    "isbn": "9782070368228",
    "titre": "La Peste",
    "idMembre": 1,
    "debut": "2026-12-01",
    "finPrevue": "2026-12-22",
    "retour": null
}
3. Awa rend le livre :
   HTTP 200
```

Un bibliothécaire crée un livre ; Awa l'emprunte pour elle-même ; elle le rend. Chaque geste est passé par une règle différente : rôle pour la création, appartenance pour l'emprunt, appartenance encore pour le retour.

## Les refus

```bash
echo "sans jeton                     : $(curl -s -o /dev/null -w '%{http_code}' localhost:8090/livres)"
echo "Awa supprime un livre          : $(curl -s -o /dev/null -w '%{http_code}' -X DELETE -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres/9782070360024)"
echo "Awa lit les pénalités de Koffi : $(curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/penalites/2)"
echo "Koffi liste les retards        : $(curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $(jeton koffi)" localhost:8090/emprunts/en-retard)"
```

<p class="res">Résultat</p>

```text
sans jeton                     : 401
Awa supprime un livre          : 403
Awa lit les pénalités de Koffi : 403
Koffi liste les retards        : 403
```

Quatre refus, deux causes : anonyme (401) et droits insuffisants (403). Les adhérents ne touchent ni au catalogue, ni aux données des autres, ni aux listes réservées aux bibliothécaires.

## Le paquet

```bash
./mvnw -B -q -DskipTests package
ls -lh target/*.jar | awk '{print $5, $9}'
```

<p class="res">Résultat</p>

```text
66M target/bibliotheque-securite-0.0.1-SNAPSHOT.jar
```

L'application se construit en un JAR exécutable ; la sécurité voyage avec le code, la configuration vient de l'environnement.

## Ce que nous n'avons pas fait

| Sujet | Où le traiter |
|---|---|
| Flux code + PKCE pour un navigateur | chapitre 4, mini-projet 4 |
| Révocation et déconnexion (end_session) | documentation OpenID connect |
| Audience et portées fines | chapitres 2 et 6, exercices |
| Rotation des clés et des secrets | chapitre 7, production |
| Observabilité des refus (métriques) | tome 11 et tome 13 |

<div class="box exo" markdown="1">
Exercices

1. ★ Rejouez le scénario avec `koffi` : que peut-il faire, que ne peut-il pas faire ?
2. ★★ Ajoutez un rôle `LECTEUR` qui ne peut que consulter le catalogue, et vérifiez-le de bout en bout.
3. ★★★ Écrivez le tableau des droits complet de l'API (points d'accès × rôles) et faites-en un test paramétré.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une couche de sécurité se juge à ce qu'elle ne casse pas : le métier reste intact.
- Chaque refus a une cause et un code : 401 pour l'identité, 403 pour le droit.
- L'API protégée se distribue comme avant : un JAR, une configuration externe.
- La suite naturelle : un front qui se connecte en code + PKCE, et l'observabilité des accès.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

## Chapitre 0

**Exercice 1** — `awa` n'a que `ADHERENT` ; `bibliothecaire` n'a que `BIBLIOTHECAIRE`. Les rôles sont dans `realm_access.roles`.

**Exercice 2** — Le fournisseur refuse : `401` avec `{"error": "invalid_grant"}`. Aucun jeton n'est émis.

**Exercice 3** — Un client public n'a pas de secret : rien à protéger côté application, mais rien à prouver non plus. Il s'appuie sur PKCE et sur la redirection déclarée. Le flux mot de passe, lui, prouve l'utilisateur.

**Mini-projet 0** — (non exécuté) Décoder `exp` et le comparer à l'heure courante :

```python
import base64, json, time
corps = jeton.split(".")[1]
claims = json.loads(base64.urlsafe_b64decode(corps + "=" * (-len(corps) % 4)))
print(claims["preferred_username"], claims["realm_access"]["roles"], claims["exp"] - int(time.time()))
```

## Chapitre 1

**Exercice 1** — Pas de cookie de session, donc pas de requête forgée depuis un autre site avec les droits de l'utilisateur.

**Exercice 2** — Le fourre-tout gagne : toute requête tombe dedans, et les règles suivantes ne sont jamais atteintes.

**Exercice 3** — (non exécuté)

```java
.requestMatchers(HttpMethod.GET, "/livres", "/livres/*").permitAll()
// compromis : le catalogue devient public, y compris ses prix ou ses stocks si on en ajoute
```

## Chapitre 2

**Exercice 1** — `iat`, `exp`, `jti` changent à chaque émission ; `sub`, `preferred_username`, les rôles restent stables.

**Exercice 2** — Le JWKS est public : la clé publique suffit pour vérifier. Le secret client ne sert qu'au client, pas à la ressource.

**Exercice 3** — (non exécuté) Ajouter un `Validator` ou un `OAuth2TokenValidator` dans un `JwtDecoder` personnalisé, qui vérifie `aud` contre le client attendu.

## Chapitre 3

**Exercice 1** — Les lectures doivent rester accessibles aux adhérents ; une annotation de classe fermerait tout.

**Exercice 2** — (non exécuté) `@PreAuthorize("hasRole('BIBLIOTHECAIRE') and principal.getClaimAsString('email_verified') == 'true'")`.

**Exercice 3** — `@PreAuthorize("hasRole('BIBLIOTHECAIRE') or #id == @utilisateurCourant.idMembre()")`, doublée dans le service par `verifierProprietaire`.

## Chapitre 4

**Exercice 1** — `400` : paramètre `client_id` manquant. Le fournisseur refuse avant toute authentification.

**Exercice 2** — `client_credentials` prouve le client, pas un utilisateur ; il exige un secret, que le client public n'a pas.

**Exercice 3** — (non exécuté) Le navigateur appelle `authorization_endpoint` avec `client_id`, `redirect_uri`, `scope`, `code_challenge` ; l'utilisateur s'authentifie ; Keycloak redirige avec un code ; le client échange code + `code_verifier` contre des jetons au `token_endpoint`.

## Chapitre 5

**Exercice 1** — Un refus explicite empêche un `NullPointerException` de devenir un 500, et documente la règle.

**Exercice 2** — (non exécuté)

```java
@GetMapping("/mes-emprunts")
public List<EmpruntDto> mesEmprunts() {
    return service.mesEmprunts().stream().map(EmpruntDto::depuis).toList();
}
```

avec, dans le service, `return emprunts.findByMembreId(utilisateur.idMembre());`.

**Exercice 3** — Journaliser (qui, quel prêt, quand, depuis où), sans le jeton ; conserver la trace hors de la base métier.

## Chapitre 6

**Exercice 1** — Une réponse contenant des pénalités ne doit pas rester dans le cache partagé d'un proxy.

**Exercice 2** — (non exécuté) Sûr : `@Query("select l from Livre l where l.auteur = :auteur and l.annee = :annee")`. Dangereux : `"select l from Livre l where l.auteur = '" + auteur + "'"`.

**Exercice 3** — Dans le `JwtDecoder`, via un `Validator` d'audience.

## Chapitre 7

**Exercice 1** — L'historique Git conserve l'ancien contenu ; quiconque a cloné peut le relire.

**Exercice 2** — Variable d'environnement de la plateforme, fichier monté par le coffre, ou configuration distante ; le compromis est la trace et la rotation.

**Exercice 3** — (non exécuté) Un `ApplicationRunner` qui lève une `IllegalStateException` si l'`issuer-uri` contient `localhost` et que le profil `prod` est actif.

## Chapitre 8

**Exercice 1** — Chaque test retrouve les données de départ ; les écritures d'un test ne polluent pas le suivant.

**Exercice 2** — (non exécuté) `assertThat(mvc.get().uri("/emprunts/en-retard").with(adherent("awa"))).hasStatus(FORBIDDEN);`

**Exercice 3** — Le déplacer dans une catégorie JUnit (`@Tag("integration")`) et l'exclure du profil de build rapide, ou le lancer en profil `mvn -Pintegration`.

## Chapitre 9

**Exercices** — `koffi` consulte, emprunte pour lui, rend ses prêts ; il ne crée ni ne supprime de livre, ne lit pas les retards, ne voit pas les pénalités d'Awa. Le rôle `LECTEUR` (non exécuté) se contente de `GET /livres` et `GET /livres/{isbn}`.

# Aide-mémoire : jetons, annotations, propriétés {.annexe .b}

## Codes et en-têtes

| Code | Sens | En-tête typique |
|---|---|---|
| 200 | autorisé, la réponse suit | — |
| 201 | autorisé, ressource créée | `Location` |
| 204 | autorisé, rien à renvoyer | — |
| 401 | jeton absent ou invalide | `WWW-Authenticate: Bearer` |
| 403 | jeton valide, droit insuffisant | problème `application/problem+json` |
| 404 | ressource absente (ou cachée) | — |

## Annotations

| Annotation | Rôle |
|---|---|
| `@EnableMethodSecurity` | active `@PreAuthorize` |
| `@PreAuthorize("hasRole('X')")` | exige l'autorité `ROLE_X` |
| `@PreAuthorize("hasRole('X') or #id == @utilisateurCourant.idMembre()")` | règle d'appartenance |
| `@WithMockUser(roles = "X")` | identité simulée dans un test |
| `jwt().authorities(...)` | jeton simulé pour MockMvc |

## Claims du jeton

| Claim | Contenu |
|---|---|
| `iss` | émetteur (realm) |
| `sub` | identifiant technique du compte |
| `preferred_username` | nom du compte (notre lien avec `Membre.identifiant`) |
| `realm_access.roles` | rôles du realm |
| `scope` | portées accordées |
| `exp`, `iat` | expiration, émission |

## Points Keycloak

| Point | Adresse |
|---|---|
| Découverte | `/realms/bibliotheque/.well-known/openid-configuration` |
| Jetons | `/realms/bibliotheque/protocol/openid-connect/token` |
| Clés | `/realms/bibliotheque/protocol/openid-connect/certs` |
| Console | `http://localhost:8180` |

## Propriétés

| Propriété | Rôle |
|---|---|
| `spring.security.oauth2.resourceserver.jwt.issuer-uri` | émetteur attendu ; Spring en déduit le JWKS |
| `spring.docker.compose.enabled` | `false` dans les tests (Testcontainers) |
| `management.endpoint.shutdown.access` | `unrestricted` en atelier, `none` en production |

# Sources {.annexe .c}

| Chapitres | Ouvrage |
|---|---|
| 0, 7 | *The Docker Workshop*, Vincent Sesto et al. (conteneurs, images, compose) |
| 1, 3, 5, 8 | *The Java Workshop*, David Cuartielles et al. (Java, HTTP, tests) |

Ces ouvrages ont servi de plan et de référence. Les textes, exemples et jeux de données de ce tome sont originaux ; aucun extrait n'en est reproduit. Les documents officiels de Spring Security, de Keycloak et de l'OpenID Foundation complètent la lecture.
