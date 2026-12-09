"""Génère les schémas SVG du tome Bases de données avancées.

Usage (depuis livres/) : python sources-bases/figures.py

Sept schémas : les quatre moteurs, l'anatomie d'un plan, les trois familles
d'index, le partitionnement Oracle, le cache Redis, la recherche
Elasticsearch et la cohérence des copies. Aucune dépendance externe.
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


def banc():
    P, W, H = "ba", 780, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Quatre moteurs, quatre rôles", 15, NAVY, "600"))
    s.append(box(30, 60, 190, 92, WHITE, NAVY, 1.8))
    s.append(t(125, 84, "PostgreSQL 17", 12.5, NAVY, "700"))
    s.append(t(125, 104, "source de vérité", 9.5, INK))
    s.append(t(125, 122, "200 000 livres", 9.5, GRAY))
    s.append(t(125, 140, "plans, index, coûts", 9, GRAY))
    s.append(box(295, 60, 190, 92, WHITE, BLUE, 1.8))
    s.append(t(390, 84, "ServiceCatalogue", 12.5, BLUE, "700"))
    s.append(t(390, 104, "lit la base ou le cache", 9.5, INK))
    s.append(t(390, 122, "invalide, réindexe", 9.5, GRAY))
    s.append(t(390, 140, "resynchronise", 9, GRAY))
    s.append(box(560, 60, 190, 92, WHITE, RED, 1.8))
    s.append(t(655, 84, "Redis 7", 12.5, RED, "700"))
    s.append(t(655, 104, "cache des fiches", 9.5, INK))
    s.append(t(655, 122, "hash, zset, set", 9.5, GRAY))
    s.append(t(655, 140, "TTL 300 s", 9, GRAY))
    s.append(arrow(P, 220, 92, 295, 92, NAVY, 2))
    s.append(t(258, 84, "lit", 8.5, NAVY))
    s.append(arrow(P, 295, 124, 220, 124, NAVY, 2))
    s.append(t(258, 140, "écrit", 8.5, NAVY))
    s.append(arrow(P, 485, 92, 560, 92, RED, 2, "5 3"))
    s.append(t(522, 84, "cache", 8.5, RED))
    s.append(box(30, 210, 190, 92, WHITE, PURPLE, 1.8))
    s.append(t(125, 234, "Oracle XE 21c", 12.5, PURPLE, "700"))
    s.append(t(125, 254, "atelier de partitionnement", 9.5, INK))
    s.append(t(125, 272, "48 000 emprunts", 9.5, GRAY))
    s.append(t(125, 290, "par année, Pstart/Pstop", 9, GRAY))
    s.append(box(560, 210, 190, 92, WHITE, GREEN, 1.8))
    s.append(t(655, 234, "Elasticsearch 8", 12.5, GREEN, "700"))
    s.append(t(655, 254, "index de recherche", 9.5, INK))
    s.append(t(655, 272, "200 000 documents", 9.5, GRAY))
    s.append(t(655, 290, "analyseur français", 9, GRAY))
    s.append(arrow(P, 485, 124, 560, 210, GREEN, 2, "5 3"))
    s.append(t(522, 185, "indexe", 8.5, GREEN))
    s.append(arrow(P, 220, 254, 295, 152, PURPLE, 1.6, "4 4"))
    s.append(t(258, 220, "compare", 8.5, PURPLE))
    s.append(t(W / 2, 342, "PostgreSQL décide ; Redis et Elasticsearch recopient ;", 10.5, NAVY, "600"))
    s.append(t(W / 2, 360, "Oracle reste un laboratoire séparé pour le partitionnement.", 10.5, NAVY, "600"))
    sortie("".join(s), "banc")


def plan():
    P, W, H = "pl", 780, 430
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Lire un plan : le chemin compte plus que le coût", 15, NAVY, "600"))
    s.append(t(195, 62, "Seq Scan", 12, RED, "700"))
    s.append(t(585, 62, "Index Scan", 12, GREEN, "700"))
    s.append(box(30, 78, 330, 300, WHITE, RED, 1.4))
    s.append(box(50, 98, 290, 44, LIGHT, GRAY, 1.2))
    s.append(t(195, 125, "Limit  (rows=20)", 10, INK, mono=True))
    s.append(box(70, 158, 250, 44, LIGHT, GRAY, 1.2))
    s.append(t(195, 185, "Sort  (annee DESC)", 10, INK, mono=True))
    s.append(box(60, 218, 270, 80, WHITE, RED, 1.6))
    s.append(t(195, 242, "Seq Scan on livres", 10.5, RED, "700", mono=True))
    s.append(t(195, 262, "rows=200 000 estimées", 9.5, GRAY))
    s.append(t(195, 280, "toutes les pages lues", 9.5, GRAY))
    s.append(t(195, 330, "shared read élevé", 9.5, RED))
    s.append(t(195, 348, "le tri intervient après", 9.5, GRAY))
    s.append(box(420, 78, 330, 300, WHITE, GREEN, 1.4))
    s.append(box(440, 98, 290, 44, LIGHT, GRAY, 1.2))
    s.append(t(585, 125, "Limit  (rows=20)", 10, INK, mono=True))
    s.append(box(440, 158, 290, 44, LIGHT, GRAY, 1.2))
    s.append(t(585, 185, "Index Scan", 10, INK, mono=True))
    s.append(box(430, 218, 310, 80, WHITE, GREEN, 1.6))
    s.append(t(585, 242, "idx_livres_genre_annee", 10.5, GREEN, "700", mono=True))
    s.append(t(585, 262, "ordre déjà fourni", 9.5, GRAY))
    s.append(t(585, 280, "20 lignes lues + heap", 9.5, GRAY))
    s.append(t(585, 330, "shared hit majoritaire", 9.5, GREEN))
    s.append(t(585, 348, "pas de tri", 9.5, GRAY))
    s.append(t(W / 2, 400, "EXPLAIN (ANALYZE, BUFFERS) ajoute les lignes réelles, le temps et les pages.", 10, NAVY, "600"))
    s.append(t(W / 2, 418, "Un coût estimé bas ne prouve rien : l'ANALYZE, lui, a mesuré.", 9.5, GRAY))
    sortie("".join(s), "plan")


def index():
    P, W, H = "ix", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Trois familles d'index, trois questions différentes", 15, NAVY, "600"))
    cartes = [
        (30, "Composite", "(genre, annee)", "égalité sur genre,\nordre sur annee", BLUE,
         ["Policier 1950", "Policier 1951", "Policier 1952", "Roman 1950"]),
        (280, "Partiel", "WHERE disponible", "n'indexe qu'une\npartie des lignes", ORANGE,
         ["dispo 0001", "dispo 0002", "dispo 0007"]),
        (530, "Couvrant", "INCLUDE (isbn, titre)", "répond sans\nretourner au heap", GREEN,
         ["genre/an 42", "genre/an 87", "genre/an 91"]),
    ]
    for x, titre, sous, detail, couleur, cles in cartes:
        s.append(box(x, 60, 220, 280, WHITE, couleur, 1.6))
        s.append(t(x + 110, 86, titre, 13, couleur, "700"))
        s.append(t(x + 110, 106, sous, 9.5, INK, mono=True))
        for i, ligne in enumerate(detail.split("\n")):
            s.append(t(x + 110, 130 + i * 13, ligne, 8.8, GRAY))
        s.append(box(x + 20, 168, 180, 120, LIGHT, GRAY, 1, 5))
        for i, cle in enumerate(cles):
            s.append(line(x + 20, 190 + i * 24, x + 200, 190 + i * 24, GRAY, 0.8))
            s.append(t(x + 110, 195 + i * 24, cle, 8.6, INK, mono=True))
    s.append(t(W / 2, 368, "Un index est une structure triée : il accélère ce qu'il trie, il coûte à chaque écriture.", 10, NAVY, "600"))
    s.append(t(W / 2, 388, "Le choix se fait sur la requête, pas sur le nom de la colonne.", 9.5, GRAY))
    sortie("".join(s), "index")


def partition():
    P, W, H = "pa", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Oracle : une table, cinq partitions, une seule lue", 15, NAVY, "600"))
    s.append(box(30, 54, 720, 44, LIGHT, GRAY, 1.2))
    s.append(t(390, 81, "emprunts  —  PARTITION BY RANGE (date_emprunt)", 10.5, NAVY, "600", mono=True))
    noms = ["p2023", "p2024", "p2025", "p2026", "pmax"]
    for i, nom in enumerate(noms):
        x = 30 + i * 144
        actif = nom == "p2025"
        s.append(box(x + 4, 112, 136, 64, WHITE if not actif else "#eaf6ee",
                     GREEN if actif else GRAY, 2.2 if actif else 1.2))
        s.append(t(x + 72, 138, nom, 11, GREEN if actif else INK, "700", mono=True))
        s.append(t(x + 72, 158, "< 2023+%d" % (i + 1) if nom != "pmax" else "MAXVALUE", 8.5, GRAY))
    s.append(box(178, 196, 136, 52, "#eaf6ee", GREEN, 2))
    s.append(t(246, 216, "Pstart = 3", 9.5, GREEN, "700", mono=True))
    s.append(t(246, 234, "Pstop = 3", 9.5, GREEN, "700", mono=True))
    s.append(t(246, 278, "WHERE date_emprunt", 9.5, NAVY, "600", mono=True))
    s.append(t(246, 294, "BETWEEN 2025-01-01", 9.5, NAVY, "600", mono=True))
    s.append(t(246, 310, "AND 2025-12-31", 9.5, NAVY, "600", mono=True))
    s.append(t(246, 352, "PARTITION RANGE SINGLE", 9.5, GREEN, "600", mono=True))
    s.append(box(430, 270, 320, 90, WHITE, PURPLE, 1.4))
    s.append(t(590, 294, "index local : un index par partition", 9.5, PURPLE, "700"))
    s.append(t(590, 314, "idx_emprunts_date  (local)", 9, INK, mono=True))
    s.append(t(590, 338, "index global : un seul index", 9.5, PURPLE, "700"))
    s.append(t(590, 356, "idx_emprunts_isbn  (global)", 9, INK, mono=True))
    s.append(t(W / 2, 388, "L'élagage supprime des partitions avant même de lire : le plan le dit en Pstart/Pstop.", 9.5, GRAY))
    sortie("".join(s), "partition")


def cache():
    P, W, H = "ca", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Lecture traversante : la base reste la vérité", 15, NAVY, "600"))
    acteurs = [(85, "client"), (295, "ServiceCatalogue"), (505, "Redis"), (705, "PostgreSQL")]
    for x, nom in acteurs:
        s.append(box(x - 65, 58, 130, 40, LIGHT, NAVY, 1.4))
        s.append(t(x, 83, nom, 10.5, NAVY, "700"))
        s.append(line(x, 98, x, 330, GRAY, 1, "4 4"))
    s.append(arrow(P, 85, 126, 295, 126, BLUE, 1.8))
    s.append(t(190, 118, "fiche(isbn)", 8.8, BLUE, mono=True))
    s.append(arrow(P, 295, 158, 505, 158, RED, 1.8))
    s.append(t(400, 150, "GET livre:json:isbn", 8.8, RED, mono=True))
    s.append(t(505, 186, "hit", 9, GREEN, "700"))
    s.append(arrow(P, 505, 204, 295, 204, GREEN, 1.8))
    s.append(t(400, 196, "json", 8.8, GREEN, mono=True))
    s.append(arrow(P, 295, 232, 705, 232, NAVY, 1.8))
    s.append(t(500, 224, "miss : SELECT ...", 8.8, NAVY, mono=True))
    s.append(arrow(P, 705, 258, 295, 258, NAVY, 1.8))
    s.append(t(500, 250, "Livre", 8.8, NAVY, mono=True))
    s.append(arrow(P, 295, 286, 505, 286, RED, 1.8))
    s.append(t(400, 278, "SETEX 300 s", 8.8, RED, mono=True))
    s.append(arrow(P, 295, 314, 85, 314, BLUE, 1.8))
    s.append(t(190, 306, "json", 8.8, BLUE, mono=True))
    s.append(t(W / 2, 360, "Une écriture passe par l'application : UPDATE, invalidation, réindexation.", 9.8, NAVY, "600"))
    s.append(t(W / 2, 378, "Une modification faite hors de l'application laisse le cache et l'index en retard.", 9.5, GRAY))
    sortie("".join(s), "cache")


def elastic():
    P, W, H = "el", 780, 410
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Indexer, analyser, chercher : trois moments distincts", 15, NAVY, "600"))
    s.append(box(30, 60, 150, 80, WHITE, NAVY, 1.6))
    s.append(t(105, 86, "PostgreSQL", 11, NAVY, "700"))
    s.append(t(105, 106, "200 000 lignes", 9, GRAY))
    s.append(t(105, 124, "lues par lots", 9, GRAY))
    s.append(arrow(P, 180, 100, 280, 100, BLUE, 2))
    s.append(t(230, 92, "_bulk", 8.8, BLUE, mono=True))
    s.append(box(280, 60, 180, 80, WHITE, GREEN, 1.6))
    s.append(t(370, 86, "index livres", 11, GREEN, "700"))
    s.append(t(370, 106, "mapping explicite", 9, GRAY))
    s.append(t(370, 124, "analyseur français", 9, GRAY))
    s.append(t(370, 160, "titre^2, resume", 9, INK, mono=True))
    s.append(arrow(P, 460, 100, 560, 100, ORANGE, 2))
    s.append(t(510, 92, "_analyze", 8.8, ORANGE, mono=True))
    s.append(box(560, 60, 190, 80, WHITE, ORANGE, 1.6))
    s.append(t(655, 82, "Les bibliothèques", 9.5, INK, mono=True))
    s.append(t(655, 100, "françaises ...", 9.5, INK, mono=True))
    s.append(t(655, 122, "bibliothequ · francais", 8.8, GRAY, mono=True))
    s.append(box(30, 190, 340, 150, WHITE, PURPLE, 1.4))
    s.append(t(200, 214, "requête multi_match", 11, PURPLE, "700", mono=True))
    s.append(t(200, 238, "\"bout de la nuit\"", 9.5, INK, mono=True))
    s.append(t(200, 260, "operator = and", 9, GRAY, mono=True))
    s.append(t(200, 282, "highlight titre", 9, GRAY))
    s.append(t(200, 310, "→ 1 document, ISBN 42", 9.5, GREEN, "700"))
    s.append(box(410, 190, 340, 150, WHITE, GREEN, 1.4))
    s.append(t(580, 214, "pagination stable", 11, GREEN, "700"))
    s.append(t(580, 238, "sort : _score desc, isbn asc", 9, INK, mono=True))
    s.append(t(580, 260, "search_after [score, isbn]", 9, INK, mono=True))
    s.append(t(580, 282, "pas d'OFFSET profond", 9, GRAY))
    s.append(t(580, 310, "agrégations : genres, années", 9.5, GREEN, "700"))
    s.append(t(W / 2, 378, "L'analyseur découpe et normalise ; le mapping fige les types ; le score ordonne.", 9.8, NAVY, "600"))
    s.append(t(W / 2, 396, "Le cache de requête n'est pas la source de vérité : l'index se reconstruit.", 9.5, GRAY))
    sortie("".join(s), "elastic")


def coherence():
    P, W, H = "co", 780, 420
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Une source, deux copies, trois gestes de réparation", 15, NAVY, "600"))
    s.append(box(290, 70, 200, 90, WHITE, NAVY, 2))
    s.append(t(390, 96, "PostgreSQL", 12.5, NAVY, "700"))
    s.append(t(390, 118, "source de vérité", 9.5, INK))
    s.append(t(390, 138, "UPDATE, INSERT, DELETE", 8.8, GRAY, mono=True))
    s.append(box(60, 220, 200, 90, WHITE, RED, 1.8))
    s.append(t(160, 246, "Redis", 12.5, RED, "700"))
    s.append(t(160, 268, "copie des fiches", 9.5, INK))
    s.append(t(160, 288, "TTL 300 s", 9, GRAY))
    s.append(box(520, 220, 200, 90, WHITE, GREEN, 1.8))
    s.append(t(620, 246, "Elasticsearch", 12.5, GREEN, "700"))
    s.append(t(620, 268, "copie indexée", 9.5, INK))
    s.append(t(620, 288, "200 000 documents", 9, GRAY))
    s.append(arrow(P, 330, 160, 160, 220, RED, 1.8, "5 3"))
    s.append(t(220, 186, "cache", 8.8, RED))
    s.append(arrow(P, 450, 160, 620, 220, GREEN, 1.8, "5 3"))
    s.append(t(560, 186, "index", 8.8, GREEN))
    s.append(t(160, 330, "invalider", 9.5, RED, "700"))
    s.append(t(390, 330, "réindexer", 9.5, GREEN, "700"))
    s.append(t(620, 330, "resynchroniser", 9.5, NAVY, "700"))
    s.append(t(160, 348, "supprime la fiche", 8.8, GRAY))
    s.append(t(390, 348, "un document", 8.8, GRAY))
    s.append(t(620, 348, "tout, depuis la base", 8.8, GRAY))
    s.append(line(60, 372, 720, 372, GRAY, 1, "6 4"))
    s.append(t(W / 2, 394, "Toute écriture hors application crée une dérive ; la réparation part toujours de PostgreSQL.", 9.6, NAVY, "600"))
    sortie("".join(s), "coherence")


if __name__ == "__main__":
    banc()
    plan()
    index()
    partition()
    cache()
    elastic()
    coherence()
