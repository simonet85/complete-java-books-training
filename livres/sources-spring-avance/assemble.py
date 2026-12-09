"""Assemble le tome Spring avancé : commandes exécutées, sorties réelles et extraits.

Usage (depuis livres/) :
    python sources-spring-avance/assemble.py sources-spring-avance/spring-avance.src.md spring-avance.md

@@cmd chNN/nom@@                  les commandes de chapitres/chNN/nom.sh, puis leur sortie réelle
@@sh chNN/nom@@                   les commandes seules
@@out chNN/nom@@                  la sortie seule
@@file LANG chemin@@              un fichier entier de code/bibliotheque-spring-avance
@@frag LANG chemin|DEBUT|FIN@@    de la 1re ligne contenant DEBUT à celle contenant FIN (exclue) ;
                                  FIN=EOF -> fin du fichier ; « \\n » = ligne suivante
@@fig nom|Légende@@               la figure sources-spring-avance/figures/nom.svg, avec sa légende

Les sorties viennent de code/bibliotheque-spring-avance/sorties, écrites par executer.py.
"""
import pathlib
import re
import sys
import textwrap

ICI = pathlib.Path(__file__).resolve().parent
PROJET = ICI.parent / "code" / "bibliotheque-spring-avance"
FIGURES = ICI / "figures"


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


def source(chemin):
    for base in (PROJET, PROJET / "src/main/java/fr/exemple/bibliotheque",
                 PROJET / "src/test/java/fr/exemple/bibliotheque",
                 PROJET / "src/main/resources", PROJET / "src/test/resources"):
        p = base / chemin
        if p.exists():
            return p
    raise AssertionError(f"source introuvable : {chemin}")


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
    svg = (FIGURES / f"{nom}.svg").read_text(encoding="utf-8").strip()
    svg = re.sub(r"^<\?xml[^>]*\?>\s*", "", svg)
    return f'<figure class="schema">{svg}<figcaption>{legende}</figcaption></figure>'


src = pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
src = re.sub(r"@@cmd (.+?)@@", lambda m: bloc_sh(m.group(1)) + "\n\n" + bloc_out(m.group(1)), src)
src = re.sub(r"@@sh (.+?)@@", lambda m: bloc_sh(m.group(1)), src)
src = re.sub(r"@@out (.+?)@@", lambda m: bloc_out(m.group(1)), src)
src = re.sub(r"@@file (\w+) (.+?)@@", fichier, src)
src = re.sub(r"@@frag (\w+) (.+?)@@", fragment, src)
src = re.sub(r"@@fig (.+?)@@", figure, src)
assert not re.search(r"@@(?:cmd|sh|out|file|frag|fig) ", src), "marqueur non remplacé"
pathlib.Path(sys.argv[2]).write_text(src, encoding="utf-8")
print("assemblé :", sys.argv[2])
