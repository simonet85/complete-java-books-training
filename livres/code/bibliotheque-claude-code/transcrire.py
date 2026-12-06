"""Met en forme une session Claude Code (format stream-json) pour le livre.

Chaque action de Claude est une ligne « → Outil  argument » ; un refus ou une erreur, « ✗ » ;
le texte de Claude est imprimé tel quel ; la dernière ligne résume la session.
"""
import json
import sys

DOSSIER = ("C:\\atelier-claude\\bibliotheque\\", "C:/atelier-claude/bibliotheque/",
           "/c/atelier-claude/bibliotheque/", "c:\\atelier-claude\\bibliotheque\\")


def court(texte, n=110):
    texte = " ".join(str(texte).split())
    for d in DOSSIER:
        texte = texte.replace(d, "")
    return texte if len(texte) <= n else texte[: n - 1] + "…"


def argument(nom, entree):
    for cle in ("file_path", "command", "pattern", "path", "skill", "description", "url", "query"):
        if cle in entree:
            valeur = entree[cle]
            if cle in ("file_path", "path"):
                valeur = valeur.replace(chr(92), "/")
            if nom == "Grep" and "path" in entree and cle == "pattern":
                valeur = f"{valeur}  ({court(entree['path'].replace(chr(92), '/'))})"
            return court(valeur)
    return court(json.dumps(entree, ensure_ascii=False))


def main(chemin):
    lignes = []
    resultat = None
    with open(chemin, encoding="utf-8") as f:
        for brut in f:
            brut = brut.strip()
            if not brut:
                continue
            try:
                evt = json.loads(brut)
            except json.JSONDecodeError:
                lignes.append(brut)
                continue
            if evt.get("parent_tool_use_id"):
                continue                # le travail d'un sous-agent : seul son résultat compte
            if evt.get("type") == "assistant":
                for bloc in evt["message"].get("content", []):
                    if bloc.get("type") == "text" and bloc["text"].strip():
                        lignes.append(bloc["text"].strip())
                    elif bloc.get("type") == "tool_use":
                        lignes.append(f"→ {bloc['name']:<6} {argument(bloc['name'], bloc.get('input', {}))}")
            elif evt.get("type") == "user":
                contenu = evt.get("message", {}).get("content", [])
                for bloc in contenu if isinstance(contenu, list) else []:
                    if bloc.get("type") == "tool_result" and bloc.get("is_error"):
                        texte = bloc.get("content")
                        if isinstance(texte, list):
                            texte = " ".join(b.get("text", "") for b in texte if isinstance(b, dict))
                        lignes.append(f"  ✗ {court(texte, 150)}")
            elif evt.get("type") == "result":
                resultat = evt
    print("\n".join(lignes))
    if resultat:
        tours = resultat.get("num_turns", 0)
        secondes = round(resultat.get("duration_ms", 0) / 1000)
        cout = f"{resultat.get('total_cost_usd', 0):.2f}".replace(".", ",")
        fin = "" if resultat.get("subtype") == "success" else f", arrêt : {resultat.get('subtype')}"
        print(f"── {tours} tours · {secondes} s · coût indicatif {cout} ${fin}")


sys.stdout.reconfigure(encoding="utf-8")
main(sys.argv[1])
