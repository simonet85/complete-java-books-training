"""Génère les schémas SVG du tome Spring avancé.

Usage (depuis livres/) : python sources-spring-avance/figures.py

Les sept schémas illustrent le proxy Spring, la propagation transactionnelle,
le cache Redis, l'invalidation après commit, le verrou distribué, le chunk Batch
et la surface d'observation. Aucune dépendance externe.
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


def proxy():
    P, W, H = "px", 780, 405
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Le conteneur ne donne pas le bean, mais son proxy", 15, NAVY, "600"))
    s.append(box(24, 62, 150, 70, WHITE, BLUE, 1.6))
    s.append(t(99, 88, "DemoAopControleur", 11, BLUE, "700"))
    s.append(t(99, 106, "appel depuis l'extérieur", 9, GRAY))
    s.append(box(224, 62, 166, 70, LIGHT, NAVY, 1.8))
    s.append(t(307, 88, "proxy CGLIB", 13, NAVY, "700"))
    s.append(t(307, 106, "SurveillanceAspect", 10, GRAY, mono=True))
    s.append(box(440, 62, 168, 70, WHITE, GREEN, 1.6))
    s.append(t(524, 88, "DemoAopService", 12, GREEN, "700"))
    s.append(t(524, 106, "objet cible", 9, GRAY))
    s.append(arrow(P, 174, 97, 224, 97, BLUE, 2))
    s.append(t(199, 88, "appel", 9, BLUE))
    s.append(arrow(P, 390, 97, 440, 97, NAVY, 2))
    s.append(t(415, 88, "proceed", 9, NAVY, mono=True))
    s.append(arrow(P, 524, 132, 524, 176, GREEN, 2))
    s.append(t(580, 158, "méthode mesurée", 9, GREEN))

    s.append(box(360, 176, 210, 76, WHITE, GREEN, 1.6))
    s.append(t(465, 201, "appeleeEnInterne()", 11, INK, "600", mono=True))
    s.append(t(465, 220, "this.methodeInterne()", 10, GRAY, mono=True))
    s.append(t(465, 239, "auto-invocation", 9, RED, "600"))
    s.append(line(524, 252, 524, 286, RED, 1.8, "4 4"))
    s.append(line(514, 276, 534, 296, RED, 1.8))
    s.append(line(534, 276, 514, 296, RED, 1.8))
    s.append(t(524, 316, "le proxy est contourné", 9, RED, "600"))

    s.append(box(604, 176, 148, 76, WHITE, RED, 1.5, 8, "5 4"))
    s.append(t(678, 200, "aspect non exécuté", 10, RED, "700"))
    s.append(t(678, 219, "aucun compteur", 9, GRAY))
    s.append(t(678, 237, "aucune transaction", 9, GRAY))

    s.append(box(30, 332, 720, 48, WHITE, PURPLE, 1.4, 8, "5 4"))
    s.append(t(390, 352, "Règle : traverser le proxy à chaque fois qu'un conseil doit s'appliquer.", 11, PURPLE, "700"))
    s.append(t(390, 370, "Un appel interne à this ne déclenche ni aspect, ni transaction, ni cache.", 10, GRAY))
    sortie("".join(s), "proxy")


def propagation():
    P, W, H = "tx", 780, 430
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 27, "Trois appels, trois devenirs de la ligne d'audit", 15, NAVY, "600"))

    colonnes = [
        (24, "REQUIRES_NEW", GREEN, "nouvelle transaction", "audit commité", "externe rollback", "1 ligne conservée"),
        (274, "REQUIRED", BLUE, "même transaction", "audit dans la tx", "rollback global", "0 ligne conservée"),
        (524, "auto-invocation", RED, "this.ecrire()", "proxy contourné", "rollback global", "0 ligne conservée"),
    ]
    for x, titre, couleur, ligne1, ligne2, ligne3, bilan in colonnes:
        s.append(box(x, 48, 232, 264, WHITE, couleur, 1.6))
        s.append(t(x + 116, 72, titre, 12, couleur, "700", mono=True))
        s.append(box(x + 16, 88, 200, 38, LIGHT, GRAY, 1.2))
        s.append(t(x + 116, 112, "service appelant @Transactional", 9, INK))
        s.append(arrow(P, x + 116, 126, x + 116, 154, couleur, 2))
        s.append(t(x + 116, 146, "audit", 9, couleur))
        s.append(box(x + 16, 154, 200, 70, PAPER, couleur, 1.4))
        s.append(t(x + 116, 174, ligne1, 10, INK, "600"))
        s.append(t(x + 116, 192, ligne2, 9, GRAY))
        s.append(t(x + 116, 212, ligne3, 9, RED))
        s.append(box(x + 16, 232, 200, 50, WHITE, GRAY, 1.2, 8, "4 3"))
        s.append(t(x + 116, 252, "exception métier", 9, RED, "600"))
        s.append(t(x + 116, 268, bilan, 11, couleur, "700"))

    s.append(box(40, 320, 700, 44, WHITE, GRAY, 1.2, 8, "4 3"))
    s.append(t(390, 340, "La propagation ne s'applique qu'au franchissement d'un proxy.", 11, NAVY, "700"))
    s.append(t(390, 357, "Même transaction pour REQUIRED ; transaction suspendue puis reprise pour REQUIRES_NEW.", 9, GRAY))
    s.append(t(390, 394, "Le rollback par défaut vise les RuntimeException ; une exception vérifiée ne suffit pas.", 9, ORANGE))
    sortie("".join(s), "propagation")


def cache():
    P, W, H = "ca", 780, 410
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 27, "Deux lectures, un seul accès à la base", 15, NAVY, "600"))
    s.append(box(24, 66, 120, 62, WHITE, BLUE, 1.6))
    s.append(t(84, 90, "client HTTP", 11, BLUE, "700"))
    s.append(t(84, 108, "GET /demo/cache", 8, GRAY, mono=True))
    s.append(box(174, 66, 126, 62, WHITE, NAVY, 1.6))
    s.append(t(237, 90, "contrôleur", 11, NAVY, "700"))
    s.append(t(237, 108, "deux appels", 8, GRAY))
    s.append(box(330, 66, 150, 62, LIGHT, NAVY, 1.8))
    s.append(t(405, 88, "@Cacheable", 11, NAVY, "700", mono=True))
    s.append(t(405, 107, "proxy + intercepteur", 8, GRAY))
    s.append(arrow(P, 144, 97, 174, 97, BLUE, 2))
    s.append(arrow(P, 300, 97, 330, 97, NAVY, 2))

    s.append(box(540, 36, 210, 92, WHITE, ORANGE, 1.6))
    s.append(t(645, 58, "Redis db 1", 12, ORANGE, "700"))
    s.append(t(645, 77, "biblio:livres::ISBN", 9, INK, mono=True))
    s.append(t(645, 95, "JSON typé, TTL 60 s", 9, GRAY))
    s.append(t(645, 113, "première lecture : MISS", 9, RED, "600"))
    s.append(arrow(P, 480, 82, 540, 82, ORANGE, 2))
    s.append(arrow(P, 540, 112, 480, 112, GREEN, 2, "5 3"))
    s.append(t(510, 132, "PUT", 9, GREEN, mono=True))

    s.append(box(500, 172, 240, 100, WHITE, GREEN, 1.6))
    s.append(t(620, 196, "H2", 13, GREEN, "700"))
    s.append(t(620, 216, "livres.findById(isbn)", 9, GRAY, mono=True))
    s.append(t(620, 234, "compteur lecturesBase++", 9, GRAY))
    s.append(t(620, 252, "seulement sur MISS", 9, RED, "600"))
    s.append(line(405, 128, 405, 222, GRAY, 1.4, "4 3"))
    s.append(line(405, 222, 500, 222, GREEN, 2))
    s.append(t(452, 213, "MISS", 9, RED, "600"))

    s.append(box(540, 302, 210, 66, WHITE, BLUE, 1.4, 8, "5 4"))
    s.append(t(645, 324, "deuxième lecture", 10, BLUE, "700"))
    s.append(t(645, 342, "premier MISS, second HIT", 9, GRAY))
    s.append(t(645, 359, "total base = 1", 11, GREEN, "700"))
    s.append(arrow(P, 480, 97, 540, 326, BLUE, 1.2, "4 3"))

    s.append(box(30, 286, 440, 58, WHITE, PURPLE, 1.4, 8, "5 4"))
    s.append(t(250, 307, "Clé = cacheNames + :: + key", 10, PURPLE, "700", mono=True))
    s.append(t(250, 325, "ttl 60 s, null non caché, sérialiseur JSON avec type", 9, GRAY))
    sortie("".join(s), "cache")


def invalidation():
    P, W, H = "iv", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 27, "Invalider après le commit, jamais avant", 15, NAVY, "600"))
    etapes = [
        (46, "1", "lecture", "MISS, puis cache", BLUE),
        (188, "2", "emprunt", "tx ouverte", NAVY),
        (330, "3", "commit", "état durable", GREEN),
        (472, "4", "événement", "AFTER_COMMIT", PURPLE),
        (614, "5", "evict", "cache vidé", ORANGE),
    ]
    for x, n, titre, detail, couleur in etapes:
        s.append(box(x, 62, 120, 76, WHITE, couleur, 1.7))
        s.append(t(x + 60, 84, n, 12, couleur, "700"))
        s.append(t(x + 60, 104, titre, 11, INK, "600"))
        s.append(t(x + 60, 122, detail, 8, GRAY))
    for x in (166, 308, 450, 592):
        s.append(arrow(P, x, 100, x + 22, 100, GRAY, 2))

    s.append(box(46, 176, 262, 92, WHITE, NAVY, 1.5))
    s.append(t(177, 200, "ServiceEmprunt.emprunter", 10, NAVY, "700", mono=True))
    s.append(t(177, 220, "livre.emprunterUn()", 9, GRAY, mono=True))
    s.append(t(177, 238, "audit + emprunt enregistrés", 9, GRAY))
    s.append(t(177, 256, "publishEvent(EmpruntEffectue)", 9, PURPLE))

    s.append(box(330, 176, 244, 92, WHITE, PURPLE, 1.5))
    s.append(t(452, 200, "CacheInvalidationListener", 10, PURPLE, "700", mono=True))
    s.append(t(452, 220, "@TransactionalEventListener", 9, GRAY, mono=True))
    s.append(t(452, 238, "phase = AFTER_COMMIT", 9, GRAY, mono=True))
    s.append(t(452, 256, "evict(livres, isbn)", 9, ORANGE, mono=True))

    s.append(box(614, 176, 120, 92, WHITE, ORANGE, 1.5))
    s.append(t(674, 200, "Redis", 11, ORANGE, "700"))
    s.append(t(674, 220, "clé absente", 9, GRAY))
    s.append(t(674, 240, "lecture suivante", 9, GRAY))
    s.append(t(674, 258, "recalcul", 10, GREEN, "600"))

    s.append(arrow(P, 308, 222, 330, 222, PURPLE, 2))
    s.append(arrow(P, 574, 222, 614, 222, ORANGE, 2))

    s.append(box(46, 310, 688, 54, WHITE, RED, 1.4, 8, "5 4"))
    s.append(t(390, 331, "Un evict avant commit peut être annulé par un rollback : le cache reste faux.", 10, RED, "700"))
    s.append(t(390, 348, "Après commit, l'événement est certain ; le prochain lecteur recharge la vérité.", 9, GRAY))
    sortie("".join(s), "invalidation")


def verrou():
    P, W, H = "vr", 780, 405
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 27, "Un seul planificateur exécute la tâche", 15, NAVY, "600"))
    s.append(box(24, 58, 190, 92, WHITE, BLUE, 1.6))
    s.append(t(119, 82, "instance A", 12, BLUE, "700"))
    s.append(t(119, 102, "@Scheduled", 9, GRAY, mono=True))
    s.append(t(119, 120, "toutes les secondes", 9, GRAY))
    s.append(t(119, 138, "jeton A-7f3", 9, INK, mono=True))
    s.append(box(24, 180, 190, 92, WHITE, GREEN, 1.6))
    s.append(t(119, 204, "instance B", 12, GREEN, "700"))
    s.append(t(119, 224, "@Scheduled", 9, GRAY, mono=True))
    s.append(t(119, 242, "même tâche", 9, GRAY))
    s.append(t(119, 260, "jeton B-91c", 9, INK, mono=True))

    s.append(box(296, 60, 200, 120, LIGHT, ORANGE, 1.8))
    s.append(t(396, 84, "Redis", 13, ORANGE, "700"))
    s.append(t(396, 104, "SET clé jeton", 9, INK, mono=True))
    s.append(t(396, 121, "NX PX 800", 9, INK, mono=True))
    s.append(t(396, 141, "biblio:verrou:retards", 8, GRAY, mono=True))
    s.append(t(396, 162, "TTL = 800 ms", 9, GRAY))

    s.append(arrow(P, 214, 104, 296, 104, BLUE, 2))
    s.append(arrow(P, 214, 226, 296, 150, GREEN, 2))
    s.append(t(258, 94, "SET NX", 8, BLUE))
    s.append(t(258, 205, "SET NX", 8, GREEN))

    s.append(box(544, 58, 206, 60, WHITE, GREEN, 1.5))
    s.append(t(647, 80, "A : OK", 11, GREEN, "700"))
    s.append(t(647, 99, "exécute et libère", 9, GRAY))
    s.append(box(544, 132, 206, 60, WHITE, RED, 1.5))
    s.append(t(647, 154, "B : refusé", 11, RED, "700"))
    s.append(t(647, 173, "refus++", 9, GRAY))
    s.append(arrow(P, 496, 96, 544, 88, GREEN, 2))
    s.append(arrow(P, 496, 138, 544, 160, RED, 2))

    s.append(box(40, 304, 700, 62, WHITE, PURPLE, 1.5, 8, "5 4"))
    s.append(t(390, 324, "Libération atomique : GET == jeton puis DEL, dans un script Lua.", 10, PURPLE, "700"))
    s.append(t(390, 342, "Le TTL protège du crash ; il doit rester supérieur à la durée normale de la tâche.", 9, GRAY))
    s.append(t(390, 359, "Sans comparaison de jeton, un client lent peut effacer le verrou d'un autre.", 9, RED))
    sortie("".join(s), "verrou")


def batch():
    P, W, H = "ba", 780, 420
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 27, "Un job, une étape, des chunks de dix", 15, NAVY, "600"))
    s.append(box(24, 54, 150, 70, WHITE, BLUE, 1.6))
    s.append(t(99, 78, "POST /batch", 10, BLUE, "700", mono=True))
    s.append(t(99, 97, "/amendes?date=...", 9, GRAY, mono=True))
    s.append(box(210, 54, 150, 70, LIGHT, NAVY, 1.8))
    s.append(t(285, 78, "JobLauncher", 11, NAVY, "700"))
    s.append(t(285, 97, "run.id unique", 9, GRAY))
    s.append(arrow(P, 174, 89, 210, 89, BLUE, 2))

    s.append(box(398, 42, 214, 94, WHITE, NAVY, 1.6))
    s.append(t(505, 63, "amendesJob", 12, NAVY, "700"))
    s.append(box(414, 76, 182, 46, WHITE, GREEN, 1.3))
    s.append(t(505, 94, "amendesStep", 10, GREEN, "700"))
    s.append(t(505, 111, "chunk(10, transactions)", 9, GRAY, mono=True))
    s.append(arrow(P, 360, 89, 398, 89, NAVY, 2))

    s.append(box(24, 174, 172, 68, WHITE, ORANGE, 1.5))
    s.append(t(110, 196, "reader", 10, ORANGE, "700", mono=True))
    s.append(t(110, 214, "JdbcCursorItemReader", 8, GRAY, mono=True))
    s.append(t(110, 231, "emprunts en retard", 9, GRAY))
    s.append(box(238, 174, 172, 68, WHITE, PURPLE, 1.5))
    s.append(t(324, 196, "processor", 10, PURPLE, "700", mono=True))
    s.append(t(324, 214, "AmendeProcessor", 8, GRAY, mono=True))
    s.append(t(324, 231, "null si déjà traitée", 9, RED))
    s.append(box(452, 174, 172, 68, WHITE, GREEN, 1.5))
    s.append(t(538, 196, "writer", 10, GREEN, "700", mono=True))
    s.append(t(538, 214, "amendes::saveAll", 8, GRAY, mono=True))
    s.append(t(538, 231, "transaction du chunk", 9, GRAY))
    s.append(arrow(P, 196, 208, 238, 208, ORANGE, 2))
    s.append(arrow(P, 410, 208, 452, 208, PURPLE, 2))
    s.append(line(505, 136, 505, 158, NAVY, 1.4, "4 3"))
    s.append(line(505, 158, 110, 158, NAVY, 1.4, "4 3"))
    s.append(arrow(P, 110, 158, 110, 174, NAVY, 1.6))

    s.append(box(660, 174, 96, 68, WHITE, RED, 1.5))
    s.append(t(708, 196, "Amende", 10, RED, "700"))
    s.append(t(708, 214, "table", 9, GRAY))
    s.append(t(708, 231, "unique", 8, GRAY))
    s.append(arrow(P, 624, 208, 660, 208, GREEN, 2))

    s.append(box(40, 286, 700, 74, WHITE, NAVY, 1.5, 8, "4 3"))
    s.append(t(390, 308, "JobRepository JDBC", 11, NAVY, "700"))
    s.append(t(390, 328, "BATCH_JOB_INSTANCE · BATCH_JOB_EXECUTION · BATCH_STEP_EXECUTION", 9, GRAY, mono=True))
    s.append(t(390, 347, "lus = 2, écrits = 2 au premier passage ; lus = 2, écrits = 0 à la relance", 9, GREEN))
    s.append(line(505, 136, 505, 286, GRAY, 1.2, "3 3"))
    sortie("".join(s), "batch")


def observation():
    P, W, H = "ob", 780, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 27, "La même application, quatre points de vue", 15, NAVY, "600"))
    s.append(box(292, 58, 196, 86, LIGHT, NAVY, 1.8))
    s.append(t(390, 84, "bibliothèque", 13, NAVY, "700"))
    s.append(t(390, 105, "port 8097", 10, GRAY))
    s.append(t(390, 124, "Spring Boot 4.2", 9, GRAY))

    points = [
        (30, "métier", "/etat", "livres, emprunts, amendes, audit", BLUE),
        (215, "santé", "/actuator/health", "statut global UP", GREEN),
        (400, "métriques", "/actuator/metrics", "cache.gets, cache.puts", ORANGE),
        (585, "campagne", "sorties/*.txt", "23 fichiers, dont celui-ci", PURPLE),
    ]
    for x, titre, route, detail, couleur in points:
        s.append(box(x, 220, 165, 96, WHITE, couleur, 1.6))
        s.append(t(x + 82, 244, titre, 11, couleur, "700"))
        s.append(t(x + 82, 264, route, 8, INK, mono=True))
        s.append(t(x + 82, 283, detail, 8, GRAY))
        s.append(t(x + 82, 301, "vérifié", 9, couleur, "600"))
        s.append(line(390, 144, x + 82, 220, couleur, 1.2, "4 3"))

    s.append(box(40, 336, 700, 30, WHITE, RED, 1.2, 8, "4 3"))
    s.append(t(390, 355, "Exposer /actuator/** sans authentification révèle l'état interne : à réserver à l'atelier.", 9, RED))
    sortie("".join(s), "observation")


if __name__ == "__main__":
    proxy()
    propagation()
    cache()
    invalidation()
    verrou()
    batch()
    observation()
