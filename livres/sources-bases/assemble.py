"""Assemble le tome Bases de données avancées : commandes exécutées, sorties réelles et extraits.

Usage (depuis livres/) :
    python sources-bases/assemble.py sources-bases/bases.src.md bases.md

@@cmd chNN/nom@@                  les commandes de chapitres/chNN/nom.sh, puis leur sortie réelle
@@sh chNN/nom@@                   les commandes seules
@@out chNN/nom@@                  la sortie seule
@@file LANG chemin@@              un fichier entier de code/bibliotheque-bases
@@frag LANG chemin|DEBUT|FIN@@    de la 1re ligne contenant DEBUT à celle contenant FIN (exclue) ;
                                  FIN=EOF -> fin du fichier ; « \\n » = ligne suivante
@@fig nom|Légende@@               la figure sources-bases/figures/nom.svg, avec sa légende

Les sorties viennent de code/bibliotheque-bases/sorties, écrites par executer.py.
"""
import pathlib
import re
import sys
import textwrap

ICI = pathlib.Path(__file__).resolve().parent
PROJET = ICI.parent / "code" / "bibliotheque-bases"
FIGURES = ICI / "figures"
BASES = (
    PROJET,
    PROJET / "src/main/java",
    PROJET / "src/test/java",
    PROJET / "src/main/resources",
    PROJET / "sql",
    PROJET / "chapitres",
    PROJET / "outils",
)


def lire(p):
    assert p.exists(), p
    return p.read_text(encoding="utf-8").replace("\r\n", "\n").rstrip()


def source(chemin):
    for base in BASES:
        p = base / chemin
        if p.exists():
            return p
    raise AssertionError(f"source introuvable : {chemin}")


def commandes(nom):
    return lire(PROJET / "chapitres" / f"{nom}.sh").strip()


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
    return f"```{lang}\n{lire(source(chemin))}\n```"


def fragment(m):
    lang, spec = m.group(1), m.group(2)
    path, debut, fin = spec.split("|")
    lignes = lire(source(path)).splitlines()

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


def figure(m):
    nom, legende = m.group(1).split("|", 1)
    svg = lire(FIGURES / f"{nom}.svg")
    return f'<figure class="schema">\n{svg}\n<figcaption>{legende}</figcaption>\n</figure>'


def motif(nom, groupes=1):
    corps = r"(.+?)" if groupes == 1 else r"(\w+) (.+?)"
    return re.compile(rf"^[ \t]*@@{nom} {corps}@@[ \t]*$", re.MULTILINE)


src = pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
src = motif("cmd").sub(lambda m: bloc_sh(m.group(1)) + "\n\n" + bloc_out(m.group(1)), src)
src = motif("sh").sub(lambda m: bloc_sh(m.group(1)), src)
src = motif("out").sub(lambda m: bloc_out(m.group(1)), src)
src = motif("file", 2).sub(fichier, src)
src = motif("frag", 2).sub(fragment, src)
src = re.sub(r"^[ \t]*@@fig (.+?)@@[ \t]*$", figure, src, flags=re.MULTILINE)
assert not re.search(r"^[ \t]*@@(?:cmd|sh|out|file|frag|fig) ", src, re.MULTILINE), "marqueur non remplacé"
pathlib.Path(sys.argv[2]).write_text(src, encoding="utf-8")
print("assemblé :", sys.argv[2])
