"""Génère les schémas SVG du tome DDD.

Usage (depuis livres/) : python sources-ddd/figures.py

Les schémas sont dessinés ici, sans dépendance externe : hexagone, carte des agrégats,
règle de dépendance et parcours d'un emprunt.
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


def hexagone():
    P, W, H = "hex", 780, 430
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 30, "Architecture hexagonale : le domaine au centre, les techniques aux bords",
               15, NAVY, "600"))

    s.append(box(268, 74, 244, 292, LIGHT, NAVY, 1.8, 18))
    s.append(t(390, 100, "application", 14, NAVY, "700"))
    s.append(t(390, 119, "cas d'usage, ports", 11, GRAY))
    s.append(box(292, 140, 196, 204, WHITE, NAVY, 1.8, 12))
    s.append(t(390, 166, "domaine", 15, NAVY, "700"))
    s.append(t(390, 187, "agrégats, value objects", 11, GRAY))
    s.append(t(390, 204, "règles, événements", 11, GRAY))
    s.append(t(390, 246, "Livre", 12, INK, mono=True))
    s.append(t(390, 266, "Adherent", 12, INK, mono=True))
    s.append(t(390, 286, "Emprunt", 12, INK, mono=True))
    s.append(t(390, 312, "aucune dépendance technique", 10, GREEN, "600"))

    s.append(box(36, 96, 178, 54, WHITE, BLUE, 1.6))
    s.append(t(125, 118, "HTTP", 13, BLUE, "700"))
    s.append(t(125, 136, "POST /emprunts", 10, GRAY, mono=True))
    s.append(box(36, 178, 178, 54, WHITE, BLUE, 1.6))
    s.append(t(125, 200, "CLI", 13, BLUE, "700"))
    s.append(t(125, 218, "Demo", 10, GRAY, mono=True))
    s.append(t(125, 72, "adaptateurs primaires", 11, BLUE, "700"))
    s.append(arrow(P, 214, 123, 268, 150, BLUE, 2))
    s.append(arrow(P, 214, 205, 268, 210, BLUE, 2))
    s.append(t(241, 142, "entrée", 9, BLUE))

    s.append(box(566, 96, 178, 54, WHITE, ORANGE, 1.6))
    s.append(t(655, 118, "mémoire", 13, ORANGE, "700"))
    s.append(t(655, 136, "dépôts, bus", 10, GRAY))
    s.append(box(566, 178, 178, 54, WHITE, ORANGE, 1.6))
    s.append(t(655, 200, "JDBC / H2", 13, ORANGE, "700"))
    s.append(t(655, 218, "dépôts, transaction", 10, GRAY))
    s.append(t(655, 72, "adaptateurs secondaires", 11, ORANGE, "700"))
    s.append(arrow(P, 512, 150, 566, 123, ORANGE, 2))
    s.append(arrow(P, 512, 210, 566, 205, ORANGE, 2))
    s.append(t(539, 142, "sortie", 9, ORANGE))

    s.append(box(150, 386, 480, 32, WHITE, PURPLE, 1.4, 8, "5 4"))
    s.append(t(390, 407, "configuration / Assemblage : composition root, câble ports et adaptateurs",
               11, PURPLE, "600"))
    s.append(line(300, 366, 300, 386, PURPLE, 1.2, "3 3"))
    s.append(line(480, 366, 480, 386, PURPLE, 1.2, "3 3"))
    sortie("".join(s), "hexagone")


def agregats():
    P, W, H = "agr", 780, 430
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Trois petites racines d'agrégat, reliées par identité", 15, NAVY, "600"))

    s.append(box(34, 58, 226, 158, WHITE, NAVY, 1.8))
    s.append(t(147, 82, "Livre", 14, NAVY, "700"))
    s.append(t(147, 102, "Isbn isbn", 11, INK, mono=True))
    s.append(t(147, 120, "titre, auteur, genre", 11, INK, mono=True))
    s.append(t(147, 138, "int exemplaires", 11, INK, mono=True))
    s.append(t(147, 164, "exemplaires ≥ 1", 10, GREEN, "600"))
    s.append(t(147, 186, "possedeExemplaire(n)", 10, GRAY, mono=True))

    s.append(box(34, 258, 226, 140, WHITE, NAVY, 1.8))
    s.append(t(147, 282, "Adherent", 14, NAVY, "700"))
    s.append(t(147, 302, "AdherentId id", 11, INK, mono=True))
    s.append(t(147, 320, "nom, email", 11, INK, mono=True))
    s.append(t(147, 338, "Formule formule", 11, INK, mono=True))
    s.append(t(147, 364, "email valide, actif", 10, GREEN, "600"))
    s.append(t(147, 386, "desactiver()", 10, GRAY, mono=True))

    s.append(box(456, 58, 290, 240, WHITE, NAVY, 1.8))
    s.append(t(601, 82, "Emprunt", 14, NAVY, "700"))
    s.append(t(601, 102, "EmpruntId id", 11, INK, mono=True))
    s.append(t(601, 120, "Isbn isbn          ← référence", 11, INK, mono=True))
    s.append(t(601, 138, "AdherentId adherent ← référence", 11, INK, mono=True))
    s.append(t(601, 156, "Periode periode", 11, INK, mono=True))
    s.append(t(601, 174, "LocalDate retour", 11, INK, mono=True))
    s.append(t(601, 200, "ouvrir() → EmpruntOuvert", 10, PURPLE, mono=True))
    s.append(t(601, 218, "rendre() → EmpruntRendu", 10, PURPLE, mono=True))
    s.append(t(601, 244, "une seule transaction", 10, GREEN, "600"))
    s.append(t(601, 264, "par agrégat", 10, GREEN, "600"))
    s.append(t(601, 284, "retour ≥ début, pas de double retour", 9, GRAY))

    s.append(arrow(P, 456, 120, 260, 120, GRAY, 1.6, "6 4"))
    s.append(arrow(P, 456, 168, 260, 310, GRAY, 1.6, "6 4"))
    s.append(t(350, 104, "isbn", 9, GRAY, mono=True))
    s.append(t(338, 300, "adherent", 9, GRAY, mono=True))

    s.append(box(286, 330, 214, 64, LIGHT, PURPLE, 1.6))
    s.append(t(393, 352, "services de domaine", 12, PURPLE, "700"))
    s.append(t(393, 370, "PolitiquePret", 10, INK, mono=True))
    s.append(t(393, 386, "AttributionExemplaire", 10, INK, mono=True))
    s.append(arrow(P, 456, 240, 430, 330, PURPLE, 1.6))
    sortie("".join(s), "agregats")


def dependances():
    P, W, H = "dep", 780, 360
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La règle de dépendance : les flèches descendent, jamais l'inverse",
               15, NAVY, "600"))

    s.append(box(40, 52, 300, 58, WHITE, BLUE, 1.8))
    s.append(t(190, 76, "adaptateurs primaires", 13, BLUE, "700"))
    s.append(t(190, 96, "HTTP, CLI", 10, GRAY))
    s.append(box(440, 52, 300, 58, WHITE, ORANGE, 1.8))
    s.append(t(590, 76, "adaptateurs secondaires", 13, ORANGE, "700"))
    s.append(t(590, 96, "mémoire, JDBC/H2", 10, GRAY))

    s.append(box(140, 148, 500, 60, LIGHT, NAVY, 1.8))
    s.append(t(390, 174, "application", 14, NAVY, "700"))
    s.append(t(390, 194, "cas d'usage (ports d'entrée) · ports de sortie · vues", 10, GRAY))

    s.append(box(200, 246, 380, 56, WHITE, NAVY, 1.8))
    s.append(t(390, 270, "domaine", 14, NAVY, "700"))
    s.append(t(390, 290, "agrégats · value objects · services · événements", 10, GRAY))

    s.append(arrow(P, 190, 110, 190, 148, BLUE, 2))
    s.append(arrow(P, 590, 110, 590, 148, ORANGE, 2))
    s.append(arrow(P, 390, 208, 390, 246, NAVY, 2))
    s.append(t(404, 232, "dépend", 9, NAVY))

    s.append(box(600, 246, 150, 56, WHITE, PURPLE, 1.6, 8, "3 3"))
    s.append(t(675, 270, "configuration", 12, PURPLE, "700"))
    s.append(t(675, 290, "Assemblage", 10, GRAY, mono=True))
    s.append(arrow(P, 675, 246, 675, 208, PURPLE, 1.8, "5 4"))
    s.append(t(686, 226, "câble", 9, PURPLE))

    s.append(line(120, 330, 660, 330, GREEN, 1.4))
    s.append(t(390, 348, "vérifié par ArchUnit : aucune flèche du bas vers le haut", 10, GREEN, "600"))
    s.append(box(40, 246, 130, 56, WHITE, RED, 1.4, 8, "3 3"))
    s.append(t(105, 270, "interdit", 11, RED, "700"))
    s.append(t(105, 288, "domaine → technique", 9, RED))
    sortie("".join(s), "dependances")


def parcours():
    P, W, H = "par", 780, 430
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Le parcours d'un emprunt : ports, domaine, transaction, événement",
               15, NAVY, "600"))

    etapes = [
        (40, "1", "POST /emprunts", "adaptateur HTTP", BLUE),
        (40, "2", "EmprunterLivre", "port d'entrée", NAVY),
        (40, "3", "ServiceEmprunts", "cas d'usage", NAVY),
        (40, "4", "UniteDeTravail", "verrou + transaction", ORANGE),
    ]
    y = 56
    for x, n, titre, sous, couleur in etapes:
        s.append(box(x, y, 300, 58, WHITE, couleur, 1.6))
        s.append(t(x + 22, y + 35, n, 14, couleur, "700"))
        s.append(t(x + 62, y + 30, titre, 12, INK, "600", anchor="start", mono=True))
        s.append(t(x + 62, y + 47, sous, 9, GRAY, anchor="start"))
        y += 76

    s.append(box(410, 56, 330, 58, WHITE, NAVY, 1.6))
    s.append(t(432, 78, "5", 14, NAVY, "700"))
    s.append(t(452, 78, "règles du domaine", 12, INK, "600", anchor="start", mono=True))
    s.append(t(452, 95, "actif · disponible · quota · attribution", 9, GRAY, anchor="start"))
    s.append(box(410, 132, 330, 58, WHITE, NAVY, 1.6))
    s.append(t(432, 154, "6", 14, NAVY, "700"))
    s.append(t(452, 154, "Emprunt.ouvrir(...)", 12, INK, "600", anchor="start", mono=True))
    s.append(t(452, 171, "invariants + EmpruntOuvert", 9, GRAY, anchor="start"))
    s.append(box(410, 208, 330, 58, WHITE, ORANGE, 1.6))
    s.append(t(432, 230, "7", 14, ORANGE, "700"))
    s.append(t(452, 230, "dépôts.save", 12, INK, "600", anchor="start", mono=True))
    s.append(t(452, 247, "commit de l'unité de travail", 9, GRAY, anchor="start"))
    s.append(box(410, 284, 330, 58, WHITE, PURPLE, 1.6))
    s.append(t(432, 306, "8", 14, PURPLE, "700"))
    s.append(t(452, 306, "BusEvenements.publier", 12, INK, "600", anchor="start", mono=True))
    s.append(t(452, 323, "après le commit, jamais avant", 9, GRAY, anchor="start"))

    s.append(arrow(P, 340, 85, 410, 85, NAVY, 1.8))
    s.append(arrow(P, 340, 161, 410, 161, NAVY, 1.8))
    s.append(arrow(P, 340, 237, 410, 237, ORANGE, 1.8))
    s.append(arrow(P, 340, 313, 410, 313, PURPLE, 1.8))
    s.append(line(190, 114, 190, 132, NAVY, 1.8))
    s.append(line(190, 190, 190, 208, NAVY, 1.8))
    s.append(line(190, 266, 190, 284, ORANGE, 1.8))

    s.append(box(40, 366, 700, 42, WHITE, RED, 1.6, 8, "4 3"))
    s.append(t(390, 385, "un refus métier lève RegleMetierException : rollback, aucun événement publié",
               11, RED, "600"))
    s.append(t(390, 400, "la réponse 409 ne contient que le code et le message", 9, GRAY))
    sortie("".join(s), "parcours")


hexagone()
agregats()
dependances()
parcours()
