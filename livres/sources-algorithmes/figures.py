"""Génère les figures SVG du tome Algorithmes.

Usage (depuis livres/) : python sources-algorithmes/figures.py

Les graphiques de comparaisons viennent de code/algorithmes/sorties/ch04/01-tris.txt,
écrit par executer.py. Les schémas sont dessinés ici, sans dépendance externe.
"""
import math
import pathlib
import re

ICI = pathlib.Path(__file__).resolve().parent
SORTIES = ICI.parent / "code" / "algorithmes" / "sorties"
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


def t(x, y, s, size=14, fill=INK, weight="400", anchor="middle", mono=False, style=""):
    fam = MONO if mono else FONT
    return (f'<text x="{x:.1f}" y="{y:.1f}" font-family="{fam}" font-size="{size}" '
            f'fill="{fill}" font-weight="{weight}" text-anchor="{anchor}"{style}>{esc(s)}</text>')


def box(x, y, w, h, fill=WHITE, stroke=NAVY, sw=1.6, rx=6, dash=None):
    d = f' stroke-dasharray="{dash}"' if dash else ""
    return (f'<rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" rx="{rx}" '
            f'fill="{fill}" stroke="{stroke}" stroke-width="{sw}"{d}/>')


def line(x1, y1, x2, y2, color=GRAY, sw=1, dash=None):
    d = f' stroke-dasharray="{dash}"' if dash else ""
    return (f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" '
            f'stroke="{color}" stroke-width="{sw}"{d}/>')


def arrow(prefix, x1, y1, x2, y2, color=NAVY, sw=2, dash=None):
    d = f' stroke-dasharray="{dash}"' if dash else ""
    return (f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" '
            f'stroke="{color}" stroke-width="{sw}"{d} marker-end="url(#{prefix}-{MARQUE[color]})"/>')


def path(prefix, d, color=NAVY, sw=2, dash=None, fill="none"):
    da = f' stroke-dasharray="{dash}"' if dash else ""
    return (f'<path d="{d}" fill="{fill}" stroke="{color}" stroke-width="{sw}"{da} '
            f'marker-end="url(#{prefix}-{MARQUE[color]})"/>')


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


def tableau(x, y, valeurs, cw, ch, stroke=NAVY, fill=WHITE, size=15, color=INK):
    s = []
    for i, v in enumerate(valeurs):
        s.append(box(x + i * cw, y, cw, ch, fill, stroke, 1.5, 0))
        if v != "":
            s.append(t(x + i * cw + cw / 2, y + ch / 2 + 5, str(v), size, color, mono=True))
    return "".join(s)


def figure_croissance():
    P, W, H = "cro", 760, 380
    x0, y0, w, h = 80, 44, 530, 286

    def X(n):
        return x0 + math.log10(n) / 6 * w

    def Y(v):
        return y0 + h - math.log10(max(v, 1.0)) / 12 * h

    s = [entete(W, H, P)]
    s.append(f'<rect x="{x0}" y="{y0}" width="{w}" height="{h}" fill="#fbfcfd" stroke="{GRAY}" stroke-width="1"/>')
    for e, lab in enumerate(["1", "10", "100", "1 000", "10 000", "100 000", "1 000 000"]):
        x = X(10 ** e)
        s.append(line(x, y0, x, y0 + h, "#e3e8ee", 1))
        s.append(t(x, y0 + h + 20, lab, 12.5, GRAY))
    for e, lab in enumerate(["1", "10²", "10⁴", "10⁶", "10⁸", "10¹⁰", "10¹²"]):
        y = Y(10 ** (2 * e))
        s.append(line(x0, y, x0 + w, y, "#e3e8ee", 1))
        s.append(t(x0 - 8, y + 4, lab, 12.5, GRAY, anchor="end"))
    series = [
        ("O(1)", GRAY, lambda n: 1.0),
        ("O(log n)", GREEN, lambda n: max(1.0, math.log2(n))),
        ("O(n)", BLUE, lambda n: n),
        ("O(n log n)", PURPLE, lambda n: max(1.0, n * math.log2(n))),
        ("O(n²)", RED, lambda n: n * n),
    ]
    for nom, couleur, f in series:
        points = " ".join(f"{X(n):.1f},{Y(f(n)):.1f}" for n in (10 ** (i / 20) for i in range(121)))
        s.append(f'<polyline points="{points}" fill="none" stroke="{couleur}" stroke-width="2.4"/>')
        s.append(t(x0 + w + 8, Y(f(10 ** 6)) + 4, nom, 13.5, couleur, weight="600", anchor="start"))
    s.append(t(x0 + w / 2, 372, "n (échelle logarithmique)", 12.5, GRAY))
    s.append(t(24, y0 + h / 2, "opérations", 12.5, GRAY, style=f' transform="rotate(-90 24 {y0 + h / 2})"'))
    sortie("".join(s), "croissance")


def figure_tableau():
    P, W, H = "tab", 760, 205
    x0, y0, cw, ch = 110, 78, 68, 46
    s = [entete(W, H, P), t(x0, 34, "tab[i] = adresse A + 4 × i", 14, NAVY, "600", "start")]
    for i in range(8):
        x = x0 + i * cw
        dans = i == 5
        s.append(box(x, y0, cw, ch, LIGHT if dans else WHITE, BLUE if dans else NAVY, 1.8 if dans else 1.4, 0))
        s.append(t(x + cw / 2, y0 + ch / 2 + 5, str(10 * (i + 1)), 15, BLUE if dans else INK, mono=True))
        s.append(t(x + cw / 2, y0 - 8, f"tab[{i}]", 12, BLUE if dans else GRAY, mono=True))
        s.append(t(x + cw / 2, y0 + ch + 20, "A" if i == 0 else f"A+{4 * i}", 12, BLUE if dans else GRAY, mono=True))
    s.append(t(x0 + 8 * cw + 14, y0 + ch / 2 + 6, "…", 20, GRAY, anchor="start"))
    sortie("".join(s), "tableau-contigu")


def figure_doublement():
    P, W, H = "dbl", 760, 292
    s = [entete(W, H, P), t(60, 30, "capacité 8, taille 8", 13.5, NAVY, "600", "start")]
    cw, ch = 56, 36
    for i in range(8):
        x = 60 + i * cw
        s.append(box(x, 44, cw, ch, WHITE, NAVY, 1.4, 0))
        s.append(t(x + cw / 2, 44 + ch / 2 + 5, str(i + 1), 14, INK, mono=True))
    s.append(arrow(P, 400, 82, 400, 188, NAVY, 2))
    s.append(t(412, 140, "recopie (O(n))", 13, NAVY, anchor="start"))
    s.append(t(60, 178, "capacité 16, taille 8 puis 9", 13.5, NAVY, "600", "start"))
    cw2, y1 = 38, 192
    for i in range(16):
        x = 60 + i * cw2
        if i < 8:
            fill, stroke, val, color = WHITE, NAVY, str(i + 1), INK
        elif i == 8:
            fill, stroke, val, color = "#eaf7ee", GREEN, "9", GREEN
        else:
            fill, stroke, val, color = "#fafbfc", "#c9d1da", "", GRAY
        s.append(box(x, y1, cw2, ch, fill, stroke, 1.3, 0, dash="4 3" if i > 8 else None))
        if val:
            s.append(t(x + cw2 / 2, y1 + ch / 2 + 5, val, 13, color, mono=True))
    nx = 60 + 8 * cw2 + cw2 / 2
    s.append(arrow(P, nx, y1 + ch + 26, nx, y1 + ch + 4, GREEN, 1.7))
    s.append(t(nx, y1 + ch + 46, "nouvelle case", 12, GREEN))
    sortie("".join(s), "tableau-doublement")


def figure_liste():
    P, W, H = "lst", 760, 230
    y, nw, nh = 118, 104, 52
    s = [entete(W, H, P)]
    noeuds = [(80, "romans"), (228, "essais"), (376, "poésie"), (524, "jeunesse")]
    for i, (x, val) in enumerate(noeuds):
        s.append(box(x, y, nw, nh, WHITE, NAVY, 1.6, 6))
        s.append(line(x + 68, y + 3, x + 68, y + nh - 3, GRAY, 1))
        s.append(t(x + 34, y + nh / 2 + 5, val, 12.5, INK))
        s.append(t(x + 86, y + nh / 2 + 5, "→", 16, BLUE))
        if i < len(noeuds) - 1:
            s.append(arrow(P, x + nw, y + nh / 2, x + nw + 44, y + nh / 2, BLUE, 1.8))
    s.append(t(132, 206, "tête", 12.5, ORANGE, "600"))
    s.append(arrow(P, 132, 196, 132, y + nh + 4, ORANGE, 1.5))
    s.append(t(576, 206, "queue", 12.5, ORANGE, "600"))
    s.append(arrow(P, 576, 196, 576, y + nh + 4, ORANGE, 1.5))
    s.append(box(280, 18, 104, 44, "#eaf7ee", GREEN, 1.6, 6))
    s.append(t(332, 45, "bd", 13, GREEN, mono=True))
    s.append(path(P, "M 332,62 C 332,88 200,78 138,114", GREEN, 1.7))
    s.append(t(400, 40, "ajouterEnTête : O(1)", 12.5, GREEN, anchor="start"))
    sortie("".join(s), "liste-chainee")


def figure_pile():
    P, W, H = "pil", 760, 300
    s = [entete(W, H, P)]
    x, cw, ch = 305, 150, 44
    for k, (val, y) in enumerate([("c", 110), ("b", 154), ("a", 198)]):
        haut = k == 0
        s.append(box(x, y, cw, ch, LIGHT if haut else WHITE, BLUE if haut else NAVY, 1.8 if haut else 1.4, 4))
        s.append(t(x + cw / 2, y + ch / 2 + 5, val, 16, INK, mono=True))
    s.append(t(x + cw / 2, 268, "fond", 12.5, GRAY))
    s.append(arrow(P, 350, 72, 350, 106, GREEN, 2))
    s.append(t(350, 60, "empiler", 12.5, GREEN, "600"))
    s.append(arrow(P, 410, 106, 410, 72, RED, 2))
    s.append(t(410, 60, "dépiler", 12.5, RED, "600"))
    s.append(t(486, 132, "sommet", 13, BLUE, "600", "start"))
    s.append(arrow(P, 480, 128, 461, 128, BLUE, 1.8))
    sortie("".join(s), "pile")


def figure_file():
    P, W, H = "fil", 760, 290
    s = [entete(W, H, P)]
    x0, y, cw, ch = 200, 120, 90, 46
    valeurs = ["Sofia", "Paul", "Léa", "Marc"]
    for i, val in enumerate(valeurs):
        x = x0 + i * cw
        neuf = i < 2
        s.append(box(x, y, cw, ch, "#eaf7ee" if neuf else LIGHT, GREEN if neuf else BLUE, 1.6, 0))
        s.append(t(x + cw / 2, y + ch / 2 + 5, val, 13, INK))
        s.append(t(x + cw / 2, y + ch + 20, str(i), 12, GRAY, mono=True))
    s.append(t(x0 + 2.5 * cw, 84, "début = 2", 13, BLUE, "600"))
    s.append(arrow(P, x0 + 2.5 * cw, 90, x0 + 2.5 * cw, y - 4, BLUE, 1.7))
    s.append(t(x0 + 0.5 * cw, 56, "fin = 0 (prochain ajout)", 12.5, GREEN, "600"))
    s.append(arrow(P, x0 + 0.5 * cw, 62, x0 + 0.5 * cw, y - 4, GREEN, 1.7))
    s.append(path(P, f"M {x0 + 4 * cw - 10},{y + ch + 34} C 460,250 290,250 {x0 + 12},{y + ch + 34}", GREEN, 1.7, "5 4"))
    s.append(t(380, 258, "les cases libérées à l'avant sont réutilisées", 12.5, GREEN))
    sortie("".join(s), "file-circulaire")


def figure_dichotomie():
    P, W, H = "dic", 760, 370
    s = [entete(W, H, P)]
    x0, cw, ch = 62, 40, 42
    lignes = [(0, 15, 7, "milieu = 7 : 14 > 7, on garde la moitié droite"),
              (8, 15, 11, "milieu = 11 : 14 > 11, on garde la moitié droite"),
              (12, 15, 13, "milieu = 13 : 14 > 13, on garde la moitié droite"),
              (14, 15, 14, "milieu = 14 : trouvé en 4 comparaisons")]
    for r, (debut, fin, milieu, texte) in enumerate(lignes):
        y = 64 + r * 78
        s.append(t(x0 - 10, y + ch / 2 + 5, str(r + 1), 14, ORANGE, "700", "end"))
        s.append(t(x0, y - 10, texte, 12.5, NAVY, "600", "start"))
        for i in range(16):
            x = x0 + i * cw
            if i == milieu:
                fill, stroke, sw = "#fff4e5", ORANGE, 2.6
            elif debut <= i <= fin:
                fill, stroke, sw = WHITE, BLUE, 1.5
            else:
                fill, stroke, sw = "#eceff3", "#d5dbe2", 1
            s.append(box(x, y, cw, ch, fill, stroke, sw, 0))
            s.append(t(x + cw / 2, y + ch / 2 + 5, str(i), 12.5, GRAY if fill == "#eceff3" else INK, mono=True))
    sortie("".join(s), "dichotomie")


def lire_appels():
    texte = (SORTIES / "ch03" / "01-recursion.txt").read_text(encoding="utf-8")
    naif = re.search(r"Fibonacci\(25\) naïf\s*:.*appels=(\d+)", texte)
    memo = re.search(r"Fibonacci\(25\) mémoïsé\s*:.*appels=(\d+)", texte)
    assert naif and memo, texte
    return int(naif.group(1)), int(memo.group(1))


def figure_fibonacci():
    P, W, H = "fib", 760, 250
    s = [entete(W, H, P)]
    x0, maxw = 180, 480
    appels_naif, appels_memo = lire_appels()
    rapport = round(appels_naif / appels_memo)

    def largeur(v):
        return math.log10(v) / 6 * maxw

    s.append(t(x0 + maxw, 36, f"×{rapport:,}".replace(",", " ") + " d'appels", 14, RED, "700", "end"))
    for e, lab in enumerate(["1", "10", "100", "1k", "10k", "100k", "1M"]):
        x = x0 + e / 6 * maxw
        s.append(line(x, 54, x, 190, "#e3e8ee", 1))
        s.append(t(x, 208, lab, 12, GRAY))
    for nom, v, color, y in [("naïf", appels_naif, RED, 66), ("mémoïsé", appels_memo, GREEN, 126)]:
        w = largeur(v)
        s.append(t(x0 - 12, y + 25, nom, 13.5, color, "600", "end"))
        s.append(box(x0, y, w, 34, "#f7f9fb", color, 1.8, 3))
        s.append(t(x0 + w + 8, y + 23, f"{v:,}".replace(",", " "), 13.5, color, "600", "start"))
    s.append(t(x0 + maxw / 2, 238, "nombre d'appels pour Fibonacci(25)", 12, GRAY))
    sortie("".join(s), "fibonacci-appels")


def lire_tris():
    texte = (SORTIES / "ch04" / "01-tris.txt").read_text(encoding="utf-8")
    lignes = []
    for l in texte.splitlines():
        m = re.match(r"\s*(\d+)\s*\|\s*(\d+)\s*\|\s*(\d+)\s*\|\s*(\d+)\s*\|\s*(\d+)", l)
        if m:
            lignes.append(tuple(int(g) for g in m.groups()))
    m = re.search(r"insertion=(\d+) sélection=(\d+) fusion=(\d+) rapide=(\d+)", texte)
    assert m, "ligne du tableau trié introuvable"
    return lignes, tuple(int(g) for g in m.groups())


def figure_tris():
    P, W, H = "tri", 760, 520
    lignes, trie = lire_tris()
    s = [entete(W, H, P), t(90, 28, "tableaux aléatoires — comparaisons (échelle logarithmique)", 13.5, NAVY, "600", "start")]
    x0, y0, w, h = 90, 48, 500, 230
    xs = [130, 340, 550]

    def Y(v):
        return y0 + h - (math.log10(v) - 3) / 4 * h

    for e, lab in enumerate(["1 000", "10 000", "100 000", "1 000 000", "10 000 000"]):
        y = Y(10 ** (3 + e))
        s.append(line(x0, y, x0 + w, y, "#e3e8ee", 1))
        s.append(t(x0 - 8, y + 4, lab, 11.5, GRAY, anchor="end"))
    for x, n in zip(xs, [1000, 2000, 4000]):
        s.append(t(x, y0 + h + 20, f"n = {n:,}".replace(",", " "), 12, GRAY))
    series = [("insertion", RED, 1), ("sélection", PURPLE, 2), ("fusion", GREEN, 3), ("rapide", BLUE, 4)]
    for nom, couleur, col in series:
        pts = [(x, Y(l[col])) for x, l in zip(xs, lignes)]
        s.append(f'<polyline points="{" ".join(f"{x:.1f},{y:.1f}" for x, y in pts)}" fill="none" stroke="{couleur}" stroke-width="2.4"/>')
        for x, y in pts:
            s.append(f'<circle cx="{x}" cy="{y:.1f}" r="4" fill="{couleur}"/>')
    for i, (nom, couleur, _) in enumerate(series):
        y = 78 + i * 28
        s.append(line(618, y, 644, y, couleur, 2.6))
        s.append(f'<circle cx="631" cy="{y}" r="3.5" fill="{couleur}"/>')
        s.append(t(652, y + 5, nom, 12.5, INK, anchor="start"))
    s.append(line(60, 336, 720, 336, "#c9d1da", 1))
    s.append(t(90, 362, "tableau déjà trié, n = 2 000 (échelle logarithmique)", 13.5, NAVY, "600", "start"))
    xb, maxw = 230, 440
    for i, (nom, v, couleur, y) in enumerate(zip(
            ["insertion", "sélection", "fusion", "rapide"], trie,
            [RED, PURPLE, GREEN, BLUE], [382, 416, 450, 484])):
        lg = math.log10(v) / 7 * maxw
        s.append(t(xb - 12, y + 19, nom, 12.5, INK, anchor="end"))
        s.append(box(xb, y, max(lg, 12), 26, "#f7f9fb", couleur, 1.6, 3))
        s.append(t(xb + max(lg, 12) + 8, y + 18, f"{v:,}".replace(",", " "), 12.5, couleur, "600", "start"))
    sortie("".join(s), "tris-comparaisons")


def figure_fusion():
    P, W, H = "fus", 760, 292
    s = [entete(W, H, P)]
    s.append(t(200, 24, "diviser", 13.5, NAVY, "700"))
    s.append(t(620, 24, "fusionner", 13.5, GREEN, "700"))
    s.append(line(380, 36, 380, 270, GRAY, 1, "4 4"))

    def bloc(cx, y, vals, cw=34, ch=30, stroke=NAVY, fill=WHITE):
        x = cx - len(vals) * cw / 2
        return tableau(x, y, vals, cw, ch, stroke, fill, size=12.5)

    s.append(bloc(200, 44, [5, 2, 8, 1]))
    s.append(bloc(140, 124, [5, 2]))
    s.append(bloc(260, 124, [8, 1]))
    for cx, v in zip((110, 170, 230, 290), (5, 2, 8, 1)):
        s.append(bloc(cx, 204, [v]))
    for x1, y1, x2, y2 in [(200, 74, 140, 120), (200, 74, 260, 120),
                           (140, 154, 110, 200), (140, 154, 170, 200),
                           (260, 154, 230, 200), (260, 154, 290, 200)]:
        s.append(arrow(P, x1, y1, x2, y2, NAVY, 1.6))

    s.append(bloc(620, 44, [1, 2, 5, 8], stroke=GREEN, fill="#eaf7ee"))
    s.append(bloc(560, 124, [2, 5], stroke=GREEN, fill="#eaf7ee"))
    s.append(bloc(680, 124, [1, 8], stroke=GREEN, fill="#eaf7ee"))
    for cx, v in zip((530, 590, 650, 710), (5, 2, 8, 1)):
        s.append(bloc(cx, 204, [v], stroke=GREEN, fill="#eaf7ee"))
    for x1, y1, x2, y2 in [(530, 200, 560, 158), (590, 200, 560, 158),
                           (650, 200, 680, 158), (710, 200, 680, 158),
                           (560, 120, 620, 78), (680, 120, 620, 78)]:
        s.append(arrow(P, x1, y1, x2, y2, GREEN, 1.6))
    sortie("".join(s), "fusion")


def figure_hachage():
    P, W, H = "hac", 760, 336
    s = [entete(W, H, P), t(70, 26, "indice = hachage(clé) mod 8", 13.5, NAVY, "600", "start")]
    chaines = {0: ["L-42", "L-18"], 1: ["L-64"], 3: ["L-07"],
               4: ["L-99", "L-31", "L-05"], 6: ["L-21", "L-08"]}
    for i in range(8):
        y = 44 + i * 34
        actif = i == 4
        s.append(box(70, y, 54, 30, "#fff4e5" if actif else WHITE, ORANGE if actif else NAVY, 1.8 if actif else 1.4, 3))
        s.append(t(97, y + 20, str(i), 13, ORANGE if actif else INK, "600", mono=True))
        cles = chaines.get(i, [])
        if not cles:
            s.append(t(150, y + 20, "∅", 13, GRAY, anchor="start"))
            continue
        s.append(arrow(P, 124, y + 15, 148, y + 15, NAVY, 1.5))
        for k, cle in enumerate(cles):
            x = 150 + k * 84
            surligne = cle == "L-31"
            s.append(box(x, y + 2, 64, 26, "#eaf7ee" if surligne else WHITE, GREEN if surligne else NAVY, 1.6, 3))
            s.append(t(x + 32, y + 20, cle, 11.5, GREEN if surligne else INK, mono=True))
            if k < len(cles) - 1:
                s.append(arrow(P, x + 64, y + 15, x + 82, y + 15, NAVY, 1.5))
    s.append(t(430, 44 + 4 * 34 + 20, "3 maillons pour chercher L-31", 12.5, GREEN, "600", "start"))
    sortie("".join(s), "hachage")


def figure_arbre():
    P, W, H = "arb", 760, 344
    s = [entete(W, H, P)]
    gauche = {4: (200, 52), 2: (120, 136), 6: (280, 136), 1: (80, 220), 3: (160, 220), 5: (240, 220), 7: (320, 220)}
    aretes = [(4, 2), (4, 6), (2, 1), (2, 3), (6, 5), (6, 7)]
    for a, b in aretes:
        s.append(line(*gauche[a], *gauche[b], NAVY, 1.8))
    for v, (x, y) in gauche.items():
        s.append(f'<circle cx="{x}" cy="{y}" r="21" fill="{WHITE}" stroke="{NAVY}" stroke-width="1.8"/>')
        s.append(t(x, y + 5, str(v), 14, INK, "600", mono=True))
    s.append(t(200, 300, "hauteur 3", 13.5, NAVY, "700"))

    droite = {i + 1: (430 + 40 * i, 52 + 38 * i) for i in range(7)}
    for i in range(1, 7):
        s.append(line(*droite[i], *droite[i + 1], RED, 1.8))
    for v, (x, y) in droite.items():
        s.append(f'<circle cx="{x}" cy="{y}" r="19" fill="{WHITE}" stroke="{RED}" stroke-width="1.8"/>')
        s.append(t(x, y + 5, str(v), 13.5, INK, "600", mono=True))
    s.append(t(550, 326, "hauteur 7 : une liste", 13.5, RED, "700"))
    sortie("".join(s), "arbre-degenere")


def figure_tas():
    P, W, H = "tas", 760, 372
    s = [entete(W, H, P)]
    noeuds = {0: (380, 58), 1: (280, 138), 2: (480, 138), 3: (220, 218), 4: (340, 218), 5: (420, 218)}
    valeurs = {0: 1, 1: 3, 2: 2, 3: 7, 4: 5, 5: 9}
    for a, b in [(0, 1), (0, 2), (1, 3), (1, 4), (2, 5)]:
        s.append(line(*noeuds[a], *noeuds[b], NAVY, 1.8))
    for i, (x, y) in noeuds.items():
        s.append(f'<circle cx="{x}" cy="{y}" r="21" fill="{LIGHT if i == 0 else WHITE}" stroke="{BLUE if i == 0 else NAVY}" stroke-width="1.8"/>')
        s.append(t(x, y - 1, str(valeurs[i]), 14, INK, "600", mono=True))
        s.append(t(x, y + 15, str(i), 10, ORANGE, "700"))
    y, x0, cw, ch = 272, 170, 70, 42
    for i, v in enumerate([1, 3, 2, 7, 5, 9]):
        x = x0 + i * cw
        s.append(box(x, y, cw, ch, LIGHT if i == 0 else WHITE, BLUE if i == 0 else NAVY, 1.6, 0))
        s.append(t(x + cw / 2, y + ch / 2 + 5, str(v), 15, INK, mono=True))
        s.append(t(x + cw / 2, y + ch + 18, str(i), 11.5, ORANGE, "700", mono=True))
    s.append(t(380, 358, "enfants de i : 2i + 1 et 2i + 2 — parent : (i − 1) / 2", 12.5, GRAY))
    sortie("".join(s), "tas-tableau")


def figure_graphe():
    P, W, H = "gra", 760, 366
    s = [entete(W, H, P)]
    noeuds = {"catalogue": (110, 92), "livres": (310, 62), "membres": (110, 232),
              "emprunts": (380, 182), "retards": (600, 92), "amendes": (600, 272)}
    demi_l, demi_h = 60, 21

    def arete(a, b):
        (x1, y1), (x2, y2) = noeuds[a], noeuds[b]
        dx, dy = x2 - x1, y2 - y1
        norme = math.hypot(dx, dy)
        ux, uy = dx / norme, dy / norme
        t1 = min(demi_l / abs(ux) if ux else 1e9, demi_h / abs(uy) if uy else 1e9)
        t2 = min(demi_l / abs(ux) if ux else 1e9, demi_h / abs(uy) if uy else 1e9)
        return x1 + ux * t1, y1 + uy * t1, x2 - ux * t2, y2 - uy * t2

    for a, b in [("catalogue", "livres"), ("catalogue", "membres"), ("livres", "emprunts"),
                 ("membres", "emprunts"), ("emprunts", "retards"), ("emprunts", "amendes"),
                 ("retards", "amendes")]:
        s.append(arrow(P, *arete(a, b), NAVY, 1.8))
    s.append(path(P, "M 646,256 C 748,180 520,6 368,36", RED, 1.9, "6 4"))
    s.append(t(630, 28, "cycle ajouté", 12.5, RED, "700"))
    for nom, (x, y) in noeuds.items():
        s.append(box(x - 60, y - 21, 120, 42, WHITE, NAVY, 1.7, 8))
        s.append(t(x, y + 5, nom, 13, INK, "600"))
    sortie("".join(s), "graphe-bibliotheque")


def figure_methode():
    P, W, H = "met", 760, 130
    s = [entete(W, H, P)]
    etapes = ["Clarifier", "Exemplifier", "Brute force", "Améliorer", "Coder", "Tester"]
    for i, e in enumerate(etapes):
        x = 12 + i * 122
        pointe = x + 100
        s.append(f'<polygon points="{x},30 {pointe},30 {pointe + 20},58 {pointe},86 {x},86 {x + 20},58" '
                 f'fill="{LIGHT if i % 2 == 0 else WHITE}" stroke="{NAVY}" stroke-width="1.5"/>')
        s.append(t(x + 58, 54, f"{i + 1}", 11, ORANGE, "700"))
        s.append(t(x + 58, 71, e, 11.5, INK, "600"))
    sortie("".join(s), "methode-entretien")


def figure_kanban():
    P, W, H = "kan", 760, 310
    s = [entete(W, H, P)]
    colonnes = [("À faire", "", 3), ("En cours", "WIP 3", 2), ("En revue", "WIP 2", 1), ("Terminé", "", 2)]
    for i, (titre, wip, cartes) in enumerate(colonnes):
        x = 40 + i * 175
        s.append(box(x, 34, 155, 214, "#fafbfc", "#c9d1da", 1.3, 6))
        s.append(box(x, 34, 155, 34, LIGHT if i < 2 else "#eaf7ee", NAVY if i < 2 else GREEN, 1.3, 6))
        s.append(t(x + 77.5, 56, titre, 13, NAVY if i < 2 else GREEN, "700"))
        if wip:
            s.append(t(x + 77.5, 84, wip, 10.5, ORANGE, "700"))
        for c in range(cartes):
            cy = 96 + c * 40
            fini = i == 3
            s.append(box(x + 12, cy, 131, 30, "#eaf7ee" if fini else WHITE, GREEN if fini else GRAY, 1.2, 4))
            s.append(t(x + 77.5, cy + 20, f"Carte {i + 1}.{c + 1}", 10.5, INK))
    s.append(arrow(P, 215, 278, 682, 278, BLUE, 1.8))
    s.append(t(448, 300, "temps de traversée (cycle time)", 12, BLUE, "600"))
    sortie("".join(s), "kanban")


def figure_carte_structures():
    P, W, H = "car", 760, 402
    s = [entete(W, H, P)]
    s.append(t(24, 34, "Quatre familles, quatre questions", 16, NAVY, "700", "start"))
    s.append(t(24, 54, "Choisir une structure, c'est choisir l'opération que l'on veut rendre rapide.",
               12, GRAY, anchor="start"))
    familles = [
        ("Linéaire", BLUE, [
            ("Tableau", True), ("accès tab[i] : O(1)", False),
            ("Liste", True), ("tête O(1), indice O(n)", False),
            ("Pile", True), ("LIFO", False), ("File", True), ("FIFO", False)]),
        ("Hachage", ORANGE, [
            ("Table de hachage", True), ("clé → seau", False),
            ("moyen O(1 + α)", False), ("pire O(n)", False),
            ("redimensionner", False), ("si α > 0,75", False)]),
        ("Arbre", GREEN, [
            ("BST", True), ("gauche < racine < droite", False),
            ("coût O(hauteur)", False), ("Tas", True), ("min en racine", False),
            ("ajout, extraction", False), ("O(log n)", False)]),
        ("Graphe", PURPLE, [
            ("Listes d'adjacence", True), ("O(V + E) mémoire", False),
            ("BFS : file, niveaux", False), ("DFS : pile, profondeur", False),
            ("Kahn : tri topologique", False)]),
    ]
    for i, (titre, couleur, lignes) in enumerate(familles):
        x = 24 + i * 186
        s.append(box(x, 70, 168, 38, LIGHT, couleur, 1.6, 6))
        s.append(t(x + 84, 94, titre, 14, couleur, "700"))
        s.append(box(x, 116, 168, 238, WHITE, couleur, 1.4, 6))
        for k, (texte, gras) in enumerate(lignes):
            s.append(t(x + 84, 142 + k * 26, texte, 11.5,
                       couleur if gras else INK, "700" if gras else "400"))
    s.append(t(380, 382, "La famille se choisit par l'opération à rendre rapide, pas par habitude.",
               12, GRAY))
    sortie("".join(s), "carte-structures")


def figure_parcours_arbre():
    P, W, H = "par", 760, 344
    s = [entete(W, H, P)]
    noeuds = {4: (170, 62), 2: (92, 148), 6: (248, 148),
              1: (52, 234), 3: (132, 234), 5: (208, 234), 7: (288, 234)}
    for a, b in [(4, 2), (4, 6), (2, 1), (2, 3), (6, 5), (6, 7)]:
        s.append(line(*noeuds[a], *noeuds[b], NAVY, 1.8))
    for v, (x, y) in noeuds.items():
        s.append(f'<circle cx="{x}" cy="{y}" r="19" fill="{LIGHT if v == 4 else WHITE}" '
                 f'stroke="{BLUE if v == 4 else NAVY}" stroke-width="1.8"/>')
        s.append(t(x, y + 5, str(v), 14, INK, "600", mono=True))
    s.append(t(170, 288, "racine 4, feuilles 1, 3, 5, 7", 11.5, GRAY))

    s.append(box(330, 34, 410, 262, "#fbfcfd", "#c9d1da", 1.2, 6))
    s.append(t(348, 60, "Quatre parcours, quatre usages", 13.5, NAVY, "700", "start"))
    parcours = [
        ("préfixe N, G, D", "4 2 1 3 6 5 7", "copier, sérialiser", BLUE),
        ("infixe G, N, D", "1 2 3 4 5 6 7", "trier un BST", GREEN),
        ("postfixe G, D, N", "1 3 2 5 7 6 4", "libérer les enfants", ORANGE),
        ("largeur (file)", "4 2 6 1 3 5 7", "explorer par niveaux", PURPLE),
    ]
    for k, (nom, suite, usage, couleur) in enumerate(parcours):
        y = 92 + k * 48
        s.append(t(348, y, nom, 12, couleur, "700", "start"))
        s.append(t(470, y, suite, 12.5, INK, "600", "start", mono=True))
        s.append(t(594, y, usage, 11, GRAY, anchor="start"))
    s.append(t(348, 282, "Seul l'infixe rend les valeurs d'un BST dans l'ordre croissant.",
               11.5, GRAY, anchor="start"))
    sortie("".join(s), "parcours-arbre")


def figure_graphe_representations():
    P, W, H = "gre", 760, 410
    s = [entete(W, H, P)]
    s.append(t(30, 28, "Mêmes arcs, deux représentations", 15, NAVY, "700", "start"))

    cases = {"catalogue": (50, 62, 100, 32), "livres": (215, 38, 86, 32),
             "membres": (215, 94, 86, 32), "emprunts": (372, 66, 96, 32),
             "retards": (535, 66, 94, 32)}
    centres = {n: (x + w / 2, y + h / 2) for n, (x, y, w, h) in cases.items()}

    def fleche(a, b):
        (x1, y1), (x2, y2) = centres[a], centres[b]
        dx, dy = x2 - x1, y2 - y1
        norme = math.hypot(dx, dy)
        ux, uy = dx / norme, dy / norme
        t1 = min(cases[a][2] / 2 / abs(ux) if ux else 1e9,
                 cases[a][3] / 2 / abs(uy) if uy else 1e9)
        t2 = min(cases[b][2] / 2 / abs(ux) if ux else 1e9,
                 cases[b][3] / 2 / abs(uy) if uy else 1e9)
        return arrow(P, x1 + ux * t1, y1 + uy * t1, x2 - ux * t2, y2 - uy * t2, NAVY, 1.7)

    for a, b in [("catalogue", "livres"), ("catalogue", "membres"),
                 ("livres", "emprunts"), ("membres", "emprunts"),
                 ("emprunts", "retards")]:
        s.append(fleche(a, b))
    for nom, (x, y, w, h) in cases.items():
        s.append(box(x, y, w, h, WHITE, NAVY, 1.6, 6))
        s.append(t(x + w / 2, y + h / 2 + 4, nom, 10.5, INK, "600"))
    s.append(t(30, 148, "sous-graphe de la bibliothèque : 5 sommets, 5 arcs", 11.5, GRAY, anchor="start"))

    s.append(box(30, 170, 330, 210, "#fbfcfd", "#c9d1da", 1.2, 6))
    s.append(t(48, 196, "listes d'adjacence — O(V + E)", 12.5, GREEN, "700", "start"))
    lignes = ["catalogue → livres, membres", "livres → emprunts", "membres → emprunts",
              "emprunts → retards", "retards → ∅"]
    for k, l in enumerate(lignes):
        s.append(t(48, 226 + k * 25, l, 11, INK, anchor="start", mono=True))
    s.append(t(48, 366, "5 entrées + 5 arcs : mémoire linéaire", 11, GRAY, anchor="start"))

    s.append(box(400, 170, 330, 210, "#fbfcfd", "#c9d1da", 1.2, 6))
    s.append(t(418, 196, "matrice d'adjacence — O(V²)", 12.5, RED, "700", "start"))
    noms = ["C", "L", "M", "E", "R"]
    x0, y0, cw, ch = 466, 218, 30, 24
    for j, n in enumerate(noms):
        s.append(t(x0 + j * cw + cw / 2, y0 - 6, n, 10.5, GRAY, "700"))
    matrice = [[0, 1, 1, 0, 0], [0, 0, 0, 1, 0], [0, 0, 0, 1, 0],
               [0, 0, 0, 0, 1], [0, 0, 0, 0, 0]]
    for i, n in enumerate(noms):
        y = y0 + i * ch
        s.append(t(x0 - 10, y + 17, n, 10.5, GRAY, "700", "end"))
        for j, v in enumerate(matrice[i]):
            x = x0 + j * cw
            s.append(box(x, y, cw, ch, "#fff4e5" if v else WHITE, ORANGE if v else "#c9d1da", 1.2, 0))
            s.append(t(x + cw / 2, y + 16, str(v), 10, ORANGE if v else GRAY, "600", mono=True))
    s.append(t(418, 366, "5 sommets : 25 cases, dont 5 à 1", 11, GRAY, anchor="start"))
    sortie("".join(s), "graphe-representations")


def figure_familles_algorithmes():
    P, W, H = "fam", 760, 330
    s = [entete(W, H, P)]
    s.append(t(24, 30, "Reconnaître une famille avant d'écrire du code", 15, NAVY, "700", "start"))
    familles = [
        ("Force brute", RED, ["Essayer toutes", "les possibilités.", "Signal : petite entrée,",
                              "énoncé « toutes ».", "Exemple : comparer", "toutes les paires."]),
        ("Diviser pour régner", BLUE, ["Découper, résoudre,", "recombiner.", "Signal : deux moitiés",
                                       "indépendantes.", "Exemple : fusion,", "dichotomie."]),
        ("Glouton", GREEN, ["Choisir le meilleur", "localement, sans", "revenir en arrière.",
                            "Signal : choix local", "prouvable.", "Exemple : Kahn."]),
        ("Programmation dynamique", PURPLE, ["Mémoriser les", "sous-problèmes.", "Signal : mêmes",
                                             "calculs répétés.", "Exemple : Fibonacci", "mémoïsé."]),
    ]
    for i, (titre, couleur, lignes) in enumerate(familles):
        x = 20 + i * 185
        s.append(box(x, 54, 170, 222, WHITE, couleur, 1.5, 6))
        s.append(box(x, 54, 170, 36, LIGHT, couleur, 1.5, 6))
        s.append(t(x + 85, 77, titre, 11.5, couleur, "700"))
        for k, l in enumerate(lignes):
            s.append(t(x + 85, 116 + k * 25, l, 11, INK))
    s.append(t(380, 306, "Sous-problèmes répétés → mémoïsation ; moitiés indépendantes → division.",
               11.5, GRAY))
    sortie("".join(s), "familles-algorithmes")


def main():
    for f in (figure_croissance, figure_tableau, figure_doublement, figure_liste, figure_pile,
              figure_file, figure_dichotomie, figure_fibonacci, figure_tris, figure_fusion,
              figure_hachage, figure_arbre, figure_tas, figure_graphe, figure_methode, figure_kanban,
              figure_carte_structures, figure_parcours_arbre, figure_graphe_representations,
              figure_familles_algorithmes):
        f()


if __name__ == "__main__":
    main()
