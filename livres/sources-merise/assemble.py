"""Assemble le tome Merise : remplace les marqueurs par les commandes exécutées, leurs sorties et les diagrammes.

Usage (depuis livres/) : python sources-merise/assemble.py sources-merise/merise.src.md merise.md

@@cmd chNN/nom@@                  les commandes de chapitres/chNN/nom.sh, puis leur sortie réelle
@@sh chNN/nom@@                   les commandes seules
@@out chNN/nom@@                  la sortie seule
@@file LANG chemin@@              un fichier entier de code/bibliotheque-merise
@@frag LANG chemin|DEBUT|FIN@@    de la 1re ligne contenant DEBUT à celle contenant FIN (exclue) ;
                                  FIN=EOF -> fin du fichier ; « \\n » = ligne suivante
@@uml nom|Légende@@               code/bibliotheque-merise/diagrammes/nom.puml, rendu en SVG par PlantUML
                                  (plantuml-1.2026.10.jar, de Maven Central, rangé dans ~/.m2)

Les sorties viennent de code/bibliotheque-merise/sorties, écrites par executer.py :
lancer executer.py avant d'assembler. Les lignes « # @cache » des scripts ne sont pas imprimées.
"""
import pathlib
import re
import subprocess
import sys
import textwrap

ICI = pathlib.Path(__file__).resolve().parent
PROJET = ICI.parent / "code" / "bibliotheque-merise"
DIAGRAMMES = PROJET / "diagrammes"
SVG = ICI / "svg"
JAVA_EXE = r"C:\Program Files\Java\jdk-17\bin\java.exe"
PLANTUML = (pathlib.Path.home() / ".m2/repository/net/sourceforge/plantuml/plantuml/1.2026.10"
            / "plantuml-1.2026.10.jar")


def lire(p):
    assert p.exists(), p
    return p.read_text(encoding="utf-8").rstrip()


def commandes(nom):
    lignes = [l for l in lire(PROJET / "chapitres" / f"{nom}.sh").splitlines()
              if not l.rstrip().endswith("# @cache")]
    return "\n".join(lignes).strip()


def sortie(nom):
    texte = lire(PROJET / "sorties" / f"{nom}.txt")
    while "\n\n\n" in texte:
        texte = texte.replace("\n\n\n", "\n\n")
    return texte if texte.strip() else "(aucune sortie)"


def bloc_sh(nom):
    return f"```bash\n{commandes(nom)}\n```"


def bloc_out(nom):
    return f'<p class="res">Résultat</p>\n\n```text\n{sortie(nom)}\n```'


def fichier(m):
    lang, chemin = m.group(1), m.group(2)
    return f"```{lang}\n{lire(PROJET / chemin)}\n```"


def fragment(m):
    lang, spec = m.group(1), m.group(2)
    path, debut, fin = spec.split("|")
    lignes = lire(PROJET / path).splitlines()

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
    return f"```{lang}\n" + textwrap.dedent("\n".join(bloc)) + "\n```"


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
src = re.sub(r"@@cmd (.+?)@@", lambda m: bloc_sh(m.group(1)) + "\n\n" + bloc_out(m.group(1)), src)
src = re.sub(r"@@sh (.+?)@@", lambda m: bloc_sh(m.group(1)), src)
src = re.sub(r"@@out (.+?)@@", lambda m: bloc_out(m.group(1)), src)
src = re.sub(r"@@file (\w+) (.+?)@@", fichier, src)
src = re.sub(r"@@frag (\w+) (.+?)@@", fragment, src)
assert "@@" not in src, "marqueur non remplacé"
pathlib.Path(sys.argv[2]).write_text(src, encoding="utf-8")
print("assemblé :", sys.argv[2])
