"""Résume un POM (effectif ou publié) sans afficher tout le XML.

Usage : python outils/resume_pom.py chemin/vers/pom.xml
"""
import sys
import xml.etree.ElementTree as ET


def nom(element):
    return element.tag.rsplit("}", 1)[-1]


def enfant(element, etiquette):
    if element is None:
        return None
    for candidat in list(element):
        if nom(candidat) == etiquette:
            return candidat
    return None


def texte(element, etiquette, defaut=""):
    trouve = enfant(element, etiquette)
    return (trouve.text or "").strip() if trouve is not None else defaut


def principal():
    if len(sys.argv) != 2:
        sys.exit("usage : resume_pom.py pom.xml")
    racine = ET.parse(sys.argv[1]).getroot()
    parent = enfant(racine, "parent")
    groupe = texte(racine, "groupId") or texte(parent, "groupId")
    version = texte(racine, "version") or texte(parent, "version")
    artifact = texte(racine, "artifactId")
    packaging = texte(racine, "packaging", "jar")
    print(f"projet          : {groupe}:{artifact}:{version} ({packaging})")
    if parent is not None:
        print(f"parent          : {texte(parent, 'groupId')}:{texte(parent, 'artifactId')}:{texte(parent, 'version')}")
    modules = enfant(racine, "modules")
    if modules is not None:
        noms = [texte(m, "module") for m in list(modules)]
        print(f"modules         : {', '.join(noms)}")
    gestion = enfant(racine, "dependencyManagement")
    if gestion is not None:
        print("dependencyManagement :")
        dependances = enfant(gestion, "dependencies")
        if dependances is not None:
            for dependance in list(dependances):
                if nom(dependance) != "dependency":
                    continue
                details = [texte(dependance, "version")]
                for cle in ("type", "scope"):
                    valeur = texte(dependance, cle)
                    if valeur:
                        details.append(f"{cle}={valeur}")
                print(f"  {texte(dependance, 'groupId')}:{texte(dependance, 'artifactId')}"
                      f" ({', '.join(details)})")
    dependances = enfant(racine, "dependencies")
    if dependances is not None:
        print("dependencies :")
        for dependance in list(dependances):
            if nom(dependance) == "dependency":
                portee = texte(dependance, "scope", "compile")
                print(f"  {texte(dependance, 'groupId')}:{texte(dependance, 'artifactId')}"
                      f":{texte(dependance, 'version')} ({portee})")
    build = enfant(racine, "build")
    plugins = enfant(enfant(build, "plugins") if build is not None else None, "plugin")
    if plugins is not None:
        print("plugins :")
        for plugin in list(enfant(build, "plugins")):
            if nom(plugin) == "plugin":
                print(f"  {texte(plugin, 'artifactId')}:{texte(plugin, 'version', 'sans version')}")


principal()
