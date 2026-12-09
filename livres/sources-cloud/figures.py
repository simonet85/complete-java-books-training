"""Génère les sept schémas SVG du tome Cloud avec LocalStack.

Usage (depuis livres/) : python sources-cloud/figures.py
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


def banc():
    P, W, H = "cl", 780, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 30, "Un seul point d'entrée : http://127.0.0.1:4566", 14.5, NAVY, "700"))
    s.append(box(250, 50, 280, 46, NAVY, NAVY, 0, 8))
    s.append(t(390, 79, "LocalStack 4.9.2 · eu-west-3", 12, WHITE, "600"))
    services = [("S3", "objets, versions", BLUE), ("SQS", "files, DLQ", ORANGE),
                ("DynamoDB", "tables, index", PURPLE), ("Lambda", "java17", GREEN),
                ("IAM", "rôles, politiques", RED), ("STS", "identité", GRAY),
                ("CloudWatch", "journaux", AMBER)]
    for i, (nom, sous, coul) in enumerate(services):
        x = 30 + (i % 4) * 185
        y = 150 + (i // 4) * 100
        s.append(box(x, y, 165, 72, WHITE, coul, 1.7))
        s.append(t(x + 82, y + 28, nom, 12.5, coul, "700"))
        s.append(t(x + 82, y + 50, sous, 9.2, GRAY))
        s.append(line(x + 82, 96 if y == 150 else 250, x + 82, y, coul, 1.2, "4 3"))
    s.append(box(30, 330, 720, 30, LIGHT, LIGHT, 0, 5))
    s.append(t(390, 350, "Le client Java signe en test/test ; le compte est 000000000000", 9.5, NAVY, "600"))
    sortie("".join(s), "banc")


def s3():
    P, W, H = "s3", 780, 360
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "S3 : le bucket versionné et ses trois lectures", 14.5, NAVY, "700"))
    s.append(box(40, 60, 210, 120, WHITE, BLUE, 1.8))
    s.append(t(145, 88, "bibliotheque-cloud", 12, BLUE, "700", mono=True))
    s.append(t(145, 112, "livres/…  (60 objets)", 9.5, INK))
    s.append(t(145, 132, "retours/…  (dépôts)", 9.5, INK))
    s.append(t(145, 152, "exports/…  (publication)", 9.5, INK))
    s.append(box(300, 60, 210, 120, WHITE, PURPLE, 1.8))
    s.append(t(405, 88, "versioning", 12, PURPLE, "700"))
    s.append(t(405, 112, "édition 1 → 2 → 3", 9.5, INK))
    s.append(t(405, 132, "VersionId par écriture", 9.5, GRAY))
    s.append(t(405, 152, "historique conservé", 9.5, GRAY))
    s.append(box(560, 60, 190, 120, WHITE, GREEN, 1.8))
    s.append(t(655, 88, "URL présignée", 12, GREEN, "700"))
    s.append(t(655, 112, "GET sans identité", 9.5, INK))
    s.append(t(655, 132, "60 s : 200", 9.5, GREEN))
    s.append(t(655, 152, "expirée : 403", 9.5, RED))
    s.append(arrow(P, 250, 108, 300, 108, PURPLE, 2))
    s.append(t(275, 100, "écrit", 8.5, PURPLE))
    s.append(arrow(P, 510, 108, 560, 108, GREEN, 2))
    s.append(t(535, 100, "signe", 8.5, GREEN))
    s.append(box(40, 220, 700, 100, WHITE, NAVY, 1.6))
    s.append(t(390, 246, "Métadonnées posées à l'écriture", 11.5, NAVY, "700"))
    s.append(t(390, 270, "genre=fantasy · annee=2018 · source=bibliotheque", 10, INK, mono=True))
    s.append(t(390, 296, "head-object les rend ; list-objects-v2 énumère les clés et les tailles", 9.5, GRAY))
    sortie("".join(s), "s3")


def dynamo():
    P, W, H = "dy", 780, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "DynamoDB : clé composite, index et verrou", 14.5, NAVY, "700"))
    s.append(box(40, 60, 430, 150, WHITE, PURPLE, 1.8))
    s.append(t(255, 86, "bibliotheque_livres", 12, PURPLE, "700", mono=True))
    s.append(box(60, 104, 140, 80, LIGHT, PURPLE, 1.4))
    s.append(t(130, 128, "PK genre (S)", 10.5, PURPLE, "700"))
    s.append(t(130, 148, "Fantasy", 9.5, INK, mono=True))
    s.append(t(130, 166, "Roman…", 9.5, GRAY, mono=True))
    s.append(box(210, 104, 240, 80, LIGHT, PURPLE, 1.4))
    s.append(t(330, 128, "SK isbn (S)", 10.5, PURPLE, "700"))
    s.append(t(330, 148, "9780000000042", 9.5, INK, mono=True))
    s.append(t(330, 166, "titre, auteur, annee, version", 8.5, GRAY))
    s.append(box(500, 60, 240, 150, WHITE, GREEN, 1.8))
    s.append(t(620, 86, "GSI par_annee", 12, GREEN, "700"))
    s.append(t(620, 112, "PK annee (N)", 9.5, INK))
    s.append(t(620, 132, "SK isbn (S)", 9.5, INK))
    s.append(t(620, 154, "projection ALL", 9.5, GRAY))
    s.append(t(620, 176, "année → livres", 9.5, GRAY))
    s.append(arrow(P, 470, 135, 500, 135, GREEN, 2))
    s.append(box(40, 240, 700, 100, WHITE, NAVY, 1.6))
    s.append(t(390, 266, "Écrire sans écraser", 11.5, NAVY, "700"))
    s.append(t(390, 290, "attribute_not_exists(isbn)            → doublon refusé", 9.5, INK, mono=True))
    s.append(t(390, 312, "version = 1 puis update conditionnel → rejeu refusé", 9.5, INK, mono=True))
    s.append(t(390, 334, "TransactWriteItems : les deux écritures, ou aucune", 9.5, GRAY))
    sortie("".join(s), "dynamo")


def files():
    P, W, H = "sq", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "SQS : production, visibilité, lettre morte", 14.5, NAVY, "700"))
    s.append(box(30, 70, 140, 70, WHITE, BLUE, 1.8))
    s.append(t(100, 98, "Producteur", 11.5, BLUE, "700"))
    s.append(t(100, 120, "SendMessage", 8.5, GRAY, mono=True))
    s.append(box(230, 70, 250, 70, WHITE, ORANGE, 1.8))
    s.append(t(355, 96, "emprunts-file", 11.5, ORANGE, "700", mono=True))
    s.append(t(355, 118, "visibilité 30 s · maxReceiveCount 2", 8.5, GRAY))
    s.append(box(540, 70, 200, 70, WHITE, GREEN, 1.8))
    s.append(t(640, 98, "Consommateur", 11.5, GREEN, "700"))
    s.append(t(640, 120, "Receive + Delete", 8.5, GRAY, mono=True))
    s.append(arrow(P, 170, 105, 230, 105, ORANGE, 2))
    s.append(t(200, 96, "envoie", 8.5, ORANGE))
    s.append(arrow(P, 480, 105, 540, 105, GREEN, 2))
    s.append(t(510, 96, "lit", 8.5, GREEN))
    s.append(arrow(P, 540, 130, 480, 130, GRAY, 1.5, "4 3"))
    s.append(t(510, 145, "supprime", 8.5, GRAY))
    s.append(box(230, 190, 250, 70, WHITE, RED, 1.8, dash="5 4"))
    s.append(t(355, 216, "emprunts-dlq", 11.5, RED, "700", mono=True))
    s.append(t(355, 238, "après deux échecs", 8.5, GRAY))
    s.append(arrow(P, 355, 140, 355, 190, RED, 2, "5 3"))
    s.append(t(430, 172, "redrive", 8.5, RED))
    s.append(box(30, 300, 340, 70, WHITE, NAVY, 1.5))
    s.append(t(200, 326, "Fenêtre de visibilité", 10.5, NAVY, "700"))
    s.append(t(200, 348, "1re lecture 1 · immédiate 0 · après 2,5 s 1", 8.8, INK, mono=True))
    s.append(box(410, 300, 340, 70, WHITE, PURPLE, 1.5))
    s.append(t(580, 326, "FIFO et déduplication", 10.5, PURPLE, "700"))
    s.append(t(580, 348, "même MessageDeduplicationId → 1 message", 8.8, INK, mono=True))
    sortie("".join(s), "files")


def lambdas():
    P, W, H = "lm", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Lambda : le zip, la source d'événements, le journal", 14.5, NAVY, "700"))
    s.append(box(30, 60, 250, 140, WHITE, ORANGE, 1.8))
    s.append(t(155, 86, "fonction-retour.zip", 11, ORANGE, "700", mono=True))
    s.append(line(50, 100, 260, 100, ORANGE, 1))
    s.append(t(155, 124, "lib/fonction-retour.jar", 9.5, INK, mono=True))
    s.append(t(155, 146, "META-INF/…", 9, GRAY, mono=True))
    s.append(t(155, 172, "fr.exemple…FonctionRetour", 8.8, GRAY, mono=True))
    s.append(t(155, 190, "::handleRequest", 8.8, GRAY, mono=True))
    s.append(box(330, 60, 180, 70, WHITE, PURPLE, 1.8))
    s.append(t(420, 86, "S3 code/…zip", 11, PURPLE, "700", mono=True))
    s.append(t(420, 108, "dépôt du code", 8.8, GRAY))
    s.append(box(560, 60, 190, 70, WHITE, GREEN, 1.8))
    s.append(t(655, 86, "bibliotheque-retours", 10.5, GREEN, "700"))
    s.append(t(655, 108, "java17 · 1024 Mo · 60 s", 8.8, GRAY))
    s.append(arrow(P, 280, 95, 330, 95, PURPLE, 2))
    s.append(arrow(P, 510, 95, 560, 95, GREEN, 2))
    s.append(box(30, 230, 340, 120, WHITE, BLUE, 1.6))
    s.append(t(200, 256, "Déclencheur SQS", 11, BLUE, "700"))
    s.append(t(200, 280, "emprunts-file → fonction", 9.3, INK))
    s.append(t(200, 302, "batch size 1", 9.3, GRAY, mono=True))
    s.append(t(200, 324, "2026-12-09T13:39:34Z  traite E-900", 8.7, INK, mono=True))
    s.append(t(200, 342, "deja traite E-900", 8.7, RED, mono=True))
    s.append(box(410, 230, 340, 120, WHITE, NAVY, 1.6))
    s.append(t(580, 256, "CloudWatch Logs", 11, NAVY, "700"))
    s.append(t(580, 280, "/aws/lambda/bibliotheque-retours", 8.8, INK, mono=True))
    s.append(t(580, 304, "START · traite … · fin : {…}", 8.8, GRAY, mono=True))
    s.append(t(580, 326, "END · REPORT Duration …", 8.8, GRAY, mono=True))
    s.append(arrow(P, 370, 290, 410, 290, NAVY, 2))
    s.append(t(390, 280, "écrit", 8.5, NAVY))
    s.append(t(W / 2, 380, "Le handler ignore le TestEvent de S3 et traite les messages SQS.", 9.5, NAVY, "600"))
    sortie("".join(s), "lambda")


def iam():
    P, W, H = "ia", 780, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "IAM : deux identités, deux besoins", 14.5, NAVY, "700"))
    s.append(box(30, 60, 340, 160, WHITE, GREEN, 1.8))
    s.append(t(200, 86, "Rôle bibliotheque-lambda", 11.5, GREEN, "700"))
    s.append(t(200, 112, "confiance : lambda.amazonaws.com", 9, GRAY))
    s.append(t(200, 138, "s3:GetObject  retours/*", 9.2, INK, mono=True))
    s.append(t(200, 160, "dynamodb:UpdateItem/GetItem", 9.2, INK, mono=True))
    s.append(t(200, 182, "logs:CreateLogStream/PutLogEvents", 9.2, INK, mono=True))
    s.append(t(200, 204, "aucune action « * »", 9.2, NAVY, "600"))
    s.append(box(410, 60, 340, 160, WHITE, RED, 1.8))
    s.append(t(580, 86, "Utilisateur ci-publication", 11.5, RED, "700"))
    s.append(t(580, 112, "s3:PutObject  exports/*", 9.2, INK, mono=True))
    s.append(t(580, 134, "Deny s3:DeleteObject  *", 9.2, RED, mono=True))
    s.append(t(580, 158, "clé stockée dans target/", 9, GRAY))
    s.append(t(580, 180, "secret jamais imprimé", 9, GRAY))
    s.append(t(580, 204, "LocalStack Community : non appliqué", 9.2, ORANGE, "600"))
    s.append(box(30, 260, 720, 80, WHITE, NAVY, 1.5))
    s.append(t(390, 286, "Moindre privilège", 11, NAVY, "700"))
    s.append(t(390, 310, "Une ressource précise, des verbes précis, un Deny explicite.", 9.5, INK))
    s.append(t(390, 330, "La structure se vérifie ; l'application réelle demande un compte AWS.", 9, GRAY))
    sortie("".join(s), "iam")


def chaine():
    P, W, H = "ch", 780, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La chaîne : déposer un retour, mettre à jour l'emprunt", 14.5, NAVY, "700"))
    etapes = [("S3", "retours/E-900.json", BLUE), ("SQS", "emprunts-file", ORANGE),
              ("Lambda", "traite E-900", GREEN), ("DynamoDB", "RETOURNE, traitements=1", PURPLE)]
    for i, (nom, sous, coul) in enumerate(etapes):
        x = 25 + i * 190
        s.append(box(x, 80, 160, 76, WHITE, coul, 1.8))
        s.append(t(x + 80, 106, nom, 12, coul, "700"))
        s.append(t(x + 80, 130, sous, 8.6, INK, mono=True))
        if i < 3:
            s.append(arrow(P, x + 160, 118, x + 190, 118, coul, 2))
            s.append(t(x + 175, 72, ["notification", "déclencheur", "appel"][i], 7.2, GRAY))
    s.append(box(30, 210, 720, 90, WHITE, RED, 1.5))
    s.append(t(390, 236, "Le rejeu ne double pas le traitement", 11, RED, "700"))
    s.append(t(390, 260, "condition : attribute_exists(empruntId) AND attribute_not_exists(traiteLe)", 8.8, INK, mono=True))
    s.append(t(390, 282, "même dépôt → traitements reste 1 ; journal « deja traite E-900 »", 8.8, GRAY))
    s.append(t(390, 332, "Le dépôt S3 est l'événement ; la file absorbe les pannes ;", 9.5, NAVY, "600"))
    s.append(t(390, 352, "la fonction applique la règle ; DynamoDB garde la preuve.", 9.5, NAVY, "600"))
    sortie("".join(s), "chaine")


if __name__ == "__main__":
    banc()
    s3()
    dynamo()
    files()
    lambdas()
    iam()
    chaine()
