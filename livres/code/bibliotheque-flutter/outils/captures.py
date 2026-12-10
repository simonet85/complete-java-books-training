"""Captures et vérifications de l'application web servie localement.

Usage : python outils/captures.py SCENARIO SORTIE.png
L'API de démonstration (8093) et le build web (8094) doivent tourner.
L'arbre d'accessibilité est activé à la compilation (ACTIVER_SEMANTIQUE=true),
ce qui permet à Playwright de cliquer sur les vrais boutons de Flutter.
"""
import pathlib
import sys
import urllib.request

from playwright.sync_api import sync_playwright

BASE = "http://127.0.0.1:8094"
API = "http://127.0.0.1:8093"


def remettre_a_zero():
    requete = urllib.request.Request(API + "/admin/reset", method="POST", data=b"")
    urllib.request.urlopen(requete).read()


def attendre(page):
    page.wait_for_selector("flt-semantics", timeout=45000)
    page.wait_for_timeout(1200)


def etiquettes(page):
    return page.eval_on_selector_all(
        "flt-semantics",
        "els => els.map(e => e.getAttribute('aria-label')).filter(Boolean)",
    )


def resume(page, prefixe):
    texte = page.inner_text("body")
    lignes = [ligne.strip() for ligne in texte.splitlines() if ligne.strip()]
    print(f"{prefixe} : " + " | ".join(lignes)[:400])


def scenario(page, nom):
    remettre_a_zero()
    if nom in ("catalogue", "accueil"):
        page.goto(BASE + "/#/")
        attendre(page)
        resume(page, "catalogue")
    elif nom == "detail":
        page.goto(BASE + "/#/livre/9782253096337")
        attendre(page)
        resume(page, "fiche")
    elif nom == "emprunts":
        page.goto(BASE + "/#/emprunts")
        attendre(page)
        resume(page, "emprunts")
    elif nom == "alertes":
        page.goto(BASE + "/#/alertes")
        attendre(page)
        resume(page, "alertes")
    elif nom == "emprunt":
        page.goto(BASE + "/#/livre/9782070612758")
        attendre(page)
        page.get_by_role("button", name="Emprunter").click()
        page.wait_for_function(
            "() => document.body.innerText.includes('Emprunt enregistré')",
            timeout=20000,
        )
        page.wait_for_timeout(400)
        resume(page, "après le clic")
    elif nom == "retour":
        page.goto(BASE + "/#/emprunts")
        attendre(page)
        page.get_by_role("button", name="Rendre").first.click()
        page.wait_for_timeout(1200)
        resume(page, "après le retour")
    elif nom == "recherche":
        page.goto(BASE + "/#/")
        attendre(page)
        page.get_by_role("textbox").click()
        page.keyboard.type("mis")
        page.keyboard.press("Enter")
        page.wait_for_timeout(1500)
        resume(page, "recherche")
    else:
        raise SystemExit(f"scénario inconnu : {nom}")


def main():
    nom = sys.argv[1]
    sortie = pathlib.Path(sys.argv[2])
    sortie.parent.mkdir(parents=True, exist_ok=True)
    with sync_playwright() as p:
        navigateur = p.chromium.launch(channel="msedge", headless=True)
        page = navigateur.new_page(
            viewport={"width": 430, "height": 932},
            device_scale_factor=2,
        )
        scenario(page, nom)
        page.screenshot(path=str(sortie))
        print("capture :", sortie)
        navigateur.close()


main()
