"""Génère les dix schémas SVG du tome Design Patterns.

Usage (depuis livres/) : python sources-patterns/figures.py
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


def carte():
    P, W, H = "cp", 800, 360
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 30, "Dix patrons, quatre gestes", 16, NAVY, "700"))
    s.append(t(W / 2, 49, "Chaque patron répond à un besoin nommé du fil rouge, pas à un catalogue à réciter.", 9, GRAY))
    colonnes = [
        ("DÉCIDER", ORANGE, ["Strategy", "State"], "la règle ou l'état varie"),
        ("CONSTRUIRE", BLUE, ["Builder", "Factory Method"], "l'objet est complexe ou choisi"),
        ("RELIER", GREEN, ["Adapter", "Decorator", "Facade"], "un tiers ou une contrainte gêne"),
        ("COLLABORER", PURPLE, ["Observer", "Command", "Chain"], "plusieurs objets coopèrent"),
    ]
    for i, (titre, couleur, noms, besoin) in enumerate(colonnes):
        x = 18 + i * 196
        s.append(box(x, 72, 180, 220, WHITE, couleur, 1.8))
        s.append(t(x + 90, 98, titre, 10.5, couleur, "700"))
        s.append(line(x + 18, 110, x + 162, 110, couleur, 1))
        for j, nom in enumerate(noms):
            y = 136 + j * 34
            s.append(box(x + 14, y - 17, 152, 27, LIGHT, LIGHT, 0, 5))
            s.append(t(x + 90, y + 1, nom, 9.4, NAVY, "600"))
        s.append(t(x + 90, 270, besoin, 8, GRAY))
    s.append(box(18, 308, 764, 34, LIGHT, LIGHT, 0, 5))
    s.append(t(400, 328, "Le patron n'est pas le but : il est le nom court d'une solution déjà éprouvée.", 9.2, NAVY, "600"))
    sortie("".join(s), "carte-patterns")


def strategie():
    P, W, H = "st", 800, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Stratégie : le client choisit une politique, pas un switch", 14.5, NAVY, "700"))
    s.append(box(30, 72, 190, 110, WHITE, NAVY, 1.7))
    s.append(t(125, 96, "EmpruntBuilder", 10, NAVY, "700", mono=True))
    s.append(t(125, 116, "construit l'emprunt", 8, GRAY))
    s.append(t(125, 134, "ReglesPret.pour(membre)", 7.6, INK, mono=True))
    s.append(t(125, 151, "duree + pénalité + max", 7.6, GRAY))
    s.append(box(295, 72, 210, 110, WHITE, ORANGE, 1.9))
    s.append(t(400, 94, "« interface » ReglePret", 9.4, ORANGE, "700"))
    s.append(line(312, 105, 488, 105, ORANGE, 1))
    s.append(t(400, 125, "dureeJours(membre)", 8, INK, mono=True))
    s.append(t(400, 142, "penaliteParJour(membre)", 8, INK, mono=True))
    s.append(t(400, 159, "maximumEmprunts(membre)", 8, INK, mono=True))
    for i, (nom, duree, tarif) in enumerate([
            ("RegleAdulte", "21 j", "0,15 €"), ("RegleEtudiant", "30 j", "0,10 €"),
            ("RegleSenior", "45 j", "0,05 €")]):
        x = 40 + i * 250
        s.append(box(x, 245, 210, 88, WHITE, GREEN, 1.7))
        s.append(t(x + 105, 268, nom, 9.4, GREEN, "700", mono=True))
        s.append(t(x + 105, 290, duree, 8.4, INK))
        s.append(t(x + 105, 310, tarif + " / jour", 7.8, GRAY))
        s.append(arrow(P, x + 105, 242, 400, 185, GREEN, 1.5))
    s.append(arrow(P, 222, 127, 293, 127, NAVY, 1.7))
    s.append(box(560, 72, 210, 110, WHITE, BLUE, 1.7))
    s.append(t(665, 96, "ReglesPret", 10, BLUE, "700", mono=True))
    s.append(t(665, 116, "EnumMap<Categorie,", 8, INK, mono=True))
    s.append(t(665, 132, "  ReglePret>", 8, INK, mono=True))
    s.append(t(665, 154, "le seul point qui choisit", 7.8, GRAY))
    s.append(arrow(P, 560, 127, 507, 127, BLUE, 1.7))
    s.append(t(W / 2, 368, "Ajouter une catégorie = ajouter une classe et une entrée, sans toucher aux trois décisions.", 9, NAVY, "600"))
    sortie("".join(s), "strategie")


def builder():
    P, W, H = "bd", 800, 300
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 30, "Builder : les étapes obligatoires d'abord, les options ensuite", 14.5, NAVY, "700"))
    etapes = [
        ("pour(livre, membre)", "obligatoire", NAVY),
        ("le(date)", "obligatoire", NAVY),
        ("duree(7)", "optionnel", BLUE),
        ("identifiant(\"E-1\")", "optionnel", BLUE),
        ("construire()", "tout est vérifié", GREEN),
    ]
    for i, (nom, note, couleur) in enumerate(etapes):
        x = 26 + i * 154
        s.append(box(x, 92, 136, 76, WHITE, couleur, 1.8))
        s.append(t(x + 68, 121, nom, 8.4, INK, "600", mono=True))
        s.append(t(x + 68, 143, note, 7.6, couleur))
        if i < len(etapes) - 1:
            s.append(arrow(P, x + 136, 130, x + 150, 130, GRAY, 1.4))
    s.append(box(250, 210, 300, 52, WHITE, ORANGE, 1.8))
    s.append(t(400, 232, "Emprunt", 10.4, ORANGE, "700", mono=True))
    s.append(t(400, 251, "id, livre, membre, dates, règle, état", 8, GRAY))
    s.append(arrow(P, 632, 168, 470, 208, ORANGE, 1.6))
    s.append(t(400, 286, "Un constructeur à rallonge rend les arguments interchangeables ; le builder nomme chaque choix.", 8.8, GRAY))
    sortie("".join(s), "builder")


def fabrique():
    P, W, H = "fb", 800, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Fabrique : le registre choisit, le créateur construit", 14.5, NAVY, "700"))
    s.append(box(30, 85, 180, 120, WHITE, NAVY, 1.7))
    s.append(t(120, 108, "FabriqueNotifications", 9.6, NAVY, "700", mono=True))
    s.append(t(120, 128, "EnumMap<Type,", 8, INK, mono=True))
    s.append(t(120, 144, "  Createur>", 8, INK, mono=True))
    s.append(t(120, 172, "creer(type, emprunt, date)", 7.8, GRAY))
    s.append(box(292, 85, 210, 120, WHITE, ORANGE, 1.9))
    s.append(t(397, 107, "CreateurNotification", 9.4, ORANGE, "700", mono=True))
    s.append(t(397, 126, "« abstrait »", 7.6, ORANGE))
    s.append(line(312, 136, 482, 136, ORANGE, 1))
    s.append(t(397, 158, "produire() final", 8, INK, mono=True))
    s.append(t(397, 176, "creer() abstrait", 8, INK, mono=True))
    s.append(arrow(P, 210, 145, 290, 145, ORANGE, 1.7))
    for i, (nom, produit) in enumerate([
            ("CreateurConfirmation", "ConfirmationEmprunt"),
            ("CreateurRappel", "RappelRetard"),
            ("CreateurRetour", "RetourEnregistre")]):
        y = 52 + i * 76
        s.append(box(560, y, 210, 58, WHITE, GREEN, 1.6))
        s.append(t(665, y + 22, nom, 8.4, GREEN, "700", mono=True))
        s.append(t(665, y + 41, "→ " + produit, 7.6, GRAY, mono=True))
        s.append(arrow(P, 502, 145, 558, y + 29, GREEN, 1.4))
    s.append(box(30, 282, 740, 52, LIGHT, LIGHT, 0, 5))
    s.append(t(400, 304, "Notification", 10, NAVY, "700", mono=True))
    s.append(t(400, 322, "sujet() + message() : le canal d'envoi ne connaît que ce contrat.", 8, GRAY))
    s.append(t(400, 368, "La fabrique ne supprime pas le choix : elle le déplace à un seul endroit et le rend testable.", 8.8, NAVY, "600"))
    sortie("".join(s), "fabrique")


def adaptateur():
    P, W, H = "ad", 800, 340
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 30, "Adaptateur : la nouvelle interface, l'ancien service", 14.5, NAVY, "700"))
    s.append(box(25, 105, 170, 100, WHITE, NAVY, 1.7))
    s.append(t(110, 130, "ServiceEmprunts", 9.6, NAVY, "700", mono=True))
    s.append(t(110, 151, "parle SourceLivres", 8, GRAY))
    s.append(t(110, 171, "sans connaître l'ancien", 8, GRAY))
    s.append(box(280, 95, 220, 120, WHITE, ORANGE, 1.9))
    s.append(t(390, 118, "« interface » SourceLivres", 9.2, ORANGE, "700"))
    s.append(line(298, 128, 482, 128, ORANGE, 1))
    s.append(t(390, 150, "parIsbn(isbn)", 8, INK, mono=True))
    s.append(t(390, 168, "tous()", 8, INK, mono=True))
    s.append(t(390, 192, "Optional<Livre>", 7.8, GRAY, mono=True))
    s.append(box(285, 250, 210, 62, WHITE, GREEN, 1.8))
    s.append(t(390, 274, "AdaptateurCatalogueLegacy", 8.4, GREEN, "700", mono=True))
    s.append(t(390, 293, "traduit et attrape l'exception", 7.6, GRAY))
    s.append(box(590, 250, 185, 62, WHITE, RED, 1.7))
    s.append(t(682, 274, "ServiceCatalogueLegacy", 8.2, RED, "700", mono=True))
    s.append(t(682, 293, "String[] + exception", 7.6, GRAY))
    s.append(arrow(P, 195, 150, 278, 150, NAVY, 1.7))
    s.append(arrow(P, 390, 215, 390, 248, GREEN, 1.6))
    s.append(arrow(P, 495, 281, 588, 281, RED, 1.6))
    s.append(t(542, 269, "appelle", 7.4, RED))
    s.append(t(400, 330, "L'adaptateur est un traducteur : il ne change ni le métier ni le service ancien.", 8.8, GRAY))
    sortie("".join(s), "adaptateur")


def decorateur():
    P, W, H = "dc", 800, 340
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 30, "Décorateur : le même contrat, empilé autour d'un canal", 14.5, NAVY, "700"))
    s.append(box(285, 58, 230, 54, WHITE, NAVY, 1.8))
    s.append(t(400, 80, "« interface » Notificateur", 9.6, NAVY, "700"))
    s.append(t(400, 98, "envoyer(destinataire, sujet, message)", 7.8, INK, mono=True))
    for i, (nom, role, couleur) in enumerate([
            ("NotificateurConsole", "canal de base", GREEN),
            ("NotificateurHorodate", "ajoute la date", BLUE),
            ("NotificateurAudit", "ajoute une trace", PURPLE)]):
        x = 35 + i * 255
        s.append(box(x, 145, 220, 94, WHITE, couleur, 1.8))
        s.append(t(x + 110, 169, nom, 8.6, couleur, "700", mono=True))
        s.append(t(x + 110, 190, role, 8, GRAY))
        s.append(t(x + 110, 213, "implémente Notificateur", 7.4, INK))
        s.append(arrow(P, x + 110, 142, 400, 115, couleur, 1.4, dash="5 4"))
        if i < 2:
            s.append(arrow(P, x + 220, 192, x + 250, 192, GRAY, 1.6))
            s.append(t(x + 235, 181, "délègue", 7.2, GRAY))
    s.append(box(35, 270, 730, 38, LIGHT, LIGHT, 0, 5))
    s.append(t(400, 294, "audit( horodate( console ) ) : l'ordre se lit dans la composition.", 8.8, NAVY, "600", mono=True))
    s.append(t(400, 330, "Chaque décorateur ajoute une responsabilité sans créer une sous-classe par combinaison.", 8.8, GRAY))
    sortie("".join(s), "decorateur")


def observateur():
    P, W, H = "ob", 800, 360
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 30, "Observateur : l'émetteur ne connaît pas ses abonnés", 14.5, NAVY, "700"))
    s.append(box(25, 125, 180, 100, WHITE, NAVY, 1.7))
    s.append(t(115, 150, "ServiceEmprunts", 9.6, NAVY, "700", mono=True))
    s.append(t(115, 171, "emprunter / rendre", 8, GRAY))
    s.append(t(115, 190, "constaterRetards", 8, GRAY))
    s.append(t(115, 209, "publie après l'écriture", 7.6, ORANGE, "600"))
    s.append(box(275, 115, 210, 120, WHITE, ORANGE, 1.9))
    s.append(t(380, 138, "BusEmprunts", 9.8, ORANGE, "700", mono=True))
    s.append(t(380, 158, "abonner(ecouteur)", 8, INK, mono=True))
    s.append(t(380, 176, "publier(evenement)", 8, INK, mono=True))
    s.append(t(380, 202, "EvenementEmprunt", 7.8, GRAY, mono=True))
    s.append(t(380, 219, "sealed interface", 7.4, GRAY))
    s.append(box(545, 60, 225, 70, WHITE, GREEN, 1.7))
    s.append(t(657, 84, "JournalEvenements", 8.8, GREEN, "700", mono=True))
    s.append(t(657, 103, "écrit une ligne", 8, GRAY))
    s.append(t(657, 120, "aucune décision métier", 7.4, GRAY))
    s.append(box(545, 210, 225, 70, WHITE, PURPLE, 1.7))
    s.append(t(657, 234, "NotificateurEvenements", 8.4, PURPLE, "700", mono=True))
    s.append(t(657, 253, "traduit en Notification", 8, GRAY))
    s.append(t(657, 270, "puis appelle le canal", 7.4, GRAY))
    s.append(arrow(P, 205, 175, 273, 175, NAVY, 1.7))
    s.append(arrow(P, 485, 160, 543, 105, GREEN, 1.5))
    s.append(arrow(P, 485, 195, 543, 238, PURPLE, 1.5))
    s.append(box(275, 278, 210, 44, WHITE, BLUE, 1.6))
    s.append(t(380, 305, "EcouteurEmprunt", 9, BLUE, "700", mono=True))
    s.append(t(115, 330, "Événements : ouverture, retour, retard.", 8.4, GRAY, anchor="start"))
    s.append(t(685, 330, "Un abonné peut être ajouté sans modifier le service.", 8.4, GRAY, anchor="end"))
    sortie("".join(s), "observateur")


def commande():
    P, W, H = "cm", 800, 370
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 30, "Commande : une action devient un objet", 14.5, NAVY, "700"))
    s.append(box(25, 120, 150, 90, WHITE, NAVY, 1.7))
    s.append(t(100, 145, "Client", 9.6, NAVY, "700"))
    s.append(t(100, 166, "choisit l'action", 8, GRAY))
    s.append(box(220, 110, 190, 110, WHITE, ORANGE, 1.9))
    s.append(t(315, 134, "JournalCommandes", 9.2, ORANGE, "700", mono=True))
    s.append(t(315, 155, "executer()", 8, INK, mono=True))
    s.append(t(315, 173, "annulerDerniere()", 8, INK, mono=True))
    s.append(t(315, 198, "pile d'historique", 7.8, GRAY))
    s.append(box(455, 65, 250, 90, WHITE, BLUE, 1.9))
    s.append(t(580, 89, "« interface » Commande", 9.2, BLUE, "700"))
    s.append(t(580, 111, "executer()", 8, INK, mono=True))
    s.append(t(580, 129, "annuler()", 8, INK, mono=True))
    s.append(t(580, 147, "description()", 7.8, INK, mono=True))
    s.append(box(455, 205, 145, 70, WHITE, GREEN, 1.6))
    s.append(t(527, 231, "CommandeEmprunter", 7.8, GREEN, "700", mono=True))
    s.append(t(527, 250, "retire à l'annulation", 7.4, GRAY))
    s.append(box(615, 205, 145, 70, WHITE, GREEN, 1.6))
    s.append(t(687, 231, "CommandeRendre", 7.8, GREEN, "700", mono=True))
    s.append(t(687, 250, "restaure l'instantané", 7.4, GRAY))
    s.append(box(455, 305, 305, 38, WHITE, PURPLE, 1.6))
    s.append(t(607, 329, "ServiceEmprunts", 8.8, PURPLE, "700", mono=True))
    s.append(arrow(P, 175, 165, 218, 165, NAVY, 1.7))
    s.append(arrow(P, 410, 165, 453, 120, BLUE, 1.6))
    s.append(arrow(P, 580, 157, 553, 203, GREEN, 1.5))
    s.append(arrow(P, 580, 157, 663, 203, GREEN, 1.5))
    s.append(arrow(P, 553, 277, 580, 303, PURPLE, 1.5))
    s.append(arrow(P, 663, 277, 636, 303, PURPLE, 1.5))
    s.append(t(400, 360, "L'invocateur ne sait pas ce que fait la commande ; la commande sait comment se défaire.", 8.8, GRAY))
    sortie("".join(s), "commande")


def etat():
    P, W, H = "et", 800, 350
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 30, "État : chaque état décide de la transition suivante", 14.5, NAVY, "700"))
    s.append(box(300, 130, 200, 76, WHITE, NAVY, 1.9))
    s.append(t(400, 153, "Emprunt", 10.4, NAVY, "700", mono=True))
    s.append(t(400, 174, "contexte : délègue à etat", 8, GRAY))
    s.append(t(400, 191, "constater() / rendre()", 7.8, INK, mono=True))
    s.append(box(55, 60, 180, 84, WHITE, BLUE, 1.8))
    s.append(t(145, 84, "EN_COURS", 10, BLUE, "700", mono=True))
    s.append(t(145, 105, "échéance non dépassée", 7.8, GRAY))
    s.append(t(145, 123, "retour → RENDU", 7.6, INK))
    s.append(box(565, 60, 180, 84, WHITE, RED, 1.8))
    s.append(t(655, 84, "EN_RETARD", 10, RED, "700", mono=True))
    s.append(t(655, 105, "date > échéance", 7.8, GRAY))
    s.append(t(655, 123, "retour → RENDU + €", 7.6, INK))
    s.append(box(310, 265, 180, 58, WHITE, GREEN, 1.8))
    s.append(t(400, 289, "RENDU", 10, GREEN, "700", mono=True))
    s.append(t(400, 308, "aucun second retour", 7.8, GRAY))
    s.append(arrow(P, 235, 128, 298, 155, RED, 1.6))
    s.append(t(258, 111, "constater", 7.4, RED))
    s.append(arrow(P, 300, 165, 235, 138, BLUE, 1.5, dash="5 4"))
    s.append(t(258, 176, "rendre", 7.4, BLUE))
    s.append(arrow(P, 500, 165, 565, 125, GREEN, 1.6))
    s.append(arrow(P, 500, 190, 490, 263, GREEN, 1.6))
    s.append(t(520, 235, "rendre", 7.4, GREEN))
    s.append(arrow(P, 655, 144, 490, 275, GREEN, 1.6))
    s.append(arrow(P, 145, 144, 310, 280, GREEN, 1.5, dash="5 4"))
    s.append(t(400, 345, "Le contexte ne contient ni switch ni chaîne d'états : il appelle l'objet courant.", 8.8, GRAY))
    sortie("".join(s), "etat")


def assemblage():
    P, W, H = "as", 800, 440
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Assemblage : la façade relie les patrons sans les exposer", 14.5, NAVY, "700"))
    s.append(box(300, 55, 200, 70, WHITE, NAVY, 1.9))
    s.append(t(400, 80, "BibliothequeFacade", 9.6, NAVY, "700", mono=True))
    s.append(t(400, 101, "emprunter / rendre / annuler", 7.8, GRAY))
    s.append(box(25, 170, 170, 80, WHITE, BLUE, 1.7))
    s.append(t(110, 194, "CatalogueEnMemoire", 8.4, BLUE, "700", mono=True))
    s.append(t(110, 214, "SourceLivres", 8, GRAY, mono=True))
    s.append(t(110, 232, "vérifie l'ISBN", 7.4, GRAY))
    s.append(box(220, 170, 170, 80, WHITE, ORANGE, 1.7))
    s.append(t(305, 194, "ChaineEmprunt", 8.8, ORANGE, "700", mono=True))
    s.append(t(305, 214, "membre → livre → limite", 7.6, GRAY))
    s.append(t(305, 232, "refuse avant d'écrire", 7.4, GRAY))
    s.append(box(415, 170, 170, 80, WHITE, PURPLE, 1.7))
    s.append(t(500, 194, "JournalCommandes", 8.4, PURPLE, "700", mono=True))
    s.append(t(500, 214, "CommandeEmprunter", 7.4, INK, mono=True))
    s.append(t(500, 232, "CommandeRendre", 7.4, INK, mono=True))
    s.append(box(610, 170, 165, 80, WHITE, GREEN, 1.7))
    s.append(t(692, 194, "ServiceEmprunts", 8.8, GREEN, "700", mono=True))
    s.append(t(692, 214, "écrit + publie", 7.6, GRAY))
    s.append(t(692, 232, "BusEmprunts", 7.4, INK, mono=True))
    s.append(box(80, 320, 260, 70, WHITE, RED, 1.7))
    s.append(t(210, 344, "Emprunts", 9, RED, "700", mono=True))
    s.append(t(210, 363, "l'état et les pénalités", 7.8, GRAY))
    s.append(box(460, 320, 260, 70, WHITE, AMBER, 1.7))
    s.append(t(590, 344, "JournalEvenements +", 8.4, AMBER, "700", mono=True))
    s.append(t(590, 363, "NotificateurEvenements", 8.4, AMBER, "700", mono=True))
    s.append(arrow(P, 400, 125, 110, 168, BLUE, 1.5))
    s.append(arrow(P, 400, 125, 305, 168, ORANGE, 1.5))
    s.append(arrow(P, 400, 125, 500, 168, PURPLE, 1.5))
    s.append(arrow(P, 400, 125, 692, 168, GREEN, 1.5))
    s.append(arrow(P, 305, 250, 210, 318, RED, 1.5))
    s.append(arrow(P, 692, 250, 590, 318, AMBER, 1.5))
    s.append(arrow(P, 585, 210, 600, 210, GREEN, 1.4))
    s.append(t(400, 425, "Un seul point d'entrée ; chaque patron reste responsable de son rôle.", 8.8, NAVY, "600"))
    sortie("".join(s), "assemblage")


if __name__ == "__main__":
    for fonction in (carte, strategie, builder, fabrique, adaptateur,
                     decorateur, observateur, commande, etat, assemblage):
        fonction()
