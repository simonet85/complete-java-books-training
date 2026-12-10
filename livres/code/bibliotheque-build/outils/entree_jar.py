"""Décrit une archive JAR : manifeste, taille et contenu embarqué.

Usage : python outils/entree_jar.py chemin/vers/archive.jar
"""
import pathlib
import sys
import zipfile


def principal():
    if len(sys.argv) != 2:
        sys.exit("usage : entree_jar.py archive.jar")
    archive = pathlib.Path(sys.argv[1])
    with zipfile.ZipFile(archive) as contenu:
        noms = contenu.namelist()
        manifeste = ""
        if "META-INF/MANIFEST.MF" in noms:
            manifeste = contenu.read("META-INF/MANIFEST.MF").decode("utf-8", "replace")
    principale = "absent"
    for ligne in manifeste.splitlines():
        if ligne.startswith("Main-Class:"):
            principale = ligne.split(":", 1)[1].strip()
    commons = sum(1 for n in noms if n.startswith("org/apache/commons/lang3/"))
    print(f"archive         : {archive.name}")
    print(f"taille          : {archive.stat().st_size} octets")
    print(f"entrees         : {len(noms)}")
    print(f"commons-lang3   : {commons} entrees")
    print(f"Main-Class      : {principale}")


principal()
