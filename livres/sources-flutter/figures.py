"""Génère les dix schémas SVG du tome Flutter et Dart.

Usage (depuis livres/) : python sources-flutter/figures.py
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


def chaine():
    P, W, H = "ch", 800, 340
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Du fichier Dart à l'écran, puis à l'API", 14.5, NAVY, "700"))
    s.append(box(20, 52, 210, 212, WHITE, NAVY, 1.7))
    s.append(t(125, 76, "code de l'application", 10, NAVY, "700"))
    for i, texte in enumerate(["lib/main.dart", "lib/app.dart", "lib/domaine/…", "lib/donnees/…",
                               "lib/etat/…", "lib/ui/…", "test/…", "exemples/dart/…"]):
        s.append(t(38, 100 + i * 18, texte, 8.2, INK, "400", "start", mono=True))
    s.append(t(125, 254, "1 525 lignes · analyze : 0 problème", 8.0, GREEN, "600"))
    s.append(arrow(P, 232, 158, 268, 158, NAVY, 2))
    s.append(box(270, 52, 222, 212, WHITE, BLUE, 1.7))
    s.append(t(381, 76, "Flutter 3.50 · Dart 3.14", 10, BLUE, "700"))
    for i, texte in enumerate(["widgets → canvas natif", "flutter test → VM", "build web → JavaScript",
                               "material_ui 1.13", "DevTools 2.61"]):
        s.append(t(381, 102 + i * 22, texte, 8.2, INK))
    s.append(t(381, 240, "la cible change, pas le code", 8.2, GRAY, "600"))
    s.append(arrow(P, 494, 128, 530, 112, GREEN, 2))
    s.append(box(533, 45, 247, 102, WHITE, GREEN, 1.7))
    s.append(t(656, 68, "écran 430 × 932", 10, GREEN, "700"))
    s.append(t(656, 90, "Material 3", 8.2, INK))
    s.append(t(656, 108, "sémantique activée pour les tests", 8.0, INK))
    s.append(t(656, 130, "catalogue · fiche · emprunts", 8.0, GRAY))
    s.append(box(533, 172, 247, 92, WHITE, ORANGE, 1.7))
    s.append(t(656, 196, "API de démonstration :8093", 9.4, ORANGE, "700"))
    s.append(t(656, 218, "JSON · CORS · 12 livres", 8.2, INK))
    s.append(t(656, 238, "mémoire remise à zéro par /admin/reset", 7.6, GRAY))
    s.append(arrow(P, 656, 149, 656, 169, ORANGE, 1.8))
    s.append(t(634, 163, "http.get", 7.4, ORANGE, "600", "end", mono=True))
    s.append(t(W / 2, 300, "Le même code Dart sert le mobile, le web et les tests : seule la cible change.", 9.0, INK, "600"))
    s.append(t(W / 2, 322, "Les sorties du livre viennent de cette chaîne, pas d'une maquette.", 8.2, GRAY))
    sortie("\n".join(s), "chaine")


def dart3():
    P, W, H = "d3", 820, 340
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Dart 3 : quatre outils qui simplifient le projet", 14.5, NAVY, "700"))
    cartes = [
        ("records", "({String titre,\nint annee})", ["déstructuration", "champs nommés", "sans classe"], NAVY),
        ("sealed", "sealed class Etat", ["switch exhaustif", "pas de else", "le compilateur vérifie"], ORANGE),
        ("null safety", "String? genre", ["annee est int", "?? valeur par défaut", "pas de null imprévu"], GREEN),
        ("async", "Future.wait([...])", ["Stream async*", "await / yield", "try / on FormatException"], PURPLE),
    ]
    for i, (titre, code, details, couleur) in enumerate(cartes):
        x = 20 + i * 196
        s.append(box(x, 52, 182, 190, WHITE, couleur, 1.7))
        s.append(t(x + 91, 76, titre, 10.5, couleur, "700"))
        for k, ligne in enumerate(code.split("\n")):
            s.append(t(x + 91, 102 + k * 15, ligne, 8.0, INK, "600", mono=True))
        for k, detail in enumerate(details):
            s.append(t(x + 91, 148 + k * 20, detail, 8.2, GRAY))
        s.append(line(x + 16, 205, x + 166, 205, LIGHT, 1.2))
    s.append(t(W / 2, 278, "Collections, motifs et asynchronisme : les modèles et les états du projet en vivent.", 9.0, NAVY, "600"))
    s.append(t(W / 2, 302, "exemples/dart/collections.dart et async.dart, exécutés au chapitre 1.", 8.2, GRAY))
    s.append(t(W / 2, 324, "Aucun de ces outils n'exige une bibliothèque externe.", 8.2, GRAY))
    sortie("\n".join(s), "dart3")


def widgets():
    P, W, H = "wg", 840, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 26, "L'arbre des widgets : une seule application, quatre écrans", 14.5, NAVY, "700"))
    s.append(box(320, 42, 200, 52, WHITE, NAVY, 1.8))
    s.append(t(420, 64, "MaterialApp", 10, NAVY, "700", mono=True))
    s.append(t(420, 82, "thème + onGenerateRoute", 7.6, GRAY))
    s.append(arrow(P, 420, 95, 420, 110, NAVY, 1.8))
    s.append(box(320, 112, 200, 48, WHITE, BLUE, 1.8))
    s.append(t(420, 133, "Coquille", 10, BLUE, "700", mono=True))
    s.append(t(420, 150, "trois onglets, trois routes", 7.6, GRAY))
    s.append(line(420, 160, 420, 180, GRAY, 1.4))
    s.append(line(105, 180, 735, 180, GRAY, 1.4))
    ecrans = [("NavigationBar", "3 destinations", NAVY), ("CatalogueEcran", "liste + recherche", GREEN),
              ("EmpruntsEcran", "prêts + pénalités", ORANGE), ("AlertesEcran", "veille + badge", PURPLE)]
    for i, (titre, detail, couleur) in enumerate(ecrans):
        x = 20 + i * 202
        s.append(line(x + 90, 180, x + 90, 192, GRAY, 1.2))
        s.append(box(x, 193, 180, 60, WHITE, couleur, 1.6))
        s.append(t(x + 90, 216, titre, 8.8, couleur, "700", mono=True))
        s.append(t(x + 90, 235, detail, 7.8, GRAY))
    s.append(arrow(P, 300, 255, 360, 296, GREEN, 1.6))
    s.append(t(320, 278, "ouvrir", 7.2, GREEN, "600", "end"))
    s.append(box(360, 298, 250, 52, WHITE, GREEN, 1.6))
    s.append(t(485, 320, "DetailEcran", 9.2, GREEN, "700", mono=True))
    s.append(t(485, 338, "pushNamed('/livre/isbn')", 7.6, GRAY, mono=True))
    s.append(t(W / 2, 372, "L'état est passé aux écrans ; l'interface ne connaît que le client abstrait.", 8.8, INK, "600"))
    sortie("\n".join(s), "widgets")


def modele():
    P, W, H = "md", 820, 350
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Le domaine : quatre classes, aucun widget", 14.5, NAVY, "700"))
    s.append(box(20, 58, 205, 200, WHITE, GRAY, 1.6))
    s.append(t(122, 82, "réponse de l'API", 9.4, GRAY, "700"))
    for i, texte in enumerate(["{ isbn, titre,", "auteur, annee,", "genre, disponible }", "{ id, debut,", "finPrevue, retour }", "dates ISO 8601", "UTF-8"]):
        s.append(t(40, 108 + i * 18, texte, 8.0, INK, "400", "start", mono=True))
    s.append(t(122, 246, "jsonDecode puis depuisJson", 7.4, GRAY))
    s.append(arrow(P, 227, 150, 260, 120, NAVY, 1.8))
    s.append(arrow(P, 227, 158, 260, 178, NAVY, 1.8))
    s.append(arrow(P, 227, 166, 260, 238, NAVY, 1.8))
    s.append(t(243, 142, "depuisJson", 7.2, NAVY, "600", "start", mono=True))
    modeles = [("Livre", "isbn · titre · auteur · annee", "genre? · disponible · ==", 52, NAVY),
               ("Emprunt", "id · isbn · idMembre", "debut · finPrevue · retour?", 132, ORANGE),
               ("Alerte", "id · niveau · message", "date · isbn?", 212, PURPLE)]
    for titre, ligne1, ligne2, y, couleur in modeles:
        s.append(box(262, y, 255, 64, WHITE, couleur, 1.7))
        s.append(t(389, y + 22, titre, 9.6, couleur, "700", mono=True))
        s.append(t(389, y + 40, ligne1, 7.6, INK))
        s.append(t(389, y + 55, ligne2, 7.4, GRAY))
    s.append(box(550, 132, 250, 76, WHITE, GREEN, 1.7))
    s.append(t(675, 156, "Dates", 9.6, GREEN, "700", mono=True))
    s.append(t(675, 176, "court() · euros() · joursEntre()", 7.8, INK))
    s.append(t(675, 194, "formatage français, sans dépendance", 7.4, GRAY))
    s.append(arrow(P, 520, 154, 546, 160, GREEN, 1.4, "4 4"))
    s.append(arrow(P, 520, 234, 546, 190, GREEN, 1.4, "4 4"))
    s.append(t(W / 2, 300, "Une FormatException nomme le champ refusé ; le modèle ne devine jamais.", 8.8, INK, "600"))
    s.append(t(W / 2, 322, "14 tests de domaine, sans écran ni serveur.", 8.4, GRAY))
    sortie("\n".join(s), "modele")


def http():
    P, W, H = "ht", 840, 360
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Un client, deux exceptions, aucun message technique à l'écran", 14.5, NAVY, "700"))
    s.append(box(20, 58, 240, 175, WHITE, NAVY, 1.7))
    s.append(t(140, 82, "ApiBibliotheque", 9.4, NAVY, "700", mono=True))
    for i, texte in enumerate(["listerLivres()", "trouverLivre(isbn)", "emprunter() · rendre()", "penalites()", "alertes()"]):
        s.append(t(38, 108 + i * 19, texte, 7.8, INK, "400", "start", mono=True))
    s.append(t(140, 220, "délai 5 s · UTF-8", 7.6, GRAY))
    s.append(arrow(P, 262, 145, 298, 145, NAVY, 2))
    s.append(box(300, 120, 150, 50, WHITE, BLUE, 1.6))
    s.append(t(375, 150, "http.Client", 8.8, BLUE, "700", mono=True))
    s.append(arrow(P, 452, 130, 520, 82, GREEN, 1.8))
    s.append(arrow(P, 452, 140, 520, 150, ORANGE, 1.8))
    s.append(arrow(P, 452, 152, 520, 222, RED, 1.8))
    s.append(arrow(P, 452, 162, 520, 292, PURPLE, 1.8))
    s.append(box(522, 48, 290, 58, WHITE, GREEN, 1.6))
    s.append(t(667, 70, "2xx", 10, GREEN, "700"))
    s.append(t(667, 90, "JSON → Livre, Emprunt, Alerte", 8.0, INK))
    s.append(box(522, 116, 290, 68, WHITE, ORANGE, 1.6))
    s.append(t(667, 138, "4xx / 5xx", 10, ORANGE, "700"))
    s.append(t(667, 158, "detail du ProblemDetail → ErreurApi", 8.0, INK))
    s.append(t(667, 174, "jamais « HTTP 409 » nu", 7.6, GRAY))
    s.append(box(522, 194, 290, 58, WHITE, RED, 1.6))
    s.append(t(667, 216, "TimeoutException", 9.2, RED, "700", mono=True))
    s.append(t(667, 236, "→ DelaiDepasse(5 s)", 8.0, INK))
    s.append(box(522, 264, 290, 58, WHITE, PURPLE, 1.6))
    s.append(t(667, 286, "http.ClientException", 9.0, PURPLE, "700", mono=True))
    s.append(t(667, 306, "→ ErreurApi(null, « API injoignable »)", 7.8, INK))
    s.append(t(W / 2, 342, "utf8.decode(bodyBytes) : les accents ne dépendent pas de l'en-tête du serveur.", 8.6, INK, "600"))
    sortie("\n".join(s), "http")


def etats():
    P, W, H = "et", 860, 370
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Trois ChangeNotifier, trois écrans, un seul client", 14.5, NAVY, "700"))
    s.append(box(330, 44, 200, 50, WHITE, NAVY, 1.8))
    s.append(t(430, 66, "ClientBibliotheque", 9.2, NAVY, "700", mono=True))
    s.append(t(430, 83, "interface · doublure en test", 7.4, GRAY))
    etats = [("CatalogueEtat", "livres · chargement", "erreur · recherche", NAVY, "CatalogueEcran", 0),
             ("EmpruntsEtat", "emprunts · pénalités", "horloge injectée", ORANGE, "EmpruntsEcran", 1),
             ("AlertesEtat", "alertes · retards", "veille de 30 s", PURPLE, "AlertesEcran", 2)]
    for nom, d1, d2, couleur, ecran, i in etats:
        x = 20 + i * 275
        s.append(arrow(P, 430, 96, x + 125, 130, couleur, 1.6))
        s.append(box(x, 134, 250, 85, WHITE, couleur, 1.7))
        s.append(t(x + 125, 158, nom, 9.4, couleur, "700", mono=True))
        s.append(t(x + 125, 178, "ChangeNotifier", 7.6, GRAY))
        s.append(t(x + 125, 196, d1, 8.0, INK))
        s.append(t(x + 125, 211, d2, 7.6, GRAY))
        s.append(arrow(P, x + 125, 221, x + 125, 252, GRAY, 1.6))
        s.append(box(x, 255, 250, 55, LIGHT, LIGHT, 0, 6))
        s.append(t(x + 125, 277, ecran, 8.8, couleur, "700", mono=True))
        s.append(t(x + 125, 296, "ListenableBuilder", 7.6, INK))
    s.append(t(690, 322, "badge : alertes.nombre", 7.6, PURPLE, "600"))
    s.append(t(W / 2, 348, "notifyListeners() → la partie abonnée de l'écran est reconstruite ; l'écran ne calcule pas.", 8.6, INK, "600"))
    sortie("\n".join(s), "etats")


def emprunt():
    P, W, H = "em", 860, 370
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Emprunter : le chemin d'un clic", 14.5, NAVY, "700"))
    etapes = [("clic « Emprunter »", "bouton actif", NAVY), ("DetailEcran", "_emprunter()", BLUE),
              ("EmpruntsEtat", "emprunter(isbn)", PURPLE), ("POST /emprunts", "{ isbn, idMembre }", ORANGE)]
    for i, (titre, detail, couleur) in enumerate(etapes):
        x = 20 + i * 205
        s.append(box(x, 50, 190, 70, WHITE, couleur, 1.7))
        s.append(t(x + 95, 74, titre, 9.0, couleur, "700"))
        s.append(t(x + 95, 94, detail, 7.8, INK, mono=(i > 0)))
        if i < 3:
            s.append(arrow(P, x + 193, 85, x + 202, 85, NAVY, 1.6))
    s.append(arrow(P, 700, 122, 680, 196, GREEN, 1.8))
    s.append(arrow(P, 620, 122, 410, 196, ORANGE, 1.8))
    s.append(box(450, 200, 380, 88, WHITE, GREEN, 1.8))
    s.append(t(640, 224, "201 Created", 10, GREEN, "700"))
    s.append(t(640, 246, "SnackBar « Emprunt n°5… » · chip « Déjà emprunté »", 7.8, INK))
    s.append(t(640, 264, "catalogue et badge rafraîchis en arrière-plan", 7.6, GRAY))
    s.append(box(40, 200, 380, 88, WHITE, ORANGE, 1.8))
    s.append(t(230, 224, "409 Conflict", 10, ORANGE, "700"))
    s.append(t(230, 246, "SnackBar : « Le Petit Prince » est déjà emprunté", 7.6, INK))
    s.append(t(230, 264, "bouton réactivé, aucun succès affiché", 7.6, GRAY))
    s.append(t(W / 2, 316, "Après chaque await : mounted avant setState, et un seul envoi à la fois.", 8.8, INK, "600"))
    s.append(t(W / 2, 338, "Un 409 n'est pas une panne : c'est le serveur qui applique la règle.", 8.4, ORANGE, "600"))
    sortie("\n".join(s), "emprunt")


def veille():
    P, W, H = "ve", 840, 320
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La veille : un battement toutes les 30 secondes", 14.5, NAVY, "700"))
    s.append(box(20, 52, 220, 70, WHITE, PURPLE, 1.7))
    s.append(t(130, 76, "AlertesEtat", 9.4, PURPLE, "700", mono=True))
    s.append(t(130, 96, "Timer.periodic(30 s)", 8.2, INK, mono=True))
    s.append(t(130, 112, "annulé dans dispose()", 7.4, GRAY))
    s.append(arrow(P, 242, 87, 278, 87, NAVY, 1.8))
    s.append(box(280, 52, 190, 70, WHITE, NAVY, 1.7))
    s.append(t(375, 76, "charger(silencieux)", 8.8, NAVY, "700", mono=True))
    s.append(t(375, 96, "pas de spinner", 7.8, GRAY))
    s.append(t(375, 112, "la version la plus récente gagne", 7.2, GRAY))
    s.append(arrow(P, 472, 87, 508, 87, NAVY, 1.8))
    s.append(box(510, 52, 180, 70, WHITE, GREEN, 1.7))
    s.append(t(600, 76, "GET /notifications", 8.6, GREEN, "700", mono=True))
    s.append(t(600, 96, "?idMembre=1", 8.0, INK, mono=True))
    s.append(t(600, 112, "JSON → badge", 7.6, GRAY))
    s.append(line(60, 180, 800, 180, GRAY, 2))
    for i, (x, label) in enumerate([(60, "0 s"), (307, "30 s"), (553, "60 s"), (800, "90 s")]):
        s.append(line(x, 173, x, 187, NAVY, 2))
        s.append(t(x, 205, label, 8.4, NAVY, "700"))
        s.append(t(x, 222, ["chargement initial", "premier battement", "la liste peut changer", "…"][i], 7.6, GRAY))
    s.append(t(W / 2, 260, "Sans service de notifications push, la fraîcheur se paie en requêtes.", 8.8, ORANGE, "600"))
    s.append(t(W / 2, 282, "La veille est silencieuse : l'écran ne clignote pas toutes les 30 secondes.", 8.4, INK))
    s.append(t(W / 2, 304, "Le test avance l'horloge de 30 s et vérifie que le client a été rappelé.", 8.2, GRAY))
    sortie("\n".join(s), "veille")


def qualite():
    P, W, H = "qu", 860, 360
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La porte finale : cinq preuves exécutées", 14.5, NAVY, "700"))
    preuves = [("Format", "34", "fichiers, 0 modifié", GREEN), ("Analyze", "0", "problème", BLUE),
               ("Tests", "44", "0 échec", PURPLE), ("Couverture", "88,5 %", "552 / 624 lignes", ORANGE),
               ("Build web", "41 Mo", "JS : 2,68 Mo", RED)]
    for i, (titre, valeur, detail, couleur) in enumerate(preuves):
        x = 20 + i * 166
        s.append(box(x, 52, 152, 110, WHITE, couleur, 1.7))
        s.append(t(x + 76, 76, titre, 9.0, couleur, "700"))
        s.append(t(x + 76, 109, valeur, 15.0, INK, "700"))
        s.append(t(x + 76, 133, detail, 7.4, GRAY))
        s.append(arrow(P, x + 76, 165, 400, 218, GRAY, 1.1, "3 3"))
    s.append(box(280, 222, 260, 62, WHITE, NAVY, 2.0))
    s.append(t(410, 248, "campagne complète", 10.4, NAVY, "700"))
    s.append(t(410, 268, "code de sortie 0", 8.0, GREEN, "600", mono=True))
    s.append(t(W / 2, 312, "Un seul échec arrête la campagne : la porte n'est pas décorative.", 8.8, RED, "600"))
    s.append(t(W / 2, 334, "Les mesures portent sur le code livré, pas sur un exemple isolé.", 8.2, GRAY))
    sortie("\n".join(s), "qualite")


def livraison():
    P, W, H = "li", 840, 340
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Du build au navigateur, puis au téléphone", 14.5, NAVY, "700"))
    s.append(box(20, 52, 215, 118, WHITE, NAVY, 1.7))
    s.append(t(127, 76, "flutter build web", 9.2, NAVY, "700", mono=True))
    s.append(t(127, 96, "--release", 8.0, INK, mono=True))
    s.append(t(127, 114, "--dart-define", 8.0, INK, mono=True))
    s.append(t(127, 140, "API et sémantique figées", 7.6, GRAY))
    s.append(t(127, 156, "au moment de la compilation", 7.4, GRAY))
    s.append(arrow(P, 237, 111, 273, 111, NAVY, 1.8))
    s.append(box(275, 52, 190, 118, WHITE, GREEN, 1.7))
    s.append(t(370, 76, "build/web", 9.2, GREEN, "700", mono=True))
    s.append(t(370, 100, "41 Mo au total", 8.6, INK))
    s.append(t(370, 120, "main.dart.js : 2 682 414 octets", 7.2, GRAY))
    s.append(t(370, 142, "icônes réduites de 99,8 %", 7.4, GRAY))
    s.append(arrow(P, 467, 111, 503, 111, NAVY, 1.8))
    s.append(box(505, 52, 175, 118, WHITE, BLUE, 1.7))
    s.append(t(592, 76, "http.server", 9.2, BLUE, "700", mono=True))
    s.append(t(592, 100, "127.0.0.1:8094", 8.0, INK, mono=True))
    s.append(t(592, 124, "fichiers statiques", 7.8, GRAY))
    s.append(t(592, 142, "aucun serveur Dart", 7.6, GRAY))
    s.append(arrow(P, 682, 111, 718, 111, NAVY, 1.8))
    s.append(box(720, 52, 105, 118, WHITE, ORANGE, 1.7))
    s.append(t(772, 76, "Edge", 9.6, ORANGE, "700"))
    s.append(t(772, 98, "430 × 932", 8.0, INK))
    s.append(t(772, 118, "Playwright", 7.6, GRAY))
    s.append(t(772, 136, "7 captures", 7.6, GRAY))
    s.append(box(505, 210, 175, 70, WHITE, PURPLE, 1.7))
    s.append(t(592, 234, "API :8093", 9.2, PURPLE, "700", mono=True))
    s.append(t(592, 254, "12 livres · CORS", 7.8, INK))
    s.append(t(592, 270, "état remis à zéro", 7.4, GRAY))
    s.append(arrow(P, 682, 235, 760, 174, PURPLE, 1.6))
    s.append(t(736, 210, "JSON", 7.2, PURPLE, "600", "start"))
    s.append(t(W / 2, 312, "Le même build sert un téléphone : rien n'est codé pour le navigateur.", 8.8, INK, "600"))
    s.append(t(W / 2, 332, "Android et Windows ne sont pas mesurés ici : aucun appareil, pas de Visual Studio.", 7.8, GRAY))
    sortie("\n".join(s), "livraison")


if __name__ == "__main__":
    chaine()
    dart3()
    widgets()
    modele()
    http()
    etats()
    emprunt()
    veille()
    qualite()
    livraison()
