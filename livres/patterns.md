% Design Patterns en Java
<style>
p.res { break-before: avoid; break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.file .hl { break-inside: auto; page-break-inside: auto; }
.hl pre { font-size: 8.1pt; line-height: 1.28; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.3pt; line-height: 1.23; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
figure.schema { margin: 2mm 0 4mm; }
figure.schema svg { max-height: 150mm; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projet</div>
  <div class="t">Design Patterns<br>en Java</div>
  <div class="s">Dix patrons pour un vrai besoin :<br>de la règle qui change à l'action que l'on annule</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Maven 3.9 · JUnit 5.11 · JaCoCo 0.8<br>Projet fil rouge : la bibliothèque, refactorisée sous tests</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce tome est le trente-deuxième de la série. Les tomes précédents ont construit la bibliothèque, l'ont testée, déployée, sécurisée, observée et mise en application. Le code est resté volontairement direct : un service, des collections, quelques règles. Ce tome ne rajoute pas une technologie. Il apprend à **nommer et déplacer les responsabilités** quand le code commence à résister.

Les **design patterns** ne sont pas des recettes à coller. Ce sont des solutions nommées à des problèmes récurrents, dans un contexte précis, avec des conséquences. Le fil rouge reste la bibliothèque : catégories d'adhérents, emprunts, retards, notifications, annulations. Chaque patron est introduit par un besoin réel, d'abord dans une version « avant » trop rigide, puis dans une version « propre » couverte par des tests. Aucun chapitre ne présente un catalogue théorique de vingt-trois figures.

Le projet est un programme Java 17 autonome : Maven, JUnit 5 et JaCoCo. Pas de serveur, pas de base de données, pas de conteneur. Cette sobriété est voulue : les frontières entre objets se voient mieux quand aucun cadre ne les masque.

<div class="box piege" markdown="1">
Des sorties réelles, pas des sorties idéales

Toutes les commandes du livre ont été exécutées sur l'atelier, et chaque bloc **Résultat** est leur sortie réelle : **58 tests** passent, la couverture atteint **87,7 %** des lignes (485/553), les dix démonstrations produisent les mêmes identifiants `E-1`, `E-2` parce que la campagne repart d'un compteur remis à zéro. Les durées Maven varient et ne sont pas reproduites.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven 3.9 et Git Bash pour les scripts. Python 3 sert à assembler le livre et à calculer la couverture, pas à exécuter le projet. Une connexion Internet est nécessaire au premier lancement, pour télécharger les dépendances Maven.
</div>

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="360" viewBox="0 0 800 360" role="img">
<defs>
<marker id="cp-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="cp-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="cp-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="cp-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="cp-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="cp-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="cp-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="cp-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="360.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="30.0" font-family="Segoe UI, Arial, sans-serif" font-size="16" fill="#0f3a5f" font-weight="700" text-anchor="middle">Dix patrons, quatre gestes</text><text x="400.0" y="49.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">Chaque patron répond à un besoin nommé du fil rouge, pas à un catalogue à réciter.</text><rect x="18.0" y="72.0" width="180.0" height="220.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.8"/><text x="108.0" y="98.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#c26a00" font-weight="700" text-anchor="middle">DÉCIDER</text><line x1="36.0" y1="110.0" x2="180.0" y2="110.0" stroke="#c26a00" stroke-width="1"/><rect x="32.0" y="119.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="108.0" y="137.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">Strategy</text><rect x="32.0" y="153.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="108.0" y="171.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">State</text><text x="108.0" y="270.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">la règle ou l'état varie</text><rect x="214.0" y="72.0" width="180.0" height="220.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="304.0" y="98.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#2f7ed8" font-weight="700" text-anchor="middle">CONSTRUIRE</text><line x1="232.0" y1="110.0" x2="376.0" y2="110.0" stroke="#2f7ed8" stroke-width="1"/><rect x="228.0" y="119.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="304.0" y="137.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">Builder</text><rect x="228.0" y="153.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="304.0" y="171.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">Factory Method</text><text x="304.0" y="270.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">l'objet est complexe ou choisi</text><rect x="410.0" y="72.0" width="180.0" height="220.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="500.0" y="98.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">RELIER</text><line x1="428.0" y1="110.0" x2="572.0" y2="110.0" stroke="#2e9b4f" stroke-width="1"/><rect x="424.0" y="119.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="500.0" y="137.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">Adapter</text><rect x="424.0" y="153.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="500.0" y="171.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">Decorator</text><rect x="424.0" y="187.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="500.0" y="205.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">Facade</text><text x="500.0" y="270.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">un tiers ou une contrainte gêne</text><rect x="606.0" y="72.0" width="180.0" height="220.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.8"/><text x="696.0" y="98.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#7b4bb3" font-weight="700" text-anchor="middle">COLLABORER</text><line x1="624.0" y1="110.0" x2="768.0" y2="110.0" stroke="#7b4bb3" stroke-width="1"/><rect x="620.0" y="119.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="696.0" y="137.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">Observer</text><rect x="620.0" y="153.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="696.0" y="171.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">Command</text><rect x="620.0" y="187.0" width="152.0" height="27.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="696.0" y="205.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#0f3a5f" font-weight="600" text-anchor="middle">Chain</text><text x="696.0" y="270.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">plusieurs objets coopèrent</text><rect x="18.0" y="308.0" width="764.0" height="34.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="400.0" y="328.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.2" fill="#0f3a5f" font-weight="600" text-anchor="middle">Le patron n'est pas le but : il est le nom court d'une solution déjà éprouvée.</text>
</svg><figcaption>Dix patrons, quatre gestes. Le besoin vient d'abord ; le nom du patron sert à parler, pas à impressionner.</figcaption></figure>

## Sommaire

<div class="toc">
<p class="tp-part">Voir le problème</p>
<p><span class="n">1</span>Un service qui sait tout</p>
<p class="tp-part">Décider et construire</p>
<p><span class="n">2</span>Stratégie : les règles de prêt</p>
<p><span class="n">3</span>Builder : construire sans se tromper</p>
<p><span class="n">4</span>Fabrique : choisir le bon message</p>
<p class="tp-part">Relier et habiller</p>
<p><span class="n">5</span>Adaptateur : brancher l'ancien catalogue</p>
<p><span class="n">6</span>Décorateur : ajouter sans empiler les classes</p>
<p class="tp-part">Faire collaborer</p>
<p><span class="n">7</span>Observateur : réagir sans se connaître</p>
<p><span class="n">8</span>Commande : exécuter et défaire</p>
<p><span class="n">9</span>État : les transitions d'un emprunt</p>
<p class="tp-part">Assembler</p>
<p><span class="n">10</span>Chaîne et façade : refuser puis assembler</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire : patrons, paquets, commandes</p>
<p><span class="n">C</span>Sources et provenance</p>
</div>

## Le projet fil rouge

Le projet est dans `code/bibliotheque-patterns`. Il compte **58 fichiers Java de production** et **12 classes de test** pour **58 tests**. Le paquet `avant` est conservé : il montre le point de départ et sert de repère, pas de modèle.

| Paquet | Contenu |
|---|---|
| `domaine` | `Livre`, `Membre`, `Emprunt`, `Emprunts`, les trois états et le contexte |
| `pret` | l'interface `ReglePret`, trois stratégies et la fabrique `ReglesPret` |
| `creation` | `EmpruntBuilder`, les notifications et leurs créateurs |
| `adaptateur` | `SourceLivres`, le catalogue mémoire et l'adaptateur de l'ancien service |
| `notification` | le canal, la console, la mémoire et les deux décorateurs |
| `evenements` | événements scellés, bus, journal, notificateur et `ServiceEmprunts` |
| `commandes` | `Commande`, deux commandes concrètes et `JournalCommandes` |
| `validation` | les maillons de la chaîne et `ChaineEmprunt` |
| `facade` | `BibliothequeFacade`, le point d'entrée qui assemble le tout |
| `Demo` | onze démonstrations exécutables, hors couverture |

</section>

# Un service qui sait tout {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Lire un service procédural et nommer ses points de rupture.
- Distinguer un patron d'une abstraction gratuite.
- Comprendre la démarche « avant / propre » du reste du livre.
- Exécuter l'atelier et voir les 58 tests de départ.
</div>

## Le besoin

La bibliothèque prête des livres à trois catégories d'adhérents. Un adulte garde un livre 21 jours, un étudiant 30 jours, un senior 45 jours. La pénalité par jour est respectivement de 0,15 €, 0,10 € et 0,05 €. Un adulte peut avoir trois emprunts en cours, un étudiant cinq, un senior quatre. Quand un livre est rendu en retard, la bibliothèque envoie un message.

Le service `GestionAvant` fait tout cela. Il stocke les livres, les membres et les emprunts dans des `Map`, puis prend ses décisions dans de grandes méthodes. Le scénario nominal fonctionne : on emprunte, on rend, la pénalité est calculée. C'est justement ce qui rend le problème intéressant. Un code qui ne marche pas se corrige vite ; un code qui marche mais qu'on n'ose plus toucher coûte plus cher.

```java
long actifs = emprunts.values().stream()
        .filter(e -> e.idMembre.equals(idMembre) && e.etat.equals("EN_COURS"))
        .count();
int maximum;
int duree;
switch (membre.categorie()) {
    case ADULTE:
        maximum = 3;
        duree = 21;
        break;
    case ETUDIANT:
        maximum = 5;
        duree = 30;
        break;
    case SENIOR:
        maximum = 4;
        duree = 45;
        break;
    default:
        throw new IllegalStateException("catégorie inconnue");
}
if (actifs >= maximum) {
    throw new IllegalStateException("limite de " + maximum + " emprunts atteinte");
}

EmpruntAvant emprunt = new EmpruntAvant();
emprunt.id = "E-" + (++compteur);
emprunt.isbn = isbn;
emprunt.idMembre = idMembre;
emprunt.debut = date;
emprunt.echeance = date.plusDays(duree);
emprunts.put(emprunt.id, emprunt);
System.out.println("Notification envoyée à " + membre.nom()
        + " : emprunt de " + livres.get(isbn).titre()
        + " jusqu'au " + emprunt.echeance);
```

La même catégorie est interrogée une seconde fois au moment du retour, pour trouver le tarif :

```java
if (date.isAfter(emprunt.echeance)) {
    emprunt.etat = "RENDU_EN_RETARD";
    long jours = ChronoUnit.DAYS.between(emprunt.echeance, date);
    CategorieAdherent categorie = membres.get(emprunt.idMembre).categorie();
    double tarif;
    switch (categorie) {
        case ADULTE:
            tarif = 0.15;
            break;
        case ETUDIANT:
            tarif = 0.10;
            break;
        case SENIOR:
            tarif = 0.05;
            break;
        default:
            throw new IllegalStateException("catégorie inconnue");
    }
```

## Ce que le service montre

```bash
demo avant
```

<p class="res">Résultat</p>

```text
== Version avant : un service qui sait tout ==
Notification envoyée à Alice : emprunt de Germinal jusqu'au 2026-11-23
Notification envoyée à Bilal : emprunt de Candide jusqu'au 2026-12-02
après deux emprunts : E-1=EN_COURS, E-2=EN_COURS
Notification envoyée à Alice : retard de 4 jours, pénalité de 0.60 €
après retour tardif : E-1=RENDU_EN_RETARD, pénalité=0.60 €
Rapport : E-1 RENDU_EN_RETARD (0.60 €) ; E-2 EN_COURS ; 
membre inactif refusé : membre inconnu ou inactif
défauts : switches dupliqués, notifications imprimées, état en chaîne, aucune annulation.
```

Le résultat est correct pour ce scénario. Les défauts sont ailleurs, dans ce que le code rend difficile :

- **Trois décisions, deux switches.** Ajouter une catégorie « enseignant » demanderait de modifier deux switches, le maximum, la durée et le tarif. Le compilateur ne signale aucun oubli : le `default` lève seulement à l'exécution.
- **La notification est imprimée.** Le service dépend de `System.out`. Pour tester le message, il faut capturer la console ; pour changer de canal, il faut modifier le métier.
- **L'état est une chaîne.** `"EN_COURS"`, `"RENDU"`, `"RENDU_EN_RETARD"` sont des conventions. Rien n'empêche d'appeler `rendre` deux fois ou de fabriquer un état inconnu.
- **Aucune annulation.** Une action est une suite d'instructions ; on ne peut pas l'empiler, la rejouer ou la défaire.
- **La pénalité est un `double`.** Le calcul monétaire flotte ; l'arrondi n'est pas décidé.
- **Une méthode fait trop de choses.** Vérifier, décider, créer, stocker et notifier dans le même bloc rend chaque test plus large que nécessaire.

```bash
echo "Décisions répétées dans le service d'avant :"
grep -n "switch (\|case ADULTE\|case ETUDIANT\|case SENIOR\|System.out.println(\"Notification" \
    src/main/java/fr/exemple/bibliotheque/patterns/avant/GestionAvant.java
```

<p class="res">Résultat</p>

```text
Décisions répétées dans le service d'avant :
61:        switch (membre.categorie()) {
62:            case ADULTE:
66:            case ETUDIANT:
70:            case SENIOR:
88:        System.out.println("Notification envoyée à " + membre.nom()
108:            switch (categorie) {
109:                case ADULTE:
112:                case ETUDIANT:
115:                case SENIOR:
122:            System.out.println("Notification envoyée à " + membres.get(emprunt.idMembre).nom()
127:            System.out.println("Notification envoyée à " + membres.get(emprunt.idMembre).nom()
```

## Patron ou sur-ingénierie ?

Un patron n'est pas une obligation de créer une interface. C'est une réponse nommée à un problème qui se répète. Trois questions évitent le catalogue :

1. **Le problème est-il nommé ?** « Les règles de prêt varient selon la catégorie » est un problème. « Il faudrait peut-être une interface » n'en est pas un.
2. **La variation est-elle réelle ?** Une seule implémentation, un seul cas d'usage : une classe suffit. Deux ou trois variantes qui changent ensemble justifient une frontière.
3. **Le coût est-il payé par un besoin ?** Un patron ajoute des fichiers et des indirections. Il doit rendre un changement plus sûr, un test plus petit ou une dépendance plus faible.

La règle de trois est un bon garde-fou : on factorise à la troisième répétition, pas à la première intuition. Dans ce tome, chaque patron apparaît après avoir montré le coût de son absence.

<div class="box clair" markdown="1">
Le vocabulaire minimal

Un **contexte** est l'objet qui utilise une abstraction. Une **stratégie** est une famille d'algorithmes interchangeables. Un **produit** est l'objet créé. Un **client** est le code qui assemble. Un **invocateur** déclenche une commande. Ces mots reviendront ; ils servent à discuter, pas à décorer.
</div>

## L'atelier

```bash
compiler
echo
echo "Répartition des sources de production :"
fichiers() {
    local n
    if [ -n "$2" ]; then
        n=$(find "$1" -maxdepth "$2" -name '*.java' | wc -l | tr -d ' ')
    else
        n=$(find "$1" -name '*.java' | wc -l | tr -d ' ')
    fi
    [ "$n" -eq 1 ] && echo "$n fichier" || echo "$n fichiers"
}
for paquet in avant domaine pret creation adaptateur notification evenements commandes validation facade; do
    echo "  $(printf '%-13s' "$paquet") $(fichiers "src/main/java/fr/exemple/bibliotheque/patterns/$paquet")"
done
echo "  $(printf '%-13s' 'racine') $(fichiers src/main/java/fr/exemple/bibliotheque/patterns 1)"
```

<p class="res">Résultat</p>

```text
compilation : OK (61 classes)

Répartition des sources de production :
  avant         1 fichier
  domaine       9 fichiers
  pret          5 fichiers
  creation      11 fichiers
  adaptateur    5 fichiers
  notification  5 fichiers
  evenements    9 fichiers
  commandes     4 fichiers
  validation    6 fichiers
  facade        1 fichier
  racine        2 fichiers
```

```bash
tests
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 58, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

<div class="box tp" markdown="1">
TP guidé — prendre la mesure

Depuis `code/bibliotheque-patterns`, lancez `./mvnw -q exec:java -Dexec.args="aide"`, puis `... -Dexec.args="avant"`. Modifiez la date de retour de `Donnees.RETOUR_EN_RETARD` au 24 novembre et relancez : la pénalité doit passer de 0,60 € à 0,15 €. Remettez la date initiale. Lancez `python executer.py ch01` et vérifiez que `sorties/ch01` contient les quatre sorties.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Listez les endroits où la catégorie `ADULTE` est mentionnée dans `GestionAvant`.
2. ★★ Ajoutez une catégorie `ENSEIGNANT` au service d'avant, sans changer le reste. Combien de `switch` avez-vous touchés ?
3. ★★★ Écrivez un test qui prouve qu'un second `rendre` sur le même emprunt est accepté par la version d'avant. Expliquez pourquoi c'est un défaut.
</div>

<div class="box projet" markdown="1">
Mini-projet

Sans refactoriser, écrivez dans un fichier `notes.md` les trois décisions qui, selon vous, changeront le plus souvent. Le reste du livre les traitera une par une. Gardez ce fichier : à la fin, comparez.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un code qui marche peut être difficile à changer : c'est le vrai point de départ.
- Un patron se justifie par un besoin nommé, pas par le désir d'utiliser un patron.
- La duplication des décisions, la notification couplée et l'état en chaîne sont trois symptômes distincts.
- Le projet garde la version `avant` : elle sert de témoin, pas de référence.
</div>

# Stratégie : les règles de prêt {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Remplacer un `switch` métier par une famille de stratégies.
- Faire porter chaque règle par une classe testable.
- Choisir l'implémentation à un seul endroit.
- Reconnaître les cas où une stratégie est inutile.
</div>

## Le besoin

La durée, la pénalité et le maximum d'emprunts dépendent de la catégorie. Ces trois valeurs changent ensemble : elles forment une **politique de prêt**. Le service d'avant les recalcule dans deux switches. Si la direction ajoute une catégorie ou modifie le tarif senior, il faut retrouver chaque endroit.

La stratégie consiste à extraire cette politique derrière une interface, puis à fournir une classe par catégorie. Le contexte ne connaît plus que le contrat ; il ne sait pas si l'adhérent est adulte, étudiant ou senior.

## Le contrat

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.pret;

import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.math.BigDecimal;

/** Une politique de prêt : trois décisions qui varient selon l'adhérent. */
public interface ReglePret {

    int dureeJours(Membre membre);

    BigDecimal penaliteParJour(Membre membre);

    int maximumEmprunts(Membre membre);

    String nom();
}
```
</div>

Chaque méthode répond à une question du métier. L'interface ne contient ni `switch`, ni catégorie, ni code de service. Elle pourrait être implémentée par une règle venue d'un fichier de configuration sans changer le contexte.

Une implémentation est volontairement simple :

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.pret;

import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.math.BigDecimal;

public final class RegleAdulte implements ReglePret {

    @Override
    public int dureeJours(Membre membre) {
        return 21;
    }

    @Override
    public BigDecimal penaliteParJour(Membre membre) {
        return new BigDecimal("0.15");
    }

    @Override
    public int maximumEmprunts(Membre membre) {
        return 3;
    }

    @Override
    public String nom() {
        return "adulte";
    }
}
```
</div>

Les deux autres suivent le même modèle. La classe `ReglesPret` centralise le choix :

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.pret;

import fr.exemple.bibliotheque.patterns.domaine.CategorieAdherent;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.util.EnumMap;
import java.util.Map;

/** Fabrique simple des stratégies : le seul endroit qui connaît les trois classes. */
public final class ReglesPret {

    private static final Map<CategorieAdherent, ReglePret> REGLES =
            new EnumMap<>(CategorieAdherent.class);

    static {
        REGLES.put(CategorieAdherent.ADULTE, new RegleAdulte());
        REGLES.put(CategorieAdherent.ETUDIANT, new RegleEtudiant());
        REGLES.put(CategorieAdherent.SENIOR, new RegleSenior());
    }

    private ReglesPret() {
    }

    public static ReglePret pour(Membre membre) {
        return pour(membre.categorie());
    }

    public static ReglePret pour(CategorieAdherent categorie) {
        ReglePret regle = REGLES.get(categorie);
        if (regle == null) {
            throw new IllegalArgumentException("catégorie sans règle : " + categorie);
        }
        return regle;
    }
}
```
</div>

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="390" viewBox="0 0 800 390" role="img">
<defs>
<marker id="st-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="st-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="st-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="st-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="st-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="st-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="st-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="st-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="390.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Stratégie : le client choisit une politique, pas un switch</text><rect x="30.0" y="72.0" width="190.0" height="110.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/><text x="125.0" y="96.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#0f3a5f" font-weight="700" text-anchor="middle">EmpruntBuilder</text><text x="125.0" y="116.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">construit l'emprunt</text><text x="125.0" y="134.0" font-family="Consolas, 'Courier New', monospace" font-size="7.6" fill="#1f2328" font-weight="400" text-anchor="middle">ReglesPret.pour(membre)</text><text x="125.0" y="151.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">duree + pénalité + max</text><rect x="295.0" y="72.0" width="210.0" height="110.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.9"/><text x="400.0" y="94.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#c26a00" font-weight="700" text-anchor="middle">« interface » ReglePret</text><line x1="312.0" y1="105.0" x2="488.0" y2="105.0" stroke="#c26a00" stroke-width="1"/><text x="400.0" y="125.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">dureeJours(membre)</text><text x="400.0" y="142.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">penaliteParJour(membre)</text><text x="400.0" y="159.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">maximumEmprunts(membre)</text><rect x="40.0" y="245.0" width="210.0" height="88.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/><text x="145.0" y="268.0" font-family="Consolas, 'Courier New', monospace" font-size="9.4" fill="#2e9b4f" font-weight="700" text-anchor="middle">RegleAdulte</text><text x="145.0" y="290.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#1f2328" font-weight="400" text-anchor="middle">21 j</text><text x="145.0" y="310.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">0,15 € / jour</text><line x1="145.0" y1="242.0" x2="400.0" y2="185.0" stroke="#2e9b4f" stroke-width="1.5" marker-end="url(#st-g)"/><rect x="290.0" y="245.0" width="210.0" height="88.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/><text x="395.0" y="268.0" font-family="Consolas, 'Courier New', monospace" font-size="9.4" fill="#2e9b4f" font-weight="700" text-anchor="middle">RegleEtudiant</text><text x="395.0" y="290.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#1f2328" font-weight="400" text-anchor="middle">30 j</text><text x="395.0" y="310.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">0,10 € / jour</text><line x1="395.0" y1="242.0" x2="400.0" y2="185.0" stroke="#2e9b4f" stroke-width="1.5" marker-end="url(#st-g)"/><rect x="540.0" y="245.0" width="210.0" height="88.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/><text x="645.0" y="268.0" font-family="Consolas, 'Courier New', monospace" font-size="9.4" fill="#2e9b4f" font-weight="700" text-anchor="middle">RegleSenior</text><text x="645.0" y="290.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#1f2328" font-weight="400" text-anchor="middle">45 j</text><text x="645.0" y="310.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">0,05 € / jour</text><line x1="645.0" y1="242.0" x2="400.0" y2="185.0" stroke="#2e9b4f" stroke-width="1.5" marker-end="url(#st-g)"/><line x1="222.0" y1="127.0" x2="293.0" y2="127.0" stroke="#0f3a5f" stroke-width="1.7" marker-end="url(#st-a)"/><rect x="560.0" y="72.0" width="210.0" height="110.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.7"/><text x="665.0" y="96.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#2f7ed8" font-weight="700" text-anchor="middle">ReglesPret</text><text x="665.0" y="116.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">EnumMap&lt;Categorie,</text><text x="665.0" y="132.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">  ReglePret&gt;</text><text x="665.0" y="154.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">le seul point qui choisit</text><line x1="560.0" y1="127.0" x2="507.0" y2="127.0" stroke="#2f7ed8" stroke-width="1.7" marker-end="url(#st-b)"/><text x="400.0" y="368.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#0f3a5f" font-weight="600" text-anchor="middle">Ajouter une catégorie = ajouter une classe et une entrée, sans toucher aux trois décisions.</text>
</svg><figcaption>Le contexte dépend de l'interface ; la fabrique est le seul endroit qui connaît les trois classes concrètes.</figcaption></figure>

## Le résultat

```bash
demo strategie
echo
echo "Le paquet pret :"
liste pret
```

<p class="res">Résultat</p>

```text
== Stratégie : une règle par catégorie ==
Alice  : règle adulte   | 21 jours | 0.15 €/jour | max 3 | 4 jours = 0.60 €
Bilal  : règle étudiant | 30 jours | 0.10 €/jour | max 5 | 4 jours = 0.40 €
Chloé  : règle senior   | 45 jours | 0.05 €/jour | max 4 | 4 jours = 0.20 €
échéances : E-A · Germinal · Alice · EN_COURS ; E-B · Candide · Bilal · EN_COURS ; E-C · Les Misérables · Chloé · EN_COURS

Le paquet pret :
pret/RegleAdulte.java
pret/RegleEtudiant.java
pret/ReglePret.java
pret/RegleSenior.java
pret/ReglesPret.java
```

Les trois catégories produisent trois jeux de valeurs. Le code appelant n'a plus besoin de connaître les nombres : il demande une politique et l'applique. Le test ciblé vérifie les trois dimensions séparément.

```bash
tests -Dtest=ReglesPretTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Ce que la stratégie change

- **Une seule raison de changer par classe.** Le tarif senior change dans `RegleSenior`, pas dans un service de 152 lignes.
- **Les tests deviennent des tests de règle.** On vérifie 21/30/45 jours, 0,15/0,10/0,05 € et 3/5/4 emprunts sans monter un catalogue.
- **Le choix est explicite.** `ReglesPret.pour(membre)` est le seul point qui traduit une catégorie en classe. Ajouter une catégorie, c'est ajouter une classe et une entrée dans la `EnumMap`.
- **Le contexte reste stable.** `EmpruntBuilder` reçoit un `ReglePret` et ne contient aucun `switch`.

La stratégie ne supprime pas tout choix : elle déplace le `switch` dans une fabrique, à un endroit unique et testable. C'est déjà une grande différence avec deux switches dispersés.

<div class="box piege" markdown="1">
Pièges

- **Une stratégie qui ne varie pas.** Si toutes les méthodes retournent les mêmes constantes, une classe de configuration suffit.
- **Un contexte qui inspecte la classe concrète.** `if (regle instanceof RegleSenior)` annule le bénéfice de l'interface.
- **Confondre stratégie et état.** La stratégie est choisie de l'extérieur et reste stable pendant l'opération ; l'état change de l'intérieur, au fil des événements.
- **Multiplier les interfaces pour un seul appel.** Une stratégie se justifie quand plusieurs algorithmes sont réellement interchangeables.
</div>

<div class="box tp" markdown="1">
TP guidé — une catégorie de plus

Ajoutez `ENSEIGNANT` à l'énumération, une classe `RegleEnseignant` (35 jours, 0,08 €/jour, 6 emprunts), une entrée dans `ReglesPret`, puis un test dans `ReglesPretTest`. Lancez `./mvnw test -Dtest=ReglesPretTest`. Vérifiez que ni `EmpruntBuilder` ni `Emprunt` n'ont changé.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Écrivez un test qui vérifie qu'un senior peut garder un livre 45 jours.
2. ★★ Refusez une catégorie nulle dans `ReglesPret.pour` avec un message explicite, puis testez-le.
3. ★★★ Ajoutez une règle « étudiant boursier » qui réutilise la durée de l'étudiant mais double le maximum. Faut-il une nouvelle classe ou une composition ? Justifiez.
</div>

<div class="box projet" markdown="1">
Mini-projet

Extrayez les trois nombres dans une énumération `PolitiqueAdherent` et faites implémenter `ReglePret` par cette énumération. Comparez le nombre de fichiers et la lisibilité avec la version à trois classes. Gardez la version qui rend le prochain changement le plus sûr.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une stratégie est une famille d'algorithmes derrière un contrat stable.
- La fabrique de stratégies est le seul endroit qui connaît les implémentations.
- Le contexte ne doit jamais inspecter la classe concrète.
- Stratégie : le client choisit ; État : l'objet change d'état tout seul.
</div>

# Builder : construire sans se tromper {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Reconnaître un constructeur à rallonge et ses arguments interchangeables.
- Construire un objet par étapes nommées.
- Refuser un objet incomplet au dernier moment.
- Distinguer un builder d'un simple setters multiples.
</div>

## Le besoin

Un emprunt a un identifiant, un livre, un membre, une date de début, une date de retour prévue et une règle. Certains champs sont obligatoires, d'autres ont une valeur par défaut. Un constructeur à six arguments rend l'appel fragile :

```java
new Emprunt("E-1", germinal, alice, date, date.plusDays(21), regle);
```

Rien n'empêche d'inverser deux dates ou de passer `null`. Le builder remplace cette liste par des étapes nommées : `pour`, `le`, `duree`, `identifiant`, puis `construire`. Les options absentes prennent leur valeur par défaut ; les règles sont vérifiées une seule fois, au moment où l'objet devient utilisable.

## Le builder

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import fr.exemple.bibliotheque.patterns.pret.ReglePret;
import fr.exemple.bibliotheque.patterns.pret.ReglesPret;
import java.time.LocalDate;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/** Construit un emprunt par étapes et refuse un objet incomplet. */
public final class EmpruntBuilder {

    private static final AtomicInteger COMPTEUR = new AtomicInteger();

    private final Livre livre;
    private final Membre membre;
    private LocalDate date = LocalDate.now();
    private Integer duree;
    private String id;

    private EmpruntBuilder(Livre livre, Membre membre) {
        this.livre = Objects.requireNonNull(livre, "livre");
        this.membre = Objects.requireNonNull(membre, "membre");
    }

    public static EmpruntBuilder pour(Livre livre, Membre membre) {
        return new EmpruntBuilder(livre, membre);
    }

    public static void reinitialiserCompteur() {
        COMPTEUR.set(0);
    }

    public EmpruntBuilder le(LocalDate date) {
        this.date = Objects.requireNonNull(date, "date");
        return this;
    }

    public EmpruntBuilder duree(int jours) {
        this.duree = jours;
        return this;
    }

    public EmpruntBuilder identifiant(String identifiant) {
        this.id = identifiant;
        return this;
    }

    public Emprunt construire() {
        if (!membre.actif()) {
            throw new IllegalStateException("le membre " + membre.id() + " est inactif");
        }
        ReglePret regle = ReglesPret.pour(membre);
        int jours = duree == null ? regle.dureeJours(membre) : duree;
        if (jours <= 0) {
            throw new IllegalArgumentException("la durée doit être positive");
        }
        String numero = id == null ? "E-" + COMPTEUR.incrementAndGet() : id;
        return new Emprunt(numero, livre, membre, date, date.plusDays(jours), regle);
    }
}
```
</div>

Le builder est **fluide** : chaque étape retourne `this`. Il est aussi **court** : il ne duplique pas les règles de l'emprunt, il les déclenche. `construire()` vérifie le membre, applique la durée de la stratégie si aucune durée n'est fournie, puis confie la validation finale au constructeur d'`Emprunt`.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="300" viewBox="0 0 800 300" role="img">
<defs>
<marker id="bd-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="bd-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="bd-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="bd-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="bd-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="bd-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="bd-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="bd-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="300.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="30.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Builder : les étapes obligatoires d'abord, les options ensuite</text><rect x="26.0" y="92.0" width="136.0" height="76.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.8"/><text x="94.0" y="121.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#1f2328" font-weight="600" text-anchor="middle">pour(livre, membre)</text><text x="94.0" y="143.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#0f3a5f" font-weight="400" text-anchor="middle">obligatoire</text><line x1="162.0" y1="130.0" x2="176.0" y2="130.0" stroke="#8a96a3" stroke-width="1.4" marker-end="url(#bd-y)"/><rect x="180.0" y="92.0" width="136.0" height="76.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.8"/><text x="248.0" y="121.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#1f2328" font-weight="600" text-anchor="middle">le(date)</text><text x="248.0" y="143.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#0f3a5f" font-weight="400" text-anchor="middle">obligatoire</text><line x1="316.0" y1="130.0" x2="330.0" y2="130.0" stroke="#8a96a3" stroke-width="1.4" marker-end="url(#bd-y)"/><rect x="334.0" y="92.0" width="136.0" height="76.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="402.0" y="121.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#1f2328" font-weight="600" text-anchor="middle">duree(7)</text><text x="402.0" y="143.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#2f7ed8" font-weight="400" text-anchor="middle">optionnel</text><line x1="470.0" y1="130.0" x2="484.0" y2="130.0" stroke="#8a96a3" stroke-width="1.4" marker-end="url(#bd-y)"/><rect x="488.0" y="92.0" width="136.0" height="76.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="556.0" y="121.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#1f2328" font-weight="600" text-anchor="middle">identifiant("E-1")</text><text x="556.0" y="143.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#2f7ed8" font-weight="400" text-anchor="middle">optionnel</text><line x1="624.0" y1="130.0" x2="638.0" y2="130.0" stroke="#8a96a3" stroke-width="1.4" marker-end="url(#bd-y)"/><rect x="642.0" y="92.0" width="136.0" height="76.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="710.0" y="121.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#1f2328" font-weight="600" text-anchor="middle">construire()</text><text x="710.0" y="143.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#2e9b4f" font-weight="400" text-anchor="middle">tout est vérifié</text><rect x="250.0" y="210.0" width="300.0" height="52.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.8"/><text x="400.0" y="232.0" font-family="Consolas, 'Courier New', monospace" font-size="10.4" fill="#c26a00" font-weight="700" text-anchor="middle">Emprunt</text><text x="400.0" y="251.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">id, livre, membre, dates, règle, état</text><line x1="632.0" y1="168.0" x2="470.0" y2="208.0" stroke="#c26a00" stroke-width="1.6" marker-end="url(#bd-o)"/><text x="400.0" y="286.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">Un constructeur à rallonge rend les arguments interchangeables ; le builder nomme chaque choix.</text>
</svg><figcaption>Les étapes obligatoires viennent d'abord ; les options ont une valeur par défaut ; la validation est concentrée à la fin.</figcaption></figure>

## Le résultat

```bash
demo builder
echo
echo "Les appels du builder :"
grep -n "public EmpruntBuilder \|public Emprunt construire\|static EmpruntBuilder pour" \
    src/main/java/fr/exemple/bibliotheque/patterns/creation/EmpruntBuilder.java
```

<p class="res">Résultat</p>

```text
== Builder : un emprunt complet, sans constructeur à rallonge ==
standard : E-1 · Germinal · Alice · EN_COURS | échéance 2026-11-23
sur mesure : E-PROMO · Candide · Bilal · EN_COURS | échéance 2026-11-09
refus : le membre A-4 est inactif
refus : la durée doit être positive

Les appels du builder :
28:    public static EmpruntBuilder pour(Livre livre, Membre membre) {
36:    public EmpruntBuilder le(LocalDate date) {
41:    public EmpruntBuilder duree(int jours) {
46:    public EmpruntBuilder identifiant(String identifiant) {
51:    public Emprunt construire() {
```

L'identifiant par défaut est `E-1` parce que le compteur est remis à zéro au début de chaque démonstration. Le builder accepte un identifiant explicite pour les scénarios de test ou d'import. Une durée nulle est refusée avant de créer l'objet.

```bash
tests -Dtest=EmpruntBuilderTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Ce que le builder change

- **Les arguments ont un nom.** `duree(7)` ne peut pas être confondu avec `identifiant("E-PROMO")`.
- **Les options sont explicites.** Une durée absente signifie « applique la règle », pas « zéro ».
- **La validation est unique.** Le builder ne crée pas d'objet à moitié valide ; il échoue avant.
- **Le constructeur reste simple.** `Emprunt` n'a pas besoin de connaître les valeurs par défaut du métier.

<div class="box piege" markdown="1">
Pièges

- **Réutiliser un builder.** Un builder est un objet de construction à usage unique. Le réutiliser après `construire()` peut produire des objets qui partagent un état inattendu.
- **Cacher des effets de bord.** `construire()` ne doit pas enregistrer l'emprunt dans un dépôt : il construit, un service enregistre.
- **Builder pour un objet à deux champs.** Un constructeur classique est plus clair ; le builder se justifie par le nombre d'options ou les contraintes.
- **Setters publics à la place du builder.** Les setters laissent l'objet incomplet et modifiable ; le builder garde l'objet final stable.
</div>

<div class="box tp" markdown="1">
TP guidé — une option de plus

Ajoutez une méthode `prolonger(int jours)` au builder qui décale la date de retour prévue. Écrivez deux tests : un pour le décalage normal, un pour une prolongation négative refusée. Vérifiez que `EmpruntBuilderTest` passe.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Construisez un emprunt de 14 jours avec l'identifiant `E-14` et vérifiez l'échéance.
2. ★★ Refusez une date nulle dans `le(date)` avec un message précis.
3. ★★★ Proposez un builder pour `Livre` (ISBN, titre, auteur, genre optionnel). Le builder est-il justifié ? Comparez avec le record actuel.
</div>

<div class="box projet" markdown="1">
Mini-projet

Écrivez un petit `GenerateurEmprunts` qui lit des lignes `isbn;idMembre;date;duree` et utilise le builder. Une ligne invalide doit être signalée avec son numéro, sans arrêter les autres. Le générateur ne doit pas connaître les règles de prêt : il les laisse au builder.
</div>

<div class="box retenir" markdown="1">
À retenir

- Le builder nomme les arguments et rend les options explicites.
- La validation finale est le seul point de création d'un objet valide.
- Un builder ne remplace pas un dépôt : il construit, il n'enregistre pas.
- Le builder se justifie par la complexité de construction, pas par la mode.
</div>

# Fabrique : choisir le bon message {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Séparer le choix d'une classe de sa construction.
- Utiliser une méthode fabrique et un registre.
- Ajouter un type de notification sans toucher au service.
- Éviter les factories qui ne font que déplacer un `switch`.
</div>

## Le besoin

La bibliothèque envoie trois messages : une confirmation d'emprunt, un rappel de retard et un reçu de retour. Le message dépend de l'emprunt et de la date. Si le service construit lui-même les textes, il connaît les formats, les pluriels et les règles d'arrondi. Chaque nouveau message ajoute un `if` dans le service.

La fabrique déplace la création dans des **créateurs**. Le service demande une notification d'un type donné ; il ne sait pas quelle classe sera instanciée.

## Le créateur

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Le créateur : la méthode {@code produire} fixe le contrôle commun,
 * la méthode fabrique {@code creer} choisit la classe concrète.
 */
public abstract class CreateurNotification {

    public final Notification produire(Emprunt emprunt, LocalDate date) {
        Objects.requireNonNull(emprunt, "emprunt");
        Objects.requireNonNull(date, "date");
        Notification notification = creer(emprunt, date);
        if (notification == null) {
            throw new IllegalStateException("le créateur n'a rien produit");
        }
        return notification;
    }

    protected abstract Notification creer(Emprunt emprunt, LocalDate date);
}
```
</div>

La méthode `produire` est `final` : elle fixe le contrôle commun (arguments non nuls, résultat non nul). La méthode `creer` est la **méthode fabrique**, redéfinie par chaque créateur.

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.time.LocalDate;

public final class CreateurRappel extends CreateurNotification {

    @Override
    protected Notification creer(Emprunt emprunt, LocalDate date) {
        return new RappelRetard(emprunt, date);
    }
}
```
</div>

Le registre associe un type à un créateur :

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

/** Le registre qui choisit un créateur sans exposer les classes concrètes. */
public final class FabriqueNotifications {

    private final Map<TypeNotification, CreateurNotification> createurs =
            new EnumMap<>(TypeNotification.class);

    public FabriqueNotifications() {
        createurs.put(TypeNotification.CONFIRMATION, new CreateurConfirmation());
        createurs.put(TypeNotification.RAPPEL, new CreateurRappel());
        createurs.put(TypeNotification.RETOUR, new CreateurRetour());
    }

    public Notification creer(TypeNotification type, Emprunt emprunt, LocalDate date) {
        CreateurNotification createur = createurs.get(type);
        if (createur == null) {
            throw new IllegalArgumentException("type sans créateur : " + type);
        }
        return createur.produire(emprunt, date);
    }
}
```
</div>

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="400" viewBox="0 0 800 400" role="img">
<defs>
<marker id="fb-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="fb-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="fb-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="fb-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="fb-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="fb-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="fb-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="fb-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Fabrique : le registre choisit, le créateur construit</text><rect x="30.0" y="85.0" width="180.0" height="120.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/><text x="120.0" y="108.0" font-family="Consolas, 'Courier New', monospace" font-size="9.6" fill="#0f3a5f" font-weight="700" text-anchor="middle">FabriqueNotifications</text><text x="120.0" y="128.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">EnumMap&lt;Type,</text><text x="120.0" y="144.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">  Createur&gt;</text><text x="120.0" y="172.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">creer(type, emprunt, date)</text><rect x="292.0" y="85.0" width="210.0" height="120.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.9"/><text x="397.0" y="107.0" font-family="Consolas, 'Courier New', monospace" font-size="9.4" fill="#c26a00" font-weight="700" text-anchor="middle">CreateurNotification</text><text x="397.0" y="126.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#c26a00" font-weight="400" text-anchor="middle">« abstrait »</text><line x1="312.0" y1="136.0" x2="482.0" y2="136.0" stroke="#c26a00" stroke-width="1"/><text x="397.0" y="158.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">produire() final</text><text x="397.0" y="176.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">creer() abstrait</text><line x1="210.0" y1="145.0" x2="290.0" y2="145.0" stroke="#c26a00" stroke-width="1.7" marker-end="url(#fb-o)"/><rect x="560.0" y="52.0" width="210.0" height="58.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="665.0" y="74.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#2e9b4f" font-weight="700" text-anchor="middle">CreateurConfirmation</text><text x="665.0" y="93.0" font-family="Consolas, 'Courier New', monospace" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">→ ConfirmationEmprunt</text><line x1="502.0" y1="145.0" x2="558.0" y2="81.0" stroke="#2e9b4f" stroke-width="1.4" marker-end="url(#fb-g)"/><rect x="560.0" y="128.0" width="210.0" height="58.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="665.0" y="150.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#2e9b4f" font-weight="700" text-anchor="middle">CreateurRappel</text><text x="665.0" y="169.0" font-family="Consolas, 'Courier New', monospace" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">→ RappelRetard</text><line x1="502.0" y1="145.0" x2="558.0" y2="157.0" stroke="#2e9b4f" stroke-width="1.4" marker-end="url(#fb-g)"/><rect x="560.0" y="204.0" width="210.0" height="58.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="665.0" y="226.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#2e9b4f" font-weight="700" text-anchor="middle">CreateurRetour</text><text x="665.0" y="245.0" font-family="Consolas, 'Courier New', monospace" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">→ RetourEnregistre</text><line x1="502.0" y1="145.0" x2="558.0" y2="233.0" stroke="#2e9b4f" stroke-width="1.4" marker-end="url(#fb-g)"/><rect x="30.0" y="282.0" width="740.0" height="52.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="400.0" y="304.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#0f3a5f" font-weight="700" text-anchor="middle">Notification</text><text x="400.0" y="322.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">sujet() + message() : le canal d'envoi ne connaît que ce contrat.</text><text x="400.0" y="368.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#0f3a5f" font-weight="600" text-anchor="middle">La fabrique ne supprime pas le choix : elle le déplace à un seul endroit et le rend testable.</text>
</svg><figcaption>La fabrique ne construit pas les messages elle-même : elle choisit un créateur, qui choisit une classe concrète.</figcaption></figure>

## Le résultat

```bash
demo fabrique
echo
echo "Le paquet creation :"
liste creation
```

<p class="res">Résultat</p>

```text
== Fabrique : chaque type de message a son créateur ==
confirmation : Emprunt enregistré
  Emprunt E-1 : Germinal pour Alice, retour prévu le 2026-11-23.
rappel : Retour en retard
  L'emprunt E-1 (Germinal) est en retard de 4 jour(s).
retour : Retour enregistré
  L'emprunt E-1 (Germinal) est rendu le 2026-11-27. Pénalité : 0.60 €.

Le paquet creation :
creation/ConfirmationEmprunt.java
creation/CreateurConfirmation.java
creation/CreateurNotification.java
creation/CreateurRappel.java
creation/CreateurRetour.java
creation/EmpruntBuilder.java
creation/FabriqueNotifications.java
creation/Notification.java
creation/RappelRetard.java
creation/RetourEnregistre.java
creation/TypeNotification.java
```

Le message de rappel utilise la date passée en paramètre, jamais `LocalDate.now()`. C'est une décision de conception : une notification doit être reproductible en test. Le message de retour n'affiche la pénalité que si elle est positive.

```bash
tests -Dtest=FabriqueNotificationsTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Ce que la fabrique change

- **Le service ne connaît plus les classes concrètes.** Il manipule `Notification`, pas `ConfirmationEmprunt`.
- **Le contrôle commun est centralisé.** `produire` vérifie les arguments et le résultat ; les créateurs ne dupliquent pas ces contrôles.
- **Le registre rend l'ajout visible.** Un nouveau type apparaît dans l'énumération et dans la `EnumMap`.
- **Les tests ciblent un créateur.** On peut tester le rappel sans passer par le service ni par le canal d'envoi.

<div class="box piege" markdown="1">
Pièges

- **Une fabrique qui ne produit qu'une classe.** Si le type ne change jamais, un constructeur suffit.
- **Des produits sans contrat commun.** Si les notifications n'ont ni `sujet` ni `message`, le client doit revenir aux `instanceof`.
- **Une fabrique qui fait le métier.** Elle choisit et construit ; elle n'envoie pas, ne calcule pas la pénalité et ne stocke rien.
- **Confondre fabrique et Abstract Factory.** Ici, une seule famille de produits (les notifications) ; l'Abstract Factory serait prématurée.
</div>

<div class="box tp" markdown="1">
TP guidé — un message de bienvenue

Ajoutez `TypeNotification.BIENVENUE`, une classe `Bienvenue` qui prend un `Membre`, et un créateur adapté. Le problème : `FabriqueNotifications.creer` reçoit un `Emprunt`. Faut-il changer la signature, créer une seconde fabrique ou passer un contexte plus large ? Choisissez la solution la plus petite et testez-la.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez que le message de confirmation contient le titre et la date de retour prévue.
2. ★★ Rendez le registre extensible par une méthode `enregistrer(TypeNotification, CreateurNotification)` et testez un type personnalisé.
3. ★★★ Comparez une fabrique statique, un `switch` dans une méthode et le registre actuel. Donnez un avantage et un coût de chaque solution.
</div>

<div class="box projet" markdown="1">
Mini-projet

Ajoutez un type `RELANCE` pour un emprunt très en retard, avec un texte différent. Le créateur ne doit pas connaître le canal. Écrivez un test qui vérifie le texte et un autre qui vérifie qu'un type inconnu échoue proprement.
</div>

<div class="box retenir" markdown="1">
À retenir

- La méthode fabrique choisit la classe concrète ; le client choisit le type.
- Un registre remplace une chaîne de `if` par une table unique.
- Une notification doit recevoir ses dates, pas les lire de l'horloge globale.
- Une fabrique ne fait ni métier ni envoi.
</div>

# Adaptateur : brancher l'ancien catalogue {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Faire collaborer deux interfaces incompatibles sans modifier l'ancien code.
- Traduire les types, les erreurs et les formats.
- Garder l'interface du nouveau code stable.
- Reconnaître une abstraction qui fuit.
</div>

## Le besoin

La bibliothèque possède un ancien service de catalogue. Il stocke des lignes `isbn|titre|auteur`, renvoie des tableaux de chaînes et lève `CatalogueLegacyException` quand un ISBN est absent. Le nouveau code attend une interface propre : `Optional<Livre>` et une liste de livres. Réécrire l'ancien service serait risqué ; le modifier pour qu'il dépende du nouveau modèle serait pire.

L'adaptateur se place entre les deux. Il implémente l'interface attendue et traduit les appels vers l'ancien service. Le nouveau code ne voit ni les lignes ni l'exception propriétaire.

## L'interface attendue

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.adaptateur;

import fr.exemple.bibliotheque.patterns.domaine.Livre;
import java.util.List;
import java.util.Optional;

/** Ce que le reste du programme attend d'un catalogue. */
public interface SourceLivres {

    Optional<Livre> parIsbn(String isbn);

    List<Livre> tous();
}
```
</div>

L'adaptateur est une classe ordinaire qui **possède** l'ancien service :

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.adaptateur;

import fr.exemple.bibliotheque.patterns.domaine.Livre;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Traduit l'ancien catalogue vers l'interface SourceLivres du nouveau code. */
public final class AdaptateurCatalogueLegacy implements SourceLivres {

    private final ServiceCatalogueLegacy legacy;

    public AdaptateurCatalogueLegacy(ServiceCatalogueLegacy legacy) {
        this.legacy = legacy;
    }

    @Override
    public Optional<Livre> parIsbn(String isbn) {
        try {
            return Optional.of(convertir(legacy.chercher(isbn)));
        } catch (CatalogueLegacyException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Livre> tous() {
        List<Livre> resultat = new ArrayList<>();
        for (String ligne : legacy.lignes()) {
            try {
                resultat.add(convertir(ligne));
            } catch (IllegalArgumentException e) {
                // Une ligne corrompue ne doit pas empêcher de lire les autres.
            }
        }
        return List.copyOf(resultat);
    }

    private Livre convertir(String ligne) {
        String[] champs = ligne.split("\\|", -1);
        if (champs.length != 3) {
            throw new IllegalArgumentException("format legacy inattendu : " + ligne);
        }
        return new Livre(champs[0], champs[1], champs[2]);
    }
}
```
</div>

L'ancien service reste inchangé :

```java
    public String chercher(String isbn) {
        return lignes.stream()
                .filter(l -> l.startsWith(isbn + "|"))
                .findFirst()
                .orElseThrow(() -> new CatalogueLegacyException(
                        "ISBN absent du catalogue : " + isbn));
    }

    public List<String> lignes() {
        return List.copyOf(lignes);
    }
}
```

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="340" viewBox="0 0 800 340" role="img">
<defs>
<marker id="ad-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ad-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ad-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ad-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ad-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ad-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ad-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="ad-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="340.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="30.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Adaptateur : la nouvelle interface, l'ancien service</text><rect x="25.0" y="105.0" width="170.0" height="100.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/><text x="110.0" y="130.0" font-family="Consolas, 'Courier New', monospace" font-size="9.6" fill="#0f3a5f" font-weight="700" text-anchor="middle">ServiceEmprunts</text><text x="110.0" y="151.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">parle SourceLivres</text><text x="110.0" y="171.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">sans connaître l'ancien</text><rect x="280.0" y="95.0" width="220.0" height="120.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.9"/><text x="390.0" y="118.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.2" fill="#c26a00" font-weight="700" text-anchor="middle">« interface » SourceLivres</text><line x1="298.0" y1="128.0" x2="482.0" y2="128.0" stroke="#c26a00" stroke-width="1"/><text x="390.0" y="150.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">parIsbn(isbn)</text><text x="390.0" y="168.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">tous()</text><text x="390.0" y="192.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">Optional&lt;Livre&gt;</text><rect x="285.0" y="250.0" width="210.0" height="62.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="390.0" y="274.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#2e9b4f" font-weight="700" text-anchor="middle">AdaptateurCatalogueLegacy</text><text x="390.0" y="293.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">traduit et attrape l'exception</text><rect x="590.0" y="250.0" width="185.0" height="62.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.7"/><text x="682.0" y="274.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#d9472b" font-weight="700" text-anchor="middle">ServiceCatalogueLegacy</text><text x="682.0" y="293.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">String[] + exception</text><line x1="195.0" y1="150.0" x2="278.0" y2="150.0" stroke="#0f3a5f" stroke-width="1.7" marker-end="url(#ad-a)"/><line x1="390.0" y1="215.0" x2="390.0" y2="248.0" stroke="#2e9b4f" stroke-width="1.6" marker-end="url(#ad-g)"/><line x1="495.0" y1="281.0" x2="588.0" y2="281.0" stroke="#d9472b" stroke-width="1.6" marker-end="url(#ad-r)"/><text x="542.0" y="269.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#d9472b" font-weight="400" text-anchor="middle">appelle</text><text x="400.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">L'adaptateur est un traducteur : il ne change ni le métier ni le service ancien.</text>
</svg><figcaption>L'adaptateur traduit l'interface attendue vers l'ancien service ; aucune des deux parties ne connaît l'autre.</figcaption></figure>

## Le résultat

```bash
demo adaptateur
echo
echo "Le paquet adaptateur :"
liste adaptateur
```

<p class="res">Résultat</p>

```text
== Adaptateur : l'ancien catalogue vu par l'interface neuve ==
brut legacy : 9782070412153|Germinal|Émile Zola
adapté      : Germinal — Émile Zola
absent      : true
lisibles    : 2 sur 3 lignes, sans lever d'exception
l'ancien service lève : CatalogueLegacyException — ISBN absent du catalogue : 0000000000000

Le paquet adaptateur :
adaptateur/AdaptateurCatalogueLegacy.java
adaptateur/CatalogueEnMemoire.java
adaptateur/CatalogueLegacyException.java
adaptateur/ServiceCatalogueLegacy.java
adaptateur/SourceLivres.java
```

Deux livres sur trois lignes sont lisibles : la ligne corrompue est ignorée, les autres restent disponibles. L'absence d'un ISBN devient `Optional.empty()` ; l'exception propriétaire ne traverse plus la frontière. C'est le rôle de l'adaptateur : **traduire**, pas masquer un problème de données.

```bash
tests -Dtest=AdaptateurCatalogueTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Ce que l'adaptateur change

- **Le nouveau code dépend d'une interface stable.** `ServiceEmprunts` ne connaît que `SourceLivres`.
- **L'ancien service reste intact.** On peut le remplacer ou le supprimer plus tard sans toucher au domaine.
- **Les erreurs sont traduites.** Une exception propriétaire devient une absence, une ligne corrompue est ignorée.
- **Le format est confiné.** La connaissance du séparateur `|` ne sort pas de l'adaptateur.

<div class="box piege" markdown="1">
Pièges

- **Laisser fuir le type ancien.** Si `SourceLivres` retourne `String[]`, ce n'est plus une adaptation.
- **Attraper toutes les exceptions.** `catch (Exception e)` masquerait une panne de connexion ou un bug. Ici, seule l'absence est traduite.
- **Adapter sans tester les données sales.** Une ligne corrompue, un ISBN vide ou un doublon doivent avoir un comportement décidé.
- **Modifier l'ancien service pour l'adapter.** Si on possède le service, on peut le changer ; sinon, l'adaptateur est la bonne frontière.
</div>

<div class="box tp" markdown="1">
TP guidé — un champ de plus

L'ancien service ajoute une quatrième colonne `année`. Modifiez l'adaptateur pour la lire et ignorez les lignes qui n'ont pas quatre champs. Mettez à jour les tests et vérifiez que `Livre` accepte l'année sans casser les appels existants.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez que `parIsbn` retourne un `Optional` vide pour un ISBN inconnu.
2. ★★ Ajoutez un test où deux lignes ont le même ISBN ; décidez laquelle gagne et documentez le choix.
3. ★★★ Écrivez un adaptateur inverse qui expose l'ancien service sous forme de `SourceLivres` en mémoire, sans passer par des chaînes. Quels types faut-il traduire ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Branchez `AdaptateurCatalogueLegacy` dans `ServiceEmprunts` à la place de `CatalogueEnMemoire`. Créez un test de bout en bout qui emprunte un livre venu de l'ancien catalogue. L'adaptateur doit rester le seul endroit qui connaît le format legacy.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un adaptateur traduit une interface en une autre, sans modifier les deux côtés.
- Il traduit aussi les erreurs et les formats, pas seulement les méthodes.
- L'interface attendue ne doit pas laisser fuir les types de l'ancien monde.
- Adapter est une frontière ; un `catch` trop large n'est pas une traduction.
</div>

# Décorateur : ajouter sans empiler les classes {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Ajouter des responsabilités à un objet sans créer une sous-classe par combinaison.
- Composer des décorateurs dans un ordre choisi.
- Distinguer décorateur, proxy et composite.
- Tester la composition sans dépendre de la console.
</div>

## Le besoin

La bibliothèque doit envoyer des notifications. Aujourd'hui, elle écrit sur la console. Demain, elle voudra horodater le sujet, conserver une trace d'audit, puis envoyer par un autre canal. Créer une sous-classe par combinaison donnerait `ConsoleHorodatee`, `ConsoleAuditee`, `ConsoleHorodateeAuditee`, etc. Chaque nouveau besoin multiplie les classes.

Le décorateur enveloppe un objet qui implémente la même interface. Il ajoute un comportement, puis délègue au suivant. La composition remplace l'héritage.

## Le contrat et les décorateurs

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.notification;

/** Le canal d'envoi minimal : tout décorateur implémente la même opération. */
public interface Notificateur {

    void envoyer(String destinataire, String sujet, String message);
}
```
</div>

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.notification;

import java.time.LocalDate;

/** Décorateur : date le sujet, puis délègue au canal suivant. */
public final class NotificateurHorodate implements Notificateur {

    private final Notificateur suivant;
    private final LocalDate date;

    public NotificateurHorodate(Notificateur suivant, LocalDate date) {
        this.suivant = suivant;
        this.date = date;
    }

    @Override
    public void envoyer(String destinataire, String sujet, String message) {
        suivant.envoyer(destinataire, "[" + date + "] " + sujet, message);
    }
}
```
</div>

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.notification;

import java.util.ArrayList;
import java.util.List;

/** Décorateur : conserve une trace de chaque envoi sans changer le canal. */
public final class NotificateurAudit implements Notificateur {

    private final Notificateur suivant;
    private final List<String> journal = new ArrayList<>();

    public NotificateurAudit(Notificateur suivant) {
        this.suivant = suivant;
    }

    @Override
    public void envoyer(String destinataire, String sujet, String message) {
        journal.add(destinataire + " | " + sujet);
        suivant.envoyer(destinataire, sujet, message);
    }

    public List<String> journal() {
        return List.copyOf(journal);
    }
}
```
</div>

Le canal de base et le canal mémoire sont deux implémentations concrètes :

```java
public final class NotificateurMemoire implements Notificateur {

    private final List<String> envois = new ArrayList<>();

    @Override
    public void envoyer(String destinataire, String sujet, String message) {
        envois.add(destinataire + " | " + sujet + " | " + message);
    }

    public List<String> envois() {
        return List.copyOf(envois);
    }
}
```

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="340" viewBox="0 0 800 340" role="img">
<defs>
<marker id="dc-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="dc-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="dc-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="dc-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="dc-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="dc-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="dc-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="dc-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="340.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="30.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Décorateur : le même contrat, empilé autour d'un canal</text><rect x="285.0" y="58.0" width="230.0" height="54.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.8"/><text x="400.0" y="80.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.6" fill="#0f3a5f" font-weight="700" text-anchor="middle">« interface » Notificateur</text><text x="400.0" y="98.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">envoyer(destinataire, sujet, message)</text><rect x="35.0" y="145.0" width="220.0" height="94.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="145.0" y="169.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#2e9b4f" font-weight="700" text-anchor="middle">NotificateurConsole</text><text x="145.0" y="190.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">canal de base</text><text x="145.0" y="213.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#1f2328" font-weight="400" text-anchor="middle">implémente Notificateur</text><line x1="145.0" y1="142.0" x2="400.0" y2="115.0" stroke="#2e9b4f" stroke-width="1.4" stroke-dasharray="5 4" marker-end="url(#dc-g)"/><line x1="255.0" y1="192.0" x2="285.0" y2="192.0" stroke="#8a96a3" stroke-width="1.6" marker-end="url(#dc-y)"/><text x="270.0" y="181.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.2" fill="#8a96a3" font-weight="400" text-anchor="middle">délègue</text><rect x="290.0" y="145.0" width="220.0" height="94.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="400.0" y="169.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#2f7ed8" font-weight="700" text-anchor="middle">NotificateurHorodate</text><text x="400.0" y="190.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">ajoute la date</text><text x="400.0" y="213.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#1f2328" font-weight="400" text-anchor="middle">implémente Notificateur</text><line x1="400.0" y1="142.0" x2="400.0" y2="115.0" stroke="#2f7ed8" stroke-width="1.4" stroke-dasharray="5 4" marker-end="url(#dc-b)"/><line x1="510.0" y1="192.0" x2="540.0" y2="192.0" stroke="#8a96a3" stroke-width="1.6" marker-end="url(#dc-y)"/><text x="525.0" y="181.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.2" fill="#8a96a3" font-weight="400" text-anchor="middle">délègue</text><rect x="545.0" y="145.0" width="220.0" height="94.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.8"/><text x="655.0" y="169.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#7b4bb3" font-weight="700" text-anchor="middle">NotificateurAudit</text><text x="655.0" y="190.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">ajoute une trace</text><text x="655.0" y="213.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#1f2328" font-weight="400" text-anchor="middle">implémente Notificateur</text><line x1="655.0" y1="142.0" x2="400.0" y2="115.0" stroke="#7b4bb3" stroke-width="1.4" stroke-dasharray="5 4" marker-end="url(#dc-p)"/><rect x="35.0" y="270.0" width="730.0" height="38.0" rx="5" fill="#e6eef6" stroke="#e6eef6" stroke-width="0"/><text x="400.0" y="294.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#0f3a5f" font-weight="600" text-anchor="middle">audit( horodate( console ) ) : l'ordre se lit dans la composition.</text><text x="400.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">Chaque décorateur ajoute une responsabilité sans créer une sous-classe par combinaison.</text>
</svg><figcaption>Chaque décorateur implémente le même contrat et possède un suivant. La composition se lit de l'extérieur vers l'intérieur.</figcaption></figure>

## Le résultat

```bash
demo decorateur
echo
echo "Le paquet notification :"
liste notification
```

<p class="res">Résultat</p>

```text
== Décorateur : date et audit autour du même canal ==
message reçu : Alice | [2026-11-27] Retour en retard | 4 jours de retard.
journal      : Alice | Retour en retard
Bilal — [2026-11-27] Retour en retard : Le livre est attendu.
même décorateur, autre canal : console ci-dessus.

Le paquet notification :
notification/Notificateur.java
notification/NotificateurAudit.java
notification/NotificateurConsole.java
notification/NotificateurHorodate.java
notification/NotificateurMemoire.java
```

L'audit voit le sujet **avant** l'horodatage, car il est à l'extérieur de la pile. Le message reçu par la mémoire contient la date, car l'horodatage est à l'intérieur. Changer l'ordre change le résultat : c'est une décision de conception, pas un détail.

```bash
tests -Dtest=NotificateurTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Ce que le décorateur change

- **Les responsabilités sont petites.** Date, audit et envoi sont trois classes indépendantes.
- **Les combinaisons sont gratuites.** On empile les décorateurs nécessaires, dans l'ordre voulu.
- **Les tests sont locaux.** Un `NotificateurMemoire` remplace la console ; on vérifie le message sans capturer `System.out`.
- **Le client garde le même type.** `Notificateur` reste l'interface manipulée.

<div class="box piege" markdown="1">
Pièges

- **L'ordre invisible.** `audit(horodate(console))` et `horodate(audit(console))` ne produisent pas la même trace. Documentez l'ordre ou composez dans une méthode dédiée.
- **Un décorateur avec état partagé.** Un audit qui accumule doit être créé par envoi ou protégé si plusieurs threads l'utilisent.
- **Trop de décorateurs.** Si la pile devient illisible, une classe de composition nommée ou un `NotificateurMultiple` sera plus clair.
- **Confondre avec le proxy.** Un proxy contrôle l'accès (cache, droits, paresse) ; un décorateur ajoute un comportement. Les deux enveloppent, mais l'intention diffère.
</div>

<div class="box tp" markdown="1">
TP guidé — un canal mémoire

Le `NotificateurMemoire` existe déjà. Écrivez un `NotificateurMultiple` qui possède une liste de canaux et envoie à tous. Est-ce un décorateur, un composite ou une façade ? Justifiez, puis testez l'envoi à deux canaux.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez que l'horodatage ne modifie pas le message, seulement le sujet.
2. ★★ Ajoutez un décorateur `NotificateurPrefixe(String)` et testez deux ordres de composition.
3. ★★★ Écrivez un décorateur qui compte les envois et un test qui prouve qu'il voit passer chaque message, même si le canal de base lève une exception.
</div>

<div class="box projet" markdown="1">
Mini-projet

Construisez une chaîne `audit(horodate(multiple(memoire, console)))`. Écrivez un test qui vérifie le journal d'audit et les deux canaux. Faites en sorte qu'une panne d'un canal n'empêche pas l'autre de recevoir le message ; décidez si cette tolérance appartient au composite ou au décorateur.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un décorateur implémente le contrat et possède un autre objet du même contrat.
- La composition remplace la multiplication des sous-classes.
- L'ordre de la pile fait partie du comportement.
- Décorateur ajoute ; proxy contrôle ; composite regroupe.
</div>

# Observateur : réagir sans se connaître {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Publier un événement après une opération métier.
- Abonner plusieurs réactions sans modifier le service.
- Séparer le journal technique de la notification.
- Reconnaître les limites d'un bus synchrone.
</div>

## Le besoin

Après un emprunt, la bibliothèque doit journaliser l'ouverture et envoyer une confirmation. Après un retour, elle doit journaliser et envoyer un reçu. Après un retard, elle doit journaliser et envoyer un rappel. Si `ServiceEmprunts` appelle directement chaque réaction, il dépend de la console, des textes et de l'audit. Chaque nouveau besoin modifie le service.

L'observateur inverse la dépendance : le service publie un événement ; des abonnés réagissent. Le service ne connaît que l'interface `EcouteurEmprunt`.

## Les événements et le bus

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.evenements;

/** Tout ce que le service publie après une opération sur un emprunt. */
public sealed interface EvenementEmprunt
        permits EmpruntOuvert, LivreRendu, RetardConstate {
}
```
</div>

Les trois événements sont des records : `EmpruntOuvert`, `LivreRendu` et `RetardConstate`. Le bus garde une liste d'écouteurs et publie une copie de cette liste :

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.evenements;

import java.util.ArrayList;
import java.util.List;

/** Le sujet du patron Observateur : il ne connaît que l'interface des abonnés. */
public final class BusEmprunts {

    private final List<EcouteurEmprunt> ecouteurs = new ArrayList<>();

    public void abonner(EcouteurEmprunt ecouteur) {
        ecouteurs.add(ecouteur);
    }

    public void publier(EvenementEmprunt evenement) {
        for (EcouteurEmprunt ecouteur : List.copyOf(ecouteurs)) {
            ecouteur.recevoir(evenement);
        }
    }

    public int nombreAbonnes() {
        return ecouteurs.size();
    }
}
```
</div>

Le service publie **après** l'écriture :

```java
public Emprunt emprunter(String isbn, Membre membre, LocalDate date) {
    Livre livre = catalogue.parIsbn(isbn)
            .orElseThrow(() -> new IllegalArgumentException("livre absent : " + isbn));
    Emprunt emprunt = EmpruntBuilder.pour(livre, membre).le(date).construire();
    emprunts.ajouter(emprunt);
    bus.publier(new EmpruntOuvert(emprunt.id(), isbn, membre.id(), date));
    return emprunt;
}
```

```java
public Emprunt rendre(String id, LocalDate date) {
    Emprunt emprunt = emprunts.exiger(id);
    emprunt.constater(date);
    emprunt.rendre(date);
    bus.publier(new LivreRendu(emprunt.id(), emprunt.livre().isbn(),
            emprunt.membre().id(), date, emprunt.penalite()));
    return emprunt;
}
```

Les deux méthodes publient **après** l'écriture : un abonné qui lit le dépôt voit l'emprunt déjà enregistré ou déjà rendu. La distribution reste synchrone, dans l'ordre des abonnements.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="360" viewBox="0 0 800 360" role="img">
<defs>
<marker id="ob-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ob-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ob-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ob-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ob-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ob-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ob-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="ob-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="360.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="30.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Observateur : l'émetteur ne connaît pas ses abonnés</text><rect x="25.0" y="125.0" width="180.0" height="100.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/><text x="115.0" y="150.0" font-family="Consolas, 'Courier New', monospace" font-size="9.6" fill="#0f3a5f" font-weight="700" text-anchor="middle">ServiceEmprunts</text><text x="115.0" y="171.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">emprunter / rendre</text><text x="115.0" y="190.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">constaterRetards</text><text x="115.0" y="209.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#c26a00" font-weight="600" text-anchor="middle">publie après l'écriture</text><rect x="275.0" y="115.0" width="210.0" height="120.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.9"/><text x="380.0" y="138.0" font-family="Consolas, 'Courier New', monospace" font-size="9.8" fill="#c26a00" font-weight="700" text-anchor="middle">BusEmprunts</text><text x="380.0" y="158.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">abonner(ecouteur)</text><text x="380.0" y="176.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">publier(evenement)</text><text x="380.0" y="202.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">EvenementEmprunt</text><text x="380.0" y="219.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">sealed interface</text><rect x="545.0" y="60.0" width="225.0" height="70.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/><text x="657.0" y="84.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2e9b4f" font-weight="700" text-anchor="middle">JournalEvenements</text><text x="657.0" y="103.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">écrit une ligne</text><text x="657.0" y="120.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">aucune décision métier</text><rect x="545.0" y="210.0" width="225.0" height="70.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.7"/><text x="657.0" y="234.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#7b4bb3" font-weight="700" text-anchor="middle">NotificateurEvenements</text><text x="657.0" y="253.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">traduit en Notification</text><text x="657.0" y="270.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">puis appelle le canal</text><line x1="205.0" y1="175.0" x2="273.0" y2="175.0" stroke="#0f3a5f" stroke-width="1.7" marker-end="url(#ob-a)"/><line x1="485.0" y1="160.0" x2="543.0" y2="105.0" stroke="#2e9b4f" stroke-width="1.5" marker-end="url(#ob-g)"/><line x1="485.0" y1="195.0" x2="543.0" y2="238.0" stroke="#7b4bb3" stroke-width="1.5" marker-end="url(#ob-p)"/><rect x="275.0" y="278.0" width="210.0" height="44.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="380.0" y="305.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#2f7ed8" font-weight="700" text-anchor="middle">EcouteurEmprunt</text><text x="115.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#8a96a3" font-weight="400" text-anchor="start">Événements : ouverture, retour, retard.</text><text x="685.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#8a96a3" font-weight="400" text-anchor="end">Un abonné peut être ajouté sans modifier le service.</text>
</svg><figcaption>Le service publie ; le bus distribue ; les abonnés décident. Le service ne connaît aucun abonné concret.</figcaption></figure>

## Les abonnés

`JournalEvenements` ne fait qu'écrire une ligne par événement. `NotificateurEvenements` traduit l'événement en notification avec la fabrique du chapitre 4, puis appelle le canal du chapitre 6. Les deux sont indépendants : on peut retirer l'un sans toucher l'autre.

```bash
demo observateur
echo
echo "Le paquet evenements :"
liste evenements
```

<p class="res">Résultat</p>

```text
== Observateur : le service publie, les abonnés réagissent ==
abonnés : 2
journal :
  - ouverture E-1 : 9782070412153 pour A-1
  - retard E-1 : 4 jour(s)
  - retour E-1 : pénalité 0.60 €
messages :
  - Alice | Emprunt enregistré | Emprunt E-1 : Germinal pour Alice, retour prévu le 2026-11-23.
  - Alice | Retour en retard | L'emprunt E-1 (Germinal) est en retard de 4 jour(s).
  - Alice | Retour enregistré | L'emprunt E-1 (Germinal) est rendu le 2026-11-27. Pénalité : 0.60 €.

Le paquet evenements :
evenements/BusEmprunts.java
evenements/EcouteurEmprunt.java
evenements/EmpruntOuvert.java
evenements/EvenementEmprunt.java
evenements/JournalEvenements.java
evenements/LivreRendu.java
evenements/NotificateurEvenements.java
evenements/RetardConstate.java
evenements/ServiceEmprunts.java
```

```bash
tests -Dtest=ServiceEmpruntsTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Ce que l'observateur change

- **Le service ne dépend plus des réactions.** Il publie un fait, pas une liste d'effets.
- **Les abonnés sont testables isolément.** On peut brancher un journal seul, un notificateur seul ou les deux.
- **L'ajout est local.** Un nouvel abonné s'inscrit au bus ; `ServiceEmprunts` ne change pas.
- **Les événements sont des types.** `EmpruntOuvert`, `LivreRendu` et `RetardConstate` portent les données utiles, pas une chaîne libre.

<div class="box piege" markdown="1">
Pièges

- **Un bus synchrone dans une transaction.** Ici, tout est en mémoire et l'ordre est simple. En base, un abonné qui échoue peut annuler l'écriture ou laisser un événement fantôme. La publication transactionnelle se traite avec un `outbox` ou après commit.
- **Un abonné qui lève.** La version actuelle propage l'exception et empêche les abonnés suivants de recevoir l'événement. Décidez : tolérance avec journal d'erreurs, ou échec global.
- **Une fuite de mémoire.** `BusEmprunts` ne propose pas `desabonner`. Pour un composant de longue vie, il faut retirer les écouteurs.
- **Un événement fourre-tout.** Un `Evenement` avec un `type` en chaîne ramène le `switch` qu'on voulait éviter ; préférez des types scellés.
</div>

<div class="box tp" markdown="1">
TP guidé — un troisième abonné

Ajoutez un `CompteurEvenements` qui compte les ouvertures, les retards et les retours. Abonnez-le au bus dans `Demo.observateur` et affichez les trois compteurs. Le service doit rester inchangé.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez qu'un retour sans retard publie un `LivreRendu` avec une pénalité nulle.
2. ★★ Ajoutez `desabonner(EcouteurEmprunt)` et testez qu'un écouteur retiré ne reçoit plus rien.
3. ★★★ Faites en sorte qu'une exception d'un abonné n'empêche pas les autres de recevoir l'événement, tout en conservant une trace de l'échec. Où placez-vous cette politique ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Branchez trois abonnés : journal, notification et statistiques. Écrivez un test de bout en bout qui vérifie l'ordre des publications et le contenu de chaque abonné. Expliquez pourquoi le service ne doit pas connaître l'ordre des abonnés.
</div>

<div class="box retenir" markdown="1">
À retenir

- L'observateur transforme un appel direct en publication d'événement.
- Le sujet ne connaît que l'interface des écouteurs.
- Les événements typés remplacent les chaînes et les `switch`.
- Un bus synchrone a des conséquences transactionnelles qu'il faut nommer.
</div>

# Commande : exécuter et défaire {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Transformer une action en objet.
- Empiler, exécuter et annuler des commandes.
- Capturer l'état nécessaire à l'annulation.
- Distinguer commande, stratégie et événement.
</div>

## Le besoin

La bibliothèque veut pouvoir annuler la dernière opération : un retour saisi par erreur, un emprunt créé deux fois. Avec des méthodes directes, il faut mémoriser à la main ce qu'il faut défaire. La commande encapsule l'action et son inverse dans un objet. Un invocateur garde une pile et appelle `executer()` ou `annuler()`.

## Le contrat

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.commandes;

/** Une action réifiée : elle peut être exécutée et annulée. */
public interface Commande {

    String description();

    void executer();

    void annuler();
}
```
</div>

`CommandeEmprunter` retient l'identifiant créé et le retire à l'annulation :

```java
public void executer() {
    if (executee) {
        throw new IllegalStateException("commande déjà exécutée");
    }
    Emprunt emprunt = service.emprunter(livre.isbn(), membre, date);
    id = emprunt.id();
    executee = true;
}
```

`CommandeRendre` est plus subtile : elle capture une **photographie** de l'emprunt avant le retour, puis la restaure.

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.commandes;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.evenements.ServiceEmprunts;
import java.time.LocalDate;

/** Exécute un retour et garde la photographie nécessaire pour l'annuler. */
public final class CommandeRendre implements Commande {

    private final ServiceEmprunts service;
    private final String idEmprunt;
    private final LocalDate date;
    private Emprunt.Instantane avant;
    private boolean executee;

    public CommandeRendre(ServiceEmprunts service, String idEmprunt, LocalDate date) {
        this.service = service;
        this.idEmprunt = idEmprunt;
        this.date = date;
    }

    @Override
    public String description() {
        return "rendre l'emprunt " + idEmprunt + " le " + date;
    }

    @Override
    public void executer() {
        if (executee) {
            throw new IllegalStateException("commande déjà exécutée");
        }
        avant = service.exiger(idEmprunt).instantane();
        service.rendre(idEmprunt, date);
        executee = true;
    }

    @Override
    public void annuler() {
        if (!executee) {
            throw new IllegalStateException("commande non exécutée");
        }
        service.restaurer(idEmprunt, avant);
        executee = false;
    }
}
```
</div>

`JournalCommandes` est l'invocateur :

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.commandes;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** L'invocateur : il exécute, empile et sait défaire la dernière action. */
public final class JournalCommandes {

    private final Deque<Commande> historique = new ArrayDeque<>();

    public void executer(Commande commande) {
        commande.executer();
        historique.push(commande);
    }

    public Commande annulerDerniere() {
        if (historique.isEmpty()) {
            throw new IllegalStateException("aucune commande à annuler");
        }
        Commande commande = historique.pop();
        try {
            commande.annuler();
        } catch (RuntimeException e) {
            historique.push(commande);
            throw e;
        }
        return commande;
    }

    public List<String> descriptions() {
        return historique.stream().map(Commande::description).toList();
    }

    public int taille() {
        return historique.size();
    }
}
```
</div>

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="370" viewBox="0 0 800 370" role="img">
<defs>
<marker id="cm-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="cm-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="cm-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="cm-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="cm-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="cm-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="cm-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="cm-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="370.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="30.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Commande : une action devient un objet</text><rect x="25.0" y="120.0" width="150.0" height="90.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/><text x="100.0" y="145.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.6" fill="#0f3a5f" font-weight="700" text-anchor="middle">Client</text><text x="100.0" y="166.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">choisit l'action</text><rect x="220.0" y="110.0" width="190.0" height="110.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.9"/><text x="315.0" y="134.0" font-family="Consolas, 'Courier New', monospace" font-size="9.2" fill="#c26a00" font-weight="700" text-anchor="middle">JournalCommandes</text><text x="315.0" y="155.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">executer()</text><text x="315.0" y="173.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">annulerDerniere()</text><text x="315.0" y="198.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">pile d'historique</text><rect x="455.0" y="65.0" width="250.0" height="90.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.9"/><text x="580.0" y="89.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.2" fill="#2f7ed8" font-weight="700" text-anchor="middle">« interface » Commande</text><text x="580.0" y="111.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">executer()</text><text x="580.0" y="129.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">annuler()</text><text x="580.0" y="147.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">description()</text><rect x="455.0" y="205.0" width="145.0" height="70.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="527.0" y="231.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#2e9b4f" font-weight="700" text-anchor="middle">CommandeEmprunter</text><text x="527.0" y="250.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">retire à l'annulation</text><rect x="615.0" y="205.0" width="145.0" height="70.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="687.0" y="231.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#2e9b4f" font-weight="700" text-anchor="middle">CommandeRendre</text><text x="687.0" y="250.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">restaure l'instantané</text><rect x="455.0" y="305.0" width="305.0" height="38.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.6"/><text x="607.0" y="329.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#7b4bb3" font-weight="700" text-anchor="middle">ServiceEmprunts</text><line x1="175.0" y1="165.0" x2="218.0" y2="165.0" stroke="#0f3a5f" stroke-width="1.7" marker-end="url(#cm-a)"/><line x1="410.0" y1="165.0" x2="453.0" y2="120.0" stroke="#2f7ed8" stroke-width="1.6" marker-end="url(#cm-b)"/><line x1="580.0" y1="157.0" x2="553.0" y2="203.0" stroke="#2e9b4f" stroke-width="1.5" marker-end="url(#cm-g)"/><line x1="580.0" y1="157.0" x2="663.0" y2="203.0" stroke="#2e9b4f" stroke-width="1.5" marker-end="url(#cm-g)"/><line x1="553.0" y1="277.0" x2="580.0" y2="303.0" stroke="#7b4bb3" stroke-width="1.5" marker-end="url(#cm-p)"/><line x1="663.0" y1="277.0" x2="636.0" y2="303.0" stroke="#7b4bb3" stroke-width="1.5" marker-end="url(#cm-p)"/><text x="400.0" y="360.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">L'invocateur ne sait pas ce que fait la commande ; la commande sait comment se défaire.</text>
</svg><figcaption>Le client choisit une commande ; l'invocateur l'exécute et l'empile ; la commande sait comment se défaire.</figcaption></figure>

## Le résultat

```bash
demo commande
echo
echo "Le paquet commandes :"
liste commandes
```

<p class="res">Résultat</p>

```text
== Commande : exécuter, empiler, annuler ==
après retour : E-1 · Germinal · Alice · RENDU le 2026-11-27 · 0.60 €
Germinal emprunté : false
historique (3) :
  - rendre l'emprunt E-1 le 2026-11-27
  - emprunter « Candide » par Alice
  - emprunter « Germinal » par Alice
annulée : rendre l'emprunt E-1 le 2026-11-27
après annulation : E-1 · Germinal · Alice · EN_COURS | retour effectif=null
Germinal emprunté : true
emprunts restants : 1 | historique=1

Le paquet commandes :
commandes/Commande.java
commandes/CommandeEmprunter.java
commandes/CommandeRendre.java
commandes/JournalCommandes.java
```

Le retour ferme l'emprunt et calcule 0,60 € de pénalité. L'annulation restaure l'état `EN_COURS`, efface la date de retour effective et remet la pénalité à zéro. Germinal redevient emprunté. L'annulation suivante retire l'emprunt de Candide.

```bash
tests -Dtest=CommandeTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Ce que la commande change

- **L'action est un objet.** On peut la stocker, la compter, la sérialiser ou l'exécuter plus tard.
- **L'inverse est explicite.** Chaque commande sait ce qu'elle doit restaurer ; l'invocateur ne connaît pas les détails.
- **L'historique est une structure.** Une pile suffit pour un annuler simple ; une file donnerait un rejeu.
- **Le client ne dépend pas du service.** Il compose une commande avec ses paramètres.

<div class="box piege" markdown="1">
Pièges

- **Une annulation incomplète.** Si la commande oublie la date de retour, la pénalité ou l'état, l'objet restauré ment. La photographie doit couvrir tout ce que l'action a modifié.
- **Des effets externes irréversibles.** Un e-mail envoyé ne s'annule pas. La commande doit soit ne pas envoyer avant validation, soit compenser explicitement.
- **Une commande qui fait le métier.** Elle orchestre un service ; elle ne recalcule pas les règles de prêt.
- **Confondre commande et stratégie.** Une stratégie choisit un algorithme ; une commande représente une action et son inverse.
</div>

<div class="box tp" markdown="1">
TP guidé — annuler deux fois

Ajoutez une méthode `annulerTout()` à `JournalCommandes` qui dépile jusqu'à la première commande non annulable. Testez avec deux emprunts puis deux annulations. Vérifiez que le dépôt est vide et que l'historique est à zéro.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez qu'une commande non exécutée ne peut pas être annulée.
2. ★★ Ajoutez une commande `ProlongerEmprunt` avec annulation. Quelle photographie faut-il capturer ?
3. ★★★ Proposez une commande composite qui exécute plusieurs commandes et les annule en ordre inverse. Quels cas d'échec partiel devez-vous gérer ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Écrivez un `RejoueurCommandes` qui garde les commandes exécutées et les rejoue sur un dépôt vide. Les identifiants seront différents : décidez si la commande doit porter un identifiant logique ou si le rejeu doit les réattribuer.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une commande encapsule une action et son inverse.
- L'invocateur empile et délègue ; il ne connaît pas le métier.
- L'annulation doit restaurer tout ce que l'action a modifié.
- Commande représente une action ; stratégie choisit un algorithme.
</div>

# État : les transitions d'un emprunt {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Remplacer un état en chaîne par des objets d'état.
- Faire porter les transitions et les règles par l'état courant.
- Refuser les transitions impossibles.
- Calculer une pénalité au bon moment.
</div>

## Le besoin

Dans la version d'avant, l'état est une chaîne : `EN_COURS`, `RENDU`, `RENDU_EN_RETARD`. Les transitions sont écrites dans le service. Rien n'empêche un second retour, et le calcul de pénalité est séparé de la transition qui le rend nécessaire.

Le patron État donne à chaque état une classe qui implémente le même contrat. Le contexte `Emprunt` délègue `constater` et `rendre` à son état courant. Chaque état décide de la suite.

## Le contrat et les états

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.domaine;

import java.time.LocalDate;

/** Les états d'un emprunt et les transitions autorisées. */
public interface EtatEmprunt {

    String nom();

    boolean estRendu();

    boolean estEnRetard(Emprunt emprunt, LocalDate date);

    EtatEmprunt constater(Emprunt emprunt, LocalDate date);

    EtatEmprunt rendre(Emprunt emprunt, LocalDate date);
}
```
</div>

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.domaine;

import java.math.BigDecimal;
import java.time.LocalDate;

/** La date prévue est dépassée ; le retour calcule la pénalité. */
public final class EtatEnRetard implements EtatEmprunt {

    @Override
    public String nom() {
        return "EN_RETARD";
    }

    @Override
    public boolean estRendu() {
        return false;
    }

    @Override
    public boolean estEnRetard(Emprunt emprunt, LocalDate date) {
        return true;
    }

    @Override
    public EtatEmprunt constater(Emprunt emprunt, LocalDate date) {
        return this;
    }

    @Override
    public EtatEmprunt rendre(Emprunt emprunt, LocalDate date) {
        emprunt.enregistrerRetour(date);
        long jours = emprunt.joursRetard(date);
        BigDecimal penalite = emprunt.regle().penaliteParJour(emprunt.membre())
                .multiply(BigDecimal.valueOf(jours));
        emprunt.enregistrerPenalite(penalite);
        return new EtatRendu();
    }
}
```
</div>

Le contexte ne contient ni `switch` ni chaîne :

```java
public void constater(LocalDate date) {
    Objects.requireNonNull(date, "date");
    etat = etat.constater(this, date);
}

public void rendre(LocalDate date) {
    Objects.requireNonNull(date, "date");
    etat = etat.rendre(this, date);
}
```

La photographie `Instantane` capture l'état, la date de retour effective et la pénalité : c'est elle que la commande du chapitre 8 restaure. L'état, lui, ne stocke pas les dates ; il les reçoit et les enregistre dans le contexte.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="350" viewBox="0 0 800 350" role="img">
<defs>
<marker id="et-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="et-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="et-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="et-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="et-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="et-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="et-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="et-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="350.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="30.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">État : chaque état décide de la transition suivante</text><rect x="300.0" y="130.0" width="200.0" height="76.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.9"/><text x="400.0" y="153.0" font-family="Consolas, 'Courier New', monospace" font-size="10.4" fill="#0f3a5f" font-weight="700" text-anchor="middle">Emprunt</text><text x="400.0" y="174.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">contexte : délègue à etat</text><text x="400.0" y="191.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">constater() / rendre()</text><rect x="55.0" y="60.0" width="180.0" height="84.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="145.0" y="84.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#2f7ed8" font-weight="700" text-anchor="middle">EN_COURS</text><text x="145.0" y="105.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">échéance non dépassée</text><text x="145.0" y="123.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#1f2328" font-weight="400" text-anchor="middle">retour → RENDU</text><rect x="565.0" y="60.0" width="180.0" height="84.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.8"/><text x="655.0" y="84.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#d9472b" font-weight="700" text-anchor="middle">EN_RETARD</text><text x="655.0" y="105.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">date &gt; échéance</text><text x="655.0" y="123.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#1f2328" font-weight="400" text-anchor="middle">retour → RENDU + €</text><rect x="310.0" y="265.0" width="180.0" height="58.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="400.0" y="289.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">RENDU</text><text x="400.0" y="308.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">aucun second retour</text><line x1="235.0" y1="128.0" x2="298.0" y2="155.0" stroke="#d9472b" stroke-width="1.6" marker-end="url(#et-r)"/><text x="258.0" y="111.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#d9472b" font-weight="400" text-anchor="middle">constater</text><line x1="300.0" y1="165.0" x2="235.0" y2="138.0" stroke="#2f7ed8" stroke-width="1.5" stroke-dasharray="5 4" marker-end="url(#et-b)"/><text x="258.0" y="176.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#2f7ed8" font-weight="400" text-anchor="middle">rendre</text><line x1="500.0" y1="165.0" x2="565.0" y2="125.0" stroke="#2e9b4f" stroke-width="1.6" marker-end="url(#et-g)"/><line x1="500.0" y1="190.0" x2="490.0" y2="263.0" stroke="#2e9b4f" stroke-width="1.6" marker-end="url(#et-g)"/><text x="520.0" y="235.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#2e9b4f" font-weight="400" text-anchor="middle">rendre</text><line x1="655.0" y1="144.0" x2="490.0" y2="275.0" stroke="#2e9b4f" stroke-width="1.6" marker-end="url(#et-g)"/><line x1="145.0" y1="144.0" x2="310.0" y2="280.0" stroke="#2e9b4f" stroke-width="1.5" stroke-dasharray="5 4" marker-end="url(#et-g)"/><text x="400.0" y="345.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">Le contexte ne contient ni switch ni chaîne d'états : il appelle l'objet courant.</text>
</svg><figcaption>Le contexte délègue ; chaque état décide de la transition. Un retour tardif passe par EN_RETARD, qui calcule la pénalité.</figcaption></figure>

## Le résultat

```bash
demo etat
echo
echo "Les états et leur contexte :"
find src/main/java/fr/exemple/bibliotheque/patterns/domaine -name 'Etat*.java' -o -name 'Emprunt.java' \
    | sort | sed 's#src/main/java/fr/exemple/bibliotheque/patterns/##'
```

<p class="res">Résultat</p>

```text
== État : les transitions portent les règles ==
ouverture : E-1 · Germinal · Alice · EN_COURS | échéance 2026-11-23
le 20/11 : EN_COURS (pas encore en retard)
le 27/11 : EN_RETARD (retard de 4 jours)
retour : E-1 · Germinal · Alice · RENDU le 2026-11-27 · 0.60 €
second retour : l'emprunt E-1 est déjà rendu
retour direct tardif : RENDU, pénalité 0.60 €

Les états et leur contexte :
domaine/Emprunt.java
domaine/EtatEmprunt.java
domaine/EtatEnCours.java
domaine/EtatEnRetard.java
domaine/EtatRendu.java
```

Le 20 novembre, l'emprunt est encore en cours. Le 27, il est en retard de quatre jours. Le retour calcule 0,60 € et passe à `RENDU`. Un second retour est refusé par l'état `Rendu`, sans que le contexte ait besoin d'un `if`.

```bash
tests -Dtest=EmpruntEtatTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Ce que l'état change

- **Les transitions sont localisées.** `EnCours` et `EnRetard` décident eux-mêmes de la suite.
- **Les états impossibles sont refusés.** `Rendu.rendre` lève une exception explicite.
- **La pénalité est calculée au retour.** Elle dépend de la règle et du nombre de jours, au moment où l'information est complète.
- **Le contexte reste petit.** `Emprunt` ne connaît que le contrat `EtatEmprunt`.

<div class="box piege" markdown="1">
Pièges

- **Un état qui ne fait que retourner un nom.** Si les méthodes sont vides, ce n'est pas un patron État, c'est une énumération déguisée.
- **Une explosion d'états.** Trois états suffisent ici. Si chaque combinaison de options devient un état, il faut peut-être des données plutôt que des classes.
- **Oublier la persistance.** Un état objet doit pouvoir être reconstruit depuis la base ; prévoyez un code stable ou un mapping.
- **Confondre avec la stratégie.** Le client ne choisit pas `EnRetard` : c'est la date qui fait transitionner l'objet.
</div>

<div class="box tp" markdown="1">
TP guidé — un état « perdu »

Ajoutez un état `PERDU` accessible depuis `EN_RETARD` par une méthode `declarerPerdu(date)`. Le retour d'un livre perdu ne doit pas calculer une simple pénalité. Décidez qui paie le remplacement et testez les transitions autorisées.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez qu'un retour avant échéance ne produit aucune pénalité.
2. ★★ Testez qu'un retour direct, sans `constater`, sur une date tardive calcule quand même la pénalité.
3. ★★★ Ajoutez un état `RESERVE` avant `EN_COURS`. Quelles méthodes doivent changer ? Le builder doit-il créer un emprunt réservé ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Persistez les emprunts dans un fichier CSV avec un code d'état (`EN_COURS`, `EN_RETARD`, `RENDU`). Rechargez-les et vérifiez qu'un retour tardif recalcule la même pénalité. L'état doit rester un objet du domaine, pas une chaîne lue partout.
</div>

<div class="box retenir" markdown="1">
À retenir

- Chaque état porte les transitions autorisées.
- Le contexte délègue au lieu de tester une chaîne.
- Une transition impossible doit échouer explicitement.
- L'état change de l'intérieur ; la stratégie est choisie de l'extérieur.
</div>

# Chaîne et façade : refuser puis assembler {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Enchaîner des validations indépendantes.
- Refuser une demande avant toute écriture.
- Offrir un point d'entrée unique avec la façade.
- Assembler les patrons sans exposer leurs détails.
</div>

## Le besoin

Avant d'emprunter, il faut vérifier trois choses : le membre est actif, le livre n'est pas déjà emprunté, la limite d'emprunts n'est pas atteinte. Si la façade écrit d'abord et valide ensuite, un refus laisse une trace. La chaîne de responsabilité place chaque contrôle dans un maillon ; le premier qui refuse arrête la chaîne.

La façade, elle, assemble catalogue, validation, commande, service et événements derrière deux méthodes : `emprunter` et `rendre`. L'appelant ne voit ni la chaîne, ni le journal, ni le bus.

## La chaîne

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.validation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.util.List;

/** Un maillon de la chaîne : il vérifie sa règle, puis passe la main. */
public abstract class Validateur {

    private Validateur suivant;

    public Validateur puis(Validateur prochain) {
        this.suivant = prochain;
        return prochain;
    }

    public final void valider(DemandeEmprunt demande, List<Emprunt> emprunts) {
        verifier(demande, emprunts);
        if (suivant != null) {
            suivant.valider(demande, emprunts);
        }
    }

    protected abstract void verifier(DemandeEmprunt demande, List<Emprunt> emprunts);
}
```
</div>

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.validation;

/** Assemble la chaîne standard, du contrôle le moins coûteux au plus coûteux. */
public final class ChaineEmprunt {

    private ChaineEmprunt() {
    }

    public static Validateur standard() {
        Validateur membre = new ValidateurMembreActif();
        Validateur livre = new ValidateurLivreDisponible();
        Validateur limite = new ValidateurLimite();
        membre.puis(livre).puis(limite);
        return membre;
    }
}
```
</div>

Chaque maillon ne connaît que sa règle :

```java
public final class ValidateurLimite extends Validateur {

    @Override
    protected void verifier(DemandeEmprunt demande, List<Emprunt> emprunts) {
        long actifs = emprunts.stream()
                .filter(e -> !e.estRendu())
                .filter(e -> e.membre().id().equals(demande.membre().id()))
                .count();
        int maximum = ReglesPret.pour(demande.membre()).maximumEmprunts(demande.membre());
        if (actifs >= maximum) {
            throw new IllegalStateException("limite de " + maximum
                    + " emprunts atteinte pour " + demande.membre().nom());
        }
    }
}
```

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="800" height="440" viewBox="0 0 800 440" role="img">
<defs>
<marker id="as-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="as-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="as-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="as-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="as-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="as-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="as-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="as-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="800.0" height="440.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="400.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Assemblage : la façade relie les patrons sans les exposer</text><rect x="300.0" y="55.0" width="200.0" height="70.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.9"/><text x="400.0" y="80.0" font-family="Consolas, 'Courier New', monospace" font-size="9.6" fill="#0f3a5f" font-weight="700" text-anchor="middle">BibliothequeFacade</text><text x="400.0" y="101.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">emprunter / rendre / annuler</text><rect x="25.0" y="170.0" width="170.0" height="80.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.7"/><text x="110.0" y="194.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#2f7ed8" font-weight="700" text-anchor="middle">CatalogueEnMemoire</text><text x="110.0" y="214.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">SourceLivres</text><text x="110.0" y="232.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">vérifie l'ISBN</text><rect x="220.0" y="170.0" width="170.0" height="80.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.7"/><text x="305.0" y="194.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#c26a00" font-weight="700" text-anchor="middle">ChaineEmprunt</text><text x="305.0" y="214.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">membre → livre → limite</text><text x="305.0" y="232.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">refuse avant d'écrire</text><rect x="415.0" y="170.0" width="170.0" height="80.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.7"/><text x="500.0" y="194.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#7b4bb3" font-weight="700" text-anchor="middle">JournalCommandes</text><text x="500.0" y="214.0" font-family="Consolas, 'Courier New', monospace" font-size="7.4" fill="#1f2328" font-weight="400" text-anchor="middle">CommandeEmprunter</text><text x="500.0" y="232.0" font-family="Consolas, 'Courier New', monospace" font-size="7.4" fill="#1f2328" font-weight="400" text-anchor="middle">CommandeRendre</text><rect x="610.0" y="170.0" width="165.0" height="80.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/><text x="692.0" y="194.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2e9b4f" font-weight="700" text-anchor="middle">ServiceEmprunts</text><text x="692.0" y="214.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">écrit + publie</text><text x="692.0" y="232.0" font-family="Consolas, 'Courier New', monospace" font-size="7.4" fill="#1f2328" font-weight="400" text-anchor="middle">BusEmprunts</text><rect x="80.0" y="320.0" width="260.0" height="70.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.7"/><text x="210.0" y="344.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#d9472b" font-weight="700" text-anchor="middle">Emprunts</text><text x="210.0" y="363.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">l'état et les pénalités</text><rect x="460.0" y="320.0" width="260.0" height="70.0" rx="8" fill="#ffffff" stroke="#c79a12" stroke-width="1.7"/><text x="590.0" y="344.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#c79a12" font-weight="700" text-anchor="middle">JournalEvenements +</text><text x="590.0" y="363.0" font-family="Consolas, 'Courier New', monospace" font-size="8.4" fill="#c79a12" font-weight="700" text-anchor="middle">NotificateurEvenements</text><line x1="400.0" y1="125.0" x2="110.0" y2="168.0" stroke="#2f7ed8" stroke-width="1.5" marker-end="url(#as-b)"/><line x1="400.0" y1="125.0" x2="305.0" y2="168.0" stroke="#c26a00" stroke-width="1.5" marker-end="url(#as-o)"/><line x1="400.0" y1="125.0" x2="500.0" y2="168.0" stroke="#7b4bb3" stroke-width="1.5" marker-end="url(#as-p)"/><line x1="400.0" y1="125.0" x2="692.0" y2="168.0" stroke="#2e9b4f" stroke-width="1.5" marker-end="url(#as-g)"/><line x1="305.0" y1="250.0" x2="210.0" y2="318.0" stroke="#d9472b" stroke-width="1.5" marker-end="url(#as-r)"/><line x1="692.0" y1="250.0" x2="590.0" y2="318.0" stroke="#c79a12" stroke-width="1.5" marker-end="url(#as-m)"/><line x1="585.0" y1="210.0" x2="600.0" y2="210.0" stroke="#2e9b4f" stroke-width="1.4" marker-end="url(#as-g)"/><text x="400.0" y="425.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#0f3a5f" font-weight="600" text-anchor="middle">Un seul point d'entrée ; chaque patron reste responsable de son rôle.</text>
</svg><figcaption>La façade valide, exécute une commande, écrit et publie. Chaque patron reste responsable de son rôle.</figcaption></figure>

## Le résultat

```bash
demo chaine
echo
echo "Le paquet validation :"
liste validation
```

<p class="res">Résultat</p>

```text
== Chaîne : chaque maillon peut refuser ==
Bilal, L'Étranger : chaîne franchie
Diane, L'Étranger : refusé — membre inactif : Diane
Bilal, Germinal : refusé — livre déjà emprunté : Germinal
Alice, L'Étranger : refusé — limite de 3 emprunts atteinte pour Alice

Le paquet validation :
validation/ChaineEmprunt.java
validation/DemandeEmprunt.java
validation/Validateur.java
validation/ValidateurLimite.java
validation/ValidateurLivreDisponible.java
validation/ValidateurMembreActif.java
```

Bilal passe. Diane est refusée sur son statut. Germinal est refusé parce qu'il est déjà emprunté. La quatrième demande d'Alice est refusée par la limite. L'ordre des maillons est visible dans les messages.

```bash
tests -Dtest=ChaineValidationTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## La façade

<div class="file" markdown="1">
```java
package fr.exemple.bibliotheque.patterns.facade;

import fr.exemple.bibliotheque.patterns.adaptateur.SourceLivres;
import fr.exemple.bibliotheque.patterns.commandes.CommandeEmprunter;
import fr.exemple.bibliotheque.patterns.commandes.CommandeRendre;
import fr.exemple.bibliotheque.patterns.commandes.JournalCommandes;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import fr.exemple.bibliotheque.patterns.evenements.BusEmprunts;
import fr.exemple.bibliotheque.patterns.evenements.ServiceEmprunts;
import fr.exemple.bibliotheque.patterns.validation.ChaineEmprunt;
import fr.exemple.bibliotheque.patterns.validation.DemandeEmprunt;
import fr.exemple.bibliotheque.patterns.validation.Validateur;
import java.time.LocalDate;
import java.util.List;

/**
 * La façade : un point d'entrée simple qui assemble catalogue, validation,
 * commandes et événements. L'appelant ne voit aucune de ces pièces.
 */
public final class BibliothequeFacade {

    private final SourceLivres catalogue;
    private final Emprunts emprunts;
    private final ServiceEmprunts service;
    private final JournalCommandes journal = new JournalCommandes();
    private final Validateur chaine = ChaineEmprunt.standard();

    public BibliothequeFacade(SourceLivres catalogue, Emprunts emprunts, BusEmprunts bus) {
        this.catalogue = catalogue;
        this.emprunts = emprunts;
        this.service = new ServiceEmprunts(catalogue, emprunts, bus);
    }

    public Emprunt emprunter(String isbn, Membre membre, LocalDate date) {
        Livre livre = catalogue.parIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("livre absent : " + isbn));
        chaine.valider(new DemandeEmprunt(livre, membre, date), emprunts.actifs());
        CommandeEmprunter commande = new CommandeEmprunter(service, livre, membre, date);
        journal.executer(commande);
        return service.exiger(commande.id());
    }

    public Emprunt rendre(String idEmprunt, LocalDate date) {
        journal.executer(new CommandeRendre(service, idEmprunt, date));
        return service.exiger(idEmprunt);
    }

    public void annulerDerniere() {
        journal.annulerDerniere();
    }

    public Emprunt emprunt(String id) {
        return emprunts.exiger(id);
    }

    public List<Emprunt> emprunts() {
        return emprunts.tous();
    }

    public JournalCommandes journal() {
        return journal;
    }
}
```
</div>

La façade valide avec l'état courant du dépôt, exécute une commande et renvoie l'emprunt. Elle ne duplique ni les règles de prêt, ni le calcul de pénalité, ni l'envoi des messages.

```bash
demo facade
echo
echo "La façade et son point d'entrée :"
grep -n "public BibliothequeFacade\|public Emprunt emprunter\|public Emprunt rendre\|public void annulerDerniere" \
    src/main/java/fr/exemple/bibliotheque/patterns/facade/BibliothequeFacade.java
```

<p class="res">Résultat</p>

```text
== Façade : un seul appel pour tout l'assemblage ==
emprunt : E-1 · Germinal · Alice · EN_COURS
retour : E-1 · Germinal · Alice · RENDU le 2026-11-27 · 0.60 €
commandes : [rendre l'emprunt E-1 le 2026-11-27, emprunter « Germinal » par Alice]
après annulation du retour : E-1 · Germinal · Alice · EN_COURS | retour effectif=null
journal des événements :
  - ouverture E-1 : 9782070412153 pour A-1
  - retour E-1 : pénalité 0.60 €
messages envoyés :
  - Alice | Emprunt enregistré | Emprunt E-1 : Germinal pour Alice, retour prévu le 2026-11-23.
  - Alice | Retour enregistré | L'emprunt E-1 (Germinal) est rendu le 2026-11-27. Pénalité : 0.60 €.
refus de la façade : membre inactif : Diane

La façade et son point d'entrée :
31:    public BibliothequeFacade(SourceLivres catalogue, Emprunts emprunts, BusEmprunts bus) {
37:    public Emprunt emprunter(String isbn, Membre membre, LocalDate date) {
46:    public Emprunt rendre(String idEmprunt, LocalDate date) {
51:    public void annulerDerniere() {
```

```bash
tests -Dtest=BibliothequeFacadeTest
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

<div class="box clair" markdown="1">
Un défaut assumé

Après `annulerDerniere`, l'emprunt est bien restauré, mais les événements déjà publiés ne sont pas retirés. Le journal affiche encore le retour et le message envoyé reste dans la boîte. Dans un vrai système, l'annulation d'un effet externe demande une compensation (message d'excuse, écriture d'audit) ou une publication après commit. Ce tome montre la mécanique ; il ne prétend pas que l'annulation distribue un « anti-événement ».
</div>

## Bilan de l'atelier

```bash
verifier
echo
echo "Rapport de couverture :"
python - <<'PY'
import csv
rows = [r for r in csv.DictReader(open('target/site/jacoco/jacoco.csv', encoding='utf-8'))
        if not (r['PACKAGE'].endswith('patterns') and r['CLASS'] == 'Demo')]
couvertes = sum(int(r['LINE_COVERED']) for r in rows)
manquees = sum(int(r['LINE_MISSED']) for r in rows)
print(f"  lignes : {couvertes}/{couvertes + manquees} = {100 * couvertes / (couvertes + manquees):.1f} %")
print(f"  classes analysées : {len(rows)}")
PY
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 58, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS

Rapport de couverture :
  lignes : 485/553 = 87.7 %
  classes analysées : 51
```

Le projet compte **58 tests**, **12 classes de test**, **25 scripts** et **58 fichiers Java de production**. La couverture est de **87,7 %** des lignes (485/553), le `Demo` étant exclu car c'est un point d'entrée CLI, pas du métier. Les dix patrons sont présents dans le code, chacun avec un test ciblé et une sortie réelle.

| Patron | Problème traité | Classe pivot | Test principal |
|---|---|---|---|
| Stratégie | règles de prêt variables | `ReglePret` | `ReglesPretTest` |
| Builder | construction à options | `EmpruntBuilder` | `EmpruntBuilderTest` |
| Fabrique | choix du message | `FabriqueNotifications` | `FabriqueNotificationsTest` |
| Adaptateur | ancien catalogue | `AdaptateurCatalogueLegacy` | `AdaptateurCatalogueTest` |
| Décorateur | date et audit | `NotificateurHorodate` | `NotificateurTest` |
| Observateur | réactions multiples | `BusEmprunts` | `ServiceEmpruntsTest` |
| Commande | annulation | `JournalCommandes` | `CommandeTest` |
| État | transitions d'emprunt | `EtatEmprunt` | `EmpruntEtatTest` |
| Chaîne | validations ordonnées | `Validateur` | `ChaineValidationTest` |
| Façade | point d'entrée | `BibliothequeFacade` | `BibliothequeFacadeTest` |

<div class="box piege" markdown="1">
Pièges de l'assemblage

- **La façade qui devient un dieu.** Si elle finit par contenir les règles, les requêtes et le rendu, ce n'est plus une façade. Elle doit orchestrer, pas absorber.
- **Une chaîne dont l'ordre est caché.** L'ordre des maillons est une décision métier ; documentez-le et testez les messages.
- **Une validation dans l'interface.** La chaîne protège le service ; elle ne remplace pas les invariants du domaine.
- **Un événement publié trop tôt.** Publier avant la validation laisse des traces fausses. Publier dans la transaction pose d'autres questions.
</div>

<div class="box tp" markdown="1">
TP guidé — une règle de plus

Ajoutez un maillon `ValidateurPenalite` qui refuse un membre dont la pénalité cumulée dépasse 10 €. Placez-le après la limite, testez un refus et vérifiez que la façade n'écrit rien.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez que la façade refuse un membre inactif avant de créer une commande.
2. ★★ Ajoutez une méthode `disponibles()` à la façade et testez-la après un emprunt puis un retour.
3. ★★★ Proposez une version de la chaîne configurable par une liste de validateurs, au lieu d'un assemblage codé. Quels avantages et quels risques pour l'ordre ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Ajoutez une réservation : un membre réserve un livre déjà emprunté, et la notification part quand le livre revient. Quels patrons réutilisez-vous ? Où placez-vous la nouvelle règle dans la chaîne ? Écrivez les tests avant le code.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une chaîne de responsabilité ordonne des validations indépendantes.
- La façade offre un point d'entrée simple sur un assemblage complexe.
- Valider avant d'écrire évite les traces fausses.
- Un patron ne remplace pas la persistance, la transaction ou la concurrence.
</div>

# Annexe A — Corrigés des exercices {.annexe.a}

Les corrigés donnent la direction, pas le code complet. Les tests du projet restent la référence exécutable.

## Chapitre 1

1. `grep -n "ADULTE" GestionAvant.java` : le cas apparaît dans le switch de durée et dans le switch de tarif.
2. Il faut modifier deux switches et ajouter des constantes : le nombre de points de rupture est le vrai coût.
3. Un second `rendre` ne vérifie que `etat.equals("RENDU")` ; `RENDU_EN_RETARD` n'est pas protégé. Le test doit constater qu'un retour tardif peut être rejoué.

## Chapitre 2

1. `ReglesPret.pour(Donnees.chloe()).dureeJours(...)` vaut 45.
2. `Objects.requireNonNull(categorie, "catégorie")` avant la recherche, puis un test `assertThrows`.
3. Une nouvelle classe `RegleEtudiantBoursier` qui délègue à `RegleEtudiant` pour la durée et le tarif, et double le maximum, évite de copier les trois valeurs.

## Chapitre 3

1. `EmpruntBuilder.pour(...).le(EMPRUNT).duree(14).identifiant("E-14").construire()`.
2. `Objects.requireNonNull(date, "date")` dans `le`.
3. Un builder pour `Livre` n'est pas justifié : trois champs obligatoires, un optionnel, et le record valide déjà. Le builder ajouterait du bruit.

## Chapitre 4

1. `notification.message().contains("Germinal")` et `contains("2026-11-23")`.
2. Ajouter une méthode `enregistrer` qui fait `createurs.put(type, createur)`, puis un test avec un créateur qui retourne une notification constante.
3. La fabrique statique est simple mais fermée ; le `switch` est lisible mais centralise les modifications ; le registre est ouvert mais doit être initialisé correctement.

## Chapitre 5

1. `adapte.parIsbn("0000000000000").isEmpty()`.
2. La première ligne gagne si `chercher` prend la première correspondance ; documentez et testez.
3. Un adaptateur inverse devrait exposer `SourceLivres` et appeler l'ancien service ; le format legacy resterait confiné.

## Chapitre 6

1. Comparer le message du `NotificateurMemoire` avant et après `Horodate` : seul le sujet change.
2. `NotificateurPrefixe` ajoute un préfixe au message ; deux compositions produisent deux ordres de préfixe.
3. Un décorateur compteur doit entourer l'appel dans un `try/finally` pour compter même si le canal échoue, ou décider que l'échec empêche le comptage.

## Chapitre 7

1. `LivreRendu.penalite()` vaut zéro si le retour est à temps.
2. `desabonner` retire l'écouteur de la liste ; un test vérifie que son compteur ne bouge plus.
3. Une politique `PublicationTolerante` entoure chaque appel d'un `try/catch`, journalise l'erreur et continue. Elle appartient au bus ou à un décorateur de bus.

## Chapitre 8

1. `annuler()` vérifie `executee` et lève `IllegalStateException`.
2. `ProlongerEmprunt` capture la date de retour prévue avant de la modifier.
3. Une commande composite exécute les enfants dans l'ordre et, en cas d'échec, annule ceux déjà exécutés en ordre inverse.

## Chapitre 9

1. `EtatEnCours.rendre` enregistre le retour et retourne `Rendu` sans pénalité.
2. `EtatEnCours.rendre` délègue à `EtatEnRetard` si la date dépasse l'échéance.
3. `RESERVE` doit gérer `confirmer`, et non `emprunter` ; le builder standard ne doit pas créer un emprunt réservé sans décision explicite.

## Chapitre 10

1. La façade appelle la chaîne avant `journal.executer`.
2. `disponibles()` filtre `catalogue.tous()` avec `depot.actifs()`.
3. Une liste de validateurs rend l'ordre explicite dans la configuration, mais permet des ordres incohérents ; il faut tester l'ordre ou le figer dans une fabrique.

# Annexe B — Aide-mémoire {.annexe.b}

## Les dix patrons du tome

| Patron | Question | Réponse | Risque |
|---|---|---|---|
| Strategy | quelle règle appliquer ? | une classe par règle, choisie par une fabrique | interfaces inutiles |
| Builder | comment construire ? | étapes nommées + validation finale | builder réutilisé |
| Factory Method | quelle classe créer ? | créateur + méthode fabrique | déplacer un `switch` |
| Adapter | comment brancher l'ancien ? | une classe qui traduit | abstraction qui fuit |
| Decorator | comment ajouter ? | envelopper le même contrat | ordre invisible |
| Observer | qui réagit ? | bus + écouteurs | événement dans la transaction |
| Command | comment annuler ? | action objet + photographie | inverse incomplet |
| State | que faire ensuite ? | chaque état décide | explosion d'états |
| Chain | qui refuse ? | maillons ordonnés | ordre implicite |
| Facade | par où entrer ? | un point d'entrée | façade dieu |

## Les autres patrons GoF

Les 23 patrons du livre de référence ne se valent pas tous pour ce fil rouge. `Singleton` est souvent remplacé par l'injection ; `Abstract Factory` devient utile quand plusieurs familles de produits doivent rester cohérentes ; `Composite` apparaîtrait pour des groupes de notifications ; `Proxy` pour un cache ou un contrôle d'accès ; `Template Method` pour une procédure dont seules quelques étapes varient ; `Visitor` pour un traitement sur une hiérarchie stable. Ce tome en couvre dix parce que ce sont ceux que le besoin a réellement convoqués.

## Arborescence

```text
code/bibliotheque-patterns/
  pom.xml
  executer.py
  outils.sh
  chapitres/ch01..ch10/
  sorties/ch01..ch10/
  src/main/java/fr/exemple/bibliotheque/patterns/
    avant/ domaine/ pret/ creation/ adaptateur/
    notification/ evenements/ commandes/ validation/ facade/
    Demo.java Donnees.java
  src/test/java/fr/exemple/bibliotheque/patterns/
```

## Commandes

| But | Commande |
|---|---|
| compiler | `./mvnw -q -DskipTests compile` |
| tester | `./mvnw test` |
| une classe de test | `./mvnw test -Dtest=CommandeTest` |
| une démonstration | `./mvnw -q exec:java -Dexec.args="facade"` |
| couverture + seuil | `./mvnw verify` |
| campagne complète | `python executer.py` |
| un chapitre | `python executer.py ch10` |

# Annexe C — Sources et provenance {.annexe.c}

## Provenance

Le code, les textes, les figures et les sorties ont été produits pour cette série. Aucun extrait de code, aucun exemple et aucun jeu de données n'a été copié depuis les ouvrages de référence. *Java Design Patterns: A Tour of 23 Gang of Four Design Patterns in Java* de Vaskaran Sarcar (Apress) a servi de repère de vocabulaire et de plan ; les scénarios, les noms, les classes et les tests sont propres au fil rouge de la bibliothèque. *Design Patterns: Elements of Reusable Object-Oriented Software* de Gamma, Helm, Johnson et Vlissides reste la référence historique pour les intentions et les conséquences.

## Versions mesurées

| Outil | Version |
|---|---|
| Java | 17.0.12 (Oracle) |
| Maven | 3.9.16 |
| JUnit Jupiter | 5.11.4 |
| JaCoCo | 0.8.12 |
| exec-maven-plugin | 3.5.0 |
| Python | 3.12.10 |
| Git Bash | environnement Windows de l'atelier |

## Mesures

- 58 tests, 0 échec, 0 erreur, 0 test ignoré.
- 485/553 lignes couvertes, soit 87,7 % ; 89/136 branches, soit 65,4 %.
- 58 fichiers Java de production, 12 classes de test, 25 scripts.
- 61 classes compilées, dont les classes internes des records et des expressions.
- Le `Demo` est exclu du calcul : c'est un point d'entrée de démonstration, pas une règle métier.

## Corrections et leçons

- **Ne pas imprimer un objet d'état.** `Emprunt.resume()` affichait d'abord `EtatEnCours@...` parce qu'il concaténait le champ `etat` au lieu d'appeler `etat.nom()`. La sortie a révélé le défaut ; le test ne le voyait pas.
- **Injecter la date.** `RappelRetard` utilisait `LocalDate.now()`, ce qui rendait le message non reproductible. La date est devenue un paramètre explicite.
- **Séparer la requête de la réponse.** Le builder et l'état ont montré qu'un objet de construction ne doit pas devenir un objet de transport. La façade renvoie des `Emprunt`, pas des vues HTTP.
- **Exclure le CLI de la couverture.** Le `Demo` exécute les scénarios mais ne porte pas de règle ; le compter ferait baisser la mesure sans améliorer le métier.
- **Un événement n'est pas une transaction.** L'annulation d'un retour restaure l'objet, pas les messages déjà envoyés. Cette limite est assumée et documentée dans le chapitre 10.

## Pour aller plus loin

Relisez le chapitre 1 après le chapitre 10 : les trois décisions notées dans `notes.md` doivent maintenant avoir un nom, une classe et un test. Le prochain tome de la série peut reprendre ce projet pour ajouter la persistance, les transactions ou une API HTTP ; les patrons choisis ici resteront les points d'articulation.
