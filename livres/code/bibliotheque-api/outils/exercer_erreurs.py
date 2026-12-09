"""Provoque quatre erreurs et affiche le ProblemDetail renvoyé pour chacune."""
import json
import sys
import urllib.error
import urllib.request

if len(sys.argv) != 2:
    raise SystemExit("usage : exercer_erreurs.py BASE")

base = sys.argv[1]


def appel(methode, chemin, corps=None, type_contenu="application/json"):
    donnees = json.dumps(corps).encode("utf-8") if corps is not None else None
    requete = urllib.request.Request(base + chemin, data=donnees, method=methode,
                                     headers={"Content-Type": type_contenu})
    try:
        with urllib.request.urlopen(requete) as reponse:
            return reponse.status, json.load(reponse)
    except urllib.error.HTTPError as erreur:
        return erreur.code, json.loads(erreur.read().decode("utf-8"))


def afficher(nom, statut, corps):
    type_ = corps.get("type", "?")
    titre = corps.get("title", "?")
    detail = corps.get("detail", "?")
    erreurs = len(corps.get("erreurs", []))
    suffixe = f", {erreurs} erreur(s) de champ" if erreurs else ""
    print(f"{nom:28} {statut}  {type_.split('/')[-1]:20} {titre}{suffixe}")
    print(f"{'':28} {detail}")


statut, corps = appel("GET", "/api/v1/livres/inconnu")
afficher("GET ISBN inconnu", statut, corps)

statut, corps = appel("POST", "/api/v1/livres",
                      {"isbn": "x", "titre": "", "auteur": "A", "annee": 1800, "genre": ""})
afficher("POST corps invalide", statut, corps)

nouveau = {"isbn": "978-2-9999-0100-1", "titre": "Doublon", "auteur": "Test",
           "annee": 2026, "genre": "essai"}
appel("POST", "/api/v1/livres", nouveau)
statut, corps = appel("POST", "/api/v1/livres", nouveau)
afficher("POST ISBN déjà présent", statut, corps)

statut, corps = appel("POST", "/api/v1/livres", None, "text/plain")
afficher("POST text/plain", statut, corps)
