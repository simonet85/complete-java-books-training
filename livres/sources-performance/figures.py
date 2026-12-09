"""Génère les schémas SVG du tome Performance JVM.

Usage (depuis livres/) : python sources-performance/figures.py

Huit schémas : boucle de mesure, anatomie JMH, mémoire et GC, enregistrement
JFR, profils collapsed, charge Gatling, index de recherche et budget de
performance. Aucune dépendance externe.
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


def boucle():
    P, W, H = "bl", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Mesurer n'est pas deviner : la boucle de performance", 15, NAVY, "600"))
    etapes = [
        (52, 92, "1. Question", "quel symptôme ?\nou quelle hypothèse ?", BLUE),
        (302, 92, "2. Mesure", "une commande,\nun chiffre, une sortie", NAVY),
        (552, 92, "3. Lecture", "bruit, biais,\nintervalle de confiance", PURPLE),
        (552, 252, "4. Décision", "garder, corriger,\nou documenter", GREEN),
        (302, 252, "5. Vérification", "le budget et les tests\ntiennent toujours", ORANGE),
        (52, 252, "6. Trace", "sortie réelle,\nversionnée", RED),
    ]
    for x, y, titre, sous, couleur in etapes:
        s.append(box(x, y, 176, 78, WHITE, couleur, 1.8))
        s.append(t(x + 88, y + 27, titre, 13, couleur, "700"))
        for i, ligne in enumerate(sous.split("\n")):
            s.append(t(x + 88, y + 48 + i * 14, ligne, 9.5, GRAY))
    s.append(arrow(P, 228, 131, 302, 131, NAVY, 2))
    s.append(arrow(P, 478, 131, 552, 131, PURPLE, 2))
    s.append(arrow(P, 640, 170, 640, 252, GREEN, 2))
    s.append(arrow(P, 552, 291, 478, 291, ORANGE, 2))
    s.append(arrow(P, 302, 291, 228, 291, RED, 2))
    s.append(arrow(P, 140, 252, 140, 170, RED, 2))
    s.append(box(248, 190, 284, 40, LIGHT, NAVY, 1.2, 20, "3 4"))
    s.append(t(390, 215, "une seule variable à la fois", 10.5, NAVY, "600"))
    sortie("".join(s), "boucle")


def jmh():
    P, W, H = "jm", 780, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Une mesure JMH : plusieurs forks, du chauffe, puis la moyenne", 15, NAVY, "600"))
    s.append(t(44, 62, "fork 1", 10, GRAY, "700", "start"))
    s.append(box(44, 72, 692, 44, WHITE, GRAY, 1.2))
    s.append(box(44, 72, 170, 44, "#fdf3e6", ORANGE, 1.4))
    s.append(t(129, 99, "warmup 3 × 1 s", 11, ORANGE, "700"))
    s.append(box(214, 72, 522, 44, LIGHT, BLUE, 1.4))
    s.append(t(475, 99, "measurement 5 × 1 s", 11, BLUE, "700"))
    s.append(t(44, 144, "fork 2", 10, GRAY, "700", "start"))
    s.append(box(44, 154, 692, 44, WHITE, GRAY, 1.2))
    s.append(box(44, 154, 170, 44, "#fdf3e6", ORANGE, 1.4))
    s.append(t(129, 181, "warmup", 11, ORANGE, "700"))
    s.append(box(214, 154, 522, 44, LIGHT, BLUE, 1.4))
    s.append(t(475, 181, "measurement", 11, BLUE, "700"))
    s.append(t(44, 226, "fork 3", 10, GRAY, "700", "start"))
    s.append(box(44, 236, 692, 44, WHITE, GRAY, 1.2))
    s.append(box(44, 236, 170, 44, "#fdf3e6", ORANGE, 1.4))
    s.append(t(129, 263, "warmup", 11, ORANGE, "700"))
    s.append(box(214, 236, 522, 44, LIGHT, BLUE, 1.4))
    s.append(t(475, 263, "measurement", 11, BLUE, "700"))
    s.append(t(390, 306, "moyenne des forks, erreur standard, unité explicite", 10.5, NAVY, "600"))
    s.append(box(44, 324, 210, 46, WHITE, PURPLE, 1.4))
    s.append(t(149, 343, "Blackhole.consume()", 9.5, PURPLE, "700", mono=True))
    s.append(t(149, 359, "empêche le JIT d'effacer", 8.5, GRAY))
    s.append(box(284, 324, 210, 46, WHITE, GREEN, 1.4))
    s.append(t(389, 343, "@Setup(Level.Trial)", 9.5, GREEN, "700", mono=True))
    s.append(t(389, 359, "état identique par fork", 8.5, GRAY))
    s.append(box(524, 324, 212, 46, WHITE, RED, 1.4))
    s.append(t(630, 343, "-prof gc", 9.5, RED, "700", mono=True))
    s.append(t(630, 359, "octets par opération", 8.5, GRAY))
    sortie("".join(s), "jmh")


def memoire():
    P, W, H = "me", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Le tas jeune absorbe les blocs ; les pauses se mesurent", 15, NAVY, "600"))
    s.append(box(32, 64, 716, 190, WHITE, NAVY, 1.5))
    s.append(t(52, 88, "tas fixe : -Xms128m -Xmx128m", 10.5, NAVY, "700", "start", True))
    s.append(box(52, 104, 250, 126, "#fdf3e6", ORANGE, 1.5))
    s.append(t(177, 130, "Eden", 14, ORANGE, "700"))
    s.append(t(177, 152, "les nouveaux blocs", 9.5, GRAY))
    s.append(t(177, 170, "256 Kio chacun", 9.5, GRAY))
    s.append(box(316, 104, 110, 126, "#eaf6ee", GREEN, 1.5))
    s.append(t(371, 130, "S0", 13, GREEN, "700"))
    s.append(t(371, 152, "survivants", 9, GRAY))
    s.append(box(436, 104, 110, 126, "#eaf6ee", GREEN, 1.5))
    s.append(t(491, 130, "S1", 13, GREEN, "700"))
    s.append(t(491, 152, "survivants", 9, GRAY))
    s.append(box(560, 104, 168, 126, LIGHT, BLUE, 1.5))
    s.append(t(644, 130, "Old", 14, BLUE, "700"))
    s.append(t(644, 152, "objets âgés", 9.5, GRAY))
    s.append(t(644, 170, "promotion", 9.5, GRAY))
    s.append(arrow(P, 302, 167, 316, 167, ORANGE, 1.8))
    s.append(arrow(P, 426, 167, 436, 167, GREEN, 1.8))
    s.append(arrow(P, 546, 167, 560, 167, BLUE, 1.8))
    s.append(t(390, 286, "8 Gio alloués par passe, 32 000 blocs : le débit compte autant que la pause", 10.5, NAVY, "600"))
    s.append(box(32, 308, 222, 60, WHITE, RED, 1.5))
    s.append(t(143, 330, "humongous", 10.5, RED, "700"))
    s.append(t(143, 348, "un bloc ≥ 50 % d'une région G1", 8.5, GRAY))
    s.append(box(278, 308, 222, 60, WHITE, GREEN, 1.5))
    s.append(t(389, 330, "pause jeune", 10.5, GREEN, "700"))
    s.append(t(389, 348, "Eden vidé, survie recopiée", 8.5, GRAY))
    s.append(box(524, 308, 224, 60, WHITE, BLUE, 1.5))
    s.append(t(636, 330, "débit d'allocation", 10.5, BLUE, "700"))
    s.append(t(636, 348, "octets alloués / durée", 8.5, GRAY))
    sortie("".join(s), "memoire")


def jfr():
    P, W, H = "jf", 780, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "JFR enregistre en continu dans un tampon circulaire", 15, NAVY, "600"))
    s.append(box(28, 62, 222, 200, WHITE, NAVY, 1.6))
    s.append(t(139, 88, "JVM instrumentée", 12, NAVY, "700"))
    for i, (nom, couleur) in enumerate([("ExecutionSample", ORANGE), ("ObjectAllocationSample", GREEN),
                                        ("GarbageCollection", BLUE), ("ThreadPark", PURPLE)]):
        s.append(box(46, 104 + i * 34, 186, 26, WHITE, couleur, 1.2, 5))
        s.append(t(139, 121 + i * 34, nom, 8.8, couleur, "600", "middle", True))
    s.append(arrow(P, 250, 160, 300, 160, GRAY, 2))
    s.append(box(300, 62, 190, 200, LIGHT, BLUE, 1.6))
    s.append(t(395, 88, "tampon circulaire", 12, BLUE, "700"))
    for i in range(7):
        s.append(line(316, 106 + i * 20, 474, 106 + i * 20, "#b9cfe4", 1))
    s.append(t(395, 246, "settings=profile", 8.5, GRAY, "600", "middle", True))
    s.append(arrow(P, 490, 160, 540, 160, BLUE, 2))
    s.append(box(540, 62, 212, 200, WHITE, GREEN, 1.6))
    s.append(t(646, 88, "dumponexit=true", 11, GREEN, "700", "middle", True))
    s.append(t(646, 112, "fichier .jfr", 10, INK, "600"))
    s.append(t(646, 138, "jfr summary", 9.5, GRAY, "600", "middle", True))
    s.append(t(646, 160, "jfr print --json", 9.5, GRAY, "600", "middle", True))
    s.append(t(646, 182, "échantillons, poids,", 9, GRAY))
    s.append(t(646, 198, "piles d'appels", 9, GRAY))
    s.append(t(646, 224, "aucun agent externe", 9, GREEN, "600"))
    s.append(box(28, 286, 724, 72, WHITE, ORANGE, 1.4))
    s.append(t(390, 310, "Ce que l'on lit", 11, ORANGE, "700"))
    s.append(t(390, 330, "méthodes chaudes (CPU)  ·  classes et sites d'allocation  ·  pauses GC  ·  verrous", 9.5, INK))
    s.append(t(390, 348, "Le profil décrit la JVM réelle, pas une reproduction synthétique.", 9, GRAY))
    sortie("".join(s), "jfr")


def profils():
    P, W, H = "pf", 780, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Des piles empilées : lire une feuille, remonter la cause", 15, NAVY, "600"))
    s.append(t(180, 56, "profil CPU (itimer, 1 ms)", 10.5, ORANGE, "700"))
    s.append(box(28, 68, 304, 226, WHITE, GRAY, 1.3))
    barres = [
        (44, 84, 272, "main", GRAY),
        (44, 116, 272, "ChargeCpu.main", GRAY),
        (44, 148, 272, "ChargeCpu.calcul", ORANGE),
        (44, 180, 124, "StrictMath.sin", RED),
        (44, 212, 94, "libmSin", RED),
        (44, 244, 62, "échantillons", PURPLE),
    ]
    for x, y, w, nom, couleur in barres:
        s.append(box(x, y, w, 22, WHITE, couleur, 1.3, 4))
        s.append(t(x + 8, y + 15, nom, 9.2, couleur, "600", "start", True))
    s.append(t(180, 316, "La feuille majoritaire nomme l'instruction chaude ;", 9, GRAY))
    s.append(t(180, 332, "la pile donne son contexte.", 9, GRAY))
    s.append(t(538, 56, "profil allocations (1 Mio)", 10.5, GREEN, "700"))
    s.append(box(386, 68, 304, 226, WHITE, GRAY, 1.3))
    s.append(box(402, 84, 272, 42, WHITE, GREEN, 1.3, 5))
    s.append(t(538, 101, "ChargeMemoire.main", 9.5, GREEN, "600", "middle", True))
    s.append(t(538, 117, "new byte[262144]", 8.7, GRAY, "400", "middle", True))
    s.append(t(538, 152, "856 échantillons", 12, GREEN, "700"))
    s.append(t(538, 174, "100 % byte[]", 12, INK, "600"))
    s.append(t(538, 198, "aucune fuite : débit", 9.5, GRAY))
    s.append(t(538, 216, "d'allocation assumé", 9.5, GRAY))
    s.append(box(386, 248, 304, 40, LIGHT, GREEN, 1.2, 5))
    s.append(t(538, 272, "alloc=1m : un échantillon par Mio", 8.8, GREEN, "600", "middle", True))
    sortie("".join(s), "profils")


def charge():
    P, W, H = "ch", 780, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Modèle ouvert : le débit d'arrivée ne dépend pas du serveur", 15, NAVY, "600"))
    s.append(box(30, 68, 180, 156, WHITE, PURPLE, 1.6))
    s.append(t(120, 92, "Gatling", 13, PURPLE, "700"))
    s.append(t(120, 114, "40 utilisateurs/s", 10, INK, "600"))
    s.append(t(120, 132, "pendant 10 s", 10, INK))
    s.append(t(120, 158, "≈ 400 requêtes", 10, PURPLE, "700"))
    s.append(t(120, 180, "pause 50 ms", 9, GRAY))
    s.append(t(120, 198, "injection ouverte", 9, GRAY))
    for i in range(5):
        s.append(arrow(P, 210, 132 + i * 8, 300, 132 + i * 8, PURPLE, 1.4, "5 4"))
    s.append(box(300, 68, 174, 156, WHITE, NAVY, 1.6))
    s.append(t(387, 92, "bibliothèque", 13, NAVY, "700"))
    s.append(t(387, 114, "127.0.0.1:8098", 8.8, GRAY, "400", "middle", True))
    s.append(t(387, 138, "16 threads", 10, INK))
    s.append(t(387, 160, "mode=lent", 9, ORANGE, "600", "middle", True))
    s.append(t(387, 178, "ou mode=indexe", 9, GREEN, "600", "middle", True))
    s.append(t(387, 202, "HTTP + JSON", 9, GRAY))
    s.append(arrow(P, 474, 146, 548, 146, NAVY, 2))
    s.append(box(548, 68, 204, 156, WHITE, GREEN, 1.6))
    s.append(t(650, 92, "indicateurs", 13, GREEN, "700"))
    for i, (nom, valeur) in enumerate([("moyenne", "17 / 3 ms"), ("p95", "25 / 5 ms"),
                                       ("p99", "49 / 6 ms"), ("max", "73 / 7 ms")]):
        s.append(t(570, 118 + i * 22, nom, 9.5, GRAY, "400", "start"))
        s.append(t(750, 118 + i * 22, valeur, 9.5, INK, "600", "end", True))
    s.append(box(30, 258, 722, 92, WHITE, ORANGE, 1.4))
    s.append(t(391, 282, "deux campagnes identiques, un seul changement : le mode de recherche", 11, ORANGE, "700"))
    s.append(t(391, 304, "Gatling calcule les centiles sur les requêtes réellement terminées ;", 9.5, INK))
    s.append(t(391, 322, "un débit plus élevé ne compense jamais une moyenne qui ment.", 9.5, GRAY))
    sortie("".join(s), "charge")


def index():
    P, W, H = "ix", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Deux façons de trouver « memoire » dans 20 000 titres", 15, NAVY, "600"))
    s.append(box(28, 62, 348, 236, WHITE, ORANGE, 1.6))
    s.append(t(202, 88, "parcours linéaire", 13, ORANGE, "700"))
    s.append(t(202, 108, "chaque titre est normalisé à chaque requête", 9, GRAY))
    y0 = 126
    for i in range(8):
        couleur = GREEN if i == 6 else GRAY
        s.append(box(48, y0 + i * 20, 308, 14, WHITE, couleur, 1))
        s.append(t(56, y0 + 11 + i * 20, f"titre {i * 2500:05d}", 7.5, GRAY, "400", "start", True))
        s.append(t(348, y0 + 11 + i * 20, "non" if i != 6 else "oui", 7.5, couleur, "700", "end"))
    s.append(t(202, 290, "≈ 20 000 comparaisons par recherche", 9.5, ORANGE, "700"))
    s.append(box(404, 62, 348, 236, WHITE, GREEN, 1.6))
    s.append(t(578, 88, "index TreeMap", 13, GREEN, "700"))
    s.append(t(578, 108, "clé = titre normalisé, valeur = groupe", 9, GRAY))
    s.append(box(424, 126, 308, 40, LIGHT, NAVY, 1.4))
    s.append(t(578, 151, "subMap(\"memoire\", \"memoire\\uffff\")", 9, NAVY, "600", "middle", True))
    for i, texte in enumerate(["memoire applique 00000 → 1 livre", "memoire applique 00020 → 1 livre",
                               "…", "memoire applique 09980 → 1 livre"]):
        s.append(t(578, 190 + i * 22, texte, 8.5, INK if i != 2 else GRAY, "400", "middle", True))
    s.append(t(578, 290, "≈ 1 000 entrées visitées, accès logarithmique", 9.5, GREEN, "700"))
    s.append(box(28, 318, 724, 62, WHITE, BLUE, 1.4))
    s.append(t(390, 342, "la même réponse, deux coûts", 11, BLUE, "700"))
    s.append(t(390, 362, "l'index ne change pas le résultat ; il change le nombre d'opérations pour l'obtenir.", 9.5, INK))
    sortie("".join(s), "index")


def budget():
    P, W, H = "bu", 780, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Un budget transforme une campagne en garde-fou", 15, NAVY, "600"))
    portes = [
        (28, 68, "JMH", "index ≥ 50×\nStringBuilder ≥ 20×", BLUE),
        (228, 68, "Gatling", "0 échec\nmoyenne, p95", PURPLE),
        (428, 68, "GC", "pause G1\n< 50 ms", ORANGE),
        (628, 68, "JUnit", "suite verte\net non vide", GREEN),
    ]
    for x, y, titre, sous, couleur in portes:
        s.append(box(x, y, 124, 106, WHITE, couleur, 1.6))
        s.append(t(x + 62, y + 28, titre, 13, couleur, "700"))
        for i, ligne in enumerate(sous.split("\n")):
            s.append(t(x + 62, y + 54 + i * 16, ligne, 8.5, GRAY))
        s.append(line(x + 62, y + 106, x + 62, 214, couleur, 2))
    s.append(line(90, 214, 690, 214, NAVY, 2))
    s.append(arrow(P, 390, 214, 390, 248, NAVY, 2))
    s.append(box(260, 248, 260, 58, LIGHT, NAVY, 1.6))
    s.append(t(390, 272, "verifier_budget.py", 10.5, NAVY, "700", "middle", True))
    s.append(t(390, 291, "lit les mesures, pas les intentions", 8.5, GRAY))
    s.append(arrow(P, 390, 306, 390, 330, GREEN, 2))
    s.append(box(270, 330, 240, 44, "#eaf6ee", GREEN, 1.6))
    s.append(t(390, 357, "code 0 : tout tient", 10.5, GREEN, "700"))
    s.append(arrow(P, 520, 277, 612, 277, RED, 2))
    s.append(box(612, 252, 140, 50, "#fbeae6", RED, 1.6))
    s.append(t(682, 272, "code 1", 11, RED, "700"))
    s.append(t(682, 290, "ligne KO nommée", 8.5, GRAY))
    sortie("".join(s), "budget")


def main():
    boucle()
    jmh()
    memoire()
    jfr()
    profils()
    charge()
    index()
    budget()


if __name__ == "__main__":
    main()
