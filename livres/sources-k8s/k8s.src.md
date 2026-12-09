% Kubernetes avancé : Helm, RBAC, ingress, autoscaling, sondes et jobs sur kind
<style>
/* propre au tome Kubernetes avancé : étiquette « Résultat » et sorties longues */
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
  <div class="t">Kubernetes<br>avancé</div>
  <div class="s">Helm, RBAC, ingress, autoscaling,<br>sondes et jobs sur un cluster kind</div>
  <div class="rule"></div>
  <div class="m">Kubernetes 1.37 · Helm 4.3 · Java 17 · kind 0.33<br>rolling update, PDB, ConfigMap, Secret, porte de vérification</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingt-huitième de la série. Il reprend le fil rouge de la bibliothèque — un catalogue, des livres, un service HTTP — et le fait tourner sur un vrai cluster Kubernetes, installé sur le poste. Le tome *Docker et Kubernetes* posait les premiers objets ; celui-ci va plus loin : empaqueter la pile dans un chart Helm, la protéger par RBAC, l'exposer par un Ingress, la dimensionner avec un HPA, exécuter des traitements ponctuels et déployer sans coupure.

Le parti pris est opérationnel. Chaque notion est vue à travers une commande, un objet Kubernetes et une sortie réelle. On ne se contente pas d'écrire un YAML : on vérifie qu'il est accepté, qu'il produit l'effet attendu, et qu'il se nettoie sans laisser de restes.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box clair" markdown="1">
Des résultats exécutés, pas des captures d'écran

Toutes les sorties marquées **Résultat** viennent de `code/bibliotheque-k8s` et ont été produites par `executer.py` sur la machine de l'auteur : cluster kind supprimé puis recréé, image construite avec ses tests, scripts exécutés chapitre par chapitre. Les noms de Pods, les adresses IP, les durées et les horodatages changent d'une campagne à l'autre ; les statuts, les compteurs et les décisions sont reproductibles.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven 3.9, Python 3, Git Bash sous Windows et Docker en marche. Il faut aussi trois binaires : `kubectl`, `kind` et `helm`, installés par winget ou depuis les sites officiels. Le chapitre 1 crée un cluster d'un seul nœud ; les scripts retrouvent `kind` et `helm` dans les répertoires winget si le `PATH` n'est pas encore rechargé. Comptez 25 à 35 minutes pour la première campagne : les images `kindest/node`, `eclipse-temurin`, `ingress-nginx`, `metrics-server` et `curlimages/curl` sont téléchargées une fois, puis réutilisées.
</div>

<h2 style="page-break-before: always">Sommaire</h2>

<div class="toc">
<p class="tp-part">Le banc et le paquet</p>
<p><span class="n">1</span>Le banc kind : un cluster sur le poste</p>
<p><span class="n">2</span>Le chart Helm : décrire la pile</p>
<p class="tp-part">Vivre et se protéger</p>
<p><span class="n">3</span>Sondes et ressources : survivre au démarrage</p>
<p><span class="n">4</span>RBAC : le moindre privilège</p>
<p><span class="n">5</span>Ingress et TLS : entrer par le nom</p>
<p class="tp-part">Adapter et exécuter</p>
<p><span class="n">6</span>HPA : mesurer, comparer, redimensionner</p>
<p><span class="n">7</span>Jobs et CronJobs : le travail fini</p>
<p class="tp-part">Changer sans casser</p>
<p><span class="n">8</span>Rolling update et PDB</p>
<p><span class="n">9</span>ConfigMap, Secret et test Helm</p>
<p><span class="n">10</span>La pile complète et la porte</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire</p>
<p><span class="n">C</span>Sources</p>
</div>

# Le banc kind : un cluster sur le poste {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce que kind installe et pourquoi il suffit pour ce livre ;
- créer un cluster d'un nœud et vérifier le contexte, le nœud et les versions ;
- construire l'image du service de la bibliothèque et la charger dans le nœud ;
- installer une première fois le chart Helm et joindre le service depuis un Pod client.
</div>

## Pourquoi un cluster local

Un cluster Kubernetes managé — EKS, AKS, GKE — demande un compte cloud, un réseau, une facture et des droits IAM. Pour apprendre Helm, RBAC ou un HPA, ces frais et ces délais masquent l'essentiel. Un cluster local supprime la carte bancaire et rend l'expérience reproductible : on supprime tout, on recrée, on recommence.

Docker Desktop propose Kubernetes, mais l'option était désactivée sur la machine de l'auteur (`State: disabled`, mode `kind`). Plutôt que de dépendre d'une case à cocher graphique, le livre utilise **kind** : *Kubernetes in Docker*. Un conteneur Docker joue le rôle de nœud, et un vrai plan de contrôle Kubernetes tourne dedans.

@@fig kind|Un nœud kind dans Docker : le poste fournit kubectl et helm, le conteneur fournit l'apiserver et les Pods.@@

Le compromis est le même qu'avec LocalStack au tome précédent. kind exécute les **vrais** binaires Kubernetes, mais dans un seul conteneur, sur une seule machine. Les problèmes de multi-nœuds, de réseau entre zones, de stockage distribué et de quotas cloud n'apparaissent pas. En revanche, tout ce qui concerne les manifestes, les contrôleurs, les sondes, les rôles, les Ingress et les budgets de perturbation se comporte comme sur un cluster managé.

<div class="box clair" markdown="1">
En clair

Un **nœud** est une machine qui exécute des Pods. Un **cluster** est un ensemble de nœuds pilotés par un plan de contrôle. kind met le plan de contrôle et les Pods dans le même conteneur : c'est un cluster minimal, pas un jouet. `kubectl` parle à l'apiserver exactement comme il parlerait à celui d'un cloud.
</div>

## Les outils et leurs versions

Trois binaires suffisent : `kubectl` pour parler à l'API, `kind` pour créer le cluster, `helm` pour empaqueter et installer. La campagne a utilisé :

| Outil | Version | Rôle |
|---|---|---|
| Java | 17.0.12 | compiler et exécuter le service |
| Maven | 3.9.16 | construire le jar et lancer les tests |
| Docker | 29.8.2 | construire l'image et héberger le nœud kind |
| kind | 0.33.0 | créer le cluster dans un conteneur |
| kubectl | 1.36.1 | client de l'API Kubernetes |
| Helm | 4.3.3 | installer, mettre à jour, revenir en arrière |
| Kubernetes | 1.37.0 | version du nœud kind |

Un écart de version entre le client et le serveur est normal : Kubernetes garantit la compatibilité du client sur une plage de versions. Le client 1.36.1 dialogue sans problème avec un serveur 1.37.0. Ne cherchez pas à aligner les trois chiffres au hasard ; lisez plutôt la matrice de compatibilité.

Sous Windows, les binaires s'installent avec winget ou se téléchargent depuis les sites officiels. Le lanceur `executer.py` sait retrouver `kind` et `helm` dans les répertoires winget lorsque le `PATH` de Git Bash ne les contient pas. C'est un détail de poste, pas de Kubernetes : le script résout le chemin une fois, puis travaille avec des variables.

## Créer le cluster

Le premier script vérifie les clusters kind existants, crée `biblio` s'il manque, puis affiche le contexte, le plan de contrôle, le nœud et les versions.

@@cmd ch01/01-cluster@@

Le cluster porte le nom `biblio`. Le contexte courant est `kind-biblio`, ce qui évite de piloter par erreur un autre cluster. `kubectl cluster-info` montre l'apiserver ; `kubectl get nodes` montre un nœud `Ready`. Le rôle `control-plane` signifie que ce nœud héberge l'apiserver, etcd, le scheduler et le controller-manager. Sur kind, il exécute aussi les Pods applicatifs, contrairement à un cluster de production où les nœuds de contrôle sont souvent réservés.

La version serveur `v1.37.0` vient de l'image `kindest/node:v1.37.0`. La version client peut être légèrement différente ; c'est attendu. Le fichier de configuration kubeconfig est écrit dans `~/.kube/config` et le contexte ajouté automatiquement.

<div class="box piege" markdown="1">
Piège — croire que `kind delete cluster` nettoie la release

`kind delete cluster` supprime le conteneur et donc tous les objets Kubernetes, mais pas les fichiers de votre projet ni les images Docker construites localement. Inversement, `helm uninstall` ne supprime que la release : le namespace et les objets créés hors chart restent. Les deux nettoyages sont distincts ; le chapitre 10 les utilise séparément.
</div>

## Le service de la bibliothèque

Le service est volontairement petit : un `HttpServer` du JDK, cinq livres, des endpoints de santé et un endpoint de travail. Pas de framework, pas de base de données. Ce choix réduit le bruit : quand un Pod ne démarre pas, la cause est dans Kubernetes, pas dans Spring.

@@frag java src/main/java/fr/exemple/bibliotheque/k8s/Principal.java|serveur.createContext("/sante"|serveur.setExecutor@@

Chaque endpoint a un rôle précis. `/sante` répond `200` tant que le service s'estime vivant ; `/pret` répond `200` tant qu'il s'estime prêt à recevoir du trafic. Les deux peuvent diverger : un service peut être vivant mais pas prêt, par exemple pendant un chargement. `/panne` et `/panne-totale` sont des boutons d'atelier pour provoquer cette divergence ; `/retour` remet l'état à zéro. `/livres` renvoie le catalogue JSON et `/version` renvoie la version lue dans la variable d'environnement `BIBLIOTHEQUE_VERSION`.

Le mode `export` du programme sert au Job du chapitre 7 : il écrit `catalogue.json` dans `/export` puis s'arrête. Le mode `echec` écrit une erreur et sort avec le code 2, pour fabriquer un Job en échec.

@@frag java src/main/java/fr/exemple/bibliotheque/k8s/Principal.java|private static void exporter|private static void sonde@@

Onze tests JUnit couvrent le JSON, le catalogue, l'état des sondes et la durée du travail. Ils ne testent pas Kubernetes ; ils testent le programme que Kubernetes exécute. C'est une séparation saine : les tests unitaires restent rapides, et la campagne vérifie l'intégration réelle.

## Construire l'image

Le `Dockerfile` part d'un JRE 17, crée un utilisateur non privilégié, copie le jar déjà construit et déclare le port 8080.

@@file dockerfile Dockerfile@@

Deux détails comptent pour la suite. L'utilisateur `10001` n'est pas root : les manifestes imposent `runAsNonRoot` et un système de fichiers racine en lecture seule. Le jar est copié depuis `target/`, ce qui suppose que Maven a construit avant Docker.

C'est exactement le piège qui a coûté la première campagne. Le fichier `.dockerignore` ignorait `target/` ; Docker ne trouvait donc pas le jar et la construction échouait. La correction consiste à ne conserver que `.git/` dans `.dockerignore`, puisque le contexte doit inclure le jar. Une autre solution serait un build multi-étapes qui compile dans l'image ; elle est plus longue et inutile ici.

Le script compile, teste, construit l'image, la charge dans le nœud kind, puis vérifie ce que containerd voit.

@@cmd ch01/02-image@@

`mvn -q package` a lancé les onze tests avant de produire le jar. `docker build` a créé `bibliotheque-k8s:1.0`. `kind load docker-image` a copié l'image dans le nœud ; sans cette étape, le kubelet chercherait l'image sur Docker Hub et échouerait avec `ErrImagePull`. `crictl images` confirme que containerd, le runtime du nœud, connaît l'image.

La taille d'environ 110 Mo vient du JRE. Une image plus petite serait possible avec un JRE allégé ou un binaire natif ; ce n'est pas le sujet du livre. Ce qui compte est le cycle : **construire, charger, vérifier**.

<div class="box piege" markdown="1">
Piège — `imagePullPolicy: IfNotPresent` et le cache

Le chart utilise `IfNotPresent`. Si vous reconstruisez l'image avec le même tag `1.0` sans la recharger dans kind, le nœud peut continuer à utiliser l'ancienne copie. Pour une démonstration, changez de tag (`1.1`) ou rechargez explicitement l'image. En production, on utilise un tag immuable, souvent un digest, et `Always` sur les environnements qui doivent suivre le registre.
</div>

## Première installation

Le chart est installé dans le namespace `biblio`, avec `--wait` pour que Helm attende que les ressources soient prêtes. Un Pod `client` muni de curl sert à joindre le service depuis l'intérieur du cluster.

@@cmd ch01/03-installation@@

La sortie montre la chaîne complète : un Deployment, un ReplicaSet, un Pod, un Service et une release Helm. Le Pod est `Running` et `1/1` ; le Service `bibliotheque` écoute sur le port 80 et vise le port nommé `http` des Pods. Le client curl appelle `http://bibliotheque/version` et reçoit du JSON.

Le nom `bibliotheque` vient de la release Helm, pas du chart. Le chart s'appelle `bibliotheque`, la release aussi ; les helpers construisent les noms à partir de `.Release.Name`. Si vous installez deux releases du même chart dans deux namespaces, les noms restent identiques dans chaque namespace, ce qui est voulu.

Le Service n'est pas exposé hors du cluster. C'est normal : le chapitre 5 ajoutera un Ingress. Pour l'instant, seul le Pod client peut l'atteindre, et c'est suffisant pour vérifier que l'application répond.

## TP guidé

1. Supprimez le cluster avec `kind delete cluster --name biblio`, puis rejouez le chapitre 1. Relevez les différences de noms de Pods et d'adresses IP.
2. Modifiez le catalogue pour ajouter un sixième livre, reconstruisez l'image avec le tag `1.1`, chargez-la et installez avec `--set image.tag=1.1`. Vérifiez `/livres`.
3. Lancez `kubectl get pods -n biblio -o wide` et notez l'adresse du Pod. Appelez `/version` directement sur cette adresse depuis le Pod client. Pourquoi le Service reste-t-il utile ?
4. Provoquez `ErrImagePull` en installant avec un tag inexistant. Lisez `kubectl describe pod`. Corrigez avec un tag présent.
5. Pourquoi `kind load docker-image` est-il nécessaire avec kind, alors qu'un cluster cloud tire l'image d'un registre ?

## Exercices

1. Quelle est la différence entre un nœud, un Pod et un conteneur ?
2. Pourquoi le plan de contrôle kind peut-il exécuter des Pods applicatifs ?
3. Que signifie un écart entre kubectl 1.36.1 et Kubernetes 1.37.0 ?
4. Pourquoi le `Dockerfile` crée-t-il un utilisateur 10001 ?
5. Que se passe-t-il si le jar n'est pas dans le contexte Docker ?
6. Pourquoi le Service n'est-il pas joignable depuis le poste sans port-forward ou Ingress ?

## À retenir

- kind crée un vrai cluster Kubernetes dans un conteneur Docker.
- `kubectl` et `helm` parlent au même apiserver ; le contexte évite de se tromper de cluster.
- Le service est un jar Java 17 sans framework, avec des endpoints de santé et de travail.
- Le jar doit être dans le contexte Docker ; `.dockerignore` ne doit pas exclure `target/`.
- `kind load docker-image` rend l'image visible du kubelet sans registre.
- Le Service donne un nom stable à des Pods éphémères ; il ne sort pas du cluster.

# Le chart Helm : décrire la pile {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer un chart, une release et une révision ;
- lire l'anatomie d'un chart : valeurs, modèles, helpers, manifests ;
- produire les manifests sans installer, puis installer et vérifier ;
- modifier une valeur, observer l'historique et revenir à une révision antérieure.
</div>

## Pourquoi un chart

Un fichier YAML décrit un objet. Une application en décrit plusieurs : un Deployment, un Service, une ConfigMap, un Secret, parfois un Ingress, un HPA, un PDB, un Job. Les copier à la main crée des divergences : le nom du Service ne correspond plus au selector, la ConfigMap n'est pas mise à jour, le namespace est oublié.

Helm introduit trois idées. Le **chart** est un paquet de modèles et de valeurs par défaut. La **release** est une installation nommée de ce chart dans un namespace. La **révision** est une version de cette release ; chaque `install`, `upgrade` ou `rollback` crée une révision.

@@fig chart|Les valeurs alimentent les modèles ; le résultat est appliqué à l'API et conservé comme release révisable.@@

Le chart de l'atelier s'appelle `bibliotheque`, version `0.1.0`, et installe l'application `1.0`. Cette distinction entre version du chart et version de l'application est utile : on peut corriger un modèle sans changer l'image, ou changer l'image sans changer la structure du chart.

## Anatomie du chart

Le script liste les fichiers, vérifie le chart avec `helm lint`, affiche les types d'objets que le chart produirait et un extrait des valeurs par défaut.

@@cmd ch02/01-structure@@

`helm lint` ne valide pas le cluster ; il vérifie la syntaxe, les valeurs obligatoires et quelques conventions. Un lint réussi ne garantit pas que l'objet sera accepté par l'apiserver, mais il attrape les erreurs de template les plus courantes.

`helm template` rend les modèles sans rien installer. C'est l'outil à utiliser avant tout `install` : on voit exactement les objets, on peut les comparer, les coller dans un ticket ou les valider avec `kubectl apply --dry-run=server`. Le `grep '^kind:'` montre les types produits avec les valeurs par défaut : un Deployment, un Service, une ConfigMap, un Secret, un ServiceAccount, un Role/RoleBinding et un Pod de test Helm. L'Ingress, le HPA, le PDB et le Job sont conditionnels et n'apparaissent pas tant que leurs valeurs ne sont pas activées.

<div class="box clair" markdown="1">
En clair

Un **template** est un fichier YAML avec des trous. Les trous sont remplis par les valeurs et par les fonctions Helm. Le résultat doit être un YAML valide pour Kubernetes. Si un template contient une condition fausse, il ne produit rien : c'est ainsi que l'on active ou désactive un Ingress sans supprimer le fichier.
</div>

## Les valeurs

Les valeurs par défaut décrivent un déploiement minimal : une réplique, l'image `1.0`, un Service ClusterIP, pas d'Ingress, pas de HPA, pas de PDB, pas de Job.

@@frag yaml helm/bibliotheque/values.yaml|replicaCount: 1|service:@@

Chaque valeur a un défaut raisonnable pour l'atelier, pas pour la production. `replicaCount: 1` suffit pour démarrer ; le chapitre 8 passera à trois. `imagePullPolicy: IfNotPresent` évite de télécharger à chaque démarrage, mais suppose que l'image est présente ou publiée. `secret.jeton: jeton-atelier` est un secret de démonstration, jamais un secret réel.

Les valeurs de ressources et de sondes sont groupées plus bas. Elles seront exploitées aux chapitres 3 et 6. Les valeurs d'autoscaling, de PDB, de RBAC, de Job et de CronJob sont désactivées par défaut : le chart peut ainsi servir de base simple, puis s'enrichir au fil des chapitres.

@@frag yaml helm/bibliotheque/values.yaml|strategy:|probes:@@

## Les modèles et les helpers

Le Deployment est le modèle central. Il montre les helpers, les annotations de checksum, la stratégie de mise à jour, le compte de service, les sondes et le contexte de sécurité.

@@frag yaml helm/bibliotheque/templates/deployment.yaml|spec:|envFrom:@@

Les helpers `bibliotheque.nom`, `bibliotheque.labels` et `bibliotheque.selecteurs` centralisent les noms et les étiquettes. Sans eux, chaque modèle répéterait les mêmes chaînes et une faute de frappe casserait le selector. Le helper `bibliotheque.compte` choisit le ServiceAccount `bibliotheque` si RBAC est activé, sinon `default`.

Les deux annotations `checksum/config` et `checksum/secret` calculent une empreinte du ConfigMap et du Secret. Quand leur contenu change, l'empreinte du Pod change, ce qui déclenche un rollout. Sans cette astuce, modifier une ConfigMap ne redémarre pas les Pods : les variables d'environnement sont lues au démarrage du conteneur. Le chapitre 9 le démontre.

Le Deployment utilise `maxSurge: 1` et `maxUnavailable: 0` : un Pod supplémentaire peut être créé, mais aucun Pod prêt ne doit être retiré avant que le nouveau soit prêt. C'est la stratégie expliquée au chapitre 8.

## Installer et lire le manifeste

Le script crée le namespace, installe la release, affiche son état, les types d'objets réellement créés, les Pods et une réponse du service.

@@cmd ch02/02-installation@@

La release est `deployed` en révision 1. Les objets rendus sont les mêmes que ceux du `helm template`, plus les objets créés par Kubernetes lui-même : le ReplicaSet et le Pod ne sont pas dans le chart, ils sont produits par le contrôleur Deployment. C'est une distinction essentielle : Helm crée le Deployment ; le contrôleur Kubernetes crée et maintient les Pods.

Le Pod porte plusieurs étiquettes : `app.kubernetes.io/name=bibliotheque`, `app.kubernetes.io/instance=bibliotheque`, `pod-template-hash=...`. Le selector du Service utilise les deux premières ; le hash distingue les Pods de deux ReplicaSets lors d'un rollout.

## Modifier et revenir

Le script passe à deux répliques, affiche l'historique, revient à la révision 1, puis affiche de nouveau l'historique et les Pods.

@@cmd ch02/03-modification@@

`helm upgrade --set replicaCount=2` crée la révision 2. Le Deployment passe à deux réplicas et un second Pod apparaît. `helm rollback bibliotheque 1` crée une révision 3 qui réapplique le contenu de la révision 1 : une seule réplique désirée. Sur la sortie, le second Pod est encore en `Terminating` au moment de la mesure ; il disparaît quelques secondes plus tard. L'historique garde les trois révisions.

Le rollback n'efface pas la révision 2 : il ajoute une révision. C'est volontaire, pour que l'on puisse revenir au changement annulé. En cas d'incident, `helm history` et `helm rollback` sont plus sûrs qu'un `kubectl apply` manuel, car ils restaurent l'ensemble cohérent des objets du chart.

<div class="box piege" markdown="1">
Piège — confondre `helm rollback` et `kubectl rollout undo`

`helm rollback` restaure tous les objets du chart à une révision Helm. `kubectl rollout undo` ne concerne qu'un Deployment et revient au ReplicaSet précédent. Si vous avez modifié un Service ou une ConfigMap en dehors de Helm, le rollback Helm peut les écraser ou les ignorer selon qu'ils sont gérés par la release. Choisissez un seul propriétaire : ici, Helm.
</div>

## TP guidé

1. Modifiez `values.yaml` pour que le message de la ConfigMap soit « catalogue de démonstration ». Rendez le chart avec `helm template` et vérifiez la ligne `MESSAGE`.
2. Installez une seconde release nommée `biblio-test` dans un namespace `biblio-test`. Les deux Services portent-ils le même nom ? Pourquoi est-ce sans danger ?
3. Utilisez `helm upgrade --set image.tag=absent` puis `kubectl get pods`. Que voyez-vous ? Revenez à la révision précédente avec `helm rollback`.
4. Comparez `helm get manifest bibliotheque -n biblio` et `kubectl get all -n biblio`. Quels objets manquent dans le manifeste Helm, et pourquoi ?
5. Pourquoi `helm lint` ne suffit-il pas à garantir qu'un chart s'installera ?

## Exercices

1. Différenciez chart, release et révision.
2. À quoi servent les helpers `bibliotheque.labels` et `bibliotheque.selecteurs` ?
3. Pourquoi les annotations `checksum/config` déclenchent-elles un rollout ?
4. Que fait `helm rollback` aux révisions intermédiaires ?
5. Pourquoi un rollback Helm est-il préférable à une série de `kubectl apply` après un incident ?

## À retenir

- Un chart est un paquet de modèles et de valeurs ; une release est une installation nommée ; une révision est son historique.
- `helm lint` et `helm template` vérifient avant d'installer.
- Les helpers évitent de répéter noms et étiquettes.
- Les checksums de ConfigMap et Secret déclenchent les rollouts.
- `helm rollback` restaure un ensemble cohérent et ajoute une révision.
- Helm crée les objets de haut niveau ; les contrôleurs Kubernetes créent les Pods.

# Sondes et ressources : survivre au démarrage {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer startup, readiness et liveness ;
- lire les sondes d'un Deployment et l'état d'un Pod ;
- provoquer une panne de préparation et observer la sortie du Service ;
- provoquer une panne totale et observer le redémarrage du conteneur ;
- comprendre requests, limits et le risque d'OOMKilled.
</div>

## Pourquoi des sondes

Kubernetes ne sait pas, par défaut, si un conteneur est prêt à recevoir du trafic. Un processus Java peut être lancé mais encore en train de charger son catalogue ; un service peut avoir perdu sa connexion à une dépendance ; un thread peut être bloqué. Sans sonde, le Service envoie du trafic à un Pod qui ne peut pas répondre.

Les sondes transforment une question métier — « es-tu prêt ? » — en un appel HTTP périodique. Le kubelet interroge le conteneur, interprète le code de réponse et prend une décision. Trois sondes se partagent le travail.

@@fig sondes|Startup protège le démarrage ; readiness retire du trafic ; liveness redémarre un conteneur bloqué.@@

<div class="box clair" markdown="1">
En clair

**Startup** : « as-tu fini de démarrer ? » Tant qu'elle échoue, les deux autres sont ignorées. **Readiness** : « peux-tu recevoir du trafic maintenant ? » Si elle échoue, le Pod est retiré des EndpointSlices du Service, sans être tué. **Liveness** : « es-tu encore vivant ? » Si elle échoue trop longtemps, le kubelet redémarre le conteneur.
</div>

## Les trois sondes dans le chart

Le Deployment déclare les trois sondes sur le même port nommé `http`.

@@frag yaml helm/bibliotheque/templates/deployment.yaml|startupProbe:|lifecycle:@@

La startup interroge `/sante` toutes les 2 secondes, avec 30 essais : elle tolère jusqu'à 60 secondes de démarrage. La readiness interroge `/pret` toutes les 3 secondes, avec 2 échecs tolérés. La liveness interroge `/sante` toutes les 5 secondes, avec 3 échecs tolérés, soit environ 15 secondes avant redémarrage.

Les valeurs sont dans `probes` et peuvent être ajustées sans modifier le template. Pour une application Java qui démarre en 20 secondes, une startup de 60 secondes est confortable. Pour un service qui démarre en 2 secondes, elle retarde inutilement la détection d'un vrai problème. Les seuils se règlent avec des mesures, pas au hasard.

## Observer l'état

Le script affiche les sondes du Deployment, l'état du Pod et les EndpointSlices du Service.

@@cmd ch03/01-sondes@@

`describe pod` montre `Ready: True`, le nombre de redémarrages et les trois sondes avec leurs périodes. L'EndpointSlice liste l'adresse du Pod et le port 8080 : c'est cette liste que le Service utilise pour router. Un Pod prêt a une entrée ; un Pod non prêt n'en a pas.

Le nom de l'EndpointSlice contient un hash et le nom du Service. Kubernetes crée et met à jour ces objets automatiquement ; on ne les édite pas à la main. En cas de doute sur la disponibilité d'un Service, `kubectl get endpointslice` est souvent plus parlant que `kubectl get pods`.

## Une panne de préparation

Le script appelle `/pret`, déclenche `/panne`, attend huit secondes, inspecte les EndpointSlices, tente une requête puis appelle `/retour`.

@@cmd ch03/02-panne@@

Avant la panne, `/pret` répond `200` avec `"etat":"ok"`. Après `/panne`, l'état en mémoire passe à `pret=false`. La readiness échoue deux fois, le Pod devient `NotReady`, et l'EndpointSlice marque l'adresse avec `ready=false`. Le client curl reçoit alors `HTTP 000` : le Service n'a plus de backend prêt.

Le Pod n'a pas redémarré. C'est le comportement voulu : une readiness qui échoue retire du trafic, elle ne tue pas le processus. Après `/retour`, la readiness réussit de nouveau et l'adresse redevient `ready=true`. Le service est de nouveau joignable.

Le script appelle `/retour` **par l'adresse du Pod**, pas par le Service. C'est volontaire : tant que la readiness échoue, le Service ne route plus vers le Pod. Passer par l'adresse du Pod montre que le processus est toujours vivant et capable de répondre ; seule la porte du Service est fermée.

<div class="box piege" markdown="1">
Piège — mettre une dépendance externe dans la liveness

Si la liveness dépend d'une base de données, une panne de la base fait redémarrer tous les Pods en boucle, ce qui aggrave l'incident. La liveness doit tester la capacité du processus à fonctionner, pas la disponibilité de ses dépendances. La readiness, elle, peut tester une dépendance : retirer du trafic est moins violent que redémarrer.
</div>

## Une panne totale et le redémarrage

Le script déclenche `/panne-totale`, attend 22 secondes, puis inspecte les redémarrages et le dernier état.

@@cmd ch03/03-ressources@@

`/panne-totale` met `pret=false` et `vivant=false`. La readiness échoue immédiatement, la liveness échoue après trois périodes, et le kubelet redémarre le conteneur. Le Pod reste le même, mais le compteur `RESTARTS` augmente et `Last State` indique `Error` avec un code de sortie.

Au redémarrage, l'état en mémoire est recréé : `pret` et `vivant` repassent à `true`. Le conteneur redevient prêt, et l'EndpointSlice le réintègre. C'est une propriété importante : une panne injectée en mémoire disparaît au redémarrage. En production, une vraie panne de dépendance ne disparaît pas ; c'est pourquoi la liveness doit rester prudente.

Le code de sortie peut varier selon la manière dont le conteneur est arrêté. Ici `143` vaut `128 + 15` : le kubelet a envoyé `SIGTERM`, le shutdown hook Java s'est exécuté, puis le processus s'est arrêté. Ce n'est pas un crash de la JVM. Ce qui compte est la séquence : échec de liveness, redémarrage, retour à un état sain.

## Requests et limits

Le Pod demande `100m` de CPU et `96Mi` de mémoire, et ne peut pas dépasser `500m` et `192Mi`.

@@frag yaml helm/bibliotheque/values.yaml|resources:|probes:@@

Une **request** est ce que le scheduler réserve pour placer le Pod. Une **limit** est le plafond imposé par le noyau. Si un conteneur dépasse sa limite CPU, il est ralenti (*throttled*) ; s'il dépasse sa limite mémoire, il est tué (`OOMKilled`). La request CPU est aussi la base de calcul du HPA : sans elle, le pourcentage d'utilisation n'a pas de sens.

Le choix `100m / 500m` laisse de la marge pour les pics, tout en réservant peu. Le choix `96Mi / 192Mi` est confortable pour un JRE 17 qui sert cinq livres. Pour une vraie application, mesurez la consommation au repos et en charge, puis fixez la request au niveau observé et la limite avec une marge explicite.

<div class="box piege" markdown="1">
Piège — la limite mémoire trop basse

Un JRE peut consommer plus que prévu à cause du tas, des métadonnées, des threads et des buffers. Une limite mémoire trop basse provoque des `OOMKilled` difficiles à diagnostiquer : le processus disparaît sans exception Java. Surveillez `kubectl top pod`, les événements et `Last State`. Si le conteneur est tué par le noyau, aucune stack trace n'apparaîtra dans les logs.
</div>

## TP guidé

1. Modifiez `probes.readiness.periodSeconds` à 1 et `failureThreshold` à 1. Rejouez la panne : combien de temps le Service met-il à retirer le Pod ?
2. Supprimez la startupProbe et démarrez avec un délai artificiel dans le code. Que se passe-t-il si la liveness juge le conteneur avant la fin du démarrage ?
3. Réglez la limite mémoire à `32Mi` et provoquez une charge. Cherchez `OOMKilled` dans `kubectl describe pod`.
4. Pourquoi la request CPU est-elle nécessaire au HPA du chapitre 6 ?
5. Une readiness qui échoue redémarre-t-elle le conteneur ? Justifiez avec la sortie du chapitre.

## Exercices

1. Donnez la différence entre readiness et liveness en une phrase.
2. Pourquoi la startupProbe existe-t-elle, alors qu'on pourrait augmenter les seuils de liveness ?
3. Que devient l'EndpointSlice quand la readiness échoue ?
4. Pourquoi une liveness qui teste la base de données est-elle dangereuse ?
5. Que signifie `OOMKilled` et où le voit-on ?
6. Pourquoi la request CPU conditionne-t-elle le calcul du HPA ?

## À retenir

- Startup protège le démarrage, readiness gère le trafic, liveness redémarre.
- Une readiness en échec retire le Pod du Service sans le tuer.
- Une liveness en échec redémarre le conteneur ; l'état en mémoire est perdu.
- Une request réserve des ressources ; une limit plafonne.
- Le dépassement CPU ralentit ; le dépassement mémoire tue.
- La request CPU est la base du pourcentage utilisé par le HPA.

# RBAC : le moindre privilège {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer authentification et autorisation ;
- comprendre un ServiceAccount, un Role et un RoleBinding ;
- vérifier les droits avec `kubectl auth can-i` sans lancer de Pod ;
- provoquer un refus réel et lire le message de l'apiserver ;
- comprendre pourquoi le jeton du ServiceAccount n'est pas monté par défaut ici.
</div>

## Deux questions différentes

Quand une requête arrive à l'apiserver, deux questions se posent dans l'ordre. **Qui es-tu ?** C'est l'authentification : certificat client, jeton, compte cloud, ou identité simulée. **As-tu le droit ?** C'est l'autorisation : RBAC compare l'identité, le verbe, la ressource et le namespace à un ensemble de règles.

Un utilisateur humain et un Pod sont deux identités différentes. L'utilisateur qui tape `kubectl` utilise le certificat de son kubeconfig. Un Pod utilise un **ServiceAccount**, une identité interne au cluster. Par défaut, un Pod reçoit le ServiceAccount `default` de son namespace, et Kubernetes monte un jeton dans le conteneur. Ce jeton permet au processus d'appeler l'apiserver avec les droits du ServiceAccount.

@@fig rbac|La requête traverse l'authentification puis RBAC ; le Role ne vaut que dans son namespace.@@

Dans ce livre, le service n'a pas besoin d'appeler l'apiserver. Le chart crée donc un ServiceAccount dédié, mais désactive le montage automatique du jeton (`automountServiceAccountToken: false`). C'est une réduction de surface : un processus compromis ne trouve pas de jeton à voler.

<div class="box clair" markdown="1">
En clair

Un **ServiceAccount** est une identité pour les processus qui tournent dans le cluster. Un **Role** est une liste de permissions dans un namespace. Un **RoleBinding** attache un Role à un ServiceAccount, un utilisateur ou un groupe. Un **ClusterRole** et un **ClusterRoleBinding** font la même chose au niveau du cluster entier.
</div>

## Le compte, le rôle, le lien

Le ServiceAccount s'appelle `bibliotheque`. Le Role `bibliotheque-lecteur` autorise la lecture des Pods, des journaux de Pods et des ConfigMaps. Le RoleBinding relie les deux.

@@file yaml helm/bibliotheque/templates/serviceaccount.yaml@@

@@frag yaml helm/bibliotheque/templates/role.yaml|rules:|RoleBinding@@

Le Role distingue les ressources et les verbes. `pods` et `pods/log` sont deux ressources différentes : lire les journaux n'est pas la même permission que lire la fiche d'un Pod. `configmaps` est en lecture seule. Aucun verbe `delete`, `create` ou `update` n'apparaît. Aucune ressource `secrets` n'apparaît.

Le RoleBinding référence le Role par son nom et le ServiceAccount par son nom et son namespace. Le namespace est obligatoire : un ServiceAccount appartient toujours à un namespace. Le RoleBinding, lui, est namespace-scoped, comme le Role.

Le script affiche le compte, le Role, le RoleBinding et la liste des permissions effectives.

@@cmd ch04/01-compte@@

`kubectl auth can-i --list --as=...` montre les règles regroupées par groupe d'API. Les lignes `pods` et `pods/log` avec `get, list, watch` viennent du Role. Les lignes sur les ConfigMaps aussi. Les secrets, les Deployments et les suppressions n'apparaissent pas. Les entrées `selfsubject*` et les URL de découverte (`/api`, `/healthz`, `/version`) sont fournies par Kubernetes à toute identité authentifiée : elles permettent de s'auto-vérifier et de découvrir l'API, pas de lire les données du namespace.

## Vérifier sans agir

`kubectl auth can-i` interroge l'apiserver avec l'identité indiquée. C'est un test à blanc : aucune ressource n'est créée ou supprimée.

@@cmd ch04/02-verifications@@

Cinq réponses : oui pour lister les Pods, oui pour lire les journaux, non pour supprimer un Pod, non pour lister les secrets, non pour créer un Deployment. Ces réponses sont exactement celles que le Role permet ou refuse. Le test est rapide et ne dépend pas de l'application.

## Un refus réel

Les tests `can-i` sont pratiques, mais un vrai refus prouve que l'apiserver applique bien les règles. Le script utilise l'identité du ServiceAccount pour lister les Pods, lire les secrets et supprimer un Pod.

@@cmd ch04/03-refus@@

La première commande réussit : lister les Pods est autorisé. La deuxième échoue avec `Forbidden` : RBAC refuse la lecture des secrets. La troisième échoue aussi : supprimer un Pod n'est pas dans le Role. Le message indique l'utilisateur, le verbe, la ressource et le namespace ; c'est le premier endroit à lire en cas de `403`.

Le fait que le ServiceAccount puisse lister les Pods peut surprendre : pourquoi un service qui ne parle pas à l'apiserver a-t-il des droits ? C'est un choix pédagogique du chart, pour montrer un Role utile et des refus symétriques. Dans une application réelle, un service qui n'appelle pas l'apiserver n'a besoin d'aucun Role ; on supprimerait le RoleBinding ou l'on désactiverait RBAC.

<div class="box piege" markdown="1">
Piège — le jeton monté par défaut

Si vous oubliez `automountServiceAccountToken: false`, Kubernetes monte un jeton dans `/var/run/secrets/kubernetes.io/serviceaccount/token`. Ce jeton est une identité valide. Un attaquant qui obtient un shell dans le conteneur peut l'utiliser pour appeler l'apiserver avec les droits du ServiceAccount. Ne montez le jeton que si l'application en a besoin, et donnez alors le minimum de droits.
</div>

## Ce que RBAC ne fait pas

RBAC autorise ou refuse des appels à l'apiserver. Il ne filtre pas le trafic réseau entre Pods, ne protège pas les secrets au repos et ne remplace pas une politique de sécurité de Pod. Un Pod autorisé à lire un Secret peut le lire en clair, même si le Secret est chiffré dans etcd. Un Pod compromis peut appeler n'importe quelle adresse réseau accessible, sauf si un NetworkPolicy l'en empêche.

C'est pourquoi le chart combine plusieurs protections : utilisateur non root, système de fichiers racine en lecture seule, suppression de toutes les capacités Linux, profil seccomp `RuntimeDefault`, absence de jeton. RBAC est une couche parmi d'autres, pas un bouclier unique.

## TP guidé

1. Ajoutez au Role la permission de lire les secrets, appliquez avec `helm upgrade`, puis rejouez `can-i list secrets`. Que répondez-vous à un collègue qui demande « juste pour déboguer » ?
2. Créez un Role `lecteur-journaux` qui n'autorise que `get` et `list` sur `pods/log`, liez-le à un second ServiceAccount et vérifiez les refus.
3. Utilisez `kubectl auth can-i --list --as=system:serviceaccount:biblio:default`. Quels droits le compte par défaut possède-t-il ?
4. Expliquez pourquoi `pods` et `pods/log` sont deux ressources distinctes.
5. Pourquoi un Role ne peut-il pas autoriser une ressource dans un autre namespace ?

## Exercices

1. Différenciez authentification et autorisation.
2. À quoi sert un ServiceAccount dans un Pod ?
3. Pourquoi le chart désactive-t-il le montage du jeton ?
4. Que signifie un `403 Forbidden` renvoyé par l'apiserver ?
5. Quelle est la différence entre Role et ClusterRole ?
6. RBAC protège-t-il le réseau entre Pods ? Justifiez.

## À retenir

- L'authentification identifie ; RBAC autorise.
- Un ServiceAccount est l'identité d'un processus dans le cluster.
- Un Role et un RoleBinding sont limités à un namespace.
- `kubectl auth can-i` teste les droits sans agir.
- `automountServiceAccountToken: false` supprime le jeton monté.
- RBAC ne remplace ni NetworkPolicy, ni sécurité de Pod, ni chiffrement.

# Ingress et TLS : entrer par le nom {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre pourquoi un Service ClusterIP ne suffit pas hors du cluster ;
- installer un contrôleur Ingress et vérifier son Service ;
- router une requête par le nom d'hôte et constater le `404` sans Host ;
- fabriquer un certificat d'atelier, créer un Secret TLS et servir HTTPS.
</div>

## Du Service au nom

Un Service ClusterIP donne une adresse stable à des Pods, mais cette adresse n'est valable qu'à l'intérieur du cluster. Pour exposer l'application, trois options existent : `kubectl port-forward` pour un test, un Service `NodePort` ou `LoadBalancer` pour exposer un port, ou un **Ingress** pour router par nom et par chemin.

L'Ingress n'est qu'un objet de configuration. Il ne fait rien tout seul : un **contrôleur Ingress** lit les objets Ingress et configure un proxy. Dans ce livre, le contrôleur est `ingress-nginx`, installé par Helm dans son propre namespace. Il reçoit les requêtes, lit l'en-tête `Host`, trouve la règle correspondante et transmet au Service.

@@fig ingress|Le contrôleur termine le TLS, lit le Host, puis route vers le Service et ses Pods prêts.@@

<div class="box clair" markdown="1">
En clair

Un **Ingress** dit « pour le nom `bibliotheque.test` et le chemin `/`, envoie vers le Service `bibliotheque` ». Un **contrôleur Ingress** est le programme qui applique cette règle. Sans contrôleur, l'objet Ingress est accepté par l'apiserver mais personne ne l'exécute.
</div>

## Installer le contrôleur

Le script ajoute le dépôt Helm, l'installe dans `ingress-nginx` et affiche les Pods et le Service.

@@cmd ch05/01-controleur@@

Deux réglages sont spécifiques à kind. Le Service du contrôleur est en `NodePort` : kind n'a pas de load-balancer cloud pour fournir une adresse externe. Les webhooks d'admission sont désactivés : ils exigent un certificat et une connectivité que kind ne fournit pas toujours simplement. Ces réglages sont des concessions au banc local, pas des recommandations de production.

Le contrôleur tourne dans le namespace `ingress-nginx`. Il surveille les objets Ingress de tous les namespaces. C'est pour cela qu'un Ingress créé dans `biblio` est vu par un contrôleur installé ailleurs.

## Activer l'Ingress du chart

Le chart contient un modèle d'Ingress désactivé par défaut. Le script l'active avec le nom d'hôte `bibliotheque.test`, puis teste avec et sans l'en-tête `Host`.

@@cmd ch05/02-ingress@@

`kubectl get ingress` montre l'hôte et le backend. `describe` affiche la règle et l'adresse du contrôleur. La requête avec `Host: bibliotheque.test` renvoie le catalogue, code `200`. Sans l'en-tête, le contrôleur reçoit l'adresse IP du Service et ne trouve aucune règle : il renvoie `404`. Le Service n'est jamais atteint.

Le script attend d'abord une réponse `200`, avec un délai borné à soixante secondes. Une règle qui vient d'être créée met quelques secondes à être chargée par le contrôleur ; lors de la mise au point, une requête lancée immédiatement a renvoyé `404` alors que l'Ingress était correct. C'est un faux négatif classique : l'attente évite de confondre une règle pas encore chargée avec un routage cassé.

Le Pod client curl utilise l'adresse interne du Service du contrôleur. C'est un raccourci d'atelier : depuis le poste, il faudrait un `port-forward` ou une entrée DNS. Ce qui compte est que le routage par Host fonctionne à l'intérieur du cluster.

<div class="box piege" markdown="1">
Piège — tester l'Ingress sans le Host

`curl http://adresse-du-controleur/livres` ne teste pas la règle `bibliotheque.test`. Le contrôleur route par Host ; sans Host, il tombe sur la règle par défaut, souvent un `404`. Utilisez `--header 'Host: bibliotheque.test'` ou `curl --resolve bibliotheque.test:80:IP`. Un `404` ne signifie pas forcément que le Service est cassé.
</div>

## Un certificat d'atelier

Le script fabrique un certificat auto-signé pour `bibliotheque.test`, crée un Secret TLS, active TLS dans le chart et appelle HTTPS en résolvant le nom vers l'adresse du contrôleur.

@@cmd ch05/03-tls@@

Le certificat a pour sujet `CN=bibliotheque.test` et une extension `subjectAltName=DNS:bibliotheque.test`. Les navigateurs modernes ignorent le CN et utilisent le SAN : sans cette extension, le certificat serait rejeté même pour le bon nom.

Le Secret TLS contient `tls.crt` et `tls.key`. Il est créé dans le namespace `biblio`, celui de l'Ingress. Le contrôleur lit le Secret et termine TLS. La requête `curl -sk --resolve bibliotheque.test:443:IP` force la résolution du nom vers l'adresse du contrôleur et ignore la vérification du certificat, puisque celui-ci est auto-signé. En production, on utiliserait cert-manager et Let's Encrypt, ou un certificat d'entreprise.

Le `-k` est un aveu : le certificat n'est pas approuvé par une autorité connue. Il ne faut pas le confondre avec une absence de chiffrement. Le trafic est bien chiffré ; seule l'identité du serveur n'est pas vérifiée. C'est acceptable pour un atelier, pas pour un service public.

## Ce que l'Ingress ne fait pas

L'Ingress route le trafic HTTP et HTTPS. Il ne fournit ni authentification, ni limitation de débit, ni pare-feu applicatif par défaut. Certaines de ces fonctions existent dans des annotations du contrôleur, mais elles varient d'un contrôleur à l'autre et ne font pas partie de la spécification Kubernetes. Pour un besoin de sécurité, préférez un composant dédié et documenté.

L'Ingress ne remplace pas non plus un Service : il référence un Service. Le Service continue de sélectionner les Pods et de maintenir les EndpointSlices. Si le Service n'a aucun Pod prêt, l'Ingress renvoie une erreur `503`, même si sa configuration est correcte.

## TP guidé

1. Ajoutez une seconde règle pour `catalogue.test` vers le même Service. Testez les deux Hosts avec le client curl.
2. Changez le chemin de `/` à `/api` et testez `/api/livres` et `/livres`. Que renvoie le contrôleur ?
3. Regénérez le certificat avec un SAN `DNS:bibliotheque.test,DNS:www.bibliotheque.test` et vérifiez les deux noms avec `openssl x509 -text`.
4. Pourquoi le Secret TLS doit-il être dans le même namespace que l'Ingress ?
5. Supprimez le contrôleur et testez l'Ingress. Que se passe-t-il ? Que prouve cet essai ?

## Exercices

1. Pourquoi un Service ClusterIP n'est-il pas joignable depuis le poste ?
2. Quelle est la différence entre un Ingress et un contrôleur Ingress ?
3. Que signifie un `404` renvoyé par le contrôleur ?
4. Pourquoi le certificat doit-il contenir un SAN ?
5. Pourquoi `curl -k` ne prouve-t-il pas que le certificat est valide ?
6. Que se passe-t-il si le Service cible n'a aucun Pod prêt ?

## À retenir

- Un Ingress est une configuration ; le contrôleur l'applique.
- Le routage se fait par Host et par chemin.
- Sans Host correspondant, le contrôleur renvoie `404`.
- Le Secret TLS doit être dans le namespace de l'Ingress.
- Un certificat auto-signé chiffre mais n'est pas approuvé.
- L'Ingress référence un Service ; il ne remplace ni le Service ni les Pods.

# HPA : mesurer, comparer, redimensionner {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre la boucle du HorizontalPodAutoscaler ;
- installer metrics-server sur kind et lire les mesures CPU ;
- activer un HPA avec un minimum, un maximum et une cible ;
- générer une charge réelle et observer le passage à quatre réplicas ;
- identifier les conditions sans lesquelles le HPA ne peut pas fonctionner.
</div>

## Ce que fait un HPA

Un Deployment maintient un nombre de réplicas. Le HorizontalPodAutoscaler (HPA) modifie ce nombre en fonction d'une mesure : CPU, mémoire, ou une métrique personnalisée. Il ne crée pas de nœuds ; si le cluster manque de capacité, c'est le Cluster Autoscaler — absent de kind — qui devrait intervenir.

La boucle est simple. Le HPA lit les mesures des Pods, calcule une moyenne, la compare à la cible et ajuste `replicas`. La formule pour une métrique de ressource est :

```text
réplicas désirés = plafond( réplicas actuels × mesure actuelle / cible )
```

Si deux Pods consomment 120 % de leur request CPU et que la cible est 60 %, le HPA demande `2 × 120 / 60 = 4` réplicas. Le résultat est borné par `minReplicas` et `maxReplicas`, puis lissé par une fenêtre de stabilisation pour éviter les oscillations.

@@fig hpa|metrics-server alimente l'API de métriques ; le HPA compare la moyenne à la cible et modifie le Deployment.@@

<div class="box clair" markdown="1">
En clair

Le HPA ne devine pas la charge. Il lit des mesures produites par le kubelet et agrégées par metrics-server. Sans metrics-server, le HPA affiche `<unknown>` et ne fait rien. Sans `requests.cpu`, il ne peut pas calculer de pourcentage. Les deux prérequis sont aussi importants que le YAML du HPA.
</div>

## Installer metrics-server

metrics-server interroge les kubelets et expose une API de métriques. Sur kind, les certificats des kubelets ne sont pas approuvés par le composant, d'où l'option `--kubelet-insecure-tls` utilisée dans l'atelier.

@@cmd ch06/01-metriques@@

Le script ajoute le dépôt Helm, installe metrics-server dans `kube-system`, attend la première mesure et affiche la consommation des nœuds et des Pods. `kubectl top nodes` prouve que la chaîne fonctionne : sans mesure, le HPA resterait aveugle.

L'option `--kubelet-insecure-tls` désactive la vérification du certificat du kubelet. C'est acceptable sur un cluster local dont on contrôle les composants ; en production, on configure une autorité de certification et on ne désactive pas cette vérification. Le livre montre le raccourci, pas la recommandation.

## Activer le HPA

Le chart contient un modèle de HPA désactivé. Le script l'active avec un minimum de 1, un maximum de 4 et une cible de 60 % de CPU.

@@cmd ch06/02-hpa@@

Le premier `kubectl get hpa` peut afficher `<unknown>` pour la mesure : metrics-server n'a pas encore publié de point. Le script attend jusqu'à 90 secondes. Une fois la mesure disponible, la colonne `TARGETS` montre un pourcentage, et `describe` détaille les métriques et les événements.

Le HPA cible le Deployment `bibliotheque`, pas les Pods individuellement. Il modifie `spec.replicas` du Deployment ; le ReplicaSet crée ou supprime des Pods. C'est une chaîne de contrôle : HPA → Deployment → ReplicaSet → Pods.

## La charge

Le script lance un Pod busybox avec six boucles qui appellent `/travail?ms=250`. Chaque appel occupe un thread du serveur et consomme du CPU pendant 250 ms. Le script attend que le HPA demande au moins trois réplicas, puis que quatre réplicas soient effectivement comptés, avant d'afficher l'état : sans cette seconde attente, la colonne `REPLICAS` montrerait encore l'ancienne valeur alors que les Pods seraient déjà créés.

@@cmd ch06/03-charge@@

La colonne `TARGETS` dépasse largement 60 %, et `REPLICAS` augmente jusqu'au maximum de 4. `kubectl top pods` montre la consommation par Pod ; `kubectl get pods` montre les nouveaux Pods en cours de création. Le HPA ne crée pas les Pods lui-même : il change le nombre désiré, et le contrôleur Deployment fait le reste.

Le HPA peut dépasser la cible avant de se stabiliser. Il peut aussi mettre du temps à redescendre après la charge, à cause de la fenêtre de stabilisation par défaut. Ce n'est pas un bug : c'est une protection contre les oscillations. Pour une application sensible à la latence, on règle `behavior.scaleUp` et `behavior.scaleDown` explicitement.

<div class="box piege" markdown="1">
Piège — le HPA qui compte le mauvais Pod

Un HPA sélectionne les Pods par le `scaleTargetRef` du Deployment, mais les mesures sont agrégées pour les Pods qui portent les labels du selector. Si un Pod de test ou de Job porte les mêmes labels sans avoir de `requests.cpu`, le HPA peut échouer avec `missing request for cpu`. C'est exactement ce qui est arrivé pendant la mise au point : le Pod du test Helm et les Pods de Job portaient les labels du Deployment. La correction consiste à donner aux Pods de test et de traitement des labels distincts (`app.kubernetes.io/component: test` ou `export`), sans les labels du selector applicatif.
</div>

## Les limites du HPA

Le HPA réagit aux mesures disponibles, avec un délai. Il ne prévoit pas un pic avant qu'il n'ait eu lieu. Pour un événement prévisible, on peut programmer un changement de réplicas ou utiliser un autoscaler piloté par des métriques métier. Le HPA ne remplace pas non plus une capacité minimale : `minReplicas` doit couvrir la charge de base et la disponibilité voulue.

Le HPA et un `replicaCount` géré par Helm peuvent se disputer `spec.replicas`. Helm 4 utilise le server-side apply ; si le HPA a modifié le nombre de réplicas, un `helm upgrade` qui remet `replicaCount` peut entrer en conflit avec le controller-manager. Le chapitre 8 montre comment reprendre la main avec `--force-conflicts`. En production, on choisit souvent de laisser le HPA seul propriétaire de `replicas` et de ne pas le fixer dans les valeurs Helm.

## TP guidé

1. Modifiez la cible CPU à 30 % et rejouez la charge. Combien de réplicas le HPA demande-t-il ? Pourquoi le maximum borne-t-il le résultat ?
2. Supprimez la section `resources.requests.cpu` du chart, réinstallez et observez le HPA. Que disent les événements ?
3. Lancez la charge, puis supprimez-la et attendez cinq minutes. Le nombre de réplicas redescend-il immédiatement ? Pourquoi ?
4. Ajoutez un second conteneur sans request CPU dans le Pod. Le HPA fonctionne-t-il encore ? Justifiez.
5. Pourquoi `kubectl top pod` peut-il afficher `<unknown>` juste après l'installation de metrics-server ?

## Exercices

1. Quelle est la différence entre HPA et Cluster Autoscaler ?
2. Pourquoi `requests.cpu` est-il indispensable au calcul du HPA ?
3. Que signifie `<unknown>` dans la colonne `TARGETS` ?
4. Pourquoi le HPA ne crée-t-il pas directement les Pods ?
5. Pourquoi un Pod de test portant les labels du Deployment perturbe-t-il le HPA ?
6. Pourquoi le HPA met-il du temps à redescendre après la charge ?

## À retenir

- Le HPA ajuste `replicas` d'un Deployment selon une mesure.
- metrics-server fournit les mesures CPU et mémoire.
- Sans request CPU, le pourcentage n'a pas de sens.
- Le maximum borne la facture et la capacité du cluster.
- Le HPA ne crée pas de nœuds et ne remplace pas un Cluster Autoscaler.
- Les Pods de test et de Job ne doivent pas porter les labels du selector applicatif.

# Jobs et CronJobs : le travail fini {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer un Job d'un Deployment ;
- exécuter un Job d'export et lire son journal ;
- provoquer un échec, observer les tentatives et la condition `failed` ;
- créer un CronJob suspendu et le déclencher manuellement ;
- comprendre `backoffLimit`, `restartPolicy`, `ttlSecondsAfterFinished` et `concurrencyPolicy`.
</div>

## Un travail qui doit finir

Un Deployment vise un état permanent : un nombre de Pods prêts, tout le temps. Un Job vise un résultat : exécuter une tâche jusqu'à son succès, puis s'arrêter. Un export de catalogue, une migration de base, un calcul par lot sont des Jobs.

Un Job crée un ou plusieurs Pods, attend un nombre de succès (`completions`), et gère les échecs avec `backoffLimit`. Le `restartPolicy` du Pod est `Never` ou `OnFailure`, jamais `Always` : un Job qui redémarrerait indéfiniment ne finirait jamais.

@@fig jobs|Un Job vise un succès ; un échec répété finit en `FAILED` ; un CronJob programme des Jobs.@@

<div class="box clair" markdown="1">
En clair

`completions` est le nombre de Pods qui doivent réussir. `parallelism` est le nombre de Pods qui peuvent tourner en même temps. `backoffLimit` est le nombre de tentatives supplémentaires après le premier échec. `ttlSecondsAfterFinished` supprime le Job et ses Pods une fois terminés, après le délai indiqué.
</div>

## Le Job d'export

Le chart contient un Job `bibliotheque-export`, désactivé par défaut. Le script l'active, attend la condition `complete` et lit le journal.

@@cmd ch07/01-job@@

Le Job exécute l'image avec l'argument `export`. Le programme écrit `catalogue.json` dans `/export`, affiche le nombre de livres et l'instant, puis sort avec le code 0. Le Pod passe à `Completed`, le Job à `COMPLETIONS 1/1`. Le volume `emptyDir` disparaît avec le Pod : le fichier exporté n'est pas persistant. Pour un vrai export, il faudrait un volume persistant ou un envoi vers un stockage externe.

Le Job ne porte pas les labels du Deployment. C'est volontaire : sinon le Service pourrait router du trafic vers un Pod d'export, et le HPA pourrait compter un Pod sans request CPU. Un Job a ses propres labels (`app.kubernetes.io/component: export`, `job: export`).

## L'échec

Le fichier `k8s/echec-job.yaml` définit un Job qui appelle le mode `echec`, lequel sort avec le code 2. `backoffLimit: 1` autorise une nouvelle tentative après le premier échec.

@@cmd ch07/02-echec@@

Le script attend la condition `failed`. Deux Pods apparaissent : la tentative initiale et la reprise. Les deux échouent, le Job passe à `FAILED`. Le journal de la dernière tentative contient le message d'erreur écrit sur la sortie standard d'erreur.

Le nombre de Pods dépend de `backoffLimit`. Avec `backoffLimit: 1`, Kubernetes effectue la tentative initiale puis une seule reprise. Le délai entre les tentatives augmente (backoff exponentiel). Pour un Job idempotent, on peut augmenter la limite ; pour un Job qui échoue à cause d'une erreur de configuration, il vaut mieux échouer vite et alerter.

<div class="box piege" markdown="1">
Piège — confondre `backoffLimit` et nombre de Pods

`backoffLimit` compte les **reprises**, pas les Pods. Avec `backoffLimit: 1`, on obtient au plus deux Pods : le premier et une reprise. Avec `backoffLimit: 0`, un seul essai. Lire `kubectl get job` et `kubectl get pods -l job=...` ensemble évite les confusions.
</div>

## Le CronJob

Un CronJob crée des Jobs selon une planification cron. Le chart en contient un, désactivé et suspendu par défaut. Le script l'active en pause, puis crée un Job manuel à partir de son modèle.

@@cmd ch07/03-cronjob@@

Le CronJob `bibliotheque-export-cron` utilise `*/5 * * * *` : toutes les cinq minutes. `suspend: true` empêche les exécutions automatiques ; c'est utile pour un atelier, afin de ne pas créer de Jobs pendant la lecture. `kubectl create job --from=cronjob/...` crée un Job immédiat, avec le même modèle de Pod, sans attendre la planification.

`concurrencyPolicy: Forbid` empêche deux Jobs simultanés. Si un export dure plus de cinq minutes, le suivant est ignoré plutôt que de s'empiler. Les limites d'historique `successfulJobsHistoryLimit` et `failedJobsHistoryLimit` évitent l'accumulation de Jobs terminés.

Pour un CronJob réel, il faut choisir un fuseau horaire (`timeZone`), surveiller les échecs et rendre le traitement idempotent. Un CronJob qui produit des doublons à chaque reprise est un piège classique.

## TP guidé

1. Modifiez `backoffLimit` à 3 et rejouez le Job en échec. Combien de Pods apparaissent ? Combien de temps le Job met-il à échouer ?
2. Changez `restartPolicy` en `Always` dans le Job. Que dit l'apiserver ? Pourquoi ?
3. Créez un Job avec `completions: 3` et `parallelism: 2`. Combien de Pods tournent en même temps ? Combien de succès faut-il ?
4. Supprimez le Job d'export et vérifiez que le fichier `/export/catalogue.json` a disparu avec le Pod. Pourquoi ?
5. Pourquoi un CronJob suspendu est-il préférable à un CronJob supprimé pour une démonstration ?

## Exercices

1. Différenciez un Job et un Deployment.
2. Que signifie `backoffLimit: 1` en nombre de Pods ?
3. Pourquoi `restartPolicy: Always` est-il interdit dans un Job ?
4. À quoi sert `ttlSecondsAfterFinished` ?
5. Que fait `concurrencyPolicy: Forbid` ?
6. Pourquoi les Pods de Job ne doivent-ils pas porter les labels du Deployment ?

## À retenir

- Un Job vise un nombre de succès, pas un état permanent.
- `backoffLimit` compte les reprises, pas les Pods.
- `restartPolicy` vaut `Never` ou `OnFailure` dans un Job.
- `ttlSecondsAfterFinished` nettoie les Jobs terminés.
- Un CronJob programme des Jobs ; `suspend` le met en pause.
- Les labels d'un Job doivent rester distincts de ceux du Deployment.

# Rolling update et PDB {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre comment un Deployment remplace ses Pods sans coupure ;
- lire `maxSurge`, `maxUnavailable`, les ReplicaSets et l'historique de rollout ;
- protéger la disponibilité avec un PodDisruptionBudget ;
- revenir à une révision antérieure avec Helm et vérifier la version servie ;
- distinguer perturbation volontaire et panne involontaire.
</div>

## Remplacer sans couper

Un Deployment ne modifie pas un Pod existant. Quand le template change — image, variable, annotation —, il crée un nouveau ReplicaSet et déplace progressivement les Pods de l'ancien vers le nouveau. C'est le **rolling update**.

Deux paramètres contrôlent le rythme. `maxSurge` est le nombre de Pods supplémentaires autorisés au-dessus du nombre désiré. `maxUnavailable` est le nombre de Pods qui peuvent manquer pendant la mise à jour. Avec `maxSurge: 1` et `maxUnavailable: 0`, le Deployment crée un Pod supplémentaire, attend qu'il soit prêt, puis retire un ancien Pod. À aucun moment le nombre de Pods prêts ne descend sous le nombre désiré.

Le chart configure cette stratégie dans `values.yaml` et la transmet au Deployment. Le Deployment garde aussi `revisionHistoryLimit: 5` : les cinq derniers ReplicaSets sont conservés pour permettre un retour.

@@fig rollout|L'ancien ReplicaSet cède ses Pods au nouveau, un par un, sans descendre sous la capacité voulue.@@

<div class="box clair" markdown="1">
En clair

Un **rollout** est le remplacement progressif des Pods d'un Deployment. Un **ReplicaSet** est la génération de Pods correspondant à un modèle. Un **PDB** limite le nombre de Pods qu'une opération volontaire — drain, mise à jour de nœud — peut retirer en même temps. Le PDB ne protège pas d'une panne matérielle ou d'un `kill` manuel.
</div>

## Trois réplicas et un PDB

Le script passe à trois réplicas, active un PDB avec `minAvailable: 1` et change la version de la ConfigMap à `1.1`. Les trois changements sont appliqués en une seule révision Helm.

@@cmd ch08/01-mise-a-jour@@

Les trois Pods sont prêts. Le PDB autorise deux perturbations : avec trois Pods et un minimum de un, on peut en retirer deux. `ALLOWED DISRUPTIONS` est calculé à partir des Pods prêts et du budget. Les cinq appels à `/version` doivent tous renvoyer `1.1` après le rollout : si un ancien Pod répondait encore, cela signifierait que le Service n'a pas encore retiré son endpoint ou que le rollout n'est pas terminé.

Le changement de ConfigMap déclenche le rollout grâce aux annotations `checksum/config`. Sans elles, la ConfigMap serait mise à jour mais les Pods continueraient à servir l'ancienne valeur, car les variables d'environnement sont figées au démarrage du conteneur.

## Lire la stratégie et l'historique

Le script affiche la stratégie, les ReplicaSets, l'historique des rollouts et le PDB.

@@cmd ch08/02-strategie@@

Le Deployment montre `RollingUpdate`, `maxSurge: 1`, `maxUnavailable: 0`. Deux ReplicaSets apparaissent : l'ancien, avec zéro Pod désiré, et le nouveau, avec trois. Ils sont conservés pour l'historique. `kubectl rollout history` liste les révisions du Deployment ; `helm history` liste les révisions de la release. Les deux historiques ne coïncident pas forcément : un changement de ConfigMap peut créer une révision Helm et un rollout, tandis qu'un `kubectl set image` crée un rollout sans révision Helm.

Le PDB affiche `MIN AVAILABLE 1` et `ALLOWED DISRUPTIONS 2`. Si l'on draine un nœud, Kubernetes retirera au plus deux Pods à la fois. Avec un seul réplica, `minAvailable: 1` donnerait `ALLOWED DISRUPTIONS 0` : le drain serait bloqué. C'est parfois voulu pour un service critique, mais il faut alors un opérateur pour intervenir.

<div class="box piege" markdown="1">
Piège — le PDB qui bloque les mises à jour de nœuds

Un PDB trop strict empêche les opérations de maintenance. `minAvailable` égal au nombre de réplicas, ou `maxUnavailable: 0` avec un seul réplica, peut bloquer un drain indéfiniment. Le PDB est un budget, pas une garantie absolue : prévoyez au moins un réplica de marge et surveillez `ALLOWED DISRUPTIONS`.
</div>

## Revenir en arrière

Le script affiche l'historique Helm, revient à la révision 1, attend le rollout, vérifie la version et constate la disparition du PDB.

@@cmd ch08/03-retour@@

La révision 1 correspond à l'installation initiale : une réplique, version `1.0`, pas de PDB. Le rollback crée une nouvelle révision Helm et un nouveau rollout. Les appels à `/version` renvoient `1.0`. Le PDB n'existe plus, car il n'était pas dans la révision 1.

Le script attend que les trois anciens Pods aient fini de s'arrêter avant d'interroger le Service. Tant qu'ils terminent, ils peuvent encore être prêts et répondre avec la version `1.1` : une vérification trop tôt donne un mélange de versions qui ne signifie pas que le rollback a échoué. C'est un faux négatif de plus, corrigé par une attente bornée.

Ce retour est global : il restaure le Deployment, la ConfigMap et supprime le PDB. C'est la force de Helm par rapport à un `kubectl rollout undo`, qui ne toucherait que le Deployment. En cas d'incident, savoir si l'on veut revenir à un manifeste complet ou seulement à une image est une décision d'exploitation.

<div class="box piege" markdown="1">
Piège — Helm 4, le HPA et `replicas`

Le HPA modifie `spec.replicas` du Deployment. Si un `helm upgrade` veut ensuite imposer `replicaCount`, le serveur peut signaler un conflit de propriété sur `.spec.replicas` entre Helm et le controller-manager. La campagne de mise au point l'a rencontré après un passage à quatre réplicas. La reprise s'est faite avec `helm upgrade ... --force-conflicts`, après avoir décidé qui devait posséder ce champ. En production, évitez de faire gérer `replicas` par Helm et par un HPA en même temps.
</div>

## Ce que le PDB ne couvre pas

Le PDB couvre les **perturbations volontaires** : drain de nœud, mise à jour du cluster, éviction par l'API. Il ne couvre pas un Pod tué par le noyau, un nœud qui disparaît, une suppression manuelle avec `kubectl delete pod` ou un `OOMKilled`. Pour ces cas, la résilience vient du nombre de réplicas, de la répartition sur plusieurs nœuds et des sondes.

Un PDB ne remplace pas non plus une stratégie de rollout correcte. Un déploiement avec `maxUnavailable: 100%` peut retirer tous les Pods, même avec un PDB, car le rolling update n'est pas une éviction volontaire au sens du PDB. Les deux mécanismes se complètent : le rollout gère le remplacement, le PDB protège la capacité pendant les opérations d'infrastructure.

## TP guidé

1. Passez `maxUnavailable` à 1 et observez le nombre de Pods prêts pendant un rollout. Le service reste-t-il disponible avec trois réplicas ?
2. Passez à un seul réplica avec `minAvailable: 1`, puis tentez `kubectl drain` sur le nœud. Que se passe-t-il ? Comment débloquer proprement ?
3. Modifiez l'image avec `kubectl set image` sans passer par Helm. Que montre `helm history` ? Que montre `kubectl rollout history` ?
4. Revenez à la révision précédente avec `kubectl rollout undo`, puis avec `helm rollback`. Comparez les objets restaurés.
5. Pourquoi un PDB ne protège-t-il pas d'un `kubectl delete pod` ?

## Exercices

1. Que font `maxSurge` et `maxUnavailable` ?
2. Pourquoi le Deployment garde-t-il plusieurs ReplicaSets ?
3. Quelle est la différence entre `helm rollback` et `kubectl rollout undo` ?
4. Que signifie `ALLOWED DISRUPTIONS 2` avec trois réplicas et `minAvailable: 1` ?
5. Pourquoi un PDB ne couvre-t-il pas les pannes de nœud ?
6. Pourquoi Helm et un HPA peuvent-ils se disputer `spec.replicas` ?

## À retenir

- Un rolling update remplace les Pods progressivement via un nouveau ReplicaSet.
- `maxSurge` et `maxUnavailable` règlent le rythme et la capacité.
- Un PDB limite les perturbations volontaires, pas les pannes.
- `helm rollback` restaure tous les objets du chart ; `rollout undo` seulement un Deployment.
- Un PDB trop strict peut bloquer les maintenances.
- Helm et HPA ne doivent pas revendiquer `replicas` en même temps.

# ConfigMap, Secret et test Helm {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- séparer la configuration du code avec une ConfigMap ;
- comprendre ce qu'un Secret protège et ce qu'il ne protège pas ;
- déclencher un rollout par checksum après un changement de configuration ;
- exécuter un test Helm et lire son Pod ;
- éviter qu'un Pod de test perturbe le Service ou le HPA.
</div>

## Configurer sans reconstruire

Une image doit être la même d'un environnement à l'autre. Ce qui change — version affichée, message, adresse d'un service — doit venir de l'extérieur. Kubernetes propose deux objets : la **ConfigMap** pour les données non sensibles, le **Secret** pour les données sensibles.

Le chart crée une ConfigMap avec `BIBLIOTHEQUE_VERSION` et `MESSAGE`, et un Secret avec `JETON_API`. Le Deployment les injecte par `envFrom`, ce qui expose toutes leurs clés comme variables d'environnement.

@@file yaml helm/bibliotheque/templates/configmap.yaml@@

@@file yaml helm/bibliotheque/templates/secret.yaml@@

`envFrom` est pratique, mais il expose toutes les clés du ConfigMap et du Secret. Pour un contrôle plus fin, on peut utiliser `valueFrom` clé par clé. Un changement de ConfigMap ne met pas à jour les variables d'environnement d'un conteneur en cours d'exécution : il faut redémarrer le Pod. C'est le rôle des annotations de checksum.

## Changer la version

Le script change `config.version` à `2.0` et le message, applique la révision, affiche la ConfigMap, les Pods, la version servie et l'annotation du Pod.

@@cmd ch09/01-config@@

La ConfigMap contient la nouvelle version. Les Pods ont été recréés : l'annotation `checksum/config` a changé, donc le template du Pod a changé, donc le Deployment a lancé un rollout. `/version` renvoie `2.0`. Sans le checksum, la ConfigMap aurait été mise à jour mais les Pods auraient continué à répondre `1.0`.

Le script attend la disparition de l'ancien Pod avant d'interroger le Service. Comme au chapitre 8, un Pod en cours d'arrêt reste prêt quelques secondes et peut encore répondre `1.0` : sans cette attente, la sortie mélangerait deux versions et ferait douter du rollout.

L'annotation visible sur le Deployment est une empreinte SHA-256 du rendu de la ConfigMap. Elle ne contient pas la configuration elle-même ; elle change dès que le contenu change. C'est un signal de rollout, pas un mécanisme de stockage.

## Le Secret

Le script décode le jeton, décrit le Secret, change sa valeur, attend le rollout et décode le nouveau jeton.

@@cmd ch09/02-secret@@

La valeur `JETON_API` est encodée en base64 dans `.data`. `kubectl get secret -o jsonpath | base64 -d` affiche le jeton en clair. **Base64 n'est pas du chiffrement** : c'est un encodage réversible sans clé. Un Secret Kubernetes protège par RBAC et, si le cluster est configuré, par chiffrement au repos dans etcd. Il ne protège pas contre un utilisateur autorisé à lire les Secrets, ni contre un Pod compromis qui monte le Secret.

Le Secret de l'atelier contient `jeton-atelier`, puis `jeton-2`. Ce ne sont pas des secrets réels. En production, on utilise un gestionnaire de secrets externe (Vault, Secrets Store CSI, KMS) et on évite de stocker des secrets dans Git. Le chart les accepte en valeurs pour la démonstration ; ne faites pas cela avec un vrai jeton.

Le changement de Secret déclenche aussi un rollout grâce à `checksum/secret`. Le Pod redémarre et lit la nouvelle variable. Si l'application lisait le Secret depuis un volume monté, la mise à jour serait progressive sans redémarrage, mais le code devrait relire le fichier.

<div class="box piege" markdown="1">
Piège — croire qu'un Secret est chiffré par défaut

Un Secret Kubernetes est encodé en base64 et stocké dans etcd. Sans chiffrement au repos, quiconque lit etcd peut le lire. Sans RBAC strict, quiconque peut lire les Secrets du namespace peut le lire. Le Secret n'est pas un coffre-fort magique : c'est un objet comme un autre, avec des précautions supplémentaires.
</div>

## Le test Helm

Le chart contient un Pod de test annoté `helm.sh/hook: test`. `helm test` crée ce Pod, attend son résultat et affiche ses journaux.

@@cmd ch09/03-test@@

Le Pod exécute `wget` sur `http://bibliotheque:80/livres`. Si le Service répond et renvoie le catalogue, le Pod sort avec le code 0 et le test réussit. Le Pod reste consultable après le test : la politique `before-hook-creation` supprime le précédent au prochain lancement, pas celui qui vient de réussir.

Le test vérifie la chaîne Service → Pods, pas seulement l'existence des objets. C'est un **smoke test** : il ne remplace pas des tests fonctionnels, mais il attrape les erreurs de selector, de port, de readiness et de configuration. Un `helm test` qui échoue après une installation doit faire échouer la livraison.

Le Pod de test ne porte pas les labels du Deployment. C'est essentiel : sinon le Service pourrait l'inclure dans ses endpoints, et le HPA pourrait compter un Pod sans request CPU. Ce fut l'une des corrections de la campagne : les labels du test et des Jobs ont été séparés de `app.kubernetes.io/name` et `app.kubernetes.io/instance`.

## Ce que le test ne prouve pas

Le test ne vérifie ni la charge, ni la latence, ni les pannes, ni la sécurité. Il ne teste pas le Job, le CronJob, le HPA ou le PDB. Ces éléments ont leurs propres vérifications dans la porte du chapitre 10. Un test Helm est un premier filet, pas une suite de tests complète.

Il faut aussi se méfier d'un test qui passe parce que le Pod de test est trop permissif ou parce qu'il interroge un Service qui renvoie une page d'erreur avec un code 200. Le test de l'atelier vérifie le code de sortie de `wget`, qui échoue sur une erreur HTTP. C'est un minimum.

## TP guidé

1. Changez le message de la ConfigMap sans changer la version. Le Pod redémarre-t-il ? Pourquoi ?
2. Supprimez les annotations `checksum/config` et `checksum/secret`, changez la ConfigMap et observez. Combien de temps met le changement à être visible dans les réponses ?
3. Créez un Secret avec `kubectl create secret generic` et comparez `-o yaml` avec le Secret du chart. Que voit-on dans `.data` ?
4. Lancez `helm test` deux fois de suite. Combien de Pods de test restent ? Que fait `before-hook-creation` ?
5. Pourquoi le Pod de test ne doit-il pas porter les labels du Deployment ?

## Exercices

1. Quelle est la différence entre ConfigMap et Secret ?
2. Pourquoi `envFrom` ne met-il pas à jour un conteneur en cours d'exécution ?
3. À quoi sert l'annotation `checksum/config` ?
4. Le base64 est-il du chiffrement ? Justifiez.
5. Que vérifie le test Helm de l'atelier ?
6. Pourquoi les labels du Pod de test doivent-ils être distincts ?

## À retenir

- ConfigMap pour la configuration, Secret pour les données sensibles.
- `envFrom` injecte les clés comme variables d'environnement au démarrage.
- Les checksums déclenchent un rollout quand la configuration change.
- Base64 n'est pas du chiffrement ; RBAC et chiffrement au repos sont nécessaires.
- `helm test` exécute un smoke test dans un Pod hook.
- Les Pods de test et de Job ne doivent pas porter les labels du selector applicatif.

# La pile complète et la porte {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- installer en une fois toutes les briques du chart ;
- attendre le Job, la mesure HPA et la disponibilité des Pods ;
- exécuter six vérifications indépendantes et lire le verdict ;
- distinguer un test qui échoue d'une porte qui n'a pas été exécutée ;
- nettoyer la release et le namespace sans laisser de restes.
</div>

## Composer la pile

Les chapitres ont ajouté les briques une par une. La porte les active ensemble : deux réplicas, Ingress, HPA de 2 à 4, PDB et Job d'export. C'est un déploiement plus réaliste, avec plusieurs contrôleurs qui coopèrent.

@@fig porte|Six preuves indépendantes : disponibilité, routage, RBAC, mesure, Job et test Helm.@@

Une installation qui réussit n'est pas une preuve de fonctionnement. `helm install --wait` attend que les objets soient prêts, mais ne vérifie pas que l'Ingress route, que RBAC refuse les secrets, que le HPA a une mesure ou que le Job a produit son fichier. La porte comble ce vide avec des commandes observables.

## Installer et attendre

Le script installe la pile complète, prépare le client, attend la fin du Job et attend une première mesure du HPA.

@@cmd ch10/01-porte@@

L'installation utilise `--wait --timeout 240s`. Le Job d'export et le HPA ne bloquent pas `--wait` de la même manière : le Job doit être attendu séparément, et le HPA n'a pas de condition de disponibilité. D'où les deux boucles d'attente.

Le Job doit être terminé avant la vérification 5. Le HPA doit avoir une mesure avant la vérification 4. Ces attentes sont explicites : une porte qui vérifie trop tôt produit de faux échecs. Une porte qui attend indéfiniment peut bloquer une livraison ; les délais sont donc bornés.

## Les six vérifications

La fonction `verifier` exécute une commande, compte les succès et affiche le journal en cas d'échec. Chaque vérification correspond à un comportement observable.

1. **Release et deux Pods prêts** : `readyReplicas >= 2`. Le Deployment a bien deux réplicas prêts, pas seulement deux Pods créés.
2. **Ingress 200** : le client appelle le contrôleur avec `Host: bibliotheque.test` sur `/livres` et obtient `200`. La chaîne Ingress → Service → Pod fonctionne.
3. **RBAC refuse les secrets** : `kubectl auth can-i list secrets` pour le ServiceAccount répond `no`. Le moindre privilège est appliqué.
4. **HPA avec une mesure** : `currentMetrics` n'est pas vide. metrics-server alimente bien le HPA.
5. **Job terminé** : `status.succeeded = 1`. L'export a réussi.
6. **Test Helm réussi** : la sortie de `helm test --logs` contient `Phase: Succeeded`. Le smoke test passe.

La porte affiche `porte : 6/6` seulement si les six commandes réussissent. Un échec affiche le libellé, le journal et un compteur inférieur à 6. C'est volontairement brutal : une porte partielle n'est pas une porte réussie.

<div class="box clair" markdown="1">
En clair

Une **porte** est un ensemble de critères d'acceptation exécutables. Elle ne remplace pas les tests unitaires ; elle vérifie l'intégration réelle dans le cluster. Elle doit être reproductible, rapide et lisible. Si elle échoue, le journal doit suffire à commencer le diagnostic.
</div>

## Lire le bilan

Le script affiche la release, son historique, tous les objets, les objets avancés et la réponse de l'Ingress.

@@cmd ch10/02-bilan@@

Le bilan montre la release `deployed` dans sa première révision, deux Pods applicatifs, le client, l'Ingress, le HPA, le PDB et le Job. La réponse `/version` passe par l'Ingress : elle prouve la chaîne complète, pas seulement le Service.

Le HPA peut avoir déjà modifié le nombre de réplicas. Le PDB autorise au moins une perturbation. Le Job est terminé. Ces objets appartiennent à la même release, mais ils sont gérés par des contrôleurs différents : Helm crée les objets, le controller-manager gère les Pods, le HPA ajuste les réplicas, le Job contrôle ses succès.

## Nettoyer

Le script supprime la release, puis le namespace et attend sa disparition.

@@cmd ch10/03-nettoyage@@

`helm uninstall` supprime les objets gérés par la release. Le namespace contient encore le Pod client, les Secrets TLS et les éventuels objets créés hors chart. `kubectl delete namespace` les supprime tous. L'attente confirme que le namespace a réellement disparu ; un namespace en `Terminating` peut rester bloqué par une finalizer.

Le cluster kind reste en place. C'est un choix : la campagne peut être rejouée sans recréer le cluster, et les images restent chargées. Pour tout effacer, `kind delete cluster --name biblio`.

## Ce que la porte ne dit pas

La porte ne prouve pas la sécurité complète, la performance, la résilience multi-nœuds ni la conformité. Elle ne teste pas une coupure réseau, un nœud perdu, un pic de charge au-delà du maximum, une image vulnérable ou une fuite de secret. Elle vérifie que les mécanismes configurés fonctionnent ensemble dans un cluster d'un nœud.

C'est déjà beaucoup : la plupart des incidents de déploiement viennent d'un selector faux, d'un port incorrect, d'une ConfigMap non appliquée, d'un RBAC trop large ou d'un test qui n'a jamais été exécuté. Une porte qui attrape ces erreurs vaut mieux qu'une checklist manuelle.

## TP guidé

1. Désactivez le PDB et rejouez la porte. Combien de vérifications passent ? La porte est-elle encore valable ?
2. Changez le host de l'Ingress en `catalogue.test` sans changer la vérification. Que se passe-t-il ? Corrigez la porte ou la configuration.
3. Provoquez un échec du Job en changeant ses arguments. La porte échoue-t-elle à la vérification 5 ? Combien de temps attend-elle ?
4. Ajoutez une septième vérification : le PDB autorise au moins une perturbation. Écrivez la commande et le libellé.
5. Pourquoi la porte attend-elle une mesure HPA avant de vérifier `currentMetrics` ?

## Exercices

1. Pourquoi `helm install --wait` ne suffit-il pas à prouver que la pile fonctionne ?
2. Que vérifie chaque des six preuves ?
3. Pourquoi une porte partielle est-elle considérée comme un échec ?
4. Que se passe-t-il si le namespace reste en `Terminating` ?
5. Pourquoi le cluster kind reste-t-il après le nettoyage ?
6. Citez trois choses que la porte ne vérifie pas.

## À retenir

- Une porte transforme des critères d'acceptation en commandes exécutables.
- Six preuves couvrent disponibilité, routage, RBAC, mesure, Job et test Helm.
- Les attentes sont bornées et explicites.
- `helm uninstall` ne supprime pas les objets hors release ; le namespace les nettoie.
- Une porte réussie ne prouve pas la sécurité ni la performance.
- Le nettoyage fait partie de la livraison.

# Annexe A — Corrigés des exercices {.annexe}

## Chapitre 1

1. Un nœud est une machine qui exécute des Pods ; un Pod est un groupe de conteneurs partageant réseau et volumes ; un conteneur est un processus isolé. Le Pod est l'unité de déploiement de Kubernetes.
2. Parce que kind n'a qu'un seul nœud et que le plan de contrôle n'est pas réservé : le nœud porte le rôle `control-plane` et exécute aussi les Pods applicatifs.
3. Un écart d'une version mineure est supporté par la politique de compatibilité de Kubernetes. Le client 1.36.1 peut piloter un serveur 1.37.0 ; il faut consulter la matrice officielle pour les écarts plus grands.
4. Pour ne pas exécuter le processus Java en root. Le `securityContext` du Pod impose `runAsNonRoot` et `runAsUser: 10001`, ce qui limite l'impact d'une compromission.
5. Docker ne peut pas copier `target/bibliotheque-k8s-1.0.0.jar` dans l'image : la construction échoue. Le contexte Docker doit contenir le jar, ou le `Dockerfile` doit compiler lui-même.
6. Un Service ClusterIP n'est joignable que depuis le réseau du cluster. Depuis le poste, il faut un `port-forward`, un NodePort, un LoadBalancer ou un Ingress.

## Chapitre 2

1. Un chart est le paquet de modèles et de valeurs ; une release est une installation nommée ; une révision est une version de cette release dans l'historique.
2. Ils centralisent les noms et les étiquettes. Le selector du Deployment et du Service doit être identique ; les helpers évitent une divergence qui casserait le routage.
3. Le checksum change quand le contenu du ConfigMap ou du Secret change. L'annotation du template de Pod change, donc le Deployment déclenche un rollout.
4. Il ajoute une nouvelle révision qui réapplique l'état demandé. Les révisions intermédiaires restent dans l'historique ; rien n'est effacé.
5. Parce qu'un rollback restaure l'ensemble cohérent des objets du chart, alors qu'une série de `kubectl apply` peut laisser des objets incohérents ou oublier une ressource.

## Chapitre 3

1. La readiness décide si le Pod reçoit du trafic ; la liveness décide si le conteneur doit être redémarré.
2. La startup évite que la liveness et la readiness jugent un démarrage encore incomplet. Elle permet un délai long sans rendre la liveness trop tolérante ensuite.
3. L'adresse reste dans l'EndpointSlice mais sa condition `ready` passe à `false` ; le Service ne route plus vers elle.
4. Une panne de la base ferait échouer la liveness de tous les Pods, qui redémarreraient en boucle et aggraveraient l'incident. La readiness est plus appropriée pour une dépendance.
5. Le noyau tue le conteneur qui dépasse sa limite mémoire. On le voit dans `kubectl describe pod` (`Last State: Terminated`, `Reason: OOMKilled`) et dans les événements.
6. Le HPA calcule un pourcentage d'utilisation par rapport à la request CPU. Sans request, il n'a pas de dénominateur et signale une mesure manquante.

## Chapitre 4

1. L'authentification répond « qui es-tu ? » ; l'autorisation répond « as-tu le droit ? ». RBAC intervient après l'authentification.
2. Il fournit une identité aux processus du Pod pour appeler l'apiserver. Le chart le crée mais ne monte pas son jeton, car l'application n'appelle pas l'apiserver.
3. Pour éviter qu'un processus compromis trouve un jeton utilisable dans le conteneur. C'est une réduction de surface d'attaque.
4. L'identité est authentifiée mais RBAC refuse l'action demandée. Le message indique l'utilisateur, le verbe, la ressource et le namespace.
5. Un Role et un RoleBinding s'appliquent à un namespace ; un ClusterRole et un ClusterRoleBinding s'appliquent à tout le cluster.
6. Non. RBAC contrôle les appels à l'apiserver, pas le trafic réseau. Il faut une NetworkPolicy pour filtrer les flux entre Pods.

## Chapitre 5

1. Son adresse est interne au cluster. Le poste n'a pas de route vers le réseau des Pods ni vers les IP de Service.
2. L'Ingress est un objet de configuration ; le contrôleur est le programme qui lit cet objet et configure le proxy. Sans contrôleur, l'Ingress ne fait rien.
3. Le contrôleur n'a trouvé aucune règle correspondant au Host ou au chemin. Cela ne prouve pas que le Service est cassé.
4. Les navigateurs modernes vérifient le `subjectAltName` et ignorent le `commonName`. Sans SAN, le certificat est rejeté même pour le bon nom.
5. `-k` ignore la vérification de l'autorité et du nom. Le trafic est chiffré, mais l'identité du serveur n'est pas vérifiée ; un certificat auto-signé n'est pas approuvé.
6. L'Ingress renvoie une erreur, souvent `503`, car le Service n'a aucun endpoint prêt. La configuration de l'Ingress peut être correcte.

## Chapitre 6

1. Le HPA ajuste le nombre de réplicas des Pods ; le Cluster Autoscaler ajoute ou retire des nœuds. kind n'a pas de Cluster Autoscaler.
2. Le pourcentage est calculé par rapport à la request CPU. Sans request, le HPA ne peut pas normaliser la mesure et signale `missing request for cpu`.
3. metrics-server n'a pas encore publié de mesure pour ce Pod ou ce conteneur. Le HPA ne peut pas calculer de décision.
4. Le HPA modifie `spec.replicas` du Deployment ; le contrôleur Deployment crée les Pods via le ReplicaSet. Cette séparation permet au HPA de ne pas gérer les détails des Pods.
5. Le HPA agrège les mesures des Pods qui portent les labels du selector. Un Pod de test sans request CPU fausse le calcul ou provoque une erreur.
6. La fenêtre de stabilisation retarde la baisse pour éviter les oscillations. Le HPA attend que la charge reste basse assez longtemps avant de réduire.

## Chapitre 7

1. Un Deployment vise un état permanent ; un Job vise un nombre de succès puis s'arrête.
2. `backoffLimit: 1` autorise une reprise après le premier échec, soit au plus deux Pods.
3. Un Job doit pouvoir se terminer ; `Always` redémarrerait le conteneur indéfiniment et empêcherait la condition `complete`.
4. À supprimer automatiquement le Job et ses Pods après la fin, pour éviter l'accumulation. Le délai est exprimé en secondes.
5. À empêcher deux Jobs simultanés pour le même CronJob : si le précédent tourne encore, le suivant est ignoré.
6. Parce que le Service pourrait router du trafic vers un Pod de traitement, et le HPA pourrait compter un Pod sans request CPU. Les labels doivent décrire le rôle, pas seulement l'application.

## Chapitre 8

1. `maxSurge` autorise des Pods supplémentaires pendant le rollout ; `maxUnavailable` autorise des Pods manquants. Ensemble, ils bornent la capacité.
2. Pour conserver l'historique des modèles et permettre un retour à une génération antérieure. `revisionHistoryLimit` borne leur nombre.
3. `helm rollback` restaure tous les objets du chart à une révision ; `kubectl rollout undo` ne concerne qu'un Deployment et son ReplicaSet précédent.
4. Trois Pods, minimum un disponible : on peut en retirer deux simultanément sans descendre sous un.
5. Le PDB ne couvre que les évictions volontaires. Une panne de nœud ou un `kill` n'est pas une éviction ; la résilience vient des réplicas et de la répartition.
6. Le HPA écrit `spec.replicas` et Helm veut aussi le gérer. Le server-side apply détecte deux propriétaires et peut refuser le conflit.

## Chapitre 9

1. La ConfigMap contient des données non sensibles ; le Secret est destiné aux données sensibles et bénéficie de protections supplémentaires (RBAC, chiffrement au repos).
2. Les variables d'environnement sont lues au démarrage du processus. Modifier la ConfigMap ne modifie pas l'environnement d'un processus déjà lancé.
3. À changer l'annotation du template de Pod quand la configuration change, ce qui déclenche un rollout.
4. Non. Base64 est un encodage réversible sans clé ; il ne protège pas le contenu.
5. Il vérifie que le Service répond sur `/livres` et renvoie le catalogue, via un Pod busybox et `wget`.
6. Pour ne pas être inclus dans les endpoints du Service et pour ne pas fausser les mesures du HPA.

## Chapitre 10

1. `--wait` attend que les objets soient prêts, mais ne vérifie pas le routage, les droits, la mesure HPA, le résultat du Job ou le test applicatif.
2. Voir le tableau du chapitre : disponibilité, Ingress, RBAC, mesure HPA, Job, test Helm.
3. Parce qu'une porte est un critère d'acceptation global : si une preuve manque, la pile n'est pas déclarée conforme.
4. Le namespace reste en `Terminating` ; une finalizer ou une ressource bloquante empêche la suppression. Il faut inspecter les ressources et les finalizers.
5. Pour permettre de rejouer la campagne sans recréer le cluster et sans recharger les images. Le cluster est un banc, pas la livraison.
6. Par exemple : la sécurité réseau, la performance sous charge réelle, la résilience multi-nœuds, la conformité, la rotation des secrets.

# Annexe B — Aide-mémoire {.annexe}

## kubectl

| Commande | Usage |
|---|---|
| `kubectl get pods,svc,deploy -n biblio` | lister les objets d'un namespace |
| `kubectl describe pod -n biblio <pod>` | événements, état, sondes, ressources |
| `kubectl logs -n biblio <pod>` | journaux d'un conteneur |
| `kubectl logs -n biblio job/<job>` | journaux d'un Job |
| `kubectl exec -n biblio <pod> -- curl ...` | exécuter une commande dans un conteneur |
| `kubectl get endpointslice -n biblio` | voir les adresses prêtes d'un Service |
| `kubectl rollout status deploy/bibliotheque -n biblio` | attendre un rollout |
| `kubectl rollout history deploy/bibliotheque -n biblio` | historique des modèles |
| `kubectl auth can-i <verbe> <ressource> -n biblio --as=...` | tester RBAC |
| `kubectl top pods -n biblio` | consommation CPU et mémoire |
| `kubectl wait --for=condition=complete job/<job> -n biblio` | attendre un Job |

## helm

| Commande | Usage |
|---|---|
| `helm lint helm/bibliotheque` | vérifier la syntaxe du chart |
| `helm template bibliotheque helm/bibliotheque -n biblio` | rendre les manifests |
| `helm install bibliotheque helm/bibliotheque -n biblio --wait` | installer |
| `helm upgrade bibliotheque helm/bibliotheque -n biblio --set ...` | mettre à jour |
| `helm history bibliotheque -n biblio` | lister les révisions |
| `helm rollback bibliotheque 1 -n biblio --wait` | revenir à une révision |
| `helm test bibliotheque -n biblio --logs` | exécuter les hooks de test |
| `helm uninstall bibliotheque -n biblio` | supprimer la release |
| `helm get manifest bibliotheque -n biblio` | voir les manifests appliqués |

## kind

| Commande | Usage |
|---|---|
| `kind create cluster --name biblio --wait 180s` | créer un cluster d'un nœud |
| `kind get clusters` | lister les clusters |
| `kind load docker-image bibliotheque-k8s:1.0 --name biblio` | charger une image |
| `kind delete cluster --name biblio` | supprimer le cluster |

## Diagnostiquer un Pod

1. `kubectl get pods` : statut, redémarrages, âge.
2. `kubectl describe pod` : événements, image, volume, sondes, raison du dernier arrêt.
3. `kubectl logs` et `kubectl logs --previous` : erreurs applicatives et arrêt précédent.
4. `kubectl get endpointslice` : le Service voit-il des adresses prêtes ?
5. `kubectl auth can-i` : le ServiceAccount a-t-il les droits attendus ?
6. `kubectl top pod` : la consommation est-elle compatible avec les requests et limits ?

## Codes et symptômes

| Symptôme | Piste |
|---|---|
| `ImagePullBackOff` | image absente du nœud, tag faux, registre inaccessible |
| `CrashLoopBackOff` | le processus sort immédiatement ; lire `logs --previous` |
| `OOMKilled` | limite mémoire trop basse ; augmenter ou corriger une fuite |
| `Pending` | ressources insuffisantes, selector de nœud, volume non lié |
| `NotReady` | readiness en échec ; tester `/pret` et l'EndpointSlice |
| `403 Forbidden` | RBAC refuse ; lire le verbe, la ressource et le namespace |
| `404` sur l'Ingress | Host ou chemin sans règle ; vérifier l'en-tête `Host` |
| `503` sur l'Ingress | Service sans endpoint prêt ; vérifier readiness et selector |
| HPA `<unknown>` | metrics-server absent ou pas encore de mesure |
| Job `FAILED` | `backoffLimit` épuisé ; lire le journal de la dernière tentative |

## Checklist d'un manifeste

- [ ] `metadata.name` et `namespace` explicites.
- [ ] Labels et selector identiques entre Deployment et Service.
- [ ] `requests` et `limits` définis ; request CPU présente pour le HPA.
- [ ] Sondes startup, readiness et liveness avec des seuils mesurés.
- [ ] `runAsNonRoot`, `readOnlyRootFilesystem`, `drop: ALL`, seccomp.
- [ ] `automountServiceAccountToken: false` si l'application n'appelle pas l'API.
- [ ] ConfigMap et Secret référencés ; checksums présents.
- [ ] Service `targetPort` cohérent avec le port du conteneur.
- [ ] Ingress avec `ingressClassName`, Host et chemin.
- [ ] PDB cohérent avec le nombre de réplicas.
- [ ] Job avec `restartPolicy: Never` et `backoffLimit` choisi.
- [ ] Nettoyage et rollback testés.

# Annexe C — Sources et reproductibilité {.annexe}

## Le projet

Le code de ce tome est dans `livres/code/bibliotheque-k8s` :

```text
bibliotheque-k8s/
├── pom.xml
├── Dockerfile
├── .dockerignore
├── outils.sh
├── remise-a-zero.sh
├── executer.py
├── src/main/java/fr/exemple/bibliotheque/k8s/
│   ├── Principal.java
│   ├── Catalogue.java
│   ├── Etat.java
│   ├── Travaux.java
│   └── Json.java
├── src/test/java/...           11 tests JUnit
├── helm/bibliotheque/
│   ├── Chart.yaml
│   ├── values.yaml
│   └── templates/              Deployment, Service, ConfigMap, Secret,
│                               ServiceAccount, Role, Ingress, HPA, PDB,
│                               Job, CronJob, test, NOTES
├── k8s/echec-job.yaml
├── chapitres/ch01..ch10/       30 scripts numérotés + préparation
└── sorties/ch01..ch10/         sorties réelles de la campagne
```

## La campagne

La campagne a été exécutée sur la machine de l'auteur avec :

| Élément | Version |
|---|---|
| Java | 17.0.12 |
| Maven | 3.9.16 |
| Python | 3.12.10 |
| Docker | 29.8.2 |
| kind | 0.33.0 |
| Kubernetes | 1.37.0 |
| kubectl | 1.36.1 |
| Helm | 4.3.3 |
| ingress-nginx | chart installé par Helm |
| metrics-server | chart installé par Helm |

`executer.py` supprime le cluster kind, exécute les scripts dans l'ordre, écrit les sorties dans `sorties/chNN/NN-nom.txt` et laisse le cluster en place. Les scripts de préparation sont silencieux ; les scripts numérotés sont les seuls dont la sortie est publiée. Chaque chapitre repart d'un namespace vide.

Pour rejouer :

```bash
cd livres/code/bibliotheque-k8s
python executer.py
```

Pour assembler le manuscrit et construire le PDF, depuis `livres` :

```bash
python sources-k8s/figures.py
python sources-k8s/assemble.py sources-k8s/k8s.src.md k8s.md
python build.py k8s.md Kubernetes_avance.pdf
```

## Ce qui est vérifié

- Le cluster kind est créé, l'image est construite et chargée, le chart s'installe.
- Les onze tests JUnit passent avant la construction de l'image.
- Les sondes, la readiness, la liveness et le redémarrage sont observés.
- RBAC autorise et refuse les actions attendues, avec un vrai `403`.
- L'Ingress route par Host et le certificat TLS d'atelier sert HTTPS.
- metrics-server fournit des mesures et le HPA passe à quatre réplicas sous charge.
- Le Job d'export réussit, le Job d'échec échoue après deux tentatives, le CronJob suspendu est déclenché manuellement.
- Le rolling update, le PDB et le rollback Helm sont observés.
- Les changements de ConfigMap et de Secret déclenchent des rollouts.
- `helm test` réussit et la porte affiche `6/6`.
- Le nettoyage supprime la release et le namespace.

## Ce qui n'est pas vérifié

- Le comportement sur un cluster multi-nœuds, avec répartition réelle et pannes de nœud.
- Un certificat TLS approuvé par une autorité publique et la rotation automatique.
- Les NetworkPolicies, l'isolation réseau et le chiffrement des Secrets au repos.
- Les identités cloud (IAM, IRSA, Workload Identity) et les registres privés.
- La performance sous une charge de production, les limites de débit et la facturation.
- La conformité, l'audit de sécurité et la validation par des lecteurs.

## Références

Les ouvrages et documentations suivants ont servi de références générales. Aucun texte, exemple ou jeu de données n'a été copié : les exemples, le catalogue, les scripts et les figures de ce tome sont originaux.

- *KUBERNETES WORKSHOP*, Zachary Arnold, Sahil Dua, Wei Huang et al. — référence générale sur les objets et les workflows Kubernetes (ouvrage présent dans `Assets/`, non copié).
- *The Docker Workshop*, Vincent Sesto, Onur Yilmaz et al. — référence sur les images et les conteneurs (ouvrage présent dans `Assets/`, non copié).
- Documentation officielle Kubernetes : concepts des workloads, Services, Ingress, RBAC, ConfigMap, Secret, Jobs, CronJobs, PodDisruptionBudget et HorizontalPodAutoscaler.
- Documentation officielle Helm : charts, valeurs, hooks, tests et rollback.
- Documentation officielle kind : création de clusters, chargement d'images et limites.
- Documentation de metrics-server et du contrôleur ingress-nginx pour les réglages spécifiques à kind.

Les versions, les chemins et les sorties de ce livre correspondent à la campagne décrite ci-dessus. Sur une autre machine, les noms de Pods, les adresses IP, les identifiants de manifeste et les horodatages différeront ; les décisions et les statuts doivent rester les mêmes.
