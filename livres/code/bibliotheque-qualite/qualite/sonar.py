"""Pilote l'API de SonarQube pour la campagne du tome 29.

Usage (depuis code/bibliotheque-qualite/) :
    python qualite/sonar.py attendre bibliotheque-qualite
    python qualite/sonar.py porte bibliotheque-qualite [--exiger OK]
    python qualite/sonar.py mesures bibliotheque-qualite
    python qualite/sonar.py defauts bibliotheque-qualite [--max 10]
    python qualite/sonar.py porte-assurer --nom "Bibliotheque atelier" --projet bibliotheque-qualite

Le jeton est lu dans .sonar/token (ignore par Git), jamais affiche.
"""
import argparse
import base64
import datetime
import json
import pathlib
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

ICI = pathlib.Path(__file__).resolve().parent.parent
URL = "http://127.0.0.1:9000"
BRANCHE = "main"


def jeton():
    chemin = ICI / ".sonar" / "token"
    if not chemin.exists():
        sys.exit("jeton absent : lancer le chapitre 5 (01-analyse.sh) d'abord")
    return chemin.read_text(encoding="ascii").strip()


def appeler(chemin, parametres=None, methode="GET", donnees=None):
    url = URL + chemin
    if parametres:
        url += "?" + urllib.parse.urlencode(parametres)
    corps = urllib.parse.urlencode(donnees).encode("utf-8") if donnees else None
    entete = "Basic " + base64.b64encode((jeton() + ":").encode()).decode()
    requete = urllib.request.Request(url, data=corps, method=methode,
                                     headers={"Authorization": entete})
    try:
        with urllib.request.urlopen(requete, timeout=30) as reponse:
            texte = reponse.read().decode("utf-8")
            return json.loads(texte) if texte.strip() else {}
    except urllib.error.HTTPError as erreur:
        detail = erreur.read().decode("utf-8", "replace")[:300]
        sys.exit(f"SonarQube {methode} {chemin} : HTTP {erreur.code} {detail}")
    except urllib.error.URLError as erreur:
        sys.exit(f"SonarQube injoignable ({URL}) : {erreur.reason}")


def horodatage(texte):
    return datetime.datetime.strptime(texte, "%Y-%m-%dT%H:%M:%S%z").timestamp()


def attendre(projet, depuis=None):
    """Attend la tache soumise apres `depuis` (epoch), pas la precedente."""
    limite = time.time() + 180
    while time.time() < limite:
        activite = appeler("/api/ce/activity", {"component": projet, "ps": 10})
        taches = activite.get("tasks") or []
        for tache in taches:
            if depuis is not None and horodatage(tache["submittedAt"]) < depuis:
                continue
            etat = tache.get("status")
            if etat in ("SUCCESS", "FAILED", "CANCELED"):
                print(f"analyse de {projet} : {etat}")
                if etat != "SUCCESS":
                    sys.exit(f"analyse en echec ({etat}) : voir {URL}/project/background_tasks")
                return
        time.sleep(2)
    sys.exit("analyse toujours en cours apres 180 s")


def porte(projet, exiger=None):
    associe = appeler("/api/qualitygates/get_by_project", {"project": projet})
    nom = associe["qualityGate"]["name"]
    etat = appeler("/api/qualitygates/project_status",
                   {"projectKey": projet, "branch": BRANCHE})["projectStatus"]
    print(f"porte « {nom} » pour {projet} : {etat['status']}")
    for condition in etat.get("conditions", []):
        mesure = condition.get("actualValue", "-")
        print(f"  {condition['metricKey']:<30} mesure {mesure:<6} "
              f"seuil {condition['comparator']} {condition['errorThreshold']:<4} "
              f": {condition['status']}")
    if exiger and etat["status"] != exiger:
        sys.exit(f"porte non tenue : {etat['status']} au lieu de {exiger}")


def mesures(projet):
    cles = ("ncloc,bugs,vulnerabilities,code_smells,coverage,duplicated_lines_density,"
            "sqale_index,reliability_rating,security_rating,sqale_rating")
    reponse = appeler("/api/measures/component", {"component": projet, "metricKeys": cles})
    valeurs = {m["metric"]: m["value"] for m in reponse["component"].get("measures", [])}
    noms = [
        ("ncloc", "lignes de code", ""),
        ("bugs", "bogues", ""),
        ("vulnerabilities", "vulnerabilites", ""),
        ("code_smells", "codes smells", ""),
        ("coverage", "couverture", " %"),
        ("duplicated_lines_density", "duplication", " %"),
        ("sqale_index", "dette", " min"),
        ("reliability_rating", "fiabilite (A=1)", ""),
        ("security_rating", "securite (A=1)", ""),
        ("sqale_rating", "maintenabilite (A=1)", ""),
    ]
    print(f"mesures de {projet}")
    for cle, libelle, unite in noms:
        if cle in valeurs:
            print(f"  {libelle:<24} {valeurs[cle]}{unite}")


SEVERITES = {"BLOCKER": 0, "CRITICAL": 1, "MAJOR": 2, "MINOR": 3, "INFO": 4}


def defauts(projet, maximum):
    reponse = appeler("/api/issues/search", {"componentKeys": projet, "resolved": "false", "ps": 500})
    defauts = reponse.get("issues", [])
    types = {}
    regles = {}
    for defaut in defauts:
        types[defaut["type"]] = types.get(defaut["type"], 0) + 1
        regles[defaut["rule"]] = regles.get(defaut["rule"], 0) + 1
    print(f"defauts ouverts pour {projet} : {reponse.get('total', len(defauts))}")
    print("  types : " + ", ".join(f"{t} {n}" for t, n in sorted(types.items())))
    print("  regles : " + ", ".join(f"{r} {n}" for r, n in
                                    sorted(regles.items(), key=lambda x: (-x[1], x[0]))[:8]))
    defauts.sort(key=lambda d: (SEVERITES.get(d["severity"], 9), d["component"], d.get("line", 0)))
    for defaut in defauts[:maximum]:
        fichier = defaut["component"].split(":")[-1]
        fichier = "/".join(fichier.split("/")[-3:])
        print(f"  {defaut['severity']:<8} {defaut['type']:<12} {defaut['rule']:<12} "
              f"{fichier}:{defaut.get('line', '?')} {defaut['message'][:90]}")


CONDITIONS = [
    ("bugs", "GT", "0"),
    ("vulnerabilities", "GT", "0"),
    ("coverage", "LT", "70"),
    ("duplicated_lines_density", "GT", "3"),
    ("code_smells", "GT", "10"),
]


def porte_assurer(nom, projet):
    portes = appeler("/api/qualitygates/list")["qualitygates"]
    trouvee = next((p for p in portes if p["name"] == nom), None)
    if trouvee is None:
        trouvee = appeler("/api/qualitygates/create", methode="POST", donnees={"name": nom})
        print(f"porte « {nom} » creee")
    identifiant = trouvee["id"]
    detail = appeler("/api/qualitygates/show", {"name": nom})
    voulues = {metrique for metrique, _, _ in CONDITIONS}
    for condition in detail.get("conditions", []):
        if condition["metric"] not in voulues:
            appeler("/api/qualitygates/delete_condition", methode="POST",
                    donnees={"id": condition["id"]})
    presentes = {c["metric"] for c in detail.get("conditions", [])}
    for metrique, operateur, seuil in CONDITIONS:
        if metrique not in presentes:
            appeler("/api/qualitygates/create_condition", methode="POST",
                    donnees={"gateId": identifiant, "metric": metrique,
                             "op": operateur, "error": seuil})
    appeler("/api/qualitygates/select", methode="POST",
            donnees={"projectKey": projet, "gateId": identifiant})
    print(f"porte « {nom} » : {len(CONDITIONS)} conditions, projet {projet} associe")


def main():
    parseur = argparse.ArgumentParser(description="Pilote l'API SonarQube")
    sous = parseur.add_subparsers(dest="commande", required=True)

    p = sous.add_parser("attendre")
    p.add_argument("projet")
    p.add_argument("--depuis", type=float, default=None,
                   help="epoch de debut : ignore les taches soumises avant")
    p.set_defaults(fonction=lambda a: attendre(a.projet, a.depuis))

    p = sous.add_parser("porte")
    p.add_argument("projet")
    p.add_argument("--exiger", choices=["OK", "ERROR"])
    p.set_defaults(fonction=lambda a: porte(a.projet, a.exiger))

    p = sous.add_parser("mesures")
    p.add_argument("projet")
    p.set_defaults(fonction=lambda a: mesures(a.projet))

    p = sous.add_parser("defauts")
    p.add_argument("projet")
    p.add_argument("--max", type=int, default=10)
    p.set_defaults(fonction=lambda a: defauts(a.projet, a.max))

    p = sous.add_parser("porte-assurer")
    p.add_argument("--nom", required=True)
    p.add_argument("--projet", required=True)
    p.set_defaults(fonction=lambda a: porte_assurer(a.nom, a.projet))

    args = parseur.parse_args()
    args.fonction(args)


if __name__ == "__main__":
    main()
