"""Génère les dix schémas SVG du tome Qualité et dette technique.

Usage (depuis livres/) : python sources-qualite/figures.py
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
MARQUE = {NAVY: "a", RED: "r", GREEN: "g", BLUE: "b", ORANGE: "o", PURPLE: "p",
          AMBER: "m", GRAY: "y"}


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


def dette():
    P, W, H = "dt", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La dette technique : un emprunt, des intérêts, un remboursement", 14.5, NAVY, "700"))
    s.append(box(20, 52, 235, 270, WHITE, ORANGE, 1.7))
    s.append(t(137, 76, "1. Le raccourci", 11.5, ORANGE, "700"))
    s.append(t(137, 96, "on emprunte de la vitesse", 8.6, GRAY))
    for i, (code, cout) in enumerate([
            ("copier-coller", "2 blocs à maintenir"),
            ("champ public", "tout le monde écrit"),
            ("catch (Exception e) {}", "l'erreur disparaît"),
            ("13, 21, 0.15", "sens caché"),
            ("switch sans default", "cas oublié")]):
        y = 118 + i * 32
        s.append(t(137, y, code, 8.8, INK, "600", mono=True))
        s.append(t(137, y + 13, cout, 7.4, GRAY))
    s.append(t(137, 300, "gain immédiat, coût différé", 8.4, ORANGE, "600"))
    s.append(box(275, 52, 225, 270, WHITE, RED, 1.7))
    s.append(t(387, 76, "2. Les intérêts", 11.5, RED, "700"))
    s.append(t(387, 96, "chaque changement coûte plus", 8.6, GRAY))
    for i, (titre, detail) in enumerate([
            ("lire", "50 lignes pour une règle"),
            ("modifier", "peur de casser ailleurs"),
            ("tester", "beaucoup de chemins"),
            ("livrer", "revue plus longue"),
            ("diagnostiquer", "l'erreur est avalée")]):
        y = 118 + i * 32
        s.append(t(387, y, titre, 9.2, INK, "600"))
        s.append(t(387, y + 13, detail, 7.6, GRAY))
    s.append(t(387, 300, "367 min de dette mesurée", 8.4, RED, "600"))
    s.append(box(515, 52, 245, 270, WHITE, GREEN, 1.7))
    s.append(t(637, 76, "3. Le remboursement", 11.5, GREEN, "700"))
    s.append(t(637, 96, "par petites étapes, sous tests", 8.6, GRAY))
    for i, (geste, effet) in enumerate([
            ("mesurer", "Checkstyle, PMD, SpotBugs"),
            ("couvrir", "36 tests, 96,3 % de lignes"),
            ("extraire", "Isbn, Categorie, ReglesPret"),
            ("supprimer", "duplication, code mort"),
            ("verrouiller", "porte de qualité")]):
        y = 118 + i * 32
        s.append(t(637, y, geste, 9.2, INK, "600"))
        s.append(t(637, y + 13, effet, 7.6, GRAY))
    s.append(t(637, 300, "dette 367 → 0 min", 8.4, GREEN, "600"))
    s.append(arrow(P, 255, 190, 275, 190, GRAY, 1.6))
    s.append(arrow(P, 500, 190, 515, 190, GRAY, 1.6))
    s.append(t(W / 2, 350, "La dette n'est pas un mal en soi : un raccourci assumé et remboursé est un investissement.", 9.5, NAVY, "600"))
    s.append(t(W / 2, 368, "Ce qui coûte, c'est l'intérêt qu'on laisse courir faute de mesure.", 9.5, NAVY, "600"))
    sortie("".join(s), "dette")


def pipeline():
    P, W, H = "pl", 780, 420
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Quatre outils, quatre points de vue, une seule porte", 14.5, NAVY, "700"))
    s.append(box(20, 55, 160, 270, WHITE, NAVY, 1.7))
    s.append(t(100, 79, "code source", 11, NAVY, "700"))
    s.append(line(40, 92, 160, 92, GRAY, 1))
    for i, nom in enumerate(["avant/", "GestionBibliothequeAvant", "LivreAvant"]):
        s.append(t(100, 116 + i * 22, nom, 8.2, INK, mono=True))
    s.append(t(100, 200, "propre/", 9.2, GREEN, "700", mono=True))
    for i, nom in enumerate(["Isbn", "Livre", "Catalogue", "ReglesPret"]):
        s.append(t(100, 218 + i * 18, nom, 7.8, GRAY, mono=True))
    s.append(t(100, 300, "tests/", 9.2, BLUE, "700", mono=True))
    s.append(box(220, 55, 105, 80, WHITE, ORANGE, 1.5))
    s.append(t(272, 84, "compiler", 9.5, ORANGE, "700"))
    s.append(t(272, 103, "javac 17", 8, GRAY))
    s.append(t(272, 122, ".class", 8, GRAY, mono=True))
    s.append(box(220, 155, 105, 80, WHITE, BLUE, 1.5))
    s.append(t(272, 184, "tester", 9.5, BLUE, "700"))
    s.append(t(272, 203, "JUnit 5", 8, GRAY))
    s.append(t(272, 222, "JaCoCo agent", 8, GRAY))
    s.append(box(220, 255, 105, 70, WHITE, PURPLE, 1.5))
    s.append(t(272, 284, "empaqueter", 9.5, PURPLE, "700"))
    s.append(t(272, 303, "jar", 8, GRAY, mono=True))
    s.append(arrow(P, 180, 120, 220, 120, ORANGE, 1.8))
    s.append(arrow(P, 272, 135, 272, 155, BLUE, 1.8))
    s.append(arrow(P, 272, 235, 272, 255, PURPLE, 1.8))
    for i, (nom, sous, couleur) in enumerate([
            ("Checkstyle", "style du source", GREEN),
            ("PMD + CPD", "règles et copies", AMBER),
            ("SpotBugs", "octets compilés", RED),
            ("JaCoCo", "lignes exercées", BLUE)]):
        y = 55 + i * 70
        s.append(box(365, y, 155, 58, WHITE, couleur, 1.6))
        s.append(t(442, y + 24, nom, 10, couleur, "700"))
        s.append(t(442, y + 42, sous, 7.8, GRAY))
    s.append(t(442, 350, "rapports XML dans target/", 8.4, GRAY, mono=True))
    s.append(arrow(P, 325, 95, 365, 84, GREEN, 1.5))
    s.append(arrow(P, 325, 195, 365, 154, AMBER, 1.5))
    s.append(arrow(P, 325, 195, 365, 224, RED, 1.5))
    s.append(arrow(P, 325, 195, 365, 294, BLUE, 1.5))
    s.append(box(560, 55, 200, 270, WHITE, NAVY, 1.7, dash="6 4"))
    s.append(t(660, 79, "SonarQube 9.9", 11, NAVY, "700"))
    s.append(t(660, 99, "scanner Maven → serveur", 8.2, GRAY))
    s.append(box(578, 115, 164, 55, LIGHT, NAVY, 1.2))
    s.append(t(660, 137, "règles + mesures", 8.8, NAVY, "700"))
    s.append(t(660, 155, "44 défauts (avant)", 7.6, GRAY))
    s.append(box(578, 184, 164, 55, LIGHT, GREEN, 1.2))
    s.append(t(660, 206, "porte de qualité", 8.8, GREEN, "700"))
    s.append(t(660, 224, "OK ou ERROR", 7.6, GRAY, mono=True))
    s.append(t(660, 270, "une décision, pas", 8, GRAY))
    s.append(t(660, 286, "un tableau de bord", 8, GRAY))
    s.append(arrow(P, 520, 190, 560, 190, NAVY, 1.8))
    s.append(box(365, 370, 395, 30, LIGHT, LIGHT, 0, 5))
    s.append(t(562, 389, "mvn verify : les quatre contrôles s'exécutent, la porte tranche.", 8.6, NAVY, "600"))
    sortie("".join(s), "pipeline")


def checkstyle():
    P, W, H = "cs", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Checkstyle : le style se vérifie avant la revue humaine", 14.5, NAVY, "700"))
    s.append(box(20, 52, 195, 285, WHITE, GREEN, 1.7))
    s.append(t(117, 76, "Règles du projet", 11, GREEN, "700"))
    s.append(t(117, 96, "qualite/checkstyle.xml", 7.8, GRAY, mono=True))
    familles = [
        ("format", "LineLength 100, Indentation 4"),
        ("imports", "pas de * ni d'import inutile"),
        ("structures", "accolades, une classe par fichier"),
        ("conventions", "noms, MagicNumber"),
        ("risques", "EqualsHashCode, EmptyBlock"),
        ("exceptions", "pas de catch (Exception)"),
    ]
    for i, (fam, detail) in enumerate(familles):
        y = 118 + i * 34
        s.append(t(32, y, fam, 8.8, INK, "600", anchor="start"))
        s.append(t(32, y + 12, detail, 7.2, GRAY, anchor="start"))
    s.append(box(245, 52, 150, 285, WHITE, NAVY, 1.7))
    s.append(t(320, 76, "Analyse", 11, NAVY, "700"))
    s.append(t(320, 96, "source .java", 8, GRAY))
    for i, etape in enumerate(["parser", "visiter l'arbre", "appliquer 55 règles", "compter"]):
        y = 126 + i * 46
        s.append(box(260, y, 120, 30, LIGHT, NAVY, 1.2))
        s.append(t(320, y + 19, etape, 7.8, NAVY, "600"))
        if i < 3:
            s.append(arrow(P, 320, y + 30, 320, y + 46, NAVY, 1.4))
    s.append(t(320, 325, "0 ou 55 violations", 8.2, GREEN, "700"))
    s.append(box(425, 52, 160, 130, WHITE, BLUE, 1.5))
    s.append(t(505, 74, "Rapport XML", 9.8, BLUE, "700"))
    s.append(t(505, 94, "target/", 7.8, GRAY, mono=True))
    s.append(t(505, 108, "checkstyle-result.xml", 7.4, GRAY, mono=True))
    s.append(t(505, 132, "<error line=\"22\"", 7.2, INK, mono=True))
    s.append(t(505, 146, " rule=\"MagicNumber\"/>", 7.2, INK, mono=True))
    s.append(box(425, 200, 160, 137, WHITE, RED, 1.5))
    s.append(t(505, 222, "checkstyle:check", 9.6, RED, "700"))
    s.append(t(505, 242, "en phase verify", 7.8, GRAY))
    s.append(t(505, 268, "violation", 8.4, INK))
    s.append(t(505, 284, "→ BUILD FAILURE", 8.6, RED, "700"))
    s.append(t(505, 312, "0 violation", 8.4, GREEN, "700"))
    s.append(t(505, 328, "→ BUILD SUCCESS", 8.6, GREEN, "700"))
    s.append(arrow(P, 395, 117, 425, 117, BLUE, 1.6))
    s.append(arrow(P, 505, 182, 505, 200, RED, 1.6))
    s.append(box(610, 52, 150, 285, WHITE, ORANGE, 1.5))
    s.append(t(685, 76, "Avant / après", 10, ORANGE, "700"))
    s.append(t(685, 100, "avant", 7.6, RED, "700"))
    for i, l in enumerate(["if (n != 13) throw", "  new IAE(...);",
                           "public List catalogue;", "catch (Exception e) {}"]):
        s.append(t(622, 118 + i * 15, l, 6.6, INK, mono=True, anchor="start"))
    s.append(t(685, 208, "propre", 7.6, GREEN, "700"))
    for i, l in enumerate(["if (valeur.length()", "    != LONGUEUR) {", "  throw new IAE(...);", "}"],
                          ):
        s.append(t(622, 226 + i * 15, l, 6.6, INK, mono=True, anchor="start"))
    s.append(t(685, 318, "même règle,", 7.4, GRAY))
    s.append(t(685, 331, "autre lisibilité", 7.4, GRAY))
    s.append(t(W / 2, 368, "Checkstyle ne juge pas le fond : il rend le diff lisible et stable, pour que la revue porte sur le sens.", 9.2, NAVY, "600"))
    sortie("".join(s), "checkstyle")


def spotbugs():
    P, W, H = "sb", 780, 410
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "SpotBugs : chercher dans les octets ce que le source cache", 14.5, NAVY, "700"))
    s.append(box(20, 52, 170, 290, WHITE, NAVY, 1.7))
    s.append(t(105, 76, "Compilation", 10.5, NAVY, "700"))
    s.append(t(105, 96, "GestionBibliothequeAvant", 7, GRAY, mono=True))
    s.append(t(105, 110, ".java", 7, GRAY, mono=True))
    s.append(arrow(P, 105, 120, 105, 144, NAVY, 1.8))
    s.append(box(35, 144, 140, 60, LIGHT, BLUE, 1.3))
    s.append(t(105, 166, "javac", 9.2, BLUE, "700"))
    s.append(t(105, 184, ".class (bytecode)", 7.6, GRAY, mono=True))
    s.append(arrow(P, 105, 204, 105, 228, BLUE, 1.8))
    s.append(box(35, 228, 140, 95, LIGHT, RED, 1.3))
    s.append(t(105, 250, "analyse", 9.2, RED, "700"))
    s.append(t(105, 268, "flux de données", 7.6, GRAY))
    s.append(t(105, 282, "pile, exceptions", 7.6, GRAY))
    s.append(t(105, 296, "ressources", 7.6, GRAY))
    s.append(t(105, 314, "sans exécuter", 7.8, RED, "600"))
    s.append(box(215, 52, 250, 290, WHITE, RED, 1.7))
    s.append(t(340, 76, "16 défauts, 7 familles", 10.5, RED, "700"))
    familles = [("BAD_PRACTICE", 4), ("STYLE", 4), ("I18N", 3), ("PERFORMANCE", 2),
                ("CORRECTNESS", 1), ("EXPERIMENTAL", 1), ("MALICIOUS_CODE", 1)]
    for i, (fam, n) in enumerate(familles):
        y = 100 + i * 28
        s.append(t(230, y, fam, 8.2, INK, anchor="start"))
        larg = n * 30
        s.append(box(340, y - 8, larg, 11, RED, RED, 0, 2))
        s.append(t(345 + larg, y, str(n), 7.6, RED, "700", anchor="start"))
    s.append(t(340, 310, "priorités : 3 haute, 9 moyenne, 4 basse", 8.2, NAVY, "600"))
    s.append(box(490, 52, 270, 290, WHITE, GREEN, 1.7))
    s.append(t(625, 76, "Exemples lus dans le rapport", 10.5, GREEN, "700"))
    exemples = [
        ("OS_OPEN_STREAM", "flux jamais fermé"),
        ("NP_NULL_ON_SOME_PATH", "titre null déréférencé"),
        ("DM_DEFAULT_ENCODING", "new String(tampon)"),
        ("HE_EQUALS_USE_HASHCODE", "equals sans hashCode"),
        ("RV_RETURN_VALUE_IGNORED", "File.delete() ignoré"),
        ("SF_SWITCH_NO_DEFAULT", "cas par défaut absent"),
    ]
    for i, (regle, detail) in enumerate(exemples):
        y = 102 + i * 34
        s.append(t(502, y, regle, 7.6, INK, "600", mono=True, anchor="start"))
        s.append(t(502, y + 13, detail, 7.2, GRAY, anchor="start"))
    s.append(t(625, 310, "code 0 après correction", 8.2, GREEN, "600"))
    s.append(arrow(P, 190, 197, 215, 197, RED, 1.6))
    s.append(arrow(P, 465, 197, 490, 197, GREEN, 1.6))
    s.append(box(20, 360, 740, 30, LIGHT, LIGHT, 0, 5))
    s.append(t(390, 379, "SpotBugs applique effort Max et seuil Low : beaucoup de bruit au départ, zéro à la fin.", 8.6, NAVY, "600"))
    sortie("".join(s), "spotbugs")


def duplication():
    P, W, H = "cp", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "PMD et CPD : la règle et la copie", 14.5, NAVY, "700"))
    s.append(box(20, 52, 230, 290, WHITE, RED, 1.7))
    s.append(t(135, 76, "Deux méthodes identiques", 10.5, RED, "700"))
    s.append(box(35, 90, 200, 105, LIGHT, RED, 1.2))
    s.append(t(46, 108, "etiquettes()", 7.6, RED, "700", mono=True, anchor="start"))
    for i, l in enumerate(["for (LivreAvant livre : ...)", "if (livre.annee > 1900) {", "  append(titre.toUpperCase())",
                           "  append(\" / \") ...", "}"]):
        s.append(t(46, 124 + i * 13, l, 6.4, INK, mono=True, anchor="start"))
    s.append(box(35, 205, 200, 105, LIGHT, RED, 1.2))
    s.append(t(46, 223, "etiquettesCompletes()", 7.2, RED, "700", mono=True, anchor="start"))
    for i, l in enumerate(["for (LivreAvant livre : ...)", "if (livre.annee > 1900) {", "  append(titre.toUpperCase())",
                           "  append(\" / \") ...", "}"]):
        s.append(t(46, 239 + i * 13, l, 6.4, INK, mono=True, anchor="start"))
    s.append(t(135, 328, "16 lignes, 84 jetons", 8.2, RED, "600"))
    s.append(box(275, 52, 225, 290, WHITE, AMBER, 1.7))
    s.append(t(387, 76, "Ce que CPD compare", 10.5, AMBER, "700"))
    for i, (titre, detail) in enumerate([
            ("jetons", "pas du texte brut"),
            ("fenêtres", "50 jetons minimum"),
            ("occurrences", "2 blocs ou plus"),
            ("localisation", "fichier:ligne"),
            ("seuil", "3 au rapport, 0 exigé")]):
        y = 104 + i * 36
        s.append(t(290, y, titre, 8.6, INK, "600", anchor="start"))
        s.append(t(290, y + 13, detail, 7.4, GRAY, anchor="start"))
    s.append(box(360, 270, 125, 50, LIGHT, AMBER, 1.2))
    s.append(t(422, 290, "CPD", 10, AMBER, "700", mono=True))
    s.append(t(422, 306, "84 jetons", 7.4, GRAY, mono=True))
    s.append(box(525, 52, 235, 290, WHITE, GREEN, 1.7))
    s.append(t(642, 76, "Une seule boucle", 10.5, GREEN, "700"))
    s.append(box(540, 94, 205, 92, LIGHT, GREEN, 1.2))
    s.append(t(551, 112, "etiquettes(boolean completes)", 6.8, GREEN, "700", mono=True, anchor="start"))
    for i, l in enumerate(["for (LivreAvant livre : ...)", "if (livre.annee > 1900) {",
                           "  append(titre.toUpperCase())", "  append(\" / \") ..."]):
        s.append(t(551, 128 + i * 13, l, 6.4, INK, mono=True, anchor="start"))
    s.append(t(642, 210, "PMD : 9 violations avant", 8.2, INK, "600"))
    for i, (regle, n) in enumerate([("AvoidDuplicateLiterals", 3), ("ShortVariable", 2),
                                    ("CyclomaticComplexity", 1), ("EmptyCatchBlock", 1),
                                    ("NcssCount", 1), ("UnusedLocalVariable", 1)]):
        y = 232 + i * 16
        s.append(t(540, y, regle, 7, GRAY, mono=True, anchor="start"))
        s.append(t(748, y, str(n), 7, GRAY, mono=True, anchor="end"))
    s.append(t(642, 334, "0 violation après", 8.2, GREEN, "600"))
    s.append(arrow(P, 250, 197, 275, 197, RED, 1.6))
    s.append(arrow(P, 500, 197, 525, 197, GREEN, 1.6))
    s.append(t(W / 2, 370, "La duplication n'est pas mesurée en lignes de code, mais en jetons : deux textes différents peuvent cacher le même algorithme.", 9.0, NAVY, "600"))
    sortie("".join(s), "duplication")


def sonar():
    P, W, H = "sn", 780, 410
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "SonarQube : agréger, dater, décider", 14.5, NAVY, "700"))
    s.append(box(20, 52, 155, 300, WHITE, NAVY, 1.6))
    s.append(t(97, 76, "Poste de travail", 9.6, NAVY, "700"))
    s.append(box(34, 94, 127, 50, LIGHT, BLUE, 1.2))
    s.append(t(97, 114, "Maven", 8.8, BLUE, "700", mono=True))
    s.append(t(97, 130, "sonar:sonar", 7.2, GRAY, mono=True))
    s.append(box(34, 158, 127, 50, LIGHT, GREEN, 1.2))
    s.append(t(97, 178, "rapports XML", 8.4, GREEN, "700"))
    s.append(t(97, 194, "target/", 7.2, GRAY, mono=True))
    s.append(box(34, 222, 127, 50, LIGHT, PURPLE, 1.2))
    s.append(t(97, 242, ".sonar/token", 8.4, PURPLE, "700", mono=True))
    s.append(t(97, 258, "hors dépôt", 7.2, GRAY))
    s.append(t(97, 300, "Docker Desktop", 8.2, GRAY, "600"))
    s.append(t(97, 316, "compose.yaml", 7.4, GRAY, mono=True))
    s.append(t(97, 338, "port 9000", 7.4, GRAY, mono=True))
    s.append(box(215, 52, 300, 300, WHITE, NAVY, 1.8, dash="6 4"))
    s.append(t(365, 76, "conteneur biblio-sonar", 10.5, NAVY, "700"))
    s.append(t(365, 94, "sonarqube:lts-community · 9.9.8", 7.6, GRAY, mono=True))
    s.append(box(232, 106, 80, 54, LIGHT, BLUE, 1.2))
    s.append(t(272, 128, "web", 8.4, BLUE, "700"))
    s.append(t(272, 145, ":9000", 7.2, GRAY, mono=True))
    s.append(box(322, 106, 80, 54, LIGHT, PURPLE, 1.2))
    s.append(t(362, 128, "compute", 8.4, PURPLE, "700"))
    s.append(t(362, 145, "engine", 7.2, GRAY))
    s.append(box(412, 106, 88, 54, LIGHT, AMBER, 1.2))
    s.append(t(456, 128, "Elastic", 8.4, AMBER, "700"))
    s.append(t(456, 145, "recherche", 7.2, GRAY))
    s.append(box(232, 176, 268, 70, LIGHT, NAVY, 1.2))
    s.append(t(366, 198, "règles Java + analyse des rapports", 8.4, NAVY, "700"))
    s.append(t(366, 216, "Checkstyle · PMD · SpotBugs · JaCoCo", 7.2, GRAY))
    s.append(t(366, 232, "44 défauts · dette 367 min", 7.2, RED, "600"))
    s.append(box(232, 262, 268, 70, LIGHT, GREEN, 1.2))
    s.append(t(366, 284, "Quality Gate « Bibliotheque atelier »", 8.6, GREEN, "700"))
    s.append(t(366, 302, "5 conditions, un statut par analyse", 7.2, GRAY))
    s.append(t(366, 318, "ERROR puis OK", 7.8, GREEN, "600", mono=True))
    s.append(box(545, 52, 215, 300, WHITE, GREEN, 1.6))
    s.append(t(652, 76, "API REST", 10.5, GREEN, "700"))
    for i, (appel, role) in enumerate([
            ("system/status", "attendre UP"),
            ("user_tokens", "créer le jeton"),
            ("ce/activity", "suivre l'analyse"),
            ("qualitygates", "assurer la porte"),
            ("project_status", "lire le verdict"),
            ("measures", "lire les chiffres"),
            ("issues/search", "lister les défauts")]):
        y = 102 + i * 32
        s.append(t(560, y, appel, 7.4, INK, mono=True, anchor="start"))
        s.append(t(560, y + 12, role, 7, GRAY, anchor="start"))
    s.append(t(652, 340, "scriptée, donc rejouable", 7.6, GREEN, "600"))
    s.append(arrow(P, 175, 119, 215, 119, BLUE, 1.6))
    s.append(arrow(P, 515, 180, 545, 180, GREEN, 1.6))
    s.append(box(20, 370, 740, 30, LIGHT, LIGHT, 0, 5))
    s.append(t(390, 389, "Le serveur garde l'historique ; le jeton et les volumes restent hors du dépôt.", 8.6, NAVY, "600"))
    sortie("".join(s), "sonar")


def couverture():
    P, W, H = "jc", 780, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "JaCoCo : ce que les tests exécutent vraiment", 14.5, NAVY, "700"))
    s.append(t(60, 62, "lignes couvertes par version", 9.4, NAVY, "700", anchor="start"))
    s.append(t(40, 100, "avant", 8.6, INK, "600", mono=True, anchor="start"))
    s.append(box(95, 88, 500, 18, WHITE, GRAY, 1))
    s.append(box(95, 88, 500 * 0.661, 18, RED, RED, 0, 2))
    s.append(t(610, 102, "76/115 · 66,1 %", 8.2, RED, "700", mono=True, anchor="start"))
    s.append(t(40, 140, "propre", 8.6, INK, "600", mono=True, anchor="start"))
    s.append(box(95, 128, 500, 18, WHITE, GRAY, 1))
    s.append(box(95, 128, 500 * 0.959, 18, GREEN, GREEN, 0, 2))
    s.append(t(610, 142, "105/109 · 96,3 %", 8.2, GREEN, "700", mono=True, anchor="start"))
    s.append(line(95 + 500 * 0.80, 78, 95 + 500 * 0.80, 160, NAVY, 1.6, dash="5 4"))
    s.append(t(95 + 500 * 0.80, 72, "seuil 80 %", 7.6, NAVY, "700"))
    s.append(t(60, 190, "branches couvertes", 9.4, NAVY, "700", anchor="start"))
    s.append(t(40, 222, "avant", 8.6, INK, "600", mono=True, anchor="start"))
    s.append(box(95, 210, 500, 16, WHITE, GRAY, 1))
    s.append(box(95, 210, 500 * 0.521, 16, RED, RED, 0, 2))
    s.append(t(610, 223, "49/94 · 52,1 %", 8.2, RED, "700", mono=True, anchor="start"))
    s.append(t(40, 256, "propre", 8.6, INK, "600", mono=True, anchor="start"))
    s.append(box(95, 244, 500, 16, WHITE, GRAY, 1))
    s.append(box(95, 244, 500 * 0.905, 16, GREEN, GREEN, 0, 2))
    s.append(t(610, 257, "42/46 · 91,3 %", 8.2, GREEN, "700", mono=True, anchor="start"))
    s.append(box(20, 280, 360, 55, WHITE, RED, 1.3))
    s.append(t(200, 301, "Lignes non couvertes de la version propre", 8.4, RED, "700"))
    s.append(t(200, 318, "Configuration 4/10 · le chemin d'environnement absent", 7.4, GRAY))
    s.append(box(400, 280, 360, 55, WHITE, GREEN, 1.3))
    s.append(t(580, 301, "Le seuil de verify", 8.4, GREEN, "700"))
    s.append(t(580, 318, "BUNDLE · LINE · COVEREDRATIO ≥ 0,80", 7.4, GRAY, mono=True))
    s.append(t(W / 2, 362, "Une couverture élevée ne prouve pas la justesse ; une couverture basse prouve qu'on n'a pas regardé.", 9.4, NAVY, "600"))
    sortie("".join(s), "couverture")


def refactor():
    P, W, H = "rf", 780, 430
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Extraire des responsabilités, pas des fichiers", 14.5, NAVY, "700"))
    s.append(box(20, 55, 220, 320, WHITE, RED, 1.7))
    s.append(t(130, 79, "Avant : une classe", 11, RED, "700"))
    s.append(t(130, 99, "GestionBibliothequeAvant", 7.4, GRAY, mono=True))
    s.append(box(35, 112, 190, 245, LIGHT, RED, 1.2))
    for i, (nom, n) in enumerate([
            ("catalogue statique public", "état partagé"),
            ("ajouter", "valide, compte, affiche"),
            ("dureePret", "switch sans default"),
            ("amende", "0,15 et plafond 15"),
            ("emprunter", "parcours linéaire"),
            ("etiquettes × 2", "16 lignes copiées"),
            ("lire / effacer", "flux ouvert"),
            ("avaler / formater", "catch vide, bug")]):
        y = 134 + i * 27
        s.append(t(45, y, nom, 7.6, INK, "600", mono=True, anchor="start"))
        s.append(t(215, y, n, 6.8, GRAY, anchor="end"))
    s.append(t(130, 350, "195 lignes, 41 de complexité", 7.6, RED, "600"))
    s.append(box(270, 55, 235, 320, WHITE, NAVY, 1.7))
    s.append(t(387, 79, "Après : des rôles", 11, NAVY, "700"))
    roles = [
        ("Isbn", "record validé, 13 chiffres", BLUE),
        ("Livre", "record immuable", BLUE),
        ("Categorie", "durée par catégorie", PURPLE),
        ("ReglesPret", "durées, tarif, plafond", PURPLE),
        ("Catalogue", "liste encapsulée", GREEN),
        ("Emprunt", "échéance, retard", GREEN),
        ("RapportTexte", "texte sans console", GREEN),
        ("GestionBibliotheque", "façade, rien de plus", NAVY),
    ]
    for i, (nom, role, couleur) in enumerate(roles):
        y = 100 + i * 32
        s.append(box(285, y, 205, 25, LIGHT, couleur, 1))
        s.append(t(295, y + 17, nom, 7.8, couleur, "700", mono=True, anchor="start"))
        s.append(t(480, y + 17, role, 6.8, GRAY, anchor="end"))
    s.append(t(387, 350, "9 fichiers, chacun nommé", 7.6, NAVY, "600"))
    s.append(box(535, 55, 225, 320, WHITE, GREEN, 1.7))
    s.append(t(647, 79, "Ce qui protège", 11, GREEN, "700"))
    for i, (titre, detail) in enumerate([
            ("IsbnTest", "6 tests, cas limites"),
            ("LivreTest", "5 tests, bornes"),
            ("CatalogueTest", "4 tests, doublon"),
            ("ReglesPretTest", "7 tests, montants"),
            ("GestionBibliothequeTest", "3 tests, façade"),
            ("EquivalenceTest", "mêmes résultats"),
            ("ConfigurationTest", "secret hors code")]):
        y = 104 + i * 33
        s.append(t(548, y, titre, 7.8, INK, "600", mono=True, anchor="start"))
        s.append(t(548, y + 13, detail, 7, GRAY, anchor="start"))
    s.append(t(647, 348, "36 tests verts à chaque étape", 7.6, GREEN, "600"))
    s.append(arrow(P, 240, 215, 270, 215, NAVY, 2))
    s.append(arrow(P, 505, 215, 535, 215, GREEN, 1.6))
    s.append(box(20, 390, 740, 28, LIGHT, LIGHT, 0, 5))
    s.append(t(390, 408, "On déplace une règle, on relance les tests, puis on supprime l'ancienne copie.", 8.6, NAVY, "600"))
    sortie("".join(s), "refactor")


def revue():
    P, W, H = "rv", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La revue : mécanique d'abord, humaine ensuite", 14.5, NAVY, "700"))
    s.append(box(20, 52, 350, 290, WHITE, BLUE, 1.7))
    s.append(t(195, 76, "revue.py : les motifs interdits", 10.5, BLUE, "700"))
    motifs = [
        ("System.out / err", "sortie console dans le métier"),
        ("catch (Exception", "exception trop large"),
        ("TODO / FIXME", "travail en suspens"),
        ("printStackTrace()", "trace brute"),
        ("new String(", "encodage par défaut"),
        (".delete();", "résultat ignoré"),
    ]
    for i, (motif, sens) in enumerate(motifs):
        y = 104 + i * 34
        s.append(t(34, y, motif, 7.8, INK, "600", mono=True, anchor="start"))
        s.append(t(34, y + 13, sens, 7, GRAY, anchor="start"))
        nombre = {0: "12", 1: "1", 4: "1", 5: "1"}.get(i, "0")
        s.append(t(352, y, nombre, 8, RED if nombre != "0" else GRAY, "700", anchor="end"))
    s.append(t(195, 328, "avant : 15 alertes · propre : 0", 8.2, BLUE, "600"))
    s.append(box(390, 52, 170, 290, WHITE, AMBER, 1.7))
    s.append(t(475, 76, "Checklist humaine", 10.2, AMBER, "700"))
    for i, item in enumerate([
            ("nom", "le nom dit le sens"),
            ("contrat", "que promet la méthode ?"),
            ("erreurs", "exception ouOptional ?"),
            ("état", "qui peut modifier quoi ?"),
            ("tests", "le cas limite est-il écrit ?"),
            ("diff", "le changement est-il minimal ?")]):
        y = 104 + i * 36
        s.append(box(404, y - 12, 12, 12, WHITE, AMBER, 1.2))
        s.append(t(424, y, item[0], 8.2, INK, "700", anchor="start"))
        s.append(t(424, y + 13, item[1], 7, GRAY, anchor="start"))
    s.append(t(475, 328, "on lit le diff, pas le fichier entier", 7.4, GRAY))
    s.append(box(580, 52, 180, 290, WHITE, GREEN, 1.7))
    s.append(t(670, 76, "Verdict", 10.5, GREEN, "700"))
    s.append(box(592, 94, 156, 52, LIGHT, GREEN, 1.2))
    s.append(t(670, 114, "mécanique", 8, GREEN, "700"))
    s.append(t(670, 130, "0 alerte", 7.6, GRAY))
    s.append(box(592, 156, 156, 52, LIGHT, GREEN, 1.2))
    s.append(t(670, 176, "outils", 8, GREEN, "700"))
    s.append(t(670, 192, "0 violation", 7.6, GRAY))
    s.append(box(592, 218, 156, 52, LIGHT, GREEN, 1.2))
    s.append(t(670, 238, "tests", 8, GREEN, "700"))
    s.append(t(670, 254, "36 verts", 7.6, GRAY))
    s.append(t(670, 296, "la revue peut", 8, GRAY))
    s.append(t(670, 312, "recommencer à lire", 8, GRAY))
    s.append(arrow(P, 370, 197, 390, 197, AMBER, 1.6))
    s.append(arrow(P, 560, 197, 580, 197, GREEN, 1.6))
    s.append(t(W / 2, 370, "Un outil ne juge pas l'intention ; il libère du temps pour la juger.", 9.4, NAVY, "600"))
    sortie("".join(s), "revue")


def porte():
    P, W, H = "pg", 780, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La porte de qualité : cinq conditions, deux verdicts", 14.5, NAVY, "700"))
    s.append(box(20, 55, 300, 270, WHITE, NAVY, 1.7))
    s.append(t(170, 79, "Bibliotheque atelier", 10.6, NAVY, "700"))
    s.append(t(170, 97, "jeu de conditions du projet", 7.6, GRAY))
    conditions = [
        ("bugs", "GT", "0", "aucun défaut de fiabilité"),
        ("vulnerabilities", "GT", "0", "aucune faille"),
        ("coverage", "LT", "70", "couverture ≥ 70 %"),
        ("duplicated_lines_density", "GT", "3", "≤ 3 % de duplication"),
        ("code_smells", "GT", "10", "≤ 10 odeurs"),
    ]
    for i, (metrique, op, seuil, sens) in enumerate(conditions):
        y = 112 + i * 32
        s.append(t(34, y, metrique, 7.2, INK, "600", mono=True, anchor="start"))
        s.append(t(232, y, f"{op} {seuil}", 7.2, INK, mono=True, anchor="end"))
        s.append(t(34, y + 11, sens, 6.8, GRAY, anchor="start"))
    s.append(box(345, 55, 190, 270, WHITE, RED, 1.7))
    s.append(t(440, 79, "Version avant", 10.5, RED, "700"))
    avant = [("bugs", "5"), ("vulnérabilités", "0"), ("couverture", "74,7 %"),
             ("duplication", "3,4 %"), ("code smells", "37")]
    for i, (nom, valeur) in enumerate(avant):
        y = 112 + i * 34
        s.append(t(360, y, nom, 7.8, INK, anchor="start"))
        s.append(t(520, y, valeur, 8, RED, "700", mono=True, anchor="end"))
    s.append(box(360, 282, 160, 28, LIGHT, RED, 1.2))
    s.append(t(440, 301, "ERROR", 10, RED, "700", mono=True))
    s.append(box(560, 55, 200, 270, WHITE, GREEN, 1.7))
    s.append(t(660, 79, "Version propre", 10.5, GREEN, "700"))
    apres = [("bugs", "0"), ("vulnérabilités", "0"), ("couverture", "94,8 %"),
             ("duplication", "0,0 %"), ("code smells", "0")]
    for i, (nom, valeur) in enumerate(apres):
        y = 112 + i * 34
        s.append(t(575, y, nom, 7.8, INK, anchor="start"))
        s.append(t(735, y, valeur, 8, GREEN, "700", mono=True, anchor="end"))
    s.append(box(575, 282, 170, 28, LIGHT, GREEN, 1.2))
    s.append(t(660, 301, "OK", 10, GREEN, "700", mono=True))
    s.append(arrow(P, 320, 185, 345, 185, RED, 1.8))
    s.append(arrow(P, 535, 185, 560, 185, GREEN, 1.8))
    s.append(t(W / 2, 355, "Une porte ne mesure pas la beauté du code ; elle refuse une régression sous des seuils choisis.", 9.4, NAVY, "600"))
    sortie("".join(s), "porte")


def banc():
    P, W, H = "bc", 780, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Le banc : un projet, deux versions, un seul juge", 14.5, NAVY, "700"))
    s.append(box(20, 55, 180, 240, WHITE, NAVY, 1.7))
    s.append(t(110, 79, "bibliotheque-qualite", 8.8, NAVY, "700", mono=True))
    s.append(t(110, 98, "Java 17 · Maven 3.9", 7.4, GRAY))
    for i, (nom, role) in enumerate([("avant/", "2 classes historiques"),
                                     ("propre/", "9 classes refactorisées"),
                                     ("tests/", "8 classes, 36 tests"),
                                     ("qualite/", "règles et scripts")]):
        y = 122 + i * 38
        s.append(t(32, y, nom, 8, INK, "600", mono=True, anchor="start"))
        s.append(t(32, y + 12, role, 6.9, GRAY, anchor="start"))
    s.append(t(110, 278, "même métier, deux états", 7.6, NAVY, "600"))
    s.append(box(225, 55, 250, 240, WHITE, ORANGE, 1.7))
    s.append(t(350, 79, "La campagne", 10.5, ORANGE, "700"))
    for i, (nom, detail) in enumerate([
            ("executer.py", "30 scripts, ordre strict"),
            ("chapitres/chNN", "3 scripts par chapitre"),
            ("sorties/chNN", "une sortie par script"),
            ("arrêt sur code ≠ 0", "aucune sortie inventée")]):
        y = 104 + i * 42
        s.append(t(240, y, nom, 8.2, INK, "600", mono=True, anchor="start"))
        s.append(t(240, y + 14, detail, 7.2, GRAY, anchor="start"))
    s.append(box(500, 55, 260, 240, WHITE, GREEN, 1.7))
    s.append(t(630, 79, "Les sorties", 10.5, GREEN, "700"))
    s.append(box(515, 94, 230, 55, LIGHT, BLUE, 1.2))
    s.append(t(630, 116, "09:12  ch03  01-avant.sh", 7.2, INK, mono=True))
    s.append(t(630, 134, "code 0   21,2 s", 7.2, GRAY, mono=True))
    s.append(box(515, 158, 230, 55, LIGHT, GREEN, 1.2))
    s.append(t(630, 180, "09:12  ch03  03-propre.sh", 7.2, INK, mono=True))
    s.append(t(630, 198, "code 0   18,7 s", 7.2, GRAY, mono=True))
    s.append(t(630, 238, "checkstyle 0 · spotbugs 0", 7.6, GREEN, "600"))
    s.append(t(630, 254, "pmd 0 · cpd 0 · jacoco 96,3 %", 7.6, GREEN, "600"))
    s.append(t(630, 278, "le texte cite ces fichiers", 7.4, GRAY))
    s.append(t(W / 2, 330, "Le livre ne raconte pas une campagne idéale : il rejoue celle qui a produit ses chiffres.", 9.4, NAVY, "600"))
    sortie("".join(s), "banc")


if __name__ == "__main__":
    for fonction in (dette, pipeline, banc, checkstyle, spotbugs, duplication, sonar,
                     couverture, refactor, revue, porte):
        fonction()
