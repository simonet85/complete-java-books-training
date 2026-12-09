"""Génère les huit schémas SVG du tome Kubernetes avancé.

Usage (depuis livres/) : python sources-k8s/figures.py
Aucune dépendance externe : le SVG est écrit à la main.
"""
import pathlib

ICI = pathlib.Path(__file__).resolve().parent
FIGURES = ICI / "figures"

NAVY = "#0f3a5f"
ORANGE = "#c26a00"
BLUE = "#2f7ed8"
GREEN = "#2e9b4f"
RED = "#d9472b"
AMBER = "#c79a12"
PURPLE = "#7b4bb3"
GRAY = "#8a96a3"
INK = "#1f2328"
LIGHT = "#e6eef6"
PAPER = "#f4f5f7"
WHITE = "#ffffff"
FONT = "Segoe UI, Arial, sans-serif"
MONO = "Consolas, 'Courier New', monospace"
MARQUE = {NAVY: "a", RED: "r", GREEN: "g", BLUE: "b", ORANGE: "o", PURPLE: "p", GRAY: "y"}


def esc(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def t(x, y, s, size=14, fill=INK, weight="400", anchor="middle", mono=False):
    fam = MONO if mono else FONT
    return (f'<text x="{x:.1f}" y="{y:.1f}" font-family="{fam}" font-size="{size}" '
            f'fill="{fill}" font-weight="{weight}" text-anchor="{anchor}">{esc(s)}</text>')


def box(x, y, w, h, fill=WHITE, stroke=NAVY, sw=1.6, rx=8, dash=None):
    d = f' stroke-dasharray="{dash}"' if dash else ""
    return (f'<rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" rx="{rx}" '
            f'fill="{fill}" stroke="{stroke}" stroke-width="{sw}"{d}/>')


def line(x1, y1, x2, y2, color=GRAY, sw=1.2, dash=None):
    d = f' stroke-dasharray="{dash}"' if dash else ""
    return (f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" '
            f'stroke="{color}" stroke-width="{sw}"{d}/>')


def arrow(prefix, x1, y1, x2, y2, color=NAVY, sw=2, dash=None):
    d = f' stroke-dasharray="{dash}"' if dash else ""
    return (f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" '
            f'stroke="{color}" stroke-width="{sw}"{d} marker-end="url(#{prefix}-{MARQUE[color]})"/>')


def entete(w, h, prefix):
    marqueurs = "\n".join(
        f'<marker id="{prefix}-{k}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" '
        f'markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="{c}"/></marker>'
        for c, k in MARQUE.items())
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" '
            f'viewBox="0 0 {w} {h}" role="img">\n<defs>\n{marqueurs}\n</defs>')


def sortie(svg, nom):
    FIGURES.mkdir(exist_ok=True)
    (FIGURES / f"{nom}.svg").write_text(svg + "\n</svg>\n", encoding="utf-8")
    print("figure :", nom)


def kind():
    P, W, H = "kd", 780, 430
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "kind : un nœud Kubernetes dans un conteneur Docker", 14.5, NAVY, "700"))
    s.append(box(20, 50, 170, 320, WHITE, NAVY, 1.8))
    s.append(t(105, 76, "Poste Windows", 12, NAVY, "700"))
    s.append(t(105, 98, "Git Bash", 9.5, GRAY))
    s.append(box(34, 112, 142, 44, LIGHT, BLUE, 1.3))
    s.append(t(105, 132, "kubectl", 10, BLUE, "700", mono=True))
    s.append(t(105, 148, "client 1.36.1", 8, GRAY))
    s.append(box(34, 166, 142, 44, LIGHT, PURPLE, 1.3))
    s.append(t(105, 186, "helm", 10, PURPLE, "700", mono=True))
    s.append(t(105, 202, "4.3.3", 8, GRAY))
    s.append(box(34, 220, 142, 44, LIGHT, ORANGE, 1.3))
    s.append(t(105, 240, "kind", 10, ORANGE, "700", mono=True))
    s.append(t(105, 256, "0.33.0", 8, GRAY))
    s.append(box(34, 274, 142, 44, LIGHT, GREEN, 1.3))
    s.append(t(105, 294, "docker", 10, GREEN, "700", mono=True))
    s.append(t(105, 310, "29.8.2", 8, GRAY))
    s.append(t(105, 344, "~/.kube/config", 8.5, GRAY, mono=True))
    s.append(arrow(P, 190, 210, 235, 210, BLUE, 2))
    s.append(t(213, 200, "API", 8.5, BLUE))
    s.append(box(235, 50, 525, 320, WHITE, ORANGE, 2, dash="6 4"))
    s.append(t(497, 76, "conteneur biblio-control-plane · Kubernetes 1.37.0", 11.5, ORANGE, "700"))
    s.append(box(255, 92, 485, 70, LIGHT, NAVY, 1.4))
    s.append(t(497, 114, "plan de contrôle", 10.5, NAVY, "700"))
    for i, (nom, sous) in enumerate([("kube-apiserver", "443"), ("etcd", "état"), ("scheduler", "placement"),
                                    ("controller-manager", "boucles")]):
        x = 268 + i * 116
        s.append(box(x, 124, 105, 28, WHITE, NAVY, 1))
        s.append(t(x + 52, 136, nom, 7.2, NAVY, "600"))
        s.append(t(x + 52, 146, sous, 6.8, GRAY))
    s.append(t(497, 184, "pods du projet", 10.5, NAVY, "700"))
    s.append(box(255, 194, 150, 62, WHITE, GREEN, 1.5))
    s.append(t(330, 216, "bibliotheque-…", 8.5, GREEN, "700", mono=True))
    s.append(t(330, 234, "api :8080", 8, GRAY))
    s.append(t(330, 248, "non-root · probes", 7.5, GRAY))
    s.append(box(420, 194, 130, 62, WHITE, GREEN, 1.5))
    s.append(t(485, 216, "client", 8.5, GREEN, "700", mono=True))
    s.append(t(485, 234, "curlimages/curl", 7.2, GRAY))
    s.append(t(485, 248, "sleep 3600", 7.2, GRAY))
    s.append(box(565, 194, 160, 62, WHITE, PURPLE, 1.5))
    s.append(t(645, 216, "ingress-nginx", 8.5, PURPLE, "700"))
    s.append(t(645, 234, "ns ingress-nginx", 7.2, GRAY))
    s.append(t(645, 248, "NodePort + admission off", 6.8, GRAY))
    s.append(box(255, 274, 470, 40, WHITE, BLUE, 1.3))
    s.append(t(490, 290, "image bibliotheque-k8s:1.0 chargée dans containerd", 8.8, BLUE, "600"))
    s.append(t(490, 304, "kind load docker-image : pas de registre à installer", 7.8, GRAY))
    s.append(box(255, 326, 470, 28, LIGHT, LIGHT, 0, 5))
    s.append(t(490, 344, "Le cluster vit dans Docker ; kind delete cluster efface tout.", 8.5, NAVY, "600"))
    s.append(t(W / 2, 400, "Trois outils, un contexte : kubectl et helm parlent au même apiserver.", 9.5, NAVY, "600"))
    sortie("".join(s), "kind")


def chart():
    P, W, H = "ch", 780, 430
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Un chart : des valeurs, des modèles, une release", 14.5, NAVY, "700"))
    s.append(box(20, 55, 190, 300, WHITE, GREEN, 1.7))
    s.append(t(115, 80, "values.yaml", 11.5, GREEN, "700", mono=True))
    s.append(t(115, 100, "+ --set", 9, GRAY))
    for i, (k, v) in enumerate([("replicaCount", "1"), ("image.tag", "1.0"), ("config.version", "1.0"),
                                ("ingress.enabled", "false"), ("autoscaling", "false"), ("pdb / job", "false")]):
        y = 118 + i * 27
        s.append(t(35, y, k, 8.3, INK, mono=True, anchor="start"))
        s.append(t(190, y, v, 8.3, GRAY, mono=True, anchor="end"))
    s.append(t(115, 310, "une valeur = un défaut", 8.5, GREEN, "600"))
    s.append(t(115, 326, "surchargeable sans toucher au YAML", 7.6, GRAY))
    s.append(box(255, 55, 225, 300, WHITE, BLUE, 1.7))
    s.append(t(367, 80, "templates/", 11.5, BLUE, "700", mono=True))
    for i, (nom, sous) in enumerate([("_helpers.tpl", "noms et labels"), ("deployment.yaml", "pods, sondes"),
                                    ("service.yaml", "ClusterIP"), ("ingress.yaml", "si activé"),
                                    ("hpa.yaml", "si activé"), ("pdb.yaml", "si activé"),
                                    ("job / cronjob", "si activé"), ("tests/", "helm test")]):
        y = 102 + i * 28
        s.append(t(270, y, nom, 8.8, BLUE, mono=True, anchor="start"))
        s.append(t(465, y, sous, 7.6, GRAY, anchor="end"))
    s.append(arrow(P, 210, 205, 255, 205, BLUE, 2))
    s.append(t(233, 195, "rend", 8.5, BLUE))
    s.append(box(525, 55, 235, 300, WHITE, PURPLE, 1.7))
    s.append(t(642, 80, "release bibliotheque", 11.5, PURPLE, "700"))
    s.append(box(540, 98, 205, 50, LIGHT, PURPLE, 1.2))
    s.append(t(642, 118, "révision 1 → 2 → 3", 9.2, PURPLE, "700"))
    s.append(t(642, 136, "helm history", 7.6, GRAY, mono=True))
    s.append(t(642, 172, "objets créés", 9.5, NAVY, "700"))
    for i, nom in enumerate(["Deployment + Pods", "Service + EndpointSlice", "ConfigMap + Secret",
                             "Ingress · HPA · PDB", "Job · CronJob"]):
        s.append(t(642, 194 + i * 20, nom, 8.4, INK))
    s.append(t(642, 310, "helm rollback 1", 8.8, RED, "700", mono=True))
    s.append(t(642, 326, "revient à un manifeste connu", 7.6, GRAY))
    s.append(box(20, 375, 740, 30, LIGHT, LIGHT, 0, 5))
    s.append(t(390, 394, "helm lint → helm template → helm install/upgrade --wait → helm test", 8.8, NAVY, "600", mono=True))
    sortie("".join(s), "chart")


def sondes():
    P, W, H = "sd", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Trois sondes, trois décisions différentes", 14.5, NAVY, "700"))
    s.append(box(20, 50, 170, 250, WHITE, BLUE, 1.6))
    s.append(t(105, 74, "startupProbe", 11, BLUE, "700"))
    s.append(t(105, 94, "GET /sante", 8.8, INK, mono=True))
    s.append(t(105, 112, "toutes les 2 s", 8.2, GRAY))
    s.append(t(105, 130, "30 essais", 8.2, GRAY))
    s.append(t(105, 154, "échec = le conteneur", 8.2, INK))
    s.append(t(105, 170, "est tué et relancé", 8.2, INK))
    s.append(t(105, 208, "Tant qu'elle court,", 8.4, NAVY, "600"))
    s.append(t(105, 224, "readiness et liveness", 8.4, NAVY, "600"))
    s.append(t(105, 240, "attendent.", 8.4, NAVY, "600"))
    s.append(t(105, 280, "démarrage lent :", 8, GRAY))
    s.append(t(105, 294, "on protège le boot", 8, GRAY))
    s.append(box(215, 50, 250, 250, WHITE, GREEN, 1.6))
    s.append(t(340, 74, "readinessProbe", 11, GREEN, "700"))
    s.append(t(340, 94, "GET /pret", 8.8, INK, mono=True))
    s.append(t(340, 112, "toutes les 5 s", 8.2, GRAY))
    s.append(t(340, 130, "échec = retiré du Service", 8.2, INK))
    s.append(t(340, 154, "Pas de redémarrage.", 8.4, GREEN, "600"))
    s.append(t(340, 170, "L'EndpointSlice perd l'IP.", 8.4, GREEN, "600"))
    s.append(box(240, 192, 200, 58, LIGHT, GREEN, 1.2))
    s.append(t(340, 214, "prêt : 10.244.0.7", 8.7, GREEN, "700", mono=True))
    s.append(t(340, 234, "pas prêt : (vide)", 8.7, RED, "700", mono=True))
    s.append(t(340, 276, "la capacité vue par", 8, GRAY))
    s.append(t(340, 290, "le Service diminue", 8, GRAY))
    s.append(box(490, 50, 270, 250, WHITE, RED, 1.6))
    s.append(t(625, 74, "livenessProbe", 11, RED, "700"))
    s.append(t(625, 94, "GET /sante", 8.8, INK, mono=True))
    s.append(t(625, 112, "toutes les 10 s", 8.2, GRAY))
    s.append(t(625, 130, "3 échecs = redémarrage", 8.2, INK))
    s.append(t(625, 154, "Le Pod reste, le", 8.4, RED, "600"))
    s.append(t(625, 170, "conteneur repart.", 8.4, RED, "600"))
    s.append(box(510, 192, 230, 58, LIGHT, RED, 1.2))
    s.append(t(625, 214, "RESTARTS 1", 9, RED, "700", mono=True))
    s.append(t(625, 234, "Last State: Error", 8.4, INK, mono=True))
    s.append(t(625, 276, "à réserver aux pannes", 8, GRAY))
    s.append(t(625, 290, "irrécupérables", 8, GRAY))
    s.append(t(W / 2, 340, "La readiness enlève du trafic ; la liveness remplace un conteneur ;", 9.5, NAVY, "600"))
    s.append(t(W / 2, 360, "la startup empêche les deux autres de juger un démarrage encore incomplet.", 9.5, NAVY, "600"))
    sortie("".join(s), "sondes")


def rbac():
    P, W, H = "rb", 780, 410
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "RBAC : qui peut faire quoi, dans quel namespace", 14.5, NAVY, "700"))
    s.append(box(20, 55, 185, 250, WHITE, PURPLE, 1.7))
    s.append(t(112, 80, "ServiceAccount", 11, PURPLE, "700"))
    s.append(t(112, 100, "biblio/bibliotheque", 8.4, INK, mono=True))
    s.append(box(35, 116, 155, 60, LIGHT, PURPLE, 1.2))
    s.append(t(112, 138, "Pod → API", 8.8, PURPLE, "700"))
    s.append(t(112, 156, "automountServiceAccount", 6.8, GRAY))
    s.append(t(112, 168, "Token: false", 7.5, RED, "700", mono=True))
    s.append(t(112, 200, "aucun jeton monté :", 8.2, INK))
    s.append(t(112, 216, "le Pod ne peut pas", 8.2, INK))
    s.append(t(112, 232, "appeler l'API par défaut", 8.2, INK))
    s.append(t(112, 264, "kubectl --as=…", 8.4, GRAY, mono=True))
    s.append(t(112, 282, "simule l'identité", 8, GRAY))
    s.append(arrow(P, 205, 170, 280, 170, PURPLE, 2))
    s.append(t(242, 160, "requête", 8.5, PURPLE))
    s.append(box(280, 55, 215, 250, WHITE, NAVY, 1.7))
    s.append(t(387, 80, "kube-apiserver", 11, NAVY, "700"))
    s.append(t(387, 104, "1. authentification", 8.8, INK, anchor="start"))
    s.append(t(387, 124, "   certificate, token,", 8, GRAY, anchor="start"))
    s.append(t(387, 140, "   ou --as simulé", 8, GRAY, anchor="start"))
    s.append(t(387, 168, "2. autorisation RBAC", 8.8, INK, anchor="start"))
    s.append(t(387, 188, "   Role + RoleBinding", 8, GRAY, anchor="start"))
    s.append(t(387, 204, "   dans le namespace", 8, GRAY, anchor="start"))
    s.append(t(387, 232, "3. décision", 8.8, INK, anchor="start"))
    s.append(box(300, 248, 80, 26, LIGHT, GREEN, 1.1))
    s.append(t(340, 265, "allow", 8.5, GREEN, "700"))
    s.append(box(390, 248, 80, 26, LIGHT, RED, 1.1))
    s.append(t(430, 265, "deny", 8.5, RED, "700"))
    s.append(arrow(P, 495, 170, 545, 170, NAVY, 2))
    s.append(box(545, 55, 215, 250, WHITE, GREEN, 1.7))
    s.append(t(652, 80, "Role lecteur", 11, GREEN, "700"))
    s.append(t(652, 102, "resources", 8.2, GRAY, anchor="start"))
    s.append(t(556, 120, "pods, pods/log", 8.5, INK, mono=True, anchor="start"))
    s.append(t(556, 138, "configmaps", 8.5, INK, mono=True, anchor="start"))
    s.append(t(652, 160, "verbs", 8.2, GRAY, anchor="start"))
    s.append(t(556, 178, "get, list, watch", 8.5, INK, mono=True, anchor="start"))
    s.append(t(652, 202, "accordé", 8.2, GRAY, anchor="start"))
    s.append(t(556, 220, "✓ list pods", 8.5, GREEN, "700", mono=True, anchor="start"))
    s.append(t(556, 238, "✓ get pods/log", 8.5, GREEN, "700", mono=True, anchor="start"))
    s.append(t(652, 262, "refusé", 8.2, GRAY, anchor="start"))
    s.append(t(556, 280, "✗ secrets, delete, deploy", 8, RED, "700", mono=True, anchor="start"))
    s.append(box(20, 330, 740, 50, LIGHT, LIGHT, 0, 6))
    s.append(t(390, 350, "Le Role ne sort pas du namespace ; un ClusterRole serait nécessaire pour les nœuds.", 8.8, NAVY, "600"))
    s.append(t(390, 368, "Moindre privilège : le service lit ses journaux et ses ConfigMaps, rien de plus.", 8.5, GRAY))
    sortie("".join(s), "rbac")


def ingress():
    P, W, H = "in", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Ingress : une porte d'entrée, un routeur par Host", 14.5, NAVY, "700"))
    s.append(box(15, 75, 120, 70, WHITE, BLUE, 1.7))
    s.append(t(75, 101, "client", 10.5, BLUE, "700"))
    s.append(t(75, 121, "curl + Host", 8, GRAY))
    s.append(arrow(P, 135, 110, 195, 110, BLUE, 2))
    s.append(t(165, 100, ":80", 8, BLUE))
    s.append(box(195, 65, 180, 90, WHITE, PURPLE, 1.7))
    s.append(t(285, 88, "ingress-nginx", 10.5, PURPLE, "700"))
    s.append(t(285, 108, "contrôleur", 8.5, GRAY))
    s.append(t(285, 128, "NodePort 80/443", 8, INK, mono=True))
    s.append(t(285, 144, "admission off", 7.5, GRAY))
    s.append(arrow(P, 375, 110, 435, 110, PURPLE, 2))
    s.append(box(435, 65, 155, 90, WHITE, ORANGE, 1.7))
    s.append(t(512, 88, "Ingress", 10.5, ORANGE, "700"))
    s.append(t(512, 108, "bibliotheque.test", 8.2, INK, mono=True))
    s.append(t(512, 128, "path / → service", 8, GRAY))
    s.append(t(512, 144, "TLS: bibliotheque-tls", 7.5, GREEN, "600"))
    s.append(arrow(P, 590, 110, 650, 110, ORANGE, 2))
    s.append(box(650, 65, 115, 90, WHITE, GREEN, 1.7))
    s.append(t(707, 88, "Service", 10.5, GREEN, "700"))
    s.append(t(707, 108, "port 80", 8.5, GRAY))
    s.append(t(707, 128, "→ 8080", 8.5, GRAY))
    s.append(t(707, 144, "2 pods", 8.5, GRAY))
    s.append(line(707, 155, 707, 195, GREEN, 1.5))
    s.append(line(640, 195, 755, 195, GREEN, 1.5))
    s.append(line(660, 195, 660, 215, GREEN, 1.5))
    s.append(line(754, 195, 754, 215, GREEN, 1.5))
    s.append(line(700, 195, 700, 215, GREEN, 1.5))
    s.append(box(625, 215, 70, 38, WHITE, GREEN, 1.2))
    s.append(t(660, 238, "api", 8, GREEN, "700", mono=True))
    s.append(box(690, 215, 70, 38, WHITE, GREEN, 1.2))
    s.append(t(725, 238, "api", 8, GREEN, "700", mono=True))
    s.append(box(20, 275, 355, 75, WHITE, GREEN, 1.5))
    s.append(t(197, 300, "Host: bibliotheque.test", 9, GREEN, "700", mono=True))
    s.append(t(197, 320, "règle trouvée → 200 + JSON", 8.5, INK))
    s.append(t(197, 338, "la requête atteint un Pod prêt", 8, GRAY))
    s.append(box(405, 275, 355, 75, WHITE, RED, 1.5))
    s.append(t(582, 300, "sans Host (IP du contrôleur)", 9, RED, "700", mono=True))
    s.append(t(582, 320, "aucune règle → 404", 8.5, INK))
    s.append(t(582, 338, "le Service n'est jamais atteint", 8, GRAY))
    s.append(t(W / 2, 380, "Le contrôleur termine le TLS, puis route selon le Host et le chemin.", 9.3, NAVY, "600"))
    sortie("".join(s), "ingress")


def hpa():
    P, W, H = "hp", 780, 410
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "HPA : une boucle mesure, compare, redimensionne", 14.5, NAVY, "700"))
    s.append(box(20, 60, 180, 80, WHITE, PURPLE, 1.6))
    s.append(t(110, 85, "metrics-server", 10, PURPLE, "700"))
    s.append(t(110, 105, "kubelet /metrics", 7.8, GRAY, mono=True))
    s.append(t(110, 123, "CPU, mémoire", 7.8, GRAY))
    s.append(arrow(P, 200, 100, 270, 100, PURPLE, 2))
    s.append(t(235, 90, "metrics API", 8, PURPLE))
    s.append(box(270, 55, 210, 90, WHITE, NAVY, 1.6))
    s.append(t(375, 80, "HorizontalPodAutoscaler", 9.5, NAVY, "700"))
    s.append(t(375, 102, "min 1 · max 4", 8.5, INK, mono=True))
    s.append(t(375, 120, "cible CPU 60 %", 8.5, INK, mono=True))
    s.append(t(375, 137, "current 499 % → 4", 8.2, RED, "700", mono=True))
    s.append(arrow(P, 480, 100, 550, 100, NAVY, 2))
    s.append(t(515, 90, "scale", 8, NAVY))
    s.append(box(550, 55, 210, 90, WHITE, GREEN, 1.6))
    s.append(t(655, 80, "Deployment", 10, GREEN, "700"))
    s.append(t(655, 102, "replicas: 1 → 4", 8.5, INK, mono=True))
    s.append(t(655, 120, "RollingUpdate", 8, GRAY))
    s.append(t(655, 137, "requests.cpu: 100m", 7.8, GRAY, mono=True))
    s.append(box(20, 190, 300, 110, WHITE, ORANGE, 1.6))
    s.append(t(170, 214, "générateur de charge", 10, ORANGE, "700"))
    s.append(t(170, 236, "Pod busybox · 6 boucles", 8.5, INK))
    s.append(t(170, 256, "GET /travail?ms=250", 8.2, INK, mono=True))
    s.append(t(170, 278, "chaque appel occupe le CPU 250 ms", 7.8, GRAY))
    s.append(arrow(P, 320, 245, 550, 130, ORANGE, 1.8, "5 3"))
    s.append(t(430, 172, "charge HTTP", 8, ORANGE))
    s.append(box(350, 190, 200, 110, WHITE, BLUE, 1.6))
    s.append(t(450, 214, "Pod api", 10, BLUE, "700"))
    s.append(t(450, 236, "/travail", 8.5, INK, mono=True))
    s.append(t(450, 256, "duree 1..2000 ms", 8.2, GRAY))
    s.append(t(450, 278, "CPU réellement consommé", 7.8, GRAY))
    s.append(arrow(P, 550, 245, 650, 145, BLUE, 1.8, "5 3"))
    s.append(t(625, 200, "mesures", 8, BLUE))
    s.append(box(20, 325, 740, 45, LIGHT, LIGHT, 0, 5))
    s.append(t(390, 344, "Sans requests.cpu, l'HPA ne peut pas calculer de pourcentage.", 8.8, RED, "600"))
    s.append(t(390, 360, "Le seuil est une moyenne sur les Pods prêts ; le max borne la facture.", 8.5, GRAY))
    sortie("".join(s), "hpa")


def rollout():
    P, W, H = "ro", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Rolling update : un nouveau ReplicaSet prend la relève", 14.5, NAVY, "700"))
    s.append(box(20, 55, 360, 140, WHITE, GRAY, 1.6))
    s.append(t(200, 80, "ancien ReplicaSet", 11, GRAY, "700"))
    s.append(t(200, 100, "bibliotheque-cc8d4f9c6", 8.2, INK, mono=True))
    for i, x in enumerate([45, 145, 245]):
        s.append(box(x, 118, 80, 52, LIGHT, GRAY, 1.2))
        s.append(t(x + 40, 140, "api 1.0", 8, GRAY, "700"))
        s.append(t(x + 40, 156, "prêt", 7.2, GRAY))
    s.append(t(200, 188, "3 Pods · le modèle précédent", 7.8, GRAY))
    s.append(box(400, 55, 360, 140, WHITE, GREEN, 1.6))
    s.append(t(580, 80, "nouveau ReplicaSet", 11, GREEN, "700"))
    s.append(t(580, 100, "bibliotheque-7f5c9d8b4", 8.2, INK, mono=True))
    s.append(box(430, 118, 90, 52, LIGHT, GREEN, 1.2))
    s.append(t(475, 140, "api 1.1", 8, GREEN, "700"))
    s.append(t(475, 156, "prêt", 7.2, GREEN))
    s.append(box(535, 118, 90, 52, WHITE, GREEN, 1.2, dash="4 3"))
    s.append(t(580, 140, "api 1.1", 8, GREEN, "700"))
    s.append(t(580, 156, "surge +1", 7.2, GRAY))
    s.append(t(580, 188, "maxSurge 1 · maxUnavailable 0", 7.8, GRAY))
    s.append(arrow(P, 380, 125, 400, 125, GREEN, 2))
    s.append(t(390, 117, "crée", 7.5, GREEN))
    s.append(box(20, 220, 360, 90, WHITE, BLUE, 1.5))
    s.append(t(200, 244, "1. créer un Pod 1.1 supplémentaire", 8.6, INK, anchor="start"))
    s.append(t(200, 264, "2. attendre readiness", 8.6, INK, anchor="start"))
    s.append(t(200, 284, "3. retirer un Pod 1.0", 8.6, INK, anchor="start"))
    s.append(t(200, 304, "4. répéter jusqu'au remplacement complet", 8.3, GRAY, anchor="start"))
    s.append(box(400, 220, 360, 90, WHITE, RED, 1.5))
    s.append(t(580, 244, "PDB minAvailable 1", 9, RED, "700"))
    s.append(t(580, 264, "3 Pods prêts → 2 évictions permises", 8.3, INK))
    s.append(t(580, 284, "une panne de nœud n'est pas couverte", 8, GRAY))
    s.append(t(580, 304, "le PDB ne remplace pas les réplicas", 8, GRAY))
    s.append(t(W / 2, 345, "Le Service ne route que vers les Pods prêts : le trafic bascule à mesure.", 9.3, NAVY, "600"))
    s.append(t(W / 2, 365, "L'ancien ReplicaSet reste à zéro Pod, conservé pour l'historique.", 9, GRAY))
    sortie("".join(s), "rollout")


def jobs():
    P, W, H = "jb", 780, 430
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Job et CronJob : exécuter jusqu'au succès", 14.5, NAVY, "700"))
    s.append(box(20, 55, 360, 145, WHITE, GREEN, 1.6))
    s.append(t(200, 80, "Job bibliotheque-export", 10.5, GREEN, "700"))
    s.append(t(200, 102, "backoffLimit: 1 · ttl 300 s", 8.2, GRAY, mono=True))
    s.append(box(40, 118, 140, 55, LIGHT, GREEN, 1.3))
    s.append(t(110, 140, "Pod 1", 9, GREEN, "700"))
    s.append(t(110, 158, "java -jar … export", 7.5, INK, mono=True))
    s.append(arrow(P, 180, 145, 220, 145, GREEN, 2))
    s.append(box(220, 118, 140, 55, LIGHT, GREEN, 1.3))
    s.append(t(290, 140, "COMPLETE", 9, GREEN, "700"))
    s.append(t(290, 158, "1/1 · log 5 livres", 7.5, GRAY))
    s.append(box(400, 55, 360, 145, WHITE, RED, 1.6))
    s.append(t(580, 80, "Job echec", 10.5, RED, "700"))
    s.append(t(580, 102, "backoffLimit: 1 → 2 essais", 8.2, GRAY, mono=True))
    s.append(box(420, 118, 140, 55, LIGHT, RED, 1.3))
    s.append(t(490, 140, "Pod 1", 9, RED, "700"))
    s.append(t(490, 158, "exit 2", 8, INK, mono=True))
    s.append(t(570, 145, "→", 12, GRAY, "700"))
    s.append(box(590, 118, 140, 55, LIGHT, RED, 1.3))
    s.append(t(660, 140, "Pod 2", 9, RED, "700"))
    s.append(t(660, 158, "exit 2 → FAILED", 8, INK, mono=True))
    s.append(box(20, 230, 360, 145, WHITE, PURPLE, 1.6))
    s.append(t(200, 255, "CronJob bibliotheque-export-cron", 9.3, PURPLE, "700"))
    s.append(t(200, 277, "schedule */5 * * * * · suspend true", 7.8, GRAY, mono=True))
    s.append(t(200, 302, "en pause : aucune exécution automatique", 8.2, INK))
    s.append(box(40, 318, 320, 38, LIGHT, PURPLE, 1.2))
    s.append(t(200, 341, "kubectl create job --from=cronjob/…", 8.2, PURPLE, "700", mono=True))
    s.append(t(200, 366, "un Job manuel, même modèle", 7.8, GRAY))
    s.append(box(400, 230, 360, 145, WHITE, NAVY, 1.6))
    s.append(t(580, 255, "Ce que l'on observe", 10, NAVY, "700"))
    s.append(t(420, 280, "kubectl wait --for=condition=complete", 8.2, INK, mono=True, anchor="start"))
    s.append(t(420, 300, "kubectl wait --for=condition=failed", 8.2, INK, mono=True, anchor="start"))
    s.append(t(420, 320, "kubectl logs job/…", 8.2, INK, mono=True, anchor="start"))
    s.append(t(420, 340, "completions / succeeded / failed", 8.2, GRAY, anchor="start"))
    s.append(t(420, 360, "TTL supprime le Pod terminé", 8.2, GRAY, anchor="start"))
    s.append(t(W / 2, 405, "Un Job n'est pas un Deployment : il vise un nombre de succès, pas un état permanent.", 9.3, NAVY, "600"))
    sortie("".join(s), "jobs")


def porte():
    P, W, H = "pt", 780, 420
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La porte de vérification : six preuves, une seule commande", 14.5, NAVY, "700"))
    preuves = [
        ("1", "release et 2 pods prêts", "readyReplicas ≥ 2", GREEN),
        ("2", "Ingress répond 200", "Host: bibliotheque.test", BLUE),
        ("3", "RBAC refuse les secrets", "can-i list secrets = no", RED),
        ("4", "HPA a une mesure", "currentMetrics non vide", PURPLE),
        ("5", "Job d'export terminé", "succeeded = 1", ORANGE),
        ("6", "test Helm réussi", "Phase: Succeeded", NAVY),
    ]
    for i, (n, titre, detail, coul) in enumerate(preuves):
        y = 58 + i * 42
        s.append(box(35, y, 500, 34, WHITE, coul, 1.3))
        s.append(box(45, y + 6, 22, 22, coul, coul, 0, 4))
        s.append(t(56, y + 22, n, 9.5, WHITE, "700"))
        s.append(t(80, y + 21, titre, 9.3, INK, "600", anchor="start"))
        s.append(t(515, y + 21, detail, 7.8, GRAY, mono=True, anchor="end"))
    s.append(box(565, 58, 180, 240, LIGHT, NAVY, 1.6))
    s.append(t(655, 84, "verifier()", 10.5, NAVY, "700", mono=True))
    s.append(t(655, 108, "code 0 → ok", 8.5, GREEN))
    s.append(t(655, 128, "code ≠ 0 → ECHEC", 8.5, RED))
    s.append(t(655, 152, "compteur ok", 8.5, INK))
    s.append(t(655, 178, "porte : 6/6", 13, GREEN, "700", mono=True))
    s.append(t(655, 206, "journal dans", 8, GRAY))
    s.append(t(655, 220, "/tmp/biblio-check.log", 7.4, GRAY, mono=True))
    s.append(t(655, 252, "aucune preuve", 8.2, NAVY, "600"))
    s.append(t(655, 268, "n'est déclarée", 8.2, NAVY, "600"))
    s.append(t(655, 284, "sans commande", 8.2, NAVY, "600"))
    s.append(box(35, 320, 710, 60, WHITE, GREEN, 1.6))
    s.append(t(390, 344, "helm uninstall bibliotheque · kubectl delete namespace biblio", 9.2, GREEN, "700", mono=True))
    s.append(t(390, 364, "Le cluster kind reste ; seuls la release et son namespace disparaissent.", 8.3, GRAY))
    s.append(t(W / 2, 402, "Une pile complète n'est finie que lorsque la porte passe et que le nettoyage se vérifie.", 9.3, NAVY, "600"))
    sortie("".join(s), "porte")


for f in (kind, chart, sondes, rbac, ingress, hpa, rollout, jobs, porte):
    f()
