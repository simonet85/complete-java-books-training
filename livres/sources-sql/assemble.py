"""Assemble le tome SQL : remplace les marqueurs du gabarit par les scripts testés et leurs sorties.

Usage (depuis livres/) : python sources-sql/assemble.py sources-sql/sql.src.md sql.md

@@req chNN/nom@@                      le script chapitres/chNN/nom.sql suivi de sa sortie réelle
@@sql chNN/nom@@                      le script seul
@@out chNN/nom@@                      la sortie seule
@@file LANG chemin@@                  un fichier entier de code/bibliotheque-sql
@@frag LANG chemin|DEBUT|FIN@@        de la 1re ligne contenant DEBUT à celle contenant FIN (exclue) ;
                                      FIN=EOF -> fin du fichier ; « \\n » = ligne suivante

Les sorties viennent de code/bibliotheque-sql/sorties, produites par executer.py sur Oracle :
lancer executer.py avant d'assembler.
"""
import pathlib
import re
import sys

ICI = pathlib.Path(__file__).resolve().parent
PROJET = ICI.parent / "code" / "bibliotheque-sql"


def lire(p):
    assert p.exists(), p
    return p.read_text(encoding="utf-8").rstrip()


def script(nom):
    return lire(PROJET / "chapitres" / f"{nom}.sql")


def sortie(nom):
    texte = lire(PROJET / "sorties" / f"{nom}.txt")
    lignes = [l.rstrip() for l in texte.splitlines()]
    while lignes and not lignes[0]:
        lignes.pop(0)
    # SQL*Plus sépare ses messages par deux lignes vides : une seule suffit à la lecture
    texte = "\n".join(lignes)
    while "\n\n\n" in texte:
        texte = texte.replace("\n\n\n", "\n\n")
    return texte


def bloc_sql(nom):
    return f"```sql\n{script(nom)}\n```"


def bloc_sortie(nom):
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
    return f"```{lang}\n" + "\n".join(bloc) + "\n```"


src = pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
src = re.sub(r"@@req (.+?)@@", lambda m: bloc_sql(m.group(1)) + "\n\n" + bloc_sortie(m.group(1)), src)
src = re.sub(r"@@sql (.+?)@@", lambda m: bloc_sql(m.group(1)), src)
src = re.sub(r"@@out (.+?)@@", lambda m: bloc_sortie(m.group(1)), src)
src = re.sub(r"@@file (\w+) (.+?)@@", fichier, src)
src = re.sub(r"@@frag (\w+) (.+?)@@", fragment, src)
assert "@@" not in src, "marqueur non remplacé"
pathlib.Path(sys.argv[2]).write_text(src, encoding="utf-8")
print("assemblé :", sys.argv[2])
