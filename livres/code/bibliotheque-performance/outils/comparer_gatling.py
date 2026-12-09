"""Compare deux rapports Gatling (recherche lente puis indexée)."""
import sys

from resumer_gatling import lire


def main():
    lent = lire(sys.argv[1])
    indexe = lire(sys.argv[2])
    print(f"{'Mode':12} {'Requêtes':>9} {'OK':>6} {'KO':>4} {'Moyenne':>9} "
          f"{'p95':>7} {'p99':>7} {'Max':>7}")
    print("-" * 70)
    for nom, stats in (("lent", lent), ("indexé", indexe)):
        print(f"{nom:12} {stats['requetes']:9d} {stats['ok']:6d} {stats['ko']:4d} "
              f"{stats['moyenne']:7.0f} ms {stats['p95']:5.0f} ms {stats['p99']:5.0f} ms "
              f"{stats['max']:5.0f} ms")
    if indexe["moyenne"] > 0 and indexe["p95"] > 0:
        print(f"\nGain sur la moyenne : {lent['moyenne'] / indexe['moyenne']:.1f} fois")
        print(f"Gain sur le p95    : {lent['p95'] / indexe['p95']:.1f} fois")
    if lent["ko"] or indexe["ko"]:
        raise SystemExit("des requêtes ont échoué")


if __name__ == "__main__":
    main()
