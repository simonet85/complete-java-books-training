"""Assemble le tome JPA : remplace les marqueurs du gabarit par le code testé et le SQL réel.

Usage (depuis livres/) : python sources-jpa/assemble.py sources-jpa/jpa.src.md jpa.md

@@file LANG chemin@@                  un fichier entier de code/bibliotheque-jpa
@@frag LANG chemin|DEBUT|FIN@@        de la 1re ligne contenant DEBUT à celle contenant FIN (exclue) ;
                                      FIN=EOF -> fin du fichier ; « \\n » = ligne suivante
@@sql nom@@                           le SQL envoyé par Hibernate, noté dans sorties/nom.txt par JournalSql

Les fichiers de sorties/ sont écrits par les tests : lancer « mvn test » (base Oracle démarrée)
avant d'assembler. La mise en forme du SQL n'ajoute que des retours à la ligne.
"""
import pathlib
import re
import sys

ICI = pathlib.Path(__file__).resolve().parent
PROJET = ICI.parent / "code" / "bibliotheque-jpa"

# Mots-clés devant lesquels on passe à la ligne (le texte de la requête n'est pas modifié).
COUPURES = [" from ", " where ", " order by ", " group by ", " having ", " join ", " left join ",
            " for update", " values ", " offset ", " fetch first "]


def lire(p):
    assert p.exists(), p
    return p.read_text(encoding="utf-8").rstrip()


def mettre_en_lignes(requete):
    for mot in COUPURES:
        requete = re.sub(re.escape(mot), "\n  " + mot.strip() + " ", requete)
    requete = requete.replace("\n  left \n  join ", "\n  left join ")
    return requete.rstrip()


def bloc_sql(m):
    requetes = [l for l in lire(PROJET / "sorties" / f"{m.group(1)}.txt").splitlines() if l.strip()]
    texte = "\n".join(mettre_en_lignes(r) for r in requetes)
    return f'<p class="res">SQL envoyé par Hibernate</p>\n\n```sql\n{texte}\n```'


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
    if lang == "java" and fin == "EOF" and bloc[-1].strip() == "}":
        bloc.pop()  # l'accolade de la classe, quand on extrait sa dernière méthode
    # retire l'indentation commune, pour qu'une méthode extraite d'une classe parte de la marge
    marge = min(len(l) - len(l.lstrip()) for l in bloc if l.strip())
    bloc = [l[marge:] for l in bloc]
    return f"```{lang}\n" + "\n".join(bloc) + "\n```"


src = pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
src = re.sub(r"@@sql (.+?)@@", bloc_sql, src)
src = re.sub(r"@@file (\w+) (.+?)@@", fichier, src)
src = re.sub(r"@@frag (\w+) (.+?)@@", fragment, src)
assert "@@" not in src, "marqueur non remplacé"
pathlib.Path(sys.argv[2]).write_text(src, encoding="utf-8")
print("assemblé :", sys.argv[2])
