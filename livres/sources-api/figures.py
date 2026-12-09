"""Génère les schémas SVG du tome Conception d'API.

Usage (depuis livres/) : python sources-api/figures.py

Sept schémas : les quatre styles d'API, le versionnement, HATEOAS, GraphQL,
gRPC, la comparaison de contrats et la porte de contrat. Aucune dépendance
externe.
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


def couches():
    P, W, H = "co", 780, 420
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Un même catalogue, quatre façons de le servir", 15, NAVY, "600"))
    s.append(box(40, 58, 130, 60, LIGHT, NAVY, 1.8))
    s.append(t(105, 82, "client", 13, NAVY, "700"))
    s.append(t(105, 100, "navigateur, mobile,", 9.5, GRAY))
    s.append(box(40, 132, 130, 44, WHITE, GRAY, 1.2))
    s.append(t(105, 159, "autre service", 11, GRAY, "600"))
    s.append(arrow(P, 170, 88, 240, 88, BLUE, 2))
    s.append(arrow(P, 170, 154, 240, 154, ORANGE, 2, "5 3"))
    s.append(box(240, 48, 160, 120, WHITE, NAVY, 1.8))
    s.append(t(320, 74, "contrat", 13, NAVY, "700"))
    s.append(t(320, 98, "OpenAPI, .graphqls,", 10, INK, mono=True))
    s.append(t(320, 116, ".proto", 10, INK, mono=True))
    s.append(t(320, 142, "décrit, ne transporte pas", 9, GRAY))
    styles = [
        (440, 48, "REST + OpenAPI", "JSON sur HTTP", "ressources, statuts,\nliens HATEOAS", BLUE),
        (610, 48, "GraphQL", "un seul point d'entrée", "le client choisit\nles champs", GREEN),
        (440, 196, "gRPC", "protobuf sur HTTP/2", "appels typés,\nflux serveur", ORANGE),
        (610, 196, "contrat de\ncompatibilité", "specs versionnées", "openapi-diff,\nporte de tests", PURPLE),
    ]
    for x, y, titre, sous, detail, couleur in styles:
        s.append(box(x, y, 150, 120, WHITE, couleur, 1.8))
        for i, ligne in enumerate(titre.split("\n")):
            s.append(t(x + 75, y + 26 + i * 17, ligne, 12.5, couleur, "700"))
        s.append(t(x + 75, y + 66, sous, 9.5, INK))
        for i, ligne in enumerate(detail.split("\n")):
            s.append(t(x + 75, y + 88 + i * 14, ligne, 9, GRAY))
    s.append(arrow(P, 400, 84, 440, 84, BLUE, 1.6))
    s.append(arrow(P, 400, 108, 610, 108, GREEN, 1.6))
    s.append(arrow(P, 400, 132, 440, 232, ORANGE, 1.6, "6 4"))
    s.append(arrow(P, 400, 148, 610, 232, PURPLE, 1.6, "4 4"))
    s.append(t(W / 2, 352, "REST expose des ressources ; GraphQL expose un graphe ;", 10.5, NAVY, "600"))
    s.append(t(W / 2, 370, "gRPC expose des méthodes ; le contrat est le point commun.", 10.5, NAVY, "600"))
    s.append(t(W / 2, 398, "Choisir, c'est décider qui porte la complexité : le serveur ou le client.", 9.5, GRAY))
    sortie("".join(s), "couches")


def versionnement():
    P, W, H = "ve", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Trois voies pour versionner, un même avertissement", 15, NAVY, "600"))
    s.append(box(30, 70, 120, 54, LIGHT, NAVY, 1.8))
    s.append(t(90, 94, "client", 12, NAVY, "700"))
    s.append(t(90, 112, "une requête", 9, GRAY))
    voies = [
        (190, 52, "URI", "/api/v1/livres", "visible, cacheable,\nune URL par version", BLUE),
        (190, 158, "en-tête", "X-API-Version: 2", "même URL, contenu\nnégocié", ORANGE),
        (190, 264, "type média", "Accept: application/\nvnd.bibliotheque.v2+json", "le plus « REST », le\nmoins lisible en logs", PURPLE),
    ]
    for x, y, titre, exemple, detail, couleur in voies:
        s.append(box(x, y, 260, 92, WHITE, couleur, 1.8))
        s.append(t(x + 130, y + 24, titre, 12.5, couleur, "700"))
        for i, ligne in enumerate(exemple.split("\n")):
            s.append(t(x + 130, y + 46 + i * 14, ligne, 10, INK, mono=True))
        for i, ligne in enumerate(detail.split("\n")):
            s.append(t(x + 130, y + 74 + i * 12, ligne, 8.5, GRAY))
    s.append(arrow(P, 150, 94, 190, 94, BLUE, 1.8))
    s.append(arrow(P, 150, 99, 190, 190, ORANGE, 1.8, "5 4"))
    s.append(arrow(P, 150, 104, 190, 292, PURPLE, 1.8, "5 6"))
    s.append(box(500, 70, 250, 286, LIGHT, NAVY, 1.4, 10))
    s.append(t(625, 96, "quand une version part", 12, NAVY, "700"))
    for i, (nom, valeur) in enumerate([
            ("Deprecation", "version 1 annoncée"),
            ("Sunset", "31 déc. 2027"),
            ("Link", "rel=\"successor-version\""),
            ("X-API-Version", "réponse effective")]):
        y = 126 + i * 52
        s.append(box(518, y, 214, 40, WHITE, GRAY, 1))
        s.append(t(530, y + 17, nom, 10, NAVY, "700", "start", True))
        s.append(t(530, y + 32, valeur, 8.8, GRAY, anchor="start"))
    s.append(t(W / 2, 386, "Une version est un contrat daté : on l'annonce, on la laisse vivre, puis on l'éteint.", 9.5, GRAY))
    sortie("".join(s), "versionnement")


def hateoas():
    P, W, H = "ha", 780, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "HATEOAS : la réponse indique où aller ensuite", 15, NAVY, "600"))
    pages = [("page 0", "first, next, last", BLUE), ("page 1", "prev, self, next", NAVY),
             ("page 2", "prev, self, first", GREEN)]
    for i, (titre, liens, couleur) in enumerate(pages):
        x = 40 + i * 245
        s.append(box(x, 62, 210, 112, WHITE, couleur, 1.8))
        s.append(t(x + 105, 88, titre, 13, couleur, "700"))
        s.append(t(x + 105, 108, "/api/v2/livres?page=" + str(i), 8.5, INK, mono=True))
        s.append(t(x + 105, 136, "_embedded.livres", 10, GRAY, mono=True))
        s.append(t(x + 105, 158, liens, 9.5, GRAY))
        if i < 2:
            s.append(arrow(P, x + 210, 118, x + 245, 118, NAVY, 1.8))
    s.append(box(40, 210, 455, 118, WHITE, PURPLE, 1.8))
    s.append(t(267, 236, "la fiche d'un livre", 12, PURPLE, "700"))
    s.append(t(267, 258, '"_links": { "self": "/api/v2/livres/978-2-0000-0001-3",', 8.8, INK, mono=True))
    s.append(t(267, 274, '            "meme-genre": "...?genre=roman" }', 8.8, INK, mono=True))
    s.append(t(267, 302, "le client suit un lien au lieu de reconstruire une URL", 9.2, GRAY))
    s.append(box(545, 210, 195, 118, LIGHT, NAVY, 1.4))
    s.append(t(642, 236, "pourquoi", 11, NAVY, "700"))
    s.append(t(642, 260, "le serveur peut changer", 9, INK))
    s.append(t(642, 276, "ses chemins sans casser", 9, INK))
    s.append(t(642, 292, "les clients qui suivent", 9, INK))
    s.append(t(642, 308, "les liens.", 9, INK))
    s.append(t(W / 2, 366, "Une collection paginée se parcourt : first, prev, next, last sont des promesses.", 9.5, GRAY))
    sortie("".join(s), "hateoas")


def graphql():
    P, W, H = "gq", 780, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "GraphQL : une requête, la forme de la réponse", 15, NAVY, "600"))
    s.append(box(32, 60, 250, 246, WHITE, GREEN, 1.8))
    s.append(t(157, 86, "requête du client", 12, GREEN, "700"))
    requete = ["{", "  livre(isbn: \"…0001-3\") {", "    titre", "    auteur", "    disponible", "  }", "}"]
    for i, ligne in enumerate(requete):
        s.append(t(48, 114 + i * 20, ligne, 10, INK, anchor="start", mono=True))
    s.append(t(157, 282, "le client nomme les champs", 9, GRAY))
    s.append(arrow(P, 282, 150, 330, 150, NAVY, 2))
    s.append(box(330, 60, 170, 246, LIGHT, NAVY, 1.6))
    s.append(t(415, 86, "serveur", 12, NAVY, "700"))
    s.append(t(415, 108, "un seul endpoint", 9.5, GRAY))
    s.append(t(415, 124, "POST /graphql", 9.5, INK, mono=True))
    s.append(t(415, 154, "schéma typé", 10, NAVY, "600"))
    s.append(t(415, 174, "Query", 9, INK, mono=True))
    s.append(t(415, 190, "Mutation", 9, INK, mono=True))
    s.append(t(415, 220, "résolveurs", 10, NAVY, "600"))
    s.append(t(415, 240, "catalogue", 9, GRAY))
    s.append(t(415, 256, "erreurs typées", 9, GRAY))
    s.append(arrow(P, 500, 150, 548, 150, NAVY, 2))
    s.append(box(548, 60, 200, 246, WHITE, GREEN, 1.8))
    s.append(t(648, 86, "réponse", 12, GREEN, "700"))
    reponse = ['{ "data": {', '    "livre": {', '      "titre": "…",', '      "auteur": "…",',
               '      "disponible": true', '  } } }']
    for i, ligne in enumerate(reponse):
        s.append(t(560, 114 + i * 20, ligne, 9, INK, anchor="start", mono=True))
    s.append(t(648, 282, "même forme, moins de tours", 9, GRAY))
    s.append(t(W / 2, 340, "REST multiplierait les appels pour composer cette vue ; GraphQL la décrit une fois.", 9.5, GRAY))
    sortie("".join(s), "graphql")


def grpc():
    P, W, H = "gr", 780, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "gRPC : le contrat .proto engendre les deux côtés", 15, NAVY, "600"))
    s.append(box(28, 62, 150, 100, WHITE, ORANGE, 1.8))
    s.append(t(103, 86, "livre.proto", 12, ORANGE, "700"))
    s.append(t(103, 108, "service LivreService", 8.6, INK, mono=True))
    s.append(t(103, 124, "rpc Lire", 8.6, INK, mono=True))
    s.append(t(103, 140, "rpc Lister", 8.6, INK, mono=True))
    s.append(box(28, 182, 150, 88, WHITE, GRAY, 1.4))
    s.append(t(103, 206, "protoc", 11, GRAY, "700"))
    s.append(t(103, 228, "classes + stubs", 8.8, INK))
    s.append(t(103, 246, "typés, générés", 8.8, GRAY))
    s.append(arrow(P, 103, 162, 103, 182, GRAY, 1.6))
    s.append(box(250, 74, 210, 72, LIGHT, BLUE, 1.6))
    s.append(t(355, 100, "client Java", 12, BLUE, "700"))
    s.append(t(355, 122, "stub bloquant, délai 2 s", 8.8, GRAY))
    s.append(box(250, 198, 210, 72, LIGHT, GREEN, 1.6))
    s.append(t(355, 224, "serveur Java", 12, GREEN, "700"))
    s.append(t(355, 246, "Netty, port 9092", 8.8, GRAY))
    s.append(arrow(P, 178, 100, 250, 100, ORANGE, 1.8))
    s.append(arrow(P, 178, 226, 250, 226, ORANGE, 1.8))
    s.append(arrow(P, 460, 110, 560, 110, BLUE, 1.6))
    s.append(arrow(P, 560, 234, 460, 234, GREEN, 1.6))
    s.append(box(560, 74, 190, 190, WHITE, NAVY, 1.8))
    s.append(t(655, 100, "HTTP/2", 12, NAVY, "700"))
    s.append(t(655, 124, "Lire  → une réponse", 9, INK))
    s.append(t(655, 146, "Lister → une page", 9, INK))
    s.append(t(655, 174, "SuivreNouveautes", 9, ORANGE, "700"))
    for i in range(4):
        s.append(box(585 + i * 38, 188, 26, 18, LIGHT, ORANGE, 1))
    s.append(t(655, 230, "flux serveur", 9, GRAY))
    s.append(t(655, 248, "message après message", 8.5, GRAY))
    s.append(t(W / 2, 330, "Lire et Lister sont unaires ; SuivreNouveautes ouvre un flux et le ferme à la fin.", 9.5, GRAY))
    s.append(t(W / 2, 356, "Le .proto est la source : ni le client ni le serveur ne recopient les types.", 9.5, GRAY))
    sortie("".join(s), "grpc")


def compatibilite():
    P, W, H = "cp", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Comparer deux contrats : ce qui s'ajoute et ce qui casse", 15, NAVY, "600"))
    s.append(box(32, 66, 140, 80, WHITE, NAVY, 1.6))
    s.append(t(102, 92, "contrat v2", 12, NAVY, "700"))
    s.append(t(102, 114, "référence", 9, GRAY))
    s.append(t(102, 132, "contrats/v2.json", 8.5, INK, mono=True))
    s.append(arrow(P, 172, 92, 230, 92, BLUE, 1.8))
    s.append(arrow(P, 172, 126, 230, 288, ORANGE, 1.8, "6 6"))
    s.append(box(230, 52, 235, 110, WHITE, GREEN, 1.8))
    s.append(t(347, 78, "évolution compatible", 12, GREEN, "700"))
    s.append(t(347, 100, "+ champ facultatif resume", 9, INK))
    s.append(t(347, 116, "+ paramètre facultatif langue", 9, INK))
    s.append(t(347, 132, "+ nouvelle ressource", 9, INK))
    s.append(t(347, 150, "les anciens clients ignorent", 8.5, GRAY))
    s.append(box(230, 238, 235, 118, WHITE, RED, 1.8))
    s.append(t(347, 264, "rupture", 12, RED, "700"))
    s.append(t(347, 286, "− endpoint supprimé", 9, INK))
    s.append(t(347, 302, "~ type d'un paramètre changé", 9, INK))
    s.append(t(347, 318, "− propriété retirée (non vue !)", 9, RED))
    s.append(t(347, 340, "les anciens clients cassent", 8.5, GRAY))
    s.append(arrow(P, 465, 107, 530, 107, GREEN, 1.8))
    s.append(arrow(P, 465, 297, 530, 297, RED, 1.8))
    s.append(box(530, 66, 218, 300, LIGHT, NAVY, 1.4))
    s.append(t(639, 92, "openapi-diff", 12, NAVY, "700"))
    s.append(box(548, 112, 182, 66, WHITE, GREEN, 1.2))
    s.append(t(639, 136, "--state", 10, INK, mono=True))
    s.append(t(639, 154, "compatible", 10, GREEN, "700"))
    s.append(box(548, 194, 182, 66, WHITE, RED, 1.2))
    s.append(t(639, 218, "--fail-on-incompatible", 9, INK, mono=True))
    s.append(t(639, 236, "code 1", 10, RED, "700"))
    s.append(t(639, 290, "puis la porte de contrat", 9.5, NAVY, "600"))
    s.append(t(639, 308, "décide du merge", 9.5, NAVY, "600"))
    s.append(t(639, 336, "un outil ne voit pas tout :", 8.5, RED))
    s.append(t(639, 350, "lire le rapport reste humain.", 8.5, RED))
    s.append(t(W / 2, 388, "Une évolution s'ajoute sans casser ; une rupture se déclare, se versionne et se date.", 9.5, GRAY))
    sortie("".join(s), "compatibilite")


def porte():
    P, W, H = "po", 780, 420
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La porte de contrat : cinq vérifications avant de livrer", 15, NAVY, "600"))
    s.append(box(28, 60, 110, 52, WHITE, NAVY, 1.6))
    s.append(t(83, 82, "code", 11, NAVY, "700"))
    s.append(t(83, 98, "mvn package", 8, GRAY, mono=True))
    s.append(arrow(P, 138, 86, 168, 86, NAVY, 1.6))
    s.append(box(168, 60, 110, 52, WHITE, BLUE, 1.6))
    s.append(t(223, 82, "specs", 11, BLUE, "700"))
    s.append(t(223, 98, "v1, v2 générées", 8, GRAY))
    s.append(arrow(P, 278, 86, 308, 86, BLUE, 1.6))
    s.append(box(308, 60, 150, 52, WHITE, PURPLE, 1.6))
    s.append(t(383, 82, "normalisation", 11, PURPLE, "700"))
    s.append(t(383, 98, "serveur « / »", 8, GRAY))
    s.append(arrow(P, 458, 86, 488, 86, PURPLE, 1.6))
    s.append(box(488, 60, 264, 52, WHITE, NAVY, 1.6))
    s.append(t(620, 82, "comparaison aux contrats", 11, NAVY, "700"))
    s.append(t(620, 98, "cmp + openapi-diff", 8, GRAY))
    verifs = [
        ("1", "contrat v1 inchangé", GREEN),
        ("2", "v2 documente genre et disponibilité", GREEN),
        ("3", "évolution compatible acceptée", GREEN),
        ("4", "tests de contrat verts", GREEN),
        ("5", "rupture détectée", GREEN),
    ]
    for i, (n, texte, couleur) in enumerate(verifs):
        y = 140 + i * 42
        s.append(box(60, y, 660, 32, WHITE, couleur, 1.2))
        s.append(t(82, y + 21, n, 11, couleur, "700"))
        s.append(t(104, y + 21, texte, 10.5, INK, anchor="start"))
        s.append(t(700, y + 21, "OK", 10, couleur, "700"))
    s.append(box(220, 362, 340, 34, LIGHT, GREEN, 1.6))
    s.append(t(390, 384, "5/5 : la porte s'ouvre ; sinon, code de sortie 1", 11, GREEN, "700"))
    s.append(t(390, 414, "La porte ne remplace pas la relecture : elle empêche seulement de livrer une rupture non vue.", 8.5, GRAY))
    sortie("".join(s), "porte")


if __name__ == "__main__":
    couches()
    versionnement()
    hateoas()
    graphql()
    grpc()
    compatibilite()
    porte()
