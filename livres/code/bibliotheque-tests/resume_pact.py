"""Résume un contrat Pact (pacts/*.json)."""
import glob
import json
import sys

fichiers = sys.argv[1:] or glob.glob("pacts/*.json")
if not fichiers:
    sys.exit("aucun contrat dans pacts/")

for fichier in fichiers:
    pact = json.load(open(fichier, encoding="utf-8"))
    interactions = pact.get("interactions", [])
    print(f"Contrat {pact['consumer']['name']} -> {pact['provider']['name']}"
          f" : {len(interactions)} interaction(s)")
    for interaction in interactions:
        requete = interaction.get("request", {})
        reponse = interaction.get("response", {})
        etats = ", ".join(e["name"] for e in interaction.get("providerStates", [])) or "aucun état"
        print(f"  {requete.get('method')} {requete.get('path')} -> {reponse.get('status')}"
              f"   [{etats}]")
        print(f"    {interaction.get('description')}")
