% Interfaces web avec PrimeFaces
<style>
/* propre au tome PrimeFaces : captures d'écran et sorties */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
figure { margin: 3mm 0 4mm; break-inside: avoid; }
img.capture { display: block; width: 100%; border: 1px solid #c9d1da; border-radius: 3px; }
figcaption { margin-top: 1.5mm; font-size: 8.5pt; color: #6b7280; text-align: center; font-style: italic; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Interfaces web<br>avec PrimeFaces</div>
  <div class="s">Facelets et beans, tableaux, formulaires et validation,<br>AJAX, dialogues, tableau de bord et tests d'interface</div>
  <div class="rule"></div>
  <div class="m">Jakarta Faces 4 (MyFaces) · PrimeFaces 14 · Quarkus 3.15 · Oracle Database 21c XE · Playwright<br>Projet fil rouge : les écrans de la bibliothèque, sur la base des tomes <em>SQL et Oracle</em> et <em>JPA approfondi</em></div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le septième de la série. Jusqu'ici, la bibliothèque n'avait pas de visage : des tables (tome 4), des entités (tome 5), une API (tome 2). On lui donne maintenant des **écrans** : un catalogue, une fiche par livre, un formulaire, un guichet d'emprunt, un tableau des retards. On les construit avec **Jakarta Faces**, la norme Java des interfaces web côté serveur, et **PrimeFaces**, sa bibliothèque de composants la plus utilisée. Les écrans lisent la **vraie base** des tomes 4 et 5 : les douze livres, les emprunts et les retards du 10 décembre 2026.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque écran a été affiché, pas dessiné

Toutes les captures d'écran de ce livre ont été prises par des **tests automatiques** : le programme Playwright pilote le navigateur Edge, remplit les formulaires, clique, vérifie le résultat, puis photographie la page. Chaque capture est donc l'écran réel, et chaque résultat annoncé dans le texte est vérifié par une assertion (chapitre 7). Les tests remettent la base dans l'état des tomes 4 et 5 avant chacun d'eux.
</div>

<div class="box clair" markdown="1">
Une exception de version : Quarkus 3.15

Les autres tomes utilisent Quarkus 3.27. Mais les versions de l'extension PrimeFaces pour Quarkus 3.27 et au-delà exigent **Java 21**, et la série est en Java 17. La dernière ligne compilée pour Java 17 (`quarkus-primefaces` 3.14) vise **Quarkus 3.15**, une version à support long elle aussi : c'est celle de ce tome. Ce que vous apprenez ici (Faces, PrimeFaces, JPA) ne dépend pas de cette différence.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Les bases</p>
<p><span class="n">0</span>L'atelier : Jakarta Faces et PrimeFaces dans Quarkus</p>
<p><span class="n">1</span>Facelets, gabarit et beans</p>
<p><span class="n">2</span>Le catalogue : un tableau PrimeFaces</p>
<p><span class="n">3</span>Formulaires, validation et conversion</p>
<p class="tp-part">Des écrans vivants</p>
<p><span class="n">4</span>AJAX : le guichet</p>
<p><span class="n">5</span>Dialogues : confirmer avant d'agir</p>
<p><span class="n">6</span>Le tableau des retards</p>
<p><span class="n">7</span>Tester l'interface avec Playwright</p>
<p><span class="n">8</span>Projet de synthèse : la bibliothèque à l'écran</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : Facelets, EL et composants PrimeFaces</p>
<p><span class="n">C</span>Sources</p>
</div>

</section>

# L'atelier : Jakarta Faces et PrimeFaces dans Quarkus {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre comment fonctionne une interface web « côté serveur » ;
- situer Jakarta Faces, MyFaces et PrimeFaces ;
- monter le projet `bibliotheque-faces` et le lancer.
</div>

<div class="box clair" markdown="1">
En clair

Avec Jakarta Faces, on écrit chaque écran comme un **document XHTML** (du HTML avec des balises en plus) relié à des **objets Java**, les *beans*. Le serveur fabrique la page HTML et l'envoie au navigateur ; quand l'utilisateur clique, la page renvoie le formulaire au serveur, qui appelle le bean, puis renvoie la page à jour, ou seulement un morceau (AJAX, chapitre 4). On écrit très peu de JavaScript : PrimeFaces le fournit avec ses composants.
</div>

## Les pièces du puzzle

| Pièce | Rôle |
|---|---|
| **Jakarta Faces** | la norme : pages XHTML (Facelets), beans, cycle de vie d'une requête |
| **MyFaces** | l'implémentation de la norme utilisée ici (Apache) |
| **PrimeFaces** | plus de cent composants prêts à l'emploi : tableaux, menus, dialogues, champs riches |
| **Quarkus** + `quarkus-primefaces` | le serveur, avec Faces, PrimeFaces, CDI, Hibernate et Oracle |

## Le projet

```xml
<!-- Jakarta Faces (MyFaces) et PrimeFaces, intégrés à Quarkus -->
<dependency>
    <groupId>io.quarkiverse.primefaces</groupId>
    <artifactId>quarkus-primefaces</artifactId>
    <version>${quarkus-primefaces.version}</version>
</dependency>
<dependency>
    <groupId>org.apache.myfaces.core.extensions.quarkus</groupId>
    <artifactId>myfaces-quarkus</artifactId>
    <version>${myfaces.version}</version>
</dependency>
<!-- Les entités du tome JPA, sur la base Oracle des tomes SQL et JPA -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-hibernate-orm</artifactId>
</dependency>
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-jdbc-oracle</artifactId>
</dependency>
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-hibernate-validator</artifactId>
</dependency>
```

`quarkus-primefaces` apporte PrimeFaces et l'extension MyFaces ; on remplace seulement la version de MyFaces livrée avec l'extension, une version candidate (`4.1.0-RC3`), par la version définitive `4.1.0`. Le reste est connu : Hibernate ORM et le pilote Oracle. Les entités sont **celles du tome JPA**, recopiées sans changement dans `src/main/java` : `Livre`, `Exemplaire`, `Membre`, `Emprunt`, `EmpruntEtat`, `ServiceEmprunt`…

```properties
# --- La base : celle des tomes SQL et JPA (conteneur biblio-oracle, port 1522) -----------
quarkus.datasource.db-kind=oracle
quarkus.datasource.jdbc.url=jdbc:oracle:thin:@//localhost:1522/XEPDB1
quarkus.datasource.username=biblio
quarkus.datasource.password=biblio
# Les tables existent déjà : Hibernate vérifie seulement qu'elles correspondent aux entités.
quarkus.hibernate-orm.database.generation=validate
# Pas de base démarrée automatiquement par Quarkus : on utilise celle du livre.
quarkus.devservices.enabled=false

# --- Jakarta Faces et PrimeFaces : leurs paramètres, sous leur nom d'origine -----------
# Development : messages d'erreur détaillés dans les pages (Production en vrai).
jakarta.faces.PROJECT_STAGE=Development
# Le thème de PrimeFaces.
primefaces.THEME=saga

# --- La date du jour de la bibliothèque, figée comme dans les tomes SQL et JPA ----------
bibliotheque.aujourdhui=2026-12-10

# --- Tests : un port fixe, pour que les captures d'écran montrent toujours la même adresse
quarkus.http.test-port=8089
```

L'application se branche sur le conteneur `biblio-oracle` des tomes 4 et 5, en mode `validate`. Les réglages de Faces et de PrimeFaces gardent leur nom d'origine (`jakarta.faces.PROJECT_STAGE`, `primefaces.THEME`) : l'extension les lit tels quels dans `application.properties`. La date du jour est figée au 10 décembre 2026, comme dans les tomes précédents.

Les pages XHTML se rangent dans `src/main/resources/META-INF/resources` : c'est là que Quarkus cherche les fichiers web.

<div class="box tp" markdown="1">
TP guidé 0 — Lancer l'application

1. Démarrez la base : `docker start biblio-oracle` (tome 4, chapitre 0).
2. Dans `code/bibliotheque-faces`, lancez le mode développement : `./mvnw quarkus:dev` (sous Git Bash : `env -u MSYS_NO_PATHCONV ./mvnw quarkus:dev`, voir le tome 6).
3. Ouvrez `http://localhost:8080/index.xhtml`. Modifiez un texte dans `index.xhtml`, enregistrez, rechargez la page : le changement est déjà là.
</div>

<div class="box piege" markdown="1">
Piège : une clé de configuration ignorée

Une propriété mal nommée ne provoque pas d'erreur : Quarkus écrit seulement `Unrecognized configuration key "…" was provided; it will be ignored` dans le journal, et le réglage ne s'applique pas. C'est arrivé en préparant ce livre, avec `quarkus.myfaces.theme`. Lisez le journal au démarrage.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre Jakarta Faces, MyFaces et PrimeFaces ?
2. ★ Dans quel dossier ranger une page XHTML pour que Quarkus la serve ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Changer de thème

PrimeFaces propose plusieurs thèmes (`saga`, `vela`, `arya`…). Changez `primefaces.THEME`, relancez, et comparez l'apparence de la page d'accueil.
</div>

<div class="box retenir" markdown="1">
À retenir

- Faces : des pages XHTML reliées à des beans Java ; le serveur fabrique le HTML.
- MyFaces implémente la norme ; PrimeFaces fournit les composants.
- Pages dans `src/main/resources/META-INF/resources` ; `./mvnw quarkus:dev` pour développer.
</div>

# Facelets, gabarit et beans {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un gabarit commun à toutes les pages ;
- relier une page à un bean avec les expressions `#{…}` ;
- comprendre les portées des beans ;
- connaître la limite d'EL 5 avec les records.
</div>

<div class="box clair" markdown="1">
En clair

Toutes les pages partagent le même en-tête et le même menu : on les écrit une fois, dans un **gabarit**, et chaque page ne remplit que ses zones. Pour afficher une donnée, la page écrit une **expression** `#{accueil.nombreDeLivres}` : Faces trouve le bean nommé `accueil`, appelle `getNombreDeLivres()`, et met le résultat dans le HTML.
</div>

## Le gabarit

```xml
<!DOCTYPE html>
<!-- Le gabarit commun : un en-tête avec le menu, puis le contenu de chaque page. -->
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:ui="jakarta.faces.facelets"
      xmlns:p="primefaces">
<ui:insert name="metadata"/>   <!-- paramètres de page (f:metadata), s'il y en a -->
<h:head>
    <title>Bibliothèque · <ui:insert name="titre"/></title>
    <style>
        body { margin: 0; font-family: "Segoe UI", Arial, sans-serif; background: #f4f6f8; }
        .contenu { max-width: 1000px; margin: 20px auto; padding: 0 16px; }
        h1 { color: #0f3a5f; font-size: 1.6rem; }
    </style>
</h:head>
<h:body>
    <h:form id="menu">
        <p:menubar>
            <p:menuitem value="Accueil" outcome="/index" icon="pi pi-home"/>
            <p:menuitem value="Catalogue" outcome="/catalogue" icon="pi pi-book"/>
            <p:menuitem value="Nouveau livre" outcome="/nouveau-livre" icon="pi pi-plus"/>
            <p:menuitem value="Guichet" outcome="/guichet" icon="pi pi-users"/>
            <p:menuitem value="Retards" outcome="/retards" icon="pi pi-clock"/>
        </p:menubar>
    </h:form>
    <div class="contenu">
        <h1><ui:insert name="titre"/></h1>
        <p:messages id="messagesGlobaux" globalOnly="true" closable="true"/>
        <ui:insert name="contenu"/>
    </div>
</h:body>
</html>
```

Trois espaces de noms en tête du document : `h:` pour les balises HTML de Faces, `ui:` pour les gabarits, `p:` pour PrimeFaces. `<ui:insert name="…"/>` marque une zone que chaque page remplira. Le menu est un composant PrimeFaces, `p:menubar` ; chaque `p:menuitem` mène à une page par son `outcome`, le nom de la page sans `.xhtml`. La zone `metadata`, en tête, servira au chapitre 2.

## La page d'accueil et son bean

```xml
<ui:composition xmlns="http://www.w3.org/1999/xhtml"
                xmlns:h="jakarta.faces.html"
                xmlns:ui="jakarta.faces.facelets"
                xmlns:p="primefaces"
                template="/gabarit.xhtml">

    <ui:define name="titre">Accueil</ui:define>

    <ui:define name="contenu">
        <p:panel header="Bienvenue à la bibliothèque">
            <p>Nous sommes le <h:outputText value="#{accueil.aujourdhui}"/>.</p>
            <p>Le catalogue compte <strong>#{accueil.nombreDeLivres}</strong> livres,
               et <strong>#{accueil.empruntsEnCours}</strong> emprunts sont en cours.</p>
        </p:panel>
    </ui:define>
</ui:composition>
```

`ui:composition` déclare le gabarit à utiliser ; chaque `ui:define` remplit une zone. Le bean :

```java
package fr.exemple.bibliotheque.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Le bean de la page d'accueil : « #{accueil.…} » dans index.xhtml. */
@Named
@RequestScoped
public class Accueil {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    @Inject
    EntityManager em;

    @Inject
    Clock horloge;

    public String getAujourdhui() {
        return LocalDate.now(horloge).format(FORMAT);
    }

    public long getNombreDeLivres() {
        return em.createQuery("select count(l) from Livre l", Long.class).getSingleResult();
    }

    public long getEmpruntsEnCours() {
        return em.createQuery("select count(e) from Emprunt e where e.retour is null", Long.class)
                 .getSingleResult();
    }
}
```

`@Named` rend le bean accessible aux pages sous le nom `accueil` (le nom de la classe, avec une minuscule). `#{accueil.nombreDeLivres}` appelle `getNombreDeLivres()`. Le bean reçoit par injection l'`EntityManager` du tome 5 et l'horloge de la bibliothèque, figée au 10 décembre 2026.

<figure markdown="1">
![La page d'accueil : la date figée de la bibliothèque, et deux nombres lus dans Oracle](code/bibliotheque-faces/sorties/ch01-accueil.png){.capture}
<figcaption>La page d'accueil : la date figée de la bibliothèque, et deux nombres lus dans Oracle</figcaption>
</figure>

## Les portées

Un bean vit plus ou moins longtemps selon sa **portée** :

| Portée | Durée de vie | Usage dans ce livre |
|---|---|---|
| `@RequestScoped` | une requête | la page d'accueil, la fiche d'un livre, le formulaire |
| `@ViewScoped` | tant que l'utilisateur reste sur la page | le catalogue et le guichet, qui font des allers-retours en AJAX |
| `@SessionScoped` | toute la visite de l'utilisateur | (une préférence, un panier) |
| `@ApplicationScoped` | toute la vie de l'application | le service `Bibliotheque` (chapitre 3), l'horloge |

Un bean `@ViewScoped` est gardé dans la session entre deux requêtes : il doit être `Serializable`, et ses champs injectés sont marqués `transient`.

<div class="box piege" markdown="1">
Piège : EL 5 et les records

Les entités du tome 5 n'ont pas d'accesseurs `getTitre()`, mais `titre()`, et les lignes de tableau de ce livre sont des records. Or le langage d'expressions de Quarkus 3.15 est **Jakarta EL 5**, qui ne cherche que les accesseurs `get…` : `#{livre.titre}` provoque `PropertyNotFoundException: The class '…Livre' does not have the property 'titre'`. La parade : appeler la méthode, `#{livre.titre()}`. Jakarta EL 6 (Jakarta EE 11) comprend directement les records.
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Une page et son bean

1. Lisez `gabarit.xhtml`, `index.xhtml` et `Accueil.java`, puis ouvrez la page d'accueil.
2. Ajoutez à `Accueil` une méthode `getNombreDeMembres()`, et affichez-la dans la page.
3. Dans `index.xhtml`, remplacez `#{accueil.nombreDeLivres}` par `#{accueil.nombreLivres}` : lisez la page d'erreur de Faces (mode `Development`), puis corrigez.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que fait Faces pour évaluer `#{accueil.empruntsEnCours}` ?
2. ★★ Pourquoi le catalogue est-il `@ViewScoped` et la page d'accueil `@RequestScoped` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Un pied de page

Ajoutez au gabarit un pied de page qui affiche, sur toutes les pages, « Bibliothèque · données du 10 décembre 2026 », la date venant d'un bean.
</div>

<div class="box retenir" markdown="1">
À retenir

- Gabarit : `ui:insert` ; page : `ui:composition template=…` et `ui:define`.
- `@Named` + `#{bean.propriete}` ; avec EL 5, `#{objet.methode()}` pour les records et les entités sans getters.
- Portées : requête, vue, session, application ; `@ViewScoped` exige `Serializable`.
</div>

# Le catalogue : un tableau PrimeFaces {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- afficher une liste dans un `p:dataTable` paginé, triable et filtrable ;
- nourrir le tableau avec des records plutôt qu'avec des entités ;
- passer un paramètre à une page : la fiche d'un livre ;
- empêcher l'identifiant de session de s'afficher dans les adresses.
</div>

<div class="box clair" markdown="1">
En clair

Le composant `p:dataTable` affiche une liste en tableau, avec la pagination, le tri par colonne et les filtres, sans une ligne de JavaScript à écrire. On lui donne une liste Java et l'on décrit chaque colonne.
</div>

## Les données : des records

```java
package fr.exemple.bibliotheque.web;

import fr.exemple.bibliotheque.catalogue.Isbn;

/** Une ligne du tableau du catalogue : un record rempli par une requête, pas une entité. */
public record LigneCatalogue(Long id, Isbn isbn, String titre, String auteur, String genre,
                             Integer annee, int exemplaires) {
}
```

```java
package fr.exemple.bibliotheque.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import java.io.Serializable;
import java.util.List;

/** Le bean de catalogue.xhtml : vit tant que l'utilisateur reste sur la page (@ViewScoped). */
@Named
@ViewScoped
public class CatalogueVue implements Serializable {

    @Inject
    transient EntityManager em;

    private List<LigneCatalogue> livres;
    private List<LigneCatalogue> livresFiltres;   // rempli par le tableau quand on filtre

    @PostConstruct
    void charger() {
        livres = em.createQuery("""
                select new fr.exemple.bibliotheque.web.LigneCatalogue(
                    l.id, l.isbn, l.titre, l.auteur, l.genre, l.annee, size(l.exemplaires))
                from Livre l
                order by l.titre""", LigneCatalogue.class)
                .getResultList();
    }

    public List<LigneCatalogue> getLivres() { return livres; }
    public List<LigneCatalogue> getLivresFiltres() { return livresFiltres; }
    public void setLivresFiltres(List<LigneCatalogue> livresFiltres) { this.livresFiltres = livresFiltres; }
}
```

La requête JPQL remplit directement des records `LigneCatalogue` (le `select new` du tome 5) ; `size(l.exemplaires)` compte les exemplaires dans la même requête. Pourquoi pas des entités ? Le bean vit le temps de la vue, sur plusieurs requêtes ; des entités y seraient **détachées**, et leurs relations paresseuses lèveraient une `LazyInitializationException` au premier tri (tome 5, chapitre 4). Des records ne posent pas ce problème. `@PostConstruct` charge la liste une fois, à la création du bean.

## Le tableau

```xml
<ui:composition xmlns="http://www.w3.org/1999/xhtml"
                xmlns:h="jakarta.faces.html"
                xmlns:f="jakarta.faces.core"
                xmlns:ui="jakarta.faces.facelets"
                xmlns:p="primefaces"
                template="/gabarit.xhtml">

    <ui:define name="titre">Catalogue</ui:define>

    <ui:define name="contenu">
        <h:form id="catalogue">
            <p:dataTable id="livres" var="livre" value="#{catalogueVue.livres}"
                         filteredValue="#{catalogueVue.livresFiltres}"
                         paginator="true" rows="5" rowKey="#{livre.id()}"
                         paginatorTemplate="{CurrentPageReport} {PreviousPageLink} {PageLinks} {NextPageLink}"
                         currentPageReportTemplate="page {currentPage} sur {totalPages}"
                         emptyMessage="Aucun livre ne correspond.">

                <p:column headerText="Titre" sortBy="#{livre.titre()}"
                          filterBy="#{livre.titre()}" filterMatchMode="contains">
                    <h:link value="#{livre.titre()}" outcome="/livre">
                        <f:param name="id" value="#{livre.id()}"/>
                    </h:link>
                </p:column>

                <p:column headerText="Auteur" sortBy="#{livre.auteur()}"
                          filterBy="#{livre.auteur()}" filterMatchMode="contains">
                    <h:outputText value="#{livre.auteur()}"/>
                </p:column>

                <p:column headerText="Genre" sortBy="#{livre.genre()}" style="width: 8rem">
                    <h:outputText value="#{livre.genre()}"/>
                </p:column>

                <p:column headerText="Année" sortBy="#{livre.annee()}" style="width: 6rem">
                    <h:outputText value="#{livre.annee()}"/>
                </p:column>

                <p:column headerText="Exemplaires" style="width: 8rem; text-align: center">
                    <h:outputText value="#{livre.exemplaires()}"/>
                </p:column>
            </p:dataTable>
        </h:form>
    </ui:define>
</ui:composition>
```

| Attribut | Effet |
|---|---|
| `value`, `var` | la liste, et le nom de la ligne courante dans les colonnes |
| `paginator`, `rows` | des pages de 5 lignes |
| `paginatorTemplate`, `currentPageReportTemplate` | ce qu'affiche la barre de pagination, en français |
| `sortBy` | la colonne se trie d'un clic sur son en-tête |
| `filterBy`, `filterMatchMode` | un champ de filtre dans l'en-tête ; `contains` : « contient » |
| `filteredValue` | où le tableau range la liste filtrée |

<figure markdown="1">
![Le catalogue : 12 livres, 5 par page, triés par titre](code/bibliotheque-faces/sorties/ch02-catalogue.png){.capture}
<figcaption>Le catalogue : 12 livres, 5 par page, triés par titre</figcaption>
</figure>

On tape « Camus » dans le filtre de l'auteur ; le tableau se met à jour en AJAX, à chaque touche :

<figure markdown="1">
![Le filtre « contient » sur l'auteur : deux livres d'Albert Camus](code/bibliotheque-faces/sorties/ch02-filtre.png){.capture}
<figcaption>Le filtre « contient » sur l'auteur : deux livres d'Albert Camus</figcaption>
</figure>

<div class="box clair" markdown="1">
Pourquoi « La Peste » avant « L'Étranger » ?

Le tri vient d'Oracle (`order by l.titre`). Le pilote JDBC transmet à Oracle la langue de la machine Java, ici le français, et Oracle trie alors selon les règles du français, qui **ignorent l'apostrophe** : il compare « LaPeste » et « LEtranger ». Un autre poste, réglé dans une autre langue, peut donner l'ordre inverse.
</div>

## La fiche d'un livre : un paramètre de page

Chaque titre est un lien `h:link` vers `livre.xhtml`, avec un paramètre `id` (`f:param`). La page de la fiche le reçoit dans sa zone `metadata` :

```xml
<ui:define name="metadata">
    <f:metadata>
        <f:viewParam name="id" value="#{ficheLivreVue.id}"/>   <!-- livre.xhtml?id=2 -->
        <f:viewAction action="#{ficheLivreVue.charger}"/>
    </f:metadata>
</ui:define>
```

`f:viewParam` recopie le paramètre `id` de l'adresse dans le bean ; `f:viewAction` appelle ensuite `charger()`, avant l'affichage :

```java
public void charger() {
    livre = em.find(Livre.class, id);
    if (livre == null) {
        return;
    }
    Map<String, LocalDate> sortis = em.createQuery("""
            select e from Emprunt e join fetch e.exemplaire x
            where x.livre = :livre and e.retour is null""", Emprunt.class)
            .setParameter("livre", livre)
            .getResultStream()
            .collect(Collectors.toMap(e -> e.exemplaire().codeBarre(), Emprunt::finPrevue));
    exemplaires = livre.exemplaires().stream()
            .map(x -> new LigneExemplaire(x.codeBarre(), sortis.get(x.codeBarre())))
            .toList();
}
```

<figure markdown="1">
![La fiche de Germinal (livre.xhtml?id=2) : ses trois exemplaires sont sortis](code/bibliotheque-faces/sorties/ch02-fiche.png){.capture}
<figcaption>La fiche de Germinal (livre.xhtml?id=2) : ses trois exemplaires sont sortis</figcaption>
</figure>

`p:tag` affiche une étiquette colorée ; `severity` choisit la couleur.

<div class="box piege" markdown="1">
Piège : `;jsessionid=` dans l'adresse

Au premier essai, le lien vers la fiche menait à `livre.xhtml;jsessionid=VkGSBjuP…?id=2`. À la première visite, le serveur ne sait pas encore si le navigateur accepte les cookies : il glisse donc l'identifiant de session dans les liens. Une adresse copiée, envoyée ou enregistrée emporte alors la session avec elle, ce qui est un risque de sécurité. On impose le suivi par cookie seulement, dans `src/main/resources/META-INF/web.xml` :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!-- La session suivie par un cookie seulement : jamais de « ;jsessionid=… » dans les adresses. -->
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/web-app_6_0.xsd"
         version="6.0">
    <session-config>
        <tracking-mode>COOKIE</tracking-mode>
    </session-config>
</web-app>
```
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Le tableau

1. Ouvrez le catalogue, triez par année, filtrez par titre, changez de page.
2. Ajoutez `filterBy` à la colonne « Genre », avec `filterMatchMode="exact"`.
3. Ouvrez la fiche de *L'Étranger* : quels exemplaires sont disponibles ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que se passerait-il au premier tri si `CatalogueVue` gardait une liste d'entités `Livre` et que la page affichait `#{livre.exemplaires().size()}` ?
2. ★★ Pourquoi `f:viewParam` et `f:viewAction` sont-ils dans une zone `metadata` placée en tête du gabarit, et non dans le contenu ?
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — La liste des membres

Écrivez une page `membres.xhtml` : un tableau des membres (nom, numéro de carte, date d'adhésion), triable par nom, avec un record `LigneMembre` rempli par une requête. Ajoutez-la au menu.
</div>

<div class="box retenir" markdown="1">
À retenir

- `p:dataTable` : `paginator`, `sortBy`, `filterBy` ; des records plutôt que des entités dans un bean `@ViewScoped`.
- `h:link` + `f:param` pour envoyer un paramètre ; `f:viewParam` + `f:viewAction` pour le recevoir.
- `<tracking-mode>COOKIE</tracking-mode>` : jamais de `jsessionid` dans les adresses.
</div>

# Formulaires, validation et conversion {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un formulaire avec des composants PrimeFaces ;
- rendre des champs obligatoires et afficher les messages ;
- convertir un texte en objet Java avec un convertisseur Faces ;
- enregistrer dans une transaction, puis rediriger.
</div>

<div class="box clair" markdown="1">
En clair

Un formulaire Faces passe par des étapes fixes : Faces **convertit** chaque texte saisi dans le type Java du bean (un nombre, un `Isbn`), **valide** les règles (champ obligatoire), puis seulement **recopie** les valeurs dans le bean et appelle l'action. Si une étape échoue, l'action n'est pas appelée : la page revient avec des messages d'erreur.
</div>

## Le formulaire

```xml
<ui:composition xmlns="http://www.w3.org/1999/xhtml"
                xmlns:h="jakarta.faces.html"
                xmlns:f="jakarta.faces.core"
                xmlns:ui="jakarta.faces.facelets"
                xmlns:p="primefaces"
                template="/gabarit.xhtml">

    <ui:define name="titre">Nouveau livre</ui:define>

    <ui:define name="contenu">
        <h:form id="livre">
            <p:messages id="messages" showDetail="true" closable="true"/>

            <p:panelGrid columns="2" layout="grid" columnClasses="ui-g-12 ui-md-3, ui-g-12 ui-md-9">
                <p:outputLabel for="isbn" value="ISBN"/>
                <p:inputText id="isbn" value="#{nouveauLivreVue.isbn}" required="true"
                             requiredMessage="L'ISBN est obligatoire." placeholder="13 chiffres"/>

                <p:outputLabel for="titre" value="Titre"/>
                <p:inputText id="titre" value="#{nouveauLivreVue.titre}" required="true"
                             requiredMessage="Le titre est obligatoire." maxlength="200"/>

                <p:outputLabel for="auteur" value="Auteur"/>
                <p:inputText id="auteur" value="#{nouveauLivreVue.auteur}" required="true"
                             requiredMessage="L'auteur est obligatoire." maxlength="100"/>

                <p:outputLabel for="genre" value="Genre"/>
                <p:selectOneMenu id="genre" value="#{nouveauLivreVue.genre}">
                    <f:selectItems value="#{nouveauLivreVue.genres}"/>
                </p:selectOneMenu>

                <p:outputLabel for="annee" value="Année"/>
                <p:inputNumber id="annee" value="#{nouveauLivreVue.annee}" decimalPlaces="0"
                               thousandSeparator="" minValue="1" maxValue="2100"/>
            </p:panelGrid>

            <p:commandButton id="ajouter" value="Ajouter au catalogue" icon="pi pi-check"
                             action="#{nouveauLivreVue.ajouter}" update="@form"/>
        </h:form>
    </ui:define>
</ui:composition>
```

`p:inputText` est un champ de texte, `p:selectOneMenu` une liste déroulante, `p:inputNumber` un champ numérique. `required` rend un champ obligatoire, `requiredMessage` donne le message. `p:messages` affiche les messages du formulaire. `p:commandButton` envoie le formulaire en AJAX et redessine le formulaire (`update="@form"`), pour faire apparaître les messages.

Si l'on clique sans rien remplir :

<figure markdown="1">
![Trois champs obligatoires vides : trois messages, et l'action n'est pas appelée](code/bibliotheque-faces/sorties/ch03-obligatoires.png){.capture}
<figcaption>Trois champs obligatoires vides : trois messages, et l'action n'est pas appelée</figcaption>
</figure>

## Un convertisseur pour l'ISBN

Le champ ISBN est relié à une propriété de type `Isbn`, le record du tome 5, qui refuse tout ce qui n'a pas 13 chiffres. Faces doit savoir transformer le texte saisi en `Isbn` :

```java
package fr.exemple.bibliotheque.web;

import fr.exemple.bibliotheque.catalogue.Isbn;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;

/** Texte saisi ↔ Isbn, pour tout champ de type Isbn ; un ISBN invalide devient un message d'erreur. */
@FacesConverter(forClass = Isbn.class)
public class IsbnConvertisseur implements Converter<Isbn> {

    @Override
    public Isbn getAsObject(FacesContext contexte, UIComponent champ, String texte) {
        if (texte == null || texte.isBlank()) {
            return null;                                   // « required » s'en occupe
        }
        try {
            return new Isbn(texte.strip());
        } catch (IllegalArgumentException e) {             // la règle est dans le record Isbn
            throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "ISBN invalide", "Un ISBN compte 13 chiffres, sans tirets."));
        }
    }

    @Override
    public String getAsString(FacesContext contexte, UIComponent champ, Isbn isbn) {
        return isbn == null ? "" : isbn.valeur();
    }
}
```

`@FacesConverter(forClass = Isbn.class)` applique le convertisseur à **toute** propriété de type `Isbn`, sans rien écrire dans la page. La règle elle-même reste dans le record : le convertisseur se contente de traduire l'exception en message.

<figure markdown="1">
![Un ISBN avec des tirets : le convertisseur le refuse, avec un résumé et un détail](code/bibliotheque-faces/sorties/ch03-isbn-invalide.png){.capture}
<figcaption>Un ISBN avec des tirets : le convertisseur le refuse, avec un résumé et un détail</figcaption>
</figure>

## Enregistrer

```java
public String ajouter() {
    FacesContext faces = FacesContext.getCurrentInstance();
    if (!bibliotheque.ajouterLivre(isbn, titre, auteur, genre, annee)) {
        faces.addMessage("livre:isbn", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Cet ISBN existe déjà", "Le catalogue contient déjà un livre de même ISBN."));
        return null;                                   // on reste sur la page
    }
    faces.getExternalContext().getFlash().setKeepMessages(true);  // le message survit à la redirection
    faces.addMessage(null, new FacesMessage("« " + titre + " » ajouté au catalogue."));
    return "/catalogue?faces-redirect=true";
}
```

L'action appelle le service `Bibliotheque`, dont les méthodes sont **transactionnelles** :

```java
@Transactional
public boolean ajouterLivre(Isbn isbn, String titre, String auteur, String genre, Integer annee) {
    long memeIsbn = em.createQuery("select count(l) from Livre l where l.isbn = :isbn", Long.class)
            .setParameter("isbn", isbn).getSingleResult();
    if (memeIsbn > 0) {
        return false;
    }
    em.persist(new Livre(isbn, titre, auteur, genre, annee));
    return true;
}
```

Un ISBN déjà présent (celui de *Germinal*) est signalé par un message sur le champ, au lieu de laisser Oracle refuser l'insertion avec `ORA-00001`. Si tout va bien, l'action rend `"/catalogue?faces-redirect=true"` : le navigateur est **redirigé** vers le catalogue. Le message de réussite doit survivre à cette redirection : c'est le rôle du *flash*, `setKeepMessages(true)`.

<figure markdown="1">
![Le formulaire rempli](code/bibliotheque-faces/sorties/ch03-formulaire.png){.capture}
<figcaption>Le formulaire rempli</figcaption>
</figure>

<figure markdown="1">
![Après la redirection : le message, et Le Lion dans le catalogue](code/bibliotheque-faces/sorties/ch03-ajoute.png){.capture}
<figcaption>Après la redirection : le message, et Le Lion dans le catalogue</figcaption>
</figure>

<div class="box piege" markdown="1">
Piège : rester sur la page après un enregistrement

Sans redirection, la page affichée après l'ajout est la réponse au formulaire envoyé : si l'utilisateur appuie sur F5, le navigateur renvoie le formulaire, et le livre serait ajouté une seconde fois (ici, refusé grâce à la vérification de l'ISBN). Après une écriture, on redirige : c'est le motif *Post/Redirect/Get*.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Le formulaire

1. Essayez les trois erreurs : champs vides, ISBN invalide, ISBN de *Germinal*.
2. Ajoutez *Le Lion* de Joseph Kessel (ISBN `9782070612758`, 1958), puis retrouvez-le dans le catalogue.
3. Ajoutez au champ « Titre » une longueur minimale de 2 caractères avec `<f:validateLength minimum="2"/>`, et un message.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Dans quel ordre Faces convertit-il, valide-t-il et appelle-t-il l'action ? Que se passe-t-il si la conversion échoue ?
2. ★★ Pourquoi vérifier l'ISBN en double dans `Bibliotheque`, alors qu'Oracle a déjà une contrainte d'unicité (tome 4) ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★★ — Ajouter un exemplaire

Sur la fiche d'un livre, ajoutez un petit formulaire : un code-barre (obligatoire, de la forme `ABC-123`, avec `f:validateRegex`) et un bouton qui ajoute l'exemplaire par `Livre.ajouterExemplaire`, dans une méthode transactionnelle de `Bibliotheque`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Conversion → validation → mise à jour du bean → action ; une erreur arrête tout et affiche les messages.
- `required` / `requiredMessage`, `p:messages` ; `@FacesConverter(forClass = …)` pour un type à soi.
- Écritures dans une méthode `@Transactional` d'un bean `@ApplicationScoped`.
- Après une écriture : redirection (`?faces-redirect=true`) et messages en *flash*.
</div>

# AJAX : le guichet {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- mettre à jour une partie de la page sans la recharger, avec `p:ajax` ;
- appeler les règles du tome 5 depuis un bouton ;
- afficher un succès ou un refus avec des messages.
</div>

<div class="box clair" markdown="1">
En clair

**AJAX** : le navigateur envoie une requête en arrière-plan, et le serveur ne renvoie que les morceaux de page à redessiner. Avec PrimeFaces, il suffit de dire **quoi** déclencher et **quoi** mettre à jour (`update`) : choisir un membre redessine seulement le tableau de ses emprunts.
</div>

## Choisir un membre

```xml
<p:selectOneMenu id="membre" value="#{guichetVue.membreId}">
    <f:selectItem itemLabel="— choisir —" noSelectionOption="true"/>
    <f:selectItems value="#{guichetVue.membres}" var="m"
                   itemValue="#{m.id()}" itemLabel="#{m.libelle()}"/>
    <!-- au changement : appel du bean en AJAX, puis mise à jour du tableau seul -->
    <p:ajax listener="#{guichetVue.membreChoisi}" update="emprunts"/>
</p:selectOneMenu>
```

`p:ajax`, placé dans la liste, réagit à son changement : il envoie la valeur choisie, appelle `membreChoisi()`, puis redessine le composant `emprunts`.

```java
/** Appelée en AJAX quand on choisit un membre. */
public void membreChoisi() {
    empruntsEnCours = membreId == null ? List.of() : em.createQuery("""
            select new fr.exemple.bibliotheque.web.GuichetVue$LigneEmprunt(e.id, l.titre, x.codeBarre, e.finPrevue)
            from Emprunt e join e.exemplaire x join x.livre l
            where e.membre.id = :membre and e.retour is null
            order by e.finPrevue""", LigneEmprunt.class)
            .setParameter("membre", membreId)
            .getResultList();
}
```

<figure markdown="1">
![Awa Koné choisie : ses deux emprunts en cours, dont Germinal, en retard](code/bibliotheque-faces/sorties/ch04-membre.png){.capture}
<figcaption>Awa Koné choisie : ses deux emprunts en cours, dont Germinal, en retard</figcaption>
</figure>

L'étiquette « en retard » vient de `#{guichetVue.enRetard(e)}`, qui compare la date de retour prévue à l'horloge de la bibliothèque.

## Emprunter

```java
public void emprunter() {
    try {
        Bibliotheque.Recu recu = bibliotheque.emprunter(membreId, livreId);
        message(FacesMessage.SEVERITY_INFO, "Emprunt n° " + recu.numero() + " : " + recu.titre()
                + " (" + recu.codeBarre() + "), à rendre le " + recu.finPrevue().format(JOUR) + ".");
    } catch (EmpruntImpossibleException e) {
        message(FacesMessage.SEVERITY_WARN, "Emprunt refusé : " + e.getMessage() + ".");
    }
    membreChoisi();
}
```

Le bouton « Emprunter » appelle `emprunter()` et met à jour les messages et le tableau (`update="messages emprunts"`). Le travail est fait par `ServiceEmprunt`, **le service du tome 5, inchangé**, appelé dans une transaction par `Bibliotheque` :

```java
@Transactional
public Recu emprunter(long membreId, long livreId) {
    Emprunt e = new ServiceEmprunt(em, horloge).emprunter(membreId, livreId);
    em.flush();                                        // pour connaître le numéro (IDENTITY)
    return new Recu(e.id(), e.exemplaire().codeBarre(), e.exemplaire().livre().titre(), e.finPrevue());
}
```

Le reçu est fabriqué **dans** la transaction : le code-barre et le titre viennent de relations paresseuses, qu'on ne pourrait plus lire une fois la transaction finie (tome 5, chapitre 8).

<figure markdown="1">
![L'Étranger emprunté : emprunt n° 100, exemplaire ETR-001, à rendre le 31/12/2026](code/bibliotheque-faces/sorties/ch04-emprunt.png){.capture}
<figcaption>L'Étranger emprunté : emprunt n° 100, exemplaire ETR-001, à rendre le 31/12/2026</figcaption>
</figure>

Awa a maintenant trois emprunts. Le quatrième est refusé par la règle du tome 5, et l'exception devient un message d'avertissement :

<figure markdown="1">
![La limite de trois emprunts : la règle de ServiceEmprunt, affichée à l'écran](code/bibliotheque-faces/sorties/ch04-refus.png){.capture}
<figcaption>La limite de trois emprunts : la règle de ServiceEmprunt, affichée à l'écran</figcaption>
</figure>

<div class="box piege" markdown="1">
Piège : un `update` qui ne trouve pas sa cible

`update="emprunts"` cherche le composant `emprunts` **dans le même formulaire**. Depuis un bouton placé dans une ligne du tableau (chapitre 5), il faut le chemin complet, `guichet:emprunts`. Une cible introuvable fait échouer la requête AJAX : regardez la console du navigateur et le journal du serveur.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Le guichet

1. Choisissez tour à tour plusieurs membres : seul le tableau change.
2. Faites emprunter *L'Étranger* à Awa Koné, puis *La Peste* : lisez les deux messages.
3. Faites emprunter *Germinal* à Moussa Bamba : quel message obtenez-vous ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que se passerait-il sans `update="emprunts"` dans le `p:ajax` ?
2. ★★ Pourquoi le reçu est-il construit dans `Bibliotheque.emprunter`, et non dans `GuichetVue` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Les livres disponibles seulement

Dans la liste des livres du guichet, n'affichez que les livres qui ont au moins un exemplaire disponible, et rechargez cette liste après chaque emprunt.
</div>

<div class="box retenir" markdown="1">
À retenir

- `p:ajax listener=… update=…` sur un champ ; `p:commandButton action=… update=…`.
- `update` : identifiant dans le même formulaire, ou chemin complet `formulaire:composant`.
- Les règles restent dans les services ; le bean de page traduit le résultat en messages.
</div>

# Dialogues : confirmer avant d'agir {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- demander une confirmation avant une action ;
- passer un objet du tableau à une action ;
- comprendre la boîte de confirmation « globale ».
</div>

<div class="box clair" markdown="1">
En clair

Rendre un livre enregistre un retour, qu'on ne défait pas d'un clic. On demande donc confirmation. PrimeFaces le fait sans JavaScript : un `p:confirm` dans le bouton, et une seule boîte `p:confirmDialog` pour toute la page.
</div>

## Le bouton « Rendre »

```xml
<p:column style="width: 8rem; text-align: center">
    <p:commandButton value="Rendre" icon="pi pi-replay" styleClass="ui-button-outlined"
                     action="#{guichetVue.rendre(e)}" update="guichet:messages guichet:emprunts">
        <p:confirm header="Rendre un livre" icon="pi pi-question-circle"
                   message="Enregistrer le retour de « #{e.titre()} » ?"/>
    </p:commandButton>
</p:column>
```

`action="#{guichetVue.rendre(e)}"` passe à la méthode **la ligne elle-même**, le record `LigneEmprunt` : EL sait appeler une méthode avec des arguments. `p:confirm` intercepte le clic et ouvre la boîte de confirmation avec son titre et son message ; l'action n'est envoyée que si l'utilisateur répond « Oui ».

```xml
<!-- la boîte de confirmation, partagée par tous les boutons qui ont un p:confirm -->
<p:confirmDialog global="true">
    <p:commandButton value="Oui" type="button" styleClass="ui-confirmdialog-yes"/>
    <p:commandButton value="Non" type="button" styleClass="ui-confirmdialog-no ui-button-flat"/>
</p:confirmDialog>
```

`global="true"` : une seule boîte, partagée par tous les boutons qui portent un `p:confirm`. Ses deux boutons sont de simples boutons de page (`type="button"`) ; les classes `ui-confirmdialog-yes` et `ui-confirmdialog-no` disent à PrimeFaces lequel confirme.

<figure markdown="1">
![La confirmation avant de rendre Germinal](code/bibliotheque-faces/sorties/ch05-confirmation.png){.capture}
<figcaption>La confirmation avant de rendre Germinal</figcaption>
</figure>

```java
public void rendre(LigneEmprunt emprunt) {
    bibliotheque.rendre(emprunt.id());
    message(FacesMessage.SEVERITY_INFO, emprunt.titre() + " (" + emprunt.codeBarre() + ") est rendu.");
    membreChoisi();
}
```

<figure markdown="1">
![Après « Oui » : Germinal (GER-002) est rendu, il ne reste qu'un emprunt](code/bibliotheque-faces/sorties/ch05-rendu.png){.capture}
<figcaption>Après « Oui » : Germinal (GER-002) est rendu, il ne reste qu'un emprunt</figcaption>
</figure>

`ServiceEmprunt.rendre` applique aussi la règle des réservations du tome 5 : la réservation de Jean Kouassi sur *Germinal* devient disponible, sans que l'écran ait à s'en occuper.

<div class="box piege" markdown="1">
Piège : oublier la boîte globale

Un `p:confirm` sans `p:confirmDialog global="true"` dans la page ne s'affiche pas, et sans boîte, il n'y a pas de bouton « Oui » pour envoyer l'action. Placez la boîte une fois, dans le formulaire, ou dans le gabarit pour tout le site.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Confirmer

1. Rendez un livre d'Awa Koné : répondez « Non », puis recommencez et répondez « Oui ».
2. Changez le message de la confirmation pour afficher aussi le code-barre de l'exemplaire.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que se passe-t-il, côté serveur, quand l'utilisateur répond « Non » ?
2. ★★ Comment la méthode `rendre` reçoit-elle la ligne du tableau sur laquelle on a cliqué ?
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★ — Une fenêtre de détail

Ajoutez dans chaque ligne un bouton « Détail » qui ouvre un `p:dialog` avec la date de début, la date de retour prévue et le nombre de jours restants (ou de retard) de l'emprunt.
</div>

<div class="box retenir" markdown="1">
À retenir

- `p:confirm` dans le bouton + une `p:confirmDialog global="true"` dans la page.
- `action="#{bean.methode(ligne)}"` passe la ligne du tableau à l'action.
- Les règles métier (réservations) suivent l'action sans rien changer à l'écran.
</div>

# Le tableau des retards {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- relire la vue `emprunt_etat` du tome 4 et la joindre aux entités ;
- mettre en forme des nombres, des dates et des étiquettes ;
- calculer un total en pied de tableau.
</div>

<div class="box clair" markdown="1">
En clair

Le bibliothécaire veut la liste des relances : qui est en retard, de combien de jours, et ce que coûte le retard (0,50 € par jour, la fonction `penalite` du tome 4). Toutes les données existent déjà ; il reste à les présenter.
</div>

## Les données

```java
static final BigDecimal PAR_JOUR = new BigDecimal("0.50");

public record LigneRelance(String nom, String titre, LocalDate finPrevue, long jours) {
    public BigDecimal penalite() {
        return PAR_JOUR.multiply(BigDecimal.valueOf(jours));
    }
}

@Inject
EntityManager em;

private List<LigneRelance> relances;

@PostConstruct
void charger() {
    relances = em.createQuery("""
            select new fr.exemple.bibliotheque.web.RetardsVue$LigneRelance(p.nom, l.titre, ee.finPrevue, ee.joursRetard)
            from EmpruntEtat ee, Emprunt e
            join e.membre m join m.personne p join e.exemplaire x join x.livre l
            where ee.id = e.id and ee.etat = :enRetard
            order by ee.joursRetard desc""", LigneRelance.class)
            .setParameter("enRetard", EtatEmprunt.EN_RETARD)
            .getResultList();
}
```

La requête lit l'entité `EmpruntEtat`, posée sur la vue du tome 4, et la joint à `Emprunt` par l'identifiant (`ee.id = e.id`) : une jointure écrite dans le `where`, entre deux entités sans relation déclarée. La pénalité est calculée en Java, avec `BigDecimal`, comme tout montant d'argent.

## La page

```xml
<ui:composition xmlns="http://www.w3.org/1999/xhtml"
                xmlns:h="jakarta.faces.html"
                xmlns:f="jakarta.faces.core"
                xmlns:ui="jakarta.faces.facelets"
                xmlns:p="primefaces"
                template="/gabarit.xhtml">

    <ui:define name="titre">Retards</ui:define>

    <ui:define name="contenu">
        <p:dataTable id="retards" var="r" value="#{retardsVue.relances}"
                     emptyMessage="Aucun emprunt en retard.">
            <p:column headerText="Membre">#{r.nom()}</p:column>
            <p:column headerText="Livre">#{r.titre()}</p:column>
            <p:column headerText="Prévu le" style="width: 8rem">
                <h:outputText value="#{r.finPrevue()}">
                    <f:convertDateTime type="localDate" pattern="dd/MM/yyyy"/>
                </h:outputText>
            </p:column>
            <p:column headerText="Retard" style="width: 8rem">
                <p:tag value="#{r.jours()} j" severity="#{r.jours() gt 7 ? 'danger' : 'warning'}"/>
            </p:column>
            <p:column headerText="Pénalité" style="width: 8rem; text-align: right">
                <h:outputText value="#{r.penalite()}">
                    <f:convertNumber pattern="#,##0.00 €" locale="fr"/>
                </h:outputText>
            </p:column>

            <f:facet name="footer">
                Total des pénalités :
                <h:outputText value="#{retardsVue.total}">
                    <f:convertNumber pattern="#,##0.00 €" locale="fr"/>
                </h:outputText>
            </f:facet>
        </p:dataTable>
    </ui:define>
</ui:composition>
```

`f:convertNumber` met le montant en forme, à la française (`8,50 €`) ; `f:convertDateTime type="localDate"` fait de même pour une date. `severity` de `p:tag` est calculée : rouge (`danger`) au-delà de 7 jours, orange sinon. La facette `footer` ajoute un pied de tableau.

<figure markdown="1">
![Les trois retards du 10 décembre 2026 et leurs pénalités : 15,00 € au total](code/bibliotheque-faces/sorties/ch06-retards.png){.capture}
<figcaption>Les trois retards du 10 décembre 2026 et leurs pénalités : 15,00 € au total</figcaption>
</figure>

Ce sont les mêmes trois emprunts que dans les tomes 4 et 5, avec les mêmes jours de retard : la vue d'Oracle, l'entité de JPA et l'écran racontent la même chose.

<div class="box piege" markdown="1">
Piège : la langue des nombres

Sans `locale="fr"`, Faces met les nombres en forme dans la langue de la page, qui dépend du navigateur de l'utilisateur. Un navigateur anglais afficherait `8.50 €`. On fixe la langue par défaut de l'application dans `faces-config.xml`, et l'on précise `locale` là où le format compte :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!-- La configuration de Jakarta Faces : ici, seulement la langue des pages (dates, nombres). -->
<faces-config xmlns="https://jakarta.ee/xml/ns/jakartaee"
              xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
              xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/web-facesconfig_4_0.xsd"
              version="4.0">
    <application>
        <locale-config>
            <default-locale>fr</default-locale>
        </locale-config>
    </application>
</faces-config>
```
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Les retards

1. Ouvrez la page des retards, puis rendez au guichet le livre en retard de Fatou Traoré. Que devient la page des retards, et son total ?
2. Passez le seuil du rouge de 7 à 10 jours.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi un `BigDecimal` plutôt qu'un `double` pour la pénalité ?
2. ★★ Quel total affiche la page après le retour du livre de Fatou Traoré ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★★ — Le tableau de bord

Ajoutez à la page d'accueil trois chiffres dans des panneaux côte à côte : livres, emprunts en cours, emprunts en retard (cliquable vers la page des retards).
</div>

<div class="box retenir" markdown="1">
À retenir

- Une jointure JPQL peut relier deux entités sans relation : `from A a, B b where a.id = b.id`.
- `f:convertNumber`, `f:convertDateTime type="localDate"` ; `p:tag severity=…`.
- Langue : `default-locale` dans `faces-config.xml`, `locale` sur les convertisseurs.
</div>

# Tester l'interface avec Playwright {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un test qui pilote un vrai navigateur ;
- trouver les composants Faces dans la page ;
- attendre la fin des requêtes AJAX ;
- prendre des captures d'écran.
</div>

<div class="box clair" markdown="1">
En clair

Un test d'interface fait ce que ferait un utilisateur : ouvrir une page, taper, choisir, cliquer, lire le résultat. **Playwright** pilote un navigateur réel ; ici, l'Edge installé sur le poste, sans en télécharger un autre. Quarkus démarre l'application pour le test (`@QuarkusTest`), sur le port 8089.
</div>

## La base des tests

```java
private static Playwright playwright;
private static Browser navigateur;
private BrowserContext contexte;
protected Page page;

@BeforeAll
static void lancerLeNavigateur() {
    playwright = Playwright.create();
    navigateur = playwright.chromium().launch(new BrowserType.LaunchOptions().setChannel("msedge"));
}

@AfterAll
static void fermerLeNavigateur() {
    navigateur.close();
    playwright.close();
}

@BeforeEach
void preparer() throws SQLException {
    remettreLaBaseAZero();
    contexte = navigateur.newContext(new Browser.NewContextOptions()
            .setViewportSize(1100, 640).setLocale("fr-FR"));
    page = contexte.newPage();
}

@AfterEach
void fermerLaPage() {
    contexte.close();
}

protected void ouvrir(String chemin) {
    page.navigate(SITE + chemin);
}

/** Un élément Faces par son identifiant complet, qui contient des « : » (guichet:membre). */
protected Locator id(String idFaces) {
    return page.locator("[id='" + idFaces + "']");
}

/** Choisit une valeur dans un p:selectOneMenu : ouvrir la liste, cliquer l'option. */
protected void choisir(String idMenu, String libelle) {
    id(idMenu).click();
    // guillemets doubles : un libellé peut contenir une apostrophe (« L'Étranger »)
    page.locator("[id='" + idMenu + "_panel'] li[data-label=\"" + libelle + "\"]").click();
}

/** Les lignes d'un p:dataTable (hors ligne « aucun résultat »). */
protected Locator lignes(String idTableau) {
    return page.locator("[id='" + idTableau + "_data'] tr:not(.ui-datatable-empty-message)");
}

/** Capture d'écran pour le livre, dans sorties/. */
protected void capturer(String nom) {
    page.screenshot(new Page.ScreenshotOptions().setPath(Path.of("sorties", nom + ".png")));
}

/** Lit une valeur directement dans Oracle, pour vérifier ce que l'écran ne montre pas. */
protected static String valeur(String requete) throws SQLException {
    try (Connection c = DriverManager.getConnection(URL_BASE, "biblio", "biblio");
         Statement s = c.createStatement();
         ResultSet r = s.executeQuery(requete)) {
        r.next();
        return r.getString(1);
    }
}
```

Un seul navigateur pour tous les tests (`@BeforeAll`), mais un **contexte** neuf pour chacun : comme une fenêtre de navigation privée, sans cookies ni session du test précédent. Avant chaque test, la base est remise dans l'état des tomes 4 et 5, avec les scripts du tome SQL, comme au tome 5.

Les identifiants des composants Faces contiennent des `:` (`guichet:membre`), qui ont un sens en CSS : on les cherche donc avec `[id='guichet:membre']`. Les petites méthodes `id`, `choisir`, `lignes` et `capturer` cachent ces détails.

## Un test

```java
@Test
void emprunterPuisAtteindreLaLimite() {
    ouvrir("/guichet.xhtml");
    choisir("guichet:membre", "Awa Koné (C-001)");
    assertThat(lignes("guichet:emprunts")).hasCount(2);

    choisir("guichet:livre", "L'Étranger");
    id("guichet:emprunter").click();

    assertThat(id("guichet:messages")).containsText(
            "Emprunt n° 100 : L'Étranger (ETR-001), à rendre le 31/12/2026.");
    assertThat(lignes("guichet:emprunts")).hasCount(3);
    capturer("ch04-emprunt");

    choisir("guichet:livre", "La Peste");
    id("guichet:emprunter").click();

    assertThat(id("guichet:messages")).containsText("Emprunt refusé : limite de 3 emprunts atteinte.");
    assertThat(lignes("guichet:emprunts")).hasCount(3);
    capturer("ch04-refus");
}
```

`assertThat(…)` de Playwright **attend** : après le clic, la réponse AJAX met quelques dixièmes de seconde à arriver, et l'assertion patiente (jusqu'à 5 secondes) que le message apparaisse. On n'écrit jamais d'attente fixe (`Thread.sleep`). Les valeurs attendues, l'emprunt n° 100 et le 31/12/2026, sont celles du tome 5 : la base et l'horloge sont les mêmes.

## Lancer les tests

Avec la base `biblio-oracle` démarrée : `./mvnw test` (sous Git Bash, avec `env -u MSYS_NO_PATHCONV`). Les 14 tests du livre passent, et les captures sont réécrites dans `sorties/`.

<div class="box piege" markdown="1">
Piège : `fill` ne déclenche pas le filtre

Au premier essai, le test du filtre trouvait toujours 5 lignes. `fill("Camus")` remplit le champ **d'un coup**, sans frappe de touche, alors que le filtre de `p:dataTable` réagit aux touches (`keyup`). `pressSequentially("Camus")` tape lettre après lettre, comme un utilisateur. Autre surprise du premier essai : un libellé avec apostrophe (« L'Étranger ») cassait un sélecteur écrit entre apostrophes, d'où les guillemets doubles dans `choisir`.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Vos tests

1. Lancez `./mvnw test`, puis regardez les captures de `sorties/`.
2. Ajoutez un test : la fiche de *L'Étranger* (`livre.xhtml?id=1`) montre deux exemplaires disponibles.
3. Faites échouer un test exprès (une valeur attendue fausse) : lisez le message, qui montre ce que la page contenait vraiment.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi un contexte de navigateur neuf pour chaque test ?
2. ★★ Pourquoi `assertThat(lignes(…)).hasCount(3)` plutôt que `assertEquals(3, lignes(…).count())` juste après un clic ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — Tester le mini-projet 3

Écrivez le test du formulaire d'ajout d'exemplaire (mini-projet 3) : un code-barre invalide refusé, un code-barre valide ajouté et visible dans la fiche.
</div>

<div class="box retenir" markdown="1">
À retenir

- `@QuarkusTest` démarre l'application ; Playwright pilote Edge (`setChannel("msedge")`).
- Un contexte par test ; la base remise à zéro avant chaque test.
- `[id='formulaire:composant']` ; `assertThat` attend, jamais de `Thread.sleep`.
- `pressSequentially` pour déclencher les événements de frappe.
</div>

# Projet de synthèse : la bibliothèque à l'écran {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- relire l'application d'un bout à l'autre ;
- situer chaque technique de la série dans les écrans ;
- savoir ce qu'il resterait à faire pour la mettre en service.
</div>

<div class="box clair" markdown="1">
En clair

Cinq écrans, quatre beans de page, un service, un convertisseur : la bibliothèque est utilisable par un bibliothécaire. Presque tout le travail de fond venait des tomes précédents ; ce tome n'a ajouté que la présentation.
</div>

## Ce que chaque tome apporte aux écrans

| Écran | Ce qu'il réutilise |
|---|---|
| Accueil | l'`EntityManager` (tome 5), l'horloge figée (tomes 4 et 5) |
| Catalogue, fiche | les projections en records et le chargement des relations (tome 5) |
| Nouveau livre | le record `Isbn` et sa règle (tomes 3 et 5), la contrainte d'unicité (tome 4) |
| Guichet | `ServiceEmprunt` et `ServiceReservation` (tome 5), le verrou sur le membre (tome 5, chapitre 6) |
| Retards | la vue `emprunt_etat` et la pénalité (tome 4) |
| Tests | la remise à zéro de la base (tome 5), les données du tome 4 |

## Pour aller en production

- passer `jakarta.faces.PROJECT_STAGE` à `Production` : pas de pages d'erreur détaillées ;
- protéger les pages : connexion, et rôles bibliothécaire / membre ;
- pour un grand catalogue, un tableau **paresseux** (`LazyDataModel`) qui ne lit que la page affichée ;
- emballer l'application dans une image et la déployer, comme au tome 6.

<div class="box piege" markdown="1">
Piège : charger toute la table dans le tableau

Le catalogue charge les 12 livres d'un coup : parfait ici, intenable avec 100 000 livres. Au-delà de quelques centaines de lignes, passez à un `LazyDataModel` : le tableau demande au bean seulement la page, le tri et les filtres en cours, et le bean les traduit en requête paginée (tome 5, chapitre 5).
</div>

<div class="box tp" markdown="1">
TP guidé 8 — Une journée au guichet

1. Accueil : notez les deux chiffres. Guichet : Moussa Bamba emprunte *L'Étranger*. Accueil : qu'est-ce qui a changé ?
2. Ajoutez un livre, puis retrouvez-le au catalogue et ouvrez sa fiche : combien d'exemplaires ?
3. Rendez au guichet le livre en retard d'Aminata Diallo, puis ouvrez la page des retards.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi les règles d'emprunt ne sont-elles pas écrites dans `GuichetVue` ?
2. ★★ Quelles pages faudrait-il protéger pour qu'un membre ne voie que ses propres emprunts ?
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — Les réservations

Ajoutez une page « Réservations » : la liste des réservations, avec leur état en étiquette colorée, et un bouton pour qu'un membre réserve un livre dont aucun exemplaire n'est disponible. Écrivez les tests Playwright correspondants.
</div>

<div class="box retenir" markdown="1">
À retenir

- L'écran présente ; les services décident ; la base garantit.
- Production : `PROJECT_STAGE=Production`, sécurité, tableaux paresseux pour les gros volumes.
- Chaque écran est testé comme un utilisateur l'utiliserait.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés sont des réponses rédigées. Le code proposé dans les mini-projets n'a pas été exécuté pour ce livre (« non exécuté ») : les résultats vérifiés sont ceux des 14 tests du projet.

## Chapitre 0

**Exercice 1** — Jakarta Faces est la norme (les règles et les interfaces) ; MyFaces en est une implémentation, le programme qui la fait fonctionner ; PrimeFaces est une bibliothèque de composants qui s'ajoute à n'importe quelle implémentation.

**Exercice 2** — Dans `src/main/resources/META-INF/resources`.

**Mini-projet 0** — `primefaces.THEME=vela` (thème sombre) ou `arya` ; seul l'aspect change (non exécuté).

## Chapitre 1

**Exercice 1** — Faces cherche un bean nommé `accueil` (CDI le crée si besoin, selon sa portée), puis appelle sa méthode `getEmpruntsEnCours()` et insère le résultat dans la page.

**Exercice 2** — Le catalogue fait plusieurs requêtes AJAX sur la même page (tri, filtre, pagination) : la liste doit être gardée entre elles, d'où `@ViewScoped`. La page d'accueil est affichée en une seule requête : `@RequestScoped` suffit, et rien n'est gardé en mémoire.

**Mini-projet 1** — Dans le gabarit, après le contenu : `<footer>Bibliothèque · données du #{accueil.aujourdhui}</footer>` (non exécuté).

## Chapitre 2

**Exercice 1** — Les entités seraient détachées au moment du tri (requête suivante) : la collection `exemplaires`, jamais chargée, lèverait une `LazyInitializationException` (non exécuté ; c'est le piège du tome 5, chapitre 4).

**Exercice 2** — Les paramètres de page doivent être connus **avant** le traitement de la page, au niveau de la vue elle-même ; Faces exige que `f:metadata` soit placé à ce niveau. Avec un gabarit, on le fait passer par une zone insérée en tête.

**Mini-projet 2** — Un record `LigneMembre(String nom, String numeroCarte, LocalDate adhesion)`, une requête `select new … from Membre m join m.personne p order by p.nom`, un bean `@ViewScoped`, et un tableau avec `sortBy="#{m.nom()}"` (non exécuté).

## Chapitre 3

**Exercice 1** — Conversion, puis validation, puis mise à jour du bean, puis action. Si la conversion échoue, le champ est marqué invalide, le message est ajouté, et Faces saute directement à l'affichage : ni la mise à jour du bean ni l'action n'ont lieu.

**Exercice 2** — Pour un message clair, sur le bon champ, au lieu d'une erreur technique `ORA-00001`. La contrainte d'Oracle reste le filet de sécurité : deux ajouts simultanés pourraient passer tous les deux la vérification, et la base refuserait le second.

**Mini-projet 3** — Un champ `codeBarre` avec `required="true"` et `<f:validateRegex pattern="[A-Z]{3}-\d{3}"/>`, et dans `Bibliotheque` une méthode `@Transactional void ajouterExemplaire(long livreId, String codeBarre)` qui fait `em.find(Livre.class, livreId).ajouterExemplaire(codeBarre)` ; la cascade du tome 5 enregistre l'exemplaire (non exécuté).

## Chapitre 4

**Exercice 1** — Le bean recevrait bien le membre et chargerait ses emprunts, mais le tableau ne serait pas redessiné : l'écran ne changerait pas.

**Exercice 2** — Le titre et le code-barre viennent de relations paresseuses (`exemplaire`, puis `livre`) : il faut les lire pendant que la transaction et le contexte de persistance sont ouverts, c'est-à-dire dans la méthode transactionnelle.

**Mini-projet 4** — Une requête `select … from Livre l where exists (select 1 from Exemplaire x where x.livre = l and not exists (select 1 from Emprunt e where e.exemplaire = x and e.retour is null))`, rappelée à la fin de `emprunter()` et `rendre()`, et `livre` ajouté au `update` des boutons (non exécuté).

## Chapitre 5

**Exercice 1** — Rien : avec « Non », la boîte se ferme dans le navigateur, et aucune requête n'est envoyée au serveur.

**Exercice 2** — L'expression `#{guichetVue.rendre(e)}` est évaluée pour la ligne du bouton cliqué : Faces retrouve la ligne de ce bouton dans le tableau, et passe le record `e` correspondant à la méthode.

**Mini-projet 5** — Un `p:commandButton` « Détail » qui recopie la ligne dans une propriété du bean (`action="#{guichetVue.choisir(e)}"`), met à jour le contenu d'un `p:dialog` et l'ouvre avec `oncomplete="PF('detail').show()"` (non exécuté).

## Chapitre 6

**Exercice 1** — Un `double` ne représente pas exactement les décimales : 0,1 + 0,2 n'y vaut pas 0,3. Pour de l'argent, on veut des centimes exacts : `BigDecimal`.

**Exercice 2** — 13,00 € : il ne reste que les retards d'Aminata Diallo (8,50 €) et d'Awa Koné (4,50 €). C'est vérifié par le test `unRetardRenduDisparait`.

**Mini-projet 6** — Trois `p:panel` dans une grille, chacun avec un nombre lu par une requête `count` dans `Accueil`, et un `h:link` vers `/retards` sur le troisième (non exécuté).

## Chapitre 7

**Exercice 1** — Pour qu'aucun test ne dépende d'un autre : un cookie de session, une vue gardée ou un message d'un test précédent pourraient changer le résultat.

**Exercice 2** — Juste après un clic, la réponse AJAX n'est pas encore arrivée : `count()` lirait l'ancien tableau, et le test échouerait (ou réussirait) selon la vitesse de la machine. `assertThat(…).hasCount(3)` réessaie jusqu'à ce que la condition soit vraie, ou jusqu'au délai maximal.

**Mini-projet 7** — Même structure que `FormulaireTest` : ouvrir `livre.xhtml?id=7`, remplir le code-barre, cliquer, vérifier le message d'erreur, puis un code valide et une ligne de plus dans `exemplaires` (non exécuté).

## Chapitre 8

**Exercice 1** — Pour qu'elles soient les mêmes partout : l'API du tome 2, les tests du tome 5 et l'écran appellent le même `ServiceEmprunt`. Un bean de page ne fait que traduire entre l'écran et le service.

**Exercice 2** — Le guichet, le catalogue en écriture (nouveau livre) et les retards, réservés aux bibliothécaires ; une page « Mes emprunts », filtrée sur le membre connecté, pour les membres.

**Mini-projet 8** — Un record de ligne, un bean `@ViewScoped`, `p:tag` pour l'état (`EN_ATTENTE`, `DISPONIBLE`…), et une méthode `@Transactional` qui crée une `Reservation` du tome 5 (non exécuté).

# Aide-mémoire : Facelets, EL et composants PrimeFaces {.annexe .b}

## Facelets et EL

| Écriture | Effet |
|---|---|
| `<ui:insert name="z"/>` / `<ui:define name="z">` | zone du gabarit / son contenu dans une page |
| `<ui:composition template="/gabarit.xhtml">` | une page qui utilise un gabarit |
| `#{bean.propriete}` | appelle `getPropriete()` (et `setPropriete()` dans un champ) |
| `#{objet.methode()}`, `#{bean.action(ligne)}` | appelle une méthode, avec des arguments |
| `#{a gt 7 ? 'x' : 'y'}` | comparaison (`gt`, `lt`, `eq`…) et condition |
| `rendered="#{…}"` | affiche le composant seulement si l'expression est vraie |

## Beans

| Annotation | Effet |
|---|---|
| `@Named` | utilisable dans les pages sous son nom |
| `@RequestScoped`, `@ViewScoped`, `@SessionScoped`, `@ApplicationScoped` | durée de vie |
| `@PostConstruct` | méthode appelée après la création du bean |
| `@Transactional` | la méthode s'exécute dans une transaction |
| `@FacesConverter(forClass = T.class)` | convertisseur appliqué à tout champ de type `T` |

## Composants utilisés

| Composant | Rôle |
|---|---|
| `p:menubar`, `p:menuitem` | menu |
| `p:panel`, `p:panelGrid` | panneau, grille de formulaire |
| `p:dataTable`, `p:column` | tableau (`paginator`, `sortBy`, `filterBy`) |
| `p:inputText`, `p:inputNumber`, `p:selectOneMenu` | champs |
| `p:commandButton` | bouton (`action`, `update`) |
| `p:ajax` | requête AJAX sur un événement d'un champ |
| `p:messages` | messages (erreurs, succès) |
| `p:confirm`, `p:confirmDialog` | confirmation |
| `p:tag` | étiquette colorée (`severity`) |
| `h:link` + `f:param` ; `f:viewParam`, `f:viewAction` | lien avec paramètre ; réception |
| `f:convertNumber`, `f:convertDateTime` | mise en forme |

## Playwright

| Écriture | Effet |
|---|---|
| `page.navigate(url)` | ouvrir une page |
| `page.locator("[id='f:c']")` | trouver un composant Faces |
| `.click()`, `.fill(t)`, `.pressSequentially(t)` | cliquer, remplir, taper touche par touche |
| `assertThat(loc).containsText(t)`, `.hasCount(n)`, `assertThat(page).hasURL(u)` | vérifier, en attendant |
| `page.screenshot(…)` | capture d'écran |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris, et tout le code a été écrit et testé pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 8 | Sudheer Jonna, Ramkumar Pillai, *PrimeFaces Blueprints*, Packt Publishing — composants PrimeFaces, formulaires, tableaux, AJAX et dialogues (édition ancienne : ce livre suit PrimeFaces 14). |
| 0 à 6 | Spécification *Jakarta Faces 4.0* — https://jakarta.ee/specifications/faces/4.0/ |
| 0 à 6 | Documentation et démonstrations de PrimeFaces — https://primefaces.github.io/primefaces/ et https://www.primefaces.org/showcase/ |
| 0 | Extension Quarkus PrimeFaces (Quarkiverse) — https://github.com/quarkiverse/quarkus-primefaces |
| 7 | Documentation de Playwright pour Java — https://playwright.dev/java/ |
| 0 à 8 | Les tomes précédents de la série : *SQL et Oracle* (base, vue, pénalité), *JPA approfondi* (entités, services), *UML et modélisation* (modèle), *Docker et Kubernetes* (déploiement). |
