"""Assemble le tome UML : remplace les marqueurs du gabarit par le code testé et les diagrammes.

Usage (depuis livres/) : python sources-uml/assemble.py sources-uml/uml.src.md uml.md

@@file LANG RACINE:chemin@@            fichier entier, sans package ni imports
@@frag LANG RACINE:chemin|DEBUT|FIN@@  de la 1re ligne contenant DEBUT à celle contenant FIN (exclue) ;
                                       FIN=EOF -> fin du fichier ; « \\n » = ligne suivante
@@uml nom|Légende@@                    diagrammes/nom.puml rendu en SVG par PlantUML
"""
import pathlib
import re
import subprocess
import sys

ICI = pathlib.Path(__file__).resolve().parent
RACINES = {
    "UML": ICI.parent / "code" / "bibliotheque-uml",
    "QUARKUS": ICI.parent / "code" / "bibliotheque-quarkus",
}
JAVA = "src/main/java/fr/exemple/bibliotheque/"
TEST = "src/test/java/fr/exemple/bibliotheque/"
DIAGRAMMES = ICI / "diagrammes"
SVG = DIAGRAMMES / "svg"
JAVA_EXE = r"C:\Program Files\Java\jdk-17\bin\java.exe"
PLANTUML = pathlib.Path.home() / ".vscode/extensions/jebbs.plantuml-2.18.1/plantuml.jar"


def chemin(spec):
    racine, rel = spec.split(":", 1)
    rel = rel.replace("JAVA/", JAVA).replace("TEST/", TEST)
    p = RACINES[racine] / rel
    assert p.exists(), p
    return p


def sans_entete(texte):
    lignes = [l for l in texte.splitlines() if not re.match(r"^(package|import) ", l)]
    while lignes and not lignes[0].strip():
        lignes.pop(0)
    return "\n".join(lignes).rstrip()


def fichier(m):
    lang, spec = m.group(1), m.group(2)
    return f"```{lang}\n{sans_entete(chemin(spec).read_text(encoding='utf-8'))}\n```"


def fragment(m):
    lang, spec = m.group(1), m.group(2)
    path, debut, fin = spec.split("|")
    lignes = chemin(path).read_text(encoding="utf-8").splitlines()

    def trouve(motif, depart):
        parts = [p for p in motif.split("\\n") if p]
        for k in range(depart, len(lignes) - len(parts) + 1):
            if all(parts[t] in lignes[k + t] for t in range(len(parts))):
                return k
        raise AssertionError(f"{path}: motif introuvable {motif!r}")

    i = trouve(debut, 0)
    j = len(lignes) if fin == "EOF" else trouve(fin, i + 1)
    bloc = lignes[i:j]
    while bloc and not bloc[-1].strip():
        bloc.pop()
    marge = min(len(l) - len(l.lstrip()) for l in bloc if l.strip())
    bloc = [l[marge:] for l in bloc]
    return f"```{lang}\n" + "\n".join(bloc) + "\n```"


def rendre_diagrammes():
    SVG.mkdir(exist_ok=True)
    sources = sorted(DIAGRAMMES.glob("*.puml"))
    r = subprocess.run([JAVA_EXE, "-jar", str(PLANTUML), "-charset", "UTF-8", "-Playout=smetana",
                        "-tsvg", "-o", str(SVG), *map(str, sources)], capture_output=True, text=True)
    assert r.returncode == 0, r.stdout + r.stderr


def diagramme(m):
    nom, legende = m.group(1).split("|", 1)
    svg = (SVG / f"{nom}.svg").read_text(encoding="utf-8", errors="replace")
    svg = re.sub(r"^<\?xml[^>]*\?>", "", svg)
    assert "Syntax Error" not in svg, f"{nom}.puml : erreur de syntaxe PlantUML"
    # taille libre : la CSS limite la largeur à la page en gardant les proportions
    svg = re.sub(r' style="width:[^"]*"', "", svg, count=1)
    svg = re.sub(r' height="[^"]*px"', "", svg, count=1)
    svg = svg.replace(' preserveAspectRatio="none"', "", 1)
    return f'<figure class="uml">{svg}<figcaption>{legende}</figcaption></figure>'


src = pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
rendre_diagrammes()
src = re.sub(r"@@uml (.+?)@@", diagramme, src)
src = re.sub(r"@@file (\w+) (.+?)@@", fichier, src)
src = re.sub(r"@@frag (\w+) (.+?)@@", fragment, src)
assert "@@" not in src, "marqueur non remplacé"
pathlib.Path(sys.argv[2]).write_text(src, encoding="utf-8")
print("assemblé :", sys.argv[2])
