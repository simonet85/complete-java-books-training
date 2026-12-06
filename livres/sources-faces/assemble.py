"""Assemble le tome PrimeFaces : remplace les marqueurs par le code testé et les captures réelles.

Usage (depuis livres/) : python sources-faces/assemble.py sources-faces/faces.src.md faces.md

@@img nom|légende@@               la capture sorties/nom.png, prise par les tests Playwright

@@cmd chNN/nom@@                  les commandes de chapitres/chNN/nom.sh, puis leur sortie réelle
@@sh chNN/nom@@                   les commandes seules
@@out chNN/nom@@                  la sortie seule
@@md chemin@@                     un fichier Markdown de code/bibliotheque-git, inséré tel quel
@@file LANG chemin@@              un fichier entier de code/bibliotheque-git
@@frag LANG chemin|DEBUT|FIN@@    de la 1re ligne contenant DEBUT à celle contenant FIN (exclue) ;
                                  FIN=EOF -> fin du fichier ; « \\n » = ligne suivante

Les captures viennent de code/bibliotheque-faces/sorties, écrites par « mvn test » (base
biblio-oracle démarrée) : lancer les tests avant d'assembler.
"""
import pathlib
import re
import sys

ICI = pathlib.Path(__file__).resolve().parent
PROJET = ICI.parent / "code" / "bibliotheque-faces"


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
    return f"```{m.group(1)}\n{lire(PROJET / m.group(2))}\n```"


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
    # retire l'indentation commune : un extrait de méthode part de la marge
    marge = min(len(l) - len(l.lstrip()) for l in bloc if l.strip())
    bloc = [l[marge:] for l in bloc]
    return f"```{lang}\n" + "\n".join(bloc) + "\n```"


src = pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
src = re.sub(r"@@cmd (.+?)@@", lambda m: bloc_sh(m.group(1)) + "\n\n" + bloc_out(m.group(1)), src)
src = re.sub(r"@@sh (.+?)@@", lambda m: bloc_sh(m.group(1)), src)
src = re.sub(r"@@out (.+?)@@", lambda m: bloc_out(m.group(1)), src)


def image(m):
    nom, legende = m.group(1).split("|")
    chemin = PROJET / "sorties" / f"{nom}.png"
    assert chemin.exists(), chemin
    relatif = chemin.relative_to(ICI.parent).as_posix()      # depuis livres/, où est le HTML
    return (f'<figure markdown="1">\n![{legende}]({relatif}){{.capture}}\n'
            f'<figcaption>{legende}</figcaption>\n</figure>')


src = re.sub(r"@@img (.+?)@@", image, src)
src = re.sub(r"@@md (.+?)@@", lambda m: lire(PROJET / m.group(1)), src)
src = re.sub(r"@@file (\w+) (.+?)@@", fichier, src)
src = re.sub(r"@@frag (\w+) (.+?)@@", fragment, src)
# (pas de simple test sur « @@ » : les sorties de git diff en contiennent, « @@ -2,4 +2,9 @@ »)
assert not re.search(r"@@(cmd|sh|out|md|file|frag|img) ", src), "marqueur non remplacé"
pathlib.Path(sys.argv[2]).write_text(src, encoding="utf-8")
print("assemblé :", sys.argv[2])
