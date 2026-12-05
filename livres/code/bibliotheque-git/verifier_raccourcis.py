"""Lit les raccourcis clavier dans les fichiers d'IntelliJ IDEA et écrit le tableau du livre.

Usage : python verifier_raccourcis.py ["C:/Program Files/JetBrains/IntelliJ IDEA 2025.3.2"]

Les raccourcis du jeu par défaut sous Windows (« $default ») sont lus dans keymaps/$default.xml
(lib/app.jar) et dans les déclarations d'actions des modules (fichiers .xml des .jar de lib/
et plugins/git4idea). Le résultat va dans sorties/raccourcis.md : le livre l'insère tel quel.
Une action introuvable arrête le programme : on ne publie aucun raccourci non vérifié.
"""
import json
import pathlib
import re
import sys
import zipfile
import xml.etree.ElementTree as ET

ICI = pathlib.Path(__file__).resolve().parent
IDEA = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else r"C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2")

# (identifiant de l'action, ce qu'elle fait, chapitre)
ACTIONS = [
    ("GotoAction", "chercher une action par son nom", 6),
    ("GotoClass", "ouvrir une classe", 6),
    ("GotoFile", "ouvrir un fichier", 6),
    ("RecentFiles", "fichiers récents", 6),
    ("ActivateProjectToolWindow", "fenêtre du projet", 6),
    ("ActivateTerminalToolWindow", "terminal", 6),
    ("ShowSettings", "réglages", 6),
    ("CodeCompletion", "compléter le code", 6),
    ("ShowIntentionActions", "corrections et propositions", 6),
    ("Generate", "générer (constructeur, getters, equals…)", 6),
    ("ReformatCode", "remettre en forme", 6),
    ("CommentByLineComment", "commenter / décommenter", 6),
    ("GotoDeclaration", "aller à la déclaration", 6),
    ("FindUsages", "trouver les utilisations", 6),
    ("RenameElement", "renommer partout", 6),
    ("ExtractMethod", "extraire une méthode", 6),
    ("Run", "exécuter", 6),
    ("Debug", "déboguer", 6),
    ("ToggleLineBreakpoint", "point d'arrêt", 6),
    ("StepOver", "pas à pas (ligne suivante)", 6),
    ("StepInto", "entrer dans la méthode", 6),
    ("Resume", "reprendre l'exécution", 6),
    ("CheckinProject", "valider (commit)", 7),
    ("Vcs.Push", "pousser (push)", 7),
    ("Vcs.UpdateProject", "mettre à jour (pull)", 7),
    ("Git.Branches", "branches", 7),
    ("ActivateCommitToolWindow", "fenêtre Commit", 7),
    ("ActivateVersionControlToolWindow", "fenêtre Git (historique)", 7),
    ("Vcs.QuickListPopupAction", "menu Git rapide", 7),
]

TOUCHES = {"control": "Ctrl", "shift": "Maj", "alt": "Alt", "BACK_QUOTE": "`", "SLASH": "/",
           "DIVIDE": "/ (pavé)", "ENTER": "Entrée", "INSERT": "Inser", "SPACE": "Espace",
           "LEFT": "←", "RIGHT": "→", "UP": "↑", "DOWN": "↓"}


def lisible(frappe):
    return " + ".join(TOUCHES.get(t, t) for t in frappe.split())


def raccourcis_keymap():
    with zipfile.ZipFile(IDEA / "lib" / "app.jar") as z:
        racine = ET.fromstring(z.read("keymaps/$default.xml"))
    resultat = {}
    for a in racine.iter("action"):
        ks = [k.get("first-keystroke") for k in a.iter("keyboard-shortcut")]
        if ks:
            resultat[a.get("id")] = ks
    return resultat


def raccourcis_modules(manquants):
    """Raccourcis déclarés avec les actions (<action id=…><keyboard-shortcut keymap="$default" …>)."""
    trouves = {}
    jars = list((IDEA / "lib").glob("*.jar")) + list((IDEA / "plugins" / "vcs-git").rglob("*.jar"))
    for jar in jars:
        with zipfile.ZipFile(jar) as z:
            for nom in z.namelist():
                if not nom.endswith(".xml"):
                    continue
                texte = z.read(nom).decode("utf-8", "ignore")
                for action in manquants - set(trouves):
                    m = re.search(r'<action\b[^>]*\bid="' + re.escape(action) + r'"[^>]*>(.*?)</action>', texte, re.S)
                    if not m:
                        continue
                    ks = [k.group(0) for k in re.finditer(r"<keyboard-shortcut\b[^>]*>", m.group(1))
                          if 'keymap="$default"' in k.group(0)]
                    ks = [re.search(r'first-keystroke="([^"]+)"', k).group(1) for k in ks]
                    if ks:
                        trouves[action] = ks
    return trouves


def noms_affiches(actions):
    """Le nom anglais affiché par IntelliJ (« action.<id>.text= » dans les fichiers .properties)."""
    noms = {}
    jars = list((IDEA / "lib").glob("*.jar")) + list((IDEA / "plugins" / "vcs-git").rglob("*.jar"))
    for jar in jars:
        with zipfile.ZipFile(jar) as z:
            for nom in z.namelist():
                if not nom.endswith(".properties") or "_" in pathlib.PurePosixPath(nom).stem.split("Bundle")[-1]:
                    continue  # on ne lit que les fichiers par défaut (anglais), pas les traductions
                texte = z.read(nom).decode("utf-8", "ignore")
                for action in actions - set(noms):
                    m = re.search(r"^action\." + re.escape(action) + r"\.text\s*=\s*(.+)$", texte, re.M)
                    if m:
                        valeur = re.sub(r"\\u([0-9a-fA-F]{4})", lambda u: chr(int(u.group(1), 16)), m.group(1))
                        noms[action] = valeur.strip().replace("_", "").replace("\\", "")
    if noms.get("CodeCompletion") == "Basic":
        noms["CodeCompletion"] = "Code Completion › Basic"   # un sous-menu : on donne le chemin
    return noms


version = json.loads((IDEA / "product-info.json").read_text(encoding="utf-8"))
connus = raccourcis_keymap()
connus.update(raccourcis_modules({a for a, _, _ in ACTIONS} - set(connus)))
absents = [a for a, _, _ in ACTIONS if a not in connus]
if absents:
    sys.exit(f"raccourcis introuvables : {absents}")

def code(texte):
    return f"`` {texte} ``" if "`" in texte else f"`{texte}`"


source = (f"*Lu dans {version['name']} {version['version']} (build {version['buildNumber']}), "
          "jeu de raccourcis par défaut sous Windows.*")
(ICI / "sorties").mkdir(exist_ok=True)
noms = noms_affiches({a for a, _, _ in ACTIONS})
for nom, chapitres in [("raccourcis", {6, 7}), ("raccourcis-ch06", {6}), ("raccourcis-ch07", {7})]:
    lignes = [source, "", "| Action | Nom dans IntelliJ | Raccourci |", "|---|---|---|"]
    lignes += [f"| {texte} | {noms.get(action, '—')} | {code(lisible(connus[action][0]))} |"
               for action, texte, chapitre in ACTIONS if chapitre in chapitres]
    (ICI / "sorties" / f"{nom}.md").write_text("\n".join(lignes) + "\n", encoding="utf-8")
print(f"{len(ACTIONS)} raccourcis vérifiés -> sorties/raccourcis*.md")
