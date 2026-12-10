"""Résume les rapports des outils de qualité en français, sans rien inventer.

Usage (depuis code/bibliotheque-qualite/) :
    python qualite/resume.py tests [--classe NOM]
    python qualite/resume.py checkstyle target/checkstyle-result.xml [--seulement propre|avant] [--max N]
    python qualite/resume.py spotbugs target/spotbugsXml.xml [--seulement propre|avant] [--max N]
    python qualite/resume.py pmd target/pmd.xml [--seulement propre|avant] [--max N]
    python qualite/resume.py cpd target/cpd.xml
    python qualite/resume.py jacoco target/site/jacoco/jacoco.xml [--seulement propre|avant] [--min 85]
"""
import argparse
import glob
import os
import pathlib
import xml.etree.ElementTree as ET

ICI = pathlib.Path(__file__).resolve().parent.parent


def local(tag):
    return tag.rsplit("}", 1)[-1]


def enfants(el, nom):
    return [e for e in el if local(e.tag) == nom]


def iterer(el, nom):
    return [e for e in el.iter() if local(e.tag) == nom]


def garder(chemin, seulement):
    if seulement == "tous":
        return True
    return os.sep + seulement + os.sep in chemin or "/" + seulement + "/" in chemin


def afficher_entete(titre):
    print(titre)
    print("-" * len(titre))


def fichier_court(chemin):
    morceaux = chemin.replace("\\", "/").split("/")
    return "/".join(morceaux[-3:])


# ---------------------------------------------------------------- tests


def resume_tests(args):
    rapports = sorted(glob.glob(str(ICI / "target" / "surefire-reports" / "TEST-*.xml")))
    total = echecs = erreurs = ignores = 0
    lignes = []
    for rapport in rapports:
        racine = ET.parse(rapport).getroot()
        nom = racine.get("name", "").split(".")[-1]
        t = int(racine.get("tests", 0))
        if args.classe and nom != args.classe:
            continue
        total += t
        echecs += int(racine.get("failures", 0))
        erreurs += int(racine.get("errors", 0))
        ignores += int(racine.get("skipped", 0))
        lignes.append(f"  {nom:<32} {t:>2} test(s)")
    afficher_entete("Tests JUnit")
    for ligne in lignes:
        print(ligne)
    print(f"total : {total} tests, {echecs} echec(s), {erreurs} erreur(s), {ignores} ignore(s)")
    return 0 if echecs == 0 and erreurs == 0 else 1


# ---------------------------------------------------------------- checkstyle


def resume_checkstyle(args):
    racine = ET.parse(args.fichier).getroot()
    par_regle = {}
    details = []
    for f in iterer(racine, "file"):
        for e in enfants(f, "error"):
            regle = e.get("source", "?").split(".")[-1].replace("Check", "")
            par_regle[regle] = par_regle.get(regle, 0) + 1
            if garder(f.get("name", ""), args.seulement):
                details.append((f.get("name", ""), e.get("line", "?"), regle, e.get("message", "")))
    afficher_entete("Checkstyle : violations par regle")
    for regle, nombre in sorted(par_regle.items(), key=lambda x: (-x[1], x[0])):
        print(f"  {regle:<32} {nombre:>3}")
    print(f"total : {sum(par_regle.values())} violation(s)")
    if details:
        print()
        print(f"premieres violations ({min(args.max, len(details))} sur {len(details)}) :")
        for chemin, ligne, regle, message in details[: args.max]:
            print(f"  {fichier_court(chemin)}:{ligne} {regle} : {message}")
    return 0


# ---------------------------------------------------------------- spotbugs

PRIORITES = {"1": "haute", "2": "moyenne", "3": "basse"}


def resume_spotbugs(args):
    racine = ET.parse(args.fichier).getroot()
    par_categorie = {}
    par_priorite = {}
    details = []
    for b in iterer(racine, "BugInstance"):
        classe = b.find("Class")
        chemin = classe.get("classname", "").replace(".", "/") if classe is not None else ""
        if not garder(chemin, args.seulement):
            continue
        categorie = b.get("category", "?")
        par_categorie[categorie] = par_categorie.get(categorie, 0) + 1
        priorite = b.get("priority", "?")
        par_priorite[priorite] = par_priorite.get(priorite, 0) + 1
        methode = b.find("Method")
        source = b.find("SourceLine")
        message = b.find("LongMessage")
        details.append((
            priorite,
            b.get("type", "?"),
            classe.get("classname", "?").split(".")[-1] if classe is not None else "?",
            methode.get("name", "") if methode is not None else "",
            int(source.get("start", 0)) if source is not None else 0,
            message.text if message is not None else "",
        ))
    details.sort(key=lambda d: (d[0], d[1], d[2], d[4]))
    afficher_entete("SpotBugs : defauts par categorie")
    for categorie, nombre in sorted(par_categorie.items(), key=lambda x: (-x[1], x[0])):
        print(f"  {categorie:<24} {nombre:>3}")
    resume_priorites = ", ".join(
        f"{PRIORITES.get(p, p)} {n}" for p, n in sorted(par_priorite.items())
    )
    print("priorites : " + (resume_priorites or "aucune"))
    print(f"total : {len(details)} defaut(s)")
    if details:
        print()
        print(f"premiers defauts ({min(args.max, len(details))} sur {len(details)}) :")
        for priorite, type_bug, classe, methode, ligne, message in details[: args.max]:
            lieu = f"{classe}.{methode}:{ligne}" if methode else f"{classe}:{ligne}"
            print(f"  [{PRIORITES.get(priorite, priorite)}] {type_bug} {lieu} : {message[:110]}")
    return 0


# ---------------------------------------------------------------- pmd


def resume_pmd(args):
    racine = ET.parse(args.fichier).getroot()
    par_regle = {}
    details = []
    for f in iterer(racine, "file"):
        if not garder(f.get("name", ""), args.seulement):
            continue
        for v in enfants(f, "violation"):
            regle = v.get("rule", "?")
            par_regle[regle] = par_regle.get(regle, 0) + 1
            details.append((f.get("name", ""), v.get("beginline", "?"), regle,
                            " ".join((v.text or "").split())))
    afficher_entete("PMD : violations par regle")
    for regle, nombre in sorted(par_regle.items(), key=lambda x: (-x[1], x[0])):
        print(f"  {regle:<28} {nombre:>3}")
    print(f"total : {sum(par_regle.values())} violation(s)")
    if details:
        print()
        print(f"premieres violations ({min(args.max, len(details))} sur {len(details)}) :")
        for chemin, ligne, regle, message in details[: args.max]:
            print(f"  {fichier_court(chemin)}:{ligne} {regle} : {message[:100]}")
    return 0


# ---------------------------------------------------------------- cpd


def resume_cpd(args):
    racine = ET.parse(args.fichier).getroot()
    duplications = iterer(racine, "duplication")
    total_lignes = sum(int(d.get("lines", 0)) for d in duplications)
    total_jetons = sum(int(d.get("tokens", 0)) for d in duplications)
    afficher_entete("CPD : blocs copies-colles")
    for d in duplications:
        fichiers = [(fichier_court(f.get("path", "")), f.get("line", "?"))
                    for f in enfants(d, "file")]
        print(f"  {d.get('lines')} lignes, {d.get('tokens')} jetons : "
              + " <-> ".join(f"{nom}:{ligne}" for nom, ligne in fichiers))
    print(f"total : {len(duplications)} duplication(s), {total_lignes} ligne(s), {total_jetons} jeton(s)")
    return 0


# ---------------------------------------------------------------- jacoco


def compteur(el, type_compteur):
    for c in enfants(el, "counter"):
        if c.get("type") == type_compteur:
            manque = int(c.get("missed", 0))
            couvert = int(c.get("covered", 0))
            return manque, couvert
    return 0, 0


def pourcentage(manque, couvert):
    total = manque + couvert
    return 100.0 * couvert / total if total else 100.0


def resume_jacoco(args):
    racine = ET.parse(args.fichier).getroot()
    afficher_entete("JaCoCo : couverture par fichier")
    retenus = []
    total_ml = total_cl = total_mb = total_cb = 0
    for paquet in iterer(racine, "package"):
        nom_paquet = paquet.get("name", "")
        if args.seulement != "tous" and "/" + args.seulement not in nom_paquet:
            continue
        for source in enfants(paquet, "sourcefile"):
            ml, cl = compteur(source, "LINE")
            mb, cb = compteur(source, "BRANCH")
            total_ml += ml
            total_cl += cl
            total_mb += mb
            total_cb += cb
            pct = pourcentage(ml, cl)
            if args.min is not None and pct >= args.min:
                continue
            retenus.append((source.get("name", "?"), cl, ml + cl, pct, cb, mb + cb,
                            pourcentage(mb, cb)))
    for nom, couvert, total, pct, couvert_b, total_b, pct_b in sorted(retenus):
        branches = f", branches {couvert_b}/{total_b} ({pct_b:.1f} %)" if total_b else ""
        print(f"  {nom:<26} lignes {couvert}/{total} ({pct:.1f} %){branches}")
    if args.min is not None:
        print(f"fichiers sous {args.min:.0f} % : {len(retenus)}")
    print(f"total : lignes {total_cl}/{total_ml + total_cl} "
          f"({pourcentage(total_ml, total_cl):.1f} %), "
          f"branches {total_cb}/{total_mb + total_cb} ({pourcentage(total_mb, total_cb):.1f} %)")
    return 0


# ---------------------------------------------------------------- main


def main():
    parseur = argparse.ArgumentParser(description="Resume les rapports qualite")
    sous = parseur.add_subparsers(dest="commande", required=True)

    p = sous.add_parser("tests")
    p.add_argument("--classe")
    p.set_defaults(fonction=resume_tests)

    p = sous.add_parser("checkstyle")
    p.add_argument("fichier")
    p.add_argument("--seulement", choices=["tous", "propre", "avant"], default="tous")
    p.add_argument("--max", type=int, default=10)
    p.set_defaults(fonction=resume_checkstyle)

    p = sous.add_parser("spotbugs")
    p.add_argument("fichier")
    p.add_argument("--seulement", choices=["tous", "propre", "avant"], default="tous")
    p.add_argument("--max", type=int, default=10)
    p.set_defaults(fonction=resume_spotbugs)

    p = sous.add_parser("pmd")
    p.add_argument("fichier")
    p.add_argument("--seulement", choices=["tous", "propre", "avant"], default="tous")
    p.add_argument("--max", type=int, default=10)
    p.set_defaults(fonction=resume_pmd)

    p = sous.add_parser("cpd")
    p.add_argument("fichier")
    p.set_defaults(fonction=resume_cpd)

    p = sous.add_parser("jacoco")
    p.add_argument("fichier")
    p.add_argument("--seulement", choices=["tous", "propre", "avant"], default="tous")
    p.add_argument("--min", type=float)
    p.set_defaults(fonction=resume_jacoco)

    args = parseur.parse_args()
    raise SystemExit(args.fonction(args))


if __name__ == "__main__":
    main()
