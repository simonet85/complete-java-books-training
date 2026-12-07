"""Captures d'écran et scénarios du tome Angular.

Usage : python captures.py SCENARIO SORTIE.png
Le navigateur est Edge, piloté par Playwright ; chaque scénario part d'un navigateur neuf
(sessionStorage vide), se connecte au besoin et écrit une capture dans SORTIE.png.
"""
import sys
from pathlib import Path

from playwright.sync_api import sync_playwright

sys.stdout.reconfigure(encoding="utf-8")

DEV = "http://localhost:4200"
SPRING = "http://localhost:8091"


def connexion(page, base, compte, mot_de_passe=None):
    page.goto(f"{base}/#/connexion")
    page.wait_for_selector("form")
    page.fill('input[formcontrolname="compte"]', compte)
    page.fill('input[formcontrolname="motDePasse"]', mot_de_passe or compte)
    page.click('button[type="submit"]')
    page.wait_for_selector("table tbody tr", timeout=20000)


def titres(page):
    return page.locator("tbody tr td:first-child").all_inner_texts()


def ligne(page, titre):
    return page.locator("tbody tr", has_text=titre)


def remplir(page, isbn, titre, auteur, annee):
    page.fill('input[formcontrolname="isbn"]', isbn)
    page.fill('input[formcontrolname="titre"]', titre)
    page.fill('input[formcontrolname="auteur"]', auteur)
    page.fill('input[formcontrolname="annee"]', str(annee))


def scenario(page, nom, base):
    if nom == "catalogue":
        page.goto(f"{base}/#/livres")
        page.wait_for_selector("table tbody tr")
        liste = titres(page)
        print(f"catalogue : {len(liste)} livres - " + " | ".join(liste))
    elif nom == "erreur":
        page.goto(f"{base}/#/livres")
        page.wait_for_selector(".erreur")
        print("message affiché : " + page.inner_text("main").replace("\n", " | "))
    elif nom == "erreur-401":
        page.goto(f"{base}/#/livres")
        page.wait_for_selector(".erreur")
        print("message affiché : " + page.inner_text("main").replace("\n", " | "))
    elif nom == "detail":
        page.goto(f"{base}/#/livres/9782070360024")
        page.wait_for_selector("dl")
        print(page.inner_text("main").replace("\n", " | "))
    elif nom == "inconnu":
        page.goto(f"{base}/#/inconnu")
        page.wait_for_selector("h1")
        print(page.inner_text("main").replace("\n", " | "))
    elif nom == "garde":
        page.goto(f"{base}/#/ajouter")
        page.wait_for_selector("form")
        print("adresse après la garde : " + page.url)
        print("page affichée : " + page.inner_text("main").splitlines()[0])
    elif nom == "connecte":
        connexion(page, base, "bibliothecaire")
        print("navigation : " + page.inner_text("nav").replace("\n", " | "))
        print(f"catalogue : {len(titres(page))} livres, boutons Supprimer : "
              f"{page.locator('button', has_text='Supprimer').count()}")
    elif nom == "ajouter-vide":
        connexion(page, base, "bibliothecaire")
        page.goto(f"{base}/#/ajouter")
        page.wait_for_selector("form")
        page.click('button[type="submit"]')
        page.wait_for_selector("form .erreur")
        for message in page.locator("form .erreur").all_inner_texts():
            print("erreur de validation : " + message)
    elif nom == "ajouter-cree":
        connexion(page, base, "bibliothecaire")
        page.goto(f"{base}/#/ajouter")
        page.wait_for_selector("form")
        remplir(page, "9782253006503", "Bel-Ami", "Guy de Maupassant", 1885)
        page.click('button[type="submit"]')
        page.wait_for_selector("tbody tr:has-text('Bel-Ami')", timeout=20000)
        print("ligne créée : " + ligne(page, "Bel-Ami").inner_text().replace("\n", " | "))
    elif nom == "supprime":
        connexion(page, base, "bibliothecaire")
        rangee = ligne(page, "Bel-Ami")
        rangee.locator("button").click()
        rangee.wait_for(state="detached", timeout=20000)
        liste = titres(page)
        print(f"après suppression : {len(liste)} livres - " + " | ".join(liste))
    elif nom == "connecte-api":
        connexion(page, base, "bibliothecaire")
        liste = titres(page)
        print(f"catalogue via Spring : {len(liste)} livres - " + " | ".join(liste))
    elif nom == "entete":
        requetes = []
        page.on("request", lambda r: requetes.append(r))
        connexion(page, base, "bibliothecaire")
        page.wait_for_timeout(1000)
        for r in requetes:
            if r.method == "GET" and r.url == f"{SPRING}/livres":
                autorisation = r.headers.get("authorization", "")
                print(f"{r.method} {r.url}")
                print(f"Authorization : {autorisation[:32]}... ({len(autorisation)} caractères)")
    elif nom == "detail-api":
        connexion(page, base, "bibliothecaire")
        page.goto(f"{base}/#/livres/9782070360024")
        page.wait_for_selector("dl")
        print(page.inner_text("main").replace("\n", " | "))
    elif nom == "koffi":
        connexion(page, base, "koffi")
        print("navigation : " + page.inner_text("nav").replace("\n", " | "))
        print("boutons Supprimer affichés : "
              f"{page.locator('button', has_text='Supprimer').count()}")
    elif nom == "garde-koffi":
        connexion(page, base, "koffi")
        page.goto(f"{base}/#/ajouter")
        page.wait_for_url("**/#/connexion*")
        print("adresse après la garde : " + page.url)
        print("page affichée : " + page.inner_text("main").splitlines()[0])
        print("navigation : " + page.inner_text("nav").replace("\n", " | "))
    elif nom == "biblio-cree":
        connexion(page, base, "bibliothecaire")
        page.goto(f"{base}/#/ajouter")
        page.wait_for_selector("form")
        remplir(page, "9782070368228", "La Peste", "Albert Camus", 1947)
        page.click('button[type="submit"]')
        page.wait_for_selector("tbody tr:has-text('La Peste')", timeout=20000)
        print("ligne créée : " + ligne(page, "La Peste").inner_text().replace("\n", " | "))
    elif nom == "supprime-api":
        connexion(page, base, "bibliothecaire")
        rangee = ligne(page, "La Peste")
        rangee.locator("button").click()
        rangee.wait_for(state="detached", timeout=20000)
        liste = titres(page)
        print(f"après suppression : {len(liste)} livres - " + " | ".join(liste))
    elif nom == "accueil-spring":
        page.goto(f"{base}/")
        page.wait_for_selector(".erreur")
        print("page servie par Spring : " + page.inner_text("main").replace("\n", " | "))
    else:
        raise SystemExit(f"scénario inconnu : {nom}")


nom, cible = sys.argv[1], Path(sys.argv[2])
base = SPRING if nom in {"livre", "accueil-spring"} else DEV

with sync_playwright() as p:
    navigateur = p.chromium.launch(channel="msedge", headless=True)
    page = navigateur.new_page(viewport={"width": 1100, "height": 720})
    if nom == "livre":
        connexion(page, base, "bibliothecaire")
        liste = titres(page)
        print(f"application servie par Spring : {len(liste)} livres - " + " | ".join(liste))
    else:
        scenario(page, nom, base)
    cible.parent.mkdir(parents=True, exist_ok=True)
    page.screenshot(path=str(cible))
    print("capture : " + str(cible))
    navigateur.close()
