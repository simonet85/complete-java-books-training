"""Lit le stats.js d'un rapport Gatling et imprime une ligne stable.

Usage : python outils/resumer_gatling.py lent target/gatling-lent.js
"""
import re
import sys


def valeur(texte, cle):
    trouve = re.search(rf'"{cle}":\s*\{{\s*"total":\s*"([^"]+)"', texte)
    if not trouve:
        raise SystemExit(f"champ introuvable : {cle}")
    return trouve.group(1)


def lire(chemin):
    texte = open(chemin, encoding="utf-8").read()
    return {
        "requetes": int(valeur(texte, "numberOfRequests")),
        "ok": int(re.search(r'"numberOfRequests":\s*\{\s*"total":\s*"\d+",\s*"ok":\s*"(\d+)"', texte).group(1)),
        "ko": int(re.search(r'"numberOfRequests":\s*\{\s*"total":\s*"\d+",\s*"ok":\s*"\d+",\s*"ko":\s*"(\d+)"', texte).group(1)),
        "moyenne": float(valeur(texte, "meanResponseTime")),
        "p95": float(valeur(texte, "percentiles3")),
        "p99": float(valeur(texte, "percentiles4")),
        "max": float(valeur(texte, "maxResponseTime")),
    }


def main():
    mode, chemin = sys.argv[1:3]
    stats = lire(chemin)
    print(f"mode={mode} requetes={stats['requetes']} ok={stats['ok']} ko={stats['ko']} "
          f"moyenne_ms={stats['moyenne']:.0f} p95_ms={stats['p95']:.0f} "
          f"p99_ms={stats['p99']:.0f} max_ms={stats['max']:.0f}")


if __name__ == "__main__":
    main()
