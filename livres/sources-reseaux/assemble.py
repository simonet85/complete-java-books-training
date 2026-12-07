"""Assemble le tome Réseaux : remplace les marqueurs par les commandes exécutées et leurs sorties.

Usage (depuis livres/) : python sources-reseaux/assemble.py sources-reseaux/reseaux.src.md reseaux.md

@@cmd chNN/nom@@                  les commandes de chapitres/chNN/nom.sh, puis leur sortie réelle
@@sh chNN/nom@@                   les commandes seules
@@out chNN/nom@@                  la sortie seule
@@file LANG chemin@@              un fichier entier de code/bibliotheque-reseaux
@@frag LANG chemin|DEBUT|FIN@@    de la 1re ligne contenant DEBUT à celle contenant FIN (exclue) ;
                                  FIN=EOF -> fin du fichier ; « \\n » = ligne suivante

Les sorties viennent de code/bibliotheque-reseaux/sorties, écrites par executer.py :
lancer executer.py avant d'assembler. Les lignes « # @cache » des scripts ne sont pas imprimées ;
les lignes « #@ hote » et « #@ client » qui disent où s'exécute un script deviennent des commentaires lisibles.
"""
import pathlib
import re
import sys
import textwrap

ICI = pathlib.Path(__file__).resolve().parent
PROJET = ICI.parent / "code" / "bibliotheque-reseaux"


def lire(p):
    assert p.exists(), p
    return p.read_text(encoding="utf-8").rstrip()


LIEUX = {"#@ hote": "# sous Windows, dans Git Bash (dossier bibliotheque-reseaux)",
         "#@ client": "# sur la machine client"}


def commandes(nom):
    lignes = [LIEUX.get(l.strip(), l) for l in lire(PROJET / "chapitres" / f"{nom}.sh").splitlines()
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


src = pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
src = re.sub(r"@@cmd (.+?)@@", lambda m: bloc_sh(m.group(1)) + "\n\n" + bloc_out(m.group(1)), src)
src = re.sub(r"@@sh (.+?)@@", lambda m: bloc_sh(m.group(1)), src)
src = re.sub(r"@@out (.+?)@@", lambda m: bloc_out(m.group(1)), src)
src = re.sub(r"@@file (\w+) (.+?)@@", fichier, src)
src = re.sub(r"@@frag (\w+) (.+?)@@", fragment, src)
assert not re.search(r"@@(?:cmd|sh|out|file|frag) ", src), "marqueur non remplacé"
pathlib.Path(sys.argv[2]).write_text(src, encoding="utf-8")
print("assemblé :", sys.argv[2])
