"""Génère les dix schémas SVG du tome Maven et Gradle avancés.

Usage (depuis livres/) : python sources-build/figures.py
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


def banc():
    P, W, H = "bn", 780, 360
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Du javac manuel au reactor : ce que le build calcule à votre place", 14.5, NAVY, "700"))
    s.append(box(20, 55, 235, 245, WHITE, RED, 1.7))
    s.append(t(137, 80, "javac seul", 11.5, RED, "700"))
    s.append(t(137, 100, "un module compilé hors contexte", 8.4, GRAY))
    for i, texte in enumerate([
            "javac application/*.java",
            "package domaine introuvable",
            "symbole Livre introuvable",
            "code de sortie 1",
            "aucun test, aucun jar"]):
        s.append(t(137, 128 + i * 30, texte, 8.4, INK if i == 0 else GRAY, "600" if i == 0 else "400", mono=(i == 0)))
    s.append(t(137, 282, "le classpath ne se devine pas", 8.4, RED, "600"))
    s.append(arrow(P, 262, 178, 296, 178, NAVY, 2.2))
    s.append(box(302, 55, 458, 245, WHITE, NAVY, 1.7))
    s.append(t(531, 80, "reactor Maven", 11.5, NAVY, "700"))
    s.append(t(531, 100, "un ordre déduit des dépendances", 8.4, GRAY))
    for i, (nom, nature) in enumerate([
            ("parent", "règles communes"),
            ("bom", "versions"),
            ("domaine", "modèle"),
            ("regles", "barème"),
            ("application", "services"),
            ("cli", "jar exécutable"),
            ("integration", "tests de bout en bout")]):
        y = 124 + i * 23
        s.append(box(330, y - 14, 120, 20, LIGHT, LIGHT, 0, 5))
        s.append(t(390, y, nom, 8.4, NAVY, "700"))
        s.append(t(468, y, nature, 8.0, GRAY, "400", "start"))
    s.append(t(W / 2, 330, "Un seul build versionné remplace des commandes locales non reproductibles.", 8.8, INK, "600"))
    sortie("\n".join(s), "banc")


def modules():
    P, W, H = "mo", 820, 470
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Six modules, un parent, un BOM", 14.5, NAVY, "700"))
    s.append(box(300, 48, 220, 52, WHITE, NAVY, 1.7))
    s.append(t(410, 70, "bibliotheque-build-parent", 9.2, NAVY, "700", mono=True))
    s.append(t(410, 86, "packaging pom · versions de plugins", 7.6, GRAY))
    s.append(box(40, 140, 190, 78, WHITE, BLUE, 1.7))
    s.append(t(135, 164, "bibliotheque-bom", 9.0, BLUE, "700", mono=True))
    s.append(t(135, 181, "JUnit BOM importé", 7.8, GRAY))
    s.append(t(135, 196, "commons-lang3 · modules", 7.8, GRAY))
    s.append(line(410, 100, 410, 128, GRAY, 1.4))
    s.append(line(135, 140, 135, 120, GRAY, 1.2, "4 3"))
    s.append(line(135, 120, 410, 120, GRAY, 1.2, "4 3"))
    s.append(line(410, 120, 410, 128, GRAY, 1.4))
    for i, (nom, role, couleur) in enumerate([
            ("bibliotheque-domaine", "Isbn, Livre, Catalogue", NAVY),
            ("bibliotheque-regles", "ReglesPret", ORANGE),
            ("bibliotheque-application", "ServiceEmprunt, Bilan", PURPLE),
            ("bibliotheque-cli", "Main, BuildInfo", GREEN)]):
        y = 140 + i * 72
        s.append(box(290, y, 240, 54, WHITE, couleur, 1.7))
        s.append(t(410, y + 22, nom, 8.8, couleur, "700", mono=True))
        s.append(t(410, y + 39, role, 7.6, GRAY))
        if i:
            s.append(arrow(P, 410, y - 18, 410, y - 1, NAVY, 1.8))
    s.append(box(585, 356, 200, 76, WHITE, AMBER, 1.7))
    s.append(t(685, 380, "bibliotheque-integration", 8.4, AMBER, "700", mono=True))
    s.append(t(685, 397, "ParcoursIT (Failsafe)", 7.8, GRAY))
    s.append(t(685, 412, "aucune classe de production", 7.4, GRAY))
    s.append(arrow(P, 530, 405, 582, 405, AMBER, 1.8))
    s.append(arrow(P, 230, 179, 287, 160, BLUE, 1.6, "5 5"))
    s.append(t(252, 132, "versions", 7.2, BLUE, "600"))
    s.append(t(W / 2, 450, "Le BOM ne contient aucune classe : il ne fait que fixer des versions.", 8.8, BLUE, "600"))
    sortie("\n".join(s), "modules")


def bom():
    P, W, H = "bo", 780, 400
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Un BOM importe un autre BOM et fixe les versions du projet", 14.5, NAVY, "700"))
    s.append(box(555, 38, 195, 62, WHITE, ORANGE, 1.7))
    s.append(t(652, 61, "org.junit:junit-bom", 8.8, ORANGE, "700", mono=True))
    s.append(t(652, 78, "5.11.4 · type pom · import", 7.6, GRAY))
    s.append(box(150, 50, 360, 120, WHITE, BLUE, 1.9))
    s.append(t(330, 74, "bibliotheque-bom 1.0.0", 10.2, BLUE, "700", mono=True))
    for i, texte in enumerate([
            "commons-lang3 3.17.0",
            "bibliotheque-domaine 1.0.0",
            "bibliotheque-regles 1.0.0",
            "bibliotheque-application 1.0.0"]):
        s.append(t(180, 96 + i * 17, texte, 8.0, INK, "400", "start", mono=True))
    s.append(arrow(P, 553, 74, 514, 90, ORANGE, 1.8))
    for i, (titre, detail, couleur) in enumerate([
            ("application", "compile sans version", PURPLE),
            ("cli", "runtime sans version", GREEN),
            ("consommateur", "BOM importé", AMBER),
            ("consommateur", "plateforme Gradle", BLUE)]):
        x = 25 + i * 188
        s.append(box(x, 235, 170, 62, WHITE, couleur, 1.6))
        s.append(t(x + 85, 258, titre, 9.0, couleur, "700"))
        s.append(t(x + 85, 276, detail, 7.4, GRAY))
        s.append(arrow(P, 330, 172, x + 85, 232, BLUE, 1.3, "4 4"))
    s.append(t(W / 2, 330, "Importer un BOM n'ajoute aucune dépendance : cela apporte des contraintes.", 9.0, BLUE, "600"))
    s.append(t(W / 2, 352, "Les consommateurs écrivent le groupe et l'artefact, jamais la version.", 8.6, INK))
    sortie("\n".join(s), "bom")


def profils():
    P, W, H = "pr", 800, 340
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Profils et filtrage : la même source, deux valeurs", 14.5, NAVY, "700"))
    s.append(box(20, 60, 210, 110, WHITE, NAVY, 1.7))
    s.append(t(125, 84, "build.properties", 9.0, NAVY, "700", mono=True))
    s.append(t(125, 108, "version=${project.version}", 7.8, INK, "400", mono=True))
    s.append(t(125, 126, "profil=${build.profil}", 7.8, INK, "400", mono=True))
    s.append(t(125, 152, "ressource source", 7.4, GRAY))
    s.append(arrow(P, 232, 115, 265, 90, NAVY, 1.8))
    s.append(arrow(P, 232, 145, 265, 185, ORANGE, 1.8))
    s.append(box(270, 52, 210, 78, WHITE, BLUE, 1.6))
    s.append(t(375, 74, "mvn package", 8.8, BLUE, "700", mono=True))
    s.append(t(375, 93, "profil dev", 8.0, INK))
    s.append(t(375, 110, "version=1.0.0 · profil=dev", 7.4, GRAY, mono=True))
    s.append(box(270, 155, 210, 78, WHITE, ORANGE, 1.6))
    s.append(t(375, 177, "mvn package -Pprod", 8.8, ORANGE, "700", mono=True))
    s.append(t(375, 196, "profil prod", 8.0, INK))
    s.append(t(375, 213, "version=1.0.0 · profil=prod", 7.4, GRAY, mono=True))
    s.append(arrow(P, 482, 91, 545, 120, BLUE, 1.8))
    s.append(arrow(P, 482, 194, 545, 160, ORANGE, 1.8))
    s.append(box(550, 90, 225, 100, WHITE, GREEN, 1.8))
    s.append(t(662, 115, "bibliotheque-cli.jar", 9.0, GREEN, "700", mono=True))
    s.append(t(662, 136, "date figée par outputTimestamp", 7.8, GRAY))
    s.append(t(662, 154, "tri des entrées stable", 7.8, GRAY))
    s.append(t(662, 172, "même SHA-256 à chaque build", 7.8, GREEN, "600"))
    s.append(t(W / 2, 278, "Le profil change le contenu ; l'horodatage fixe rend le contenant reproductible.", 8.8, INK, "600"))
    s.append(t(W / 2, 302, "Deux builds propres du module domaine donnent le même fichier de 7 145 octets.", 8.4, GRAY))
    sortie("\n".join(s), "profils")


def cycle():
    P, W, H = "cy", 900, 300
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Le cycle de vie Maven et les plugins du projet", 14.5, NAVY, "700"))
    phases = [
        ("validate", "enforcer", "Java 17 · Maven 3.9\nconvergence"),
        ("compile", "compiler", "release 17\nUTF-8"),
        ("test", "surefire", "32 tests\nunitaires"),
        ("package", "jar + shade", "jars\n+ jar exécutable"),
        ("verify", "failsafe + jacoco", "2 tests IT\n96,1 % lignes"),
        ("install", "install", "dépôt local\n~/.m2")]
    for i, (phase, plugin, detail) in enumerate(phases):
        x = 20 + i * 146
        s.append(box(x, 60, 130, 52, WHITE, NAVY, 1.7))
        s.append(t(x + 65, 82, phase, 9.0, NAVY, "700", mono=True))
        s.append(t(x + 65, 99, plugin, 7.4, GRAY))
        if i < len(phases) - 1:
            s.append(arrow(P, x + 132, 86, x + 143, 86, NAVY, 1.6))
        s.append(box(x + 8, 140, 114, 70, LIGHT, LIGHT, 0, 6))
        for k, ligne in enumerate(detail.split("\n")):
            s.append(t(x + 65, 164 + k * 15, ligne, 7.4, INK))
    s.append(t(W / 2, 250, "Chaque phase peut échouer : c'est une porte, pas une suite de suggestions.", 8.8, RED, "600"))
    s.append(t(W / 2, 272, "verify ajoute les tests d'intégration et le rapport de couverture ; install publie dans le dépôt local.", 8.2, GRAY))
    sortie("\n".join(s), "cycle")


def shade():
    P, W, H = "sh", 820, 320
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Ombrage : un jar qui contient ses dépendances", 14.5, NAVY, "700"))
    s.append(box(30, 55, 300, 170, WHITE, RED, 1.7))
    s.append(t(180, 80, "original-bibliotheque-cli.jar", 8.8, RED, "700", mono=True))
    for i, texte in enumerate(["6 012 octets", "14 entrées", "0 classe commons-lang3", "Main-Class : absent", "java -jar : échec"]):
        s.append(t(180, 108 + i * 22, texte, 8.4, INK if i < 3 else RED, "600" if i >= 3 else "400"))
    s.append(arrow(P, 335, 140, 470, 140, NAVY, 2.4))
    s.append(t(402, 126, "maven-shade-plugin", 8.0, NAVY, "600", mono=True))
    s.append(box(475, 55, 315, 170, WHITE, GREEN, 1.8))
    s.append(t(632, 80, "bibliotheque-cli.jar", 8.8, GREEN, "700", mono=True))
    for i, texte in enumerate(["693 640 octets", "459 entrées", "413 entrées commons-lang3", "Main-Class : ...cli.Main", "java -jar : parcours complet"]):
        s.append(t(632, 108 + i * 22, texte, 8.4, INK if i < 3 else GREEN, "600" if i >= 3 else "400"))
    s.append(t(W / 2, 265, "Le jar d'origine est conservé pour l'inspection et la publication du modèle réduit.", 8.6, GRAY))
    s.append(t(W / 2, 287, "L'ombrage copie les classes : il faut suivre les licences et les mises à jour des dépendances.", 8.4, ORANGE, "600"))
    sortie("\n".join(s), "shade")


def gradle():
    P, W, H = "gr", 820, 390
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Gradle : wrapper, catalogue et projets nommés", 14.5, NAVY, "700"))
    for i, (titre, detail, couleur) in enumerate([
            ("wrapper", "Gradle 9.5.0", GREEN),
            ("settings.gradle", "include + projectDir", NAVY),
            ("libs.versions.toml", "junit 5.11.4 · commons 3.17.0", BLUE)]):
        x = 25 + i * 265
        s.append(box(x, 50, 245, 66, WHITE, couleur, 1.7))
        s.append(t(x + 122, 74, titre, 9.0, couleur, "700", mono=True))
        s.append(t(x + 122, 96, detail, 7.6, GRAY, mono=True))
    s.append(t(135 + 265, 140, "même arborescence de coordonnées que Maven", 8.0, GRAY))
    for i, nom in enumerate(["application", "bom", "cli", "domaine", "integration", "regles"]):
        x = 25 + i * 130
        s.append(box(x, 165, 118, 46, WHITE, NAVY, 1.5))
        s.append(t(x + 59, 193, nom, 7.8, NAVY, "700", mono=True))
    s.append(box(270, 245, 280, 80, WHITE, BLUE, 1.8))
    s.append(t(410, 271, "bibliotheque-bom (java-platform)", 8.4, BLUE, "700", mono=True))
    s.append(t(410, 291, "contraintes : commons, modules, junit-bom", 7.4, GRAY))
    s.append(t(410, 308, "publiée comme POM Maven", 7.4, GRAY))
    s.append(arrow(P, 410, 213, 410, 242, BLUE, 1.7))
    s.append(t(W / 2, 358, "Un seul ./gradlew build compile, teste, archive et prépare la distribution.", 8.8, NAVY, "600"))
    sortie("\n".join(s), "publication-detail")


def publication():
    P, W, H = "pu", 820, 380
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Publier, puis consommer : deux dépôts locaux", 14.5, NAVY, "700"))
    s.append(box(295, 50, 230, 68, WHITE, GREEN, 1.8))
    s.append(t(410, 76, "mvn install · gw publish", 8.6, GREEN, "700", mono=True))
    s.append(t(410, 96, "5 coordonnées + métadonnées", 7.4, GRAY))
    s.append(arrow(P, 380, 120, 240, 170, GREEN, 1.8))
    s.append(arrow(P, 440, 120, 580, 170, BLUE, 1.8))
    s.append(box(30, 175, 300, 95, WHITE, GREEN, 1.6))
    s.append(t(180, 200, "~/.m2/repository", 9.0, GREEN, "700", mono=True))
    s.append(t(180, 221, "bibliotheque-bom", 8.0, GRAY, mono=True))
    s.append(t(180, 238, "bibliotheque-application", 8.0, GRAY, mono=True))
    s.append(t(180, 255, "bibliotheque-cli", 8.0, GRAY, mono=True))
    s.append(box(490, 175, 300, 95, WHITE, BLUE, 1.6))
    s.append(t(640, 200, "build/repo-gradle", 9.0, BLUE, "700", mono=True))
    s.append(t(640, 221, "POM + .module + checksums", 8.0, GRAY))
    s.append(t(640, 238, "générés par maven-publish", 8.0, GRAY))
    s.append(t(640, 255, "5 coordonnées bibliotheque-*", 8.0, GRAY))
    s.append(box(100, 300, 280, 55, WHITE, ORANGE, 1.6))
    s.append(t(240, 324, "consommateur Maven", 9.0, ORANGE, "700"))
    s.append(t(240, 342, "import du BOM · aucune version", 7.6, GRAY))
    s.append(box(440, 300, 280, 55, WHITE, PURPLE, 1.6))
    s.append(t(580, 324, "consommateur Gradle", 9.0, PURPLE, "700"))
    s.append(t(580, 342, "platform(...) · aucune version", 7.6, GRAY))
    s.append(arrow(P, 180, 272, 240, 297, GREEN, 1.5))
    s.append(arrow(P, 640, 272, 580, 297, BLUE, 1.5))
    sortie("\n".join(s), "publication")


def consommateurs():
    P, W, H = "cs", 800, 340
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "Le consommateur est le vrai test de la publication", 14.5, NAVY, "700"))
    s.append(box(285, 45, 230, 58, WHITE, BLUE, 1.7))
    s.append(t(400, 68, "bibliotheque-bom 1.0.0", 8.8, BLUE, "700", mono=True))
    s.append(t(400, 86, "contraintes seulement", 7.6, GRAY))
    s.append(arrow(P, 360, 105, 240, 160, BLUE, 1.6))
    s.append(arrow(P, 440, 105, 560, 160, BLUE, 1.6))
    s.append(box(50, 165, 300, 130, WHITE, ORANGE, 1.8))
    s.append(t(200, 192, "Maven", 10.0, ORANGE, "700"))
    for i, texte in enumerate([
            "import du BOM dans dependencyManagement",
            "bibliotheque-application sans version",
            "junit-jupiter sans version",
            "mvn test : 1 test vert",
            "arbre : 1.0.0 et 5.11.4"]):
        s.append(t(72, 215 + i * 16, texte, 7.4, INK, "400", "start"))
    s.append(box(450, 165, 300, 130, WHITE, PURPLE, 1.8))
    s.append(t(600, 192, "Gradle", 10.0, PURPLE, "700"))
    for i, texte in enumerate([
            "platform('...:bibliotheque-bom:1.0.0')",
            "implementation sans version",
            "testImplementation junit-jupiter",
            "cleanTest test : 1 test vert",
            "dependencyInsight : 1.0.0"]):
        s.append(t(472, 215 + i * 16, texte, 7.4, INK, "400", "start"))
    s.append(t(W / 2, 320, "Deux builds indépendants prouvent que les métadonnées publiées suffisent.", 8.8, NAVY, "600"))
    sortie("\n".join(s), "consommateurs")


def porte():
    P, W, H = "po", 800, 360
    s = [entete(W, H, P), box(0, 0, W, H, PAPER, PAPER, 0)]
    s.append(t(W / 2, 28, "La porte finale : quatre preuves indépendantes", 14.5, NAVY, "700"))
    preuves = [
        ("Maven", "34 tests", "96,1 % lignes", GREEN),
        ("Gradle", "34 tests", "build complet", BLUE),
        ("Reproductible", "2 × 2 hashes", "identiques", ORANGE),
        ("Consommateurs", "2 tests", "Maven + Gradle", PURPLE)]
    for i, (titre, valeur, detail, couleur) in enumerate(preuves):
        x = 25 + i * 190
        s.append(box(x, 55, 175, 95, WHITE, couleur, 1.7))
        s.append(t(x + 87, 80, titre, 9.6, couleur, "700"))
        s.append(t(x + 87, 104, valeur, 11.0, INK, "700"))
        s.append(t(x + 87, 126, detail, 7.6, GRAY))
        s.append(arrow(P, x + 87, 153, 400, 215, couleur, 1.6))
    s.append(box(280, 220, 240, 72, WHITE, NAVY, 2.0))
    s.append(t(400, 249, "porte de build", 11.0, NAVY, "700"))
    s.append(t(400, 270, "tout échoue si une preuve manque", 7.6, GRAY))
    s.append(t(W / 2, 330, "Le même code est construit par deux outils et consommé par deux projets indépendants.", 8.8, INK, "600"))
    sortie("\n".join(s), "porte")


if __name__ == "__main__":
    banc()
    modules()
    bom()
    profils()
    cycle()
    shade()
    gradle()
    publication()
    consommateurs()
    porte()
